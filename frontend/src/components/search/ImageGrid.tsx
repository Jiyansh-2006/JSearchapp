import React, { useState } from 'react';
import { motion, AnimatePresence } from 'motion/react';
import { ExternalLink, Download, X, Maximize2 } from 'lucide-react';
import { SearchResult } from '../../types/search';

interface ImageGridProps {
  results: SearchResult[];
  openInNewTab?: boolean;
}

export const ImageGrid: React.FC<ImageGridProps> = ({
  results,
  openInNewTab = true,
}) => {
  const [activeImage, setActiveImage] = useState<SearchResult | null>(null);

  const imageResults = results.filter((r) => r.image);

  if (imageResults.length === 0) {
    return (
      <div className="p-8 text-center text-gray-500 dark:text-gray-400 font-medium">
        No images found for this search.
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-3 sm:gap-4">
        {imageResults.map((result) => (
          <motion.div
            key={result.id}
            whileHover={{ scale: 1.02 }}
            onClick={() => setActiveImage(result)}
            className="group relative rounded-2xl overflow-hidden bg-gray-100 dark:bg-gray-800 border border-gray-200 dark:border-gray-700/80 cursor-pointer shadow-sm aspect-square"
          >
            <img
              src={result.image?.thumbnail || result.url}
              alt={result.title}
              className="w-full h-full object-cover transition-transform duration-300 group-hover:scale-105"
            />

            {/* Hover overlay info */}
            <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-black/20 to-transparent opacity-0 group-hover:opacity-100 transition-opacity p-3 flex flex-col justify-between text-white">
              <div className="flex justify-end">
                <span className="p-1.5 rounded-lg bg-black/40 backdrop-blur-md text-xs">
                  <Maximize2 className="w-3.5 h-3.5" />
                </span>
              </div>

              <div>
                <span className="text-[10px] uppercase font-bold text-blue-300 bg-blue-900/60 px-1.5 py-0.5 rounded">
                  {result.image?.width} x {result.image?.height}
                </span>
                <p className="text-xs font-semibold line-clamp-1 mt-1">{result.title}</p>
                <p className="text-[11px] text-gray-300 truncate">{result.displayUrl}</p>
              </div>
            </div>
          </motion.div>
        ))}
      </div>

      {/* Lightbox Preview Modal */}
      <AnimatePresence>
        {activeImage && (
          <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-md">
            <motion.div
              initial={{ opacity: 0, scale: 0.9 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.9 }}
              className="relative max-w-4xl w-full bg-white dark:bg-gray-900 rounded-3xl overflow-hidden shadow-2xl border border-gray-200 dark:border-gray-800 flex flex-col md:flex-row"
            >
              {/* Close Button */}
              <button
                onClick={() => setActiveImage(null)}
                className="absolute top-4 right-4 z-10 p-2 rounded-full bg-black/50 text-white hover:bg-black/80 transition-colors"
              >
                <X className="w-5 h-5" />
              </button>

              {/* Main Image */}
              <div className="flex-1 bg-black flex items-center justify-center p-4 min-h-[300px] md:min-h-[450px]">
                <img
                  src={activeImage.image?.original || activeImage.url}
                  alt={activeImage.title}
                  className="max-h-[70vh] object-contain rounded-xl"
                />
              </div>

              {/* Side Info Panel */}
              <div className="w-full md:w-80 p-6 flex flex-col justify-between bg-white dark:bg-gray-900 border-t md:border-t-0 md:border-l border-gray-200 dark:border-gray-800">
                <div className="space-y-4">
                  <div>
                    <span className="text-xs font-bold text-blue-600 dark:text-blue-400 uppercase tracking-wider">
                      {activeImage.image?.aspectRatio} • {activeImage.image?.width}×{activeImage.image?.height}
                    </span>
                    <h3 className="text-lg font-bold text-gray-900 dark:text-white mt-1">
                      {activeImage.title}
                    </h3>
                  </div>

                  <p className="text-xs text-gray-500 dark:text-gray-400">
                    Source: <span className="font-semibold">{activeImage.displayUrl}</span>
                  </p>

                  <p className="text-xs text-gray-600 dark:text-gray-300">
                    {activeImage.snippet}
                  </p>
                </div>

                <div className="mt-6 flex items-center gap-2">
                  <a
                    href={activeImage.url}
                    target={openInNewTab ? '_blank' : '_self'}
                    rel="noopener noreferrer"
                    className="flex-1 px-4 py-2.5 rounded-xl bg-blue-600 hover:bg-blue-700 text-white text-xs font-semibold flex items-center justify-center gap-2 transition-colors"
                  >
                    <span>Visit Page</span>
                    <ExternalLink className="w-3.5 h-3.5" />
                  </a>

                  <a
                    href={activeImage.image?.original || activeImage.url}
                    target={openInNewTab ? '_blank' : '_self'}
                    download
                    className="px-3 py-2.5 rounded-xl bg-gray-100 dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700 text-gray-700 dark:text-gray-200 text-xs font-semibold flex items-center justify-center transition-colors"
                    title="Download original"
                  >
                    <Download className="w-4 h-4" />
                  </a>
                </div>
              </div>
            </motion.div>
          </div>
        )}
      </AnimatePresence>
    </div>
  );
};

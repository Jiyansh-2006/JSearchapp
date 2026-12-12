import React, { useState } from 'react';
import { motion, AnimatePresence } from 'motion/react';
import { Play, Eye, ExternalLink, X, Film } from 'lucide-react';
import { SearchResult } from '../../types/search';

interface VideoCardProps {
  result: SearchResult;
  openInNewTab?: boolean;
}

export const VideoCard: React.FC<VideoCardProps> = ({
  result,
  openInNewTab = true,
}) => {
  const [isPlaying, setIsPlaying] = useState(false);
  const youtubeId = result.video?.youtubeId;

  return (
    <motion.article
      initial={{ opacity: 0, y: 8 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.2 }}
      className="p-4 bg-white dark:bg-gray-800/80 hover:bg-gray-50/80 dark:hover:bg-gray-800 rounded-2xl border border-gray-200/80 dark:border-gray-700/60 shadow-sm transition-all duration-200 group flex flex-col sm:flex-row gap-4"
    >
      {/* Thumbnail with Play Pill */}
      <div
        onClick={youtubeId ? () => setIsPlaying(true) : undefined}
        className={`relative w-full sm:w-52 h-32 rounded-xl overflow-hidden bg-gray-900 shrink-0 group/thumb ${
          youtubeId ? 'cursor-pointer' : ''
        }`}
      >
        {result.video?.thumbnail ? (
          <img
            src={result.video.thumbnail}
            alt={result.title}
            className="w-full h-full object-cover group-hover/thumb:scale-105 transition-transform duration-300"
          />
        ) : (
          <div className="w-full h-full flex items-center justify-center text-gray-400">
            <Film className="w-10 h-10" />
          </div>
        )}

        {youtubeId && (
          <div className="absolute inset-0 bg-black/30 group-hover/thumb:bg-black/40 transition-colors flex items-center justify-center">
            <div className="w-10 h-10 rounded-full bg-red-600 text-white flex items-center justify-center shadow-lg group-hover/thumb:scale-110 transition-transform">
              <Play className="w-5 h-5 fill-current ml-0.5" />
            </div>
          </div>
        )}

        {/* Duration Badge */}
        {result.video?.duration && (
          <span className="absolute bottom-2 right-2 px-1.5 py-0.5 rounded-md bg-black/80 backdrop-blur-md text-white text-[10px] font-bold">
            {result.video.duration}
          </span>
        )}
      </div>

      {/* Info Body */}
      <div className="flex-1 flex flex-col justify-between">
        <div>
          <div className="flex items-center gap-2 text-xs font-semibold text-gray-500 dark:text-gray-400 mb-1">
            <Film className="w-3.5 h-3.5 text-red-500" />
            <span>{result.video?.channel || 'Video'}</span>
            {result.video?.views && (
              <>
                <span>•</span>
                <span className="flex items-center gap-1">
                  <Eye className="w-3 h-3" />
                  <span>{result.video.views}</span>
                </span>
              </>
            )}
          </div>

          <h3 className="text-base font-bold text-gray-900 dark:text-white group-hover:text-blue-600 dark:group-hover:text-blue-400 transition-colors line-clamp-2">
            <a
              href={result.url}
              target={openInNewTab ? '_blank' : '_self'}
              rel="noopener noreferrer"
            >
              {result.title}
            </a>
          </h3>

          <p className="mt-1 text-xs text-gray-600 dark:text-gray-300 line-clamp-2">
            {result.snippet}
          </p>
        </div>

        <div className="mt-3 flex items-center justify-between pt-2 border-t border-gray-100 dark:border-gray-700/50 text-xs">
          <span className="text-gray-400">{result.displayUrl}</span>
          {youtubeId ? (
            <button
              onClick={() => setIsPlaying(true)}
              className="text-blue-600 dark:text-blue-400 font-semibold hover:underline flex items-center gap-1"
            >
              <span>Watch Preview</span>
              <ExternalLink className="w-3 h-3" />
            </button>
          ) : (
            <a
              href={result.url}
              target={openInNewTab ? '_blank' : '_self'}
              rel="noopener noreferrer"
              className="text-blue-600 dark:text-blue-400 font-semibold hover:underline flex items-center gap-1"
            >
              <span>Open Video</span>
              <ExternalLink className="w-3 h-3" />
            </a>
          )}
        </div>
      </div>

      {/* Video Modal */}
      <AnimatePresence>
        {isPlaying && youtubeId && (
          <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-md">
            <motion.div
              initial={{ opacity: 0, scale: 0.9 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.9 }}
              className="relative max-w-3xl w-full bg-gray-900 rounded-3xl overflow-hidden shadow-2xl border border-gray-800"
            >
              <button
                onClick={() => setIsPlaying(false)}
                className="absolute top-4 right-4 z-10 p-2 rounded-full bg-black/60 text-white hover:bg-black transition-colors"
              >
                <X className="w-5 h-5" />
              </button>

              <div className="aspect-video w-full">
                <iframe
                  src={`https://www.youtube-nocookie.com/embed/${youtubeId}?autoplay=1`}
                  title={result.title}
                  allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                  allowFullScreen
                  className="w-full h-full border-0"
                />
              </div>

              <div className="p-4 bg-gray-900 text-white flex items-center justify-between">
                <div>
                  <h4 className="font-bold text-sm line-clamp-1">{result.title}</h4>
                  <p className="text-xs text-gray-400">{result.video?.channel}</p>
                </div>
                <a
                  href={result.url}
                  target={openInNewTab ? '_blank' : '_self'}
                  rel="noopener noreferrer"
                  className="px-3 py-1.5 rounded-xl bg-red-600 hover:bg-red-700 text-xs font-semibold flex items-center gap-1.5"
                >
                  <span>Open YouTube</span>
                  <ExternalLink className="w-3.5 h-3.5" />
                </a>
              </div>
            </motion.div>
          </div>
        )}
      </AnimatePresence>
    </motion.article>
  );
};

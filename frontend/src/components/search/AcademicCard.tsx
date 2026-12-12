import React from 'react';
import { motion } from 'motion/react';
import { GraduationCap, FileText, Download, Award, ExternalLink } from 'lucide-react';
import { SearchResult } from '../../types/search';

interface AcademicCardProps {
  result: SearchResult;
  openInNewTab?: boolean;
}

export const AcademicCard: React.FC<AcademicCardProps> = ({
  result,
  openInNewTab = true,
}) => {
  return (
    <motion.article
      initial={{ opacity: 0, y: 8 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.2 }}
      className="p-5 bg-white dark:bg-gray-800/80 hover:bg-gray-50/80 dark:hover:bg-gray-800 rounded-2xl border border-gray-200/80 dark:border-gray-700/60 shadow-sm transition-all duration-200 group"
    >
      <div className="flex items-center justify-between gap-2 mb-2">
        <div className="flex items-center gap-2">
          <GraduationCap className="w-4 h-4 text-emerald-500" />
          <span className="text-xs font-bold text-gray-900 dark:text-white">
            {result.academic?.journal || 'IEEE / ArXiv Research Paper'}
          </span>
          <span className="text-xs text-gray-400">• {result.academic?.year || 2026}</span>
        </div>

        {result.academic?.citations && (
          <span className="flex items-center gap-1 text-[11px] font-bold text-blue-600 dark:text-blue-400 px-2 py-0.5 rounded-md bg-blue-50 dark:bg-blue-950/60 border border-blue-200 dark:border-blue-800">
            <Award className="w-3 h-3" />
            <span>{result.academic.citations} Citations</span>
          </span>
        )}
      </div>

      <h3 className="text-base sm:text-lg font-bold text-blue-600 dark:text-blue-400 group-hover:underline">
        <a
          href={result.url}
          target={openInNewTab ? '_blank' : '_self'}
          rel="noopener noreferrer"
          className="flex items-center gap-1.5"
        >
          <span>{result.title}</span>
          <ExternalLink className="w-4 h-4 opacity-0 group-hover:opacity-100 transition-opacity" />
        </a>
      </h3>

      {/* Authors list */}
      {result.academic?.authors && (
        <p className="mt-1 text-xs font-medium text-gray-600 dark:text-gray-300">
          Authors: {result.academic.authors.join(', ')}
        </p>
      )}

      <p className="mt-2 text-xs sm:text-sm text-gray-600 dark:text-gray-300 leading-relaxed line-clamp-3">
        {result.snippet}
      </p>

      {/* PDF download pill */}
      {result.academic?.pdfUrl && (
        <div className="mt-3 pt-2 border-t border-gray-100 dark:border-gray-700/50 flex items-center justify-between">
          <a
            href={result.academic.pdfUrl}
            target={openInNewTab ? '_blank' : '_self'}
            rel="noopener noreferrer"
            className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-emerald-50 dark:bg-emerald-950/40 text-emerald-600 dark:text-emerald-400 border border-emerald-200 dark:border-emerald-800 text-xs font-semibold hover:bg-emerald-100 dark:hover:bg-emerald-900/60 transition-colors"
          >
            <FileText className="w-3.5 h-3.5" />
            <span>Download PDF Article</span>
            <Download className="w-3.5 h-3.5 ml-1" />
          </a>
        </div>
      )}
    </motion.article>
  );
};

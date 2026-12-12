import React from 'react';
import { motion } from 'motion/react';
import { ExternalLink, Clock, Newspaper, Zap } from 'lucide-react';
import { SearchResult } from '../../types/search';

interface NewsCardProps {
  result: SearchResult;
  openInNewTab?: boolean;
}

export const NewsCard: React.FC<NewsCardProps> = ({
  result,
  openInNewTab = true,
}) => {
  return (
    <motion.article
      initial={{ opacity: 0, y: 8 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.2 }}
      className="p-5 bg-white dark:bg-gray-800/80 hover:bg-gray-50/80 dark:hover:bg-gray-800 rounded-2xl border border-gray-200/80 dark:border-gray-700/60 shadow-sm transition-all duration-200 group relative"
    >
      <div className="flex items-center justify-between gap-2 mb-2">
        <div className="flex items-center gap-2">
          <Newspaper className="w-4 h-4 text-blue-500" />
          <span className="text-xs font-bold text-gray-900 dark:text-white">
            {result.news?.publisher || 'Tech News Network'}
          </span>
          {result.news?.breaking && (
            <span className="flex items-center gap-1 text-[10px] uppercase font-extrabold px-2 py-0.5 rounded-md bg-red-100 dark:bg-red-950/60 text-red-600 dark:text-red-400 border border-red-200 dark:border-red-800">
              <Zap className="w-3 h-3 animate-bounce" />
              <span>Breaking</span>
            </span>
          )}
        </div>

        <span className="flex items-center gap-1 text-xs text-gray-400">
          <Clock className="w-3 h-3" />
          <span>{result.news?.timeAgo || 'Recently'}</span>
        </span>
      </div>

      <h3 className="text-base sm:text-lg font-bold text-gray-900 dark:text-white group-hover:text-blue-600 dark:group-hover:text-blue-400 transition-colors line-clamp-2">
        <a
          href={result.url}
          target={openInNewTab ? '_blank' : '_self'}
          rel="noopener noreferrer"
          className="flex items-center justify-between gap-2"
        >
          <span>{result.title}</span>
          <ExternalLink className="w-4 h-4 opacity-0 group-hover:opacity-100 transition-opacity text-blue-500 shrink-0" />
        </a>
      </h3>

      <p className="mt-2 text-xs sm:text-sm text-gray-600 dark:text-gray-300 leading-relaxed line-clamp-2">
        {result.snippet}
      </p>
    </motion.article>
  );
};

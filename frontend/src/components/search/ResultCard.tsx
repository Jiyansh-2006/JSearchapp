import React, { useState } from 'react';
import { motion } from 'motion/react';
import {
  ExternalLink,
  Copy,
  Bookmark,
  Check,
  Calendar,
  Tag,
  Globe2,
} from 'lucide-react';

import { SearchResult } from '../../types/search';
import { getFaviconUrl, formatDate } from '../../utils/formatters';

interface ResultCardProps {
  result: SearchResult;
  queryLogId?: number | null;
  position?: number;
  openInNewTab?: boolean;
}

export const ResultCard: React.FC<ResultCardProps> = ({
  result,
  queryLogId = null,
  position,
  openInNewTab = true,
}) => {
  const [copied, setCopied] = useState(false);
  const [bookmarked, setBookmarked] = useState(false);
  const [faviconError, setFaviconError] = useState(false);

  const favicon = result.favicon || getFaviconUrl(result.url);

  /**
   * Track a result click.
   *
   * Analytics must never prevent the user from opening
   * the actual search result.
   */
  const handleResultClick = () => {
    if (
      queryLogId == null ||
      position == null ||
      result.id == null
    ) {
      return;
    }

    const documentId = Number(result.id);

    if (!Number.isFinite(documentId)) {
      return;
    }

    const clickData = {
      queryLogId,
      documentId,
      position,
    };

    fetch('/api/click', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(clickData),
      keepalive: true,
    }).catch(() => {
      // Click tracking failure must never prevent navigation.
    });
  };

  const handleCopy = (e: React.MouseEvent) => {
    e.preventDefault();
    e.stopPropagation();

    navigator.clipboard.writeText(result.url);

    setCopied(true);

    setTimeout(() => {
      setCopied(false);
    }, 2000);
  };

  const handleBookmark = (e: React.MouseEvent) => {
    e.preventDefault();
    e.stopPropagation();

    setBookmarked(!bookmarked);
  };

  return (
    <motion.article
      initial={{ opacity: 0, y: 8 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.2 }}
      className="group border-b border-gray-200/70 py-4 dark:border-white/10 last:border-b-0"
    >
      {/* Top Header: Favicon + Domain Breadcrumb + Actions */}
      <div className="flex items-center justify-between gap-2 mb-1.5">
        <div className="flex items-center gap-2.5 overflow-hidden">

          {/* Favicon / Fallback Icon */}
          <div className="w-4 h-4 shrink-0 flex items-center justify-center rounded-sm bg-gray-100 dark:bg-white/10">
            {!faviconError && favicon ? (
              <img
                src={favicon}
                alt=""
                className="w-4 h-4 rounded-sm object-contain"
                onError={() => {
                  setFaviconError(true);
                }}
              />
            ) : (
              <Globe2
                className="w-3.5 h-3.5 text-slate-400 dark:text-slate-500"
              />
            )}
          </div>

          <span className="text-xs font-medium text-slate-500 dark:text-slate-400 truncate">
            {result.displayUrl}
          </span>
        </div>

        {/* Quick Action Icons */}
        <div className="flex items-center gap-1 opacity-80 group-hover:opacity-100 transition-opacity">
          <button
            onClick={handleCopy}
            className="p-1.5 text-slate-400 hover:text-indigo-600 dark:hover:text-indigo-400 rounded-lg hover:bg-gray-100 dark:hover:bg-white/10 transition-colors"
            title="Copy link"
          >
            {copied ? (
              <Check className="w-3.5 h-3.5 text-emerald-500" />
            ) : (
              <Copy className="w-3.5 h-3.5" />
            )}
          </button>

          <button
            onClick={handleBookmark}
            className={`p-1.5 rounded-lg hover:bg-gray-100 dark:hover:bg-white/10 transition-colors ${bookmarked
                ? 'text-amber-500'
                : 'text-slate-400 hover:text-amber-500'
              }`}
            title={bookmarked ? 'Bookmarked' : 'Bookmark link'}
          >
            <Bookmark
              className="w-3.5 h-3.5"
              fill={bookmarked ? 'currentColor' : 'none'}
            />
          </button>
        </div>
      </div>

      {/* Main Link Title */}
      <h3 className="text-base sm:text-lg font-semibold text-indigo-700 dark:text-indigo-400 group-hover:underline line-clamp-2 leading-snug">
        <a
          href={result.url}
          target={openInNewTab ? '_blank' : '_self'}
          rel="noopener noreferrer"
          onClick={handleResultClick}
          className="flex items-center gap-1.5"
        >
          <span>{result.title}</span>

          <ExternalLink className="w-4 h-4 opacity-0 group-hover:opacity-100 transition-opacity shrink-0" />
        </a>
      </h3>

      {/* Description Snippet */}
      <p className="mt-2 text-sm text-gray-600 dark:text-gray-300 leading-relaxed line-clamp-2">
        {result.snippet}
      </p>

      {/* Footer Tags & Date */}
      {(result.publishedDate ||
        (result.tags && result.tags.length > 0)) && (
          <div className="mt-3 flex flex-wrap items-center gap-3 text-xs text-gray-400 dark:text-gray-500 pt-2 border-t border-gray-100 dark:border-gray-700/50">

            {result.publishedDate && (
              <span className="flex items-center gap-1">
                <Calendar className="w-3 h-3" />
                <span>{formatDate(result.publishedDate)}</span>
              </span>
            )}

            {result.tags &&
              result.tags.map((tag, idx) => (
                <span
                  key={idx}
                  className="flex items-center gap-1 px-2 py-0.5 rounded-md bg-gray-100 dark:bg-gray-700/60 text-gray-600 dark:text-gray-300 font-medium text-[10px]"
                >
                  <Tag className="w-2.5 h-2.5 text-blue-500" />

                  <span>{tag}</span>
                </span>
              ))}
          </div>
        )}
    </motion.article>
  );
};
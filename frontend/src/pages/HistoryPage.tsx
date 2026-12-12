import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { motion, AnimatePresence } from 'motion/react';
import {
  History,
  Trash2,
  Search,
  Calendar,
  ArrowRight,
  AlertTriangle,
} from 'lucide-react';
import { useSearch } from '../context/SearchContext';
import { formatDate } from '../utils/formatters';
import { SearchHistoryItem } from '../types/search';
import { SEOHead } from '../components/layout/SEOHead';

export const HistoryPage: React.FC = () => {
  const navigate = useNavigate();
  const {
    history,
    deleteHistoryItem,
    clearHistory,
  } = useSearch();

  const [filterQuery, setFilterQuery] = useState('');
  const [showClearModal, setShowClearModal] = useState(false);

  const filteredHistory = history.filter((item) =>
    item.query.toLowerCase().includes(filterQuery.toLowerCase())
  );

  const handleItemClick = (item: SearchHistoryItem) => {
    navigate(
      `/search?q=${encodeURIComponent(item.query)}&category=${item.category}`
    );
  };

  const handleConfirmClearAll = async () => {
    await clearHistory();
    setShowClearModal(false);
  };

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-10 min-h-[calc(100vh-12rem)]">
      <SEOHead
        title="Search History - JSearch"
        description="Review, filter, and manage search history stored in this browser."
        path="/history"
        noIndex
      />

      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-6 border-b border-gray-200 dark:border-gray-800">
        <div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-gray-900 dark:text-white flex items-center gap-3">
            <div className="p-2.5 bg-purple-100 dark:bg-purple-900/40 text-purple-600 dark:text-purple-400 rounded-2xl">
              <History className="w-6 h-6" />
            </div>
            <span>Search History</span>
          </h1>
          <p className="mt-1 text-xs sm:text-sm text-gray-500 dark:text-gray-400">
            View, search, or clear your past search queries and results.
          </p>
        </div>

        {history.length > 0 && (
          <button
            onClick={() => setShowClearModal(true)}
            className="px-4 py-2.5 rounded-2xl bg-red-50 dark:bg-red-950/40 text-red-600 dark:text-red-400 hover:bg-red-100 dark:hover:bg-red-900/60 font-semibold text-xs border border-red-200 dark:border-red-800 transition-colors flex items-center gap-2 self-start sm:self-auto"
          >
            <Trash2 className="w-4 h-4" />
            <span>Clear All History</span>
          </button>
        )}
      </div>

      {/* Filter / Search inside history */}
      {history.length > 0 && (
        <div className="mt-6 relative">
          <Search className="absolute left-3.5 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
          <input
            type="text"
            value={filterQuery}
            onChange={(e) => setFilterQuery(e.target.value)}
            placeholder="Filter search history..."
            className="w-full pl-10 pr-4 py-2.5 rounded-2xl bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 text-sm text-gray-900 dark:text-white placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-purple-500/20 focus:border-purple-500"
          />
        </div>
      )}

      {/* History List */}
      <div className="mt-6 space-y-3">
        {filteredHistory.length === 0 ? (
          <div className="py-16 text-center bg-white dark:bg-gray-800/40 border border-gray-200 dark:border-gray-800 rounded-3xl p-8 space-y-3">
            <History className="w-10 h-10 text-gray-300 dark:text-gray-600 mx-auto" />
            <h3 className="text-lg font-bold text-gray-700 dark:text-gray-300">
              {history.length === 0 ? 'No search history yet' : 'No matching history found'}
            </h3>
            <p className="text-xs text-gray-500 dark:text-gray-400 max-w-sm mx-auto">
              Your search history will appear here as you perform searches on JSearch.
            </p>
          </div>
        ) : (
          filteredHistory.map((item) => (
            <motion.div
              key={item.id}
              initial={{ opacity: 0, y: 6 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, scale: 0.95 }}
              className="p-4 bg-white dark:bg-gray-800/80 hover:bg-purple-50/40 dark:hover:bg-gray-800 rounded-2xl border border-gray-200/80 dark:border-gray-700/60 shadow-sm transition-all duration-200 flex items-center justify-between gap-4 group"
            >
              <button
                type="button"
                onClick={() => handleItemClick(item)}
                className="flex-1 flex items-center gap-3 cursor-pointer min-w-0 text-left"
                aria-label={`Search again for ${item.query} in ${item.category}`}
              >
                <div className="p-2 rounded-xl bg-purple-50 dark:bg-purple-950/40 text-purple-600 dark:text-purple-400 group-hover:scale-110 transition-transform shrink-0">
                  <Search className="w-4 h-4" />
                </div>

                <div className="min-w-0">
                  <h4 className="text-sm sm:text-base font-bold text-gray-900 dark:text-white group-hover:text-purple-600 dark:group-hover:text-purple-400 transition-colors truncate">
                    "{item.query}"
                  </h4>
                  <div className="flex items-center gap-2 text-[11px] text-gray-400 mt-0.5">
                    <span className="flex items-center gap-1">
                      <Calendar className="w-3 h-3" />
                      <span>{formatDate(item.timestamp)}</span>
                    </span>
                    <span>•</span>
                    <span className="capitalize">{item.category} category</span>
                  </div>
                </div>
              </button>

              <div className="flex items-center gap-2 shrink-0">
                <button
                  onClick={() => handleItemClick(item)}
                  className="p-2 text-gray-400 hover:text-purple-600 dark:hover:text-purple-400 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors"
                  title="Search again"
                >
                  <ArrowRight className="w-4 h-4" />
                </button>

                <button
                  onClick={() => deleteHistoryItem(item.id)}
                  className="p-2 text-gray-400 hover:text-red-600 dark:hover:text-red-400 rounded-xl hover:bg-red-50 dark:hover:bg-red-950/50 transition-colors"
                  title="Delete item"
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            </motion.div>
          ))
        )}
      </div>

      {/* Clear All Confirmation Modal */}
      <AnimatePresence>
        {showClearModal && (
          <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-md">
            <motion.div
              initial={{ opacity: 0, scale: 0.9 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.9 }}
              className="relative max-w-sm w-full bg-white dark:bg-gray-900 rounded-3xl p-6 text-center shadow-2xl border border-gray-200 dark:border-gray-800"
            >
              <div className="w-12 h-12 rounded-2xl bg-red-100 dark:bg-red-900/40 text-red-600 dark:text-red-400 flex items-center justify-center mx-auto mb-4">
                <AlertTriangle className="w-6 h-6" />
              </div>

              <h3 className="text-lg font-bold text-gray-900 dark:text-white">Clear All Search History?</h3>
              <p className="mt-1 text-xs text-gray-500 dark:text-gray-400">
                This action will permanently remove all saved search queries from your history.
              </p>

              <div className="mt-6 flex items-center gap-3">
                <button
                  onClick={() => setShowClearModal(false)}
                  className="flex-1 py-2.5 rounded-xl bg-gray-100 dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700 text-gray-700 dark:text-gray-200 font-semibold text-xs transition-colors"
                >
                  Cancel
                </button>
                <button
                  onClick={handleConfirmClearAll}
                  className="flex-1 py-2.5 rounded-xl bg-red-600 hover:bg-red-700 text-white font-semibold text-xs transition-colors shadow-md shadow-red-500/20"
                >
                  Confirm Clear
                </button>
              </div>
            </motion.div>
          </div>
        )}
      </AnimatePresence>
    </div>
  );
};

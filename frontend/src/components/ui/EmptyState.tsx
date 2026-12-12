import React from 'react';
import { SearchX, HelpCircle, Sparkles } from 'lucide-react';

interface EmptyStateProps {
  query: string;
  onSuggestionClick?: (suggestion: string) => void;
}

export const EmptyState: React.FC<EmptyStateProps> = ({ query, onSuggestionClick }) => {
  const suggestions = [
    'Check spelling of search keywords',
    'Try more general or broader terms',
    'Try fewer keywords in the search bar',
    'Switch categories (e.g. Code, News, Images)',
  ];

  const popularQueries = [
    'React 19 Server Components',
    'Spring Boot 8080 REST API',
    'Tailwind CSS v4',
    'Quantum Computing 2026',
  ];

  return (
    <div className="my-8 p-8 sm:p-12 text-center bg-white dark:bg-gray-800/80 border border-gray-200 dark:border-gray-700 rounded-3xl shadow-sm max-w-2xl mx-auto">
      <div className="w-16 h-16 mx-auto rounded-full bg-blue-50 dark:bg-blue-900/40 text-blue-600 dark:text-blue-400 flex items-center justify-center mb-4">
        <SearchX className="w-8 h-8" />
      </div>

      <h3 className="text-xl font-bold text-gray-900 dark:text-white">
        No results found for "{query}"
      </h3>
      <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">
        We couldn't find matches for your exact query.
      </p>

      {/* Suggestions List */}
      <div className="mt-6 text-left p-4 bg-gray-50 dark:bg-gray-900/60 rounded-2xl border border-gray-200 dark:border-gray-700/60 text-xs sm:text-sm text-gray-700 dark:text-gray-300 space-y-2">
        <p className="font-bold text-gray-900 dark:text-white flex items-center gap-1.5">
          <HelpCircle className="w-4 h-4 text-blue-500" />
          <span>Suggestions to improve search results:</span>
        </p>
        <ul className="list-disc list-inside space-y-1 text-gray-600 dark:text-gray-400 pl-1">
          {suggestions.map((item, idx) => (
            <li key={idx}>{item}</li>
          ))}
        </ul>
      </div>

      {/* Popular Queries */}
      <div className="mt-6">
        <p className="text-xs font-bold uppercase tracking-wider text-gray-400 dark:text-gray-500 mb-2 flex items-center justify-center gap-1">
          <Sparkles className="w-3.5 h-3.5 text-amber-400" />
          <span>Try searching popular topics:</span>
        </p>

        <div className="flex flex-wrap items-center justify-center gap-2">
          {popularQueries.map((q, idx) => (
            <button
              key={idx}
              onClick={() => onSuggestionClick && onSuggestionClick(q)}
              className="px-3 py-1.5 rounded-xl bg-blue-50 dark:bg-blue-900/40 text-blue-600 dark:text-blue-300 font-medium text-xs hover:bg-blue-100 dark:hover:bg-blue-900/60 transition-colors border border-blue-200/60 dark:border-blue-800/60"
            >
              {q}
            </button>
          ))}
        </div>
      </div>
    </div>
  );
};

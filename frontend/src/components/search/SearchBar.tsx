import React, { useState, useEffect, useRef, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { motion, AnimatePresence } from 'motion/react';
import { Search, Mic, X, History, TrendingUp, ArrowRight } from 'lucide-react';
import { AutoCompleteItem } from '../../types/search';
import { fetchAutocomplete } from '../../services/api';
import { useVoiceSearch } from '../../hooks/useVoiceSearch';
import { VoiceSearchModal } from './VoiceSearchModal';

interface SearchBarProps {
  initialQuery?: string;
  onSearch?: (query: string) => void;
  variant?: 'large' | 'compact';
  autoFocus?: boolean;
}

export const SearchBar: React.FC<SearchBarProps> = ({
  initialQuery = '',
  onSearch,
  variant = 'large',
  autoFocus = false,
}) => {
  const navigate = useNavigate();
  const [query, setQuery] = useState(initialQuery);
  const [suggestions, setSuggestions] = useState<AutoCompleteItem[]>([]);
  const [isOpen, setIsOpen] = useState(false);
  const [selectedIndex, setSelectedIndex] = useState<number>(-1);
  const [isFocused, setIsFocused] = useState(false);

  const containerRef = useRef<HTMLDivElement>(null);
  const inputRef = useRef<HTMLInputElement>(null);

  // Sync initial query
  useEffect(() => {
    setQuery(initialQuery);
  }, [initialQuery]);

  // Voice Search Hook
  const {
    isListening,
    transcript,
    error: voiceError,
    startListening,
    stopListening,
  } = useVoiceSearch((spokenText) => {
    setQuery(spokenText);
    handleExecuteSearch(spokenText);
  });

  // Fetch autocomplete on query change
  useEffect(() => {
    let isMounted = true;
    const handler = setTimeout(async () => {
      if (isFocused) {
        const items = await fetchAutocomplete(query);
        if (isMounted) {
          setSuggestions(items);
          setIsOpen(items.length > 0);
          setSelectedIndex(-1);
        }
      }
    }, 150);

    return () => {
      isMounted = false;
      clearTimeout(handler);
    };
  }, [query, isFocused]);

  // Click outside to close autocomplete
  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (containerRef.current && !containerRef.current.contains(event.target as Node)) {
        setIsOpen(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const handleExecuteSearch = (searchQuery: string) => {
    const clean = searchQuery.trim();
    if (!clean) return;
    setIsOpen(false);
    if (onSearch) {
      onSearch(clean);
    } else {
      navigate(`/search?q=${encodeURIComponent(clean)}`);
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'ArrowDown') {
      e.preventDefault();
      setSelectedIndex((prev) => (prev < suggestions.length - 1 ? prev + 1 : 0));
    } else if (e.key === 'ArrowUp') {
      e.preventDefault();
      setSelectedIndex((prev) => (prev > 0 ? prev - 1 : suggestions.length - 1));
    } else if (e.key === 'Enter') {
      e.preventDefault();
      if (selectedIndex >= 0 && selectedIndex < suggestions.length) {
        const selected = suggestions[selectedIndex].query;
        setQuery(selected);
        handleExecuteSearch(selected);
      } else {
        handleExecuteSearch(query);
      }
    } else if (e.key === 'Escape') {
      setIsOpen(false);
    }
  };

  const isLarge = variant === 'large';

  return (
    <div ref={containerRef} className="relative w-full max-w-2xl mx-auto z-30 group">
      <form
        onSubmit={(e) => {
          e.preventDefault();
          handleExecuteSearch(query);
        }}
        className={`relative flex items-center border bg-white shadow-sm transition-all duration-200 dark:bg-[#111315] ${
          isFocused
            ? 'border-slate-400 ring-4 ring-slate-200/60 dark:border-slate-500 dark:ring-white/[0.06]'
            : 'border-slate-200 hover:border-slate-300 dark:border-white/[0.1] dark:hover:border-white/20'
        } ${isLarge ? 'rounded-2xl p-1.5 sm:p-2' : 'rounded-xl p-1 sm:p-1.5'}`}
      >
        <div className="pl-3 pr-2 text-slate-400 flex items-center">
          <Search className={isLarge ? 'h-5 w-5 text-slate-500 sm:h-6 sm:w-6 dark:text-slate-400' : 'h-4 w-4 text-slate-500 dark:text-slate-400'} />
        </div>

        <input
          ref={inputRef}
          type="text"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          onFocus={() => setIsFocused(true)}
          onKeyDown={handleKeyDown}
          autoFocus={autoFocus}
          placeholder="Search the web or ask a question"
          className={`w-full bg-transparent font-normal text-slate-900 placeholder-slate-400 focus:outline-none dark:text-white dark:placeholder-slate-500 ${
            isLarge ? 'text-base sm:text-lg px-2 py-2 sm:py-2.5' : 'text-sm sm:text-base px-2 py-1'
          }`}
        />

        <div className="flex items-center gap-1 sm:gap-2 pr-1">
          {query && (
            <button
              type="button"
              onClick={() => {
                setQuery('');
                inputRef.current?.focus();
              }}
              className="p-1.5 text-slate-400 hover:text-gray-700 dark:hover:text-white rounded-lg hover:bg-gray-100 dark:hover:bg-white/10 transition-colors"
              title="Clear text"
            >
              <X className="w-4 h-4" />
            </button>
          )}

          <button
            type="button"
            onClick={startListening}
            className={`p-2 rounded-xl transition-all ${
              isListening
                ? 'bg-red-500 text-white animate-pulse shadow-md shadow-red-500/30'
                : 'text-slate-400 hover:bg-slate-100 hover:text-slate-800 dark:hover:bg-white/[0.06] dark:hover:text-white'
            }`}
            title="Search with voice"
          >
            <Mic className={isLarge ? 'w-5 h-5' : 'w-4 h-4'} />
          </button>

          <button
            type="submit"
            className={`flex items-center justify-center rounded-xl bg-slate-900 font-medium text-white transition-colors hover:bg-slate-700 active:scale-[0.98] dark:bg-slate-100 dark:text-slate-950 dark:hover:bg-white ${
              isLarge ? 'px-5 py-2.5 text-sm gap-2' : 'px-3 py-1.5 text-xs gap-1.5'
            }`}
          >
            <span>Search</span>
            <ArrowRight className="w-4 h-4" />
          </button>
        </div>
      </form>

      <AnimatePresence>
        {isOpen && isFocused && suggestions.length > 0 && (
          <motion.div
            initial={{ opacity: 0, y: -6, scale: 0.98 }}
            animate={{ opacity: 1, y: 4, scale: 1 }}
            exit={{ opacity: 0, y: -6, scale: 0.98 }}
            transition={{ duration: 0.15 }}
            className="absolute left-0 right-0 top-full z-50 mt-1 overflow-hidden rounded-2xl border border-slate-200 bg-white p-2 shadow-xl dark:border-white/10 dark:bg-[#151719]"
          >
            <div className="text-[11px] font-bold uppercase tracking-wider text-gray-400 dark:text-gray-500 px-3 py-1.5 flex items-center justify-between">
              <span>Suggestions & History</span>
              <Search className="h-3 w-3" />
            </div>

            <ul className="space-y-0.5 max-h-72 overflow-y-auto">
              {suggestions.map((item, index) => {
                const isSelected = index === selectedIndex;
                return (
                  <li key={item.id}>
                    <button
                      type="button"
                      onClick={() => {
                        setQuery(item.query);
                        handleExecuteSearch(item.query);
                      }}
                      onMouseEnter={() => setSelectedIndex(index)}
                      className={`w-full flex items-center justify-between px-3.5 py-2.5 rounded-xl text-left text-sm font-medium transition-colors ${
                        isSelected
                          ? 'bg-blue-50 dark:bg-blue-900/40 text-blue-600 dark:text-blue-300 font-semibold'
                          : 'text-gray-700 dark:text-gray-200 hover:bg-gray-100 dark:hover:bg-gray-700/60'
                      }`}
                    >
                      <div className="flex items-center gap-3 truncate">
                        {item.type === 'history' && <History className="w-4 h-4 text-purple-500 shrink-0" />}
                        {item.type === 'trending' && <TrendingUp className="w-4 h-4 text-emerald-500 shrink-0" />}
                        {item.type === 'suggestion' && <Search className="w-4 h-4 text-gray-400 shrink-0" />}
                        <span className="truncate">{item.query}</span>
                      </div>

                      {/* Type Badge */}
                      <span className="text-[10px] px-2 py-0.5 rounded-md font-semibold capitalize shrink-0 ml-2 bg-gray-100 dark:bg-gray-700 text-gray-500 dark:text-gray-400">
                        {item.type}
                      </span>
                    </button>
                  </li>
                );
              })}
            </ul>
          </motion.div>
        )}
      </AnimatePresence>

      <VoiceSearchModal
        isOpen={isListening}
        transcript={transcript}
        error={voiceError}
        onClose={stopListening}
        onStop={stopListening}
      />
    </div>
  );
};

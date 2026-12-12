import React, {
  createContext,
  useContext,
  useEffect,
  useState,
  useCallback,
  useRef,
  ReactNode,
} from 'react';

import {
  SearchResponse,
  SearchResult,
  CategoryTab,
  SearchFilters,
  SearchHistoryItem,
  AppSettings,
} from '../types/search';

import {
  fetchSearchResults,
  checkBackendHealth,
  addSearchHistory,
  fetchSearchHistory,
  deleteSearchHistoryItem,
  clearAllSearchHistory,
} from '../services/api';


/*
 * ============================================================
 * TYPES
 * ============================================================
 */

interface BackendHealth {
  isConnected: boolean;
  message: string;
  url: string;
  liveWebSearchProviderConfigured: boolean;
  liveWebSearchProvider: string;
}

interface SearchContextType {

  // Search
  query: string;
  setQuery: React.Dispatch<React.SetStateAction<string>>;

  searchResponse: SearchResponse | null;

  results: SearchResult[];

  loading: boolean;

  error: string | null;

  // Pagination
  currentPage: number;

  setCurrentPage:
    React.Dispatch<React.SetStateAction<number>>;

  resultsPerPage: number;

  // Category
  category: CategoryTab;

  setCategory:
    React.Dispatch<React.SetStateAction<CategoryTab>>;

  // Filters
  filters: SearchFilters;

  setFilters:
    React.Dispatch<React.SetStateAction<SearchFilters>>;

  // History
  history: SearchHistoryItem[];
  deleteHistoryItem: (id: string) => Promise<void>;
  clearHistory: () => Promise<void>;

  // Preferences
  settings: AppSettings;
  updateSettings: (updates: Partial<AppSettings>) => void;

  // Backend
  backendHealth: BackendHealth;
  refreshBackendHealth: () => Promise<BackendHealth>;

  // Search
  executeSearch: (
    searchQuery?: string,
    page?: number,
    categoryOverride?: CategoryTab
  ) => Promise<void>;

  // Clear
  clearSearch: () => void;
}


/*
 * ============================================================
 * CONTEXT
 * ============================================================
 */

const SearchContext =
  createContext<SearchContextType | undefined>(
    undefined
  );


/*
 * ============================================================
 * DEFAULT FILTERS
 * ============================================================
 */

const DEFAULT_FILTERS: SearchFilters = {
  dateRange: 'any',
  safeSearch: true,
  region: 'global',
  language: 'en',
  exactMatch: false,
};

const DEFAULT_SETTINGS: AppSettings = {
  resultsPerPage: 10,
  language: 'en',
  safeSearch: true,
  dateRange: 'any',
  aiOverviewAutoExpand: true,
  openLinksInNewTab: true,
};

const SETTINGS_STORAGE_KEY = 'jsearch_settings';
const PAGE_SIZES = [5, 10, 20, 50];
const LANGUAGES = ['en', 'es', 'fr', 'de', 'ja'];
const DATE_RANGES: SearchFilters['dateRange'][] = [
  'any',
  'past24h',
  'pastWeek',
  'pastMonth',
  'pastYear',
];

function loadSettings(): AppSettings {
  try {
    const saved = JSON.parse(
      localStorage.getItem(SETTINGS_STORAGE_KEY) || '{}'
    ) as Partial<AppSettings>;
    const pageSize = Number(saved.resultsPerPage);

    return {
      resultsPerPage: PAGE_SIZES.includes(pageSize)
        ? pageSize
        : DEFAULT_SETTINGS.resultsPerPage,
      language:
        typeof saved.language === 'string' &&
        LANGUAGES.includes(saved.language)
          ? saved.language
          : DEFAULT_SETTINGS.language,
      safeSearch:
        typeof saved.safeSearch === 'boolean'
          ? saved.safeSearch
          : DEFAULT_SETTINGS.safeSearch,
      dateRange:
        DATE_RANGES.includes(saved.dateRange as SearchFilters['dateRange'])
          ? (saved.dateRange as SearchFilters['dateRange'])
          : DEFAULT_SETTINGS.dateRange,
      aiOverviewAutoExpand:
        typeof saved.aiOverviewAutoExpand === 'boolean'
          ? saved.aiOverviewAutoExpand
          : DEFAULT_SETTINGS.aiOverviewAutoExpand,
      openLinksInNewTab:
        typeof saved.openLinksInNewTab === 'boolean'
          ? saved.openLinksInNewTab
          : DEFAULT_SETTINGS.openLinksInNewTab,
    };
  } catch (error) {
    console.warn('Could not load JSearch settings:', error);
    return DEFAULT_SETTINGS;
  }
}

/*
 * ============================================================
 * PROVIDER
 * ============================================================
 */

interface SearchProviderProps {
  children: ReactNode;
}


export const SearchProvider:
  React.FC<SearchProviderProps> = ({
    children,
  }) => {

  /*
   * ==========================================================
   * SEARCH STATE
   * ==========================================================
   */

  const [query, setQuery] =
    useState<string>('');

  const [searchResponse, setSearchResponse] =
    useState<SearchResponse | null>(null);

  const [results, setResults] =
    useState<SearchResult[]>([]);

  const [loading, setLoading] =
    useState<boolean>(false);

  const searchRequestId = useRef(0);

  const [error, setError] =
    useState<string | null>(null);


  /*
   * ==========================================================
   * PAGINATION
   * ==========================================================
   */

  const [currentPage, setCurrentPage] =
    useState<number>(1);

  /*
   * ==========================================================
   * CATEGORY
   * ==========================================================
   */

  const [category, setCategory] =
    useState<CategoryTab>('all');


  /*
   * ==========================================================
   * FILTERS
   * ==========================================================
   */

  const [filters, setFilters] =
    useState<SearchFilters>(
      () => {
        const saved = loadSettings();
        return {
          ...DEFAULT_FILTERS,
          safeSearch: saved.safeSearch,
          dateRange: saved.dateRange,
          language: saved.language,
        };
      }
    );

  const [settings, setSettings] =
    useState<AppSettings>(loadSettings);

  const resultsPerPage = settings.resultsPerPage;

  const previousSearchSettings = useRef({
    resultsPerPage,
    safeSearch: filters.safeSearch,
    language: filters.language,
    dateRange: filters.dateRange,
  });

  const [history, setHistory] =
    useState<SearchHistoryItem[]>([]);


  /*
   * ==========================================================
   * BACKEND HEALTH
   * ==========================================================
   */

  const [backendHealth, setBackendHealth] =
    useState<BackendHealth>({
      isConnected: false,

      message:
        'Checking search service...',

      url:
        'http://localhost:8081/api',

      liveWebSearchProviderConfigured: false,

      liveWebSearchProvider: 'Checking...',
    });


  /*
   * ==========================================================
   * BACKEND HEALTH CHECK
   * ==========================================================
   */

  const refreshBackendHealth =
    useCallback(async (): Promise<BackendHealth> => {

      try {

        const health =
          await checkBackendHealth();

        setBackendHealth(
          health
        );
        return health;

      } catch (error) {

        console.error(
          'Backend health check failed:',
          error
        );

        const unavailable = {

          isConnected: false,

          message:
            'Backend Offline',

          url:
            'http://localhost:8081/api',

          liveWebSearchProviderConfigured: false,

          liveWebSearchProvider: 'Unavailable',

        };

        setBackendHealth(unavailable);
        return unavailable;

      }

    }, []);

    const updateSettings =
      useCallback((updates: Partial<AppSettings>) => {
        setSettings((current) => {
          const next = { ...current, ...updates };
          try {
            localStorage.setItem(
              SETTINGS_STORAGE_KEY,
              JSON.stringify(next)
            );
          } catch (error) {
            console.warn('Could not save JSearch settings:', error);
          }
          return next;
        });

        setFilters((current) => ({
          ...current,
          ...(updates.safeSearch !== undefined
            ? { safeSearch: updates.safeSearch }
            : {}),
          ...(updates.dateRange !== undefined
            ? { dateRange: updates.dateRange }
            : {}),
          ...(updates.language !== undefined
            ? { language: updates.language }
            : {}),
        }));
      }, []);

    const deleteHistoryItem =
      useCallback(async (id: string) => {
        await deleteSearchHistoryItem(id);
        setHistory((current) => current.filter((item) => item.id !== id));
      }, []);

    const clearHistory =
      useCallback(async () => {
        await clearAllSearchHistory();
        setHistory([]);
      }, []);


  /*
   * ==========================================================
   * INITIAL HEALTH CHECK
   * ==========================================================
   */

  useEffect(() => {

    refreshBackendHealth();

  }, [
    refreshBackendHealth,
  ]);

  useEffect(() => {
    void fetchSearchHistory()
      .then(setHistory)
      .catch((error: unknown) => {
        console.error('Could not load search history:', error);
      });
  }, []);


  /*
   * ==========================================================
   * PERIODIC HEALTH CHECK
   * ==========================================================
   *
   * Check backend every 30 seconds.
   *
   */

  useEffect(() => {

    const interval =
      window.setInterval(() => {

        refreshBackendHealth();

      }, 30000);


    return () => {

      window.clearInterval(
        interval
      );

    };

  }, [
    refreshBackendHealth,
  ]);


  /*
   * ==========================================================
   * EXECUTE SEARCH
   * ==========================================================
   */

  const executeSearch =
    useCallback(
      async (
        searchQuery?: string,
        page?: number,
        categoryOverride?: CategoryTab
      ) => {

        /*
         * Get final query.
         */

        const finalQuery =
          (
            searchQuery ??
            query
          ).trim();

        const requestId = ++searchRequestId.current;

        /*
         * Don't search empty query.
         */

        if (!finalQuery) {

          setSearchResponse(null);

          setResults([]);

          setError(null);
          setLoading(false);

          return;

        }


        /*
         * Get page.
         */

        const finalPage =
          page ??
          currentPage;

        const finalCategory =
          categoryOverride ??
          category;


        /*
         * Update query if supplied.
         */

        if (
          searchQuery !== undefined
        ) {

          setQuery(
            finalQuery
          );

        }


        /*
         * Start loading.
         */

        setLoading(true);

        setError(null);


        try {

          /*
           * Call the real Spring Boot
           * search backend.
           */

          const response =
            await fetchSearchResults(

              finalQuery,

              finalPage,

              resultsPerPage,

              finalCategory,

              filters.safeSearch,

              filters.language,

              filters.dateRange

            );

          if (requestId !== searchRequestId.current) return;

          /*
           * Store response.
           */

          setSearchResponse(
            response
          );


          /*
           * Store results.
           */

          setResults(
            response.results || []
          );


          /*
           * Update page.
           */

          setCurrentPage(
            response.currentPage ||
            finalPage
          );


          /*
           * Save search history.
           */

          void addSearchHistory(
            finalQuery,
            finalCategory,
            response.totalResults || 0
          ).then((historyItem) => {
            if (requestId !== searchRequestId.current) return;
            setHistory((current) => [
              historyItem,
              ...current.filter(
                (item) =>
                  item.query.toLowerCase() !==
                  finalQuery.toLowerCase()
              ),
            ]);
          }).catch((historyError: unknown) => {
            console.warn('Could not save search history:', historyError);
          });

          void refreshBackendHealth();

        } catch (error) {

          if (requestId !== searchRequestId.current) return;

          console.error(
            'Search failed:',
            error
          );


          /*
           * Show error.
           */

          setError(
            'Unable to load search results. Please try again.'
          );

          /*
           * Check backend immediately.
           */

          void refreshBackendHealth();

        } finally {

          if (requestId === searchRequestId.current) {
            setLoading(false);
          }

        }

      },

      [
        query,
        currentPage,
        settings.resultsPerPage,
        category,
        filters.safeSearch,
        filters.language,
        filters.dateRange,
        refreshBackendHealth,
      ]
    );


  /*
   * ==========================================================
   * CLEAR SEARCH
   * ==========================================================
   */

  const clearSearch =
    useCallback(() => {

      searchRequestId.current += 1;
      setQuery('');

      setSearchResponse(null);

      setResults([]);

      setError(null);

      setCurrentPage(1);
      setLoading(false);

    }, []);


  /*
   * ==========================================================
   * RESET PAGE WHEN CATEGORY CHANGES
   * ==========================================================
   */

  useEffect(() => {

    setCurrentPage(1);

  }, [
    category,
  ]);


  /*
   * ==========================================================
   * RESET PAGE WHEN RESULT SIZE CHANGES
   * ==========================================================
   */

  useEffect(() => {
    const current = {
      resultsPerPage,
      safeSearch: filters.safeSearch,
      language: filters.language,
      dateRange: filters.dateRange,
    };
    const previous = previousSearchSettings.current;
    if (
      previous.resultsPerPage === current.resultsPerPage &&
      previous.safeSearch === current.safeSearch &&
      previous.language === current.language &&
      previous.dateRange === current.dateRange
    ) {
      return;
    }

    previousSearchSettings.current = current;
    setCurrentPage(1);
    if (query.trim()) {
      void executeSearch(query, 1);
    }
  }, [
    resultsPerPage,
    filters.safeSearch,
    filters.language,
    filters.dateRange,
    query,
    executeSearch,
  ]);


  /*
   * ==========================================================
   * CONTEXT VALUE
   * ==========================================================
   */

  const value:
    SearchContextType = {

      query,

      setQuery,

      searchResponse,

      results,

      loading,

      error,

      currentPage,

      setCurrentPage,

      resultsPerPage,

      category,

      setCategory,

      filters,

      setFilters,

      history,

      deleteHistoryItem,

      clearHistory,

      settings,

      updateSettings,

      backendHealth,

      refreshBackendHealth,

      executeSearch,

      clearSearch,

    };


  /*
   * ==========================================================
   * PROVIDER
   * ==========================================================
   */

  return (

    <SearchContext.Provider value={value}> {children} </SearchContext.Provider>

  );

};


/*
 * ============================================================
 * useSearch HOOK
 * ============================================================
 */

export const useSearch = () => {

  const context =
    useContext(
      SearchContext
    );


  if (!context) {

    throw new Error(
      'useSearch must be used inside SearchProvider'
    );

  }


  return context;

};
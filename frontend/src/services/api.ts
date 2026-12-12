import axios, { AxiosInstance } from 'axios';

import {
  SearchResponse,
  AutoCompleteItem,
  SearchHistoryItem,
  CategoryTab,
  SearchResult,
  SearchFilters,
} from '../types/search';

import { TRENDING_SEARCHES } from '../utils/mockData';

/*
 * ============================================================
 * BACKEND CONFIGURATION
 * ============================================================
 *
 * IMPORTANT:
 *
 * React must NOT directly call the Spring Boot backend.
 *
 * Browser:
 *
 * http://localhost:3000
 *
 * Express:
 *
 * http://localhost:3000/api
 *
 * Express then communicates with:
 *
 * http://localhost:8081/api
 *
 * This avoids CORS problems and keeps the JSearch API key
 * safely on the Express server.
 *
 */

const API_BASE_URL = '/api';


/*
 * ============================================================
 * AXIOS CLIENT
 * ============================================================
 */

export const apiClient: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,

  timeout: 10000,

  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json',
  },
});

const inFlightSearches = new Map<string, Promise<SearchResponse>>();

/*
 * ============================================================
 * LOCAL SEARCH HISTORY
 * ============================================================
 *
 * Used only for frontend history functionality.
 *
 */

function isSearchHistoryItem(value: unknown): value is SearchHistoryItem {
  if (typeof value !== 'object' || value === null) return false;
  const item = value as Partial<SearchHistoryItem>;
  const categories: CategoryTab[] = [
    'all',
    'ai',
    'images',
    'news',
    'videos',
    'shopping',
    'code',
    'academic',
  ];
  return (
    typeof item.id === 'string' &&
    typeof item.query === 'string' &&
    item.query.trim().length > 0 &&
    typeof item.timestamp === 'string' &&
    Number.isFinite(Date.parse(item.timestamp)) &&
    typeof item.category === 'string' &&
    categories.includes(item.category as CategoryTab) &&
    typeof item.resultsCount === 'number' &&
    Number.isFinite(item.resultsCount)
  );
}

let localHistory: SearchHistoryItem[] = (() => {
  try {
    const saved =
      localStorage.getItem('jsearch_history');

    if (!saved) return [];
    const parsed: unknown = JSON.parse(saved);
    return Array.isArray(parsed)
      ? parsed.filter(isSearchHistoryItem)
      : [];

  } catch {
    return [];
  }
})();


const saveLocalHistory = (
  items: SearchHistoryItem[]
) => {

  localHistory = items;

  try {
    localStorage.setItem(
      'jsearch_history',
      JSON.stringify(items)
    );

  } catch (error) {
    console.warn('Could not persist search history in this browser:', error);
  }
};


/*
 * ============================================================
 * HELPER — DISPLAY URL
 * ============================================================
 */

function getDisplayUrl(
  url: string
): string {

  try {

    const parsed =
      new URL(url);

    return parsed.hostname +
      parsed.pathname;

  } catch {

    return url;
  }
}


/*
 * ============================================================
 * HELPER — BACKEND RESULT → FRONTEND RESULT
 * ============================================================
 *
 * Backend currently returns:
 *
 * {
 *   id,
 *   title,
 *   url,
 *   snippet,
 *   score,
 *   highlightedSnippet
 * }
 *
 * Our frontend expects a richer SearchResult.
 *
 */

function mapBackendResult(
  result: SearchResult
): SearchResult {

  return {

    ...result,

    id: String(
      result.id
    ),

    title:
      result.title ||
      'Untitled',

    url:
      result.url ||
      '#',

    displayUrl:
      result.displayUrl ||
      getDisplayUrl(
        result.url || ''
      ),

    snippet:
      result.snippet ||
      '',

    /*
     * The backend may provide
     * highlightedSnippet.
     *
     * We'll preserve it even though
     * the current SearchResult interface
     * doesn't require it yet.
     */

    highlightedSnippet:
      result.highlightedSnippet ||
      result.snippet ||
      '',

    category:
      result.category || 'all',

    favicon:
      result.url
        ? `https://www.google.com/s2/favicons?domain=${encodeURIComponent(
            result.url
          )}&sz=32`
        : undefined,

    tags: result.tags || [],
  };
}


/*
 * ============================================================
 * HEALTH CHECK
 * ============================================================
 *
 * Browser:
 *
 * /api/health
 *
 * Express:
 *
 * http://localhost:3000/api/health
 *
 */

export async function checkBackendHealth(): Promise<{
  isConnected: boolean;
  message: string;
  url: string;
  liveWebSearchProviderConfigured: boolean;
  liveWebSearchProvider: string;
}> {

  try {

    const response = await apiClient.get(
      '/health',
      {
        timeout: 2500,
      }
    );

    const data = response.data;
    const isConnected =
      response.status === 200 &&
      data?.searchServiceConnected === true;

      return {

        isConnected,

        message: isConnected
          ? 'Search service connected'
          : 'Search service unavailable',

        url:
          data?.searchServiceUrl ||
          apiClient.defaults.baseURL ||
          API_BASE_URL,

        liveWebSearchProviderConfigured:
          data?.liveWebSearchProviderConfigured === true,

        liveWebSearchProvider:
          typeof data?.liveWebSearchProvider === 'string'
            ? data.liveWebSearchProvider
            : 'Unavailable',
      };

  } catch (error) {

    console.warn(
      'Backend health check failed:',
      error
    );

    return {

      isConnected: false,

      message:
        'Backend Offline',

      url:
        apiClient.defaults.baseURL ||
        API_BASE_URL,

      liveWebSearchProviderConfigured: false,

      liveWebSearchProvider: 'Unavailable',
    };
  }
}


/*
 * ============================================================
 * SEARCH
 * ============================================================
 *
 * Browser endpoint:
 *
 * GET /api/search
 *
 * Express internally calls:
 *
 * GET http://localhost:8081/api/v1/search
 *
 * Example browser request:
 *
 * /api/search?q=java&page=0&limit=10
 *
 */

export function fetchSearchResults(

  query: string,

  page: number = 1,

  limit: number = 10,

  category: CategoryTab = 'all',

  safeSearch: boolean = true,

  language: string = 'en',

  dateRange: SearchFilters['dateRange'] = 'any'

): Promise<SearchResponse> {
  const key = JSON.stringify([
    query,
    page,
    limit,
    category,
    safeSearch,
    language,
    dateRange,
  ]);
  const inFlight = inFlightSearches.get(key);
  if (inFlight) return inFlight;

  const request = fetchSearchResultsUncached(
    query,
    page,
    limit,
    category,
    safeSearch,
    language,
    dateRange
  );
  const sharedRequest = request.finally(() => {
    if (inFlightSearches.get(key) === sharedRequest) {
      inFlightSearches.delete(key);
    }
  });
  inFlightSearches.set(key, sharedRequest);
  return sharedRequest;
}

async function fetchSearchResultsUncached(
  query: string,
  page: number,
  limit: number,
  category: CategoryTab,
  safeSearch: boolean,
  language: string,
  dateRange: SearchFilters['dateRange']
): Promise<SearchResponse> {

  /*
   * Frontend pages are treated as 1-based.
   *
   * Backend currently expects 0-based pages.
   */

  const backendPage =
    Math.max(
      page - 1,
      0
    );


  try {

    /*
     * IMPORTANT:
     *
     * Do NOT call /v1/search here.
     *
     * That would make the browser call Spring Boot
     * directly and cause a CORS error.
     *
     * Instead call Express:
     *
     * /api/search
     */

    const response =
      await apiClient.get<
        SearchResponse & { tookMs?: number }
      >(
        '/search',
        {
          params: {

            q:
              query,

            page:
              backendPage,

            limit:
              limit,

            category,

            safeSearch,

            language,

            dateRange,

          },
        }
      );


    const backendData =
      response.data;


    /*
     * Convert backend results
     * into our frontend format.
     */

    const results:
      SearchResult[] =
        (backendData.results || [])
          .map(
            mapBackendResult
          );


    /*
     * Calculate total pages.
     */

    const totalResults =
      Number(
        backendData.totalResults || 0
      );


    const totalPages =
      Math.max(
        Math.ceil(
          totalResults / limit
        ),
        1
      );


    /*
     * Backend returns milliseconds.
     *
     * Frontend expects seconds.
     *
     * Example:
     *
     * 886 ms → 0.886 seconds
     */

    const searchTimeSeconds =
      Number(
        backendData.tookMs || 0
      ) / 1000;


    return {

      query:
        backendData.query ||
        query,

      queryLogId:
        backendData.queryLogId ??
        null,

      totalResults,

      searchTimeSeconds,

      currentPage:
        page,

      totalPages,

      resultsPerPage:
        limit,

      results,

      relatedSearches:
        backendData.relatedSearches || [],

      knowledgeGraph:
        backendData.knowledgeGraph,

      aiOverview:
        backendData.aiOverview,

      spellingCorrection:
        backendData.spellingCorrection,

    };

  } catch (error) {

    console.error(
      'JSearch backend search failed:',
      error
    );
    throw error;
  }
}


/*
 * ============================================================
 * AUTOCOMPLETE
 * ============================================================
 *
 * Browser endpoint:
 *
 * GET /api/autocomplete?q=java
 *
 * Express internally communicates with
 * the Spring Boot backend.
 *
 * Current backend response:
 *
 * [
 *   "java",
 *   "javascript",
 *   "java spring boot"
 * ]
 *
 * Frontend expects:
 *
 * [
 *   {
 *     id: "...",
 *     query: "...",
 *     type: "suggestion"
 *   }
 * ]
 *
 */

export async function fetchAutocomplete(

  query: string

): Promise<AutoCompleteItem[]> {


  /*
   * Empty search box:
   *
   * Show trending searches.
   */

  if (
    !query ||
    query.trim().length === 0
  ) {

    return TRENDING_SEARCHES;

  }


  try {

    /*
     * IMPORTANT:
     *
     * Do NOT call /v1/autocomplete.
     *
     * Use the Express proxy instead.
     */

    const response =
      await apiClient.get(
        '/autocomplete',
        {
          params: {

            q:
              query.trim(),

          },

        }
      );


    const data =
      response.data;


    /*
     * Backend currently returns
     * an array of strings.
     */

    if (
      Array.isArray(data)
    ) {

      return data

        .map(
          (
            item: any,
            index: number
          ): AutoCompleteItem => {

            /*
             * In case backend eventually
             * returns objects, support that too.
             */

            if (
              typeof item ===
                'object' &&
              item !== null
            ) {

              return {

                id:
                  String(
                    item.id ??
                    `backend-${index}`
                  ),

                query:
                  item.query ??
                  item.term ??
                  '',

                type:
                  item.type ??
                  'suggestion',

                category:
                  item.category,

              };

            }


            /*
             * Current backend:
             *
             * "java"
             */

            return {

              id:
                `backend-${index}-${item}`,

              query:
                String(item),

              type:
                'suggestion',

            };

          }

        )

        .filter(
          (
            item: AutoCompleteItem
          ) =>
            item.query.trim()
              .length > 0
        )

        .slice(
          0,
          8
        );

    }


    return [];

  } catch (error) {

    console.warn(
      'Autocomplete backend unavailable:',
      error
    );


    /*
     * ========================================================
     * FRONTEND FALLBACK
     * ========================================================
     *
     * We keep the existing UX.
     *
     */

    const clean =
      query
        .trim()
        .toLowerCase();


    /*
     * History matches.
     */

    const historyMatches:
      AutoCompleteItem[] =
        localHistory

          .filter(
            (item) =>
              item.query
                .toLowerCase()
                .includes(clean)
          )

          .slice(
            0,
            3
          )

          .map(
            (item) => ({

              id:
                `history-${item.id}`,

              query:
                item.query,

              type:
                'history',

              category:
                item.category,

            })
          );


    /*
     * Trending matches.
     */

    const trendingMatches:
      AutoCompleteItem[] =
        TRENDING_SEARCHES

          .filter(
            (item) =>
              item.query
                .toLowerCase()
                .includes(clean)
          );


    /*
     * Dynamic suggestions.
     */

    const dynamicSuggestions:
      AutoCompleteItem[] = [

        {

          id:
            'suggestion-1',

          query:
            `${query} tutorial`,

          type:
            'suggestion',

        },

        {

          id:
            'suggestion-2',

          query:
            `${query} documentation`,

          type:
            'suggestion',

        },

        {

          id:
            'suggestion-3',

          query:
            `${query} examples`,

          type:
            'suggestion',

        },

        {

          id:
            'suggestion-4',

          query:
            `${query} vs alternatives`,

          type:
            'suggestion',

        },

      ];


    /*
     * Combine everything.
     */

    const combined = [

      ...historyMatches,

      ...trendingMatches,

      ...dynamicSuggestions,

    ];


    /*
     * Remove duplicates.
     */

    const seen =
      new Set<string>();


    return combined

      .filter(
        (item) => {

          const lower =
            item.query
              .toLowerCase();

          if (
            seen.has(lower)
          ) {

            return false;

          }

          seen.add(lower);

          return true;

        }
      )

      .slice(
        0,
        8
      );

  }

}


/*
 * ============================================================
 * SEARCH HISTORY
 * ============================================================
 *
 * These remain frontend-local for now.
 *
 * We haven't built a backend history
 * service yet.
 *
 */


/**
 * Get search history
 */

export async function fetchSearchHistory():
  Promise<SearchHistoryItem[]> {

  /*
   * Search history is private to this browser.
   */

  return [...localHistory];

}


/**
 * Add search history
 */

export async function addSearchHistory(

  query: string,

  category: CategoryTab,

  resultsCount: number

): Promise<SearchHistoryItem> {

  const newItem:
    SearchHistoryItem = {

      id:
        `hist-${Date.now()}-${Math.random()
          .toString(36)
          .substring(2, 7)}`,

      query,

      timestamp:
        new Date().toISOString(),

      category,

      resultsCount,

    };


  /*
   * Remove previous instance
   * of same query.
   */

  const filtered =
    localHistory.filter(
      (item) =>
        item.query
          .toLowerCase() !==
        query.toLowerCase()
    );


  /*
   * Put newest search first.
   */

  saveLocalHistory([

    newItem,

    ...filtered,

  ]);


  return newItem;

}


/**
 * Delete one history item
 */

export async function deleteSearchHistoryItem(

  id: string

): Promise<boolean> {

  const updated =
    localHistory.filter(
      (item) =>
        item.id !== id
    );

  const wasDeleted = updated.length !== localHistory.length;

  saveLocalHistory(
    updated
  );

  return wasDeleted;

}


/**
 * Clear all history
 */

export async function trackClick(
    queryLogId: number,
    documentId: number,
    position: number
) {
    const response = await fetch("/api/click", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify({
            queryLogId,
            documentId,
            position,
        }),
        keepalive: true,
    });

    if (!response.ok) {
        throw new Error(`Click tracking failed: ${response.status}`);
    }

    return response.json();
}

export async function clearAllSearchHistory():

  Promise<boolean> {

  saveLocalHistory([]);

  return true;

}
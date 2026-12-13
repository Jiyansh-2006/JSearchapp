import React, { useEffect } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { motion } from 'motion/react';
import { Layers, RefreshCw, AlertCircle, Search } from 'lucide-react';

import { SearchBar } from '../components/search/SearchBar';
import { CategoryTabs } from '../components/search/CategoryTabs';
import { AIOverviewCard } from '../components/search/AIOverviewCard';
import { AIChatPanel } from '../components/search/AIChatPanel';
import { ResultCard } from '../components/search/ResultCard';
import { MusicQuickLinks } from '../components/search/MusicQuickLinks';
import { KnowledgePanel } from '../components/search/KnowledgePanel';
import { ImageGrid } from '../components/search/ImageGrid';
import { NewsCard } from '../components/search/NewsCard';
import { VideoCard } from '../components/search/VideoCard';
import { CodeCard } from '../components/search/CodeCard';
import { AcademicCard } from '../components/search/AcademicCard';
import { Pagination } from '../components/search/Pagination';

import { LoadingSkeleton } from '../components/ui/LoadingSkeleton';
import { EmptyState } from '../components/ui/EmptyState';
import { SEOHead } from '../components/layout/SEOHead';

import { useSearch } from '../context/SearchContext';

import { formatNumber } from '../utils/formatters';
import { CategoryTab } from '../types/search';

const SEARCH_CATEGORIES: CategoryTab[] = [
  'all',
  'ai',
  'images',
  'news',
  'videos',
  'shopping',
  'code',
  'academic',
];

export const ResultsPage: React.FC = () => {

  const [searchParams] =
    useSearchParams();

  const navigate =
    useNavigate();


  /*
   * Query from URL
   *
   * Example:
   * /search?q=java
   */

  const queryParam =
    searchParams.get('q') || '';

  const requestedPage = Math.max(
    1,
    parseInt(searchParams.get('page') || '1', 10) || 1
  );

  const categoryParam =
    searchParams.get('category');

  const requestedCategory =
    SEARCH_CATEGORIES.includes(categoryParam as CategoryTab)
      ? (categoryParam as CategoryTab)
      : 'all';

  /*
   * ============================================================
   * SEARCH CONTEXT
   * ============================================================
   *
   * These names match our CURRENT SearchContext.tsx.
   */

  const {
    query,

    setQuery,

    category,

    setCategory,

    currentPage,

    setCurrentPage,

    searchResponse,

    results,

    loading,

    error,

    executeSearch,

    settings,

  } = useSearch();


  /*
   * ============================================================
   * INITIAL SEARCH
   * ============================================================
   *
   * When user opens:
   *
   * /search?q=java
   *
   * execute the search automatically.
   */

  useEffect(() => {
    const cleanQuery = queryParam.trim();
    if (!cleanQuery) return;

    const categoryChanged = category !== requestedCategory;
    if (categoryChanged) setCategory(requestedCategory);

    if (
      cleanQuery !== query.trim() ||
      categoryChanged ||
      requestedPage !== currentPage
    ) {
      void executeSearch(cleanQuery, requestedPage, requestedCategory);
    }
  }, [
    queryParam,
    categoryParam,
    requestedPage,
    category,
    query,
    currentPage,
    requestedCategory,
    setCategory,
    executeSearch,
  ]);


  /*
   * ============================================================
   * HANDLE NEW SEARCH
   * ============================================================
   */

  const handleSearchNewQuery = async (
    newQuery: string
  ) => {

    const cleanQuery =
      newQuery.trim();


    if (!cleanQuery) {
      return;
    }


    /*
     * Update URL.
     */

    navigate(
      `/search?q=${encodeURIComponent(cleanQuery)}&category=${category}`
    );


    /*
     * Execute backend search.
     */

    await executeSearch(
      cleanQuery,
      1
    );

  };


  /*
   * ============================================================
   * HANDLE CATEGORY CHANGE
   * ============================================================
   */

  const handleCategoryChange = (
    newCategory: typeof category
  ) => {

    setCategory(
      newCategory
    );

    /*
     * Start from page 1 whenever
     * category changes.
     */

    setCurrentPage(1);

    const activeQuery = query || queryParam;
    if (activeQuery.trim()) {
      navigate(
        `/search?q=${encodeURIComponent(activeQuery.trim())}&category=${newCategory}`
      );
    }

    void executeSearch(
      activeQuery,
      1,
      newCategory
    );

  };


  /*
   * ============================================================
   * HANDLE PAGE CHANGE
   * ============================================================
   */

  const handlePageChange = async (
    newPage: number
  ) => {

    setCurrentPage(
      newPage
    );

    const activeQuery = query || queryParam;
    navigate(
      `/search?q=${encodeURIComponent(activeQuery)}&category=${category}&page=${newPage}`
    );

    /*
     * Execute the same search on
     * the requested page.
     */

    await executeSearch(
      query || queryParam,
      newPage
    );

  };


  /*
   * ============================================================
   * HANDLE RETRY
   * ============================================================
   */

  const handleRetry = async () => {

    await executeSearch(
      query || queryParam,
      currentPage
    );

  };


  /*
   * ============================================================
   * FOLLOW-UP SEARCH
   * ============================================================
   */

  const handleFollowUpClick = (
    followUpQuery: string
  ) => {

    handleSearchNewQuery(
      followUpQuery
    );

  };


  /*
   * ============================================================
   * RESULT COUNT
   * ============================================================
   */

  const totalResults =
    searchResponse?.totalResults ??
    results.length;


  /*
   * ============================================================
   * SEARCH TIME
   * ============================================================
   *
   * Your backend currently returns tookMs.
   *
   * If searchTimeSeconds exists, use it.
   * Otherwise convert tookMs to seconds.
   */

  const searchTimeSeconds =
    searchResponse?.searchTimeSeconds ??
    (
      (searchResponse as any)?.tookMs != null
        ? (
            (searchResponse as any).tookMs /
            1000
          ).toFixed(3)
        : '0.000'
    );


  /*
   * ============================================================
   * PAGINATION
   * ============================================================
   */

  const page =
    searchResponse?.currentPage ??
    currentPage ??
    1;


  const resultsPerPage =
    searchResponse?.resultsPerPage ??
    10;


  const calculatedTotalPages =
    Math.max(
      1,
      Math.ceil(
        totalResults /
        resultsPerPage
      )
    );


  const totalPages =
    searchResponse?.totalPages ??
    calculatedTotalPages;


  /*
   * ============================================================
   * FINAL RESULTS
   * ============================================================
   */

  const displayedResults =
    searchResponse?.results ??
    results ??
    [];

  const hasAIOverview = Boolean(searchResponse?.aiOverview);
  const seoQuery = queryParam.trim() || query.trim();


  return (

    <div
      className="
        min-h-screen
        pb-16
      "
    >
      <SEOHead
        title={seoQuery ? `${seoQuery} - Search Results | JSearch` : 'Search Results | JSearch'}
        description={seoQuery
          ? `Search results for ${seoQuery} on JSearch.`
          : 'Search web pages, images, news, videos, code, and academic papers.'}
        path="/search"
        noIndex
      />


      {/* =====================================================
          TOP SEARCH BAR
          ===================================================== */}

      <div
        className="
          sticky
          top-16
          z-30
          bg-white/95
          dark:bg-gray-900/95
          backdrop-blur-md
          border-b
          border-gray-200/80
          dark:border-gray-800/80
          py-3
          px-4
          shadow-sm
        "
      >

        <div
          className="
            max-w-7xl
            mx-auto
            flex
            items-center
            justify-between
            gap-4
          "
        >

          <SearchBar
            initialQuery={queryParam}
            onSearch={
              handleSearchNewQuery
            }
            variant="compact"
          />

        </div>

      </div>


      {/* =====================================================
          CATEGORY TABS
          ===================================================== */}

      <CategoryTabs
        activeTab={category}
        onTabChange={
          handleCategoryChange
        }
      />


      {/* =====================================================
          MAIN CONTENT
          ===================================================== */}

      <main
        className="
          max-w-7xl
          mx-auto
          px-4
          sm:px-6
          lg:px-8
          pt-6
        "
      >


        {category === 'ai' && !searchResponse && !loading && !error && (
          <div className="mx-auto my-4 max-w-3xl">
            <AIChatPanel />
          </div>
        )}

        {/* ===================================================
            LOADING
            =================================================== */}

        {loading && (
          <LoadingSkeleton />
        )}


        {/* ===================================================
            ERROR
            =================================================== */}

        {error && !loading && (

          <div
            className="
              my-8
              p-6
              bg-red-50
              dark:bg-red-950/40
              border
              border-red-200
              dark:border-red-800
              rounded-3xl
              text-center
              space-y-3
            "
          >

            <AlertCircle
              className="
                w-8
                h-8
                text-red-500
                mx-auto
              "
            />


            <h3
              className="
                text-lg
                font-bold
                text-red-700
                dark:text-red-400
              "
            >
              Search Error
            </h3>


            <p
              className="
                text-sm
                text-red-600
                dark:text-red-300
                max-w-md
                mx-auto
              "
            >
              {error}
            </p>


            <button
              onClick={
                handleRetry
              }
              className="
                px-4
                py-2
                rounded-xl
                bg-red-600
                hover:bg-red-700
                text-white
                font-semibold
                text-xs
                transition-colors
                inline-flex
                items-center
                gap-1.5
              "
            >

              <RefreshCw
                className="
                  w-3.5
                  h-3.5
                "
              />

              <span>
                Retry Search
              </span>

            </button>

          </div>

        )}


        {/* ===================================================
            RESULTS
            =================================================== */}

        {!loading &&
          !error &&
          searchResponse && (

          <div>


            {/* ===============================================
                SEARCH METADATA
                =============================================== */}

            <div
              className="
                flex
                items-center
                justify-between
                text-xs
                text-gray-500
                dark:text-gray-400
                mb-4
                pb-2
                border-b
                border-gray-100
                dark:border-gray-800
              "
            >

              <span>

                About{' '}

                <strong
                  className="
                    font-semibold
                    text-gray-800
                    dark:text-gray-200
                  "
                >
                  {formatNumber(
                    totalResults
                  )}
                </strong>

                {' '}results (

                {searchTimeSeconds}

                {' '}seconds)

              </span>

            </div>


            {/* ===============================================
                EMPTY RESULTS
                =============================================== */}

            {category !== 'ai' && displayedResults.length === 0 &&
              !hasAIOverview && (

              <EmptyState
                query={
                  searchResponse.query
                }
                onSuggestionClick={
                  handleSearchNewQuery
                }
              />

            )}


            {/* ===============================================
                RESULTS LAYOUT
                =============================================== */}

            {(displayedResults.length > 0 ||
              hasAIOverview || category === 'ai') && (

              <div
                className="
                  grid
                  grid-cols-1
                  lg:grid-cols-12
                  gap-8
                  items-start
                "
              >


                {/* =========================================
                    MAIN RESULTS
                    ========================================= */}

                <div
                  className={
                    searchResponse.knowledgeGraph
                      ? 'lg:col-span-8 space-y-4'
                      : 'lg:col-span-12 space-y-4'
                  }
                >


                  {/* =======================================
                      AI OVERVIEW
                      ======================================= */}

                  {category === 'ai' && (
                    <AIChatPanel initialPrompt={queryParam ? searchResponse.query : ''} />
                  )}

                  {category !== 'ai' && searchResponse.aiOverview && (

                    <AIOverviewCard
                      overview={
                        searchResponse.aiOverview
                      }

                      query={
                        searchResponse.query
                      }

                      autoExpand={
                        settings.aiOverviewAutoExpand
                      }

                      openInNewTab={
                        settings.openLinksInNewTab
                      }

                      onFollowUpClick={
                        handleFollowUpClick
                      }
                    />

                  )}


                  {/* =======================================
                      ALL
                      ======================================= */}

                  {category === 'all' && (

                    <div
                      className="
                        space-y-4
                      "
                    >

                      <MusicQuickLinks
                        query={searchResponse.query}
                        context={[
                          searchResponse.knowledgeGraph?.title,
                          searchResponse.knowledgeGraph?.description,
                          displayedResults[0]?.title,
                          displayedResults[0]?.snippet,
                        ].filter(Boolean).join(' ')}
                        openInNewTab={settings.openLinksInNewTab}
                      />

                      {displayedResults.map(
                        (result, index) => (

                          <motion.div
                            key={result.id}
                            initial={{
                              opacity: 0,
                              y: 8,
                            }}
                            animate={{
                              opacity: 1,
                              y: 0,
                            }}
                          >

                            <ResultCard
                              result={
                                result
                              }

                              queryLogId={
                                searchResponse?.queryLogId
                              }

                              position={
                                index + 1
                              }

                              openInNewTab={
                                settings.openLinksInNewTab
                              }
                            />

                          </motion.div>

                        )
                      )}

                    </div>

                  )}


                  {/* =======================================
                      AI
                      ======================================= */}

                  {category === 'ai' &&
                    displayedResults.length > 0 && (

                    <div
                      className="
                        space-y-4
                      "
                    >

                      <p
                        className="
                          text-xs
                          font-bold
                          uppercase
                          tracking-wider
                          text-gray-400
                          dark:text-gray-500
                        "
                      >
                        Primary Source
                        Web Documents
                      </p>


                      {displayedResults
                        .slice(0, 6)
                        .map(
                          (result, index) => (

                            <ResultCard
                              key={
                                result.id
                              }

                              result={
                                result
                              }

                              queryLogId={
                                searchResponse?.queryLogId
                              }

                              position={
                                index + 1
                              }

                              openInNewTab={
                                settings.openLinksInNewTab
                              }
                            />

                          )
                        )}

                    </div>

                  )}


                  {/* =======================================
                      SHOPPING
                      ======================================= */}

                  {category === 'shopping' && (
                    <div className="space-y-4">
                      <p className="text-sm text-gray-500 dark:text-gray-400">
                        These links open live marketplace searches. Prices and availability are determined by each store.
                      </p>
                      {displayedResults.map((result, index) => (
                        <ResultCard
                          key={result.id}
                          result={result}
                          queryLogId={searchResponse?.queryLogId}
                          position={index + 1}
                          openInNewTab={settings.openLinksInNewTab}
                        />
                      ))}
                    </div>
                  )}


                  {/* =======================================
                      IMAGES
                      ======================================= */}

                  {category === 'images' && (

                    <ImageGrid
                      results={
                        displayedResults
                      }
                      openInNewTab={
                        settings.openLinksInNewTab
                      }
                    />

                  )}


                  {/* =======================================
                      NEWS
                      ======================================= */}

                  {category === 'news' && (

                    <div
                      className="
                        space-y-4
                      "
                    >

                      {displayedResults.map(
                        (result) => (

                          <NewsCard
                            key={
                              result.id
                            }
                            result={
                              result
                            }
                            openInNewTab={
                              settings.openLinksInNewTab
                            }
                          />

                        )
                      )}

                    </div>

                  )}


                  {/* =======================================
                      VIDEOS
                      ======================================= */}

                  {category === 'videos' && (

                    <div
                      className="
                        space-y-4
                      "
                    >

                      {displayedResults.map(
                        (result) => (

                          <VideoCard
                            key={
                              result.id
                            }
                            result={
                              result
                            }
                            openInNewTab={
                              settings.openLinksInNewTab
                            }
                          />

                        )
                      )}

                    </div>

                  )}


                  {/* =======================================
                      CODE
                      ======================================= */}

                  {category === 'code' && (

                    <div
                      className="
                        space-y-4
                      "
                    >

                      {displayedResults.map(
                        (result) => (

                          <CodeCard
                            key={
                              result.id
                            }
                            result={
                              result
                            }
                            openInNewTab={
                              settings.openLinksInNewTab
                            }
                          />

                        )
                      )}

                    </div>

                  )}


                  {/* =======================================
                      ACADEMIC
                      ======================================= */}

                  {category === 'academic' && (

                    <div
                      className="
                        space-y-4
                      "
                    >

                      {displayedResults.map(
                        (result) => (

                          <AcademicCard
                            key={
                              result.id
                            }
                            result={
                              result
                            }
                            openInNewTab={
                              settings.openLinksInNewTab
                            }
                          />

                        )
                      )}

                    </div>

                  )}

                  {searchResponse.relatedSearches?.length > 0 && (
                    <section
                      aria-labelledby="related-searches-heading"
                      className="border-t border-gray-200/80 pt-5 dark:border-white/10"
                    >
                      <h2
                        id="related-searches-heading"
                        className="mb-3 flex items-center gap-2 text-sm font-semibold text-gray-800 dark:text-gray-100"
                      >
                        <Layers className="h-4 w-4 text-indigo-500" />
                        Related searches
                      </h2>
                      <div className="grid gap-2 sm:grid-cols-2">
                        {searchResponse.relatedSearches.map((term) => (
                          <button
                            key={term}
                            type="button"
                            onClick={() => handleSearchNewQuery(term)}
                            className="flex items-center justify-between rounded-xl border border-gray-200 bg-white px-3 py-2.5 text-left text-sm text-gray-700 transition hover:border-indigo-300 hover:bg-indigo-50/60 dark:border-white/10 dark:bg-white/5 dark:text-gray-200 dark:hover:border-indigo-400/40 dark:hover:bg-indigo-400/10"
                          >
                            <span>{term}</span>
                            <Search className="ml-3 h-4 w-4 shrink-0 text-gray-400" />
                          </button>
                        ))}
                      </div>
                    </section>
                  )}

                  {/* =======================================
                      PAGINATION
                      ======================================= */}

                  {totalPages > 1 && (

                    <Pagination
                      currentPage={
                        page
                      }

                      totalPages={
                        totalPages
                      }

                      onPageChange={
                        handlePageChange
                      }
                    />

                  )}

                </div>


                {/* =========================================
                    KNOWLEDGE PANEL
                    ========================================= */}

                {searchResponse.knowledgeGraph && (

                  <aside
                    className="
                      lg:col-span-4
                      space-y-6
                      sticky
                      top-36
                    "
                  >

                    <KnowledgePanel
                      entity={
                        searchResponse.knowledgeGraph
                      }

                      onTopicClick={
                        handleSearchNewQuery
                      }
                    />

                  </aside>

                )}

              </div>

            )}

          </div>

        )}

      </main>

    </div>

  );

};

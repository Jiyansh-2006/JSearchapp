import React, { useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import { motion } from 'motion/react';

import {
  TrendingUp,
  Sparkles,
  ArrowRight,
  Globe2,
  SlidersHorizontal,
} from 'lucide-react';

import { Logo } from '../components/search/Logo';
import { SearchBar } from '../components/search/SearchBar';
import { SEOHead } from '../components/layout/SEOHead';

import { useSearch } from '../context/SearchContext';

import {
  TRENDING_SEARCHES,
} from '../utils/mockData';


export const HomePage: React.FC = () => {

  const navigate = useNavigate();

  const {
    executeSearch,
    setCategory,
  } = useSearch();

  const websiteStructuredData = useMemo(() => {
    const origin = window.location.origin;
    return {
      '@context': 'https://schema.org',
      '@type': 'WebSite',
      name: 'JSearch',
      url: origin,
      description:
        'Search web pages, images, news, videos, music platforms, shopping links, and academic research.',
      potentialAction: {
        '@type': 'SearchAction',
        target: `${origin}/search?q={search_term_string}`,
        'query-input': 'required name=search_term_string',
      },
    };
  }, []);


  /*
   * ============================================================
   * HANDLE SEARCH
   * ============================================================
   */

  const handleSearch = async (
    query: string
  ) => {

    const cleanQuery =
      query.trim();


    /*
     * Don't search empty text.
     */

    if (!cleanQuery) {
      return;
    }


    /*
     * Execute the REAL Spring Boot
     * search.
     *
     * Our SearchContext expects:
     *
     * executeSearch(query, page)
     *
     * Page 1 is the first frontend page.
     */

    setCategory('all');
    await executeSearch(cleanQuery, 1, 'all');


    /*
     * Navigate to the search page.
     */

    navigate(
      `/search?q=${encodeURIComponent(cleanQuery)}&category=all`
    );

  };


  return (

    <div
      className="
        relative
        flex
        flex-col
        items-center
        justify-center
        min-h-[calc(100vh-8rem)]
        py-12
        px-4
        sm:px-6
        lg:px-8
      "
    >

      <SEOHead
        title="JSearch - Search the Web"
        description="Search web pages, images, news, videos, music platforms, shopping links, and academic research with JSearch."
        path="/"
        structuredData={websiteStructuredData}
      />

      {/* =====================================================
          BACKGROUND EFFECTS
          ===================================================== */}

      <div
        className="
          pointer-events-none
          absolute
          top-[-10%]
          left-[-10%]
          w-[50%]
          h-[50%]
          bg-indigo-900/20
          rounded-full
          blur-[140px]
          dark:block
          hidden
        "
      />

      <div
        className="
          pointer-events-none
          absolute
          bottom-[-10%]
          right-[-10%]
          w-[50%]
          h-[50%]
          bg-violet-900/20
          rounded-full
          blur-[140px]
          dark:block
          hidden
        "
      />


      {/* =====================================================
          HERO SECTION
          ===================================================== */}

      <motion.div

        initial={{
          opacity: 0,
          y: -20,
        }}

        animate={{
          opacity: 1,
          y: 0,
        }}

        transition={{
          duration: 0.4,
        }}

        className="
          w-full
          max-w-3xl
          text-center
          space-y-6
          z-10
        "
      >

        {/* =================================================
            LOGO
            ================================================= */}

        <Logo
          size="xl"
          showTagline={true}
        />


        {/* =================================================
            SEARCH BAR
            ================================================= */}

        <div className="pt-4">

          <SearchBar
            variant="large"
            onSearch={handleSearch}
            autoFocus={true}
          />

        </div>


        {/* =================================================
            TRENDING SEARCHES
            ================================================= */}

        <div
          className="
            pt-4
            flex
            flex-col
            items-center
          "
        >

          <div
            className="
              flex
              items-center
              gap-1.5
              text-xs
              font-bold
              uppercase
              tracking-wider
              text-slate-400
              mb-3
            "
          >

            <TrendingUp
              className="
                w-3.5
                h-3.5
                text-indigo-400
              "
            />

            <span>
              Explore Topics
            </span>

          </div>


          <div
            className="
              flex
              flex-wrap
              items-center
              justify-center
              gap-2
              max-w-xl
            "
          >

            {TRENDING_SEARCHES.map(
              (item) => (

                <button

                  key={item.id}

                  onClick={() =>
                    handleSearch(
                      item.query
                    )
                  }

                  className="
                    px-4
                    py-1.5
                    rounded-full
                    bg-white/80
                    dark:bg-white/5
                    text-xs
                    font-medium
                    text-slate-700
                    dark:text-slate-300
                    border
                    border-gray-200/80
                    dark:border-white/10
                    hover:border-indigo-400/50
                    hover:bg-white
                    dark:hover:bg-white/10
                    hover:text-indigo-600
                    dark:hover:text-indigo-400
                    transition-all
                    shadow-sm
                  "
                >

                  {item.query}

                </button>

              )
            )}

          </div>

        </div>


        <p className="pt-4 text-sm text-slate-500 dark:text-slate-400">
          Search the web, discover media, and explore topics from one place.
        </p>

      </motion.div>


      {/* =====================================================
          FEATURE CARDS
          ===================================================== */}

      <motion.div

        initial={{
          opacity: 0,
          y: 20,
        }}

        animate={{
          opacity: 1,
          y: 0,
        }}

        transition={{
          duration: 0.5,
          delay: 0.2,
        }}

        className="
          mt-16
          w-full
          max-w-5xl
          grid
          grid-cols-1
          md:grid-cols-3
          gap-4
          z-10
        "
      >


        {/* =================================================
            AI OVERVIEW
            ================================================= */}

        <div
          className="
            p-5
            rounded-2xl
            bg-white
            dark:bg-[#151518]
            border
            border-gray-200/80
            dark:border-white/10
            shadow-sm
            hover:border-indigo-500/30
            transition-all
            flex
            flex-col
            justify-between
            group
          "
        >

          <div>

            <div
              className="
                p-2.5
                w-fit
                rounded-xl
                bg-indigo-100
                dark:bg-indigo-950/60
                text-indigo-600
                dark:text-indigo-400
                mb-3
                group-hover:scale-105
                transition-transform
              "
            >

              <Sparkles
                className="w-5 h-5"
              />

            </div>


            <h4
              className="
                font-bold
                text-gray-900
                dark:text-white
                text-base
              "
            >
              AI Overviews
            </h4>


            <p
              className="
                mt-1
                text-xs
                text-slate-500
                dark:text-slate-400
                leading-relaxed
              "
            >
              Get concise, source-linked summaries alongside relevant search results.
            </p>

          </div>


          <span
            className="
              mt-4
              text-[11px]
              font-bold
              text-indigo-600
              dark:text-indigo-400
              flex
              items-center
              gap-1
            "
          >

            <span>
              Understand a topic faster
            </span>

            <ArrowRight
              className="
                w-3
                h-3
                group-hover:translate-x-1
                transition-transform
              "
            />

          </span>

        </div>


        {/* =================================================
            SPRING BOOT
            ================================================= */}

        <div
          className="
            p-5
            rounded-2xl
            bg-white
            dark:bg-[#151518]
            border
            border-gray-200/80
            dark:border-white/10
            shadow-sm
            hover:border-indigo-500/30
            transition-all
            flex
            flex-col
            justify-between
            group
          "
        >

          <div>

            <div
              className="
                p-2.5
                w-fit
                rounded-xl
                bg-violet-100
                dark:bg-violet-950/60
                text-violet-600
                dark:text-violet-400
                mb-3
                group-hover:scale-105
                transition-transform
              "
            >

              <Globe2
                className="w-5 h-5"
              />

            </div>


            <h4
              className="
                font-bold
                text-gray-900
                dark:text-white
                text-base
              "
            >
              Search across topics
            </h4>


            <p
              className="
                mt-1
                text-xs
                text-slate-500
                dark:text-slate-400
                leading-relaxed
              "
            >

              Find web pages, images, news, videos, shopping links, and academic research.

            </p>

          </div>


          <span
            className="
              mt-4
              text-[11px]
              font-bold
              text-violet-600
              dark:text-violet-400
              flex
              items-center
              gap-1
            "
          >

            <span>
              Explore multiple categories
            </span>

            <ArrowRight
              className="
                w-3
                h-3
                group-hover:translate-x-1
                transition-transform
              "
            />

          </span>

        </div>


        {/* =================================================
            MULTI-CATEGORY SEARCH
            ================================================= */}

        <div
          className="
            p-5
            rounded-2xl
            bg-white
            dark:bg-[#151518]
            border
            border-gray-200/80
            dark:border-white/10
            shadow-sm
            hover:border-indigo-500/30
            transition-all
            flex
            flex-col
            justify-between
            group
          "
        >

          <div>

            <div
              className="
                p-2.5
                w-fit
                rounded-xl
                bg-indigo-100
                dark:bg-indigo-950/60
                text-indigo-600
                dark:text-indigo-400
                mb-3
                group-hover:scale-105
                transition-transform
              "
            >

              <SlidersHorizontal
                className="w-5 h-5"
              />

            </div>


            <h4
              className="
                font-bold
                text-gray-900
                dark:text-white
                text-base
              "
            >
              Search your way
            </h4>


            <p
              className="
                mt-1
                text-xs
                text-slate-500
                dark:text-slate-400
                leading-relaxed
              "
            >

              Adjust SafeSearch, language, appearance, and result preferences to suit you.

            </p>

          </div>


          <span
            className="
              mt-4
              text-[11px]
              font-bold
              text-indigo-600
              dark:text-indigo-400
              flex
              items-center
              gap-1
            "
          >

            <span>
              Personalize your experience
            </span>

            <ArrowRight
              className="
                w-3
                h-3
                group-hover:translate-x-1
                transition-transform
              "
            />

          </span>

        </div>

      </motion.div>

    </div>

  );

};
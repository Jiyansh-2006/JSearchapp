import React, { useMemo } from 'react';
import { Link } from 'react-router-dom';
import { Globe, Search, ShieldCheck, Sparkles } from 'lucide-react';
import { Logo } from '../components/search/Logo';
import { SEOHead } from '../components/layout/SEOHead';

export const AboutPage: React.FC = () => {
  const structuredData = useMemo(() => ({
    '@context': 'https://schema.org',
    '@type': 'AboutPage',
    name: 'About JSearch',
    description:
      'Learn how JSearch combines live search providers with its own search index, music-platform links, and shopping searches.',
    url: `${window.location.origin}/about`,
    mainEntity: {
      '@type': 'SoftwareApplication',
      name: 'JSearch',
      applicationCategory: 'SearchApplication',
      operatingSystem: 'Web',
    },
  }), []);

  return (
    <main className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-10 min-h-[calc(100vh-12rem)] space-y-10">
      <SEOHead
        title="About JSearch"
        description="Learn how JSearch searches the web and surfaces related music-platform and shopping links."
        path="/about"
        structuredData={structuredData}
      />

      <header className="text-center space-y-4">
        <Logo size="lg" />
        <h1 className="text-3xl font-extrabold text-gray-900 dark:text-white">
          About JSearch
        </h1>
        <p className="text-sm sm:text-base text-gray-600 dark:text-gray-300 max-w-2xl mx-auto">
          JSearch combines live provider results with its own indexed content.
          Search web pages, images, news, videos, code repositories, and academic
          papers, then open relevant music-platform and marketplace searches.
        </p>
        <Link
          to="/"
          className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold"
        >
          <Search className="w-4 h-4" />
          Start searching
        </Link>
      </header>

      <section
        aria-label="How JSearch works"
        className="grid grid-cols-1 sm:grid-cols-2 gap-4"
      >
        <article className="p-6 bg-white dark:bg-gray-800/80 rounded-3xl border border-gray-200/80 dark:border-gray-700/60 shadow-sm space-y-3">
          <Globe className="w-6 h-6 text-blue-500" />
          <h2 className="text-lg font-bold text-gray-900 dark:text-white">
            Multiple search sources
          </h2>
          <p className="text-sm text-gray-600 dark:text-gray-300 leading-relaxed">
            Results come from configured web search providers and category
            sources, with the local search index supplementing general results.
            Provider availability and coverage can vary.
          </p>
        </article>

        <article className="p-6 bg-white dark:bg-gray-800/80 rounded-3xl border border-gray-200/80 dark:border-gray-700/60 shadow-sm space-y-3">
          <Sparkles className="w-6 h-6 text-indigo-500" />
          <h2 className="text-lg font-bold text-gray-900 dark:text-white">
            AI overviews
          </h2>
          <p className="text-sm text-gray-600 dark:text-gray-300 leading-relaxed">
            When configured, Gemini can summarize search results and provide
            source links. Treat generated summaries as a starting point and
            check the linked sources.
          </p>
        </article>

        <article className="p-6 bg-white dark:bg-gray-800/80 rounded-3xl border border-gray-200/80 dark:border-gray-700/60 shadow-sm space-y-3">
          <ShieldCheck className="w-6 h-6 text-emerald-500" />
          <h2 className="text-lg font-bold text-gray-900 dark:text-white">
            Browser-local preferences
          </h2>
          <p className="text-sm text-gray-600 dark:text-gray-300 leading-relaxed">
            Search history and preferences are stored in this browser. Queries
            may be sent to external search providers to retrieve results.
          </p>
          <Link
            to="/settings"
            className="inline-flex text-sm font-semibold text-indigo-600 dark:text-indigo-400 hover:underline"
          >
            Manage search settings
          </Link>
        </article>

        <article className="p-6 bg-white dark:bg-gray-800/80 rounded-3xl border border-gray-200/80 dark:border-gray-700/60 shadow-sm space-y-3">
          <Search className="w-6 h-6 text-purple-500" />
          <h2 className="text-lg font-bold text-gray-900 dark:text-white">
            Search history
          </h2>
          <p className="text-sm text-gray-600 dark:text-gray-300 leading-relaxed">
            Re-run a past query, filter saved searches, or remove individual
            entries from your local history.
          </p>
          <Link
            to="/history"
            className="inline-flex text-sm font-semibold text-indigo-600 dark:text-indigo-400 hover:underline"
          >
            View search history
          </Link>
        </article>
      </section>

      <section className="p-6 sm:p-8 bg-white dark:bg-gray-800/80 rounded-3xl border border-gray-200/80 dark:border-gray-700/60 shadow-sm space-y-3">
        <h2 className="text-xl font-bold text-gray-900 dark:text-white">
          Coverage and deployment
        </h2>
        <p className="text-sm text-gray-600 dark:text-gray-300 leading-relaxed">
          No search provider indexes every public page. Results depend on the
          providers, credentials, and source APIs configured by the operator.
          Keep provider credentials on the server and configure the public
          domain before submitting the site to search engines.
        </p>
      </section>
    </main>
  );
};

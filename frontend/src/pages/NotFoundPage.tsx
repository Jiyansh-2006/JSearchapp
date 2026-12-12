import React from 'react';
import { Link } from 'react-router-dom';
import { Search, Home } from 'lucide-react';
import { SEOHead } from '../components/layout/SEOHead';

export const NotFoundPage: React.FC = () => {
  return (
    <div className="flex flex-col items-center justify-center min-h-[calc(100vh-12rem)] text-center px-4">
      <SEOHead
        title="Page Not Found - JSearch"
        description="The requested JSearch page could not be found."
        noIndex
      />

      <div className="p-4 bg-blue-50 dark:bg-blue-900/40 text-blue-600 dark:text-blue-400 rounded-3xl mb-4">
        <Search className="w-12 h-12" />
      </div>
      <h1 className="text-4xl font-extrabold text-gray-900 dark:text-white">404 - Page Not Found</h1>
      <p className="mt-2 text-sm text-gray-500 dark:text-gray-400 max-w-sm">
        The page you are looking for does not exist or has been moved.
      </p>

      <Link
        to="/"
        className="mt-6 px-6 py-3 rounded-2xl bg-gradient-to-r from-blue-600 to-indigo-600 text-white font-semibold text-xs transition-transform hover:scale-105 shadow-lg shadow-blue-500/20 flex items-center gap-2"
      >
        <Home className="w-4 h-4" />
        <span>Return to JSearch Home</span>
      </Link>
    </div>
  );
};

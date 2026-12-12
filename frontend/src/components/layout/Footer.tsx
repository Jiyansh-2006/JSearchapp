import React from 'react';
import { Link } from 'react-router-dom';
import { History, Info, Settings } from 'lucide-react';

export const Footer: React.FC = () => {
  return (
    <footer className="w-full bg-gray-50 dark:bg-gray-950 border-t border-gray-200 dark:border-gray-800/80 text-gray-500 dark:text-gray-400 py-8 px-4 sm:px-6 lg:px-8 mt-auto transition-colors duration-200">
      <div className="max-w-7xl mx-auto flex flex-col md:flex-row items-center justify-between gap-6">
        {/* Left: Brand info */}
        <div className="flex flex-col sm:flex-row items-center gap-3 text-center sm:text-left">
          <div className="flex items-center gap-2 font-bold text-gray-900 dark:text-white">
            <span className="bg-gradient-to-r from-blue-600 via-indigo-500 to-purple-500 bg-clip-text text-transparent">
              JSearch Engine
            </span>
          </div>
          <span className="hidden sm:inline text-gray-300 dark:text-gray-700">•</span>
          <p className="text-xs text-gray-500 dark:text-gray-400">
            © {new Date().getFullYear()} JSearch. Results depend on configured sources.
          </p>
        </div>

        <div className="text-center text-xs text-gray-500 dark:text-gray-400">
          Search web pages, media, shopping, and research.
        </div>

        {/* Right: Quick Links */}
        <div className="flex items-center gap-5 text-xs font-medium">
          <Link to="/about" className="hover:text-blue-600 dark:hover:text-blue-400 transition-colors flex items-center gap-1">
            <Info className="w-3.5 h-3.5" />
            <span>About</span>
          </Link>
          <Link to="/history" className="hover:text-blue-600 dark:hover:text-blue-400 transition-colors flex items-center gap-1">
            <History className="w-3.5 h-3.5" />
            <span>History</span>
          </Link>
          <Link to="/settings" className="hover:text-blue-600 dark:hover:text-blue-400 transition-colors flex items-center gap-1">
            <Settings className="w-3.5 h-3.5" />
            <span>Settings</span>
          </Link>
        </div>
      </div>
    </footer>
  );
};

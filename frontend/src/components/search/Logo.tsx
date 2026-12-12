import React from 'react';
import { motion } from 'motion/react';
import { Search } from 'lucide-react';

interface LogoProps {
  size?: 'sm' | 'md' | 'lg' | 'xl';
  showTagline?: boolean;
}

export const Logo: React.FC<LogoProps> = ({ size = 'md', showTagline = false }) => {
  const sizeClasses = {
    sm: 'text-lg space-x-2',
    md: 'text-2xl space-x-2.5',
    lg: 'text-4xl space-x-3',
    xl: 'text-5xl md:text-6xl space-x-4',
  };

  const iconSizes = {
    sm: 'w-5 h-5',
    md: 'w-7 h-7',
    lg: 'w-10 h-10',
    xl: 'w-12 h-12 md:w-14 md:h-14',
  };

  return (
    <div className="flex flex-col items-center justify-center select-none">
      <div className={`flex items-center font-bold tracking-tight ${sizeClasses[size]}`}>
        {/* Animated Gradient Logo Icon */}
        <motion.div
          whileHover={{ scale: 1.08, rotate: 3 }}
          whileTap={{ scale: 0.95 }}
          className="relative flex items-center justify-center bg-gradient-to-tr from-indigo-600 via-violet-600 to-indigo-500 text-white rounded-2xl shadow-lg shadow-indigo-500/25 p-2.5 md:p-3"
        >
          <Search className={iconSizes[size]} strokeWidth={2.8} />
        </motion.div>

        {/* Brand Text */}
        <div className="flex items-center">
          <span className="text-gray-900 dark:text-white font-extrabold tracking-tight">J</span>
          <span className="bg-gradient-to-r from-indigo-400 via-violet-400 to-indigo-300 bg-clip-text text-transparent font-extrabold tracking-tight">
            Search
          </span>
        </div>
      </div>

      {showTagline && (
        <p className="mt-3 text-sm md:text-base text-gray-500 dark:text-gray-400 font-medium tracking-wide text-center">
          Search the web. Discover more.
        </p>
      )}
    </div>
  );
};

import React from 'react';

export const LoadingSkeleton: React.FC = () => {
  return (
    <div className="space-y-6 animate-pulse">
      {/* AI Overview Skeleton */}
      <div className="p-6 bg-gray-100 dark:bg-gray-800/60 rounded-3xl border border-gray-200 dark:border-gray-700/60 space-y-3">
        <div className="flex items-center gap-3">
          <div className="w-8 h-8 rounded-xl bg-gray-300 dark:bg-gray-700" />
          <div className="w-36 h-5 rounded bg-gray-300 dark:bg-gray-700" />
        </div>
        <div className="w-full h-4 rounded bg-gray-200 dark:bg-gray-700/80" />
        <div className="w-11/12 h-4 rounded bg-gray-200 dark:bg-gray-700/80" />
        <div className="w-4/5 h-4 rounded bg-gray-200 dark:bg-gray-700/80" />
      </div>

      {/* Result Cards Skeletons */}
      {[1, 2, 3, 4].map((i) => (
        <div
          key={i}
          className="p-5 bg-gray-50 dark:bg-gray-800/40 rounded-2xl border border-gray-200/60 dark:border-gray-700/50 space-y-2.5"
        >
          <div className="flex items-center gap-2">
            <div className="w-4 h-4 rounded-full bg-gray-300 dark:bg-gray-700" />
            <div className="w-48 h-3 rounded bg-gray-300 dark:bg-gray-700" />
          </div>
          <div className="w-3/4 h-5 rounded bg-gray-300 dark:bg-gray-700" />
          <div className="w-full h-4 rounded bg-gray-200 dark:bg-gray-700/80" />
          <div className="w-5/6 h-4 rounded bg-gray-200 dark:bg-gray-700/80" />
        </div>
      ))}
    </div>
  );
};

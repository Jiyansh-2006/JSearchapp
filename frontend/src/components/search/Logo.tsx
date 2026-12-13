import React from 'react';
import { Search } from 'lucide-react';

interface LogoProps {
  size?: 'sm' | 'md' | 'lg' | 'xl';
  showTagline?: boolean;
}

export const Logo: React.FC<LogoProps> = ({ size = 'md', showTagline = false }) => {
  const sizeClasses = {
    sm: 'text-lg gap-2',
    md: 'text-2xl gap-2.5',
    lg: 'text-4xl gap-3',
    xl: 'text-5xl md:text-6xl gap-4',
  };

  const markSizes = {
    sm: 'h-8 w-8 rounded-[10px]',
    md: 'h-10 w-10 rounded-xl',
    lg: 'h-14 w-14 rounded-2xl',
    xl: 'h-16 w-16 rounded-[20px] md:h-[4.5rem] md:w-[4.5rem]',
  };

  const iconSizes = {
    sm: 'h-4 w-4',
    md: 'h-5 w-5',
    lg: 'h-7 w-7',
    xl: 'h-8 w-8 md:h-9 md:w-9',
  };

  return (
    <div className="flex flex-col items-center justify-center select-none">
      <div className={`flex items-center font-semibold tracking-tight ${sizeClasses[size]}`}>
        <span className={`relative flex shrink-0 items-center justify-center border border-white/70 bg-gradient-to-br from-indigo-500 via-blue-500 to-cyan-400 text-white shadow-[0_5px_14px_rgba(79,70,229,0.24)] ring-1 ring-indigo-500/10 dark:border-white/15 dark:from-indigo-400 dark:via-blue-400 dark:to-cyan-300 ${markSizes[size]}`}>
          <span className="absolute inset-[3px] rounded-[inherit] border border-white/25" />
          <Search className={`relative ${iconSizes[size]}`} strokeWidth={2.35} />
          <span className="absolute right-[18%] top-[17%] h-[14%] w-[14%] rounded-full bg-amber-300 shadow-[0_0_8px_rgba(253,230,138,0.75)]" />
        </span>
        <div className="flex items-center">
          <span className="text-slate-950 dark:text-white">J</span>
          <span className="text-slate-500 dark:text-slate-400">Search</span>
        </div>
      </div>

      {showTagline && (
        <p className="mt-3 text-center text-sm font-medium tracking-wide text-slate-500 dark:text-slate-400 md:text-base">
          Search the web. Discover more.
        </p>
      )}
    </div>
  );
};

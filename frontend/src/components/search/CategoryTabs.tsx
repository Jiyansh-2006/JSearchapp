import React from 'react';
import { motion } from 'motion/react';
import {
  Globe,
  Sparkles,
  Image as ImageIcon,
  Newspaper,
  Video,
  ShoppingCart,
  Code2,
  GraduationCap
} from 'lucide-react';
import { CategoryTab } from '../../types/search';

interface CategoryTabsProps {
  activeTab: CategoryTab;
  onTabChange: (tab: CategoryTab) => void;
}

const TABS: { id: CategoryTab; label: string; icon: React.FC<{ className?: string }> }[] = [
  { id: 'all', label: 'All', icon: Globe },
  { id: 'ai', label: 'AI Overview', icon: Sparkles },
  { id: 'images', label: 'Images', icon: ImageIcon },
  { id: 'news', label: 'News', icon: Newspaper },
  { id: 'videos', label: 'Videos', icon: Video },
  { id: 'shopping', label: 'Shopping', icon: ShoppingCart },
  { id: 'code', label: 'Code', icon: Code2 },
  { id: 'academic', label: 'Academic', icon: GraduationCap },
];

export const CategoryTabs: React.FC<CategoryTabsProps> = ({ activeTab, onTabChange }) => {
  return (
    <div className="w-full border-b border-gray-200 dark:border-gray-800 bg-white/50 dark:bg-gray-900/50 backdrop-blur-sm overflow-x-auto no-scrollbar">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 flex items-center gap-1 sm:gap-2">
        {TABS.map((tab) => {
          const Icon = tab.icon;
          const isActive = activeTab === tab.id;

          return (
            <button
              key={tab.id}
              onClick={() => onTabChange(tab.id)}
              className={`relative flex items-center gap-2 px-3.5 py-3 text-xs sm:text-sm font-medium whitespace-nowrap transition-colors ${
                isActive
                  ? 'text-indigo-600 dark:text-indigo-400 font-semibold'
                  : 'text-slate-600 dark:text-slate-400 hover:text-gray-900 dark:hover:text-gray-200'
              }`}
            >
              <Icon className={`w-4 h-4 ${isActive ? 'text-indigo-600 dark:text-indigo-400' : 'text-slate-400'}`} />
              <span>{tab.label}</span>

              {/* Active Underline Pill */}
              {isActive && (
                <motion.div
                  layoutId="activeTabUnderline"
                  className="absolute bottom-0 left-0 right-0 h-0.5 bg-gradient-to-r from-indigo-500 to-violet-500 rounded-full"
                />
              )}
            </button>
          );
        })}
      </div>
    </div>
  );
};

import React, { useState } from 'react';
import { motion } from 'motion/react';
import {
  Settings,
  Sun,
  Moon,
  Laptop,
  Globe,
  Sliders,
  Sparkles,
  Server,
  RefreshCw,
  Check,
} from 'lucide-react';
import { useTheme } from '../context/ThemeContext';
import { useSearch } from '../context/SearchContext';
import { SEOHead } from '../components/layout/SEOHead';

export const SettingsPage: React.FC = () => {
  const { theme, setTheme } = useTheme();
  const {
    settings,
    updateSettings,
    backendHealth,
    refreshBackendHealth,
  } = useSearch();

  const [isTesting, setIsTesting] = useState(false);
  const [testResult, setTestResult] = useState<{
    connected: boolean;
    message: string;
  } | null>(null);

  const handleCheckServices = async () => {
    setIsTesting(true);
    setTestResult(null);
    try {
      const health = await refreshBackendHealth();
      setTestResult({
        connected: health.isConnected,
        message: health.isConnected
          ? 'Search service is reachable.'
          : 'Search service is unavailable. Check the server configuration.',
      });
    } finally {
      setIsTesting(false);
    }
  };

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-10 min-h-[calc(100vh-12rem)] space-y-8">
      <SEOHead
        title="Settings - JSearch"
        description="Manage JSearch display, language, safe-search, and result preferences."
        path="/settings"
        noIndex
      />

      {/* Header */}
      <div className="pb-6 border-b border-gray-200 dark:border-gray-800">
        <h1 className="text-2xl sm:text-3xl font-extrabold text-gray-900 dark:text-white flex items-center gap-3">
          <div className="p-2.5 bg-blue-100 dark:bg-blue-900/40 text-blue-600 dark:text-blue-400 rounded-2xl">
            <Settings className="w-6 h-6" />
          </div>
          <span>JSearch Preferences & Settings</span>
        </h1>
        <p className="mt-1 text-xs sm:text-sm text-gray-500 dark:text-gray-400">
          Preferences save in this browser and apply to future searches.
        </p>
      </div>

      {/* 1. Theme Preferences */}
      <section className="p-6 bg-white dark:bg-gray-800/80 rounded-3xl border border-gray-200/80 dark:border-gray-700/60 shadow-sm space-y-4">
        <h2 className="text-base font-bold text-gray-900 dark:text-white flex items-center gap-2">
          <Sun className="w-5 h-5 text-amber-500" />
          <span>Appearance & Theme</span>
        </h2>

        <div className="grid grid-cols-3 gap-3">
          <button
            type="button"
            onClick={() => setTheme('light')}
            aria-pressed={theme === 'light'}
            className={`p-4 rounded-2xl border flex flex-col items-center gap-2 transition-all ${
              theme === 'light'
                ? 'bg-blue-50 dark:bg-blue-900/40 border-blue-500 text-blue-600 dark:text-blue-400 font-bold shadow-md shadow-blue-500/10'
                : 'bg-gray-50 dark:bg-gray-900/60 border-gray-200 dark:border-gray-700 text-gray-700 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-700'
            }`}
          >
            <Sun className="w-6 h-6 text-amber-500" />
            <span className="text-xs">Light</span>
          </button>

          <button
            type="button"
            onClick={() => setTheme('dark')}
            aria-pressed={theme === 'dark'}
            className={`p-4 rounded-2xl border flex flex-col items-center gap-2 transition-all ${
              theme === 'dark'
                ? 'bg-blue-50 dark:bg-blue-900/40 border-blue-500 text-blue-600 dark:text-blue-400 font-bold shadow-md shadow-blue-500/10'
                : 'bg-gray-50 dark:bg-gray-900/60 border-gray-200 dark:border-gray-700 text-gray-700 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-700'
            }`}
          >
            <Moon className="w-6 h-6 text-indigo-400" />
            <span className="text-xs">Dark</span>
          </button>

          <button
            type="button"
            onClick={() => setTheme('system')}
            aria-pressed={theme === 'system'}
            className={`p-4 rounded-2xl border flex flex-col items-center gap-2 transition-all ${
              theme === 'system'
                ? 'bg-blue-50 dark:bg-blue-900/40 border-blue-500 text-blue-600 dark:text-blue-400 font-bold shadow-md shadow-blue-500/10'
                : 'bg-gray-50 dark:bg-gray-900/60 border-gray-200 dark:border-gray-700 text-gray-700 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-700'
            }`}
          >
            <Laptop className="w-6 h-6 text-blue-500" />
            <span className="text-xs">System</span>
          </button>
        </div>
      </section>

      {/* 2. Search Behavior */}
      <section className="p-6 bg-white dark:bg-gray-800/80 rounded-3xl border border-gray-200/80 dark:border-gray-700/60 shadow-sm space-y-6">
        <h2 className="text-base font-bold text-gray-900 dark:text-white flex items-center gap-2">
          <Sliders className="w-5 h-5 text-blue-500" />
          <span>Search Behavior & Limits</span>
        </h2>

        {/* Results per page */}
        <div className="flex items-center justify-between gap-4 py-2 border-b border-gray-100 dark:border-gray-700/60">
          <div>
            <h4 className="text-sm font-semibold text-gray-900 dark:text-white">Results Per Page</h4>
            <p className="text-xs text-gray-500 dark:text-gray-400">Number of search results returned on each page</p>
          </div>

          <select
            value={settings.resultsPerPage}
            onChange={(e) => updateSettings({ resultsPerPage: Number(e.target.value) })}
            className="px-3 py-2 rounded-xl bg-gray-50 dark:bg-gray-900 border border-gray-200 dark:border-gray-700 text-sm font-bold text-gray-900 dark:text-white focus:outline-none"
          >
            <option value={5}>5 results</option>
            <option value={10}>10 results (Default)</option>
            <option value={20}>20 results</option>
            <option value={50}>50 results</option>
          </select>
        </div>

        {/* Language selector */}
        <div className="flex items-center justify-between gap-4 py-2 border-b border-gray-100 dark:border-gray-700/60">
          <div>
            <h4 className="text-sm font-semibold text-gray-900 dark:text-white flex items-center gap-2">
              <Globe className="w-4 h-4 text-blue-500" />
              Search Language
            </h4>
            <p className="text-xs text-gray-500 dark:text-gray-400">Used by search providers that support language targeting</p>
          </div>

          <select
            value={settings.language}
            onChange={(e) => updateSettings({ language: e.target.value })}
            className="px-3 py-2 rounded-xl bg-gray-50 dark:bg-gray-900 border border-gray-200 dark:border-gray-700 text-sm font-bold text-gray-900 dark:text-white focus:outline-none"
          >
            <option value="en">English (US)</option>
            <option value="es">Spanish (Español)</option>
            <option value="fr">French (Français)</option>
            <option value="de">German (Deutsch)</option>
            <option value="ja">Japanese (日本語)</option>
          </select>
        </div>

        <div className="flex items-center justify-between gap-4 py-2 border-b border-gray-100 dark:border-gray-700/60">
          <div>
            <h4 className="text-sm font-semibold text-gray-900 dark:text-white">Date Range</h4>
            <p className="text-xs text-gray-500 dark:text-gray-400">Prefer results from this period where supported</p>
          </div>
          <select
            value={settings.dateRange}
            onChange={(e) => updateSettings({
              dateRange: e.target.value as typeof settings.dateRange,
            })}
            className="px-3 py-2 rounded-xl bg-gray-50 dark:bg-gray-900 border border-gray-200 dark:border-gray-700 text-sm font-bold text-gray-900 dark:text-white focus:outline-none"
          >
            <option value="any">Any time</option>
            <option value="past24h">Past 24 hours</option>
            <option value="pastWeek">Past week</option>
            <option value="pastMonth">Past month</option>
            <option value="pastYear">Past year</option>
          </select>
        </div>

        {/* SafeSearch Toggle */}
        <div className="flex items-center justify-between gap-4 py-2 border-b border-gray-100 dark:border-gray-700/60">
          <div>
            <h4 className="text-sm font-semibold text-gray-900 dark:text-white">SafeSearch Filter</h4>
            <p className="text-xs text-gray-500 dark:text-gray-400">Hide adult results in search. AI chat will not answer questions about sex.</p>
          </div>

          <input
            type="checkbox"
            checked={settings.safeSearch}
            onChange={(e) => updateSettings({ safeSearch: e.target.checked })}
            className="w-5 h-5 text-blue-600 rounded focus:ring-blue-500"
          />
        </div>

        <div className="flex items-center justify-between gap-4 py-2 border-b border-gray-100 dark:border-gray-700/60">
          <div>
            <h4 className="text-sm font-semibold text-gray-900 dark:text-white flex items-center gap-2">
              <Sparkles className="w-4 h-4 text-indigo-500" />
              Expand AI Overview automatically
            </h4>
            <p className="text-xs text-gray-500 dark:text-gray-400">Show the summary when search results load</p>
          </div>
          <input
            type="checkbox"
            checked={settings.aiOverviewAutoExpand}
            onChange={(e) => updateSettings({
              aiOverviewAutoExpand: e.target.checked,
            })}
            className="w-5 h-5 text-blue-600 rounded focus:ring-blue-500"
          />
        </div>

        {/* Open Links in new tab */}
        <div className="flex items-center justify-between gap-4 py-2">
          <div>
            <h4 className="text-sm font-semibold text-gray-900 dark:text-white">Open Links in New Tab</h4>
            <p className="text-xs text-gray-500 dark:text-gray-400">Open result links in a fresh browser tab</p>
          </div>

          <input
            type="checkbox"
            checked={settings.openLinksInNewTab}
            onChange={(e) => updateSettings({ openLinksInNewTab: e.target.checked })}
            className="w-5 h-5 text-blue-600 rounded focus:ring-blue-500"
          />
        </div>
      </section>

      {/* 3. Search service status */}
      <section className="p-6 bg-white dark:bg-gray-800/80 rounded-3xl border border-gray-200/80 dark:border-gray-700/60 shadow-sm space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="text-base font-bold text-gray-900 dark:text-white flex items-center gap-2">
            <Server className="w-5 h-5 text-emerald-500" />
            <span>Search Service Connection</span>
          </h2>

          <span
            className={`px-3 py-1 rounded-full text-xs font-bold ${
              backendHealth.isConnected
                ? 'bg-emerald-100 dark:bg-emerald-950 text-emerald-600 dark:text-emerald-400 border border-emerald-300'
                : 'bg-amber-100 dark:bg-amber-950 text-amber-600 dark:text-amber-400 border border-amber-300'
            }`}
          >
            {backendHealth.isConnected ? 'Connected' : 'Unavailable'}
          </span>
        </div>

        <p className="text-xs text-gray-500 dark:text-gray-400">
          The web app connects through its server-side API proxy. Configure the backend URL on the server with <code className="text-emerald-600 font-mono">JSEARCH_BACKEND_URL</code>; API keys are never stored in browser settings.
        </p>

        <div className="flex flex-col sm:flex-row sm:items-center gap-3">
          <code className="flex-1 break-all px-4 py-2.5 rounded-2xl bg-gray-50 dark:bg-gray-900 border border-gray-200 dark:border-gray-700 text-sm font-mono text-gray-700 dark:text-gray-200">
            {backendHealth.url}
          </code>
          <button
            onClick={handleCheckServices}
            disabled={isTesting}
            className="w-full sm:w-auto px-5 py-2.5 rounded-2xl bg-emerald-600 hover:bg-emerald-700 text-white font-semibold text-xs transition-colors flex items-center justify-center gap-2 shrink-0 shadow-md shadow-emerald-500/20"
          >
            <RefreshCw className={`w-4 h-4 ${isTesting ? 'animate-spin' : ''}`} />
            <span>Check Connection</span>
          </button>
        </div>

        <div className="border-t border-gray-100 dark:border-gray-700/60 pt-4 space-y-2">
          <div className="flex items-center justify-between gap-4 text-xs">
            <span className="font-semibold text-gray-700 dark:text-gray-300">
              Live web search provider
            </span>
            <span className={backendHealth.liveWebSearchProviderConfigured
              ? 'text-emerald-600 dark:text-emerald-400'
              : 'text-amber-600 dark:text-amber-400'}>
              {backendHealth.liveWebSearchProvider}
            </span>
          </div>
          {!backendHealth.liveWebSearchProviderConfigured && (
            <p className="text-xs text-amber-700 dark:text-amber-300">
              The live fallback can return web results, but broader and more reliable coverage requires a server-side <code className="font-mono">BRAVE_SEARCH_API_KEY</code>.
              Without it, JSearch relies on DuckDuckGo and locally indexed pages, which may return fewer results.
            </p>
          )}
        </div>

        {testResult && (
          <p className={`text-xs font-semibold flex items-center gap-1.5 ${
            testResult.connected
              ? 'text-emerald-600 dark:text-emerald-400'
              : 'text-amber-600 dark:text-amber-400'
          }`}>
            {testResult.connected
              ? <Check className="w-4 h-4" />
              : <Server className="w-4 h-4" />}
            <span>{testResult.message}</span>
          </p>
        )}
      </section>
    </div>
  );
};

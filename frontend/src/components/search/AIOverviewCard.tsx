import React, { useEffect, useState } from 'react';
import { motion, AnimatePresence } from 'motion/react';
import { Sparkles, ExternalLink, Copy, Check, ChevronDown, ChevronUp, MessageSquarePlus } from 'lucide-react';
import { AIOverview } from '../../types/search';

interface AIOverviewCardProps {
  overview: AIOverview;
  query: string;
  onFollowUpClick?: (followUpQuery: string) => void;
  autoExpand?: boolean;
  openInNewTab?: boolean;
}

export const AIOverviewCard: React.FC<AIOverviewCardProps> = ({
  overview,
  query,
  onFollowUpClick,
  autoExpand = true,
  openInNewTab = true,
}) => {
  const [copied, setCopied] = useState(false);
  const [sourcesExpanded, setSourcesExpanded] = useState(false);
  const [isExpanded, setIsExpanded] = useState(autoExpand);

  useEffect(() => {
    setIsExpanded(autoExpand);
  }, [autoExpand]);

  const handleCopy = () => {
    const fullText = `${overview.summary}\n\nKey Takeaways:\n${overview.keyPoints.join('\n')}`;
    navigator.clipboard.writeText(fullText);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <motion.div
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
      className="w-full bg-gradient-to-br from-indigo-50/80 via-violet-50/40 to-slate-50/50 dark:from-indigo-950/40 dark:via-violet-950/20 dark:to-[#151518] border border-indigo-200/80 dark:border-indigo-500/30 rounded-3xl p-5 sm:p-6 shadow-xl shadow-indigo-500/5 relative overflow-hidden my-4"
    >
      {/* Accent Background Glow */}
      <div className="absolute top-0 right-0 w-64 h-64 bg-indigo-500/10 dark:bg-indigo-500/15 rounded-full blur-3xl pointer-events-none" />

      {/* Header Banner */}
      <div className="flex items-center justify-between border-b border-indigo-200/60 dark:border-indigo-900/40 pb-4 mb-4">
        <div className="flex items-center gap-2.5">
          <div className="p-2 bg-gradient-to-tr from-indigo-600 to-violet-600 text-white rounded-xl shadow-md shadow-indigo-500/20">
            <Sparkles className="w-5 h-5 animate-pulse" />
          </div>
          <div>
            <h3 className="text-base sm:text-lg font-bold text-gray-900 dark:text-white flex items-center gap-2">
              <span>AI Overview</span>
              <span className="text-[10px] px-2 py-0.5 font-bold uppercase tracking-wider rounded-md bg-indigo-100 dark:bg-indigo-900/60 text-indigo-700 dark:text-indigo-300">
                {overview.generatedByAI ? 'AI Generated' : 'Source Summary'}
              </span>
            </h3>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              {overview.generatedByAI
                ? 'AI synthesis grounded in web sources'
                : 'Summary compiled from available source information'}
            </p>
          </div>
        </div>

        {/* Copy Button */}
        <div className="flex items-center gap-2">
          <button
            onClick={handleCopy}
            className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold bg-white dark:bg-[#151518] text-slate-700 dark:text-slate-200 border border-gray-200 dark:border-white/10 hover:bg-gray-50 dark:hover:bg-white/10 transition-colors shadow-sm"
          >
            {copied ? <Check className="w-3.5 h-3.5 text-emerald-500" /> : <Copy className="w-3.5 h-3.5" />}
            <span>{copied ? 'Copied' : 'Copy'}</span>
          </button>
          <button
            onClick={() => setIsExpanded((expanded) => !expanded)}
            aria-expanded={isExpanded}
            aria-label={isExpanded ? 'Collapse AI overview' : 'Expand AI overview'}
            className="p-2 rounded-xl bg-white dark:bg-[#151518] text-slate-600 dark:text-slate-300 border border-gray-200 dark:border-white/10 hover:bg-gray-50 dark:hover:bg-white/10"
          >
            {isExpanded
              ? <ChevronUp className="w-4 h-4" />
              : <ChevronDown className="w-4 h-4" />}
          </button>
        </div>
      </div>

      {isExpanded && (
        <>
      {/* Summary Paragraph */}
      <p className="text-sm sm:text-base text-gray-800 dark:text-gray-200 leading-relaxed font-medium mb-4">
        {overview.summary}
      </p>

      {/* Key Takeaways Bullet List */}
      <div className="space-y-2.5 mb-5">
        {overview.keyPoints.map((point, idx) => (
          <div key={idx} className="flex items-start gap-3 text-xs sm:text-sm text-gray-700 dark:text-gray-300">
            <span className="w-2 h-2 rounded-full bg-blue-500 mt-2 shrink-0" />
            <div
              className="leading-relaxed"
              dangerouslySetInnerHTML={{
                __html: point.replace(/\*\*(.*?)\*\*/g, '<strong className="font-semibold text-gray-900 dark:text-white">$1</strong>'),
              }}
            />
          </div>
        ))}
      </div>

      {/* Sources Toggle */}
      {overview.sources && overview.sources.length > 0 && (
        <div className="mt-4 pt-4 border-t border-blue-200/60 dark:border-blue-900/40">
          <button
            onClick={() => setSourcesExpanded(!sourcesExpanded)}
            className="flex items-center justify-between w-full text-xs font-bold text-gray-700 dark:text-gray-300 hover:text-blue-600 dark:hover:text-blue-400 transition-colors mb-2"
          >
            <span className="flex items-center gap-1.5">
              <span>Verified Web Sources ({overview.sources.length})</span>
            </span>
            {sourcesExpanded ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
          </button>

          {/* Sources List */}
          {sourcesExpanded && (
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5 mt-2">
              {overview.sources.map((src, idx) => (
                <a
                  key={idx}
                  href={src.url}
                  target={openInNewTab ? '_blank' : '_self'}
                  rel="noopener noreferrer"
                  className="p-2.5 bg-white/80 dark:bg-gray-800/80 hover:bg-white dark:hover:bg-gray-800 rounded-xl border border-blue-100 dark:border-gray-700 text-xs transition-all hover:shadow-md flex flex-col justify-between"
                >
                  <div className="font-semibold text-gray-900 dark:text-gray-100 line-clamp-1 flex items-center justify-between gap-1">
                    <span>{src.title}</span>
                    <ExternalLink className="w-3 h-3 text-gray-400 shrink-0" />
                  </div>
                  <p className="text-[11px] text-gray-500 dark:text-gray-400 line-clamp-2 mt-1">
                    {src.snippet}
                  </p>
                </a>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Suggested Follow-Ups */}
      {overview.suggestedFollowUps && overview.suggestedFollowUps.length > 0 && (
        <div className="mt-5 pt-4 border-t border-blue-200/60 dark:border-blue-900/40">
          <p className="text-xs font-semibold text-gray-500 dark:text-gray-400 mb-2 flex items-center gap-1.5">
            <MessageSquarePlus className="w-3.5 h-3.5 text-blue-500" />
            <span>Suggested follow-up searches:</span>
          </p>

          <div className="flex flex-wrap gap-2">
            {overview.suggestedFollowUps.map((q, idx) => (
              <button
                key={idx}
                onClick={() => onFollowUpClick && onFollowUpClick(q)}
                className="px-3 py-1.5 rounded-xl bg-white/90 dark:bg-gray-800 text-xs font-medium text-blue-700 dark:text-blue-300 border border-blue-200/80 dark:border-blue-800/80 hover:bg-blue-50 dark:hover:bg-blue-900/40 transition-colors shadow-sm"
              >
                + {q}
              </button>
            ))}
          </div>
        </div>
      )}
        </>
      )}
    </motion.div>
  );
};

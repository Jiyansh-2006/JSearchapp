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
      className="relative my-4 w-full overflow-hidden rounded-2xl border border-[#deddd5] bg-[#fbfaf7] p-5 dark:border-white/10 dark:bg-[#1c1d19] sm:p-6"
    >
      {/* Accent Background Glow */}
      {/* Header Banner */}
      <div className="mb-4 flex items-center justify-between border-b border-[#e5e3dc] pb-4 dark:border-white/10">
        <div className="flex items-center gap-2.5">
          <div className="rounded-xl bg-[#535d45] p-2 text-white">
            <Sparkles className="h-5 w-5" />
          </div>
          <div>
            <h3 className="text-base sm:text-lg font-bold text-gray-900 dark:text-white flex items-center gap-2">
              <span>AI Overview</span>
              <span className="rounded-md bg-[#eeeee7] px-2 py-0.5 text-[10px] font-semibold uppercase tracking-wider text-[#59634b] dark:bg-white/[0.06] dark:text-[#c0c9af]">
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
            <span className="mt-2 h-2 w-2 shrink-0 rounded-full bg-[#697753]" />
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
        <div className="mt-4 border-t border-[#e5e3dc] pt-4 dark:border-white/10">
          <button
            onClick={() => setSourcesExpanded(!sourcesExpanded)}
            className="mb-2 flex w-full items-center justify-between text-xs font-semibold text-gray-700 transition-colors hover:text-[#536046] dark:text-gray-300 dark:hover:text-[#c0c9af]"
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
                  className="flex flex-col justify-between rounded-xl border border-[#e5e3dc] bg-white/80 p-2.5 text-xs transition-colors hover:bg-white dark:border-white/10 dark:bg-white/[0.04] dark:hover:bg-white/[0.07]"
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
        <div className="mt-5 border-t border-[#e5e3dc] pt-4 dark:border-white/10">
          <p className="text-xs font-semibold text-gray-500 dark:text-gray-400 mb-2 flex items-center gap-1.5">
            <MessageSquarePlus className="h-3.5 w-3.5 text-[#697753]" />
            <span>Suggested follow-up searches:</span>
          </p>

          <div className="flex flex-wrap gap-2">
            {overview.suggestedFollowUps.map((q, idx) => (
              <button
                key={idx}
                onClick={() => onFollowUpClick && onFollowUpClick(q)}
                className="rounded-xl border border-[#deddd5] bg-white/90 px-3 py-1.5 text-xs font-medium text-[#536046] transition-colors hover:bg-[#f0f0e9] dark:border-white/10 dark:bg-white/[0.04] dark:text-[#c0c9af] dark:hover:bg-white/[0.08]"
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

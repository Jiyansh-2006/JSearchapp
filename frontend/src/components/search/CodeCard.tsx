import React, { useState } from 'react';
import { motion } from 'motion/react';
import { Code2, Copy, Check, Star, ExternalLink } from 'lucide-react';
import { SearchResult } from '../../types/search';

interface CodeCardProps {
  result: SearchResult;
  openInNewTab?: boolean;
}

export const CodeCard: React.FC<CodeCardProps> = ({
  result,
  openInNewTab = true,
}) => {
  const [copied, setCopied] = useState(false);

  const codeSnippet = result.code?.codeSnippet || `// Sample Code Snippet\nconsole.log("Hello from ${result.title}");`;
  const language = result.code?.language || 'typescript';

  const handleCopyCode = () => {
    navigator.clipboard.writeText(codeSnippet);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <motion.article
      initial={{ opacity: 0, y: 8 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.2 }}
      className="p-5 bg-white dark:bg-gray-800/80 hover:bg-gray-50/80 dark:hover:bg-gray-800 rounded-2xl border border-gray-200/80 dark:border-gray-700/60 shadow-sm transition-all duration-200 group"
    >
      <div className="flex items-center justify-between gap-2 mb-2">
        <div className="flex items-center gap-2">
          <Code2 className="w-4 h-4 text-purple-500" />
          <span className="text-xs font-bold text-gray-900 dark:text-white">
            {result.code?.repoName || 'github/repository'}
          </span>
          {result.code?.stars && (
            <span className="flex items-center gap-1 text-[11px] text-amber-500 font-semibold px-2 py-0.5 rounded-md bg-amber-50 dark:bg-amber-950/60 border border-amber-200 dark:border-amber-800">
              <Star className="w-3 h-3 fill-amber-400" />
              <span>{result.code.stars}</span>
            </span>
          )}
        </div>

        <span className="text-[10px] uppercase font-mono font-bold px-2 py-0.5 rounded bg-purple-100 dark:bg-purple-900/60 text-purple-700 dark:text-purple-300">
          {language}
        </span>
      </div>

      <h3 className="text-base font-bold text-blue-600 dark:text-blue-400 group-hover:underline">
        <a
          href={result.url}
          target={openInNewTab ? '_blank' : '_self'}
          rel="noopener noreferrer"
          className="flex items-center gap-1.5"
        >
          <span>{result.title}</span>
          <ExternalLink className="w-3.5 h-3.5 opacity-0 group-hover:opacity-100 transition-opacity" />
        </a>
      </h3>

      {/* Code Block Container */}
      <div className="mt-3 relative rounded-xl bg-gray-950 text-gray-100 p-4 font-mono text-xs overflow-x-auto border border-gray-800">
        <button
          onClick={handleCopyCode}
          className="absolute top-2.5 right-2.5 p-1.5 rounded-lg bg-gray-800 hover:bg-gray-700 text-gray-300 transition-colors flex items-center gap-1 text-[10px]"
          title="Copy code"
        >
          {copied ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
          <span>{copied ? 'Copied' : 'Copy'}</span>
        </button>

        <pre className="pr-16 text-emerald-400">
          <code>{codeSnippet}</code>
        </pre>
      </div>

      <p className="mt-2 text-xs text-gray-500 dark:text-gray-400">{result.snippet}</p>
    </motion.article>
  );
};

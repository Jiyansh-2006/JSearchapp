import React from 'react';
import { ExternalLink, Music2 } from 'lucide-react';
import { getMusicSearchLinks } from '../../utils/topicSearchLinks';

interface MusicQuickLinksProps {
  query: string;
  context?: string;
  openInNewTab?: boolean;
}

export const MusicQuickLinks: React.FC<MusicQuickLinksProps> = ({
  query,
  context = '',
  openInNewTab = true,
}) => {
  const links = getMusicSearchLinks(query, context);
  if (links.length === 0) return null;

  return (
    <section
      aria-label="Music platform search links"
      className="rounded-2xl border border-violet-200 bg-violet-50/80 p-4 dark:border-violet-400/20 dark:bg-violet-400/5"
    >
      <div className="mb-3 flex items-center gap-2 text-sm font-semibold text-gray-900 dark:text-white">
        <Music2 className="h-4 w-4 text-violet-600 dark:text-violet-400" />
        Listen or watch
      </div>
      <div className="flex flex-wrap gap-2">
        {links.map((link) => (
          <a
            key={link.label}
            href={link.url}
            target={openInNewTab ? '_blank' : undefined}
            rel={openInNewTab ? 'noopener noreferrer' : undefined}
            className="inline-flex items-center gap-2 rounded-xl border border-violet-200 bg-white px-3 py-2 text-sm font-medium text-violet-700 transition hover:border-violet-400 hover:bg-violet-100 dark:border-violet-400/20 dark:bg-white/5 dark:text-violet-300 dark:hover:bg-violet-400/10"
          >
            {link.label}
            <ExternalLink className="h-3.5 w-3.5" />
          </a>
        ))}
      </div>
      <p className="mt-2 text-xs text-gray-500 dark:text-gray-400">
        These links open platform searches for this topic.
      </p>
    </section>
  );
};

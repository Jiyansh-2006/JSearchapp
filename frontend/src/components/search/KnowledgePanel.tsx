import React from 'react';
import { motion } from 'motion/react';
import { ExternalLink, Globe, BookOpen, Layers, Sparkles } from 'lucide-react';
import { KnowledgeGraphEntity } from '../../types/search';

interface KnowledgePanelProps {
  entity: KnowledgeGraphEntity;
  onTopicClick?: (topic: string) => void;
}

export const KnowledgePanel: React.FC<KnowledgePanelProps> = ({ entity, onTopicClick }) => {
  return (
    <motion.div
      initial={{ opacity: 0, x: 12 }}
      animate={{ opacity: 1, x: 0 }}
      transition={{ duration: 0.3 }}
      className="w-full bg-white dark:bg-[#151518] border border-gray-200 dark:border-white/10 rounded-3xl p-5 shadow-xl shadow-gray-200/50 dark:shadow-none space-y-4"
    >
      {/* Header Banner Image */}
      {entity.imageUrl && (
        <div className="relative w-full h-40 rounded-2xl overflow-hidden bg-gray-100 dark:bg-white/5">
          <img src={entity.imageUrl} alt={entity.title} className="w-full h-full object-cover" />
          <div className="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent" />
          <div className="absolute bottom-3 left-3 right-3 text-white">
            <h2 className="text-xl font-extrabold tracking-tight drop-shadow">{entity.title}</h2>
            <p className="text-xs text-slate-200 line-clamp-1">{entity.subtitle}</p>
          </div>
        </div>
      )}

      {!entity.imageUrl && (
        <div className="border-b border-gray-100 dark:border-white/10 pb-3">
          <h2 className="text-xl font-bold text-gray-900 dark:text-white">{entity.title}</h2>
          <p className="text-xs text-indigo-600 dark:text-indigo-400 font-medium">{entity.subtitle}</p>
        </div>
      )}

      {/* Description */}
      <p className="text-xs sm:text-sm text-slate-600 dark:text-slate-300 leading-relaxed">
        {entity.description}
      </p>

      {/* Attributes List */}
      {entity.attributes && entity.attributes.length > 0 && (
        <div className="pt-3 border-t border-gray-100 dark:border-white/10 space-y-2 text-xs">
          <h4 className="font-bold uppercase tracking-wider text-[10px] text-slate-400">
            Key Information
          </h4>
          {entity.attributes.map((attr, idx) => (
            <div key={idx} className="flex items-start justify-between gap-2 py-0.5">
              <span className="font-medium text-slate-500 dark:text-slate-400">{attr.label}</span>
              <span className="font-semibold text-gray-900 dark:text-slate-100 text-right">{attr.value}</span>
            </div>
          ))}
        </div>
      )}

      {/* Related Topics */}
      {entity.relatedTopics && entity.relatedTopics.length > 0 && (
        <div className="pt-3 border-t border-gray-100 dark:border-white/10 space-y-2">
          <h4 className="font-bold uppercase tracking-wider text-[10px] text-slate-400 flex items-center gap-1">
            <Layers className="w-3 h-3 text-indigo-500" />
            <span>People also search for</span>
          </h4>
          <div className="flex flex-wrap gap-1.5">
            {entity.relatedTopics.map((topic, idx) => (
              <button
                key={idx}
                onClick={() => onTopicClick && onTopicClick(topic)}
                className="px-2.5 py-1 rounded-lg bg-gray-100 dark:bg-white/5 hover:bg-indigo-50 dark:hover:bg-indigo-950/40 text-slate-700 dark:text-slate-300 hover:text-indigo-600 dark:hover:text-indigo-300 text-xs font-medium transition-colors border border-transparent hover:border-indigo-500/20"
              >
                {topic}
              </button>
            ))}
          </div>
        </div>
      )}

      {/* Official Links */}
      <div className="pt-3 border-t border-gray-100 dark:border-white/10 flex items-center gap-2">
        {entity.officialUrl && (
          <a
            href={entity.officialUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="flex-1 flex items-center justify-center gap-1.5 px-3 py-2 bg-indigo-50 dark:bg-indigo-950/50 text-indigo-600 dark:text-indigo-400 hover:bg-indigo-100 dark:hover:bg-indigo-900/60 rounded-xl text-xs font-semibold transition-colors border border-indigo-200/60 dark:border-indigo-800/60"
          >
            <Globe className="w-3.5 h-3.5" />
            <span>Official Site</span>
          </a>
        )}

        {entity.wikipediaUrl && (
          <a
            href={entity.wikipediaUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="flex-1 flex items-center justify-center gap-1.5 px-3 py-2 bg-gray-100 dark:bg-white/5 text-slate-700 dark:text-slate-200 hover:bg-gray-200 dark:hover:bg-white/10 rounded-xl text-xs font-semibold transition-colors border border-gray-200 dark:border-white/10"
          >
            <BookOpen className="w-3.5 h-3.5" />
            <span>Wikipedia</span>
          </a>
        )}
      </div>
    </motion.div>
  );
};

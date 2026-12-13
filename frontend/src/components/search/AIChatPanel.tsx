import React, { FormEvent, KeyboardEvent, useEffect, useRef, useState } from 'react';
import { ArrowUp, Bot, LoaderCircle, MessageCircle, UserRound } from 'lucide-react';

type ChatMessage = { role: 'user' | 'assistant'; content: string };

const renderInlineMarkdown = (text: string, keyPrefix: string): React.ReactNode[] => {
  const tokens = text.replace(/\\([*_`])/g, '$1').split(/(\*\*[^*]+\*\*|__[^_]+__|`[^`]+`|\*[^*]+\*|_[^_]+_)/g);
  return tokens.map((token, index) => {
    const key = `${keyPrefix}-${index}`;
    if ((token.startsWith('**') && token.endsWith('**')) || (token.startsWith('__') && token.endsWith('__'))) {
      return <strong key={key} className="font-semibold text-slate-900 dark:text-slate-100">{token.slice(2, -2)}</strong>;
    }
    if (token.startsWith('`') && token.endsWith('`')) {
      return <code key={key} className="rounded bg-slate-200/70 px-1 py-0.5 font-mono text-[0.9em] dark:bg-white/10">{token.slice(1, -1)}</code>;
    }
    if ((token.startsWith('*') && token.endsWith('*')) || (token.startsWith('_') && token.endsWith('_'))) {
      return <em key={key}>{token.slice(1, -1)}</em>;
    }
    return token;
  });
};

const renderAssistantContent = (content: string): React.ReactNode => {
  const lines = content.replace(/\r/g, '').replace(/^(\s*\d+)\\\./gm, '$1.').split('\n');
  const blocks: React.ReactNode[] = [];
  let paragraph: string[] = [];
  let index = 0;
  let blockIndex = 0;

  const flushParagraph = () => {
    if (!paragraph.length) return;
    const paragraphIndex = blockIndex++;
    blocks.push(<p key={`p-${paragraphIndex}`}>{renderInlineMarkdown(paragraph.join(' '), `p-${paragraphIndex}`)}</p>);
    paragraph = [];
  };

  while (index < lines.length) {
    const line = lines[index].trim();
    if (!line) {
      flushParagraph();
      index++;
      continue;
    }

    const heading = line.match(/^(#{1,3})\s+(.+)$/);
    if (heading) {
      flushParagraph();
      const HeadingTag = heading[1].length === 1 ? 'h3' : 'h4';
      blocks.push(<HeadingTag key={`h-${index}`} className="font-semibold leading-6 text-slate-900 first:mt-0 dark:text-slate-100">{renderInlineMarkdown(heading[2], `h-${index}`)}</HeadingTag>);
      index++;
      continue;
    }

    const ordered = line.match(/^\d+[.)]\s+(.+)$/);
    const unordered = line.match(/^[-*+]\s+(.+)$/);
    if (ordered || unordered) {
      flushParagraph();
      const isOrdered = Boolean(ordered);
      const listIndex = index++;
      const items = [isOrdered ? ordered![1] : unordered![1]];
      while (index < lines.length) {
        const item = lines[index].trim().match(isOrdered ? /^\d+[.)]\s+(.+)$/ : /^[-*+]\s+(.+)$/);
        if (!item) break;
        items.push(item[1]);
        index++;
      }
      const ListTag = isOrdered ? 'ol' : 'ul';
      blocks.push(
        <ListTag key={`list-${listIndex}`} className={`${isOrdered ? 'list-decimal' : 'list-disc'} space-y-2 pl-5 marker:text-[#687456]`}>
          {items.map((item, itemIndex) => <li key={itemIndex} className="pl-1">{renderInlineMarkdown(item, `list-${listIndex}-${itemIndex}`)}</li>)}
        </ListTag>,
      );
      continue;
    }

    if (line.startsWith('> ')) {
      flushParagraph();
      blocks.push(<blockquote key={`q-${index}`} className="border-l-2 border-[#899374] pl-3 text-slate-600 dark:text-slate-300">{renderInlineMarkdown(line.slice(2), `q-${index}`)}</blockquote>);
      index++;
      continue;
    }

    paragraph.push(line);
    index++;
  }

  flushParagraph();
  return <div className="space-y-3 break-words">{blocks}</div>;
};

const STARTERS = [
  'Explain a tricky idea in simple terms',
  'Help me plan a weekend project',
  'Compare two options I am considering',
];

export const AIChatPanel: React.FC<{ initialPrompt?: string }> = ({ initialPrompt = '' }) => {
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [draft, setDraft] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const autoAsked = useRef('');

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth', block: 'end' });
  }, [messages, busy]);

  const ask = async (raw: string) => {
    const content = raw.trim();
    if (!content || busy) return;
    const next = [...messages, { role: 'user' as const, content }];
    setMessages(next);
    setDraft('');
    setBusy(true);
    setError('');
    try {
      const response = await fetch('/api/ai/chat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ messages: next }),
      });
      const data = await response.json();
      if (!response.ok) throw new Error(data.error || 'The AI could not answer right now.');
      setMessages([...next, { role: 'assistant', content: String(data.answer || '') }]);
    } catch (reason) {
      setMessages(next);
      setError(reason instanceof Error ? reason.message : 'The AI could not answer right now.');
    } finally {
      setBusy(false);
    }
  };

  useEffect(() => {
    const prompt = initialPrompt.trim();
    if (prompt && autoAsked.current !== prompt && messages.length === 0 && !busy) {
      autoAsked.current = prompt;
      void ask(prompt);
    }
    // Initial search is sent once when entering AI mode.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [initialPrompt]);

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    void ask(draft);
  };

  const handleKeyDown = (event: KeyboardEvent<HTMLTextAreaElement>) => {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      void ask(draft);
    }
  };

  return (
    <section className="overflow-hidden rounded-3xl border border-[#deddd5] bg-[#fbfaf7] dark:border-white/10 dark:bg-[#1c1d19]">
      <header className="flex items-center gap-3 border-b border-slate-200/80 px-5 py-4 dark:border-white/10 sm:px-6">
        <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-[#535d45] text-white"><MessageCircle className="h-4 w-4" /></span>
        <div className="min-w-0 flex-1">
          <h2 className="text-sm font-semibold text-slate-900 dark:text-slate-100">JSearch AI</h2>
          <p className="text-xs text-slate-500 dark:text-slate-400">Ask a question, then keep the conversation going</p>
        </div>
        <span className="hidden rounded-full border border-[#deddd5] bg-[#f3f2ec] px-2.5 py-1 text-[11px] font-medium text-[#626457] sm:inline-flex dark:border-white/10 dark:bg-white/[0.04] dark:text-[#c4c5b8]">Chat mode</span>
      </header>

      <div className="min-h-[300px] space-y-5 px-4 py-5 sm:px-6">
        {messages.length === 0 && (
          <div className="mx-auto flex max-w-lg flex-col items-center py-7 text-center">
            <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-2xl bg-[#eeeee7] text-[#667052] dark:bg-white/[0.06] dark:text-[#c2c9b2]"><Bot className="h-6 w-6" /></div>
            <h3 className="text-base font-semibold text-slate-900 dark:text-white">What would you like to figure out?</h3>
            <p className="mt-1 max-w-sm text-sm leading-5 text-slate-500 dark:text-slate-400">Ask questions, explore ideas, or get help working through a problem.</p>
            <div className="mt-5 flex flex-wrap justify-center gap-2">
              {STARTERS.map((starter) => <button key={starter} onClick={() => void ask(starter)} className="rounded-full border border-[#deddd5] px-3 py-1.5 text-xs text-slate-600 transition hover:border-[#a5ad96] hover:text-[#4f5d40] dark:border-white/10 dark:text-slate-300 dark:hover:border-[#858f70] dark:hover:text-[#c6ceb5]">{starter}</button>)}
            </div>
          </div>
        )}

        {messages.map((message, index) => (
          <div key={`${message.role}-${index}`} className={`flex gap-3 ${message.role === 'user' ? 'justify-end' : 'justify-start'}`}>
            {message.role === 'assistant' && <span className="mt-0.5 flex h-7 w-7 shrink-0 items-center justify-center rounded-lg bg-[#535d45] text-white"><Bot className="h-4 w-4" /></span>}
            <div className={`max-w-[88%] rounded-2xl px-4 py-3 text-sm leading-6 ${message.role === 'user' ? 'whitespace-pre-wrap rounded-br-md bg-slate-900 text-white dark:bg-slate-100 dark:text-slate-900' : 'rounded-bl-md bg-slate-50 text-slate-700 dark:bg-white/[0.055] dark:text-slate-200'}`}>
              {message.role === 'assistant' ? renderAssistantContent(message.content) : message.content}
            </div>
            {message.role === 'user' && <span className="mt-0.5 flex h-7 w-7 shrink-0 items-center justify-center rounded-lg bg-slate-200 text-slate-600 dark:bg-white/10 dark:text-slate-300"><UserRound className="h-4 w-4" /></span>}
          </div>
        ))}
        {busy && <div className="flex items-center gap-3 text-sm text-slate-500 dark:text-slate-400"><span className="flex h-7 w-7 items-center justify-center rounded-lg bg-[#535d45] text-white"><Bot className="h-4 w-4" /></span><LoaderCircle className="h-4 w-4 animate-spin" /> Thinking...</div>}
        {error && <p role="alert" className="ml-10 text-sm text-rose-600 dark:text-rose-300">{error}</p>}
        <div ref={messagesEndRef} />
      </div>

      <form onSubmit={handleSubmit} className="border-t border-slate-200/80 p-4 dark:border-white/10 sm:px-5">
        <div className="flex items-end gap-3 rounded-2xl border border-[#d8d7ce] bg-white p-2 shadow-sm transition focus-within:border-[#899374] focus-within:ring-4 focus-within:ring-[#697753]/10 dark:border-white/15 dark:bg-white/[0.035] dark:focus-within:border-[#858f70]">
          <textarea value={draft} onChange={(event) => setDraft(event.target.value)} onKeyDown={handleKeyDown} rows={1} maxLength={4000} placeholder="Message JSearch AI…" aria-label="Message JSearch AI" className="max-h-36 min-h-10 flex-1 resize-y bg-transparent px-2 py-2 text-sm leading-5 text-slate-900 outline-none placeholder:text-slate-400 dark:text-white dark:placeholder:text-slate-500" />
          <button type="submit" disabled={!draft.trim() || busy} aria-label="Send message" className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[#535d45] text-white transition hover:bg-[#424b37] disabled:cursor-not-allowed disabled:bg-slate-300 dark:disabled:bg-white/10"><ArrowUp className="h-4 w-4" /></button>
        </div>
        <p className="mt-2 px-1 text-[11px] leading-4 text-slate-500 dark:text-slate-500">AI can make mistakes. JSearch AI does not answer questions about sex or sexual topics.</p>
      </form>
    </section>
  );
};

import React, { FormEvent, KeyboardEvent, useEffect, useRef, useState } from 'react';
import { ArrowUp, Bot, LoaderCircle, MessageCircle, UserRound } from 'lucide-react';

type ChatMessage = { role: 'user' | 'assistant'; content: string };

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
            <div className={`max-w-[88%] whitespace-pre-wrap rounded-2xl px-4 py-3 text-sm leading-6 ${message.role === 'user' ? 'rounded-br-md bg-slate-900 text-white dark:bg-slate-100 dark:text-slate-900' : 'rounded-bl-md bg-slate-50 text-slate-700 dark:bg-white/[0.055] dark:text-slate-200'}`}>{message.content}</div>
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

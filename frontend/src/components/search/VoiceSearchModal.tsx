import React from 'react';
import { motion, AnimatePresence } from 'motion/react';
import { Mic, MicOff, X, Sparkles } from 'lucide-react';

interface VoiceSearchModalProps {
  isOpen: boolean;
  transcript: string;
  error: string | null;
  onClose: () => void;
  onStop: () => void;
}

export const VoiceSearchModal: React.FC<VoiceSearchModalProps> = ({
  isOpen,
  transcript,
  error,
  onClose,
  onStop,
}) => {
  if (!isOpen) return null;

  return (
    <AnimatePresence>
      <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-gray-950/60 backdrop-blur-md">
        <motion.div
          initial={{ opacity: 0, scale: 0.9 }}
          animate={{ opacity: 1, scale: 1 }}
          exit={{ opacity: 0, scale: 0.9 }}
          className="relative w-full max-w-md bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-800 rounded-3xl p-8 text-center shadow-2xl overflow-hidden"
        >
          {/* Close button */}
          <button
            onClick={onClose}
            className="absolute top-4 right-4 p-2 text-gray-400 hover:text-gray-600 dark:hover:text-gray-200 rounded-full hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>

          {/* Animated Microphone Pulse */}
          <div className="relative my-8 flex items-center justify-center">
            {/* Outer ripples */}
            <motion.div
              animate={{ scale: [1, 1.4, 1], opacity: [0.6, 0.1, 0.6] }}
              transition={{ repeat: Infinity, duration: 2, ease: 'easeInOut' }}
              className="absolute w-28 h-28 rounded-full bg-blue-500/20 dark:bg-blue-500/30"
            />
            <motion.div
              animate={{ scale: [1, 1.25, 1], opacity: [0.8, 0.2, 0.8] }}
              transition={{ repeat: Infinity, duration: 1.5, ease: 'easeInOut' }}
              className="absolute w-20 h-20 rounded-full bg-blue-600/30 dark:bg-blue-500/40"
            />

            {/* Core mic button */}
            <div className="relative z-10 w-16 h-16 rounded-full bg-gradient-to-tr from-blue-600 to-indigo-600 text-white flex items-center justify-center shadow-lg shadow-blue-500/30">
              <Mic className="w-8 h-8 animate-pulse" />
            </div>
          </div>

          <h3 className="text-xl font-bold text-gray-900 dark:text-white flex items-center justify-center gap-2">
            <span>Listening...</span>
            <Sparkles className="w-5 h-5 text-amber-400 animate-spin" />
          </h3>

          <p className="mt-2 text-sm text-gray-500 dark:text-gray-400">
            Say something like <span className="text-blue-600 dark:text-blue-400 font-medium">"React 19 Server Components"</span>
          </p>

          {/* Transcript Box */}
          <div className="mt-6 p-4 min-h-[70px] bg-gray-50 dark:bg-gray-800/60 rounded-2xl border border-gray-200 dark:border-gray-700/60 text-sm font-medium text-gray-800 dark:text-gray-200 flex items-center justify-center italic">
            {transcript ? (
              <span>"{transcript}"</span>
            ) : error ? (
              <span className="text-amber-500 not-italic">{error}</span>
            ) : (
              <span className="text-gray-400 dark:text-gray-500 not-italic">Speak into your microphone...</span>
            )}
          </div>

          {/* Stop listening button */}
          <div className="mt-6 flex items-center justify-center gap-3">
            <button
              onClick={onStop}
              className="px-5 py-2.5 rounded-2xl bg-red-50 dark:bg-red-950/40 text-red-600 dark:text-red-400 hover:bg-red-100 dark:hover:bg-red-900/50 font-semibold text-xs border border-red-200 dark:border-red-800 transition-colors flex items-center gap-2"
            >
              <MicOff className="w-4 h-4" />
              <span>Cancel Listening</span>
            </button>
          </div>
        </motion.div>
      </div>
    </AnimatePresence>
  );
};

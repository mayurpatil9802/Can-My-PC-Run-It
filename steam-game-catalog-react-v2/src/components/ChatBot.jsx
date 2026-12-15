import React, { useEffect, useRef, useState } from 'react';
import {
  Bot,
  Send,
  Sparkles,
  ExternalLink,
  RotateCcw,
  X,
  Cpu,
  Gamepad2,
  ArrowLeft,
} from 'lucide-react';
import { streamChatResponse } from '../services/chatApi';

export default function ChatBot({
  selectedGame = null,
  userPc = null,
  standalone = false,
  standaloneUrl = '#/chatbot',
  onClose = null,
  onExitStandalone = null,
}) {
  const [messages, setMessages] = useState(() => [
    {
      id: 'welcome',
      role: 'assistant',
      text: standalone
        ? 'Hi! You are using the Standalone Game & PC Spec Chatbot. Ask about system requirements, game compatibility, platforms, or pricing.'
        : selectedGame
        ? `Hi! Ask me anything about ${selectedGame.name} or your PC compatibility.`
        : 'Hi! Ask me about game specs, compatibility, or titles in the catalog.',
    },
  ]);
  const [input, setInput] = useState('');
  const [sending, setSending] = useState(false);
  const bottomRef = useRef(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, sending]);

  const handleSend = async (textToSend) => {
    const trimmed = (textToSend ?? input).trim();
    if (!trimmed || sending) return;

    const userMsg = {
      id: `${Date.now()}-u`,
      role: 'user',
      text: trimmed,
    };
    const assistantId = `${Date.now()}-a`;

    setMessages((prev) => [
      ...prev,
      userMsg,
      { id: assistantId, role: 'assistant', text: '' },
    ]);
    if (textToSend === undefined) setInput('');
    setSending(true);

    try {
      const context = [];
      if (selectedGame) {
        context.push(`Selected game: ${selectedGame.name} (Steam AppID ${selectedGame.steam_appid}).`);
      }
      if (userPc) {
        context.push(
          `Available PC profile: ${userPc.os}, ${userPc.ramGb} GB RAM, ${userPc.vramMb} MB VRAM, and ${userPc.freeStorageGb} GB free storage. CPU/GPU model and benchmark scores are not set, so compatibility cannot be confirmed from this profile alone.`
        );
      }
      const query = context.length ? `${trimmed}\n\n${context.join('\n')}` : trimmed;

      await streamChatResponse({ query, pcSpecs: null }, (message) => {
        setMessages((prev) =>
          prev.map((item) =>
            item.id === assistantId
              ? { ...item, text: item.text ? `${item.text}\n\n${message}` : message }
              : item
          )
        );
      });
    } catch (err) {
      setMessages((prev) =>
        prev.map((item) =>
          item.id === assistantId
            ? {
                ...item,
                text: [
                  item.text,
                  `Chat request failed: ${err.message || 'Unable to reach the chat service.'}`,
                ]
                  .filter(Boolean)
                  .join('\n\n'),
              }
            : item
        )
      );
    } finally {
      setSending(false);
    }
  };

  const handleReset = () => {
    setMessages([
      {
        id: `${Date.now()}-reset`,
        role: 'assistant',
        text: 'Chat cleared. What would you like to check next?',
      },
    ]);
  };

  const quickPrompts = selectedGame
    ? [
        `Can my PC run ${selectedGame.name}?`,
        `Show minimum specs for ${selectedGame.name}`,
        `Is ${selectedGame.name} free or paid?`,
      ]
    : [
        'Can my PC run Portal 2?',
        'Compare game prices',
        'Which games support Linux?',
      ];

  return (
    <div
      className={`flex flex-col bg-[#0d111a] text-slate-100 ${
        standalone
          ? 'min-h-screen w-full'
          : 'h-full w-full border-l border-slate-800 shadow-2xl'
      }`}
    >
      {/* Header */}
      <div className="border-b border-slate-800 bg-[#090c14] px-4 py-3.5">
        <div className="mx-auto flex w-full max-w-4xl items-center justify-between gap-2">
          <div className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-cyan-500/15 text-cyan-400 ring-1 ring-cyan-500/30">
              <Bot className="h-5 w-5" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h2 className="text-sm font-bold text-white">Game & Spec Assistant</h2>
                {standalone && (
                  <span className="rounded bg-emerald-500/15 px-1.5 py-0.5 font-mono text-[10px] text-emerald-300">
                    STANDALONE URL
                  </span>
                )}
              </div>
              <p className="text-[11px] text-slate-400">
                {selectedGame ? `Context: ${selectedGame.name}` : 'Independent Chatbot Component'}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-1.5">
            {standalone && onExitStandalone && (
              <button
                type="button"
                onClick={onExitStandalone}
                className="inline-flex items-center gap-1 rounded-lg border border-slate-700 bg-slate-900 px-2.5 py-1.5 text-[11px] font-medium text-slate-200 hover:border-cyan-400 hover:text-cyan-300"
              >
                <ArrowLeft className="h-3 w-3" />
                <span>Catalog</span>
              </button>
            )}

            {!standalone && (
              <a
                href={standaloneUrl}
                target="_blank"
                rel="noreferrer"
                title="Open standalone chatbot URL"
                className="inline-flex items-center gap-1 rounded-lg border border-slate-700 bg-slate-900 px-2.5 py-1.5 text-[11px] font-medium text-slate-300 hover:border-cyan-400 hover:text-cyan-300"
              >
                <span>Chatbot URL</span>
                <ExternalLink className="h-3 w-3" />
              </a>
            )}

            <button
              type="button"
              onClick={handleReset}
              title="Reset chat"
              className="rounded-lg border border-slate-800 bg-slate-900 p-1.5 text-slate-400 hover:border-slate-700 hover:text-white"
            >
              <RotateCcw className="h-3.5 w-3.5" />
            </button>

            {!standalone && onClose && (
              <button
                type="button"
                onClick={onClose}
                title="Close chatbot"
                className="rounded-lg border border-slate-800 bg-slate-900 p-1.5 text-slate-400 hover:border-slate-700 hover:text-white"
              >
                <X className="h-4 w-4" />
              </button>
            )}
          </div>
        </div>
      </div>

      {/* Active Context Strip */}
      {(selectedGame || userPc) && (
        <div className="border-b border-slate-800/70 bg-[#101522] px-4 py-2">
          <div className="mx-auto flex w-full max-w-4xl flex-wrap items-center gap-2 text-[11px] text-slate-300">
            {selectedGame && (
              <span className="inline-flex items-center gap-1 rounded-md bg-cyan-500/10 px-2 py-0.5 text-cyan-300">
                <Gamepad2 className="h-3 w-3" />
                {selectedGame.name}
              </span>
            )}
            {userPc && (
              <span className="inline-flex items-center gap-1 rounded-md bg-slate-800 px-2 py-0.5 font-mono text-slate-300">
                <Cpu className="h-3 w-3 text-emerald-400" />
                {userPc.os} • {userPc.ramGb}GB RAM
              </span>
            )}
          </div>
        </div>
      )}

      {/* Messages */}
      <div className="flex-1 overflow-y-auto px-4 py-4">
        <div className="mx-auto w-full max-w-4xl space-y-3">
          {messages.map((msg) => {
            const isUser = msg.role === 'user';
            return (
              <div
                key={msg.id}
                className={`flex ${isUser ? 'justify-end' : 'justify-start'}`}
              >
                <div
                  className={`max-w-[85%] whitespace-pre-line rounded-2xl px-3.5 py-2.5 text-xs leading-relaxed sm:text-sm ${
                    isUser
                      ? 'bg-cyan-500 font-medium text-slate-950'
                      : 'border border-slate-800 bg-[#131a29] text-slate-200'
                  }`}
                >
                  {msg.text}
                </div>
              </div>
            );
          })}

          {sending && (
            <div className="flex justify-start">
              <div className="inline-flex items-center gap-1.5 rounded-2xl border border-slate-800 bg-[#131a29] px-3.5 py-2 text-xs text-slate-400">
                <Sparkles className="h-3.5 w-3.5 animate-pulse text-cyan-400" />
                Thinking...
              </div>
            </div>
          )}
          <div ref={bottomRef} />
        </div>
      </div>

      {/* Quick Prompts */}
      <div className="border-t border-slate-800/70 bg-[#0b0f18] px-4 py-2">
        <div className="mx-auto flex w-full max-w-4xl gap-1.5 overflow-x-auto">
          {quickPrompts.map((prompt) => (
            <button
              key={prompt}
              type="button"
              onClick={() => handleSend(prompt)}
              className="shrink-0 rounded-full border border-slate-700/80 bg-slate-900 px-3 py-1 text-[11px] text-slate-300 transition hover:border-cyan-400 hover:text-cyan-300"
            >
              {prompt}
            </button>
          ))}
        </div>
      </div>

      {/* Composer */}
      <form
        onSubmit={(e) => {
          e.preventDefault();
          handleSend();
        }}
        className="border-t border-slate-800 bg-[#090c14] p-3"
      >
        <div className="mx-auto flex w-full max-w-4xl items-center gap-2">
          <input
            type="text"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Ask about game specs, compatibility, or pricing..."
            className="flex-1 rounded-xl border border-slate-800 bg-[#0d111a] px-3.5 py-2 text-xs text-white placeholder-slate-500 outline-none focus:border-cyan-400 sm:text-sm"
          />
          <button
            type="submit"
            disabled={!input.trim() || sending}
            className="inline-flex items-center gap-1.5 rounded-xl bg-cyan-500 px-3.5 py-2 text-xs font-bold text-slate-950 transition hover:bg-cyan-400 disabled:cursor-not-allowed disabled:opacity-40 sm:text-sm"
          >
            <Send className="h-4 w-4" />
            <span>Send</span>
          </button>
        </div>
      </form>
    </div>
  );
}

import React, { useDeferredValue, useEffect, useMemo, useState } from 'react';
import { Bot, Gamepad2, Search } from 'lucide-react';
import GameListItem from './components/GameListItem';
import GameDetailView from './components/GameDetailView';
import ChatBot from './components/ChatBot';
import { fetchGameDetails, fetchSteamGames } from './services/gamesApi';
import { checkUserPcAgainstGame } from './utils/steamParser';

function isChatbotOnlyUrl() {
  if (typeof window === 'undefined') return false;
  const hash = window.location.hash.toLowerCase();
  const path = window.location.pathname.toLowerCase();
  const params = new URLSearchParams(window.location.search);
  return (
    hash === '#/chatbot' ||
    hash === '#chatbot' ||
    path.endsWith('/chatbot') ||
    params.get('view') === 'chatbot'
  );
}

export default function App() {
  const [chatbotOnly, setChatbotOnly] = useState(isChatbotOnlyUrl);
  const [chatOpen, setChatOpen] = useState(false);

  const [games, setGames] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [detailLoading, setDetailLoading] = useState(false);
  const [detailError, setDetailError] = useState('');
  const [gameDetails, setGameDetails] = useState(null);
  const [page, setPage] = useState(0);
  const [pageInfo, setPageInfo] = useState({ total: 0, totalPages: 1 });
  const [selectedAppId, setSelectedAppId] = useState(null);
  const [search, setSearch] = useState('');
  const deferredSearch = useDeferredValue(search);

  const [userPc, setUserPc] = useState({
    os: 'windows',
    ramGb: 16,
    vramMb: 4096,
    freeStorageGb: 150,
  });

  useEffect(() => {
    const syncUrlMode = () => setChatbotOnly(isChatbotOnlyUrl());
    window.addEventListener('hashchange', syncUrlMode);
    window.addEventListener('popstate', syncUrlMode);
    return () => {
      window.removeEventListener('hashchange', syncUrlMode);
      window.removeEventListener('popstate', syncUrlMode);
    };
  }, []);

  useEffect(() => {
    // Skip fetching catalog data when the user opens only the chatbot URL
    if (chatbotOnly) {
      setLoading(false);
      return;
    }

    let active = true;
    setLoading(true);
    setError('');
    fetchSteamGames({ page, size: 20 })
      .then(({ games: list, total, totalPages }) => {
        if (!active) return;
        setGames(list);
        setPageInfo({ total, totalPages });
        setSelectedAppId(list[0]?.steam_appid ?? list[0]?.name ?? null);
        setLoading(false);
      })
      .catch((err) => {
        if (!active) return;
        setError(err.message || 'Failed to load games');
        setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [chatbotOnly, page]);

  useEffect(() => {
    const selectedListGame = games.find(
      (game) => (game.steam_appid ?? game.name) === selectedAppId
    );
    const appId = selectedListGame?.steam_appid;
    if (appId == null) {
      setGameDetails(null);
      setDetailError('');
      setDetailLoading(false);
      return undefined;
    }

    const controller = new AbortController();
    setGameDetails(null);
    setDetailError('');
    setDetailLoading(true);
    fetchGameDetails(appId, { signal: controller.signal })
      .then((details) => setGameDetails(details))
      .catch((err) => {
        if (err.name !== 'AbortError') {
          setDetailError(err.message || 'Failed to load game details');
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setDetailLoading(false);
      });

    return () => controller.abort();
  }, [games, selectedAppId]);

  const handleChangePc = (field, value) => {
    setUserPc((prev) => ({ ...prev, [field]: value }));
  };

  const filteredGames = useMemo(() => {
    const q = deferredSearch.trim().toLowerCase();
    if (!q) return games;
    return games.filter((g) => {
      const nameMatch = (g.name || '').toLowerCase().includes(q);
      const genreMatch = (g.genres || []).some((gen) =>
        (gen.description || '').toLowerCase().includes(q)
      );
      const devMatch = (g.developers || []).some((d) => d.toLowerCase().includes(q));
      return nameMatch || genreMatch || devMatch;
    });
  }, [games, deferredSearch]);

  const selectedListGame = useMemo(() => {
    if (selectedAppId == null) return null;
    return games.find((g) => (g.steam_appid ?? g.name) === selectedAppId) || null;
  }, [games, selectedAppId]);

  const selectedGame =
    gameDetails &&
    String(gameDetails.steam_appid) === String(selectedListGame?.steam_appid)
      ? gameDetails
      : selectedListGame;

  const selectedCompat = useMemo(() => {
    if (!selectedGame) return null;
    return checkUserPcAgainstGame(selectedGame, userPc);
  }, [selectedGame, userPc]);

  const exitStandaloneChatbot = () => {
    window.location.hash = '';
    setChatbotOnly(false);
  };

  // Dedicated chatbot-only view when user visits #/chatbot, /chatbot, or ?view=chatbot
  if (chatbotOnly) {
    return (
      <ChatBot
        standalone
        onExitStandalone={exitStandaloneChatbot}
      />
    );
  }

  const standaloneChatbotUrl = `${window.location.origin}${window.location.pathname}#/chatbot`;

  return (
    <div className="min-h-screen bg-[#07090f] text-slate-100">
      {/* Top Header */}
      <header className="sticky top-0 z-20 border-b border-slate-800/80 bg-[#07090f]/90 backdrop-blur-md">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-3.5 sm:px-6 lg:px-8">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-gradient-to-br from-cyan-400 to-blue-600 text-slate-950 shadow-lg shadow-cyan-500/20">
              <Gamepad2 className="h-5 w-5 stroke-[2.4]" />
            </div>
            <div>
              <h1 className="text-lg font-extrabold tracking-tight text-white sm:text-xl">
                Game Catalog & <span className="text-cyan-400">Full Spec Viewer</span>
              </h1>
              <p className="text-xs text-slate-400">
                Browse games by header image & title — click any game to view complete JSON data
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2.5">
            <span className="hidden rounded-lg border border-slate-800 bg-slate-900 px-3 py-1.5 font-mono text-xs text-slate-300 sm:inline-block">
              {pageInfo.total} Games
            </span>

            <a
              href="#/chatbot"
              title="Open standalone chatbot URL"
              className="hidden rounded-lg border border-slate-700 bg-slate-900 px-3 py-2 font-mono text-xs text-slate-300 hover:border-cyan-400 hover:text-cyan-300 md:inline-block"
            >
              #/chatbot
            </a>

            <button
              type="button"
              onClick={() => setChatOpen((prev) => !prev)}
              className="inline-flex items-center gap-2 rounded-xl bg-cyan-500 px-3.5 py-2 text-xs font-bold text-slate-950 shadow-lg shadow-cyan-500/20 transition hover:bg-cyan-400 sm:text-sm"
            >
              <Bot className="h-4 w-4" />
              <span>{chatOpen ? 'Close Chatbot' : 'Chatbot'}</span>
            </button>
          </div>
        </div>
      </header>

      {/* Main Master-Detail Layout */}
      <main className="mx-auto grid max-w-7xl grid-cols-1 gap-6 px-4 py-6 sm:px-6 lg:grid-cols-12 lg:px-8">
        {/* Left Column: Game List */}
        <aside className="space-y-3 lg:col-span-4">
          <div className="relative">
            <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Filter this page by game name, genre, studio..."
              className="w-full rounded-xl border border-slate-800 bg-[#0d111a] py-2.5 pl-9 pr-3 text-sm text-white placeholder-slate-500 outline-none focus:border-cyan-400"
            />
          </div>

          {error ? (
            <div className="rounded-xl border border-rose-500/40 bg-rose-500/10 p-4 text-xs text-rose-300">
              {error}
            </div>
          ) : loading ? (
            <div className="space-y-2.5">
              {[1, 2, 3].map((n) => (
                <div
                  key={n}
                  className="h-20 animate-pulse rounded-xl border border-slate-800 bg-[#0d111a]"
                />
              ))}
            </div>
          ) : filteredGames.length === 0 ? (
            <div className="rounded-xl border border-slate-800 bg-[#0d111a] p-6 text-center text-xs text-slate-400">
              No games match "{search}".
            </div>
          ) : (
            <div className="space-y-2.5">
              {filteredGames.map((game, idx) => {
                const key = game.steam_appid ?? game.name ?? idx;
                const isSelected = (game.steam_appid ?? game.name) === selectedAppId;
                const compat = checkUserPcAgainstGame(game, userPc);
                return (
                  <GameListItem
                    key={key}
                    game={game}
                    isSelected={isSelected}
                    compat={compat}
                    onSelect={(g) => setSelectedAppId(g.steam_appid ?? g.name)}
                  />
                );
              })}
            </div>
          )}

          {!loading && !error && pageInfo.totalPages > 1 && (
            <div className="flex items-center justify-between rounded-xl border border-slate-800 bg-[#0d111a] px-3 py-2 text-xs text-slate-400">
              <button
                type="button"
                disabled={page === 0}
                onClick={() => setPage((current) => Math.max(0, current - 1))}
                className="rounded-lg px-2 py-1 font-semibold text-slate-200 hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-40"
              >
                Previous
              </button>
              <span>
                Page {page + 1} of {pageInfo.totalPages} · {pageInfo.total} games
              </span>
              <button
                type="button"
                disabled={page + 1 >= pageInfo.totalPages}
                onClick={() => setPage((current) => Math.min(pageInfo.totalPages - 1, current + 1))}
                className="rounded-lg px-2 py-1 font-semibold text-slate-200 hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-40"
              >
                Next
              </button>
            </div>
          )}
        </aside>

        {/* Right Column: Selected Game Details */}
        <section className="lg:col-span-8">
          {detailLoading && (
            <div className="mb-3 rounded-xl border border-cyan-500/30 bg-cyan-500/10 px-4 py-2 text-xs text-cyan-200">
              Loading full game details...
            </div>
          )}
          {detailError && (
            <div className="mb-3 rounded-xl border border-rose-500/40 bg-rose-500/10 px-4 py-2 text-xs text-rose-300">
              {detailError}
            </div>
          )}
          <GameDetailView
            game={selectedGame}
            userPc={userPc}
            onChangePc={handleChangePc}
            compat={selectedCompat}
            onClose={() => setSelectedAppId(null)}
          />
        </section>
      </main>

      {/* Slide-over Chatbot Drawer */}
      {chatOpen && (
        <div className="fixed inset-0 z-40 flex justify-end bg-black/60 backdrop-blur-[2px]">
          <div className="h-full w-full max-w-md">
            <ChatBot
              selectedGame={selectedGame}
              userPc={userPc}
              standalone={false}
              standaloneUrl={standaloneChatbotUrl}
              onClose={() => setChatOpen(false)}
            />
          </div>
        </div>
      )}
    </div>
  );
}

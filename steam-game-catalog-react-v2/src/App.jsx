import React, { useDeferredValue, useEffect, useMemo, useState } from 'react';
import { Gamepad2, Search } from 'lucide-react';
import GameListItem from './components/GameListItem';
import GameDetailView from './components/GameDetailView';
import { fetchSteamGames, fetchGameDetail } from './services/gamesApi';
import { checkUserPcAgainstGame } from './utils/steamParser';

export default function App() {
  const [games, setGames] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedAppId, setSelectedAppId] = useState(null);
  const [search, setSearch] = useState('');
  const deferredSearch = useDeferredValue(search);

  // Selected game detail fetched from backend API
  const [detailGame, setDetailGame] = useState(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [detailError, setDetailError] = useState('');

  // User PC specs for compatibility badge & detail check
  const [userPc, setUserPc] = useState({
    os: 'windows',
    ramGb: 16,
    vramMb: 4096,
    freeStorageGb: 150,
  });

  useEffect(() => {
    let active = true;
    fetchSteamGames()
      .then((list) => {
        if (!active) return;
        setGames(list);
        if (list.length > 0) {
          setSelectedAppId(list[0].steam_appid ?? list[0].name);
        }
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
  }, []);

  // Fetch full detail for the currently selected game from the backend
  useEffect(() => {
    if (!selectedAppId) {
      setDetailGame(null);
      setDetailLoading(false);
      setDetailError('');
      return;
    }
    setDetailGame(null);
    setDetailLoading(true);
    setDetailError('');
    fetchGameDetail(selectedAppId)
      .then((detail) => {
        if (!detail) {
          setDetailError('Game detail not found');
        }
        setDetailGame(detail || null);
        setDetailLoading(false);
      })
      .catch((err) => {
        setDetailError(err.message || 'Failed to load game detail');
        setDetailLoading(false);
        setDetailGame(null);
      });
  }, [selectedAppId]);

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

  const localSelectedGame = useMemo(() => {
    if (!selectedAppId) return null;
    return (
      games.find((g) => (g.steam_appid ?? g.name) === selectedAppId) || null
    );
  }, [games, selectedAppId]);

  // Prefer backend-fetched detail; fall back to local catalog match while loading
  const selectedGame = detailGame ?? localSelectedGame;

  const selectedCompat = useMemo(() => {
    if (!selectedGame) return null;
    return checkUserPcAgainstGame(selectedGame, userPc);
  }, [selectedGame, userPc]);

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

          <span className="rounded-lg border border-slate-800 bg-slate-900 px-3 py-1.5 font-mono text-xs text-slate-300">
            {games.length} Games
          </span>
        </div>
      </header>

      {/* Main Master-Detail Layout */}
      <main className="mx-auto grid max-w-7xl grid-cols-1 gap-6 px-4 py-6 sm:px-6 lg:grid-cols-12 lg:px-8">
        {/* Left Column: Game List (Header Image + Game Name) */}
        <aside className="space-y-3 lg:col-span-4">
          <div className="relative">
            <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Filter by game name, genre, studio..."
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
        </aside>

        {/* Right Column: All Data for Selected Game */}
        <section className="lg:col-span-8">
          {detailLoading ? (
            <div className="flex h-full items-center justify-center rounded-2xl border border-dashed border-slate-800 bg-[#0d111a] p-8 text-center">
              <div className="animate-spin h-8 w-8 border-4 border-cyan-400/30 border-t-cyan-400 rounded-full mb-3" />
              <p className="text-xs text-slate-400">Loading game detail...</p>
            </div>
          ) : detailError ? (
            <div className="flex h-full items-center justify-center rounded-2xl border border-dashed border-rose-500/40 bg-[#0d111a] p-8 text-center">
              <p className="text-xs text-rose-300">{detailError}</p>
              {selectedAppId && (
                <button
                  type="button"
                  onClick={() => {
                    setDetailGame(null);
                    setDetailLoading(true);
                    setDetailError('');
                    fetchGameDetail(selectedAppId)
                      .then((d) => {
                        setDetailGame(d || null);
                        setDetailLoading(false);
                      })
                      .catch(() => {
                        setDetailError('Failed to reload game detail');
                        setDetailLoading(false);
                        setDetailGame(null);
                      });
                  }}
                  className="mt-2 rounded-lg border border-cyan-400/30 bg-cyan-500/10 px-3 py-1 text-xs font-medium text-cyan-300 hover:bg-cyan-500/20"
                >
                  Retry
                </button>
              )}
            </div>
          ) : (
            <GameDetailView
              game={selectedGame}
              userPc={userPc}
              onChangePc={handleChangePc}
              compat={selectedCompat}
              onClose={() => setSelectedAppId(null)}
            />
          )}
        </section>
      </main>
    </div>
  );
}

import React, { memo } from 'react';
import {
  CheckCircle2,
  AlertTriangle,
  XCircle,
  Monitor,
  Apple,
  Terminal,
  Trophy,
} from 'lucide-react';

const COMPAT_BADGE = {
  pass: {
    label: 'Supported',
    cls: 'bg-emerald-500/15 text-emerald-300 border-emerald-500/40',
    Icon: CheckCircle2,
  },
  warn: {
    label: 'Min Only',
    cls: 'bg-amber-500/15 text-amber-300 border-amber-500/40',
    Icon: AlertTriangle,
  },
  fail: {
    label: 'Check Specs',
    cls: 'bg-rose-500/15 text-rose-300 border-rose-500/40',
    Icon: XCircle,
  },
  unknown: {
    label: 'Ready',
    cls: 'bg-cyan-500/15 text-cyan-300 border-cyan-500/40',
    Icon: CheckCircle2,
  },
};

const GameListItem = memo(function GameListItem({ game, isSelected, compat, onSelect }) {
  const badge = COMPAT_BADGE[compat?.status || 'unknown'];
  const BadgeIcon = badge.Icon;

  const priceLabel = game.is_free
    ? 'Free'
    : game.price_overview?.final_formatted || 'Paid';

  const genresText = (game.genres || []).map((g) => g.description).join(', ') || 'Game';

  return (
    <button
      type="button"
      onClick={() => onSelect(game)}
      className={`group flex w-full items-center gap-3.5 rounded-xl border p-2.5 text-left transition-all ${
        isSelected
          ? 'border-cyan-400 bg-cyan-500/10 shadow-[0_0_20px_-5px_rgba(34,211,238,0.3)]'
          : 'border-slate-800/90 bg-[#0d111a] hover:border-slate-700 hover:bg-[#121824]'
      }`}
    >
      {/* Header Image */}
      <div className="relative h-16 w-28 shrink-0 overflow-hidden rounded-lg border border-slate-800 bg-slate-950">
        {game.header_image ? (
          <img
            src={game.header_image}
            alt={game.name}
            loading="lazy"
            className="h-full w-full object-cover transition-transform duration-200 group-hover:scale-105"
          />
        ) : (
          <div className="flex h-full w-full items-center justify-center font-mono text-xs text-slate-500">
            NO IMG
          </div>
        )}
      </div>

      {/* Game Name + Quick Metadata */}
      <div className="min-w-0 flex-1">
        <div className="flex items-start justify-between gap-2">
          <h3
            className={`truncate text-sm font-bold ${
              isSelected ? 'text-cyan-300' : 'text-white group-hover:text-cyan-200'
            }`}
          >
            {game.name}
          </h3>
          <span
            className={`inline-flex shrink-0 items-center gap-1 rounded-full border px-2 py-0.5 text-[10px] font-semibold ${badge.cls}`}
          >
            <BadgeIcon className="h-3 w-3" />
            {badge.label}
          </span>
        </div>

        <div className="mt-1 flex flex-wrap items-center gap-2 text-[11px] text-slate-400">
          <span className="font-mono font-semibold text-emerald-400">{priceLabel}</span>
          <span>•</span>
          <span className="truncate">{genresText}</span>
          {game.metacritic?.score && (
            <>
              <span>•</span>
              <span className="inline-flex items-center gap-0.5 font-mono text-amber-300">
                <Trophy className="h-3 w-3" />
                {game.metacritic.score}
              </span>
            </>
          )}
        </div>

        {/* Platforms row */}
        <div className="mt-1.5 flex items-center gap-2 text-[11px] text-slate-500">
          {game.platforms?.windows && (
            <span className="inline-flex items-center gap-1 text-slate-300">
              <Monitor className="h-3 w-3 text-sky-400" /> Win
            </span>
          )}
          {game.platforms?.mac && (
            <span className="inline-flex items-center gap-1 text-slate-300">
              <Apple className="h-3 w-3 text-slate-200" /> Mac
            </span>
          )}
          {game.platforms?.linux && (
            <span className="inline-flex items-center gap-1 text-slate-300">
              <Terminal className="h-3 w-3 text-amber-400" /> Linux
            </span>
          )}
          {game.steam_appid != null && (
            <span className="ml-auto font-mono text-[10px] text-slate-500">
              AppID #{game.steam_appid}
            </span>
          )}
        </div>
      </div>
    </button>
  );
});

export default GameListItem;

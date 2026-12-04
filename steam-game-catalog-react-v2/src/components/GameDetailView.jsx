import React, { useEffect, useState } from 'react';
import {
  ExternalLink,
  Image as ImageIcon,
  Layers,
  Tag,
  ShieldAlert,
  Globe,
  ShoppingBag,
  Languages,
  Code2,
  Calendar,
  ThumbsUp,
  Award,
  X,
} from 'lucide-react';
import { cleanSteamHtml, parsePcRequirements } from '../utils/steamParser';
import PcSpecTester from './PcSpecTester';

export default function GameDetailView({
  game,
  userPc,
  onChangePc,
  compat,
  onClose,
}) {
  const [activeScreenshot, setActiveScreenshot] = useState(0);
  const [reqTab, setReqTab] = useState('pc'); // 'pc' | 'mac' | 'linux'
  const [showRawJson, setShowRawJson] = useState(false);

  useEffect(() => {
    setActiveScreenshot(0);
    setReqTab('pc');
    setShowRawJson(false);
  }, [game]);

  if (!game) {
    return (
      <div className="flex h-full min-h-[420px] flex-col items-center justify-center rounded-2xl border border-dashed border-slate-800 bg-[#0d111a] p-8 text-center">
        <ImageIcon className="mb-3 h-10 w-10 text-slate-600" />
        <h3 className="text-base font-bold text-slate-200">Select a Game to View All Data</h3>
        <p className="mt-1 max-w-md text-xs text-slate-400">
          Click any game from the list on the left to inspect its header, screenshots, system
          requirements, pricing packages, age ratings, categories, and full JSON fields.
        </p>
      </div>
    );
  }

  const screenshots = game.screenshots || [];
  const currentShot = screenshots[activeScreenshot] || null;
  const pcReqs = parsePcRequirements(game.pc_requirements);
  const macReqText = cleanSteamHtml(game.mac_requirements?.minimum || '');
  const linuxReqText = cleanSteamHtml(game.linux_requirements?.minimum || '');
  const languagesText = cleanSteamHtml(game.supported_languages || '');
  const aboutText = cleanSteamHtml(game.about_the_game || game.detailed_description || '');

  const ratingEntries = game.ratings ? Object.entries(game.ratings) : [];
  const packageSubs = (game.package_groups || []).flatMap((pg) => pg.subs || []);

  return (
    <div
      className="overflow-hidden rounded-2xl border border-slate-800 bg-[#0d111a] shadow-2xl"
      style={
        game.background_raw || game.background
          ? {
              backgroundImage: `linear-gradient(to bottom, rgba(13, 17, 26, 0.86), rgba(13, 17, 26, 0.98)), url("${
                game.background_raw || game.background
              }")`,
              backgroundSize: 'cover',
              backgroundPosition: 'center top',
            }
          : undefined
      }
    >
      {/* Top Hero Banner with Header Image & Name */}
      <div className="border-b border-slate-800/80 p-5 sm:p-6">
        <div className="flex flex-col gap-5 md:flex-row md:items-start md:justify-between">
          <div className="flex flex-col gap-4 sm:flex-row sm:items-center">
            {game.header_image && (
              <img
                src={game.header_image}
                alt={game.name}
                className="h-28 w-52 shrink-0 rounded-xl border border-slate-700/80 object-cover shadow-lg"
              />
            )}

            <div>
              <div className="flex flex-wrap items-center gap-2">
                <span className="rounded bg-cyan-500/15 px-2 py-0.5 font-mono text-[11px] font-semibold uppercase text-cyan-300">
                  {game.type || 'game'}
                </span>
                {game.steam_appid != null && (
                  <span className="rounded bg-slate-800 px-2 py-0.5 font-mono text-[11px] text-slate-300">
                    steam_appid: {game.steam_appid}
                  </span>
                )}
                {game.release_date?.date && (
                  <span className="inline-flex items-center gap-1 text-xs text-slate-300">
                    <Calendar className="h-3.5 w-3.5 text-slate-400" />
                    {game.release_date.date}
                    {game.release_date.coming_soon ? ' (Coming Soon)' : ''}
                  </span>
                )}
              </div>

              <h2 className="mt-2 text-2xl font-extrabold tracking-tight text-white sm:text-3xl">
                {game.name}
              </h2>

              <p className="mt-1.5 max-w-2xl text-sm leading-relaxed text-slate-300">
                {game.short_description}
              </p>

              {/* Key badges: Price, Metacritic, Recommendations, Required Age */}
              <div className="mt-3 flex flex-wrap items-center gap-2.5 text-xs">
                <span className="rounded-lg border border-emerald-500/30 bg-emerald-500/10 px-2.5 py-1 font-mono font-bold text-emerald-300">
                  {game.is_free
                    ? 'Free to Play'
                    : game.price_overview?.final_formatted || 'Price Not Listed'}
                </span>

                {game.metacritic && (
                  <a
                    href={game.metacritic.url}
                    target="_blank"
                    rel="noreferrer"
                    className="inline-flex items-center gap-1 rounded-lg border border-amber-500/30 bg-amber-500/10 px-2.5 py-1 font-mono font-semibold text-amber-300 hover:bg-amber-500/20"
                  >
                    <Award className="h-3.5 w-3.5" />
                    Metacritic: {game.metacritic.score}
                    <ExternalLink className="h-3 w-3" />
                  </a>
                )}

                {game.recommendations?.total != null && (
                  <span className="inline-flex items-center gap-1 rounded-lg border border-slate-700 bg-slate-900/90 px-2.5 py-1 font-mono text-slate-300">
                    <ThumbsUp className="h-3.5 w-3.5 text-cyan-400" />
                    {Number(game.recommendations.total).toLocaleString()} reviews
                  </span>
                )}

                <span className="rounded-lg border border-slate-700 bg-slate-900/90 px-2.5 py-1 font-mono text-slate-300">
                  Age Gate: {game.required_age || 0}+
                </span>
              </div>
            </div>
          </div>

          <div className="flex items-center gap-2 self-start">
            <button
              type="button"
              onClick={() => setShowRawJson((v) => !v)}
              className="inline-flex items-center gap-1.5 rounded-lg border border-slate-700 bg-slate-900/90 px-3 py-1.5 text-xs font-medium text-slate-200 hover:border-cyan-400 hover:text-cyan-300"
            >
              <Code2 className="h-3.5 w-3.5 text-cyan-400" />
              {showRawJson ? 'Hide JSON' : 'Raw JSON'}
            </button>

            {onClose && (
              <button
                type="button"
                onClick={onClose}
                title="Clear selection"
                className="rounded-lg border border-slate-700 bg-slate-900/90 p-1.5 text-slate-400 hover:text-white lg:hidden"
              >
                <X className="h-4 w-4" />
              </button>
            )}
          </div>
        </div>
      </div>

      {/* Body Sections */}
      <div className="space-y-6 p-5 sm:p-6">
        {showRawJson ? (
          <div>
            <h3 className="mb-2 text-xs font-bold uppercase tracking-wider text-cyan-300">
              Complete Game JSON Payload
            </h3>
            <pre className="max-h-[540px] overflow-auto rounded-xl border border-slate-800 bg-slate-950/95 p-4 font-mono text-xs text-slate-200">
              {JSON.stringify(game, null, 2)}
            </pre>
          </div>
        ) : (
          <>
            {/* Quick PC Compatibility Tester */}
            <PcSpecTester userPc={userPc} onChangePc={onChangePc} compat={compat} />

            {/* System Requirements (PC / Mac / Linux) */}
            <div className="rounded-xl border border-slate-800 bg-[#121824]/95 p-4">
              <div className="mb-3 flex flex-wrap items-center justify-between gap-2 border-b border-slate-800 pb-3">
                <h3 className="text-sm font-bold text-white">System Requirements</h3>
                <div className="flex gap-1.5">
                  <button
                    type="button"
                    onClick={() => setReqTab('pc')}
                    className={`rounded-lg px-2.5 py-1 text-xs font-semibold ${
                      reqTab === 'pc'
                        ? 'bg-cyan-500 text-slate-950'
                        : 'bg-slate-800 text-slate-300 hover:bg-slate-700'
                    }`}
                  >
                    PC (Windows)
                  </button>
                  {game.mac_requirements && (
                    <button
                      type="button"
                      onClick={() => setReqTab('mac')}
                      className={`rounded-lg px-2.5 py-1 text-xs font-semibold ${
                        reqTab === 'mac'
                          ? 'bg-cyan-500 text-slate-950'
                          : 'bg-slate-800 text-slate-300 hover:bg-slate-700'
                      }`}
                    >
                      macOS
                    </button>
                  )}
                  {game.linux_requirements && (
                    <button
                      type="button"
                      onClick={() => setReqTab('linux')}
                      className={`rounded-lg px-2.5 py-1 text-xs font-semibold ${
                        reqTab === 'linux'
                          ? 'bg-cyan-500 text-slate-950'
                          : 'bg-slate-800 text-slate-300 hover:bg-slate-700'
                      }`}
                    >
                      Linux
                    </button>
                  )}
                </div>
              </div>

              {reqTab === 'pc' && (
                <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
                  <div className="rounded-lg border border-slate-800 bg-slate-950/80 p-3.5">
                    <div className="mb-1.5 font-mono text-xs font-bold uppercase text-amber-300">
                      Minimum
                    </div>
                    <p className="whitespace-pre-line text-xs leading-relaxed text-slate-300">
                      {pcReqs.minimum || 'Not specified'}
                    </p>
                  </div>
                  <div className="rounded-lg border border-slate-800 bg-slate-950/80 p-3.5">
                    <div className="mb-1.5 font-mono text-xs font-bold uppercase text-emerald-300">
                      Recommended
                    </div>
                    <p className="whitespace-pre-line text-xs leading-relaxed text-slate-300">
                      {pcReqs.recommended || 'Not specified'}
                    </p>
                  </div>
                </div>
              )}

              {reqTab === 'mac' && (
                <div className="rounded-lg border border-slate-800 bg-slate-950/80 p-3.5">
                  <p className="whitespace-pre-line text-xs leading-relaxed text-slate-300">
                    {macReqText || 'Not specified'}
                  </p>
                </div>
              )}

              {reqTab === 'linux' && (
                <div className="rounded-lg border border-slate-800 bg-slate-950/80 p-3.5">
                  <p className="whitespace-pre-line text-xs leading-relaxed text-slate-300">
                    {linuxReqText || 'Not specified'}
                  </p>
                </div>
              )}
            </div>

            {/* Screenshots Gallery */}
            {screenshots.length > 0 && (
              <div className="rounded-xl border border-slate-800 bg-[#121824]/95 p-4">
                <h3 className="mb-3 text-sm font-bold text-white">
                  Screenshots ({screenshots.length})
                </h3>
                {currentShot && (
                  <div className="mb-3 overflow-hidden rounded-xl border border-slate-800 bg-slate-950">
                    <img
                      src={currentShot.path_full || currentShot.path_thumbnail}
                      alt={`${game.name} screenshot ${currentShot.id}`}
                      className="max-h-80 w-full object-cover"
                    />
                  </div>
                )}
                <div className="flex gap-2 overflow-x-auto pb-1">
                  {screenshots.map((shot, idx) => (
                    <button
                      key={shot.id ?? idx}
                      type="button"
                      onClick={() => setActiveScreenshot(idx)}
                      className={`h-14 w-24 shrink-0 overflow-hidden rounded-lg border transition ${
                        activeScreenshot === idx
                          ? 'border-cyan-400 ring-2 ring-cyan-400/40'
                          : 'border-slate-800 opacity-70 hover:opacity-100'
                      }`}
                    >
                      <img
                        src={shot.path_thumbnail || shot.path_full}
                        alt={`Thumb ${idx + 1}`}
                        loading="lazy"
                        className="h-full w-full object-cover"
                      />
                    </button>
                  ))}
                </div>
              </div>
            )}

            {/* About the Game */}
            {aboutText && (
              <div className="rounded-xl border border-slate-800 bg-[#121824]/95 p-4">
                <h3 className="mb-2 text-sm font-bold text-white">About the Game</h3>
                <p className="whitespace-pre-line text-xs leading-relaxed text-slate-300 sm:text-sm">
                  {aboutText}
                </p>
              </div>
            )}

            {/* Metadata Grid: Developers, Publishers, Genres, Categories, Packages, Ratings */}
            <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
              {/* Developers, Publishers & Genres */}
              <div className="space-y-3 rounded-xl border border-slate-800 bg-[#121824]/95 p-4">
                <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-slate-300">
                  <Tag className="h-4 w-4 text-cyan-400" />
                  Credits, Genres & Platforms
                </div>

                <div className="space-y-2 text-xs">
                  <div className="flex justify-between gap-2">
                    <span className="text-slate-400">Developers:</span>
                    <span className="font-medium text-slate-100">
                      {(game.developers || []).join(', ') || '—'}
                    </span>
                  </div>
                  <div className="flex justify-between gap-2">
                    <span className="text-slate-400">Publishers:</span>
                    <span className="font-medium text-slate-100">
                      {(game.publishers || []).join(', ') || '—'}
                    </span>
                  </div>
                  <div className="flex justify-between gap-2">
                    <span className="text-slate-400">Website:</span>
                    {game.website ? (
                      <a
                        href={game.website}
                        target="_blank"
                        rel="noreferrer"
                        className="inline-flex items-center gap-1 text-cyan-400 hover:underline"
                      >
                        {game.website} <ExternalLink className="h-3 w-3" />
                      </a>
                    ) : (
                      <span className="font-mono text-slate-500">null</span>
                    )}
                  </div>
                  <div className="flex justify-between gap-2">
                    <span className="text-slate-400">Support URL:</span>
                    {game.support_info?.url ? (
                      <a
                        href={game.support_info.url}
                        target="_blank"
                        rel="noreferrer"
                        className="inline-flex items-center gap-1 text-cyan-400 hover:underline"
                      >
                        Support Page <ExternalLink className="h-3 w-3" />
                      </a>
                    ) : (
                      <span className="text-slate-500">—</span>
                    )}
                  </div>
                </div>

                <div className="pt-1">
                  <span className="text-[11px] text-slate-400">Genres:</span>
                  <div className="mt-1.5 flex flex-wrap gap-1.5">
                    {(game.genres || []).map((g) => (
                      <span
                        key={g.id}
                        className="rounded-md border border-cyan-500/30 bg-cyan-500/10 px-2 py-0.5 font-mono text-xs text-cyan-200"
                      >
                        {g.description} (#{g.id})
                      </span>
                    ))}
                  </div>
                </div>

                <div className="pt-1">
                  <span className="text-[11px] text-slate-400">Platforms:</span>
                  <div className="mt-1.5 flex flex-wrap gap-1.5 font-mono text-xs">
                    {Object.entries(game.platforms || {}).map(([plat, supported]) => (
                      <span
                        key={plat}
                        className={`rounded-md border px-2 py-0.5 ${
                          supported
                            ? 'border-emerald-500/30 bg-emerald-500/10 text-emerald-300'
                            : 'border-slate-800 bg-slate-900 text-slate-500'
                        }`}
                      >
                        {plat}: {String(supported)}
                      </span>
                    ))}
                  </div>
                </div>
              </div>

              {/* Categories & Content Descriptors */}
              <div className="space-y-3 rounded-xl border border-slate-800 bg-[#121824]/95 p-4">
                <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-slate-300">
                  <Layers className="h-4 w-4 text-purple-400" />
                  Categories & Content Descriptors
                </div>

                <div className="flex flex-wrap gap-1.5">
                  {(game.categories || []).map((cat) => (
                    <span
                      key={cat.id}
                      className="rounded-md border border-slate-700 bg-slate-900 px-2 py-1 text-xs text-slate-200"
                    >
                      {cat.description}
                    </span>
                  ))}
                </div>

                {game.content_descriptors && (
                  <div className="rounded-lg border border-rose-500/30 bg-rose-500/10 p-3 text-xs">
                    <div className="flex items-center gap-1.5 font-semibold text-rose-300">
                      <ShieldAlert className="h-3.5 w-3.5" />
                      Content Descriptors
                    </div>
                    <p className="mt-1 text-rose-100/90">
                      {game.content_descriptors.notes || 'None listed'}
                    </p>
                    {Array.isArray(game.content_descriptors.ids) &&
                      game.content_descriptors.ids.length > 0 && (
                        <p className="mt-1 font-mono text-[11px] text-rose-300/80">
                          IDs: [{game.content_descriptors.ids.join(', ')}]
                        </p>
                      )}
                  </div>
                )}
              </div>

              {/* Package Options & Pricing */}
              <div className="space-y-3 rounded-xl border border-slate-800 bg-[#121824]/95 p-4">
                <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-slate-300">
                  <ShoppingBag className="h-4 w-4 text-emerald-400" />
                  Packages & Pricing
                </div>

                {game.price_overview && (
                  <div className="rounded-lg border border-slate-800 bg-slate-950/80 p-2.5 font-mono text-xs text-slate-300">
                    Final: <span className="text-emerald-400">{game.price_overview.final_formatted}</span>{' '}
                    ({game.price_overview.currency}) • Discount: {game.price_overview.discount_percent}%
                  </div>
                )}

                {packageSubs.length > 0 ? (
                  <div className="space-y-2">
                    {packageSubs.map((sub, i) => (
                      <div
                        key={`${sub.packageid}-${i}`}
                        className="flex items-center justify-between rounded-lg border border-slate-800 bg-slate-950/60 px-3 py-2 text-xs"
                      >
                        <span className="font-medium text-slate-200">{sub.option_text}</span>
                        <span className="font-mono text-[11px] text-slate-400">
                          Pkg #{sub.packageid}
                        </span>
                      </div>
                    ))}
                  </div>
                ) : (
                  <p className="text-xs text-slate-400">
                    Package IDs: {(game.packages || []).join(', ') || 'None'}
                  </p>
                )}
              </div>

              {/* Regional Ratings & Languages */}
              <div className="space-y-3 rounded-xl border border-slate-800 bg-[#121824]/95 p-4">
                <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-slate-300">
                  <Globe className="h-4 w-4 text-sky-400" />
                  Regional Ratings & Languages
                </div>

                {ratingEntries.length > 0 && (
                  <div className="space-y-1.5">
                    {ratingEntries.map(([board, info]) => (
                      <div
                        key={board}
                        className="rounded-lg border border-slate-800 bg-slate-950/70 px-3 py-2 text-xs"
                      >
                        <div className="flex items-center justify-between">
                          <span className="font-mono font-bold uppercase text-cyan-300">
                            {board}
                          </span>
                          <span className="font-mono font-semibold text-white">
                            Rating: {info?.rating ?? '—'}
                          </span>
                        </div>
                        {info?.descriptors && (
                          <p className="mt-0.5 text-[11px] text-slate-400">
                            Descriptors: {info.descriptors}
                          </p>
                        )}
                      </div>
                    ))}
                  </div>
                )}

                {languagesText && (
                  <div className="pt-1">
                    <div className="mb-1 flex items-center gap-1.5 text-[11px] font-semibold text-slate-400">
                      <Languages className="h-3.5 w-3.5 text-slate-400" />
                      Supported Languages (* = full audio)
                    </div>
                    <p className="text-xs leading-relaxed text-slate-300">{languagesText}</p>
                  </div>
                )}
              </div>
            </div>
          </>
        )}
      </div>
    </div>
  );
}

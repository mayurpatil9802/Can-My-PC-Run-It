import React from 'react';
import { Cpu, CheckCircle2, AlertTriangle, XCircle } from 'lucide-react';

export default function PcSpecTester({ userPc, onChangePc, compat }) {
  const statusBanner = {
    pass: {
      box: 'border-emerald-500/40 bg-emerald-500/10 text-emerald-200',
      Icon: CheckCircle2,
      iconCls: 'text-emerald-400',
    },
    warn: {
      box: 'border-amber-500/40 bg-amber-500/10 text-amber-200',
      Icon: AlertTriangle,
      iconCls: 'text-amber-400',
    },
    fail: {
      box: 'border-rose-500/40 bg-rose-500/10 text-rose-200',
      Icon: XCircle,
      iconCls: 'text-rose-400',
    },
    unknown: {
      box: 'border-slate-700 bg-slate-900/80 text-slate-300',
      Icon: Cpu,
      iconCls: 'text-cyan-400',
    },
  }[compat?.status || 'unknown'];

  const StatusIcon = statusBanner.Icon;

  return (
    <div className="rounded-xl border border-slate-800 bg-[#121824] p-4">
      <div className="mb-3 flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <Cpu className="h-4 w-4 text-cyan-400" />
          <h4 className="text-xs font-bold uppercase tracking-wider text-slate-200">
            Quick My-PC Compatibility Check
          </h4>
        </div>

        <div className={`inline-flex items-center gap-1.5 rounded-lg border px-2.5 py-1 text-xs font-medium ${statusBanner.box}`}>
          <StatusIcon className={`h-3.5 w-3.5 ${statusBanner.iconCls}`} />
          <span>{compat?.reason}</span>
        </div>
      </div>

      <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
        <div>
          <label className="mb-1 block text-[11px] text-slate-400">OS Platform</label>
          <select
            value={userPc.os}
            onChange={(e) => onChangePc('os', e.target.value)}
            className="w-full rounded-lg border border-slate-700 bg-slate-950 px-2.5 py-1.5 text-xs text-slate-100"
          >
            <option value="windows">Windows</option>
            <option value="mac">macOS</option>
            <option value="linux">Linux</option>
          </select>
        </div>

        <div>
          <label className="mb-1 block text-[11px] text-slate-400">System RAM (GB)</label>
          <input
            type="number"
            min="0.1"
            step="0.5"
            value={userPc.ramGb}
            onChange={(e) => onChangePc('ramGb', Number(e.target.value))}
            className="w-full rounded-lg border border-slate-700 bg-slate-950 px-2.5 py-1.5 font-mono text-xs text-slate-100"
          />
        </div>

        <div>
          <label className="mb-1 block text-[11px] text-slate-400">GPU VRAM (MB)</label>
          <input
            type="number"
            min="16"
            step="64"
            value={userPc.vramMb}
            onChange={(e) => onChangePc('vramMb', Number(e.target.value))}
            className="w-full rounded-lg border border-slate-700 bg-slate-950 px-2.5 py-1.5 font-mono text-xs text-slate-100"
          />
        </div>

        <div>
          <label className="mb-1 block text-[11px] text-slate-400">Free Storage (GB)</label>
          <input
            type="number"
            min="1"
            step="5"
            value={userPc.freeStorageGb}
            onChange={(e) => onChangePc('freeStorageGb', Number(e.target.value))}
            className="w-full rounded-lg border border-slate-700 bg-slate-950 px-2.5 py-1.5 font-mono text-xs text-slate-100"
          />
        </div>
      </div>
    </div>
  );
}

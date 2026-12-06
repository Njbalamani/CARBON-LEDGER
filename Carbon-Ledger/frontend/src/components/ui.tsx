import React from 'react';
export function PageHeader({ title, subtitle, right }: { title: string; subtitle?: string; right?: React.ReactNode }) {
  return (
    <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4 mb-6">
      <div>
        <h1 className="text-2xl font-extrabold text-ink dark:text-white tracking-tight">{title}</h1>
        {subtitle && <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">{subtitle}</p>}
      </div>
      {right && <div className="flex gap-2">{right}</div>}
    </div>
  );
}
export function StatCard({ label, value, hint, tone='brand' }: { label: string; value: string; hint?: string; tone?: 'brand'|'amber'|'sky'|'rose' }) {
  const tones: any = { brand:'bg-brand-50 text-brand-800 dark:bg-brand-900/30 dark:text-brand-200', amber:'bg-amber-50 text-amber-800 dark:bg-amber-900/20 dark:text-amber-200', sky:'bg-sky-50 text-sky-800 dark:bg-sky-900/20 dark:text-sky-200', rose:'bg-rose-50 text-rose-800 dark:bg-rose-900/20 dark:text-rose-200' };
  return (
    <div className="card p-5">
      <div className="text-xs font-semibold uppercase tracking-wide text-slate-500 dark:text-slate-400">{label}</div>
      <div className={`mt-2 inline-flex px-2 py-1 rounded-md text-2xl font-extrabold ${tones[tone]}`}>{value}</div>
      {hint && <div className="mt-2 text-xs text-slate-500 dark:text-slate-400">{hint}</div>}
    </div>
  );
}
export function Empty({ text }: { text: string }) { return <div className="py-10 text-center text-sm text-slate-500">{text}</div>; }
export function Badge({ children, color='slate' }: { children: React.ReactNode; color?: string }) {
  const map: any = { slate:'bg-slate-100 text-slate-700', green:'bg-emerald-100 text-emerald-800', amber:'bg-amber-100 text-amber-800', red:'bg-rose-100 text-rose-800', blue:'bg-sky-100 text-sky-800' };
  return <span className={`badge ${map[color]||map.slate}`}>{children}</span>;
}
export function fmtKg(v?: number | null) { if (v === undefined || v === null) return '-'; return `${v.toLocaleString(undefined,{maximumFractionDigits:2})} kgCO2e`; }

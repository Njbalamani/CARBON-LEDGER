import { useEffect, useState } from 'react';
import { api, getToken } from '../lib/api';
import { useAuth } from '../lib/auth';
import { PageHeader, StatCard, fmtKg, Badge } from '../components/ui';

export default function ReportsPage() {
  const { user } = useAuth();
  const orgId = user?.organizationId;
  const [summary, setSummary] = useState<any>(null);
  const [calcs, setCalcs] = useState<any[]>([]);
  const [records, setRecords] = useState<any[]>([]);
  const [periods, setPeriods] = useState<any[]>([]);
  const [err, setErr] = useState('');
  const [form, setForm] = useState({ title:'', reportType:'PERIOD_SUMMARY', reportingPeriodId:'', notes:'' });
  const load = async () => { if(!orgId) return; const [s,c,r,p] = await Promise.all([api<any>(`/reports/organization/${orgId}/summary`), api<any[]>(`/calculations/organization/${orgId}`), api<any[]>(`/reports/organization/${orgId}/records`), api<any[]>(`/organizations/${orgId}/periods`)]); setSummary(s); setCalcs(c); setRecords(r); setPeriods(p); };
  useEffect(()=>{ load().catch(e=>setErr(e.message)); }, [orgId]);

  const download = async (kind: 'csv'|'pdf') => {
    if(!orgId) return;
    const token = getToken();
    const res = await fetch(`/api/reports/organization/${orgId}/export.${kind}`, { headers: { Authorization: `Bearer ${token}` } });
    if(!res.ok) { setErr('Export failed'); return; }
    const blob = await res.blob(); const url = URL.createObjectURL(blob); const a = document.createElement('a'); a.href = url; a.download = `carbonledger-report-${orgId}.${kind}`; a.click(); URL.revokeObjectURL(url);
  };
  const create = async (e:any) => { e.preventDefault(); if(!orgId) return; try { await api('/reports', {method:'POST', body: JSON.stringify({ organizationId: orgId, reportingPeriodId: form.reportingPeriodId||null, title: form.title, reportType: form.reportType, notes: form.notes||null })}); setForm({ title:'', reportType:'PERIOD_SUMMARY', reportingPeriodId:'', notes:'' }); load(); } catch(e:any){ setErr(e.message);} };
  const move = async (id:string, status:string) => { try { await api(`/reports/${id}/status`, {method:'POST', body: JSON.stringify({status})}); load(); } catch(e:any){ setErr(e.message);} };

  if (!orgId) return <div className="card p-6">Organization-bound account required.</div>;
  return (
    <div>
      <PageHeader title="ESG reporting" subtitle="Generate scope-wise summaries, manage draft/review/approval/published workflow, and export auditable reports." right={<div className="flex gap-2"><button className="btn-muted" onClick={()=>download('csv')}>Export CSV</button><button className="btn-primary" onClick={()=>download('pdf')}>Export PDF</button></div>} />
      {err && <div className="mb-4 text-sm text-rose-600">{err}</div>}
      {summary && <>
        <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4 mb-6">
          <StatCard label="Total (reported)" value={fmtKg(summary.totalKgCo2e)} hint={summary.organizationName} />
          <StatCard label="Scope 1" value={fmtKg(summary.scope1)} tone="amber" />
          <StatCard label="Scope 2" value={fmtKg(summary.scope2)} tone="sky" />
          <StatCard label="Scope 3" value={fmtKg(summary.scope3)} tone="rose" />
        </div>
        <div className="card p-5 mb-6">
          <h3 className="font-bold mb-2">Report integrity notes</h3>
          <ul className="text-sm text-slate-600 dark:text-slate-300 list-disc pl-5 space-y-1">
            <li>Totals are computed from stored calculation records (no hardcoded values).</li>
            <li>Each calculation stores activity inputs, factor version, method, timestamp, and actor.</li>
            <li>Sample emission factors are labelled and must be replaced with verified official factors before external reporting.</li>
            <li>Calculation count: {summary.calculationCount}.</li>
          </ul>
        </div>
      </>}

      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6 mb-6">
        <div className="card p-5 xl:col-span-2 overflow-auto">
          <h3 className="font-bold mb-4">Report workflow records</h3>
          <table className="table"><thead><tr><th>Title</th><th>Type</th><th>Period</th><th>Status</th><th>Version</th><th>Snapshot</th><th>Actions</th></tr></thead>
            <tbody>{records.map((r:any)=>(<tr key={r.id}>
              <td className="font-medium">{r.title}<div className="text-xs text-slate-500">By {r.generatedBy||'-'}</div></td>
              <td className="text-xs">{r.reportType}</td><td className="text-xs">{r.reportingPeriodLabel||'-'}</td>
              <td><Badge color={r.status==='PUBLISHED'?'green':r.status==='APPROVED'?'blue':r.status==='IN_REVIEW'?'amber':'slate'}>{r.status}</Badge></td>
              <td>v{r.versionNumber}</td><td className="text-xs text-slate-500">{r.summarySnapshot||'-'}</td>
              <td className="space-x-2 whitespace-nowrap text-xs font-semibold">
                {r.status==='DRAFT' && <button className="text-amber-700" onClick={()=>move(r.id,'IN_REVIEW')}>Submit review</button>}
                {r.status==='IN_REVIEW' && <><button className="text-emerald-700" onClick={()=>move(r.id,'APPROVED')}>Approve</button><button className="text-slate-600" onClick={()=>move(r.id,'DRAFT')}>Return</button></>}
                {r.status==='APPROVED' && <><button className="text-brand-700" onClick={()=>move(r.id,'PUBLISHED')}>Publish</button><button className="text-slate-600" onClick={()=>move(r.id,'DRAFT')}>Revise</button></>}
                {r.status==='PUBLISHED' && <button className="text-slate-600" onClick={()=>move(r.id,'DRAFT')}>New revision</button>}
              </td>
            </tr>))}{records.length===0 && <tr><td colSpan={7} className="py-6 text-center text-slate-500">No report records yet.</td></tr>}</tbody></table>
        </div>
        <div className="card p-5">
          <h3 className="font-bold mb-4">Create report record</h3>
          <form onSubmit={create} className="space-y-3">
            <div><label className="label">Title</label><input className="input" value={form.title} onChange={e=>setForm({...form,title:e.target.value})} required placeholder="e.g. FY2025-26 GHG Inventory" /></div>
            <div><label className="label">Type</label><select className="input" value={form.reportType} onChange={e=>setForm({...form,reportType:e.target.value})}><option>PERIOD_SUMMARY</option><option>SCOPE_1</option><option>SCOPE_2</option><option>SCOPE_3</option><option>SUPPLIER</option><option>REDUCTION_PROGRESS</option></select></div>
            <div><label className="label">Reporting period</label><select className="input" value={form.reportingPeriodId} onChange={e=>setForm({...form,reportingPeriodId:e.target.value})}><option value="">None</option>{periods.map((p:any)=><option key={p.id} value={p.id}>{p.label}</option>)}</select></div>
            <div><label className="label">Notes</label><input className="input" value={form.notes} onChange={e=>setForm({...form,notes:e.target.value})} /></div>
            <button className="btn-primary w-full justify-center">Create draft report</button>
            <p className="text-xs text-slate-500">Workflow: Draft → In Review → Approved → Published. Revisions increment version.</p>
          </form>
        </div>
      </div>

      <div className="card p-5 overflow-auto">
        <h3 className="font-bold mb-4">Report line items (from calculations)</h3>
        <table className="table"><thead><tr><th>Date</th><th>Scope</th><th>Category</th><th>Activity</th><th>Factor</th><th>Result</th></tr></thead>
          <tbody>{calcs.map((c:any)=>(<tr key={c.id}><td className="text-xs">{String(c.calculatedAt).slice(0,10)}</td><td>{c.scopeType}</td><td>{c.category}</td><td className="text-xs">{c.inputQuantity} {c.inputUnit}</td><td className="text-xs">{c.factorName} v{c.factorVersionNumber}</td><td className="font-semibold">{fmtKg(c.resultKgCo2e)}</td></tr>))}{calcs.length===0 && <tr><td colSpan={6} className="py-6 text-center text-slate-500">No calculated emissions to report.</td></tr>}</tbody>
        </table>
      </div>
    </div>
  );
}


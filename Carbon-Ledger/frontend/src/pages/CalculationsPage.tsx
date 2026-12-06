import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/auth';
import { PageHeader, fmtKg, Badge } from '../components/ui';

export default function CalculationsPage() {
  const { user } = useAuth();
  const orgId = user?.organizationId;
  const [activities, setActivities] = useState<any[]>([]);
  const [factors, setFactors] = useState<any[]>([]);
  const [calcs, setCalcs] = useState<any[]>([]);
  const [form, setForm] = useState({ activityId:'', factorId:'', gwpReference:'AR6 GWP100 (or source-specific)', notes:'' });
  const [err, setErr] = useState(''); const [ok, setOk] = useState('');
  const load = async () => { if(!orgId) return; const [a,f,c] = await Promise.all([api<any[]>(`/activities/organization/${orgId}`), api<any[]>(`/factors/organization/${orgId}`), api<any[]>(`/calculations/organization/${orgId}`)]); setActivities(a); setFactors(f); setCalcs(c); };
  useEffect(()=>{ load().catch(e=>setErr(e.message)); }, [orgId]);
  const submit = async (e:any) => { e.preventDefault(); setErr(''); setOk(''); try { await api('/calculations', {method:'POST', body: JSON.stringify(form)}); setOk('Calculation recorded with traceable inputs.'); load(); } catch(e:any){ setErr(e.message);} };
  if (!orgId) return <div className="card p-6">Organization-bound account required.</div>;
  const selectedActivity = activities.find(a=>a.id===form.activityId);
  const compatibleFactors = factors.filter(f => !selectedActivity || f.scopeType === selectedActivity.scopeType);
  return (
    <div>
      <PageHeader title="Carbon calculation engine" subtitle="Run transparent calculations: Emissions = Activity Data × Emission Factor. Every result stores factor version and normalized inputs." />
      {err && <div className="mb-4 text-sm text-rose-600">{err}</div>}
      {ok && <div className="mb-4 text-sm text-emerald-700">{ok}</div>}
      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6">
        <div className="card p-5">
          <h3 className="font-bold mb-4">Run calculation</h3>
          <form onSubmit={submit} className="space-y-3">
            <div><label className="label">Activity record</label><select className="input" value={form.activityId} onChange={e=>setForm({...form,activityId:e.target.value, factorId:''})} required>
              <option value="">Select activity</option>
              {activities.map((a:any)=>(<option key={a.id} value={a.id}>[{a.scopeType}] {a.activityType} — {a.quantity} {a.unit} ({a.facilityName||'Unassigned'})</option>))}
            </select></div>
            {selectedActivity && <div className="text-xs bg-slate-50 dark:bg-white/5 rounded-lg p-3 text-slate-600 dark:text-slate-300">Scope: <b>{selectedActivity.scopeType}</b> | Category: {selectedActivity.category} | Qty: {selectedActivity.quantity} {selectedActivity.unit}</div>}
            <div><label className="label">Emission factor (versioned)</label><select className="input" value={form.factorId} onChange={e=>setForm({...form,factorId:e.target.value})} required>
              <option value="">Select compatible factor</option>
              {compatibleFactors.map((f:any)=>(<option key={f.id} value={f.id}>{f.name} (v{f.versionNumber}, {f.factorValue} {f.resultUnit}/{f.activityUnit}) {f.sampleData?'[SAMPLE]':''}</option>))}
            </select></div>
            <div><label className="label">GWP / method reference</label><input className="input" value={form.gwpReference} onChange={e=>setForm({...form,gwpReference:e.target.value})} /></div>
            <div><label className="label">Notes</label><input className="input" value={form.notes} onChange={e=>setForm({...form,notes:e.target.value})} placeholder="Optional audit note" /></div>
            <div className="text-xs text-slate-500 bg-amber-50 border border-amber-100 rounded-lg p-3">Rule: factor must match activity scope. Non-sample factors must be APPROVED. Unit conversion is handled by the engine when units are compatible.</div>
            <button className="btn-primary w-full justify-center">Calculate & store result</button>
          </form>
        </div>
        <div className="card p-5 xl:col-span-2 overflow-auto">
          <h3 className="font-bold mb-4">Calculation results (traceable)</h3>
          <table className="table"><thead><tr><th>Time</th><th>Scope</th><th>Activity</th><th>Factor</th><th>Result</th><th>By</th></tr></thead>
            <tbody>{calcs.map((c:any)=>(<tr key={c.id}>
              <td className="text-xs whitespace-nowrap">{String(c.calculatedAt).replace('T',' ').slice(0,16)}</td>
              <td><Badge color={c.scopeType==='SCOPE_1'?'amber':c.scopeType==='SCOPE_2'?'blue':'slate'}>{c.scopeType}</Badge></td>
              <td className="text-xs">{c.category}<div className="text-slate-500">{c.inputQuantity} {c.inputUnit} → {c.normalizedQuantity} {c.normalizedUnit}</div></td>
              <td className="text-xs">{c.factorName}<div className="text-slate-500">v{c.factorVersionNumber} • {c.factorValueUsed} {c.factorUnit}</div><div className="text-slate-400">{c.factorSource||''}</div></td>
              <td className="font-semibold text-brand-800 dark:text-brand-200 whitespace-nowrap">{fmtKg(c.resultKgCo2e)}</td>
              <td className="text-xs text-slate-500">{c.calculatedBy}</td>
            </tr>))}{calcs.length===0 && <tr><td colSpan={6} className="py-6 text-center text-slate-500">No calculations yet.</td></tr>}</tbody></table>
        </div>
      </div>
    </div>
  );
}

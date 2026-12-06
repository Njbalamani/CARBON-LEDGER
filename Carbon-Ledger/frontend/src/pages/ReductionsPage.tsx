import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/auth';
import { PageHeader, Badge, fmtKg } from '../components/ui';

export default function ReductionsPage() {
  const { user } = useAuth();
  const orgId = user?.organizationId;
  const [targets, setTargets] = useState<any[]>([]);
  const [initiatives, setInitiatives] = useState<any[]>([]);
  const [err, setErr] = useState('');
  const [measured, setMeasured] = useState<number>(0);
  const [scenario, setScenario] = useState<any>(null);
  const [tForm, setTForm] = useState({ name:'', baselineYear:'2024', baselineEmissionsKgCo2e:'', targetYear:'2030', reductionPercent:'30', scopeCoverage:'S1+S2', notes:'' });
  const [iForm, setIForm] = useState({ targetId:'', name:'', description:'', ownerName:'', startDate:'', dueDate:'', status:'PLANNED', estimatedReductionKgCo2e:'', actualReductionKgCo2e:'' });
  const [sForm, setSForm] = useState({ reductionPercent:'20', yearsToTarget:'5', assumptionNotes:'Efficiency + renewable sourcing (planning assumption)' });
  const load = async () => { if(!orgId) return; const [t,i,m] = await Promise.all([api<any[]>(`/reductions/organization/${orgId}/targets`), api<any[]>(`/reductions/organization/${orgId}/initiatives`), api<any>(`/reductions/organization/${orgId}/measured-total`)]); setTargets(t); setInitiatives(i); setMeasured(m.measuredTotalKgCo2e||0); };
  useEffect(()=>{ load().catch(e=>setErr(e.message)); }, [orgId]);
  const createTarget = async (e:any) => { e.preventDefault(); if(!orgId) return; try { await api('/reductions/targets',{method:'POST', body: JSON.stringify({...tForm, organizationId:orgId, baselineYear:Number(tForm.baselineYear), baselineEmissionsKgCo2e:Number(tForm.baselineEmissionsKgCo2e), targetYear:Number(tForm.targetYear), reductionPercent:Number(tForm.reductionPercent)})}); load(); } catch(e:any){ setErr(e.message);} };
  const createInitiative = async (e:any) => { e.preventDefault(); try { await api('/reductions/initiatives',{method:'POST', body: JSON.stringify({...iForm, targetId:iForm.targetId, startDate:iForm.startDate||null, dueDate:iForm.dueDate||null, estimatedReductionKgCo2e:iForm.estimatedReductionKgCo2e?Number(iForm.estimatedReductionKgCo2e):null, actualReductionKgCo2e:iForm.actualReductionKgCo2e?Number(iForm.actualReductionKgCo2e):null})}); setIForm({...iForm, name:'', description:''}); load(); } catch(e:any){ setErr(e.message);} };
  const runScenario = async (e:any) => { e.preventDefault(); if(!orgId) return; try { const r = await api<any>('/reductions/scenario', {method:'POST', body: JSON.stringify({ organizationId: orgId, currentEmissionsKgCo2e: measured, reductionPercent: Number(sForm.reductionPercent), yearsToTarget: Number(sForm.yearsToTarget), assumptionNotes: sForm.assumptionNotes })}); setScenario(r); } catch(e:any){ setErr(e.message);} };
  if (!orgId) return <div className="card p-6">Organization-bound account required.</div>;
  return (
    <div>
      <PageHeader title="Reduction planning" subtitle="Set targets, track initiatives, and model scenarios. Projections are labeled estimates, not measured emissions." />
      {err && <div className="mb-4 text-sm text-rose-600">{err}</div>}
      <div className="grid grid-cols-1 xl:grid-cols-2 gap-6 mb-6">
        <div className="card p-5">
          <h3 className="font-bold mb-4">Targets</h3>
          <table className="table"><thead><tr><th>Name</th><th>Baseline</th><th>Target</th><th>Coverage</th></tr></thead>
            <tbody>{targets.map((t:any)=>{ const targetKg = t.baselineEmissionsKgCo2e * (1 - (t.reductionPercent/100)); return (<tr key={t.id}><td className="font-medium">{t.name}</td><td className="text-xs">{t.baselineYear}<div className="text-slate-500">{fmtKg(t.baselineEmissionsKgCo2e)}</div></td><td className="text-xs">{t.targetYear} (-{t.reductionPercent}%)<div className="text-slate-500">{fmtKg(targetKg)}</div></td><td><Badge>{t.scopeCoverage||'ALL'}</Badge></td></tr>); })}{targets.length===0 && <tr><td colSpan={4} className="py-6 text-center text-slate-500">No targets.</td></tr>}</tbody></table>
          <form onSubmit={createTarget} className="mt-5 grid grid-cols-2 gap-3 border-t pt-4">
            <div className="col-span-2 font-semibold text-sm">Create target</div>
            <input className="input col-span-2" placeholder="Target name" value={tForm.name} onChange={e=>setTForm({...tForm,name:e.target.value})} required />
            <input className="input" type="number" placeholder="Baseline year" value={tForm.baselineYear} onChange={e=>setTForm({...tForm,baselineYear:e.target.value})} required />
            <input className="input" type="number" step="any" placeholder="Baseline kgCO2e" value={tForm.baselineEmissionsKgCo2e} onChange={e=>setTForm({...tForm,baselineEmissionsKgCo2e:e.target.value})} required />
            <input className="input" type="number" placeholder="Target year" value={tForm.targetYear} onChange={e=>setTForm({...tForm,targetYear:e.target.value})} required />
            <input className="input" type="number" step="any" placeholder="Reduction %" value={tForm.reductionPercent} onChange={e=>setTForm({...tForm,reductionPercent:e.target.value})} required />
            <input className="input" placeholder="Scope coverage (e.g. S1+S2)" value={tForm.scopeCoverage} onChange={e=>setTForm({...tForm,scopeCoverage:e.target.value})} />
            <input className="input" placeholder="Notes" value={tForm.notes} onChange={e=>setTForm({...tForm,notes:e.target.value})} />
            <div className="col-span-2"><button className="btn-primary">Save target</button></div>
          </form>
        </div>
        <div className="card p-5">
          <h3 className="font-bold mb-4">Scenario model (projection)</h3>
          <div className="text-sm text-slate-600 dark:text-slate-300 mb-3">Measured current total (from calculations): <span className="font-semibold">{fmtKg(measured)}</span></div>
          <form onSubmit={runScenario} className="space-y-3">
            <div className="grid grid-cols-2 gap-3"><div><label className="label">Reduction %</label><input className="input" type="number" step="any" value={sForm.reductionPercent} onChange={e=>setSForm({...sForm,reductionPercent:e.target.value})} /></div><div><label className="label">Years to target</label><input className="input" type="number" value={sForm.yearsToTarget} onChange={e=>setSForm({...sForm,yearsToTarget:e.target.value})} /></div></div>
            <div><label className="label">Assumptions</label><input className="input" value={sForm.assumptionNotes} onChange={e=>setSForm({...sForm,assumptionNotes:e.target.value})} /></div>
            <button className="btn-muted" type="submit">Run scenario</button>
          </form>
          {scenario && <div className="mt-4 border-t pt-4 text-sm">
            <div className="font-semibold text-amber-700 mb-2">Projection (not measured)</div>
            <div>Projected target: <span className="font-semibold">{fmtKg(scenario.projectedTargetKgCo2e)}</span></div>
            <div>Est. annual reduction: <span className="font-semibold">{fmtKg(scenario.estimatedAnnualReductionKgCo2e)}</span></div>
            <div className="mt-2 max-h-40 overflow-auto"><table className="table"><thead><tr><th>Year</th><th>Projected kgCO2e</th></tr></thead><tbody>{scenario.trajectory.map((p:any)=>(<tr key={p.year}><td>{p.year}</td><td>{fmtKg(p.projectedKgCo2e)}</td></tr>))}</tbody></table></div>
            <div className="text-xs text-slate-500 mt-2">{scenario.disclaimer}</div>
          </div>}
          <div className="mt-6 border-t pt-4">
            <h4 className="font-semibold mb-3">Add initiative</h4>
            <form onSubmit={createInitiative} className="space-y-3">
              <div><label className="label">Target</label><select className="input" value={iForm.targetId} onChange={e=>setIForm({...iForm,targetId:e.target.value})} required><option value="">Select target</option>{targets.map((t:any)=><option key={t.id} value={t.id}>{t.name}</option>)}</select></div>
              <div><label className="label">Initiative name</label><input className="input" value={iForm.name} onChange={e=>setIForm({...iForm,name:e.target.value})} required /></div>
              <div className="grid grid-cols-2 gap-3"><div><label className="label">Owner</label><input className="input" value={iForm.ownerName} onChange={e=>setIForm({...iForm,ownerName:e.target.value})} /></div><div><label className="label">Status</label><select className="input" value={iForm.status} onChange={e=>setIForm({...iForm,status:e.target.value})}><option>PLANNED</option><option>IN_PROGRESS</option><option>COMPLETED</option><option>CANCELLED</option></select></div></div>
              <div className="grid grid-cols-2 gap-3"><div><label className="label">Estimated reduction (kgCO2e)</label><input className="input" type="number" step="any" value={iForm.estimatedReductionKgCo2e} onChange={e=>setIForm({...iForm,estimatedReductionKgCo2e:e.target.value})} /></div><div><label className="label">Actual reduction (kgCO2e)</label><input className="input" type="number" step="any" value={iForm.actualReductionKgCo2e} onChange={e=>setIForm({...iForm,actualReductionKgCo2e:e.target.value})} /></div></div>
              <button className="btn-primary w-full justify-center">Save initiative</button>
            </form>
          </div>
        </div>
      </div>
      <div className="card p-5 overflow-auto">
        <h3 className="font-bold mb-4">Initiatives</h3>
        <table className="table"><thead><tr><th>Initiative</th><th>Target</th><th>Owner</th><th>Timeline</th><th>Estimated</th><th>Actual</th><th>Status</th></tr></thead>
          <tbody>{initiatives.map((i:any)=>(<tr key={i.id}><td className="font-medium">{i.name}<div className="text-xs text-slate-500">{i.description}</div></td><td className="text-xs">{i.target?.name}</td><td>{i.ownerName||'-'}</td><td className="text-xs">{i.startDate||'-'} → {i.dueDate||'-'}</td><td>{i.estimatedReductionKgCo2e!=null?fmtKg(i.estimatedReductionKgCo2e):'-'}</td><td>{i.actualReductionKgCo2e!=null?fmtKg(i.actualReductionKgCo2e):'-'}</td><td><Badge color={i.status==='COMPLETED'?'green':i.status==='IN_PROGRESS'?'blue':i.status==='CANCELLED'?'red':'slate'}>{i.status}</Badge></td></tr>))}{initiatives.length===0 && <tr><td colSpan={7} className="py-6 text-center text-slate-500">No initiatives.</td></tr>}</tbody></table>
      </div>
    </div>
  );
}

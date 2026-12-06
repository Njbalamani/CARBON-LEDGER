import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/auth';
import { PageHeader, Badge } from '../components/ui';

export default function FactorsPage() {
  const { user } = useAuth();
  const orgId = user?.organizationId;
  const [items, setItems] = useState<any[]>([]);
  const [versions, setVersions] = useState<any[]>([]);
  const [selected, setSelected] = useState<any>(null);
  const [err, setErr] = useState('');
  const [form, setForm] = useState({ name:'', category:'', scopeType:'SCOPE_1', region:'', sourceOrganization:'', publicationYear:'', activityUnit:'kWh', resultUnit:'kgCO2e', factorValue:'', sampleData:false, reviewDate:'', notes:'' });
  const load = async () => { if(!orgId) return; setItems(await api(`/factors/organization/${orgId}`)); };
  useEffect(()=>{ load().catch(e=>setErr(e.message)); }, [orgId]);
  const submit = async (e:any) => { e.preventDefault(); if(!orgId) return; setErr(''); try {
    await api(`/factors?organizationId=${orgId}`, { method:'POST', body: JSON.stringify({ ...form, publicationYear: form.publicationYear?Number(form.publicationYear):null, factorValue: Number(form.factorValue), reviewDate: form.reviewDate||null }) });
    setForm({ name:'', category:'', scopeType:'SCOPE_1', region:'', sourceOrganization:'', publicationYear:'', activityUnit:'kWh', resultUnit:'kgCO2e', factorValue:'', sampleData:false, reviewDate:'', notes:'' }); load();
  } catch(e:any){ setErr(e.message); } };
  const approve = async (id:string) => { try { await api(`/factors/${id}/approve`, {method:'POST'}); load(); } catch(e:any){ setErr(e.message);} };
  const showVersions = async (f:any) => { setSelected(f); setVersions(await api(`/factors/${f.id}/versions`)); };
  if (!orgId) return <div className="card p-6">Organization-bound account required.</div>;
  return (
    <div>
      <PageHeader title="Emission factor library" subtitle="Version-controlled factors used by the calculation engine. Sample factors are marked and cannot be approved as official." />
      {err && <div className="mb-4 text-sm text-rose-600">{err}</div>}
      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6">
        <div className="card p-5 xl:col-span-2 overflow-auto">
          <table className="table"><thead><tr><th>Name</th><th>Scope</th><th>Value</th><th>Unit</th><th>Source</th><th>Status</th><th></th></tr></thead>
            <tbody>{items.map((f:any)=>(<tr key={f.id}>
              <td className="font-medium">{f.name}<div className="text-xs text-slate-500">{f.category} {f.region?`• ${f.region}`:''}</div></td>
              <td><Badge color={f.scopeType==='SCOPE_1'?'amber':f.scopeType==='SCOPE_2'?'blue':'slate'}>{f.scopeType}</Badge></td>
              <td>{f.factorValue}</td><td className="text-xs">{f.resultUnit}/{f.activityUnit}</td>
              <td className="text-xs text-slate-500">{f.sourceOrganization||'-'} {f.publicationYear?`(${f.publicationYear})`:''}{f.sampleData && <div className="text-amber-700 font-semibold">SAMPLE ONLY</div>}</td>
              <td><Badge color={f.status==='APPROVED'?'green':'slate'}>{f.status}</Badge> <span className="text-xs text-slate-500">v{f.versionNumber}</span></td>
              <td className="space-x-2 whitespace-nowrap"><button className="text-brand-700 text-xs font-semibold" onClick={()=>showVersions(f)}>Versions</button>{f.status!=='APPROVED' && !f.sampleData && <button className="text-xs font-semibold text-emerald-700" onClick={()=>approve(f.id)}>Approve</button>}</td>
            </tr>))}{items.length===0 && <tr><td colSpan={7} className="py-6 text-center text-slate-500">No factors.</td></tr>}</tbody></table>

          {selected && <div className="mt-6 border-t pt-4">
            <div className="flex items-center justify-between mb-2"><h4 className="font-semibold">Version history: {selected.name}</h4><button className="text-xs text-slate-500" onClick={()=>setSelected(null)}>Close</button></div>
            <table className="table"><thead><tr><th>Version</th><th>Value</th><th>Unit</th><th>Source</th><th>Changed by</th><th>Effective</th><th>Note</th></tr></thead>
              <tbody>{versions.map((v:any)=>(<tr key={v.id}><td>v{v.versionNumber}</td><td>{v.factorValue}</td><td>{v.resultUnit}/{v.activityUnit}</td><td className="text-xs">{v.sourceOrganization||'-'}</td><td className="text-xs">{v.changedBy}</td><td className="text-xs">{String(v.effectiveAt).replace('T',' ').slice(0,19)}</td><td className="text-xs">{v.changeNote}</td></tr>))}</tbody>
            </table>
          </div>}
        </div>
        <div className="card p-5">
          <h3 className="font-bold mb-4">Add emission factor</h3>
          <form onSubmit={submit} className="space-y-3">
            <div><label className="label">Name</label><input className="input" value={form.name} onChange={e=>setForm({...form,name:e.target.value})} required /></div>
            <div className="grid grid-cols-2 gap-3"><div><label className="label">Scope</label><select className="input" value={form.scopeType} onChange={e=>setForm({...form,scopeType:e.target.value})}><option value="SCOPE_1">Scope 1</option><option value="SCOPE_2">Scope 2</option><option value="SCOPE_3">Scope 3</option></select></div><div><label className="label">Category</label><input className="input" value={form.category} onChange={e=>setForm({...form,category:e.target.value})} required /></div></div>
            <div className="grid grid-cols-2 gap-3"><div><label className="label">Factor value</label><input className="input" type="number" step="any" value={form.factorValue} onChange={e=>setForm({...form,factorValue:e.target.value})} required /></div><div><label className="label">Region</label><input className="input" value={form.region} onChange={e=>setForm({...form,region:e.target.value})} /></div></div>
            <div className="grid grid-cols-2 gap-3"><div><label className="label">Activity unit</label><input className="input" value={form.activityUnit} onChange={e=>setForm({...form,activityUnit:e.target.value})} required /></div><div><label className="label">Result unit</label><input className="input" value={form.resultUnit} onChange={e=>setForm({...form,resultUnit:e.target.value})} required /></div></div>
            <div><label className="label">Source organization</label><input className="input" value={form.sourceOrganization} onChange={e=>setForm({...form,sourceOrganization:e.target.value})} placeholder="e.g. EPA, DEFRA, IEA" /></div>
            <div className="grid grid-cols-2 gap-3"><div><label className="label">Publication year</label><input className="input" type="number" value={form.publicationYear} onChange={e=>setForm({...form,publicationYear:e.target.value})} /></div><div><label className="label">Review date</label><input className="input" type="date" value={form.reviewDate} onChange={e=>setForm({...form,reviewDate:e.target.value})} /></div></div>
            <div><label className="label">Notes</label><input className="input" value={form.notes} onChange={e=>setForm({...form,notes:e.target.value})} /></div>
            <label className="flex items-center gap-2 text-sm"><input type="checkbox" checked={form.sampleData} onChange={e=>setForm({...form,sampleData:e.target.checked})} /> Mark as sample/test data (not official)</label>
            <button className="btn-primary w-full justify-center">Save factor (creates version)</button>
          </form>
        </div>
      </div>
    </div>
  );
}

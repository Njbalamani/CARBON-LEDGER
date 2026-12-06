import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/auth';
import { PageHeader, Badge } from '../components/ui';

const CATS: Record<string,string[]> = {
  SCOPE_1: ['Stationary Combustion','Mobile Combustion','Fugitive Emissions','Process Emissions'],
  SCOPE_2: ['Electricity','Purchased Heating','Purchased Cooling','Steam'],
  SCOPE_3: ['Purchased Goods and Services','Capital Goods','Fuel and Energy Related Activities','Upstream Transportation','Waste Generated in Operations','Business Travel','Employee Commuting','Downstream Transportation','Other']
};

export default function ActivitiesPage() {
  const { user } = useAuth();
  const orgId = user?.organizationId;
  const [items, setItems] = useState<any[]>([]);
  const [facilities, setFacilities] = useState<any[]>([]);
  const [bus, setBus] = useState<any[]>([]);
  const [depts, setDepts] = useState<any[]>([]);
  const [periods, setPeriods] = useState<any[]>([]);
  const [scopeFilter, setScopeFilter] = useState('');
  const [err, setErr] = useState('');
  const [form, setForm] = useState({ scopeType:'SCOPE_1', category:'Stationary Combustion', subCategory:'', activityType:'', quantity:'', unit:'', activityDate:'', dataSource:'INVOICE', evidenceNote:'', facilityId:'', businessUnitId:'', departmentId:'', reportingPeriodId:'' });
  const load = async () => {
    if(!orgId) return;
    const q = scopeFilter ? `?scope=${scopeFilter}` : '';
    const [a,f,b,d,p] = await Promise.all([api<any[]>(`/activities/organization/${orgId}${q}`), api<any[]>(`/facilities/organization/${orgId}`), api<any[]>(`/organizations/${orgId}/business-units`), api<any[]>(`/organizations/${orgId}/departments`), api<any[]>(`/organizations/${orgId}/periods`)]);
    setItems(a); setFacilities(f); setBus(b); setDepts(d); setPeriods(p);
  };
  useEffect(()=>{ load().catch(e=>setErr(e.message)); }, [orgId, scopeFilter]);
  const submit = async (e:any) => { e.preventDefault(); if(!orgId) return; setErr('');
    try { await api('/activities', {method:'POST', body: JSON.stringify({ organizationId: orgId, businessUnitId: form.businessUnitId||null, facilityId: form.facilityId||null, departmentId: form.departmentId||null, reportingPeriodId: form.reportingPeriodId||null, scopeType: form.scopeType, category: form.category, subCategory: form.subCategory||null, activityType: form.activityType, quantity: Number(form.quantity), unit: form.unit, activityDate: form.activityDate||null, dataSource: form.dataSource, evidenceNote: form.evidenceNote||null })}); setForm({...form, activityType:'', quantity:'', unit:'', evidenceNote:'', subCategory:''}); load(); } catch(e:any){ setErr(e.message);} };
  if (!orgId) return <div className="card p-6">Organization-bound account required.</div>;
  return (
    <div>
      <PageHeader title="Activity data (Scope 1/2/3)" subtitle="Capture source activity data. Calculations reference these records for traceability." right={<select className="input w-44" value={scopeFilter} onChange={e=>setScopeFilter(e.target.value)}><option value="">All scopes</option><option value="SCOPE_1">Scope 1</option><option value="SCOPE_2">Scope 2</option><option value="SCOPE_3">Scope 3</option></select>} />
      {err && <div className="mb-4 text-sm text-rose-600">{err}</div>}
      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6">
        <div className="card p-5 xl:col-span-2 overflow-auto">
          <table className="table"><thead><tr><th>Date</th><th>Scope</th><th>Category</th><th>Activity</th><th>Qty</th><th>Facility</th><th>Status</th></tr></thead>
            <tbody>{items.map((a:any)=>(<tr key={a.id}><td>{a.activityDate||'-'}</td><td><Badge color={a.scopeType==='SCOPE_1'?'amber':a.scopeType==='SCOPE_2'?'blue':'slate'}>{a.scopeType}</Badge></td><td>{a.category}<div className="text-xs text-slate-500">{a.subCategory||''}</div></td><td className="font-medium">{a.activityType}</td><td>{a.quantity} {a.unit}</td><td>{a.facilityName||'-'}</td><td><Badge color={a.status==='VERIFIED'?'green':'slate'}>{a.status}</Badge></td></tr>))}{items.length===0 && <tr><td colSpan={7} className="py-6 text-center text-slate-500">No activity records.</td></tr>}</tbody></table>
        </div>
        <div className="card p-5">
          <h3 className="font-bold mb-4">Add activity record</h3>
          <form onSubmit={submit} className="space-y-3">
            <div className="grid grid-cols-2 gap-3">
              <div><label className="label">Scope</label><select className="input" value={form.scopeType} onChange={e=>{const s=e.target.value; setForm({...form,scopeType:s, category:(CATS[s]||[])[0]||''});}}><option value="SCOPE_1">Scope 1</option><option value="SCOPE_2">Scope 2</option><option value="SCOPE_3">Scope 3</option></select></div>
              <div><label className="label">Category</label><select className="input" value={form.category} onChange={e=>setForm({...form,category:e.target.value})}>{(CATS[form.scopeType]||[]).map(c=><option key={c} value={c}>{c}</option>)}</select></div>
            </div>
            <div><label className="label">Activity type</label><input className="input" placeholder="e.g. Diesel, Grid electricity, Flight" value={form.activityType} onChange={e=>setForm({...form,activityType:e.target.value})} required /></div>
            <div className="grid grid-cols-2 gap-3"><div><label className="label">Quantity</label><input className="input" type="number" step="any" value={form.quantity} onChange={e=>setForm({...form,quantity:e.target.value})} required /></div><div><label className="label">Unit</label><input className="input" placeholder="kWh, litre, km, kg" value={form.unit} onChange={e=>setForm({...form,unit:e.target.value})} required /></div></div>
            <div className="grid grid-cols-2 gap-3"><div><label className="label">Activity date</label><input className="input" type="date" value={form.activityDate} onChange={e=>setForm({...form,activityDate:e.target.value})} /></div><div><label className="label">Data source</label><select className="input" value={form.dataSource} onChange={e=>setForm({...form,dataSource:e.target.value})}><option>INVOICE</option><option>METER</option><option>ESTIMATE</option><option>SUPPLIER</option><option>OTHER</option></select></div></div>
            <div><label className="label">Facility</label><select className="input" value={form.facilityId} onChange={e=>setForm({...form,facilityId:e.target.value})}><option value="">Unassigned</option>{facilities.map((f:any)=><option key={f.id} value={f.id}>{f.name}</option>)}</select></div>
            <div className="grid grid-cols-2 gap-3">
              <div><label className="label">Business unit</label><select className="input" value={form.businessUnitId} onChange={e=>setForm({...form,businessUnitId:e.target.value})}><option value="">None</option>{bus.map((b:any)=><option key={b.id} value={b.id}>{b.name}</option>)}</select></div>
              <div><label className="label">Period</label><select className="input" value={form.reportingPeriodId} onChange={e=>setForm({...form,reportingPeriodId:e.target.value})}><option value="">None</option>{periods.map((p:any)=><option key={p.id} value={p.id}>{p.label}</option>)}</select></div>
            </div>
            <div><label className="label">Department</label><select className="input" value={form.departmentId} onChange={e=>setForm({...form,departmentId:e.target.value})}><option value="">None</option>{depts.map((d:any)=><option key={d.id} value={d.id}>{d.name}</option>)}</select></div>
            <div><label className="label">Evidence note</label><input className="input" value={form.evidenceNote} onChange={e=>setForm({...form,evidenceNote:e.target.value})} placeholder="Invoice #, meter ref, etc." /></div>
            <button className="btn-primary w-full justify-center">Save activity</button>
          </form>
        </div>
      </div>
    </div>
  );
}

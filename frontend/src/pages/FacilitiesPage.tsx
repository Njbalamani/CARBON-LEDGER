import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/auth';
import { PageHeader } from '../components/ui';

export default function FacilitiesPage() {
  const { user } = useAuth();
  const orgId = user?.organizationId;
  const [items, setItems] = useState<any[]>([]);
  const [bus, setBus] = useState<any[]>([]);
  const [form, setForm] = useState({ name:'', type:'FACTORY', country:'', city:'', address:'', ownership:'OWNED', floorAreaSqm:'', businessUnitId:'' });
  const [err, setErr] = useState('');
  const load = async () => { if(!orgId) return; setItems(await api(`/facilities/organization/${orgId}`)); setBus(await api(`/organizations/${orgId}/business-units`)); };
  useEffect(()=>{ load().catch(e=>setErr(e.message)); }, [orgId]);
  const submit = async (e:any) => { e.preventDefault(); if(!orgId) return; try { await api('/facilities', {method:'POST', body: JSON.stringify({...form, organizationId: orgId, floorAreaSqm: form.floorAreaSqm?Number(form.floorAreaSqm):null, businessUnitId: form.businessUnitId||null})}); setForm({ name:'', type:'FACTORY', country:'', city:'', address:'', ownership:'OWNED', floorAreaSqm:'', businessUnitId:'' }); load(); } catch(e:any){ setErr(e.message);} };
  if (!orgId) return <div className="card p-6">Select/Use an organization-bound account.</div>;
  return (
    <div>
      <PageHeader title="Facility management" subtitle="Register operational locations and associate them with business units." />
      {err && <div className="mb-4 text-sm text-rose-600">{err}</div>}
      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6">
        <div className="card p-5 xl:col-span-2">
          <table className="table"><thead><tr><th>Name</th><th>Type</th><th>Location</th><th>Ownership</th><th>Area (m²)</th><th>Business unit</th></tr></thead>
            <tbody>{items.map((f:any)=>(<tr key={f.id}><td className="font-medium">{f.name}</td><td>{f.type}</td><td>{[f.city,f.country].filter(Boolean).join(', ')||'-'}</td><td>{f.ownership||'-'}</td><td>{f.floorAreaSqm??'-'}</td><td>{f.businessUnit?.name||'-'}</td></tr>))}{items.length===0 && <tr><td colSpan={6} className="py-6 text-center text-slate-500">No facilities yet.</td></tr>}</tbody></table>
        </div>
        <div className="card p-5">
          <h3 className="font-bold mb-4">Add facility</h3>
          <form onSubmit={submit} className="space-y-3">
            <div><label className="label">Name</label><input className="input" value={form.name} onChange={e=>setForm({...form,name:e.target.value})} required /></div>
            <div><label className="label">Type</label><select className="input" value={form.type} onChange={e=>setForm({...form,type:e.target.value})}><option>FACTORY</option><option>OFFICE</option><option>WAREHOUSE</option><option>DATA_CENTER</option><option>RETAIL</option><option>OTHER</option></select></div>
            <div className="grid grid-cols-2 gap-3"><div><label className="label">Country</label><input className="input" value={form.country} onChange={e=>setForm({...form,country:e.target.value})} /></div><div><label className="label">City</label><input className="input" value={form.city} onChange={e=>setForm({...form,city:e.target.value})} /></div></div>
            <div><label className="label">Address</label><input className="input" value={form.address} onChange={e=>setForm({...form,address:e.target.value})} /></div>
            <div className="grid grid-cols-2 gap-3"><div><label className="label">Ownership</label><select className="input" value={form.ownership} onChange={e=>setForm({...form,ownership:e.target.value})}><option>OWNED</option><option>LEASED</option></select></div><div><label className="label">Floor area (m²)</label><input className="input" type="number" step="any" value={form.floorAreaSqm} onChange={e=>setForm({...form,floorAreaSqm:e.target.value})} /></div></div>
            <div><label className="label">Business unit</label><select className="input" value={form.businessUnitId} onChange={e=>setForm({...form,businessUnitId:e.target.value})}><option value="">None</option>{bus.map((b:any)=><option key={b.id} value={b.id}>{b.name}</option>)}</select></div>
            <button className="btn-primary w-full justify-center">Save facility</button>
          </form>
        </div>
      </div>
    </div>
  );
}

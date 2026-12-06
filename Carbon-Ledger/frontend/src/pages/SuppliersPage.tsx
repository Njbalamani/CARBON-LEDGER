import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/auth';
import { PageHeader, Badge, fmtKg } from '../components/ui';

export default function SuppliersPage() {
  const { user } = useAuth();
  const orgId = user?.organizationId;
  const [suppliers, setSuppliers] = useState<any[]>([]);
  const [subs, setSubs] = useState<any[]>([]);
  const [periods, setPeriods] = useState<any[]>([]);
  const [err, setErr] = useState('');
  const [sForm, setSForm] = useState({ name:'', contactName:'', email:'', country:'', category:'', notes:'' });
  const [subForm, setSubForm] = useState({ supplierId:'', reportingPeriodId:'', category:'Purchased Goods and Services', reportedEmissionsKgCo2e:'', dataQuality:'PRIMARY', evidenceNote:'', submissionDate:'' });
  const load = async () => { if(!orgId) return; const [s, sb, p] = await Promise.all([api<any[]>(`/suppliers/organization/${orgId}`), api<any[]>(`/suppliers/organization/${orgId}/submissions`), api<any[]>(`/organizations/${orgId}/periods`)]); setSuppliers(s); setSubs(sb); setPeriods(p); };
  useEffect(()=>{ load().catch(e=>setErr(e.message)); }, [orgId]);
  const createSupplier = async (e:any) => { e.preventDefault(); if(!orgId) return; try { await api('/suppliers',{method:'POST', body: JSON.stringify({...sForm, organizationId:orgId})}); setSForm({ name:'', contactName:'', email:'', country:'', category:'', notes:'' }); load(); } catch(e:any){ setErr(e.message);} };
  const submitSubmission = async (e:any) => { e.preventDefault(); try { await api('/suppliers/submissions',{method:'POST', body: JSON.stringify({...subForm, reportingPeriodId: subForm.reportingPeriodId||null, reportedEmissionsKgCo2e:Number(subForm.reportedEmissionsKgCo2e), submissionDate: subForm.submissionDate||null})}); setSubForm({...subForm, reportedEmissionsKgCo2e:'', evidenceNote:''}); load(); } catch(e:any){ setErr(e.message);} };
  const review = async (id:string, status:string) => { await api(`/suppliers/submissions/${id}/review`, {method:'POST', body: JSON.stringify({status, comment: status})}); load(); };
  if (!orgId) return <div className="card p-6">Organization-bound account required.</div>;
  return (
    <div>
      <PageHeader title="Supplier emissions" subtitle="Collect supplier-reported emissions, evidence notes, and verification status for Scope 3 transparency." />
      {err && <div className="mb-4 text-sm text-rose-600">{err}</div>}
      <div className="grid grid-cols-1 xl:grid-cols-2 gap-6 mb-6">
        <div className="card p-5">
          <h3 className="font-bold mb-4">Suppliers</h3>
          <table className="table"><thead><tr><th>Name</th><th>Category</th><th>Country</th><th>Status</th></tr></thead>
            <tbody>{suppliers.map((s:any)=>(<tr key={s.id}><td className="font-medium">{s.name}<div className="text-xs text-slate-500">{s.email||''}</div></td><td>{s.category||'-'}</td><td>{s.country||'-'}</td><td><Badge color={s.verificationStatus==='VERIFIED'?'green':s.verificationStatus==='PENDING'?'amber':'slate'}>{s.verificationStatus}</Badge></td></tr>))}{suppliers.length===0 && <tr><td colSpan={4} className="py-6 text-center text-slate-500">No suppliers.</td></tr>}</tbody></table>
          <form onSubmit={createSupplier} className="mt-5 grid grid-cols-2 gap-3 border-t pt-4">
            <div className="col-span-2 font-semibold text-sm">Add supplier</div>
            <input className="input" placeholder="Supplier name" value={sForm.name} onChange={e=>setSForm({...sForm,name:e.target.value})} required />
            <input className="input" placeholder="Category" value={sForm.category} onChange={e=>setSForm({...sForm,category:e.target.value})} />
            <input className="input" placeholder="Contact name" value={sForm.contactName} onChange={e=>setSForm({...sForm,contactName:e.target.value})} />
            <input className="input" placeholder="Email" value={sForm.email} onChange={e=>setSForm({...sForm,email:e.target.value})} />
            <input className="input" placeholder="Country" value={sForm.country} onChange={e=>setSForm({...sForm,country:e.target.value})} />
            <input className="input" placeholder="Notes" value={sForm.notes} onChange={e=>setSForm({...sForm,notes:e.target.value})} />
            <div className="col-span-2"><button className="btn-primary">Save supplier</button></div>
          </form>
        </div>

        <div className="card p-5">
          <h3 className="font-bold mb-4">Submit supplier emissions</h3>
          <form onSubmit={submitSubmission} className="space-y-3">
            <div><label className="label">Supplier</label><select className="input" value={subForm.supplierId} onChange={e=>setSubForm({...subForm,supplierId:e.target.value})} required><option value="">Select supplier</option>{suppliers.map((s:any)=><option key={s.id} value={s.id}>{s.name}</option>)}</select></div>
            <div className="grid grid-cols-2 gap-3"><div><label className="label">Reporting period</label><select className="input" value={subForm.reportingPeriodId} onChange={e=>setSubForm({...subForm,reportingPeriodId:e.target.value})}><option value="">None</option>{periods.map((p:any)=><option key={p.id} value={p.id}>{p.label}</option>)}</select></div><div><label className="label">Submission date</label><input className="input" type="date" value={subForm.submissionDate} onChange={e=>setSubForm({...subForm,submissionDate:e.target.value})} /></div></div>
            <div><label className="label">Category</label><input className="input" value={subForm.category} onChange={e=>setSubForm({...subForm,category:e.target.value})} /></div>
            <div className="grid grid-cols-2 gap-3"><div><label className="label">Reported emissions (kgCO2e)</label><input className="input" type="number" step="any" value={subForm.reportedEmissionsKgCo2e} onChange={e=>setSubForm({...subForm,reportedEmissionsKgCo2e:e.target.value})} required /></div><div><label className="label">Data quality</label><select className="input" value={subForm.dataQuality} onChange={e=>setSubForm({...subForm,dataQuality:e.target.value})}><option>PRIMARY</option><option>SECONDARY</option><option>ESTIMATED</option></select></div></div>
            <div><label className="label">Evidence note</label><input className="input" value={subForm.evidenceNote} onChange={e=>setSubForm({...subForm,evidenceNote:e.target.value})} placeholder="Document reference / method" /></div>
            <button className="btn-primary w-full justify-center">Record submission</button>
          </form>
        </div>
      </div>

      <div className="card p-5 overflow-auto">
        <h3 className="font-bold mb-4">Supplier submissions</h3>
        <table className="table"><thead><tr><th>Date</th><th>Supplier</th><th>Category</th><th>Emissions</th><th>Quality</th><th>Status</th><th>Action</th></tr></thead>
          <tbody>{subs.map((s:any)=>(<tr key={s.id}><td>{s.submissionDate||'-'}</td><td className="font-medium">{s.supplier?.name||'-'}</td><td>{s.category}</td><td>{fmtKg(s.reportedEmissionsKgCo2e)}</td><td><Badge color={s.dataQuality==='PRIMARY'?'green':s.dataQuality==='SECONDARY'?'blue':'amber'}>{s.dataQuality||'-'}</Badge></td><td><Badge color={s.status==='ACCEPTED'?'green':s.status==='REJECTED'?'red':'amber'}>{s.status}</Badge></td><td className="space-x-2">{s.status==='SUBMITTED' && <><button className="text-xs font-semibold text-emerald-700" onClick={()=>review(s.id,'ACCEPTED')}>Accept</button><button className="text-xs font-semibold text-rose-700" onClick={()=>review(s.id,'REJECTED')}>Reject</button></>}</td></tr>))}{subs.length===0 && <tr><td colSpan={7} className="py-6 text-center text-slate-500">No submissions.</td></tr>}</tbody></table>
      </div>
    </div>
  );
}

import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/auth';
import { PageHeader, Badge } from '../components/ui';

export default function OrganizationsPage() {
  const { user } = useAuth();
  const [orgs, setOrgs] = useState<any[]>([]);
  const [bus, setBus] = useState<any[]>([]);
  const [depts, setDepts] = useState<any[]>([]);
  const [periods, setPeriods] = useState<any[]>([]);
  const [msg, setMsg] = useState('');
  const orgId = user?.organizationId;
  const load = async () => {
    const o = await api<any[]>('/organizations'); setOrgs(o);
    const id = orgId || o[0]?.id;
    if (id) { setBus(await api(`/organizations/${id}/business-units`)); setDepts(await api(`/organizations/${id}/departments`)); setPeriods(await api(`/organizations/${id}/periods`)); }
  };
  useEffect(()=>{ load().catch(e=>setMsg(e.message)); }, [orgId]);

  const [orgForm, setOrgForm] = useState({name:'',code:'',industry:'',country:'',contactEmail:'',reportingCurrency:'USD'});
  const [buForm, setBuForm] = useState({name:'',code:'',headName:''});
  const [deptForm, setDeptForm] = useState({name:'',managerName:'',businessUnitId:''});
  const [pForm, setPForm] = useState({label:'',startDate:'',endDate:'',notes:''});

  const submitOrg = async (e:any)=>{ e.preventDefault(); await api('/organizations',{method:'POST',body:JSON.stringify(orgForm)}); setMsg('Organization created.'); setOrgForm({name:'',code:'',industry:'',country:'',contactEmail:'',reportingCurrency:'USD'}); load(); };
  const submitBu = async (e:any)=>{ e.preventDefault(); if(!orgId) return; await api('/organizations/business-units',{method:'POST',body:JSON.stringify({...buForm, organizationId:orgId})}); setBuForm({name:'',code:'',headName:''}); load(); };
  const submitDept = async (e:any)=>{ e.preventDefault(); if(!orgId) return; await api('/organizations/departments',{method:'POST',body:JSON.stringify({...deptForm, organizationId:orgId, businessUnitId:deptForm.businessUnitId||null})}); setDeptForm({name:'',managerName:'',businessUnitId:''}); load(); };
  const submitPeriod = async (e:any)=>{ e.preventDefault(); if(!orgId) return; await api('/organizations/periods',{method:'POST',body:JSON.stringify({...pForm, organizationId:orgId})}); setPForm({label:'',startDate:'',endDate:'',notes:''}); load(); };

  return (
    <div>
      <PageHeader title="Organization management" subtitle="Manage organization profile, business units, departments, and reporting periods." />
      {msg && <div className="mb-4 text-sm text-brand-700">{msg}</div>}
      <div className="grid grid-cols-1 xl:grid-cols-2 gap-6">
        <div className="card p-5">
          <h3 className="font-bold mb-4">Organizations</h3>
          <div className="overflow-auto">
            <table className="table"><thead><tr><th>Name</th><th>Code</th><th>Country</th><th>Status</th></tr></thead>
              <tbody>{orgs.map(o=>(<tr key={o.id}><td className="font-medium">{o.name}<div className="text-xs text-slate-500">{o.industry}</div></td><td>{o.code}</td><td>{o.country||'-'}</td><td><Badge color={o.active?'green':'slate'}>{o.active?'Active':'Inactive'}</Badge></td></tr>))}</tbody>
            </table>
          </div>
          {user?.role==='SUPER_ADMIN' && <form onSubmit={submitOrg} className="mt-5 grid grid-cols-2 gap-3 border-t pt-4">
            <div className="col-span-2 font-semibold text-sm">Create organization</div>
            <input className="input" placeholder="Name" value={orgForm.name} onChange={e=>setOrgForm({...orgForm,name:e.target.value})} required />
            <input className="input" placeholder="Code" value={orgForm.code} onChange={e=>setOrgForm({...orgForm,code:e.target.value})} required />
            <input className="input" placeholder="Industry" value={orgForm.industry} onChange={e=>setOrgForm({...orgForm,industry:e.target.value})} />
            <input className="input" placeholder="Country" value={orgForm.country} onChange={e=>setOrgForm({...orgForm,country:e.target.value})} />
            <input className="input" placeholder="Contact email" value={orgForm.contactEmail} onChange={e=>setOrgForm({...orgForm,contactEmail:e.target.value})} />
            <input className="input" placeholder="Reporting currency" value={orgForm.reportingCurrency} onChange={e=>setOrgForm({...orgForm,reportingCurrency:e.target.value})} />
            <div className="col-span-2"><button className="btn-primary">Create organization</button></div>
          </form>}
        </div>

        <div className="card p-5">
          <h3 className="font-bold mb-4">Reporting periods</h3>
          <table className="table"><thead><tr><th>Label</th><th>Start</th><th>End</th></tr></thead>
            <tbody>{periods.map((p:any)=>(<tr key={p.id}><td className="font-medium">{p.label}</td><td>{p.startDate}</td><td>{p.endDate}</td></tr>))}{periods.length===0 && <tr><td colSpan={3} className="text-slate-500 py-4">No periods.</td></tr>}</tbody></table>
          {orgId && <form onSubmit={submitPeriod} className="mt-5 grid grid-cols-2 gap-3 border-t pt-4">
            <div className="col-span-2 font-semibold text-sm">Add reporting period</div>
            <input className="input col-span-2" placeholder="Label (e.g. FY2026)" value={pForm.label} onChange={e=>setPForm({...pForm,label:e.target.value})} required />
            <input className="input" type="date" value={pForm.startDate} onChange={e=>setPForm({...pForm,startDate:e.target.value})} required />
            <input className="input" type="date" value={pForm.endDate} onChange={e=>setPForm({...pForm,endDate:e.target.value})} required />
            <input className="input col-span-2" placeholder="Notes" value={pForm.notes} onChange={e=>setPForm({...pForm,notes:e.target.value})} />
            <div className="col-span-2"><button className="btn-primary">Add period</button></div>
          </form>}
        </div>

        <div className="card p-5">
          <h3 className="font-bold mb-4">Business units</h3>
          <table className="table"><thead><tr><th>Name</th><th>Code</th><th>Head</th></tr></thead>
            <tbody>{bus.map((b:any)=>(<tr key={b.id}><td className="font-medium">{b.name}</td><td>{b.code||'-'}</td><td>{b.headName||'-'}</td></tr>))}{bus.length===0 && <tr><td colSpan={3} className="text-slate-500 py-4">No business units.</td></tr>}</tbody></table>
          {orgId && <form onSubmit={submitBu} className="mt-5 grid grid-cols-2 gap-3 border-t pt-4">
            <div className="col-span-2 font-semibold text-sm">Add business unit</div>
            <input className="input" placeholder="Name" value={buForm.name} onChange={e=>setBuForm({...buForm,name:e.target.value})} required />
            <input className="input" placeholder="Code" value={buForm.code} onChange={e=>setBuForm({...buForm,code:e.target.value})} />
            <input className="input col-span-2" placeholder="Head name" value={buForm.headName} onChange={e=>setBuForm({...buForm,headName:e.target.value})} />
            <div className="col-span-2"><button className="btn-primary">Add business unit</button></div>
          </form>}
        </div>

        <div className="card p-5">
          <h3 className="font-bold mb-4">Departments</h3>
          <table className="table"><thead><tr><th>Name</th><th>Manager</th><th>Business unit</th></tr></thead>
            <tbody>{depts.map((d:any)=>(<tr key={d.id}><td className="font-medium">{d.name}</td><td>{d.managerName||'-'}</td><td>{d.businessUnit?.name||'-'}</td></tr>))}{depts.length===0 && <tr><td colSpan={3} className="text-slate-500 py-4">No departments.</td></tr>}</tbody></table>
          {orgId && <form onSubmit={submitDept} className="mt-5 grid grid-cols-2 gap-3 border-t pt-4">
            <div className="col-span-2 font-semibold text-sm">Add department</div>
            <input className="input" placeholder="Name" value={deptForm.name} onChange={e=>setDeptForm({...deptForm,name:e.target.value})} required />
            <input className="input" placeholder="Manager name" value={deptForm.managerName} onChange={e=>setDeptForm({...deptForm,managerName:e.target.value})} />
            <select className="input col-span-2" value={deptForm.businessUnitId} onChange={e=>setDeptForm({...deptForm,businessUnitId:e.target.value})}>
              <option value="">Business unit (optional)</option>
              {bus.map((b:any)=><option key={b.id} value={b.id}>{b.name}</option>)}
            </select>
            <div className="col-span-2"><button className="btn-primary">Add department</button></div>
          </form>}
        </div>
      </div>
    </div>
  );
}

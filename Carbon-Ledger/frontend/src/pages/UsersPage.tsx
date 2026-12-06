import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/auth';
import { PageHeader, Badge } from '../components/ui';

const ROLES = ['SUPER_ADMIN','SUSTAINABILITY_MANAGER','ESG_ANALYST','FACILITY_MANAGER','DEPARTMENT_MANAGER','SUPPLIER','AUDITOR','EXECUTIVE_VIEWER'];

export default function UsersPage() {
  const { user } = useAuth();
  const orgId = user?.organizationId;
  const [users, setUsers] = useState<any[]>([]);
  const [err, setErr] = useState('');
  const [msg, setMsg] = useState('');
  const [form, setForm] = useState({ fullName:'', email:'', password:'', role:'ESG_ANALYST' });
  const load = async () => {
    if (user?.role === 'SUPER_ADMIN') setUsers(await api('/users'));
    else if (orgId) setUsers(await api(`/users/organization/${orgId}`));
  };
  useEffect(()=>{ load().catch(e=>setErr(e.message)); }, [orgId, user?.role]);
  const submit = async (e:any) => { e.preventDefault(); setErr(''); setMsg(''); try { await api('/users', {method:'POST', body: JSON.stringify({...form, organizationId: orgId})}); setMsg('User created.'); setForm({ fullName:'', email:'', password:'', role:'ESG_ANALYST' }); load(); } catch(e:any){ setErr(e.message);} };
  return (
    <div>
      <PageHeader title="User management" subtitle="Manage platform users and role-based access. Passwords are stored as BCrypt hashes; secrets are never returned by APIs." />
      {err && <div className="mb-4 text-sm text-rose-600">{err}</div>}
      {msg && <div className="mb-4 text-sm text-emerald-700">{msg}</div>}
      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6">
        <div className="card p-5 xl:col-span-2 overflow-auto">
          <table className="table"><thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Organization</th><th>Status</th></tr></thead>
            <tbody>{users.map((u:any)=>(<tr key={u.id}><td className="font-medium">{u.fullName}</td><td>{u.email}</td><td><Badge color="blue">{u.roleLabel || u.role}</Badge></td><td className="text-xs">{u.organizationName||'-'}</td><td><Badge color={u.active?'green':'slate'}>{u.active?'Active':'Inactive'}</Badge></td></tr>))}{users.length===0 && <tr><td colSpan={5} className="py-6 text-center text-slate-500">No users visible.</td></tr>}</tbody></table>
        </div>
        <div className="card p-5">
          <h3 className="font-bold mb-4">Create user</h3>
          {!orgId && user?.role !== 'SUPER_ADMIN' ? <div className="text-sm text-slate-500">No organization context.</div> : (
            <form onSubmit={submit} className="space-y-3">
              <div><label className="label">Full name</label><input className="input" value={form.fullName} onChange={e=>setForm({...form,fullName:e.target.value})} required /></div>
              <div><label className="label">Email</label><input className="input" type="email" value={form.email} onChange={e=>setForm({...form,email:e.target.value})} required /></div>
              <div><label className="label">Temporary password</label><input className="input" type="password" value={form.password} onChange={e=>setForm({...form,password:e.target.value})} required /></div>
              <div><label className="label">Role</label><select className="input" value={form.role} onChange={e=>setForm({...form,role:e.target.value})}>{ROLES.filter(r=> user?.role==='SUPER_ADMIN' ? true : r !== 'SUPER_ADMIN').map(r=><option key={r} value={r}>{r}</option>)}</select></div>
              <button className="btn-primary w-full justify-center">Create user</button>
              <p className="text-xs text-slate-500">Admins can only create users within their own organization.</p>
            </form>
          )}
        </div>
      </div>
    </div>
  );
}

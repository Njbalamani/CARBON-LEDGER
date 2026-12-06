import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/auth';
import { PageHeader, fmtKg } from '../components/ui';
import { ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid } from 'recharts';

export default function ComparisonsPage() {
  const { user } = useAuth();
  const orgId = user?.organizationId;
  const [data, setData] = useState<any>(null);
  const [err, setErr] = useState('');
  useEffect(()=>{ if(!orgId) return; api(`/comparisons/organization/${orgId}`).then(setData).catch(e=>setErr(e.message)); }, [orgId]);
  if (!orgId) return <div className="card p-6">Organization-bound account required.</div>;
  if (err) return <div className="text-rose-600">{err}</div>;
  if (!data) return <div className="text-slate-500">Loading comparisons...</div>;
  const Block = ({title, items}:{title:string;items:any[]}) => (
    <div className="card p-5">
      <h3 className="font-bold mb-4">{title}</h3>
      <div className="h-64 mb-4">
        <ResponsiveContainer width="100%" height="100%"><BarChart data={items}><CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" /><XAxis dataKey="name" tick={{fontSize:12}} /><YAxis tick={{fontSize:12}} /><Tooltip /><Bar dataKey="value" fill="#2f8a68" radius={[6,6,0,0]} /></BarChart></ResponsiveContainer>
      </div>
      <table className="table"><thead><tr><th>Name</th><th>kgCO2e</th></tr></thead><tbody>{items.map((r:any)=>(<tr key={r.name}><td>{r.name}</td><td className="font-medium">{fmtKg(r.value)}</td></tr>))}{items.length===0 && <tr><td colSpan={2} className="py-4 text-slate-500">No data.</td></tr>}</tbody></table>
    </div>
  );
  return (
    <div>
      <PageHeader title="Emission comparisons" subtitle="Compare measured emissions by year, facility, business unit, and scope (from stored calculations)." />
      <div className="grid grid-cols-1 xl:grid-cols-2 gap-6">
        <Block title="By year / period" items={data.byYear||[]} />
        <Block title="By scope" items={data.byScope||[]} />
        <Block title="By facility" items={data.byFacility||[]} />
        <Block title="By business unit" items={data.byBusinessUnit||[]} />
      </div>
    </div>
  );
}

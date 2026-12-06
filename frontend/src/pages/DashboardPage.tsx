import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/auth';
import { PageHeader, StatCard, fmtKg } from '../components/ui';
import { ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid, PieChart, Pie, Cell, LineChart, Line, Legend } from 'recharts';

type Dash = {
  totalKgCo2e:number; scope1KgCo2e:number; scope2KgCo2e:number; scope3KgCo2e:number;
  activityCount:number; calculationCount:number; facilityCount:number; supplierCount:number;
  byFacility:{name:string;value:number}[]; byBusinessUnit:{name:string;value:number}[]; byCategory:{name:string;value:number}[]; byMonth:{name:string;value:number}[];
  targets:{id:string;name:string;baselineYear:number;targetYear:number;baselineKgCo2e:number;targetKgCo2e:number;actualKgCo2e:number;progressPercent:number}[];
};
const COLORS = ['#1d5845','#4ea885','#b2dfca','#f59e0b','#7dd3fc','#e76f51','#64748b'];

export default function DashboardPage() {
  const { user } = useAuth();
  const [data, setData] = useState<Dash | null>(null);
  const [err, setErr] = useState('');
  useEffect(() => { if(!user?.organizationId) return; api<Dash>(`/dashboard/organization/${user.organizationId}`).then(setData).catch(e=>setErr(e.message)); }, [user?.organizationId]);
  if (!user?.organizationId) return <div className="card p-8 text-slate-600">Super admin view: select an organization from the Organization page to view its dashboard.</div>;
  if (err) return <div className="text-rose-600">{err}</div>;
  if (!data) return <div className="text-slate-500">Loading dashboard...</div>;
  const scopeData = [{name:'Scope 1', value:data.scope1KgCo2e},{name:'Scope 2', value:data.scope2KgCo2e},{name:'Scope 3', value:data.scope3KgCo2e}];
  return (
    <div>
      <PageHeader title="Executive emissions dashboard" subtitle="Live view of measured emissions, sources, and reduction progress. All figures come from recorded calculations." />
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4 mb-6">
        <StatCard label="Total emissions" value={fmtKg(data.totalKgCo2e)} hint="All calculated scopes" tone="brand" />
        <StatCard label="Scope 1" value={fmtKg(data.scope1KgCo2e)} hint="Direct emissions" tone="amber" />
        <StatCard label="Scope 2" value={fmtKg(data.scope2KgCo2e)} hint="Purchased energy" tone="sky" />
        <StatCard label="Scope 3" value={fmtKg(data.scope3KgCo2e)} hint="Value chain" tone="rose" />
      </div>
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4 mb-6">
        <StatCard label="Activities" value={String(data.activityCount)} hint="Recorded activity records" />
        <StatCard label="Calculations" value={String(data.calculationCount)} hint="Traceable calculation results" />
        <StatCard label="Facilities" value={String(data.facilityCount)} hint="Registered locations" />
        <StatCard label="Suppliers" value={String(data.supplierCount)} hint="Supplier profiles" />
      </div>

      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6 mb-6">
        <div className="card p-5 xl:col-span-2">
          <div className="flex items-center justify-between mb-4"><h3 className="font-bold text-slate-800 dark:text-white">Emissions trend</h3><span className="text-xs text-slate-500">kgCO2e by calculation month</span></div>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={data.byMonth}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                <XAxis dataKey="name" tick={{fontSize:12}} /><YAxis tick={{fontSize:12}} /><Tooltip /><Legend />
                <Line type="monotone" dataKey="value" name="kgCO2e" stroke="#1d5845" strokeWidth={3} dot={{r:3}} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>
        <div className="card p-5">
          <h3 className="font-bold text-slate-800 dark:text-white mb-4">Scope split</h3>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={scopeData} dataKey="value" nameKey="name" innerRadius={60} outerRadius={95} paddingAngle={3} label>
                  {scopeData.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 xl:grid-cols-2 gap-6 mb-6">
        <div className="card p-5">
          <h3 className="font-bold text-slate-800 dark:text-white mb-4">Emissions by facility</h3>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data.byFacility}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                <XAxis dataKey="name" tick={{fontSize:12}} /><YAxis tick={{fontSize:12}} /><Tooltip />
                <Bar dataKey="value" name="kgCO2e" fill="#2f8a68" radius={[6,6,0,0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
        <div className="card p-5">
          <h3 className="font-bold text-slate-800 dark:text-white mb-4">Emissions by category</h3>
          <div className="h-72 overflow-auto">
            <table className="table">
              <thead><tr><th>Category</th><th>Emissions</th></tr></thead>
              <tbody>
                {data.byCategory.length === 0 && <tr><td colSpan={2} className="text-slate-500 py-6 text-center">No calculations yet.</td></tr>}
                {data.byCategory.map(r => <tr key={r.name}><td className="font-medium text-slate-700 dark:text-slate-200">{r.name}</td><td>{fmtKg(r.value)}</td></tr>)}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <div className="card p-5">
        <h3 className="font-bold text-slate-800 dark:text-white mb-4">Reduction targets</h3>
        {data.targets.length === 0 ? <div className="text-sm text-slate-500">No targets configured yet.</div> : (
          <div className="space-y-4">
            {data.targets.map(t => (
              <div key={t.id} className="border border-slate-100 dark:border-white/10 rounded-xl p-4">
                <div className="flex flex-wrap items-center justify-between gap-2 mb-2">
                  <div><div className="font-semibold">{t.name}</div><div className="text-xs text-slate-500">Baseline {t.baselineYear} ({fmtKg(t.baselineKgCo2e)}) → Target {t.targetYear} ({fmtKg(t.targetKgCo2e)})</div></div>
                  <div className="text-sm font-bold text-brand-800 dark:text-brand-200">{t.progressPercent.toFixed(1)}%</div>
                </div>
                <div className="h-2.5 bg-slate-100 dark:bg-white/10 rounded-full overflow-hidden"><div className="h-full bg-brand-600 rounded-full" style={{width:`${Math.min(100,Math.max(0,t.progressPercent))}%`}} /></div>
                <div className="mt-2 text-xs text-slate-500">Current calculated total: {fmtKg(t.actualKgCo2e)} (measured against baseline/target model)</div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

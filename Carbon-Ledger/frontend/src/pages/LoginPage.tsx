import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../lib/auth';
import { Leaf, ShieldCheck } from 'lucide-react';

export default function LoginPage() {
  const { login } = useAuth();
  const nav = useNavigate();
  const [email, setEmail] = useState('manager@carbonledger.local');
  const [password, setPassword] = useState('ChangeMe@123');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const onSubmit = async (e: React.FormEvent) => {
    e.preventDefault(); setBusy(true); setError('');
    try { await login(email, password); nav('/'); } catch (err: any) { setError(err.message || 'Login failed'); } finally { setBusy(false); }
  };

  return (
    <div className="min-h-screen grid lg:grid-cols-2 bg-mist dark:bg-[#0d1715]">
      <div className="hidden lg:flex flex-col justify-between p-12 bg-[#12372d] text-white relative overflow-hidden">
        <div className="absolute inset-0 opacity-20" style={{backgroundImage:'radial-gradient(circle at 20% 20%, #7ec7a8 0, transparent 35%), radial-gradient(circle at 80% 60%, #4ea885 0, transparent 30%)'}} />
        <div className="relative">
          <div className="flex items-center gap-3 mb-14">
            <div className="h-11 w-11 rounded-xl bg-emerald-400/20 flex items-center justify-center"><Leaf className="text-emerald-300" /></div>
            <div><div className="text-2xl font-extrabold">CarbonLedger</div><div className="text-emerald-100/70 text-sm">Enterprise Carbon Accounting</div></div>
          </div>
          <h1 className="text-4xl font-extrabold leading-tight max-w-lg">Measure emissions with evidence, traceability, and audit confidence.</h1>
          <p className="mt-5 text-emerald-50/80 max-w-lg leading-relaxed">Manage Scope 1, 2 and 3 activity data, apply version-controlled emission factors, and produce defensible ESG reports your auditors can trust.</p>
        </div>
        <div className="relative grid grid-cols-2 gap-4 max-w-lg">
          {['Scope 1-3 accounting', 'Versioned emission factors', 'Audit-ready calculations', 'Supplier data workflows'].map(t => (
            <div key={t} className="flex items-center gap-2 text-sm text-emerald-50/90"><ShieldCheck size={16} className="text-emerald-300"/> {t}</div>
          ))}
        </div>
      </div>
      <div className="flex items-center justify-center p-6 sm:p-10">
        <div className="w-full max-w-md">
          <div className="lg:hidden flex items-center gap-3 mb-8 text-brand-800"><Leaf /><span className="text-2xl font-extrabold">CarbonLedger</span></div>
          <div className="card p-8">
            <h2 className="text-2xl font-extrabold text-ink dark:text-white">Sign in</h2>
            <p className="text-sm text-slate-500 mt-1 mb-6">Access your organization's sustainability workspace.</p>
            {error && <div className="mb-4 rounded-lg bg-rose-50 text-rose-700 px-3 py-2 text-sm border border-rose-100">{error}</div>}
            <form onSubmit={onSubmit} className="space-y-4">
              <div><label className="label">Email</label><input className="input" value={email} onChange={e=>setEmail(e.target.value)} type="email" required /></div>
              <div><label className="label">Password</label><input className="input" value={password} onChange={e=>setPassword(e.target.value)} type="password" required /></div>
              <button disabled={busy} className="btn-primary w-full justify-center">{busy ? 'Signing in...' : 'Sign in'}</button>
            </form>
            <div className="mt-6 p-3 rounded-lg bg-slate-50 dark:bg-white/5 text-xs text-slate-600 dark:text-slate-300">
              <div className="font-semibold mb-1">Demo accounts (local seed)</div>
              <div>manager@carbonledger.local / ChangeMe@123</div>
              <div>analyst@carbonledger.local / ChangeMe@123</div>
              <div>auditor@carbonledger.local / ChangeMe@123</div>
            </div>
          </div>
          <p className="text-xs text-slate-500 mt-4">Demo data is for local development only. Replace sample emission factors with verified official sources before reporting.</p>
        </div>
      </div>
    </div>
  );
}

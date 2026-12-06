import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { BarChart3, Building2, Factory, Leaf, Calculator, Library, Truck, Target, FileText, ShieldCheck, Users, LogOut, Moon, Sun, Menu, ArrowLeftRight } from 'lucide-react';
import { useAuth } from '../lib/auth';
import { useEffect, useState } from 'react';

const nav = [
  { to: '/', label: 'Dashboard', icon: BarChart3 },
  { to: '/organizations', label: 'Organization', icon: Building2 },
  { to: '/facilities', label: 'Facilities', icon: Factory },
  { to: '/activities', label: 'Activity Data', icon: Leaf },
  { to: '/factors', label: 'Emission Factors', icon: Library },
  { to: '/calculations', label: 'Calculations', icon: Calculator },
  { to: '/suppliers', label: 'Suppliers', icon: Truck },
  { to: '/reductions', label: 'Reduction Plans', icon: Target },
  { to: '/comparisons', label: 'Comparisons', icon: ArrowLeftRight },
  { to: '/reports', label: 'ESG Reports', icon: FileText },
  { to: '/audit', label: 'Audit & Verification', icon: ShieldCheck },
  { to: '/users', label: 'Users', icon: Users },
];

export default function Layout() {
  const { user, logout } = useAuth();
  const navg = useNavigate();
  const [dark, setDark] = useState(localStorage.getItem('cl_theme') === 'dark');
  const [open, setOpen] = useState(false);
  useEffect(() => { document.documentElement.classList.toggle('dark', dark); localStorage.setItem('cl_theme', dark ? 'dark' : 'light'); }, [dark]);
  return (
    <div className="min-h-screen flex bg-mist dark:bg-[#0d1715]">
      <aside className={`fixed inset-y-0 left-0 z-30 w-72 bg-[#12372d] text-white transform transition-transform lg:translate-x-0 ${open ? 'translate-x-0' : '-translate-x-full'}`}>
        <div className="px-6 py-6 border-b border-white/10">
          <div className="flex items-center gap-3">
            <div className="h-10 w-10 rounded-xl bg-emerald-400/20 flex items-center justify-center"><Leaf className="text-emerald-300" size={22} /></div>
            <div>
              <div className="text-lg font-extrabold tracking-tight">CarbonLedger</div>
              <div className="text-xs text-emerald-100/70">ESG & Carbon Accounting</div>
            </div>
          </div>
        </div>
        <nav className="p-3 space-y-1 overflow-y-auto h-[calc(100vh-180px)]">
          {nav.map(({ to, label, icon: Icon }) => (
            <NavLink key={to} to={to} end={to === '/'} onClick={() => setOpen(false)}
              className={({ isActive }) => `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition ${isActive ? 'bg-white/12 text-white' : 'text-emerald-50/80 hover:bg-white/5 hover:text-white'}`}>
              <Icon size={18} /> {label}
            </NavLink>
          ))}
        </nav>
        <div className="absolute bottom-0 left-0 right-0 p-4 border-t border-white/10">
          <div className="text-xs text-emerald-100/70 mb-2 truncate">{user?.fullName}</div>
          <div className="text-[11px] text-emerald-100/50 mb-3 truncate">{user?.roleLabel} {user?.organizationName ? `• ${user.organizationName}` : ''}</div>
          <button onClick={() => { logout(); navg('/login'); }} className="flex items-center gap-2 text-sm text-emerald-50/80 hover:text-white"><LogOut size={16}/> Sign out</button>
        </div>
      </aside>
      {open && <div className="fixed inset-0 bg-black/30 z-20 lg:hidden" onClick={() => setOpen(false)} />}
      <div className="flex-1 lg:ml-72 min-w-0">
        <header className="sticky top-0 z-10 bg-mist/80 dark:bg-[#0d1715]/85 backdrop-blur border-b border-emerald-900/5 dark:border-white/10">
          <div className="px-4 sm:px-8 py-4 flex items-center justify-between gap-4">
            <div className="flex items-center gap-3">
              <button className="lg:hidden p-2 rounded-lg hover:bg-slate-100 dark:hover:bg-white/10" onClick={() => setOpen(true)}><Menu size={20} /></button>
              <div>
                <div className="text-sm text-slate-500 dark:text-slate-400">Enterprise Sustainability Platform</div>
                <div className="font-semibold text-slate-800 dark:text-slate-100">{user?.organizationName || 'Platform Administration'}</div>
              </div>
            </div>
            <div className="flex items-center gap-2">
              <button className="btn-muted" onClick={() => setDark(d => !d)}>{dark ? <Sun size={16}/> : <Moon size={16}/>} {dark ? 'Light' : 'Dark'}</button>
              <div className="hidden sm:flex items-center gap-2 px-3 py-2 rounded-lg bg-white border border-slate-200 dark:bg-white/5 dark:border-white/10">
                <div className="h-8 w-8 rounded-full bg-brand-100 text-brand-800 flex items-center justify-center font-bold text-xs">{user?.fullName?.split(' ').map(p=>p[0]).slice(0,2).join('')}</div>
                <div className="text-xs"><div className="font-semibold">{user?.fullName}</div><div className="text-slate-500">{user?.roleLabel}</div></div>
              </div>
            </div>
          </div>
        </header>
        <main className="p-4 sm:p-8"><Outlet /></main>
      </div>
    </div>
  );
}


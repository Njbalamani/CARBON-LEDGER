import React, { createContext, useContext, useEffect, useState } from 'react';
import { authApi, clearSession, getUser, setSession, User } from './api';

type AuthCtx = { user: User | null; loading: boolean; login: (e: string, p: string) => Promise<void>; logout: () => void; };
const Ctx = createContext<AuthCtx>(null as any);
export const useAuth = () => useContext(Ctx);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(getUser());
  const [loading, setLoading] = useState(true);
  useEffect(() => { (async () => { try { if (getUser()) { const me = await authApi.me(); setUser({ ...getUser()!, ...me }); } } catch { clearSession(); setUser(null); } finally { setLoading(false); } })(); }, []);
  const login = async (email: string, password: string) => { const res = await authApi.login(email, password); setSession(res.token, res); setUser(res); };
  const logout = () => { clearSession(); setUser(null); };
  return <Ctx.Provider value={{ user, loading, login, logout }}>{children}</Ctx.Provider>;
}

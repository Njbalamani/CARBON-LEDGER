export type User = { id?: string; email: string; fullName: string; role: string; roleLabel: string; organizationId: string | null; organizationName: string | null; token?: string };

const API = (import.meta as any).env?.VITE_API_BASE || '/api';

export function getToken() { return localStorage.getItem('cl_token'); }
export function getUser(): User | null { const v = localStorage.getItem('cl_user'); return v ? JSON.parse(v) : null; }
export function setSession(token: string, user: User) { localStorage.setItem('cl_token', token); localStorage.setItem('cl_user', JSON.stringify(user)); }
export function clearSession() { localStorage.removeItem('cl_token'); localStorage.removeItem('cl_user'); }

export async function api<T>(path: string, opts: RequestInit = {}): Promise<T> {
  const token = getToken();
  const headers: Record<string, string> = { ...(opts.headers as any || {}) };
  if (!(opts.body instanceof FormData)) headers['Content-Type'] = headers['Content-Type'] || 'application/json';
  if (token) headers['Authorization'] = `Bearer ${token}`;
  const res = await fetch(`${API}${path}`, { ...opts, headers });
  if (!res.ok) {
    let msg = `Request failed (${res.status})`;
    try { const e = await res.json(); msg = e.message || msg; } catch {}
    throw new Error(msg);
  }
  if (res.status === 204) return undefined as T;
  const ct = res.headers.get('content-type') || '';
  if (ct.includes('application/json')) return res.json();
  return res.blob() as any;
}

export const authApi = {
  login: (email: string, password: string) => api<User & {token:string}>('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }),
  me: () => api<User>('/auth/me'),
};

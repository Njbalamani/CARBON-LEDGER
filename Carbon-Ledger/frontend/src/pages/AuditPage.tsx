import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/auth';
import { PageHeader, Badge } from '../components/ui';

export default function AuditPage() {
  const { user } = useAuth();
  const orgId = user?.organizationId;
  const [records, setRecords] = useState<any[]>([]);
  const [workflows, setWorkflows] = useState<any[]>([]);
  const [docs, setDocs] = useState<any[]>([]);
  const [err, setErr] = useState('');
  const [wfForm, setWfForm] = useState({ entityType:'CALCULATION', entityId:'', comment:'' });
  const [upload, setUpload] = useState({ type:'EVIDENCE', relatedEntityType:'ACTIVITY', relatedEntityId:'', note:'', file: null as File | null });

  const load = async () => { if(!orgId) return; const [r,w,d] = await Promise.all([api<any[]>(`/audit/organization/${orgId}/records`), api<any[]>(`/audit/organization/${orgId}/workflows`), api<any[]>(`/documents/organization/${orgId}`)]); setRecords(r); setWorkflows(w); setDocs(d); };
  useEffect(()=>{ load().catch(e=>setErr(e.message)); }, [orgId]);

  const createWf = async (e:any) => { e.preventDefault(); if(!orgId) return; try { await api('/audit/workflows', {method:'POST', body: JSON.stringify({...wfForm, organizationId: orgId})}); setWfForm({...wfForm, entityId:'', comment:''}); load(); } catch(e:any){ setErr(e.message);} };
  const decide = async (id:string, status:string) => { await api(`/audit/workflows/${id}/decision`, {method:'POST', body: JSON.stringify({status, comment: status})}); load(); };
  const doUpload = async (e:any) => { e.preventDefault(); if(!orgId || !upload.file) return; const fd = new FormData(); fd.append('organizationId', orgId); fd.append('type', upload.type); fd.append('relatedEntityType', upload.relatedEntityType); fd.append('relatedEntityId', upload.relatedEntityId); fd.append('note', upload.note); fd.append('file', upload.file); try { await api('/documents/upload', {method:'POST', body: fd}); setUpload({...upload, relatedEntityId:'', note:'', file:null}); (e.target as HTMLFormElement).reset(); load(); } catch(e:any){ setErr(e.message);} };

  if (!orgId) return <div className="card p-6">Organization-bound account required.</div>;
  return (
    <div>
      <PageHeader title="Audit & verification" subtitle="Manage evidence, verification decisions, and immutable audit trail records." />
      {err && <div className="mb-4 text-sm text-rose-600">{err}</div>}
      <div className="grid grid-cols-1 xl:grid-cols-2 gap-6 mb-6">
        <div className="card p-5">
          <h3 className="font-bold mb-4">Verification workflows</h3>
          <table className="table"><thead><tr><th>Entity</th><th>Status</th><th>Requested by</th><th>Action</th></tr></thead>
            <tbody>{workflows.map((w:any)=>(<tr key={w.id}><td className="text-xs font-medium">{w.entityType}<div className="text-slate-500 break-all">{w.entityId}</div></td><td><Badge color={w.status==='APPROVED'?'green':w.status==='REJECTED'?'red':w.status==='CORRECTION_REQUESTED'?'amber':'slate'}>{w.status}</Badge></td><td className="text-xs">{w.requestedBy||'-'}</td><td className="space-x-2 whitespace-nowrap">{w.status==='PENDING' && <><button className="text-xs font-semibold text-emerald-700" onClick={()=>decide(w.id,'APPROVED')}>Approve</button><button className="text-xs font-semibold text-amber-700" onClick={()=>decide(w.id,'CORRECTION_REQUESTED')}>Request fix</button><button className="text-xs font-semibold text-rose-700" onClick={()=>decide(w.id,'REJECTED')}>Reject</button></>}</td></tr>))}{workflows.length===0 && <tr><td colSpan={4} className="py-6 text-center text-slate-500">No workflows.</td></tr>}</tbody></table>
          <form onSubmit={createWf} className="mt-5 grid grid-cols-2 gap-3 border-t pt-4">
            <div className="col-span-2 font-semibold text-sm">Create verification request</div>
            <select className="input" value={wfForm.entityType} onChange={e=>setWfForm({...wfForm,entityType:e.target.value})}><option>CALCULATION</option><option>REPORT</option><option>SUBMISSION</option><option>ACTIVITY</option></select>
            <input className="input" placeholder="Entity ID (UUID)" value={wfForm.entityId} onChange={e=>setWfForm({...wfForm,entityId:e.target.value})} required />
            <input className="input col-span-2" placeholder="Comment / evidence reference" value={wfForm.comment} onChange={e=>setWfForm({...wfForm,comment:e.target.value})} />
            <div className="col-span-2"><button className="btn-primary">Create request</button></div>
          </form>
        </div>

        <div className="card p-5">
          <h3 className="font-bold mb-4">Supporting documents</h3>
          <table className="table"><thead><tr><th>File</th><th>Type</th><th>Related to</th><th>Uploaded</th></tr></thead>
            <tbody>{docs.map((d:any)=>(<tr key={d.id}><td className="text-xs font-medium">{d.originalName}<div className="text-slate-500">{d.note||''}</div></td><td><Badge>{d.type}</Badge></td><td className="text-xs">{d.relatedEntityType||'-'}<div className="text-slate-500 break-all">{d.relatedEntityId||''}</div></td><td className="text-xs">{String(d.createdAt).slice(0,10)}</td></tr>))}{docs.length===0 && <tr><td colSpan={4} className="py-6 text-center text-slate-500">No documents.</td></tr>}</tbody></table>
          <form onSubmit={doUpload} className="mt-5 grid grid-cols-2 gap-3 border-t pt-4">
            <div className="col-span-2 font-semibold text-sm">Upload evidence</div>
            <select className="input" value={upload.type} onChange={e=>setUpload({...upload,type:e.target.value})}><option>EVIDENCE</option><option>INVOICE</option><option>METER_READING</option><option>CONTRACT</option><option>SUPPLIER_REPORT</option><option>OTHER</option></select>
            <select className="input" value={upload.relatedEntityType} onChange={e=>setUpload({...upload,relatedEntityType:e.target.value})}><option>ACTIVITY</option><option>CALCULATION</option><option>SUBMISSION</option><option>REPORT</option></select>
            <input className="input" placeholder="Related entity ID (optional)" value={upload.relatedEntityId} onChange={e=>setUpload({...upload,relatedEntityId:e.target.value})} />
            <input className="input" placeholder="Note" value={upload.note} onChange={e=>setUpload({...upload,note:e.target.value})} />
            <input className="input col-span-2" type="file" onChange={e=>setUpload({...upload,file:e.target.files?.[0]||null})} required />
            <div className="col-span-2"><button className="btn-primary">Upload document</button></div>
          </form>
        </div>
      </div>

      <div className="card p-5 overflow-auto">
        <h3 className="font-bold mb-4">Audit trail (most recent)</h3>
        <table className="table"><thead><tr><th>Time</th><th>Actor</th><th>Action</th><th>Entity</th><th>Details</th></tr></thead>
          <tbody>{records.map((r:any)=>(<tr key={r.id}><td className="text-xs whitespace-nowrap">{String(r.createdAt).replace('T',' ').slice(0,19)}</td><td className="text-xs">{r.actorEmail}</td><td><Badge color="blue">{r.action}</Badge></td><td className="text-xs">{r.entityType}<div className="text-slate-500 break-all">{r.entityId||''}</div></td><td className="text-xs text-slate-600 dark:text-slate-300">{r.details}</td></tr>))}{records.length===0 && <tr><td colSpan={5} className="py-6 text-center text-slate-500">No audit records.</td></tr>}</tbody></table>
      </div>
    </div>
  );
}

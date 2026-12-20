'use client';

import { useEffect, useState } from 'react';

const API_URL = 'http://127.0.0.1:14306';

interface MaterialLot {
  id: number;
  lotCode: string;
  materialName: string;
  stage: string;
  parentLotCode: string | null;
  supplierName: string;
  certificateRef: string;
  checkpointStatus: string;
}

interface AuditEvent {
  id: number;
  lotCode: string;
  eventType: string;
  actor: string;
  payloadSummary: string;
}

interface Overview {
  metrics: {
    total_lots: number;
    finished_goods: number;
    recalled_lots: number;
    audit_events: number;
  };
  lots: MaterialLot[];
  audit_events: AuditEvent[];
}

export default function TraceChainPage() {
  const [data, setData] = useState<Overview | null>(null);
  const [statusMsg, setStatusMsg] = useState('');
  const [lookupCode, setLookupCode] = useState('RAW-AL-100');
  const [lookupResult, setLookupResult] = useState<string>('');

  const [lotCode, setLotCode] = useState('LOT-BATCH-305');
  const [materialName, setMaterialName] = useState('Titanium Fastener Kit');
  const [parentLotCode, setParentLotCode] = useState('SUB-CNC-204');

  async function refresh() {
    const res = await fetch(`${API_URL}/api/trace/overview`);
    setData(await res.json());
  }

  useEffect(() => {
    refresh();
  }, []);

  async function registerLot(e: React.FormEvent) {
    e.preventDefault();
    const res = await fetch(`${API_URL}/api/trace/lots`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        lot_code: lotCode,
        material_name: materialName,
        parent_lot_code: parentLotCode,
        stage: 'PROCESSING',
        supplier_name: 'Internal Assembly',
        certificate_ref: 'CERT-QA-305',
      }),
    });
    if (res.ok) {
      setStatusMsg(`Lot ${lotCode} registered in genealogy graph.`);
      await refresh();
    }
  }

  async function lookupLot() {
    const res = await fetch(`${API_URL}/api/trace/lookup/${encodeURIComponent(lookupCode)}`);
    const body = await res.json();
    if (body.found) {
      setLookupResult(`${body.lot.lotCode} (${body.lot.materialName}) -> ${body.downstream_lots.length} downstream lots`);
    } else {
      setLookupResult(`Lot ${lookupCode} not found`);
    }
  }

  async function triggerRecall(code: string) {
    const res = await fetch(`${API_URL}/api/trace/recall/${encodeURIComponent(code)}`, { method: 'POST' });
    const body = await res.json();
    setStatusMsg(`Recall simulation impacted: ${body.impacted_lots.join(', ')}`);
    await refresh();
  }

  return (
    <main style={{ maxWidth: 1200, margin: '0 auto', padding: 24 }}>
      <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 24 }}>
        <div>
          <h1 style={{ margin: 0, color: '#a78bfa', fontSize: 28 }}>TraceChain</h1>
          <p style={{ margin: '4px 0 0', color: '#94a3b8' }}>Lot Genealogy, Certificates &amp; Recall Simulation</p>
        </div>
        <div style={{ display: 'flex', gap: 8 }}>
          <input value={lookupCode} onChange={(e) => setLookupCode(e.target.value)} style={{ padding: '8px 12px', borderRadius: 8, background: '#1e293b', color: 'white', border: '1px solid #334155' }} />
          <button onClick={lookupLot} style={{ padding: '8px 14px', borderRadius: 8, border: 'none', background: '#7c3aed', color: 'white', fontWeight: 600, cursor: 'pointer' }}>
            QR / Lot Lookup
          </button>
        </div>
      </header>

      {statusMsg && <div style={{ padding: 12, background: '#1e293b', borderLeft: '4px solid #a78bfa', borderRadius: 6, marginBottom: 16 }}>{statusMsg}</div>}
      {lookupResult && <div style={{ padding: 12, background: '#0f172a', border: '1px solid #7c3aed', borderRadius: 6, marginBottom: 16 }}>{lookupResult}</div>}

      {data && (
        <>
          <section style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 16, marginBottom: 24 }}>
            <div style={{ background: '#111827', padding: 16, borderRadius: 12, border: '1px solid #1f2937' }}>
              <div style={{ color: '#94a3b8', fontSize: 13 }}>Total Lots</div>
              <div style={{ fontSize: 28, fontWeight: 700 }}>{data.metrics.total_lots}</div>
            </div>
            <div style={{ background: '#111827', padding: 16, borderRadius: 12, border: '1px solid #1f2937' }}>
              <div style={{ color: '#94a3b8', fontSize: 13 }}>Finished Goods</div>
              <div style={{ fontSize: 28, fontWeight: 700, color: '#34d399' }}>{data.metrics.finished_goods}</div>
            </div>
            <div style={{ background: '#111827', padding: 16, borderRadius: 12, border: '1px solid #1f2937' }}>
              <div style={{ color: '#94a3b8', fontSize: 13 }}>Recalled Lots</div>
              <div style={{ fontSize: 28, fontWeight: 700, color: '#f87171' }}>{data.metrics.recalled_lots}</div>
            </div>
            <div style={{ background: '#111827', padding: 16, borderRadius: 12, border: '1px solid #1f2937' }}>
              <div style={{ color: '#94a3b8', fontSize: 13 }}>Audit Events</div>
              <div style={{ fontSize: 28, fontWeight: 700 }}>{data.metrics.audit_events}</div>
            </div>
          </section>

          <section style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: 20, marginBottom: 24 }}>
            <div style={{ background: '#111827', padding: 16, borderRadius: 12, border: '1px solid #1f2937' }}>
              <h2 style={{ margin: '0 0 12px', fontSize: 18 }}>Batch Genealogy &amp; Checkpoints</h2>
              <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
                <thead>
                  <tr style={{ textAlign: 'left', color: '#94a3b8', borderBottom: '1px solid #1f2937' }}>
                    <th style={{ padding: 8 }}>Lot</th>
                    <th style={{ padding: 8 }}>Material</th>
                    <th style={{ padding: 8 }}>Parent</th>
                    <th style={{ padding: 8 }}>Stage</th>
                    <th style={{ padding: 8 }}>Cert</th>
                    <th style={{ padding: 8 }}>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {data.lots.map((l) => (
                    <tr key={l.id} style={{ borderBottom: '1px solid #1e293b' }}>
                      <td style={{ padding: 8, fontWeight: 700 }}>{l.lotCode}</td>
                      <td style={{ padding: 8 }}>{l.materialName}</td>
                      <td style={{ padding: 8 }}>{l.parentLotCode || '-'}</td>
                      <td style={{ padding: 8, color: l.stage === 'RECALLED' ? '#f87171' : '#38bdf8' }}>{l.stage}</td>
                      <td style={{ padding: 8 }}>{l.certificateRef}</td>
                      <td style={{ padding: 8 }}>
                        <button onClick={() => triggerRecall(l.lotCode)} style={{ padding: '4px 10px', borderRadius: 6, border: 'none', background: '#dc2626', color: 'white', cursor: 'pointer', fontSize: 12 }}>
                          Simulate Recall
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div style={{ background: '#111827', padding: 16, borderRadius: 12, border: '1px solid #1f2937' }}>
              <h2 style={{ margin: '0 0 12px', fontSize: 18 }}>Register Lot / Checkpoint</h2>
              <form onSubmit={registerLot} style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                <input value={lotCode} onChange={(e) => setLotCode(e.target.value)} placeholder="Lot Code" style={{ padding: 8, borderRadius: 6, background: '#1e293b', color: 'white', border: '1px solid #334155' }} />
                <input value={materialName} onChange={(e) => setMaterialName(e.target.value)} placeholder="Material Name" style={{ padding: 8, borderRadius: 6, background: '#1e293b', color: 'white', border: '1px solid #334155' }} />
                <input value={parentLotCode} onChange={(e) => setParentLotCode(e.target.value)} placeholder="Parent Lot Code" style={{ padding: 8, borderRadius: 6, background: '#1e293b', color: 'white', border: '1px solid #334155' }} />
                <button type="submit" style={{ padding: 10, borderRadius: 8, border: 'none', background: '#10b981', color: '#052e16', fontWeight: 700, cursor: 'pointer' }}>
                  Register Lot
                </button>
              </form>
            </div>
          </section>

          <section style={{ background: '#111827', padding: 16, borderRadius: 12, border: '1px solid #1f2937' }}>
            <h2 style={{ margin: '0 0 12px', fontSize: 18 }}>Immutable Audit Trail</h2>
            {data.audit_events.map((ev) => (
              <div key={ev.id} style={{ padding: '8px 0', borderBottom: '1px solid #1e293b', fontSize: 13 }}>
                <strong style={{ color: '#a78bfa' }}>[{ev.eventType}]</strong> {ev.lotCode} — {ev.payloadSummary} ({ev.actor})
              </div>
            ))}
          </section>
        </>
      )}
    </main>
  );
}

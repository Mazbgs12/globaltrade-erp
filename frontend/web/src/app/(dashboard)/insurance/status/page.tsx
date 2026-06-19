'use client';

import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { insuranceClient } from '@/lib/axios';
import StatusBadge from '@/components/ui/StatusBadge';
import { Bell, ShieldOff } from 'lucide-react';

type KlaimItem = {
  idKlaim: string;
  idInvoice: string;
  statusKlaim: string;
  alasanKlaim: string;
  kronologi: string;
  createdAt: string;
  updatedAt: string;
};

const TABS = [
  { label: 'Semua', value: '' },
  { label: 'Disetujui', value: 'Approved' },
  { label: 'Ditolak', value: 'Rejected' },
  { label: 'Dalam Proses', value: 'Review' },
];

export default function InsuranceStatusPage() {
  const [activeTab, setActiveTab] = useState('');
  // Simulated "unread" state — local only, reset on click
  const [readIds, setReadIds] = useState<Set<string>>(new Set());

  const { data, isLoading, isError } = useQuery({
    queryKey: ['insurance-claims', activeTab],
    queryFn: async () => {
      const url = activeTab
        ? `/api/v1/insurance/claim?status=${activeTab}`
        : `/api/v1/insurance/claim`;
      const res = await insuranceClient.get(url);
      const raw = Array.isArray(res.data) ? res.data : [res.data];
      // eslint-disable-next-line @typescript-eslint/no-explicit-any
      return raw.map((item: any): KlaimItem => ({
        idKlaim: item.idKlaim || item.id || `KLM-${Math.random().toString(36).slice(2, 8).toUpperCase()}`,
        idInvoice: item.idInvoice || '-',
        statusKlaim: item.statusKlaim || item.status || 'Review',
        alasanKlaim: item.alasanKlaim || item.alasan || 'Gagal Bayar',
        kronologi: item.kronologi || item.keterangan || '',
        createdAt: item.createdAt || item.tglPengajuan || new Date().toISOString(),
        updatedAt: item.updatedAt || item.tglUpdate || new Date().toISOString(),
      }));
    },
  });

  const klaimList = data || [];

  const markRead = (id: string) => {
    setReadIds((prev) => new Set(Array.from(prev).concat(id)));
  };

  const formatDate = (iso: string) => {
    try {
      return new Intl.DateTimeFormat('id-ID', {
        dateStyle: 'medium',
        timeStyle: 'short',
      }).format(new Date(iso));
    } catch {
      return iso;
    }
  };

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Hasil Keputusan Klaim</h1>
          <p className="text-slate-500 mt-1">Notifikasi dan status klaim asuransi kredit Anda.</p>
        </div>
        <div className="flex items-center gap-2 bg-orange-50 text-orange-600 px-3 py-1.5 rounded-full text-sm font-medium">
          <Bell size={16} />
          {klaimList.filter((k) => !readIds.has(k.idKlaim)).length} belum dibaca
        </div>
      </div>

      {/* Filter Tabs */}
      <div className="flex border-b border-slate-200">
        {TABS.map((tab) => (
          <button
            key={tab.value}
            onClick={() => setActiveTab(tab.value)}
            className={`px-5 py-3 text-sm font-medium transition-colors relative ${
              activeTab === tab.value
                ? 'text-blue-600'
                : 'text-slate-500 hover:text-slate-700'
            }`}
          >
            {tab.label}
            {activeTab === tab.value && (
              <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-blue-600" />
            )}
          </button>
        ))}
      </div>

      {/* Content */}
      {isLoading && (
        <div className="space-y-4">
          {[1, 2, 3].map((i) => (
            <div key={i} className="bg-white rounded-lg border border-slate-200 p-5 animate-pulse">
              <div className="flex justify-between mb-3">
                <div className="h-4 bg-slate-200 rounded w-1/4" />
                <div className="h-6 bg-slate-200 rounded w-20" />
              </div>
              <div className="h-4 bg-slate-200 rounded w-3/4 mb-2" />
              <div className="h-3 bg-slate-100 rounded w-1/3" />
            </div>
          ))}
        </div>
      )}

      {isError && (
        <div className="bg-red-50 border border-red-200 text-red-600 p-4 rounded-lg text-sm">
          Gagal memuat data klaim. Silakan coba lagi.
        </div>
      )}

      {!isLoading && !isError && klaimList.length === 0 && (
        <div className="flex flex-col items-center justify-center py-20 text-slate-400 gap-4">
          <ShieldOff size={56} className="text-slate-300" />
          <p className="text-lg font-medium text-slate-500">Belum ada notifikasi klaim</p>
          <p className="text-sm">Klaim yang Anda ajukan akan muncul di sini setelah diproses.</p>
        </div>
      )}

      {/* Claim Feed */}
      {!isLoading && !isError && (
        <div className="space-y-3">
          {klaimList.map((klaim) => {
            const isUnread = !readIds.has(klaim.idKlaim);
            return (
              <div
                key={klaim.idKlaim}
                onClick={() => markRead(klaim.idKlaim)}
                className={`relative bg-white rounded-lg border p-5 cursor-pointer transition-all hover:shadow-sm ${
                  isUnread ? 'border-blue-200 bg-blue-50/30' : 'border-slate-200'
                }`}
              >
                {/* Unread dot */}
                {isUnread && (
                  <div className="absolute top-4 right-4 w-2.5 h-2.5 rounded-full bg-red-500" />
                )}

                <div className="flex items-start justify-between gap-4 mb-3">
                  <div>
                    <p className="font-semibold text-slate-900 text-sm">
                      Klaim #{klaim.idKlaim}
                    </p>
                    <p className="text-xs text-slate-500 mt-0.5">
                      Invoice: <span className="text-blue-600">{klaim.idInvoice}</span>
                    </p>
                  </div>
                  <StatusBadge status={klaim.statusKlaim} />
                </div>

                <div className="text-sm text-slate-600 space-y-1">
                  <p>
                    <span className="font-medium">Alasan:</span> {klaim.alasanKlaim}
                  </p>
                  {klaim.kronologi && (
                    <p className="line-clamp-2 text-slate-500 italic">
                      &ldquo;{klaim.kronologi}&rdquo;
                    </p>
                  )}
                </div>

                <div className="mt-3 flex items-center justify-between text-xs text-slate-400 border-t border-slate-100 pt-2">
                  <span>Diajukan: {formatDate(klaim.createdAt)}</span>
                  <span>Diperbarui: {formatDate(klaim.updatedAt)}</span>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}

'use client';

import { useQuery } from '@tanstack/react-query';
import { scfClient } from '@/lib/axios';  // ← PASTIKAN INI
import { useState } from 'react';
import { Loader2 } from 'lucide-react';
import StatusBadge from '@/components/ui/StatusBadge';

type InvoiceItem = {
  idInvoice: string;
  namaBuyer: string;
  sisaHariJatuhTempo: number;
  nilaiTagihan: number;
  yieldPersen?: number;
  status: string;
};

export default function MarketplacePage() {
  const [filter, setFilter] = useState('Semua');
  const tabs = ['Semua', 'Otomotif', 'Agrikultur', 'Retail'];

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['marketplace', filter],
    queryFn: async () => {
      console.log('🔍 Fetching marketplace from SCF client...');
      const res = await scfClient.get('/api/v1/scf/marketplace');
      console.log('✅ Response:', res.data);
      return res.data as InvoiceItem[];
    },
    retry: 1,
  });

  if (isLoading) {
    return (
      <div className="flex justify-center items-center py-20">
        <Loader2 className="animate-spin text-blue-600" size={40} />
      </div>
    );
  }

  if (isError) {
    console.error('Error fetching marketplace:', error);
    return (
      <div className="bg-red-50 border border-red-200 text-red-600 p-4 rounded">
        Gagal mengambil data katalog lelang dari server. Detail: {error?.message || 'Unknown error'}
      </div>
    );
  }

  const invoices = data || [];

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Katalog Lelang Factoring</h1>

      {/* Filter Tabs */}
      <div className="flex gap-2 border-b border-slate-200 pb-2">
        {tabs.map((tab) => (
          <button
            key={tab}
            onClick={() => setFilter(tab)}
            className={`px-4 py-2 rounded-t-lg text-sm font-medium ${
              filter === tab
                ? 'bg-blue-600 text-white'
                : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
            }`}
          >
            {tab}
          </button>
        ))}
      </div>

      {/* Grid Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {invoices.length === 0 ? (
          <p className="col-span-full text-center text-slate-500 py-10">
            Belum ada invoice yang aktif di marketplace.
          </p>
        ) : (
          invoices.map((invoice) => (
            <div key={invoice.idInvoice} className="bg-white rounded-lg shadow-sm border border-slate-200 p-6">
              <div className="flex justify-between items-start">
                <div>
                  <p className="text-sm font-medium text-blue-600">{invoice.idInvoice}</p>
                  <p className="text-sm text-slate-600 mt-1">{invoice.namaBuyer}</p>
                </div>
                <StatusBadge status={invoice.status} />
              </div>
              <div className="mt-4 space-y-1">
                <p className="text-sm text-slate-500">
                  Sisa Hari: <span className="font-medium">{invoice.sisaHariJatuhTempo ?? '-'} hari</span>
                </p>
                <p className="text-xl font-bold text-slate-900">
                  {new Intl.NumberFormat('id-ID', { style: 'currency', currency: 'IDR' }).format(invoice.nilaiTagihan)}
                </p>
                {invoice.yieldPersen && (
                  <p className="text-sm text-green-600 font-semibold">
                    Yield: {invoice.yieldPersen}%
                  </p>
                )}
              </div>
              <button className="mt-4 w-full bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700 transition-colors">
                Danai Sekarang
              </button>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
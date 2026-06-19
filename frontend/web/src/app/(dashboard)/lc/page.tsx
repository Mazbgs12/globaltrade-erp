'use client';

import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import apiClient from '@/lib/axios';
import StatusBadge from '@/components/ui/StatusBadge';
import { Search, Plus } from 'lucide-react';
import Link from 'next/link';

type LCData = {
  idLC: string;
  applicant: string;
  beneficiary: string;
  issuingBank: string;
  nilaic: number;
  statusLC: string;
};

export default function LCDashboard() {
  const [searchTerm, setSearchTerm] = useState('');

  const { data, isLoading, isError } = useQuery({
    queryKey: ['lc-dashboard'],
    queryFn: async () => {
      const res = await apiClient.get('/api/v1/lc/dashboard?importirId=IMP-2026-0001');
      
      let rawData = res.data;
      if (!Array.isArray(rawData)) {
        rawData = [rawData];
      }
      // eslint-disable-next-line @typescript-eslint/no-explicit-any
      return rawData.map((item: any) => ({
        idLC: item.idLC || item.id_lc,
        applicant: item.applicant || item.namaImportir || '-',
        beneficiary: item.beneficiary || item.namaEksportir || '-',
        issuingBank: item.issuingBank || item.namaBank || '-',
        nilaic: item.nilaic || item.nilai || 0,
        statusLC: item.statusLC || item.status || 'Draft'
      }));
    }
  });

  const lcList = data || [];

  const filteredData = lcList.filter((item: LCData) =>
  item.idLC?.toLowerCase().includes(searchTerm.toLowerCase())
);

const totalLcAktif = lcList.filter((lc: LCData) => lc.statusLC === 'Proses').length;
const menungguValid = lcList.filter((lc: LCData) => lc.statusLC === 'Draft' || lc.statusLC === 'Review').length;
const lcSettled = lcList.filter((lc: LCData) => lc.statusLC === 'Settled').length;

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-slate-900">Dashboard Letter of Credit</h1>
        <Link 
          href="/lc/new" 
          className="flex items-center gap-2 bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700 transition-colors"
        >
          <Plus size={18} />
          <span>Pengajuan LC Baru</span>
        </Link>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="bg-white p-6 rounded-lg shadow-sm border border-slate-200 border-l-4 border-l-blue-600">
          <p className="text-sm font-medium text-slate-500 mb-1">Total LC Aktif</p>
          <p className="text-3xl font-bold text-slate-900">
            {isLoading ? '...' : totalLcAktif}
          </p>
        </div>
        
        <div className="bg-white p-6 rounded-lg shadow-sm border border-slate-200 border-l-4 border-l-orange-600">
          <p className="text-sm font-medium text-slate-500 mb-1">Menunggu Valid</p>
          <p className="text-3xl font-bold text-slate-900">
            {isLoading ? '...' : menungguValid}
          </p>
        </div>

        <div className="bg-white p-6 rounded-lg shadow-sm border border-slate-200 border-l-4 border-l-green-600">
          <p className="text-sm font-medium text-slate-500 mb-1">LC Settled</p>
          <p className="text-3xl font-bold text-slate-900">
            {isLoading ? '...' : lcSettled}
          </p>
        </div>
      </div>

      {/* Data Table Area */}
      <div className="bg-white rounded-lg shadow-sm border border-slate-200 overflow-hidden">
        <div className="p-4 border-b border-slate-200 flex justify-between items-center bg-slate-50">
          <h2 className="font-semibold text-slate-800">Daftar LC</h2>
          
          <div className="relative">
            <input 
              type="text" 
              placeholder="Cari ID LC..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="pl-9 pr-4 py-2 border border-slate-300 rounded text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 w-64"
            />
            <Search className="absolute left-3 top-2.5 text-slate-400" size={16} />
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-100 text-slate-600 font-medium">
              <tr>
                <th className="px-6 py-3">ID LC</th>
                <th className="px-6 py-3">Applicant</th>
                <th className="px-6 py-3">Beneficiary</th>
                <th className="px-6 py-3">Value</th>
                <th className="px-6 py-3">Status</th>
              </tr>
            </thead>
            <tbody>
              {isLoading && (
                <tr>
                  <td colSpan={5} className="px-6 py-8 text-center text-slate-500">Memuat data...</td>
                </tr>
              )}
              
              {isError && (
                <tr>
                  <td colSpan={5} className="px-6 py-8 text-center text-red-500">Gagal memuat data dashboard</td>
                </tr>
              )}

              {!isLoading && !isError && filteredData.length === 0 && (
                <tr>
                  <td colSpan={5} className="px-6 py-8 text-center text-slate-500">Tidak ada data LC</td>
                </tr>
              )}

              {filteredData.map((lc: LCData, index: number) => (
                <tr key={lc.idLC} className={index % 2 === 0 ? 'bg-white' : 'bg-gray-50'}>
                  <td className="px-6 py-4 font-medium text-blue-600">{lc.idLC}</td>
                  <td className="px-6 py-4">{lc.applicant}</td>
                  <td className="px-6 py-4">{lc.beneficiary}</td>
                  <td className="px-6 py-4">
                    {new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(lc.nilaic)}
                  </td>
                  <td className="px-6 py-4">
                    <StatusBadge status={lc.statusLC} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        
        {/* Pagination placeholder */}
        <div className="p-4 border-t border-slate-200 flex items-center justify-between bg-white text-sm">
          <span className="text-slate-500">
            Menampilkan {filteredData.length} data
          </span>
          <div className="flex gap-2">
            <button className="px-3 py-1 border border-slate-300 rounded hover:bg-slate-50 text-slate-600 disabled:opacity-50">Sebelumnnya</button>
            <button className="px-3 py-1 border border-slate-300 rounded hover:bg-slate-50 text-slate-600 disabled:opacity-50">Selanjutnya</button>
          </div>
        </div>
      </div>
    </div>
  );
}
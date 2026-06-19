'use client';

import { useState, useCallback } from 'react';
import { useQuery, useMutation } from '@tanstack/react-query';
import { wcoClient } from '@/lib/axios';
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  PieChart, Pie, Cell, Legend,
} from 'recharts';
import { Loader2, TrendingUp, Droplets, Activity } from 'lucide-react';

type CccTrendItem = {
  kuartal: number;
  rata_rata_dso_hari: number;
  total_nilai_invoice: number;
};

type ModalDistribusiItem = {
  komponen: string;
  nilai: number;
  persentase: number;
};

type DashboardData = {
  ccc_trend: CccTrendItem[];
  distribusi_modal: ModalDistribusiItem[];
};

type SimResult = {
  proyeksi_likuiditas: number;
  skor_kesehatan: number;
};

const DONUT_COLORS = ['#2563EB', '#16A34A', '#EA580C'];

const formatIDR = (val: number) =>
  new Intl.NumberFormat('id-ID', { style: 'currency', currency: 'IDR', maximumFractionDigits: 0 }).format(val);

export default function WcoDashboardPage() {
  const [yieldPersen, setYieldPersen] = useState(4.5);
  const [targetCcc, setTargetCcc] = useState(30);

  // Fetch dashboard data (CCC trend + distribusi modal)
  const { data: dashData, isLoading: isDashLoading } = useQuery<DashboardData>({
    queryKey: ['wco-dashboard'],
    queryFn: async () => {
      const res = await wcoClient.get('/api/v1/wco/dashboard');
      return res.data;
    },
  });

  // Simulate mutation — POST /api/v1/wco/simulate
  const simMutation = useMutation<SimResult, Error, { yield_persen: number; target_ccc_hari: number }>({
    mutationFn: async (params) => {
      const res = await wcoClient.post('/api/v1/wco/simulate', params);
      return res.data;
    },
  });

  const handleSimulate = useCallback(() => {
    simMutation.mutate({ yield_persen: yieldPersen, target_ccc_hari: targetCcc });
  }, [yieldPersen, targetCcc, simMutation]);

  const cccTrend: CccTrendItem[] = dashData?.ccc_trend || [];
  const distribusi: ModalDistribusiItem[] = dashData?.distribusi_modal || [];
  const simResult: SimResult | undefined = simMutation.data;

  const barChartData = cccTrend.map((d) => ({
    name: `Q${d.kuartal}`,
    dso: parseFloat(d.rata_rata_dso_hari.toFixed(1)),
  }));

  const donutData = distribusi.length > 0
    ? distribusi.map((d) => ({ name: d.komponen, value: parseFloat(d.persentase.toFixed(1)) }))
    : [
        { name: 'Piutang', value: 0 },
        { name: 'Kas', value: 0 },
      ];

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Dashboard Optimasi Modal Kerja</h1>
        <p className="text-slate-500 mt-1">Analisis CCC, distribusi modal, dan simulasi proyeksi likuiditas.</p>
      </div>

      {/* Top Row — Config (Left) + Simulation Preview (Right) */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">

        {/* Configuration Panel */}
        <div className="bg-white rounded-lg shadow-sm border border-slate-200 p-6 space-y-6">
          <h2 className="text-lg font-semibold text-slate-800">Konfigurasi Parameter</h2>

          {/* Yield Slider */}
          <div>
            <div className="flex justify-between items-center mb-2">
              <label className="text-sm font-medium text-slate-700">Yield Factoring</label>
              <span className="text-sm font-bold text-blue-600">{yieldPersen.toFixed(2)}%</span>
            </div>
            <input
              type="range"
              min={0.01}
              max={99.99}
              step={0.01}
              value={yieldPersen}
              onChange={(e) => setYieldPersen(parseFloat(e.target.value))}
              className="w-full accent-blue-600"
            />
            <div className="flex justify-between text-xs text-slate-400 mt-1">
              <span>0.01%</span>
              <span>99.99%</span>
            </div>
          </div>

          {/* Target CCC Slider */}
          <div>
            <div className="flex justify-between items-center mb-2">
              <label className="text-sm font-medium text-slate-700">Target CCC</label>
              <span className="text-sm font-bold text-orange-600">{targetCcc} hari</span>
            </div>
            <input
              type="range"
              min={1}
              max={365}
              step={1}
              value={targetCcc}
              onChange={(e) => setTargetCcc(parseInt(e.target.value))}
              className="w-full accent-orange-600"
            />
            <div className="flex justify-between text-xs text-slate-400 mt-1">
              <span>1 hari</span>
              <span>365 hari</span>
            </div>
          </div>

          <button
            onClick={handleSimulate}
            disabled={simMutation.isPending}
            className="w-full bg-blue-600 text-white font-medium py-2.5 rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-60 flex items-center justify-center gap-2"
          >
            {simMutation.isPending && <Loader2 size={16} className="animate-spin" />}
            {simMutation.isPending ? 'Menghitung...' : 'Jalankan Simulasi'}
          </button>
        </div>

        {/* Simulation Preview */}
        <div className="bg-white rounded-lg shadow-sm border border-slate-200 p-6 space-y-4">
          <h2 className="text-lg font-semibold text-slate-800">Preview Simulasi</h2>

          {!simResult && !simMutation.isPending && (
            <div className="flex flex-col items-center justify-center h-40 text-slate-400 gap-2">
              <TrendingUp size={40} className="text-slate-300" />
              <p className="text-sm">Atur parameter dan klik &ldquo;Jalankan Simulasi&rdquo;</p>
            </div>
          )}

          {simMutation.isPending && (
            <div className="flex flex-col items-center justify-center h-40 text-blue-500 gap-3">
              <Loader2 size={40} className="animate-spin" />
              <p className="text-sm">Menghitung proyeksi...</p>
            </div>
          )}

          {simResult && (
            <div className="space-y-4 pt-2">
              {/* Proyeksi Likuiditas */}
              <div className="bg-green-50 rounded-lg p-4 border border-green-100">
                <div className="flex items-center gap-2 text-green-700 mb-1">
                  <Droplets size={18} />
                  <span className="text-sm font-medium">Proyeksi Likuiditas</span>
                </div>
                <p className="text-2xl font-bold text-green-800">
                  {formatIDR(simResult.proyeksi_likuiditas)}
                </p>
                <p className="text-xs text-green-600 mt-1">Setelah potongan yield {yieldPersen.toFixed(2)}%</p>
              </div>

              {/* Skor Kesehatan */}
              <div className="bg-blue-50 rounded-lg p-4 border border-blue-100">
                <div className="flex items-center gap-2 text-blue-700 mb-2">
                  <Activity size={18} />
                  <span className="text-sm font-medium">Skor Kesehatan Modal</span>
                </div>
                <div className="flex items-end gap-3">
                  <p className="text-4xl font-bold text-blue-800">{simResult.skor_kesehatan}</p>
                  <p className="text-slate-500 text-sm mb-1">/ 100</p>
                </div>
                {/* Score bar */}
                <div className="mt-2 h-2 bg-blue-100 rounded-full overflow-hidden">
                  <div
                    className={`h-full rounded-full transition-all duration-500 ${
                      simResult.skor_kesehatan >= 70 ? 'bg-green-500' :
                      simResult.skor_kesehatan >= 40 ? 'bg-orange-500' : 'bg-red-500'
                    }`}
                    style={{ width: `${simResult.skor_kesehatan}%` }}
                  />
                </div>
                <p className="text-xs text-blue-600 mt-1">
                  {simResult.skor_kesehatan >= 70 ? '✅ Sehat' :
                   simResult.skor_kesehatan >= 40 ? '⚠️ Perlu Perhatian' : '🔴 Kritis'}
                </p>
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Charts Row */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">

        {/* Bar Chart: CCC Trend */}
        <div className="bg-white rounded-lg shadow-sm border border-slate-200 p-6">
          <h2 className="text-lg font-semibold text-slate-800 mb-4">Tren CCC per Kuartal</h2>
          {isDashLoading ? (
            <div className="flex items-center justify-center h-48 text-slate-400">
              <Loader2 size={32} className="animate-spin" />
            </div>
          ) : barChartData.length === 0 ? (
            <div className="flex items-center justify-center h-48 text-slate-400 text-sm">
              Belum ada data CCC.
            </div>
          ) : (
            <ResponsiveContainer width="100%" height={220}>
              <BarChart data={barChartData} margin={{ top: 5, right: 10, left: 0, bottom: 5 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="name" tick={{ fontSize: 12, fill: '#64748b' }} />
                <YAxis tick={{ fontSize: 12, fill: '#64748b' }} unit=" hr" />
                <Tooltip
                  contentStyle={{ borderRadius: 8, border: '1px solid #e2e8f0', fontSize: 12 }}
                  formatter={(val) => [`${val ?? 0} hari`, 'Rata-rata DSO']}
                />
                <Bar dataKey="dso" fill="#2563EB" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          )}
        </div>

        {/* Donut Chart: Distribusi Modal */}
        <div className="bg-white rounded-lg shadow-sm border border-slate-200 p-6">
          <h2 className="text-lg font-semibold text-slate-800 mb-4">Distribusi Modal Kerja</h2>
          {isDashLoading ? (
            <div className="flex items-center justify-center h-48 text-slate-400">
              <Loader2 size={32} className="animate-spin" />
            </div>
          ) : donutData.every((d) => d.value === 0) ? (
            <div className="flex items-center justify-center h-48 text-slate-400 text-sm">
              Belum ada data distribusi modal.
            </div>
          ) : (
            <ResponsiveContainer width="100%" height={220}>
              <PieChart>
                <Pie
                  data={donutData}
                  cx="50%"
                  cy="50%"
                  innerRadius={60}
                  outerRadius={90}
                  paddingAngle={4}
                  dataKey="value"
                >
                  {donutData.map((_, index) => (
                    <Cell key={`cell-${index}`} fill={DONUT_COLORS[index % DONUT_COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip
                  formatter={(val) => [`${val ?? 0}%`, '']}
                  contentStyle={{ borderRadius: 8, border: '1px solid #e2e8f0', fontSize: 12 }}
                />
                <Legend
                  iconType="circle"
                  iconSize={10}
                  wrapperStyle={{ fontSize: 12, paddingTop: 8 }}
                />
              </PieChart>
            </ResponsiveContainer>
          )}
        </div>
      </div>
    </div>
  );
}

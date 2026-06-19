'use client';

import { useState, useEffect, useRef } from 'react';
import { useRouter } from 'next/navigation';
import { insuranceClient } from '@/lib/axios';
import { Search, Loader2, AlertTriangle, ChevronDown, CheckCircle2 } from 'lucide-react';

type InvoiceStatus = {
  idInvoice: string;
  status: string;
};

const ALASAN_OPTIONS = [
  'Kebangkrutan',
  'Gagal Bayar',
  'Risiko Politik',
];

export default function InsuranceClaimPage() {
  const router = useRouter();

  // Search state
  const [searchId, setSearchId] = useState('');
  const [isSearching, setIsSearching] = useState(false);
  const [invoiceStatus, setInvoiceStatus] = useState<InvoiceStatus | null>(null);
  const [searchError, setSearchError] = useState('');

  // Form state
  const [alasanKlaim, setAlasanKlaim] = useState('Kebangkrutan');
  const [kronologi, setKronologi] = useState('');
  const [buktiFile, setBuktiFile] = useState<File | null>(null);

  // Submit state
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState('');
  const [submitSuccess, setSubmitSuccess] = useState(false);

  // Debounce ref
  const debounceRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  // Debounced search — 500ms
  useEffect(() => {
    if (!searchId.trim()) {
      setInvoiceStatus(null);
      setSearchError('');
      return;
    }

    if (debounceRef.current) clearTimeout(debounceRef.current);

    debounceRef.current = setTimeout(async () => {
      setIsSearching(true);
      setSearchError('');
      setInvoiceStatus(null);

      try {
        const res = await insuranceClient.get(`/api/v1/insurance/invoice/${searchId.trim()}/status`);
        setInvoiceStatus(res.data);
      } catch (err: unknown) {
        if (
          typeof err === 'object' &&
          err !== null &&
          'response' in err &&
          (err as { response?: { status?: number } }).response?.status === 404
        ) {
          setSearchError('Invoice tidak ditemukan.');
        } else {
          setSearchError('Terjadi kesalahan saat mencari invoice.');
        }
      } finally {
        setIsSearching(false);
      }
    }, 500);

    return () => {
      if (debounceRef.current) clearTimeout(debounceRef.current);
    };
  }, [searchId]);

  const isOverdue = invoiceStatus?.status === 'Overdue';

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!invoiceStatus || !isOverdue) return;

    setIsSubmitting(true);
    setSubmitError('');

    try {
      await insuranceClient.post('/api/v1/insurance/claim', {
        idInvoice: invoiceStatus.idInvoice,
        alasanKlaim,
        kronologi,
        buktiUrl: buktiFile ? buktiFile.name : null,
      });

      setSubmitSuccess(true);
      setTimeout(() => router.push('/insurance/status'), 1500);
    } catch {
      setSubmitError('Gagal mengajukan klaim. Silakan coba lagi.');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Form Klaim Asuransi Kredit</h1>
        <p className="text-slate-500 mt-1">Cari invoice yang melewati jatuh tempo untuk mengajukan klaim asuransi.</p>
      </div>

      {/* Search Bar */}
      <div className="bg-white rounded-lg shadow-sm border border-slate-200 p-6">
        <label className="block text-sm font-medium text-slate-700 mb-2">Cari ID Invoice</label>
        <div className="relative">
          <input
            type="text"
            value={searchId}
            onChange={(e) => setSearchId(e.target.value)}
            placeholder="Contoh: INV-2026-0001"
            className="w-full pl-10 pr-4 py-2.5 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none text-sm"
          />
          <Search className="absolute left-3 top-3 text-slate-400" size={16} />
          {isSearching && (
            <Loader2 className="absolute right-3 top-3 text-blue-500 animate-spin" size={16} />
          )}
        </div>

        {/* Search Result — Not Found */}
        {searchError && (
          <div className="mt-3 flex items-center gap-2 text-sm text-red-600 bg-red-50 p-3 rounded border border-red-200">
            <AlertTriangle size={16} />
            {searchError}
          </div>
        )}

        {/* Search Result — Found but NOT Overdue */}
        {invoiceStatus && !isOverdue && (
          <div className="mt-3 flex items-center gap-2 text-sm text-orange-600 bg-orange-50 p-3 rounded border border-orange-200">
            <AlertTriangle size={16} />
            Invoice <strong className="mx-1">{invoiceStatus.idInvoice}</strong> belum melewati jatuh tempo
            (status saat ini: <strong className="ml-1">{invoiceStatus.status}</strong>). Klaim tidak dapat diajukan.
          </div>
        )}

        {/* Search Result — Overdue: Accordion opens */}
        {invoiceStatus && isOverdue && !submitSuccess && (
          <div className="mt-4">
            <div className="flex items-center gap-2 text-sm text-green-700 bg-green-50 p-3 rounded border border-green-200 mb-4">
              <ChevronDown size={16} />
              Invoice <strong className="mx-1">{invoiceStatus.idInvoice}</strong> berstatus
              <strong className="ml-1 text-green-800">Overdue</strong> — formulir klaim tersedia di bawah.
            </div>

            {/* Claim Form */}
            <form onSubmit={handleSubmit} className="space-y-4 border-t border-slate-200 pt-4">
              {submitError && (
                <div className="p-3 bg-red-50 text-red-600 text-sm rounded border border-red-200">
                  {submitError}
                </div>
              )}

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  Alasan Klaim <span className="text-red-500">*</span>
                </label>
                <select
                  value={alasanKlaim}
                  onChange={(e) => setAlasanKlaim(e.target.value)}
                  className="w-full px-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none text-sm"
                  required
                >
                  {ALASAN_OPTIONS.map((opt) => (
                    <option key={opt} value={opt}>{opt}</option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  Kronologi Kejadian <span className="text-red-500">*</span>
                </label>
                <textarea
                  value={kronologi}
                  onChange={(e) => setKronologi(e.target.value)}
                  rows={4}
                  required
                  placeholder="Jelaskan kronologi kejadian secara singkat dan jelas..."
                  className="w-full px-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none text-sm resize-none"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  Upload Bukti <span className="text-slate-400 font-normal">(opsional)</span>
                </label>
                <input
                  type="file"
                  accept=".pdf,.jpg,.jpeg,.png"
                  onChange={(e) => setBuktiFile(e.target.files?.[0] || null)}
                  className="w-full text-sm text-slate-500 file:mr-4 file:py-2 file:px-4 file:rounded file:border-0 file:text-sm file:font-medium file:bg-blue-50 file:text-blue-700 hover:file:bg-blue-100"
                />
              </div>

              <button
                type="submit"
                disabled={isSubmitting || !kronologi.trim()}
                className="w-full bg-blue-600 text-white font-medium py-2.5 px-4 rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
              >
                {isSubmitting && <Loader2 size={16} className="animate-spin" />}
                {isSubmitting ? 'Memproses...' : 'Ajukan Klaim'}
              </button>
            </form>
          </div>
        )}

        {/* Success */}
        {submitSuccess && (
          <div className="mt-4 flex flex-col items-center justify-center py-8 text-green-600 gap-3">
            <CheckCircle2 size={48} />
            <p className="font-semibold text-lg">Klaim berhasil diajukan!</p>
            <p className="text-sm text-slate-500">Mengalihkan ke halaman status...</p>
          </div>
        )}
      </div>
    </div>
  );
}

'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import apiClient from '@/lib/axios';

export default function LcApplicationForm() {
  const router = useRouter();
  const [step, setStep] = useState(1);
  const [loading, setLoading] = useState(false);
  const [submitError, setSubmitError] = useState('');

  // ✅ STATE — semua field yang dibutuhkan backend
  const [formData, setFormData] = useState({
    idApplicant: 'IMP-2026-0001',   // Hardcoded sesuai seed
    idEksportir: 'EXP-2026-0001',   // Hardcoded sesuai seed
    idBank: 'BNK-0001',             // Hardcoded sesuai seed (bank pertama)

    mataUang: 'USD',
    nilai: '',
    tglPengiriman: '',
    tglJatuhTempo: '',
    incoterms: 'FOB',
    
    // Opsional: untuk dokumentasi, tidak dikirim ke backend
    dokumenPersyaratan: ''
  });

  const [validationError, setValidationError] = useState('');

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
    
    if (name === 'tglPengiriman' || name === 'tglJatuhTempo') {
      setValidationError('');
    }
  };

  const validateStep2 = () => {
    if (!formData.tglPengiriman || !formData.tglJatuhTempo) return true;

    const pengirimanDate = new Date(formData.tglPengiriman);
    const jatuhTempoDate = new Date(formData.tglJatuhTempo);
    
    const requiredJatuhTempo = new Date(pengirimanDate);
    requiredJatuhTempo.setDate(requiredJatuhTempo.getDate() + 15);

    if (jatuhTempoDate < requiredJatuhTempo) {
      setValidationError('Tanggal Jatuh Tempo harus minimal 15 hari setelah Tanggal Pengiriman.');
      return false;
    }
    
    setValidationError('');
    return true;
  };

  const nextStep = () => {
    if (step === 2 && !validateStep2()) return;
    setStep(prev => Math.min(prev + 1, 3));
  };

  const prevStep = () => {
    setStep(prev => Math.max(prev - 1, 1));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateStep2()) return;

    setLoading(true);
    setSubmitError('');

    try {
      // ✅ PAYLOAD YANG BENAR (sesuai DTO backend)
      await apiClient.post('/api/v1/lc/application', {
        idPemohon: formData.idApplicant,
        idEksportir: formData.idEksportir,   // ← perbaiki dari idBeneficiary
        idBank: formData.idBank,
        mataUang: formData.mataUang,
        nilaiLC: parseFloat(formData.nilai),
        tglPengiriman: formData.tglPengiriman,
        tglJatuhTempo: formData.tglJatuhTempo,
        incoterms: formData.incoterms
        // ❌ JANGAN kirim dokumenPersyaratan (tidak ada di DTO)
      });
      
      router.push('/lc');
    } catch {
      setSubmitError('Gagal mengajukan LC. Silakan coba lagi.');
      setLoading(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Form Pengajuan LC Baru</h1>
        <p className="text-slate-500 mt-1">Lengkapi data untuk menerbitkan Letter of Credit baru.</p>
      </div>

      {/* Stepper Header */}
      <div className="flex items-center justify-between bg-white p-4 rounded-lg shadow-sm border border-slate-200">
        {[1, 2, 3].map((num) => (
          <div key={num} className="flex items-center">
            <div className={`flex items-center justify-center w-8 h-8 rounded-full font-medium ${
              step >= num ? 'bg-blue-600 text-white' : 'bg-slate-100 text-slate-400'
            }`}>
              {num}
            </div>
            <span className={`ml-3 font-medium ${step >= num ? 'text-slate-900' : 'text-slate-400'}`}>
              {num === 1 ? 'Detail Pihak' : num === 2 ? 'Transaksi' : 'Dokumen'}
            </span>
            {num < 3 && <div className="w-12 h-px bg-slate-200 mx-4 hidden sm:block"></div>}
          </div>
        ))}
      </div>

      <div className="bg-white rounded-lg shadow-sm border border-slate-200 p-6">
        {submitError && (
          <div className="mb-6 p-3 bg-red-50 text-red-600 text-sm rounded border border-red-200">
            {submitError}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          
          {/* Step 1: Detail Pihak */}
          {step === 1 && (
            <div className="space-y-4">
              <h2 className="text-lg font-semibold text-slate-800 border-b pb-2 mb-4">Informasi Pihak Terlibat</h2>
              
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">ID Applicant (Anda)</label>
                <input 
                  type="text" 
                  name="idApplicant"
                  value={formData.idApplicant}
                  readOnly
                  className="w-full px-4 py-2 border border-slate-300 rounded bg-slate-100 text-slate-500 outline-none" 
                />
              </div>

              {/* ✅ HAPUS input idBeneficiary — ganti dengan idEksportir yang sudah ada di bawah */}
              
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">ID Eksportir (Beneficiary)</label>
                <input 
                  type="text" 
                  name="idEksportir"
                  value={formData.idEksportir}
                  onChange={handleChange}
                  placeholder="Contoh: EXP-2026-0001"
                  required
                  className="w-full px-4 py-2 border border-slate-300 rounded focus:ring-2 focus:ring-blue-500 outline-none" 
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">ID Bank <span className="text-red-500">*</span></label>
                <input
                  type="text"
                  name="idBank"
                  value={formData.idBank}
                  onChange={handleChange}
                  placeholder="Contoh: BNK-0001"
                  required
                  className="w-full px-4 py-2 border border-slate-300 rounded focus:ring-2 focus:ring-blue-500 outline-none"
                />
                <p className="text-xs text-slate-500">Masukkan ID Bank dari daftar bank mitra</p>
              </div>
            </div>
          )}

          {/* Step 2: Transaksi */}
          {step === 2 && (
            <div className="space-y-4">
              <h2 className="text-lg font-semibold text-slate-800 border-b pb-2 mb-4">Detail Transaksi</h2>
              
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Mata Uang</label>
                  <select 
                    name="mataUang" 
                    value={formData.mataUang}
                    onChange={handleChange}
                    className="w-full px-4 py-2 border border-slate-300 rounded focus:ring-2 focus:ring-blue-500 outline-none"
                  >
                    <option value="USD">USD - US Dollar</option>
                    <option value="IDR">IDR - Rupiah</option>
                    <option value="EUR">EUR - Euro</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Nilai LC</label>
                  <input 
                    type="number" 
                    name="nilai"
                    value={formData.nilai}
                    onChange={handleChange}
                    placeholder="0.00"
                    min="1"
                    required
                    className="w-full px-4 py-2 border border-slate-300 rounded focus:ring-2 focus:ring-blue-500 outline-none" 
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Tanggal Pengiriman</label>
                  <input 
                    type="date" 
                    name="tglPengiriman"
                    value={formData.tglPengiriman}
                    onChange={handleChange}
                    required
                    className="w-full px-4 py-2 border border-slate-300 rounded focus:ring-2 focus:ring-blue-500 outline-none" 
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Tanggal Jatuh Tempo</label>
                  <input 
                    type="date" 
                    name="tglJatuhTempo"
                    value={formData.tglJatuhTempo}
                    onChange={handleChange}
                    required
                    className={`w-full px-4 py-2 border rounded focus:ring-2 outline-none ${
                      validationError ? 'border-red-500 focus:ring-red-500' : 'border-slate-300 focus:ring-blue-500'
                    }`} 
                  />
                  {validationError && (
                    <p className="mt-1 text-sm text-red-600">{validationError}</p>
                  )}
                </div>
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">Incoterms</label>
                <select 
                  name="incoterms" 
                  value={formData.incoterms}
                  onChange={handleChange}
                  className="w-full px-4 py-2 border border-slate-300 rounded focus:ring-2 focus:ring-blue-500 outline-none"
                >
                  <option value="FOB">FOB (Free on Board)</option>
                  <option value="CIF">CIF (Cost, Insurance, and Freight)</option>
                  <option value="EXW">EXW (Ex Works)</option>
                </select>
              </div>
            </div>
          )}

          {/* Step 3: Dokumen */}
          {step === 3 && (
            <div className="space-y-4">
              <h2 className="text-lg font-semibold text-slate-800 border-b pb-2 mb-4">Persyaratan Dokumen</h2>
              
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">Dokumen yang Dibutuhkan</label>
                <p className="text-xs text-slate-500 mb-2">Catatan internal (tidak dikirim ke sistem LC).</p>
                <textarea 
                  name="dokumenPersyaratan"
                  value={formData.dokumenPersyaratan}
                  onChange={handleChange}
                  rows={4}
                  placeholder="1. Commercial Invoice (3 copies)&#10;2. Bill of Lading (Original)&#10;3. Packing List"
                  className="w-full px-4 py-2 border border-slate-300 rounded focus:ring-2 focus:ring-blue-500 outline-none" 
                ></textarea>
              </div>
            </div>
          )}

          {/* Navigation Buttons */}
          <div className="mt-8 pt-6 border-t border-slate-200 flex justify-between">
            {step > 1 ? (
              <button 
                type="button" 
                onClick={prevStep}
                disabled={loading}
                className="px-6 py-2 border border-slate-300 text-slate-700 rounded hover:bg-slate-50 transition-colors"
              >
                Kembali
              </button>
            ) : (
              <div></div>
            )}
            
            {step < 3 ? (
              <button 
                type="button" 
                onClick={nextStep}
                disabled={!!validationError}
                className="px-6 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
              >
                Selanjutnya
              </button>
            ) : (
              <button 
                type="submit" 
                disabled={loading}
                className="px-6 py-2 bg-green-600 text-white rounded hover:bg-green-700 transition-colors disabled:opacity-70 flex items-center gap-2"
              >
                {loading ? 'Memproses...' : 'Kirim Pengajuan LC'}
              </button>
            )}
          </div>
        </form>
      </div>
    </div>
  );
}
'use client';

import { useState, useRef } from 'react';
import { useRouter } from 'next/navigation';
import { UploadCloud, FileText, CheckCircle2, Loader2 } from 'lucide-react';
import { scfClient } from '@/lib/axios';

export default function ScfUploadPage() {
  const router = useRouter();
  const fileInputRef = useRef<HTMLInputElement>(null);
  
  const [file, setFile] = useState<File | null>(null);
  const [isDragging, setIsDragging] = useState(false);
  const [isScanning, setIsScanning] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [errorMsg, setErrorMsg] = useState('');
  const [successMsg, setSuccessMsg] = useState('');

  // Form State (Auto-filled by OCR simulation)
  const [formData, setFormData] = useState({
    noInvoice: '',
    namaBuyer: '',
    nilaiIdr: '',
    tglJatuhTempo: '',
  });

  const [isAgreed, setIsAgreed] = useState(false);

  // --- Drag & Drop Handlers ---
  const handleDragOver = (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(true);
  };

  const handleDragLeave = (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(false);
  };

  const handleDrop = (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(false);
    if (e.dataTransfer.files && e.dataTransfer.files.length > 0) {
      handleFile(e.dataTransfer.files[0]);
    }
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files.length > 0) {
      handleFile(e.target.files[0]);
    }
  };

  const handleFile = (uploadedFile: File) => {
    setErrorMsg('');
    setSuccessMsg('');
    
    // Validate file type and size (max 5MB)
    const validTypes = ['application/pdf', 'text/xml', 'application/xml'];
    if (!validTypes.includes(uploadedFile.type)) {
      setErrorMsg('Format file tidak didukung. Harap unggah PDF atau XML.');
      return;
    }
    
    if (uploadedFile.size > 5 * 1024 * 1024) {
      setErrorMsg('Ukuran file maksimal 5MB.');
      return;
    }

    setFile(uploadedFile);
    simulateOCR();
  };

  // --- OCR Simulation ---
  const simulateOCR = () => {
    setIsScanning(true);
    // Reset form while scanning
    setFormData({
      noInvoice: '',
      namaBuyer: '',
      nilaiIdr: '',
      tglJatuhTempo: '',
    });

    // Simulate OCR delay (2 seconds)
    setTimeout(() => {
      // Mock data for OCR result
      const mockResult = {
        noInvoice: `INV-${Math.floor(Math.random() * 10000).toString().padStart(4, '0')}`,
        namaBuyer: 'PT Pembeli Global Nusantara',
        nilaiIdr: (Math.floor(Math.random() * 500) + 100) * 1000000, // Random 100M - 600M
        tglJatuhTempo: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0], // 30 days from now
      };

      setFormData({
        noInvoice: mockResult.noInvoice,
        namaBuyer: mockResult.namaBuyer,
        nilaiIdr: mockResult.nilaiIdr.toString(),
        tglJatuhTempo: mockResult.tglJatuhTempo,
      });
      setIsScanning(false);
    }, 2000);
  };

  // --- Form Handlers ---
  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!isAgreed || isScanning || !file) return;

    setIsSubmitting(true);
    setErrorMsg('');

    try {
      // POST to backend API (multipart/form-data for real upload, but using JSON to match common DTO spec if file upload isn't fully backed)
      // Based on typical SCF spec: we send DTO. Assuming backend wants InvoiceUploadRequest.
      await scfClient.post('/api/v1/scf/invoice', {
        idEksportir: 'EXP-2026-0001',
        namaBuyer: formData.namaBuyer,
        nilaiTagihan: parseFloat(formData.nilaiIdr),
        tglJatuhTempo: formData.tglJatuhTempo
      });

      setSuccessMsg('Invoice berhasil diunggah dan diajukan ke SCF Marketplace.');
      setTimeout(() => {
        router.push('/scf/marketplace');
      }, 2000);
      
    } catch {
      setErrorMsg('Terjadi kesalahan saat mengajukan invoice.');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="max-w-6xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Upload Invoice</h1>
        <p className="text-slate-500 mt-1">Unggah invoice Anda untuk didanai melalui SCF Marketplace.</p>
      </div>

      {errorMsg && (
        <div className="p-4 bg-red-50 border border-red-200 text-red-600 rounded">
          {errorMsg}
        </div>
      )}

      {successMsg && (
        <div className="p-4 bg-green-50 border border-green-200 text-green-700 rounded flex items-center gap-2">
          <CheckCircle2 size={20} />
          {successMsg}
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
        {/* Left Side: Dropzone */}
        <div className="bg-white rounded-lg shadow-sm border border-slate-200 p-6 flex flex-col">
          <h2 className="text-lg font-semibold text-slate-800 mb-4">Dokumen Invoice</h2>
          
          <div 
            className={`flex-1 flex flex-col items-center justify-center border-2 border-dashed rounded-lg p-8 text-center cursor-pointer transition-colors ${
              isDragging ? 'border-blue-500 bg-blue-50' : 'border-slate-300 bg-slate-50 hover:bg-slate-100'
            }`}
            onDragOver={handleDragOver}
            onDragLeave={handleDragLeave}
            onDrop={handleDrop}
            onClick={() => fileInputRef.current?.click()}
          >
            <input 
              type="file" 
              ref={fileInputRef} 
              className="hidden" 
              accept=".pdf,.xml"
              onChange={handleFileChange}
            />
            
            {file && !isScanning ? (
              <div className="flex flex-col items-center text-blue-600">
                <FileText size={48} className="mb-2" />
                <p className="font-medium">{file.name}</p>
                <p className="text-xs text-slate-500 mt-1">{(file.size / 1024 / 1024).toFixed(2)} MB</p>
                <button 
                  className="mt-4 text-sm text-slate-500 hover:text-slate-700 underline"
                  onClick={(e) => { e.stopPropagation(); setFile(null); }}
                >
                  Ganti File
                </button>
              </div>
            ) : (
              <div className="flex flex-col items-center text-slate-500">
                <UploadCloud size={48} className="mb-4 text-slate-400" />
                <p className="font-medium text-slate-700">DRAG & DROP atau KLIK untuk upload</p>
                <p className="text-sm mt-2">Format yang didukung: PDF, XML</p>
                <p className="text-sm">Ukuran maksimal: 5MB</p>
              </div>
            )}
          </div>
        </div>

        {/* Right Side: Auto-fill Form */}
        <div className="bg-white rounded-lg shadow-sm border border-slate-200 p-6">
          <h2 className="text-lg font-semibold text-slate-800 mb-4">Detail Invoice (OCR)</h2>

          {isScanning ? (
            // Skeleton Loader
            <div className="space-y-6 animate-pulse">
              <div className="flex items-center justify-center py-4 text-blue-600">
                <Loader2 className="animate-spin mr-2" size={24} />
                <span>Membaca dokumen...</span>
              </div>
              {[1, 2, 3, 4].map((i) => (
                <div key={i} className="space-y-2">
                  <div className="h-4 bg-slate-200 rounded w-1/4"></div>
                  <div className="h-10 bg-slate-100 rounded w-full"></div>
                </div>
              ))}
            </div>
          ) : (
            <form onSubmit={handleSubmit} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">No. Invoice</label>
                <input 
                  type="text" 
                  name="noInvoice"
                  value={formData.noInvoice}
                  onChange={handleInputChange}
                  required
                  className="w-full px-4 py-2 border border-slate-300 rounded focus:ring-2 focus:ring-blue-500 outline-none" 
                  disabled={!file}
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">Nama Buyer</label>
                <input 
                  type="text" 
                  name="namaBuyer"
                  value={formData.namaBuyer}
                  onChange={handleInputChange}
                  required
                  className="w-full px-4 py-2 border border-slate-300 rounded focus:ring-2 focus:ring-blue-500 outline-none"
                  disabled={!file} 
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">Nilai Invoice (IDR)</label>
                <input 
                  type="number" 
                  name="nilaiIdr"
                  value={formData.nilaiIdr}
                  onChange={handleInputChange}
                  required
                  className="w-full px-4 py-2 border border-slate-300 rounded focus:ring-2 focus:ring-blue-500 outline-none" 
                  disabled={!file}
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">Tanggal Jatuh Tempo</label>
                <input 
                  type="date" 
                  name="tglJatuhTempo"
                  value={formData.tglJatuhTempo}
                  onChange={handleInputChange}
                  required
                  className="w-full px-4 py-2 border border-slate-300 rounded focus:ring-2 focus:ring-blue-500 outline-none" 
                  disabled={!file}
                />
              </div>

              <div className="mt-6 pt-4 border-t border-slate-200">
                <label className="flex items-start gap-3 cursor-pointer">
                  <input 
                    type="checkbox" 
                    checked={isAgreed}
                    onChange={(e) => setIsAgreed(e.target.checked)}
                    disabled={!file || !formData.noInvoice}
                    className="mt-1 w-4 h-4 text-blue-600 border-gray-300 rounded focus:ring-blue-500"
                  />
                  <span className="text-sm text-slate-600">
                    Saya menyatakan bahwa invoice ini valid, asli, dan belum pernah didanai oleh pihak lain manapun.
                  </span>
                </label>
              </div>

              <button 
                type="submit" 
                disabled={!isAgreed || isSubmitting || !file || !formData.noInvoice}
                className="w-full mt-4 bg-blue-600 text-white font-medium py-2 px-4 rounded hover:bg-blue-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
              >
                {isSubmitting ? 'Memproses...' : 'Ajukan ke Marketplace'}
              </button>
            </form>
          )}
        </div>
      </div>
    </div>
  );
}

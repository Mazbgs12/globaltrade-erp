import Link from 'next/link';
import { 
  FileText, 
  Briefcase, 
  ShieldCheck, 
  TrendingUp,
  LogOut
} from 'lucide-react';
import { useRouter } from 'next/navigation';

export default function Sidebar() {
  const router = useRouter();

  const handleLogout = () => {
    localStorage.removeItem('token');
    router.push('/login');
  };

  return (
    <aside className="w-[260px] h-screen bg-slate-900 text-white flex flex-col fixed left-0 top-0">
      <div className="p-6">
        <h1 className="text-xl font-bold tracking-wider">GlobalTrade ERP</h1>
      </div>
      
      <nav className="flex-1 overflow-y-auto py-4">
        <ul className="space-y-1">
          <li>
            <div className="px-6 py-2 text-xs font-semibold text-slate-400 uppercase tracking-wider">
              Modul Utama
            </div>
          </li>
          
          <li>
            <Link href="/lc" className="flex items-center gap-3 px-6 py-3 hover:bg-slate-800 transition-colors">
              <FileText size={20} />
              <span>Manajemen LC</span>
            </Link>
          </li>
          
          <li>
            <div className="px-6 py-3 flex items-center gap-3 text-slate-300 font-medium border-l-4 border-transparent">
              <Briefcase size={20} />
              <span>SCF Marketplace</span>
            </div>
            <ul className="pl-14 space-y-2 mt-1 mb-2 text-sm">
              <li>
                <Link href="/scf/upload" className="block py-1 text-slate-400 hover:text-white transition-colors">
                  Upload Invoice
                </Link>
              </li>
              <li>
                <Link href="/scf/marketplace" className="block py-1 text-slate-400 hover:text-white transition-colors">
                  Katalog Lelang
                </Link>
              </li>
              <li>
                <Link href="/scf/history" className="block py-1 text-slate-400 hover:text-white transition-colors">
                  Riwayat Pencairan
                </Link>
              </li>
            </ul>
          </li>

          <li>
            <div className="px-6 py-3 flex items-center gap-3 text-slate-300 font-medium">
              <ShieldCheck size={20} />
              <span>Manajemen Asuransi</span>
            </div>
            <ul className="pl-14 space-y-2 mt-1 mb-2 text-sm">
              <li>
                <Link href="/insurance/claim" className="block py-1 text-slate-400 hover:text-white transition-colors">
                  Form Klaim Gagal Bayar
                </Link>
              </li>
              <li>
                <Link href="/insurance/status" className="block py-1 text-slate-400 hover:text-white transition-colors">
                  Hasil Keputusan Klaim
                </Link>
              </li>
            </ul>
          </li>

          <li>
            <div className="px-6 py-3 flex items-center gap-3 text-slate-300 font-medium">
              <TrendingUp size={20} />
              <span>Optimasi Modal Kerja</span>
            </div>
            <ul className="pl-14 space-y-2 mt-1 mb-2 text-sm">
              <li>
                <Link href="/wco/dashboard" className="block py-1 text-slate-400 hover:text-white transition-colors">
                  Dashboard Analitik
                </Link>
              </li>
            </ul>
          </li>
        </ul>
      </nav>

      <div className="p-4 border-t border-slate-800">
        <button 
          onClick={handleLogout}
          className="flex items-center gap-3 w-full px-4 py-2 text-slate-300 hover:text-white hover:bg-slate-800 rounded transition-colors"
        >
          <LogOut size={20} />
          <span>Keluar</span>
        </button>
      </div>
    </aside>
  );
}

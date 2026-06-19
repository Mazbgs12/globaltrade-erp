import axios from 'axios';

console.log('🔧 Environment Variables:', {
  LC: process.env.NEXT_PUBLIC_LC_SERVICE_URL,
  SCF: process.env.NEXT_PUBLIC_SCF_SERVICE_URL,
  INSURANCE: process.env.NEXT_PUBLIC_INSURANCE_SERVICE_URL,
  WCO: process.env.NEXT_PUBLIC_WCO_SERVICE_URL,
});

// Helper untuk membuat instance axios dengan baseURL
const createClient = (baseURL: string, name: string) => {
  console.log(`📦 Creating ${name} client with baseURL:`, baseURL);
  
  const client = axios.create({
    baseURL,
    headers: { 'Content-Type': 'application/json' },
    timeout: 10000,
  });

  // Request interceptor: inject token
  client.interceptors.request.use(
    (config) => {
      const token = localStorage.getItem('token');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
      console.log(`[${name}] ${config.method?.toUpperCase()} ${config.baseURL}${config.url}`);
      return config;
    },
    (error) => Promise.reject(error)
  );

  // Response interceptor: handle 401
  client.interceptors.response.use(
    (response) => response,
    (error) => {
      if (error.response?.status === 401) {
        localStorage.removeItem('token');
        window.location.href = '/login';
      }
      return Promise.reject(error);
    }
  );

  return client;
};

// 🔥 PASTIKAN URL DI BAWAH INI BENAR
const LC_URL = process.env.NEXT_PUBLIC_LC_SERVICE_URL || 'http://localhost:8081';
const SCF_URL = process.env.NEXT_PUBLIC_SCF_SERVICE_URL || 'http://localhost:8082';
const INSURANCE_URL = process.env.NEXT_PUBLIC_INSURANCE_SERVICE_URL || 'http://localhost:8083';
const WCO_URL = process.env.NEXT_PUBLIC_WCO_SERVICE_URL || 'http://localhost:8084';

// Buat instance untuk masing-masing service
export const apiClient = createClient(LC_URL, 'LC');
export const scfClient = createClient(SCF_URL, 'SCF');
export const insuranceClient = createClient(INSURANCE_URL, 'INSURANCE');
export const wcoClient = createClient(WCO_URL, 'WCO');

// Default export tetap apiClient untuk backward compatibility
export default apiClient;
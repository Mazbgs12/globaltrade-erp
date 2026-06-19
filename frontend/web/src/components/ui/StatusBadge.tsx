import React from 'react';

type StatusBadgeProps = {
  status: string;
};

export default function StatusBadge({ status }: StatusBadgeProps) {
  let bgColor = 'bg-gray-400';
  const textColor = 'text-white';
  const lowercaseStatus = status?.toLowerCase() || '';

  // Logic: Settled/Active/Approved -> bg-green-600
  if (['settled', 'active', 'approved'].includes(lowercaseStatus)) {
    bgColor = 'bg-green-600';
  } 
  // Proses/Review/Pending -> bg-orange-600
  else if (['proses', 'review', 'pending'].includes(lowercaseStatus)) {
    bgColor = 'bg-orange-600';
  } 
  // Ditolak/Rejected/Gagal -> bg-red-600
  else if (['ditolak', 'rejected', 'gagal'].includes(lowercaseStatus)) {
    bgColor = 'bg-red-600';
  }
  // Draft uses default bg-gray-400

  return (
    <span className={`px-2.5 py-1 text-xs font-semibold rounded-full ${bgColor} ${textColor}`}>
      {status}
    </span>
  );
}

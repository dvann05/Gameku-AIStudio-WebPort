import React from 'react';
import { X } from 'lucide-react';

interface ModalShellProps {
  title: string;
  subtitle?: string;
  onClose: () => void;
  children: React.ReactNode;
  maxWidthClass?: string;
}

export const ModalShell: React.FC<ModalShellProps> = ({
  title,
  subtitle,
  onClose,
  children,
  maxWidthClass = 'max-w-3xl',
}) => {
  return (
    <div
      className="fixed inset-0 z-40 bg-[#1B1109]/55 backdrop-blur-[2px] flex items-center justify-center p-3 sm:p-5"
      onClick={onClose}
    >
      <div
        className={`w-full ${maxWidthClass} max-h-[88vh] rounded-2xl bg-[#FBF2DC] border-2 border-[#C9A063] shadow-2xl flex flex-col overflow-hidden`}
        onClick={(e) => e.stopPropagation()}
      >
        <div className="px-5 py-3.5 bg-gradient-to-r from-[#F3E4C1] via-[#FBF2DC] to-[#F3E4C1] border-b-2 border-[#C9A063] flex items-center justify-between gap-3">
          <div>
            <h2 className="font-display text-lg sm:text-xl font-extrabold text-[#3A2414] leading-tight">
              {title}
            </h2>
            {subtitle && <p className="text-xs font-medium text-[#6B4D33] mt-0.5">{subtitle}</p>}
          </div>
          <button
            onClick={onClose}
            className="w-9 h-9 rounded-xl bg-[#EED9A4] hover:bg-[#DFC17F] border border-[#C9A063] flex items-center justify-center text-[#3A2414] transition-colors cursor-pointer"
            aria-label="Tutup panel"
          >
            <X className="w-5 h-5" />
          </button>
        </div>
        <div className="p-4 sm:p-5 overflow-y-auto parchment-scroll flex-1">{children}</div>
      </div>
    </div>
  );
};

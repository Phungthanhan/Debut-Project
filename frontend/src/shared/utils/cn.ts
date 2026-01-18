import { type ClassValue, clsx } from 'clsx';
import { twMerge } from 'tailwind-merge';

// Hàm này giúp gộp class Tailwind thông minh (ví dụ: gộp p-4 và p-2 -> lấy p-2)
export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs));
}
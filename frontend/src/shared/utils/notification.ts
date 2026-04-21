import { ElNotification } from 'element-plus';
import { h } from 'vue';
import { AlertCircle } from 'lucide-vue-next'; // Icon cho đẹp

export const showBeautifulError = (code: number, message: string) => {
  ElNotification({
    title: 'Lỗi giao dịch',
    message: h('div', { class: 'mt-1 flex flex-col gap-1' }, [
      h('span', { class: 'text-sm text-gray-600' }, message),
      h('span', { class: 'text-[11px] font-mono text-rose-500 bg-rose-50 px-2 py-0.5 rounded w-fit mt-1' }, `Error Code: ${code}`)
    ]),
    icon: h(AlertCircle, { class: 'w-6 h-6 text-rose-500' }),
    customClass: 'premium-error-toast', // Class CSS custom
    duration: 5000,
    showClose: true,
  });
};
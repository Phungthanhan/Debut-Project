// src/directives/permission.ts
import { useAuthStore } from '@/modules/auth/stores/auth.store'; // Sửa lại đường dẫn import auth.store cho chuẩn với project của bạn
import type { DirectiveBinding } from 'vue';

export const permissionDirective = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const authStore = useAuthStore();
    const requiredPermission = binding.value; // Ví dụ: 'DISC_TEMPLATE_CREATE'

    if (requiredPermission) {
      // Check xem user có quyền này không
      const hasAccess = authStore.hasPermission(requiredPermission);
      
      if (!hasAccess) {
        // Nếu KHÔNG có quyền -> Xóa luôn nút/thẻ HTML này khỏi giao diện
        el.parentNode?.removeChild(el);
      }
    }
  }
};
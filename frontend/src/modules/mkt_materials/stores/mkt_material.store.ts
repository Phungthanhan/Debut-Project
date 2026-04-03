import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { MktMaterialService } from '../services/mkt_material.service';
import type { MktMaterial } from '../types/mkt_material.type';
import { useAuthStore } from '@/modules/auth/stores/auth.store'; 

export const useMktMaterialStore = defineStore('mkt_material', () => {
  const authStore = useAuthStore();
  const materials = ref<MktMaterial[]>([]);
  const loading = ref(false);
  const total = ref(0);
  const isLocked = ref(false);

  // Lấy thông tin user an toàn cho tính năng cá nhân hóa (A)
  const currentUserInfo = computed(() => ({
    fullName: authStore.user?.fullName || 'Đối tác',
    phone: authStore.user?.profile?.phone || '', 
    affiliateCode: String(authStore.user?.id || '') 
  }));

  // Fetch cho trang Affiliate Hub
  const fetchAffiliateMaterials = async (page = 0, size = 12, type?: string) => {
    loading.value = true;
    isLocked.value = false;
    try {
      const res = await MktMaterialService.getAffiliateMaterials(page, size, type);
      const data = (res as any).data || res;
      if (data.code === 1000) {
        materials.value = data.result.content;
        total.value = data.result.totalElements;
      }
    } catch (error: any) {
      if (error.response?.status === 403) {
        isLocked.value = true; 
        materials.value = [];
      }
    } finally {
      loading.value = false;
    }
  };

  // FETCH CHO ADMIN (QUAN TRỌNG: Đã khôi phục logic)
  const fetchAdminMaterials = async (page = 0, size = 10, search?: string) => {
    loading.value = true;
    try {
      const res = await MktMaterialService.getAdminMaterials(page, size, search);
      const data = (res as any).data || res;
      if (data.code === 1000) {
        materials.value = data.result.content;
        total.value = data.result.totalElements;
      }
    } catch (error) {
      console.error("Lỗi tải danh sách admin:", error);
    } finally {
      loading.value = false;
    }
  };

  return {
    materials, loading, total, isLocked, currentUserInfo,
    fetchAffiliateMaterials, fetchAdminMaterials
  };
});
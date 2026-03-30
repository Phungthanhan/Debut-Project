import { defineStore } from 'pinia';
import { ref } from 'vue';
import { MktMaterialService } from '../services/mkt_material.service';
import type { MktMaterial } from '../types/mkt_material.type';

export const useMktMaterialStore = defineStore('mkt_material', () => {
  const materials = ref<MktMaterial[]>([]);
  const loading = ref(false);
  const total = ref(0);
  const isLocked = ref(false); // CỜ BẮT LỖI 403 - CHƯA TỐT NGHIỆP

  // Fetch cho Affiliate
  const fetchAffiliateMaterials = async (page = 0, size = 12, type?: string) => {
    loading.value = true;
    isLocked.value = false;
    try {
      const res = await MktMaterialService.getAffiliateMaterials(page, size, type);
      if (res.code === 1000) {
        materials.value = res.result.content;
        total.value = res.result.totalElements;
      }
    } catch (error: any) {
      // Nếu Backend trả 403 Forbidden (Interceptor báo chưa tốt nghiệp)
      if (error.response?.status === 403) {
        isLocked.value = true; 
        materials.value = [];
      } else {
        console.error("Lỗi khi tải Kho tư liệu:", error);
      }
    } finally {
      loading.value = false;
    }
  };

  // Fetch cho Admin
  const fetchAdminMaterials = async (page = 0, size = 10, search?: string) => {
    loading.value = true;
    try {
      const res = await MktMaterialService.getAdminMaterials(page, size, search);
      if (res.code === 1000) {
        materials.value = res.result.content;
        total.value = res.result.totalElements;
      }
    } catch (error) {
      console.error("Lỗi tải danh sách admin:", error);
    } finally {
      loading.value = false;
    }
  };

  return {
    materials,
    loading,
    total,
    isLocked,
    fetchAffiliateMaterials,
    fetchAdminMaterials
  };
});
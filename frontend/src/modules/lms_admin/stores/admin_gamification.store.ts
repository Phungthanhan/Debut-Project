import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import { adminGamificationService } from '@/modules/lms_admin/services/admin_gamification.service'; // Chỉnh lại đường dẫn nếu cần

export const useAdminGamificationStore = defineStore('adminGamificationStore', () => {
  // --- STATES ---
  const badges = ref<any[]>([]);
  const isLoading = ref(false);
  const isSaving = ref(false);
  const isAwarding = ref(false);

  // --- ACTIONS ---
  // 1. Lấy danh sách
  const fetchBadges = async () => {
    isLoading.value = true;
    try {
      const res: any = await adminGamificationService.getAllBadges();
      badges.value = res.result || res.data || [];
    } catch (error) {
      ElMessage.error('Lỗi khi tải danh sách huy hiệu');
    } finally {
      isLoading.value = false;
    }
  };

  // 2. Thêm mới
  const createBadge = async (payload: { name: string; description: string; iconUrl: string }) => {
    isSaving.value = true;
    try {
      await adminGamificationService.createBadge(payload);
      ElMessage.success('Thêm huy hiệu thành công');
      await fetchBadges(); // Tải lại danh sách
      return true;
    } catch (error) {
      ElMessage.error('Lỗi khi thêm huy hiệu');
      return false;
    } finally {
      isSaving.value = false;
    }
  };

  // 3. Cập nhật
  const updateBadge = async (id: number, payload: { name: string; description: string; iconUrl: string }) => {
    isSaving.value = true;
    try {
      await adminGamificationService.updateBadge(id, payload);
      ElMessage.success('Cập nhật huy hiệu thành công');
      await fetchBadges(); // Tải lại danh sách
      return true;
    } catch (error) {
      ElMessage.error('Lỗi khi cập nhật huy hiệu');
      return false;
    } finally {
      isSaving.value = false;
    }
  };

  // 4. Xóa
  const deleteBadge = async (id: number) => {
    try {
      await adminGamificationService.deleteBadge(id);
      ElMessage.success('Đã xóa huy hiệu');
      await fetchBadges(); // Tải lại danh sách
      return true;
    } catch (error) {
      ElMessage.error('Lỗi khi xóa huy hiệu');
      return false;
    }
  };

  // 5. Trao huy hiệu
  const awardBadge = async (userId: number, badgeId: number) => {
    isAwarding.value = true;
    try {
      await adminGamificationService.awardBadge(userId, badgeId);
      ElMessage.success(`Đã trao huy hiệu thành công cho User ID: ${userId}`);
      return true;
    } catch (error) {
      ElMessage.error('Lỗi khi trao huy hiệu (Có thể User đã sở hữu rồi)');
      return false;
    } finally {
      isAwarding.value = false;
    }
  };

  return {
    badges,
    isLoading,
    isSaving,
    isAwarding,
    fetchBadges,
    createBadge,
    updateBadge,
    deleteBadge,
    awardBadge
  };
});
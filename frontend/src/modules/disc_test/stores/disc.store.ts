import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import DiscClientService, { type DiscAvailableTemplate } from '../services/disc.service';
import { type DiscHistoryItem, type DiscSummary } from '../services/disc.service';
import { type DiscInviteInfo } from '../services/disc.service'; 

export const useDiscClientStore = defineStore('disc-client', () => {
  // --- STATE ---
  const availableTemplates = ref<DiscAvailableTemplate[]>([]);
  const currentTemplate = ref<DiscAvailableTemplate | null>(null); // [MỚI] Lưu bài test đang xem
  const loading = ref(false);
  const submitting = ref(false); // [MỚI] Loading cho nút Bắt đầu
  const summary = ref<DiscSummary | null>(null);
  const history = ref<DiscHistoryItem[]>([]);
  const inviteInfo = ref<DiscInviteInfo | null>(null); // [MỚI]
  const internalTemplates = ref<DiscAvailableTemplate[]>([]);

  // --- ACTIONS ---

  // 1. Lấy danh sách bài test (Dùng cho Library Page)
  const fetchAvailableTemplates = async () => {
    loading.value = true;
    try {
      const res = await DiscClientService.getAvailableTemplates();
      // Nếu có kết quả trả về
      if (res.code === 1000) {
        availableTemplates.value = res.result || [];
      }
    } catch (error: any) {
      // 🌟 FIX: Kiểm tra nếu là lỗi 401 (Chưa đăng nhập) thì IM LẶNG NUỐT LỖI
      // Không văng lỗi ra console, không gọi Message Error
      if (error?.response?.status === 401 || error?.response?.status === 403) {
        console.warn('Truy cập trang khách: API yêu cầu đăng nhập. Vẫn hiển thị giao diện mẫu.');
        availableTemplates.value = []; // Set mảng rỗng để không bị sập trang
      } else {
        // Nếu là lỗi khác (500 Server Error) thì mới log ra
        console.error('Failed to fetch templates:', error);
      }
    } finally {
      loading.value = false;
    }
  };

  // 2. [MỚI] Lấy chi tiết bài test (Dùng cho Intro Page)
  const fetchTemplateDetail = async (id: number) => {
    loading.value = true;
    currentTemplate.value = null; // Reset data cũ để tránh hiển thị nhầm
    try {
      const res = await DiscClientService.getTemplateDetail(id);
      if (res.code === 1000) {
        currentTemplate.value = res.result;
      }
    } catch (error) {
      console.error('Failed to fetch template detail:', error);
      ElMessage.error('Không thể tải thông tin bài test.');
    } finally {
      loading.value = false;
    }
  };

  // 4. Lấy dữ liệu cho màn Dashboard
  const fetchDashboardData = async () => {
    loading.value = true;
    try {
      // Gọi song song cả 2 API để tiết kiệm thời gian
      const [resSummary, resHistory] = await Promise.all([
        DiscClientService.getDashboardSummary(),
        DiscClientService.getHistory()
      ]);

      if (resSummary.code === 1000) {
        summary.value = resSummary.result;
      }
      if (resHistory.code === 1000) {
        history.value = resHistory.result || [];
      }
    } catch (error) {
      console.error('Lỗi tải dashboard:', error);
    } finally {
      loading.value = false;
    }
  };

  // [MỚI] Action check token
  const checkInviteToken = async (token: string) => {
    loading.value = true;
    inviteInfo.value = null;
    try {
      const res = await DiscClientService.validateInviteToken(token);
      if (res.code === 1000) {
        inviteInfo.value = res.result;
        // Gán luôn template vào currentTemplate để tái sử dụng logic hiển thị nếu cần
        currentTemplate.value = res.result.template;
      }
    } catch (error) {
      console.error('Invalid token:', error);
    } finally {
      loading.value = false;
    }
  };

  // [UPDATE] Action startTestSession nhận thêm token
  const startTestSession = async (templateId: number, inviteToken?: string) => {
    submitting.value = true;
    try {
      // Truyền thêm inviteToken vào service
      const res = await DiscClientService.createSession(templateId, inviteToken);
      if ((res.code === 1000 || res.code === 201) && res.result?.sessionId) {
        return res.result.sessionId;
      }
    } catch (error: any) {
      // ... xử lý lỗi như cũ
      ElMessage.error(error.response?.data?.message || 'Lỗi khởi tạo bài thi.');
    } finally {
      submitting.value = false;
    }
    return null;
  };

  const fetchInternalTemplates = async () => {
  loading.value = true;
  try {
    const res = await DiscClientService.getInternalTemplates();
    if (res.code === 1000) {
      internalTemplates.value = res.result || [];
    }
  } catch (error) {
    console.error('Lỗi lấy bài test nội bộ:', error);
  } finally {
    loading.value = false;
  }
};

  return {
    // State
    availableTemplates,
    currentTemplate,
    loading,
    submitting,
    summary,
    history,
    inviteInfo,
    internalTemplates,
  fetchInternalTemplates,
    checkInviteToken,
    fetchDashboardData,

    // Actions
    fetchAvailableTemplates,
    fetchTemplateDetail,
    startTestSession
  };
});
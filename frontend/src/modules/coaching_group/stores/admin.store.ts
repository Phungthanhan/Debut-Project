import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import AdminService, {
  type PoolHeatmapResponse,
  type AdminWithdrawalResponse,
  type PathwayDetailResponse,
  type CoachingClassResponse
} from '../services/admin.service';

import { ca } from 'element-plus/es/locale/index.mjs';

export const useAdminStore = defineStore('adminStore', () => {
  // ==========================================
  // 1. STATE
  // ==========================================
  const heatmapData = ref<PoolHeatmapResponse[]>([]);
  const loadingHeatmap = ref(false);
  const selectedKickoffPathwayId = ref<number | null>(null); // State mới
const kickoffHeatmapData = ref<any[]>([]); // Thêm state riêng cho ma trận Kickoff
 
  const withdrawals = ref<AdminWithdrawalResponse[]>([]);
  const loadingFinance = ref(false);

  const pathways = ref<PathwayDetailResponse[]>([]);
  const loadingPathways = ref(false);

  const draftStudents = ref<any[]>([]);
  const loadingStudents = ref(false);
  // THÊM: 2 State còn thiếu để lưu danh sách Lớp Nháp và Giảng viên
  const draftClasses = ref<any[]>([]);
  const availableCoaches = ref<any[]>([]);
  const surveys = ref<any[]>([]); // Danh sách bài khảo sát
  const loadingSurveys = ref(false);
  const coachingClasses = ref<CoachingClassResponse[]>([]);
  const loadingClasses = ref(false);
  const blueprints = ref<any[]>([]);
  const availableStudentsPool = ref<any[]>([]);
  const coachingOperators = ref<any[]>([]);
  const classLogs = ref<any[]>([]);
  const statistics = ref({
    inProgressCount: 0,
    draftCount: 0,
    totalEnrolledStudents: 0
  });
  const refundRules = ref<any[]>([]);
  const loadingRules = ref(false);
  const adminWalletLogs = ref<any[]>([]);
  const logTotal = ref(0); // Tổng số bản ghi để phân trang
  const loadingLogs = ref(false);
  const poolStudents = ref<any[]>([]);
  const loadingPoolStudents = ref(false);
  // ==========================================
  // 2. ACTIONS: BỂ CHỜ & LỚP HỌC (HEATMAP & CLASSES)
  // ==========================================
  const fetchHeatmap = async () => {
    loadingHeatmap.value = true;
    try {
      const [deepDiveRes, kickoffRes] = await Promise.all([
        AdminService.getPoolHeatmap(), 
        AdminService.getScheduleHeatmap(selectedKickoffPathwayId.value || undefined)
      ]);
      if (deepDiveRes.code === 1000) heatmapData.value = deepDiveRes.result || [];
      if (kickoffRes.code === 1000) kickoffHeatmapData.value = kickoffRes.result || [];
    } catch (e) {
      ElMessage.error('Lỗi tải Heatmap');
    } finally {
      loadingHeatmap.value = false;
    }
  };

  const openNewClass = async (payload: any) => {
    try {
      const res = await AdminService.openClass(payload);
      if (res.code === 1000) {
        ElMessage.success('Đã khởi tạo lớp học thực tế thành công!');
        await fetchHeatmap();
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi mở lớp');
    }
    return false;
  };

  const approveDraftClass = async (classId: number, payload: { coachId: number, timeSlot: string }) => {
    try {
      const res = await AdminService.approveDraftClass(classId, payload);
      if (res.code === 1000) {
        ElMessage.success('Duyệt Lớp Đề xuất thành công!');
        await fetchHeatmap();
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi duyệt lớp');
    }
    return false;
  };

  // THÊM: Action lấy danh sách Lớp Nháp
  const fetchDraftClasses = async () => {
    try {
      const res = await AdminService.getDraftClasses();
      if (res.code === 1000) draftClasses.value = res.result || [];
    } catch (e) {
      ElMessage.error('Không thể tải danh sách lớp đề xuất.');
    }
  };

  // THÊM: Action lấy danh sách Giảng viên
  const fetchAvailableCoaches = async () => {
    try {
      const res = await AdminService.getAvailableCoaches();
      if (res.code === 1000) availableCoaches.value = res.result || [];
    } catch (e) {
      console.error('Lỗi tải danh sách giảng viên:', e);
    }
  };

  const fetchStudentsInClass = async (classId: number) => {
    loadingStudents.value = true;
    draftStudents.value = [];
    try {
      const res = await AdminService.getStudentsInClass(classId);
      if (res.code === 1000) {
        draftStudents.value = res.result || [];
        return draftStudents.value;
      }
    } catch (e) {
      ElMessage.error('Không thể lấy danh sách học viên của lớp này.');
    } finally {
      loadingStudents.value = false;
    }
    return [];
  };

  // ==========================================
  // 3. ACTIONS: GÓI LỘ TRÌNH (PATHWAYS)
  // ==========================================
  const fetchPathways = async () => {
    loadingPathways.value = true;
    try {
      const res = await AdminService.getAllPathways();
      if (res.code === 1000) pathways.value = res.result || [];
    } catch (e) {
      ElMessage.error('Lỗi tải danh sách Gói Lộ Trình');
    } finally {
      loadingPathways.value = false;
    }
  };

  // ==========================================
  // 4. ACTIONS: TÀI CHÍNH (FINANCE)
  // ==========================================
  const fetchWithdrawals = async (status?: string) => {
    loadingFinance.value = true;
    try {
      const res = await AdminService.getWithdrawals(status);
      if (res.code === 1000) withdrawals.value = res.result || [];
    } catch (e) {
      ElMessage.error('Lỗi tải danh sách rút tiền');
    } finally {
      loadingFinance.value = false;
    }
  };

  const fetchSurveys = async () => {
    loadingSurveys.value = true;
    try {
      const res = await AdminService.getAllSurveys();
      if (res.code === 1000) surveys.value = res.result || [];
    } catch (e) {
      ElMessage.error('Lỗi tải danh sách khảo sát');
    } finally {
      loadingSurveys.value = false;
    }
  };

  const createSurvey = async (payload: any) => {
    try {
      const res = await AdminService.createFullSurvey(payload);
      if (res.code === 1000) {
        ElMessage.success('Tạo bài khảo sát thành công!');
        await fetchSurveys(); // Load lại danh sách
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi tạo khảo sát');
    }
    return false;
  };

  const deleteSurvey = async (id: number) => {
    try {
      const res = await AdminService.deleteSurvey(id);
      if (res.code === 1000) {
        ElMessage.success('Đã xóa bài khảo sát');
        await fetchSurveys();
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi xóa khảo sát');
    }
    return false;
  };

  const updateSurvey = async (id: number, payload: any) => {
    try {
      const res = await AdminService.updateFullSurvey(id, payload);
      if (res.code === 1000) {
        ElMessage.success('Cập nhật bài khảo sát thành công!');
        await fetchSurveys(); // Load lại danh sách
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi cập nhật khảo sát');
    }
    return false;
  };

  const fetchCoachingClasses = async (statusFilter?: string) => {
    loadingClasses.value = true;
    try {
      const params = statusFilter ? { status: statusFilter } : {};
      const res = await AdminService.getCoachingClasses(params);
      console.log(res)
      if (res.code === 1000) coachingClasses.value = res.result || [];
    } catch (e) {
      ElMessage.error('Lỗi tải danh sách Lớp học');
    } finally {
      loadingClasses.value = false;
    }
  };

  const createManualClass = async (payload: any) => {
    try {
      const res = await AdminService.createManualClass(payload);
      if (res.code === 1000) {
        ElMessage.success('Khởi tạo Lớp học thủ công thành công!');
        await fetchCoachingClasses();
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi mở lớp');
    }
    return false;
  };

  const updateClass = async (classId: number, payload: any) => {
    try {
      const res = await AdminService.updateCoachingClass(classId, payload);
      if (res.code === 1000) {
        ElMessage.success('Cập nhật Lớp học thành công!');
        await fetchCoachingClasses();
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi cập nhật lớp');
    }
    return false;
  };

  const cancelClass = async (classId: number) => {
    try {
      const res = await AdminService.cancelCoachingClass(classId);
      if (res.code === 1000) {
        ElMessage.success('Đã hủy lớp và hoàn trả học viên về Bể chờ.');
        await fetchCoachingClasses();
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi hủy lớp');
    }
    return false;
  };

  const fetchBlueprints = async () => {
    try {
      const res = await AdminService.getAllBlueprints();
      if (res.code === 1000) blueprints.value = res.result || [];
    } catch (e) {
      console.error('Lỗi tải Blueprints', e);
    }
  };

  const removeStudentFromClass = async (classId : number, studentId : number) =>{
    try{
      const res = await AdminService.removeStudentFromClass(classId, studentId);
      if(res.code === 1000){
        ElMessage.success('Đã đưa học sinh ra khỏi lớp');
        return true;
      }
    }catch(e){
      console.log("Lỗi xóa học sinh", e);
    }
    return false;
  };
  const fetchAvailableStudentsForClass = async (classId: number) => {
    try {
      const res = await AdminService.getAvailableStudentsForClass(classId);
      if (res.code === 1000) availableStudentsPool.value = res.result || [];
    } catch (e) {
      ElMessage.error('Không thể lấy danh sách học viên chờ.');
    }
  };

  const addStudentToClass = async (classId: number, studentId: number) => {
    try {
      const res = await AdminService.addStudentToClass(classId, studentId);
      if (res.code === 1000) {
        ElMessage.success('Đã thêm học viên vào lớp!');
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi thêm học viên');
    }
    return false;
  };

  const searchOperators = async (keyword: string) => {
    try {
      const res = await AdminService.searchCoachingOperators(keyword);
      if (res.code === 1000) coachingOperators.value = res.result || [];
    } catch (e) {
      console.error("Lỗi tìm CSKH", e);
    }
  };

  const fetchClassLogs = async (classId: number) => {
    loadingLogs.value = true;
    try {
      const res = await AdminService.getClassLogs(classId);
      if (res.code === 1000) classLogs.value = res.result || [];
    } catch (e) {
      console.error("Lỗi tải Log", e);
    } finally {
      loadingLogs.value = false;
    }
  };
  const fetchClassStatistics = async () => {
    try {
      const res = await AdminService.getClassStatistics();
      if (res.code === 1000) statistics.value = res.result || {};
    } catch (e) {
      console.error("Lỗi lấy thống kê", e);
    }
  };
  // --- ACTIONS CHO BLUEPRINT ---
  const updateBlueprint = async (id: number, payload: any) => {
    try {
      const res = await AdminService.updateBlueprint(id, payload);
      if (res.code === 1000) {
        ElMessage.success('Cập nhật Giáo trình thành công!');
        await fetchBlueprints();
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi cập nhật Giáo trình');
    }
    return false;
  };

  const toggleBlueprintStatus = async (id: number) => {
    try {
      const res = await AdminService.toggleBlueprintStatus(id);
      if (res.code === 1000) {
        ElMessage.success(res.result ? 'Đã mở khóa Giáo trình' : 'Đã đóng băng Giáo trình');
        await fetchBlueprints();
        return true;
      }
    } catch (e: any) {
      ElMessage.error('Lỗi đổi trạng thái Giáo trình');
    }
    return false;
  };

  // --- ACTIONS CHO PATHWAY ---
  const updatePathway = async (id: number, payload: any) => {
    try {
      const res = await AdminService.updatePathway(id, payload);
      if (res.code === 1000) {
        ElMessage.success('Cập nhật Gói lộ trình thành công!');
        await fetchPathways();
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi cập nhật Gói');
    }
    return false;
  };

  const togglePathwayStatus = async (id: number) => {
    try {
      const res = await AdminService.togglePathwayStatus(id);
      if (res.code === 1000) {
        ElMessage.success(res.result ? 'Đã mở bán lại Gói lộ trình' : 'Đã ngừng kinh doanh Gói này');
        await fetchPathways();
        return true;
      }
    } catch (e: any) {
      ElMessage.error('Lỗi đổi trạng thái Gói');
    }
    return false;
  };

  const fetchRefundRules = async () => {
    loadingRules.value = true;
    try {
      const res = await AdminService.getRefundRules();
      if (res.code === 1000) refundRules.value = res.result || [];
    } catch (e) {
      ElMessage.error('Lỗi tải danh sách luật hoàn tiền');
    } finally {
      loadingRules.value = false;
    }
  };

  const updateRefundRule = async (id: number, payload: any) => {
    try {
      const res = await AdminService.updateRefundRule(id, payload);
      if (res.code === 1000) {
        ElMessage.success('Đã cập nhật phần trăm phí!');
        await fetchRefundRules();
        return true;
      }
    } catch (e: any) {
      ElMessage.error('Lỗi cập nhật luật');
    }
    return false;
  };

  const toggleRefundRuleStatus = async (id: number) => {
    try {
      const res = await AdminService.toggleRefundRuleStatus(id);
      if (res.code === 1000) {
        ElMessage.success('Đã đổi trạng thái luật');
        await fetchRefundRules();
        return true;
      }
    } catch (e: any) {
      ElMessage.error('Lỗi đổi trạng thái');
    }
    return false;
  };

  const fetchUserWalletHistory = async (userId : number) =>{
    try {
        // Gọi đến API Admin Wallet mới tạo
        const res = await AdminService.fetchUserWalletHistory(userId);
        if (res.code === 1000) {
          return res.result; // Trả về { currentBalance, transactions }
        }
      } catch (error) {
        console.error("Lỗi soi ví:", error);
        return null;
      }
  };

  const exportWithdrawalExcel = async (start: string, end: string) => {
    try {
      const response: any = await AdminService.exportWithdrawals(start, end);
      
      // 1. Tạo một Blob từ dữ liệu trả về
      const blob = new Blob([response], { 
        type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
      });

      // 2. Tạo đường dẫn URL ảo cho Blob
      const url = window.URL.createObjectURL(blob);
      
      // 3. Tạo thẻ <a> ẩn để kích hoạt download
      const link = document.createElement('a');
      link.href = url;
      
      // Đặt tên file kèm ngày tháng cho chuyên nghiệp
      const fileName = `DoiSoat_RutTien_${new Date().toISOString().slice(0,10)}.xlsx`;
      link.setAttribute('download', fileName);
      
      // 4. Kích hoạt click và dọn dẹp
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
      
      ElMessage.success('Tải file đối soát thành công!');
      return true;
    } catch (e) {
      console.error("Lỗi xuất Excel:", e);
      ElMessage.error('Không thể xuất file Excel lúc này.');
      return false;
    }
  };

  // Action mới
  const fetchAdminWalletLogs = async (params: any) => {
    loadingLogs.value = true;
    try {
      const res = await AdminService.getAdminWalletLogs(params);
      if (res.code === 1000) {
        // Spring Boot Page trả về dữ liệu trong 'content'
        adminWalletLogs.value = res.result.content || [];
        logTotal.value = res.result.totalElements || 0;
      }
    } catch (e) {
      console.error("Lỗi tải Audit Logs", e);
    } finally {
      loadingLogs.value = false;
    }
  };

  const handleWithdrawal = async (id: number, action: 'approve' | 'manager-approve' | 'reject', payload: any) => {
    try {
      let res;
      // 🔥 Bẻ lái API tùy theo luồng
      if (action === 'approve') {
         res = await AdminService.approveWithdrawal(id, payload);
      } else if (action === 'manager-approve') {
         res = await AdminService.approveByManager(id, payload);
      } else {
         res = await AdminService.rejectWithdrawal(id, payload);
      }
        
      if (res.code === 1000) {
        ElMessage.success(`Đã xử lý thành công.`);
        // Tự động load lại bảng đúng Tab hiện tại để trải nghiệm mượt hơn
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi xử lý giao dịch');
    }
    return false;
  };

  // Lấy học sinh theo Tag (Deep-dive Pool)
  const fetchStudentsByCell = async (tagKey: string, pathwayName: string, sessionIndex: number) => {
    loadingPoolStudents.value = true;
    try {
      const res = await AdminService.getStudentsInHeatmapCell(tagKey, pathwayName, sessionIndex);
      if (res.code === 1000) poolStudents.value = res.result || [];
    } catch (e) {
      ElMessage.error('Lỗi tải danh sách học viên trong ô này.');
    } finally {
      loadingPoolStudents.value = false;
    }
  };
  // Lấy học sinh theo Lịch (Kickoff Pool)
  const fetchStudentsBySchedule = async (dayOfWeek: string, timeSlot: string) => {
    loadingPoolStudents.value = true;
    try {
      const res = await AdminService.getStudentsBySchedule(dayOfWeek, timeSlot);
      if (res.code === 1000) poolStudents.value = res.result || [];
    } catch (e) {
      ElMessage.error('Lỗi tải danh sách học viên theo lịch.');
    } finally {
      loadingPoolStudents.value = false;
    }
  };

  // Hàm Kéo Thả
  // Hàm Kéo Thả
  const moveStudentToClass = async (payload: { userId: number, fromPoolId?: number, toClassId: number, note: string }) => {
    try {
      const res = await AdminService.moveStudent(payload);
      return res.code === 1000;
    } catch (error) {
      console.error('Lỗi kéo thả học viên', error);
      // 🔥 FIX TẠI ĐÂY: Ném lỗi ra ngoài để Component (PoolActionModals) bắt được
      throw error; 
    }
  };

  const removeStudentFromDraftPool = async (studentId: number, classId: number) => {
    try {
      const res = await AdminService.returnStudentToPool(studentId, classId);
      return res.code === 1000;
    } catch (error) {
      console.error('Lỗi khi trả học viên về bể chờ', error);
      return false;
    }
  };

  // Thêm Action này:
  const removeDraftClass = async (classId: number) => {
    try {
      const res = await AdminService.deleteDraftClass(classId);
      if (res.code === 1000) {
        ElMessage.success('Đã dọn dẹp lớp nháp thành công!');
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi khi xóa lớp nháp');
    }
    return false;
  };

  const createEmptyDraft = async (payload: any) => {
    try {
      const res = await AdminService.createEmptyDraftClass(payload);
      if (res.code === 1000) {
        ElMessage.success('Đã tạo khung lớp nháp thành công!');
        await fetchDraftClasses(); // Tải lại danh sách cột phải
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi tạo lớp nháp trống');
    }
    return false;
  };

  // Hàm mới gọi Smart Booking
  const suggestCoach = async (startTime: string, durationMinutes: number) => {
    try {
      const res = await AdminService.suggestCoachForDraft(startTime, durationMinutes);
      if (res.code === 1000 && res.result) {
        ElMessage.success(`Smart Booking: Đề xuất ${res.result.fullName}`);
        return res.result.id; // Trả về ID của giảng viên tốt nhất
      } else {
        ElMessage.warning(res.message || 'Không có giảng viên phù hợp');
        return null;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi hệ thống Smart Booking');
      return null;
    }
  };

  // Nhớ thêm "createEmptyDraft" vào return { ... } ở cuối file

  return {
    // Heatmap & Class
    heatmapData, loadingHeatmap, fetchHeatmap, openNewClass, approveDraftClass,
    // Draft Classes & Coaches (Mới thêm)
    draftClasses, availableCoaches, fetchDraftClasses, fetchAvailableCoaches,
    draftStudents, loadingStudents, fetchStudentsInClass,
    // Pathway
    pathways, loadingPathways, fetchPathways,
    surveys, loadingSurveys, fetchSurveys, createSurvey, updateSurvey, deleteSurvey, fetchBlueprints, blueprints,
    coachingClasses, loadingClasses,
    fetchCoachingClasses, createManualClass, updateClass, cancelClass,removeStudentFromClass,
    coachingOperators, classLogs, loadingLogs, searchOperators, fetchClassLogs,
    updateBlueprint, toggleBlueprintStatus, updatePathway, togglePathwayStatus,
    refundRules, loadingRules, fetchRefundRules, updateRefundRule, toggleRefundRuleStatus,
    availableStudentsPool, fetchAvailableStudentsForClass, addStudentToClass, statistics, fetchClassStatistics,fetchUserWalletHistory,
    // Finance
    exportWithdrawalExcel, logTotal,
    withdrawals, loadingFinance, fetchWithdrawals, handleWithdrawal,adminWalletLogs, fetchAdminWalletLogs,poolStudents, loadingPoolStudents, fetchStudentsByCell,fetchStudentsBySchedule, moveStudentToClass, removeStudentFromDraftPool, removeDraftClass,
    createEmptyDraft, selectedKickoffPathwayId, kickoffHeatmapData, suggestCoach
  };
});
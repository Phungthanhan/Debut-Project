import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus'; // Thêm ElMessageBox
import OperatingService, {
  type MyScheduleResponse,
  type ScheduleDetailResponse,
  type PublishRecapRequest,
  type IncidentResponse,
  type ParticipantResponse,
  type RecapResponse,
  type ScheduleType,
  type AttendanceRequestItem,
  type IncidentRequest,
  type SaveRecapRequest
} from '../services/operating.service';
import dayjs from 'dayjs';

export const useOperatingStore = defineStore('operating', () => {
  // ==========================================
  // STATE
  // ==========================================
  
  const acceptedSchedules = ref<MyScheduleResponse[]>([]);
  const pendingSchedules = ref<MyScheduleResponse[]>([]);
  const incidents = ref<IncidentResponse[]>([]);
  
  const filters = ref({
    fromDate: dayjs().format('YYYY-MM-DD'),
    toDate: dayjs().format('YYYY-MM-DD'),
    keyword: ''
  });
  
  const currentSchedule = ref<ScheduleDetailResponse | null>(null);
  const participants = ref<ParticipantResponse[]>([]);
  const currentRecap = ref<RecapResponse | null>(null);

  const loading = ref(false);      
  const processing = ref(false);   

  // ==========================================
  // ACTIONS - DASHBOARD
  // ==========================================

  const fetchSchedules = async () => {
    loading.value = true;
    try {
      const params = {
        from_date: filters.value.fromDate,
        to_date: filters.value.toDate,
        keyword: filters.value.keyword
      };

      const [resAccepted, resPending] = await Promise.all([
        OperatingService.getMySchedules({ 
          status: 'ACCEPTED', 
          ...params 
        }),
        OperatingService.getMySchedules({ 
          status: 'PENDING', 
          ...params 
        })
      ]);

      if (resAccepted.code === 1000) acceptedSchedules.value = resAccepted.result || [];
      if (resPending.code === 1000) pendingSchedules.value = resPending.result || [];
    } catch (error) {
      console.error('Lỗi tải lịch trực:', error);
      ElMessage.error('Không thể tải dữ liệu lịch trực.');
    } finally {
      loading.value = false;
    }
  };

  const setFilters = async (newFilters: { fromDate: string; toDate: string; keyword: string }) => {
    filters.value = newFilters;
    await fetchSchedules(); 
  };

  // [UPDATE] Handshake (Nhận/Từ chối lớp) - Hỗ trợ Coaching Session
  const confirmSchedule = async (schedule: MyScheduleResponse, status: 'ACCEPTED' | 'REJECTED', reason?: string) => {
    loading.value = true;
    try {
      // ---------------------------------------------------------
      // CASE 1: COACHING SESSION (GÓI TO)
      // ---------------------------------------------------------
      if (schedule.type === 'COACHING_SESSION') {
        
        // A. NẾU CHẤP NHẬN (ACCEPT)
        if (status === 'ACCEPTED') {
          const res = await OperatingService.acceptCoachingSession(schedule.id);
          
          if (res.code === 1000) {
            const warnings = res.result?.warnings || [];
            
            // Nếu có cảnh báo trùng lịch -> Hiện Popup thông báo
            if (warnings.length > 0) {
              const warningHtml = warnings.map(w => 
                `<li><b>${w.startTime}</b>: Trùng với ${w.conflictWith}</li>`
              ).join('');

              await ElMessageBox.alert(
                `<div style="text-align: left">
                  <p class="text-orange-500 font-bold mb-2">Đã nhận lớp thành công, nhưng có trùng lịch:</p>
                  <ul class="list-disc pl-5 text-sm">${warningHtml}</ul>
                  <p class="mt-2 text-gray-500 italic">Vui lòng sắp xếp người trực thay thế cho các buổi này.</p>
                </div>`,
                'Cảnh báo trùng lịch',
                {
                  dangerouslyUseHTMLString: true,
                  confirmButtonText: 'Đã hiểu'
                }
              );
            } else {
              ElMessage.success('Đã nhận khóa Coaching thành công!');
            }
            // Load lại dữ liệu
            await fetchSchedules();
          }
        } 
        
        // B. NẾU TỪ CHỐI (REJECT) -> GỌI API MỚI
        else {
           const res = await OperatingService.rejectCoachingSession(schedule.id, reason || '');
           if (res.code === 1000) {
             ElMessage.success('Đã từ chối Session thành công.');
             await fetchSchedules();
           }
        }
      } 
      
      // ---------------------------------------------------------
      // CASE 2: CLASS & SLOT LẺ (LOGIC CŨ)
      // ---------------------------------------------------------
      else {
        const res = await OperatingService.updateOperatorStatus(schedule.id, schedule.type, { status, reason });
        if (res.code === 1000) {
          ElMessage.success(status === 'ACCEPTED' ? 'Đã nhận lớp thành công!' : 'Đã từ chối lớp.');
          await fetchSchedules();
        }
      }

    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Lỗi xử lý yêu cầu.');
    } finally {
      loading.value = false;
    }
  };

  // ==========================================
  // ACTIONS - CONSOLE
  // ==========================================
  // ... (Phần dưới giữ nguyên không đổi) ...
  const resetConsoleState = () => {
    currentSchedule.value = null;
    participants.value = [];
    currentRecap.value = null;
  };

  const fetchScheduleDetail = async (id: number, type: ScheduleType) => {
    loading.value = true;
    try {
      const res = await OperatingService.getScheduleDetail(id, type);
      if (res.code === 1000) {
        currentSchedule.value = res.result;
      }
    } catch (error) {
      console.error(error);
      ElMessage.error('Không thể tải thông tin lớp học.');
    } finally {
      loading.value = false;
    }
  };

  const fetchParticipants = async (id: number, type: ScheduleType) => {
    try {
      const res = await OperatingService.getParticipants(id, type);
      if (res.code === 1000) {
        participants.value = res.result || [];
      }
    } catch (error) {
      console.error(error);
    }
  };

  const saveAttendance = async (id: number, type: ScheduleType) => {
    processing.value = true;
    try {
      const payload: AttendanceRequestItem[] = participants.value.map(p => ({
        student_id: p.student_id,
        is_checked_in: p.is_checked_in,
        note: p.note
      }));

      const res = await OperatingService.submitAttendance(id, type, payload);
      if (res.code === 1000) {
        ElMessage.success('Đã lưu điểm danh thành công.');
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Lỗi lưu điểm danh.');
    } finally {
      processing.value = false;
    }
  };

  const updateMeetingLink = async (id: number, type: ScheduleType, newLink: string) => {
    processing.value = true;
    try {
      const res = await OperatingService.updateMeetingLink(id, type, { link: newLink });
      if (res.code === 1000) {
        ElMessage.success('Cập nhật link phòng học thành công.');
        if (currentSchedule.value) {
          currentSchedule.value.meeting_link = newLink;
        }
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Lỗi cập nhật link.');
    } finally {
      processing.value = false;
    }
  };

  const logIncident = async (id: number, type: ScheduleType, data: IncidentRequest) => {
    processing.value = true;
    try {
      const res = await OperatingService.reportIncident(id, type, data);
      if (res.code === 1000) {
        ElMessage.success('Đã ghi nhận sự cố.');
        await fetchIncidents(id, type);
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Lỗi báo cáo sự cố.');
    } finally {
      processing.value = false;
    }
  };

  const fetchRecap = async (id: number, type: ScheduleType) => {
    try {
      const res = await OperatingService.getRecap(id, type);
      if (res.code === 1000) {
        currentRecap.value = res.result;
      }
    } catch (error) {
      console.error(error);
    }
  };

  const saveRecordingLink = async (id: number, type: ScheduleType, url: string) => {
    if (!url) return;
    processing.value = true;
    try {
      const res = await OperatingService.updateRecordingUrl(id, type, { recording_url: url });
      if (res.code === 1000) {
        ElMessage.success('Đã lưu link video record.');
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Lỗi lưu link record.');
    } finally {
      processing.value = false;
    }
  };

  const saveDraftRecap = async (id: number, type: ScheduleType, data: SaveRecapRequest) => {
    processing.value = true;
    try {
      const res = await OperatingService.saveRecapDraft(id, type, data);
      if (res.code === 1000) {
        ElMessage.success('Đã lưu nháp nội dung.');
        await fetchRecap(id, type); 
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Lỗi lưu nháp.');
    } finally {
      processing.value = false;
    }
  };

  const publishRecap = async (id: number, type: ScheduleType, payload: PublishRecapRequest) => {
  processing.value = true;
  try {
    // Truyền nguyên cục payload vào service
    const res = await OperatingService.publishRecap(id, type, payload);
    
    if (res.code === 1000) {
      ElMessage.success(res.result?.message || 'Đã gửi email tổng kết thành công!');
      if (currentRecap.value) {
        currentRecap.value.status = 'SENT';
      }
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || 'Lỗi gửi email.');
  } finally {
    processing.value = false;
  }
};

  const fetchIncidents = async (id: number, type: ScheduleType) => {
    try {
      const res = await OperatingService.getIncidents(id, type);
      if (res.code === 1000) {
        incidents.value = res.result || [];
      }
    } catch (error) {
      console.error(error);
    }
  };

  return {
    acceptedSchedules,
    pendingSchedules,
    filters,
    currentSchedule,
    participants,
    currentRecap,
    loading,
    processing,
    incidents,
    fetchIncidents,

    fetchSchedules,
    setFilters,
    confirmSchedule,

    resetConsoleState,
    fetchScheduleDetail,
    fetchParticipants,
    saveAttendance,
    updateMeetingLink,
    logIncident,
    fetchRecap,
    saveRecordingLink,
    saveDraftRecap,
    publishRecap
  };
});
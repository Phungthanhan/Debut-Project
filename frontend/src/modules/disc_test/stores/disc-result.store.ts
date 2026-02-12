import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage, ElNotification } from 'element-plus';
import DiscClientService, { type DiscResultDetail } from '../services/disc.service';

export const useDiscResultStore = defineStore('disc-result', () => {
  const result = ref<DiscResultDetail | null>(null);
  const accessLevel = ref<'basic' | 'full'>('basic');
  const loading = ref(false);
  const downloading = ref(false); // Loading khi tải PDF

  // --- ACTIONS ---

  // 1. Load dữ liệu trang kết quả
  const loadResult = async (id: number) => {
    loading.value = true;
    try {
      // Gọi song song 2 API: Lấy Data & Check Quyền
      const [resData, resEntitlement] = await Promise.all([
        DiscClientService.getResultDetail(id),
        DiscClientService.checkEntitlement(id)
      ]);

      if (resData.code === 1000) {
        console.log(resData.result)
        const rawData = resData.result;

        // 1. MAP DỮ LIỆU BIỂU ĐỒ (Mapping 3 đường Graph)
        // Lưu ý: Dùng Optional Chaining (?.) để tránh lỗi nếu dữ liệu null
        const mappedChartScores = {
        // Graph 1: Most
        graph1_D: rawData.chart_data?.graph1_D || 0,
        graph1_I: rawData.chart_data?.graph1_I || 0,
        graph1_S: rawData.chart_data?.graph1_S || 0,
        graph1_C: rawData.chart_data?.graph1_C || 0,

        // Graph 2: Least
        graph2_D: rawData.chart_data?.graph2_D || 0,
        graph2_I: rawData.chart_data?.graph2_I || 0,
        graph2_S: rawData.chart_data?.graph2_S || 0,
        graph2_C: rawData.chart_data?.graph2_C || 0,

        // Graph 3: Diff
        graph3_D: rawData.chart_data?.graph3_D || 0,
        graph3_I: rawData.chart_data?.graph3_I || 0,
        graph3_S: rawData.chart_data?.graph3_S || 0,
        graph3_C: rawData.chart_data?.graph3_C || 0,
    };

        // 2. MAP DỮ LIỆU LIST ĐIỂM SỐ
        // Thường thì điểm số hiển thị ở list là điểm DIFF (Graph 3)
        // Tuy nhiên trong JSON bạn gửi Diff toàn là 0 (do Most - Least = 0)
        // Code dưới đây sẽ lấy điểm Diff để hiển thị
        // const flatScores = {
        //   D: rawData.scores?.diff?.D || 0,
        //   I: rawData.scores?.diff?.I || 0,
        //   S: rawData.scores?.diff?.S || 0,
        //   C: rawData.scores?.diff?.C || 0,
        // };

        // 3. Gán vào State
        result.value = {
          ...rawData,
          dominant_type: rawData.dominant_type, // Backend đã trả về "CDI", dùng luôn
          
          chartScores: mappedChartScores, // Dữ liệu cho <DiscChart>
          scores: rawData.scores       // Dữ liệu cho List điểm số (ép kiểu để UI không báo lỗi)
        };
      }
      
      if (resEntitlement.code === 1000) {
        accessLevel.value = resEntitlement.result.access_level;
        console.log("hello")
        console.log(resEntitlement.result);
      }
    } catch (error) {
      ElMessage.error('Không thể tải kết quả.');
    } finally {
      loading.value = false;
    }
  };

  // 2. Tải PDF
  const downloadPdf = async (id: number) => {
    downloading.value = true;
    try {
      // Gọi service (Service này đã thêm ?t=... như Bước 1)
      const response = await DiscClientService.downloadReport(id);
      
      const url = window.URL.createObjectURL(new Blob([response as any]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `DISC_Result_${id}.pdf`); // Tên file tải về
      document.body.appendChild(link);
      link.click();
      link.remove();
      
      // Dọn dẹp URL object để tránh rò rỉ bộ nhớ
      window.URL.revokeObjectURL(url);
      
    } catch (error) {
      ElMessage.error('Lỗi khi tải file PDF.');
    } finally {
      downloading.value = false;
    }
};

  // 3. Gửi Email
  const sendEmail = async (id: number) => {
    try {
      const res = await DiscClientService.sendReportEmail(id);
      if (res.code === 1000) {
        ElNotification.success({
          title: 'Đã gửi email',
          message: 'Vui lòng kiểm tra hộp thư của bạn (cả mục Spam).'
        });
      }
    } catch (error) {
      ElMessage.error('Không thể gửi email lúc này.');
    }
  };

const processPayment = async (id: number) => {
    try {
        const res = await DiscClientService.createMockPurchase(id);
        return res.code === 1000;
    } catch (e) {
        ElMessage.error('Không thể tạo đơn hàng.');
        return false;
    }
};

  // 5. [NEW] Check trạng thái (Dùng cho Polling bên UI)
const checkPaymentStatus = async (id: number) => {
    try {
        const res = await DiscClientService.checkPaymentStatus(id);
        // API trả về: { status: 'paid' | 'pending', isPaid: true/false }
        return res.result?.status === 'paid' || res.result?.status === 'SUCCESS'; 
    } catch (e) {
        return false;
    }
};

  return {
    result,
    accessLevel,
    loading,
    downloading,
    checkPaymentStatus,
    loadResult,
    downloadPdf,
    sendEmail,
    processPayment
  };
});
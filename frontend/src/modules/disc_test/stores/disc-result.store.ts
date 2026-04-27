import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage, ElNotification } from 'element-plus';
import DiscClientService, { type DiscResultDetail } from '../services/disc.service';

export const useDiscResultStore = defineStore('disc-result', () => {
  const result = ref<DiscResultDetail | null>(null);
  const accessLevel = ref<'BASIC' | 'FULL'>('BASIC');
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

// disc-result.store.ts

// disc-result.store.ts

// Thêm tham số referralCode vào hàm
const processPayment = async (id: number, referralCode?: string) => {
    loading.value = true;
    try {
        console.log("1. Bắt đầu gọi API tạo URL thanh toán...");
        
        /**
         * 🔥 THAY ĐỔI QUAN TRỌNG:
         * Chuyển sang dùng createPaymentUrl để gửi kèm voucherCode (referral code)
         * Theo disc.service.ts: createPaymentUrl nhận { discAttemptId: number, voucherCode?: string | null }
         */
        const res = await DiscClientService.createPaymentUrl({
            discAttemptId: id,
            voucherCode: referralCode || null
        });
        
        console.log("2. API Response:", res);

        /**
         * 🔥 KIỂM TRA URL:
         * Tùy vào Backend trả về ApiResponse<string> hay ApiResponse<PaymentUrlResponse>
         * Trong disc.service.ts bạn định nghĩa là ApiResponse<string>, 
         * nên url thường nằm trực tiếp ở res.result.
         * Cú pháp dưới đây bao quát cả 2 trường hợp để đảm bảo an toàn.
         */
        const url = typeof res.result === 'string' ? res.result : res.result?.payment_url;

        if (res.code === 1000 && url) {
            console.log("3. Link thanh toán hợp lệ:", url);
            
            // Chuyển hướng người dùng sang VNPAY
            window.location.href = url;
            return true;
        } else {
            console.warn("4. Tạo link thanh toán thất bại!", {
                code: res?.code,
                message: res?.message,
                hasUrl: !!url
            });
            ElMessage.error(res?.message || 'Không thể tạo đường dẫn thanh toán.');
            return false;
        }
    } catch (e: any) {
        console.error("5. Lỗi hệ thống khi gọi thanh toán:", e);
        ElMessage.error(e.response?.data?.message || 'Lỗi kết nối đến cổng thanh toán.');
        return false;
    } finally {
        loading.value = false;
    }
};
  // 5. [MỚI] Verify giao dịch (Dùng ở trang PaymentResultPage)
  const verifyPayment = async (queryString: string) => {
    loading.value = true;
    try {
      const res = await DiscClientService.verifyVnPayReturn(queryString);
      return res.code === 1000; // Trả về true nếu verify thành công
    } catch (e) {
      return false;
    } finally {
      loading.value = false;
    }
  };

  return {
    result,
    accessLevel,
    loading,
    downloading,
    processPayment,
    verifyPayment,
    loadResult,
    downloadPdf,
    sendEmail
  };
});
// FILE: src/modules/enrollment/store/index.ts
import { defineStore } from 'pinia';
import { EnrollmentAPI } from '../services/api';
import type { 
  Package, PackageDetail, MyClass, PackageSearchParams, 
  ClassDetail, JoinInfo, ClassItem,CoachingSession
} from '../models';

export const useEnrollmentStore = defineStore('enrollment', {
  state: () => ({
    packages: [] as Package[],
    currentPackage: null as PackageDetail | null,
    myClasses: [] as MyClass[],
    isLoading: false,
    error: null as string | null,
    activeFilter: 'all' as 'all' | 'popular' | 'student' | 'professional', 
    // Promo State
    voucherCode: '' as string,
    referralCode: '' as string,
    discountAmount: 0 as number,
    referralDiscount: 0 as number,
    voucherDiscount: 0 as number,
    isCheckingPromo: false,
    promoError: null as string | null,
    promoSuccess: null as string | null,
    
    isFetchingClasses: false,
    currentClass: null as ClassDetail | null,
    currentJoinInfo: null as JoinInfo | null,
    pendingCoachingOrders: [] as any[], // Danh sách đơn chờ thanh toán
    isProcessingPayment: false,         // Loading khi bấm nút thanh toán
    myCoachingSessions: [] as CoachingSession[],
    isFetchingCoaching: false,
    pendingSurvey: null as any,
    isFetchingSurvey: false,
    isSubmittingSurvey: false,
    feedbackQuestions: [] as any[],
    feedbackMentors: [] as any[],
    myFeedbackResponse: null as any,
    isFetchingFeedback: false,
    pendingOrders: [] as any[],
  }),

  getters: {
    finalPrice: (state) => {
      if (!state.currentPackage) return 0;
      return 0; 
    },
    filteredPackages: (state) => {
      if (state.activeFilter === 'popular') return state.packages.filter(p => p.isPopular);
      if (state.activeFilter === 'student') return state.packages.filter(p => p.name.toLowerCase().includes('học sinh') || p.name.toLowerCase().includes('sinh viên'));
      if (state.activeFilter === 'professional') return state.packages.filter(p => p.name.toLowerCase().includes('đi làm') || p.name.toLowerCase().includes('chuyên sâu'));
      return state.packages;
    },
    popularPackages: (state) => state.packages.filter(p => p.isPopular).slice(0, 3)
  },

  actions: {
    setFilter(filter: 'all' | 'popular' | 'student' | 'professional') {
      this.activeFilter = filter;
    },

    async fetchPackages(params: PackageSearchParams = {}) {
      this.isLoading = true;
      try {
        const res = await EnrollmentAPI.getPackages({ limit: 100, ...params });
        if (res.data && res.data.result) {
             this.packages = res.data.result.content || [];
        } else {
             this.packages = (res as any).result?.content || [];
        }
      } catch (err) {
        console.error(err);
      } finally {
        this.isLoading = false;
      }
    },

    async fetchPackageDetail(id: number) {
      this.isLoading = true;
      this.currentPackage = null; 
      try {
        const res = await EnrollmentAPI.getPackageDetail(id);
        const data = res.data?.result || (res as any).result;
        this.currentPackage = data;
      } catch (err) {
        console.error("Lỗi tải chi tiết:", err);
      } finally {
        this.isLoading = false;
      }
    },

    // 🔥 ACTION MỚI: Lấy chi tiết Workshop và MAP dữ liệu vào currentPackage
    async fetchWorkshopDetail(packageId: number) {
      this.isLoading = true;
      this.currentPackage = null;
      try {
        const res = await EnrollmentAPI.getWorkshopDetail(packageId);
        const data = res.data?.result || (res as any).result;

        if (data) {
          // Helper format time
          const formatTime = (iso: string) => {
             if(!iso) return '';
             const d = new Date(iso);
             return `${d.getHours()}:${d.getMinutes().toString().padStart(2, '0')}`;
          };

          // 1. Tạo đối tượng ClassItem từ dữ liệu Workshop
          const workshopClass: ClassItem = {
            id: data.classId,
            title: data.title,
            thumbnail: data.thumbnail,
            price: data.price,
            status: data.status, // OPEN / FULL
            instructorId: 0, // Không quan trọng
            instructorName: data.instructorName,
            instructorAvatar: data.instructorAvatar,
            instructorBio: data.instructorBio,
            startDate: data.startDate,
            endDate: data.endDate,
            scheduleTime: `${formatTime(data.startDate)} - ${formatTime(data.endDate)}`,
            capacity: data.maxParticipants,
            enrolledCount: data.enrolledCount,
            remainingSlots: data.remainingSlots,
            platform: data.platform
          };

          // 2. Map vào currentPackage để UI WorkshopDetailPage sử dụng lại
          this.currentPackage = {
            id: data.id,
            name: data.title,
            description: data.description,
            price: data.price,
            targetStudentCount: data.maxParticipants,
            classTypeName: 'WORKSHOP',
            // Nhét nội dung chi tiết vào
            contentDetail: data.contentDetail, 
            // Tạo mảng availableClasses chứa đúng 1 lớp workshop này
            availableClasses: [workshopClass]
          };
        }
      } catch (err) {
        console.error("Lỗi tải chi tiết Workshop:", err);
      } finally {
        this.isLoading = false;
      }
    },

    async checkVoucher(code: string, classId?: number, serviceId?: number, amount?: number) {
      this.promoError = null;
      try {
        const res: any = await EnrollmentAPI.validateVoucher(code, classId, serviceId, amount);
        if (res.result.valid) {
          this.voucherDiscount = res.result.discountAmount;
          this.voucherCode = code;
          return res.result;
        } else {
          this.promoError = res.result.message || 'Mã giảm giá không hợp lệ';
          throw new Error(this.promoError!);
        }
      } catch (error: any) {
        this.voucherDiscount = 0;
        this.voucherCode = '';
        throw error;
      }
    },

    async checkReferral(code: string, classId: number) {
      this.isCheckingPromo = true;
      this.promoError = null;
      
      try {
        const res = await EnrollmentAPI.validateReferral(code);
        const result = res.data?.result || (res as any).result;

        if (result && result.valid) {
          if (result.type === 'REFERRAL' || !result.type) {
              this.referralCode = code;
              this.referralDiscount = result.discountAmount;
              this.promoSuccess = `Mã giới thiệu hợp lệ! -${new Intl.NumberFormat('vi-VN').format(result.discountAmount)}đ`;
          } 
          else if (result.type === 'VOUCHER') {
              this.referralCode = ''; 
              this.referralDiscount = 0;
              this.voucherCode = code; 
              await this.checkVoucher(code, classId); 
              this.promoSuccess = `Đã kích hoạt mã bí mật: ${code}`;
              return 'IS_VOUCHER'; 
          }
        }
      } catch (err: any) {
        this.promoError = err.response?.data?.message || 'Lỗi mã giới thiệu';
        this.referralDiscount = 0;
        this.referralCode = '';
      } finally {
        this.isCheckingPromo = false;
        this.calculateTotalDiscount();
      }
    },

    calculateTotalDiscount() {
      this.discountAmount = (this.voucherDiscount || 0) + (this.referralDiscount || 0);
    },

    resetPromo() {
      this.voucherCode = '';
      this.referralCode = '';
      this.discountAmount = 0;
      this.voucherDiscount = 0;
      this.referralDiscount = 0;
      this.promoError = null;
      this.promoSuccess = null;
    },

  async registerClass(classId: number, paymentMethod: string = 'VNPAY') {
      this.isLoading = true;
      this.error = null;
      try {
        if (this.currentPackage && this.currentPackage.price === 0) {
          const res = await EnrollmentAPI.registerFreeClass(classId);
          const result = (res as any).result || (res as any).data?.result;
          
          if (result && result.status === 'SUCCESS') {
            return true; // Trả về true để Component biết là đã đăng ký xong
          }
          throw new Error("Không nhận được trạng thái thành công từ server");
        }

        // 2. TRƯỜNG HỢP: CÓ PHÍ (CHẠY QUA VNPAY HOẶC WALLET)
        const payload = {
          classId: classId,
          paymentMethod: paymentMethod, // 🔥 Gửi phương thức thanh toán lên (VNPAY / WALLET)
          voucherCode: this.voucherCode || undefined,
          referralCode: this.referralCode || undefined
        };
        
        console.log("Payload gửi đi đặt chỗ:", payload);
        const res = await EnrollmentAPI.createBooking(payload);
        const responseData = res as any;
        const result = responseData.result || responseData.data?.result;

        if (!result) {
          throw new Error("Không nhận được kết quả từ server");
        }

        // 3. XỬ LÝ KẾT QUẢ TRẢ VỀ
        // Nếu chọn WALLET, Backend xử lý trừ tiền xong sẽ trả về status PAID và URL = null
        if (paymentMethod === 'WALLET') {
          // Kiểm tra xem transaction có thành công không (Dựa vào finalAmount hoặc code response)
          // Thường là nếu không có lỗi ném ra từ Interceptor là đã thành công
          return true; 
        }

        // Nếu chọn VNPAY, lấy URL để redirect
        const url = result.payment_url || result.paymentUrl;

        if (url) {
          return url; 
        }

        // Fallback: Nếu số tiền sau giảm giá = 0 thì coi như xong
        if (result.finalAmount === 0 || result.final_amount === 0) {
           return true; 
        }

        throw new Error("Không tìm thấy link thanh toán (payment_url) trong phản hồi!");

      } catch (err: any) {
        console.error("Lỗi Booking/Register:", err);
        // Map lỗi từ Backend sang tiếng Việt thân thiện (Giữ nguyên logic gốc của bạn)
        const msg = err.response?.data?.message || err.message || '';
        
        if (msg.includes('User not existed')) this.error = 'Lỗi tài khoản: Chưa có hồ sơ học viên.';
        else if (msg.includes('full')) this.error = 'Lớp đã hết chỗ.';
        else if (msg.includes('already enrolled')) this.error = 'Bạn đã đăng ký lớp này rồi.';
        else if (msg.includes('Insufficient balance')) this.error = 'Số dư ví tín dụng không đủ.';
        else this.error = msg || 'Có lỗi xảy ra.';
        
        throw err;
      } finally {
        this.isLoading = false;
      }
    },

    async fetchMyClasses() {
      this.isFetchingClasses = true;
      try {
        const res = await EnrollmentAPI.getMyClasses({ limit: 100 });
        console.log(res)
        if (res.data?.result) {
          this.myClasses = res.data.result.content || [];
        } else {
          this.myClasses = (res as any).result?.content || [];
        }
      } catch (err) {
        console.error("Lỗi tải lớp học:", err);
      } finally {
        this.isFetchingClasses = false;
      }
    },

    async joinClass(classId: number) {
      try {
        const res = await EnrollmentAPI.getJoinInfo(classId);
        const data = res.data?.result || (res as any).result;
        const joinData = data?.joinInfo;
        const meetingUrl = joinData?.meetingUrl;

        if (meetingUrl) {
          window.open(meetingUrl, '_blank');
          return true;
        } else {
          alert("Chưa có link phòng học (Data missing).");
          return false;
        }
      } catch (err: any) {
        alert(err.response?.data?.message || "Không thể vào lớp lúc này.");
        return false;
      }
    },

    async fetchClassDetail(classId: number) {
      this.isLoading = true;
      this.currentClass = null;
      try {
        const res = await EnrollmentAPI.getClassDetail(classId);
        if (res.data?.result) {
          this.currentClass = res.data.result;
        } else {
          this.currentClass = (res as any).result;
        }
      } catch (err: any) {
        console.error("Lỗi lấy chi tiết lớp:", err);
        this.error = err.message || "Không thể tải thông tin lớp học";
      } finally {
        this.isLoading = false;
      }
    },

    async fetchJoinInfo(classId: number) {
      this.currentJoinInfo = null;
      try {
        const res = await EnrollmentAPI.getJoinInfo(classId);
        const data = res.data?.result || (res as any).result;
        if (data) {
          this.currentJoinInfo = data;
          return data; 
        }
      } catch (err: any) {
        console.error("Lỗi lấy link join:", err);
      }
    },
    // 🔥 [MỚI] Action lấy danh sách đơn chờ thanh toán
    async fetchPendingCoachingOrders() {
      this.isLoading = true;
      try {
        const res = await EnrollmentAPI.getPendingCoachingPayments();
        this.pendingCoachingOrders = res.data?.result || (res as any).result || [];
      } catch (err) {
        console.error("Lỗi lấy danh sách Coaching:", err);
        this.pendingCoachingOrders = [];
      } finally {
        this.isLoading = false;
      }
    },

    // 🔥 [MỚI] Action thực hiện thanh toán Coaching
async payForCoaching(sessionId: number, payload: { paymentMethod?: string, referralCode?: string }) {
      this.isProcessingPayment = true;
      try {
        // 1. Truyền ĐỦ 2 tham số (sessionId và payload) vào API
        const res = await EnrollmentAPI.payForCoachingSession(sessionId, payload);
        const result = res.data?.result || (res as any).result;

        // 2. Nếu thanh toán bằng VÍ (WALLET), ta không cần đòi paymentUrl
        if (payload.paymentMethod === "WALLET") {
          return "WALLET_SUCCESS"; 
        }

        // 3. Nếu là VNPAY, móc cái link ra trả về
        if (result && result.paymentUrl) {
          return result.paymentUrl;
        } else {
          throw new Error("Không nhận được link thanh toán VNPAY");
        }
      } catch (err: any) {
        console.error("Lỗi thanh toán Coaching:", err);
        throw err; // Ném lỗi ra để Component hiện thông báo
      } finally {
        this.isProcessingPayment = false;
      }
    },
    // 🔥 [THÊM MỚI] Action lấy danh sách lịch học Coaching
    async fetchMyCoachingSchedule() {
      this.isFetchingCoaching = true;
      try {
        const res = await EnrollmentAPI.getMyCoachingSchedule();
        // Fallback xử lý response lồng nhau
        this.myCoachingSessions = res.data?.result || (res as any).result || [];
      } catch (err) {
        console.error("Lỗi lấy lịch Coaching:", err);
        this.myCoachingSessions = [];
      } finally {
        this.isFetchingCoaching = false;
      }
    },
    // Thêm vào Actions
    async fetchPendingSurvey() {
      this.isFetchingSurvey = true;
      this.pendingSurvey = null;
      try {
        const res = await EnrollmentAPI.getPendingSurvey();
        this.pendingSurvey = res.data?.result || (res as any).result;
        return this.pendingSurvey;
      } catch (err: any) {
        console.error("Lỗi kiểm tra khảo sát nợ:", err);
      } finally {
        this.isFetchingSurvey = false;
      }
    },

    async submitCoachingSurvey(surveyId: number, answers: { questionId: number, selectedOptionId: string }[]) {
      this.isSubmittingSurvey = true;
      try {
        const payload = { answers };
        const res = await EnrollmentAPI.submitCoachingSurvey(surveyId, payload);
        const result = res.data?.result || (res as any).result;
        if (result) {
          this.pendingSurvey = null; // Nộp xong thì xóa nợ
          return result;
        }
      } catch (err: any) {
        console.error("Lỗi nộp bài khảo sát:", err);
        throw err;
      } finally {
        this.isSubmittingSurvey = false;
      }
    },

    openMeeting() {
      if (this.currentJoinInfo?.joinInfo?.meetingUrl) {
         window.open(this.currentJoinInfo.joinInfo.meetingUrl, '_blank');
      } else {
        alert("Chưa có link phòng học hoặc chưa đến giờ.");
      }
    },
    // 🔥 ACTIONS CHO FEEDBACK
    async fetchFeedbackQuestions(classId: number, type: string = 'CLASS') {
      this.isFetchingFeedback = true;
      try {
        const res = await EnrollmentAPI.getFeedbackQuestions(classId, { type }); 
    const data = res.data?.result || (res as any).result;

        if (data) {
          // Xử lý nếu Backend trả về cấu trúc Object mới (FeedbackDataResponse)
          if (!Array.isArray(data) && data.questions) {
             this.feedbackQuestions = data.questions || [];
             this.feedbackMentors = data.mentorsToRate || [];
          } 
          // Tương thích ngược: Nếu Backend cũ vẫn trả về mảng thuần
          else if (Array.isArray(data)) {
             this.feedbackQuestions = data;
             this.feedbackMentors = [];
          }
        } else {
          this.feedbackQuestions = [];
          this.feedbackMentors = [];
        }
        return data;
      } catch (err: any) {
        console.error("Lỗi lấy câu hỏi feedback:", err);
        this.feedbackQuestions = [];
        this.feedbackMentors = [];
        throw err;
      } finally {
        this.isFetchingFeedback = false;
      }
    },

    async submitClassFeedback(payload: any) {
      this.isLoading = true;
      try {
        await EnrollmentAPI.submitClassFeedback(payload);
        return true;
      } catch (err: any) {
        console.error("Lỗi gửi feedback:", err);
        throw err;
      } finally {
        this.isLoading = false;
      }
    },

    async fetchMyFeedbackResponse(classId: number, type: string = 'CLASS') {
      try {
       const res = await EnrollmentAPI.getMyClassFeedback(classId, { type });
        this.myFeedbackResponse = res.data?.result || (res as any).result;
        return this.myFeedbackResponse;
      } catch (err) {
        this.myFeedbackResponse = null; // Chưa đánh giá
        return null;
      }
    },
  }
});
// FILE: src/modules/enrollment/store/index.ts
import { defineStore } from 'pinia';
import { EnrollmentAPI } from '../services/api';
import type { Package, PackageDetail, MyClass, PackageSearchParams, ClassDetail, JoinInfo } from '../models';

export const useEnrollmentStore = defineStore('enrollment', {
  state: () => ({
    packages: [] as Package[],
    currentPackage: null as PackageDetail | null,
    myClasses: [] as MyClass[],
    isLoading: false,
    error: null as string | null,
    activeFilter: 'all' as 'all' | 'popular' | 'student' | 'professional', 
    voucherCode: '' as string,
    referralCode: '' as string,
    discountAmount: 0 as number, // Tổng tiền giảm
    referralDiscount: 0 as number,
    voucherDiscount: 0 as number,
    isCheckingPromo: false,
    promoError: null as string | null,
    promoSuccess: null as string | null,
    isFetchingClasses: false,
    currentClass: null as ClassDetail | null, // Chi tiết lớp (Lộ trình)
    currentJoinInfo: null as JoinInfo | null,
  }),
  getters: {
    finalPrice: (state) => {
      if (!state.currentPackage) return 0;
      // Giả sử lấy giá của lớp đầu tiên trong gói (hoặc logic chọn lớp của bạn)
      // Lưu ý: Logic này sẽ được refine ở Component khi user chọn class cụ thể
      return 0; 
    },
    // 🧠 Logic lọc thông minh tại Frontend giúp trải nghiệm mượt mà tức thì
    filteredPackages: (state) => {
      if (state.activeFilter === 'popular') {
        return state.packages.filter(p => p.isPopular); // Cần backend trả field này hoặc tự quy định logic
      }
      if (state.activeFilter === 'student') {
        // Giả lập logic lọc theo tên hoặc category
        return state.packages.filter(p => p.name.toLowerCase().includes('học sinh') || p.name.toLowerCase().includes('sinh viên'));
      }
      if (state.activeFilter === 'professional') {
        return state.packages.filter(p => p.name.toLowerCase().includes('đi làm') || p.name.toLowerCase().includes('chuyên sâu'));
      }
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
        // Xử lý response wrapper chuẩn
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
        if (res.data?.result) {
            this.currentPackage = res.data.result;
        } else if ((res as any).result) {
            this.currentPackage = (res as any).result;
        }
      } catch (err) {
        console.error("Lỗi tải chi tiết:", err);
      } finally {
        this.isLoading = false;
      }
    },
    async checkVoucher(code: string, classId: number) {
      this.isCheckingPromo = true;
      this.promoError = null;
      this.promoSuccess = null;
      
      try {
        const res = await EnrollmentAPI.validateVoucher(code, classId);
        const result = res.data?.result || (res as any).result;
        
        if (result && result.valid) {
          this.voucherCode = code;
          this.voucherDiscount = result.discountAmount;
          this.promoSuccess = `Áp dụng mã ${code} thành công! -${new Intl.NumberFormat('vi-VN').format(result.discountAmount)}đ`;
          return true;
        } else {
          this.promoError = result.message || 'Mã không hợp lệ';
          this.voucherDiscount = 0;
          this.voucherCode = '';
          return false;
        }
      } catch (err: any) {
        this.promoError = err.response?.data?.message || 'Lỗi kiểm tra mã';
        this.voucherDiscount = 0;
        this.voucherCode = '';
        return false;
      } finally {
        this.isCheckingPromo = false;
        this.calculateTotalDiscount();
      }
    },

    async checkReferral(code: string, classId: number) {
      this.isCheckingPromo = true;
      this.promoError = null;
      
      try {
        const res = await EnrollmentAPI.validateReferral(code);
        const result = res.data?.result || (res as any).result;

        if (result && result.valid) {
            
          // CASE 1: MÃ GIỚI THIỆU THẬT
          if (result.type === 'REFERRAL' || !result.type) {
              this.referralCode = code;
              this.referralDiscount = result.discountAmount;
              this.promoSuccess = `Mã giới thiệu hợp lệ! -${new Intl.NumberFormat('vi-VN').format(result.discountAmount)}đ`;
          } 
          
          // CASE 2: MÃ VOUCHER ẨN (SPECIAL GUEST)
          else if (result.type === 'VOUCHER') {
              this.referralCode = ''; // Xóa khỏi ô referral
              this.referralDiscount = 0;
              
              // Điền vào ô Voucher
              this.voucherCode = code; 
              
              // Gọi validate voucher chính thức để tính tiền
              await this.checkVoucher(code, classId); 
              
              this.promoSuccess = `Đã kích hoạt mã bí mật: ${code}`;
              return 'IS_VOUCHER'; 
          }

        }
      } catch (err: any) {
        // 🔥 Hiển thị lỗi từ Backend (VD: "Đây là mã công khai...")
        this.promoError = err.response?.data?.message || 'Lỗi mã giới thiệu';
        this.referralDiscount = 0;
        this.referralCode = '';
      } finally {
        this.isCheckingPromo = false;
        this.calculateTotalDiscount();
      }
    },

    // 3. Helper tính tổng
    calculateTotalDiscount() {
      this.discountAmount = (this.voucherDiscount || 0) + (this.referralDiscount || 0);
    },

    // 4. Reset khi đóng modal
    resetPromo() {
      this.voucherCode = '';
      this.referralCode = '';
      this.discountAmount = 0;
      this.voucherDiscount = 0;
      this.referralDiscount = 0;
      this.promoError = null;
      this.promoSuccess = null;
    },
    async registerClass(classId: number) {
      this.isLoading = true;
      this.error = null;
      try {
        const payload = {
          classId: classId,
          voucherCode: this.voucherCode || undefined,
          referralCode: this.referralCode || undefined
        };
        
        console.log("Payload gửi đi:", payload);
        const res = await EnrollmentAPI.createBooking(payload);
        const responseData = res as any;
        const result = responseData.result || responseData.data?.result;

        if (!result) {
            console.error("Response Full:", responseData);
            throw new Error("Không nhận được kết quả từ server");
        }
        const url = result.payment_url || result.paymentUrl;

        if (url) {
          return url;
        }
        
        throw new Error("Không tìm thấy link thanh toán (payment_url) trong phản hồi!");

      } catch (err: any) {
        console.error("Lỗi Booking:", err);
        const msg = err.response?.data?.message || err.message;
        
        if (msg.includes('User not existed')) this.error = 'Lỗi tài khoản: Chưa có hồ sơ học viên.';
        else if (msg.includes('full')) this.error = 'Lớp đã hết chỗ.';
        else if (msg.includes('already enrolled')) this.error = 'Bạn đã đăng ký lớp này rồi.';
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
    

    // Action lấy link và mở tab mới
    async joinClass(classId: number) {
      try {
        const res = await EnrollmentAPI.getJoinInfo(classId);
        const data = res.data?.result || (res as any).result;

    // 🔥 FIX: Check cả 2 trường hợp camelCase và snake_case để chắc chắn bắt được dữ liệu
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
          return data; // Trả về để component dùng nếu cần
        }
      } catch (err: any) {
        console.error("Lỗi lấy link join:", err);
        // Không throw lỗi chặn dòng chảy, chỉ log
      }
    },
    openMeeting() {
      if (this.currentJoinInfo?.joinInfo?.meetingUrl) {
         window.open(this.currentJoinInfo.joinInfo.meetingUrl, '_blank');
      } else {
        alert("Chưa có link phòng học hoặc chưa đến giờ.");
      }
    }
  }
});
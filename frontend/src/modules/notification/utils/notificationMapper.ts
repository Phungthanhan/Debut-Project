import router from '@/router';

export const navigateFromNotification = (actionType: string, payloadData: any = {}) => {
  console.log(`[Notification Mapper] Đang xử lý Action: ${actionType}`, payloadData);

  // Lấy ra các tham số phổ biến thường được Backend gửi xuống
  const referenceId = payloadData.referenceId || payloadData.classId || payloadData.id || '';
  const urlFallback = payloadData.targetUrl || payloadData.actionTarget || '';

  // Hàm hỗ trợ cứu hộ URL cũ
  const fallbackNavigation = (url: string) => {
    let cleanUrl = url.replace(/^.*\/\/[^\/]+/, '').replace(/^\/?null\//, '/');
    if (!cleanUrl.startsWith('/')) cleanUrl = '/' + cleanUrl;
    router.push(cleanUrl);
  }

  switch (actionType) {

    // =========================================================
    // 1. MODULE: WORKSHOP
    // =========================================================
    case 'WORKSHOP_OPERATOR_INVITE':
      referenceId ? router.push(`/operator/console/${referenceId}`) : router.push(`/operator/dashboard`);
      break;
    case 'WORKSHOP_ADMIN_ALERT':
      router.push(`/admin/workshop-proposals`);
      break;
    case 'WORKSHOP_INSTRUCTOR_RESULT':
      router.push(`/instructor/workshops/proposals`);
      break;

    // =========================================================
    // 2. MODULE: COACHING (1-1)
    // =========================================================
    case 'COACHING_OPERATOR_INVITE':
      router.push(`/operator/dashboard`);
      break;
    case 'COACHING_INSTRUCTOR_NOTI':
      router.push(`/instructor/schedule`); 
      break;
    case 'COACHING_STUDENT_NOTI':
      router.push(`/enrollment/my-learning`); 
      break;

    // =========================================================
    // 3. MODULE: LMS (ĐÀO TẠO & LỚP HỌC)
    // =========================================================
    case 'CLASS_PENDING_ALERT':
      router.push(`/admin/classes`); // Admin vào danh sách lớp chờ duyệt
      break;
    case 'LMS_INSTRUCTOR_ASSIGNED':
    case 'LMS_SUBSTITUTE_INVITE':
      router.push(`/instructor/schedule`); // GV vào xem lịch dạy
      break;
    case 'LMS_OPERATOR_ASSIGNED':
      router.push(`/operator/dashboard`);
      break;
    case 'LMS_OPERATOR_REMOVED':
      router.push(`/operator/dashboard`);
      break;
    case 'LMS_CLASS_STATUS_UPDATE':
    case 'LMS_WAITLIST_INVITATION':
    case 'CLASS_RECAP_MESSAGE':
      // Nếu có targetUrl thì ưu tiên (vì có thể dẫn thẳng vào chi tiết lớp học của Học viên)
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/enrollment/my-learning`);
      break;
    case 'LMS_CERTIFICATE_ISSUED':
      // TODO (Frontend): Nếu có trang chi tiết chứng chỉ, thay bằng `/enrollment/certificates/${referenceId}`
      router.push(`/enrollment/certificates`);
      break;
    case 'DISC_RESULT_REPORT':
      router.push(`/enrollment/disc-test/result`); 
      break;

    // =========================================================
    // 4. MODULE: HỆ THỐNG (SYSTEM & ACCOUNT)
    // =========================================================
    case 'SYSTEM_USER_INVITATION':
      router.push(`/invite/accept`);
      break;
    case 'SYSTEM':
    case 'SYSTEM_SECURITY_ALERT':
    case 'SYSTEM_ERROR_ALERT':
    case 'NEW_ADMIN_PASSWORD':
    case 'AUTH_RESET_PASSWORD':
    case 'ADMIN_LOGIN_OTP':
    case 'ADMIN_EXPORT_DATA_OTP':
      // Thông báo hệ thống chung hoặc mã OTP thì thường chỉ đọc nội dung popup, không cần chuyển trang
      console.log("Thông báo hệ thống (Chỉ đọc nội dung, không chuyển trang).");
      break;

    // =========================================================
    // 5. MODULE: TÀI CHÍNH & CRM
    // =========================================================
    case 'WALLET_WITHDRAWAL_OTP':
      router.push(`/portal/finance/withdraw`); // Check lại link ví/rút tiền nội bộ
      break;
    case 'REFERRAL_CODE_ISSUED':
      // TODO: Link tới trang quản lý mã giới thiệu (Tùy role Affiliate hay Học viên)
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/portal/dashboard`);
      break;
    case 'CRM_SALE_INVITATION_OTP':
    case 'CRM_AUTOMATION':
      console.log("Thông báo CRM xử lý tự do.");
      if (urlFallback) fallbackNavigation(urlFallback);
      break;

    // =========================================================
    // 🌟 FALLBACK CỨU HỘ CHO CÁC MODULE CHƯA UPDATE KỊP
    // =========================================================
    default:
      if (urlFallback) {
        console.log(`🔄 Kích hoạt Fallback cho loại: ${actionType}`);
        fallbackNavigation(urlFallback);
      } else {
        console.warn(`⚠️ Loại thông báo [${actionType}] chưa có cấu hình đường dẫn!`);
      }
      break;
  }
};
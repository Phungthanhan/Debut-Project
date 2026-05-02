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

  // 🔥 NGUYÊN TẮC VÀNG: Luôn ưu tiên urlFallback (targetUrl) do Backend gửi.
  // Các router.push() phía sau chỉ là lốp dự phòng (Fallback) nếu Backend quên gửi.

  switch (actionType) {

    // =========================================================
    // 1. MODULE: WORKSHOP
    // =========================================================
    case 'WORKSHOP_OPERATOR_INVITE':
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/operator/dashboard`);
      break;
    case 'WORKSHOP_ADMIN_ALERT':
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/admin/workshop-proposals`);
      break;
    case 'WORKSHOP_INSTRUCTOR_RESULT':
    case 'WORKSHOP_INSTRUCTOR_ASSIGNED':
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/instructor/workshops/proposals`);
      break;
    case 'WORKSHOP_STATUS_UPDATE':
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/enrollment/my-learning`);
      break;

    // =========================================================
    // 2. MODULE: COACHING (1-1 & GROUP)
    // =========================================================
    case 'COACHING_11_OPERATOR_INVITE':
    case 'COACHING_GROUP_OPERATOR_INVITE':
      // Backend sẽ gửi targetUrl: /operator/coaching-confirm?sessionId=... -> Nó sẽ ăn theo cái này!
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/operator/dashboard`);
      break;

    case 'COACHING_11_INSTRUCTOR_ASSIGNED':
    case 'COACHING_GROUP_INSTRUCTOR_ASSIGNED':
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/instructor/schedule`); 
      break;

    case 'COACHING_11_STATUS_UPDATE':
    case 'COACHING_GROUP_STATUS_UPDATE':
    case 'COACHING_GROUP_WAITLIST_INVITATION':
    case 'COACHING_11_RECAP_MESSAGE':
    case 'COACHING_GROUP_RECAP_MESSAGE':
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/enrollment/my-learning`); 
      break;

    // =========================================================
    // 3. MODULE: PUBLIC CLASS
    // =========================================================
    case 'PUBLIC_CLASS_RECAP_MESSAGE':
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/enrollment/my-learning`);
      break;

    // =========================================================
    // 4. MODULE: DISC
    // =========================================================
    case 'DISC_RESULT_REPORT':
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/disc/my-results`); 
      break;

    // =========================================================
    // 5. MODULE: HỆ THỐNG & ACCOUNT
    // =========================================================
    case 'SYSTEM_USER_INVITATION':
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/invite/accept`);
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
    // 6. MODULE: TÀI CHÍNH & CRM
    // =========================================================
    case 'WALLET_WITHDRAWAL_OTP':
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/portal/finance/withdraw`); 
      break;
    case 'REFERRAL_CODE_ISSUED':
      urlFallback ? fallbackNavigation(urlFallback) : router.push(`/portal/dashboard`);
      break;
    case 'CRM_SALE_INVITATION_OTP':
      console.log("Thông báo CRM xử lý tự do.");
      if (urlFallback) fallbackNavigation(urlFallback);
      break;

    // =========================================================
    // 🌟 FALLBACK CỨU HỘ 
    // =========================================================
    default:
      if (urlFallback) {
        console.log(`🔄 Kích hoạt Fallback an toàn cho loại: ${actionType}`);
        fallbackNavigation(urlFallback);
      } else {
        console.warn(`⚠️ Loại thông báo [${actionType}] chưa có cấu hình đường dẫn!`);
      }
      break;
  }
};
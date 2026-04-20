import { ref } from 'vue';

export function useSmartIntro() {
  // 1. Kiểm tra cờ trên RAM (F5 sẽ mất cờ này)
  const isFirstAppLoad = typeof (window as any).__GLOBAL_APP_LOADED === 'undefined';

  // 2. Đánh dấu ngay lập tức nếu là lần nạp đầu tiên
  if (isFirstAppLoad) {
    (window as any).__GLOBAL_APP_LOADED = true;
  }

  // 3. Biến xác định có cần chạy Intro không
  const shouldPlayIntro = isFirstAppLoad;

  // 4. Khởi tạo State (Nếu không cần chạy intro -> introCompleted = true luôn)
  const introCompleted = ref(!shouldPlayIntro);
  const showLogo = ref(shouldPlayIntro);

  // 5. Hàm kịch bản chạy Intro chuẩn (có thể tùy chỉnh thời gian)
  const playIntroSequence = (logoHideMs = 800, introEndMs = 1800) => {
    // Nếu chuyển từ trang khác sang -> Không làm gì cả
    if (!shouldPlayIntro) return;

    // Nếu F5 -> Chạy chuỗi setTimeout
    setTimeout(() => {
      showLogo.value = false;
    }, logoHideMs);

    setTimeout(() => {
      introCompleted.value = true;
      // Ép cuộn lên top khi intro vừa xong để tránh giật hình
      setTimeout(() => window.scrollTo(0, 0), 50);
    }, introEndMs);
  };

  // Trả về các biến và hàm để Component sử dụng
  return {
    shouldPlayIntro,
    introCompleted,
    showLogo,
    playIntroSequence
  };
}
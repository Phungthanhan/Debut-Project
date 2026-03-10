<script setup lang="ts">
import { ref, onMounted } from 'vue';
import PageHeader from '../components/PageHeader.vue';
import { ElAlert, ElIcon } from 'element-plus';
// [ĐÃ SỬA LỖI]: Thay ShieldCheck bằng CircleCheckFilled có sẵn trong Element Plus
import { CircleCheckFilled, Lock, View, User, Connection } from '@element-plus/icons-vue';

// Import Logo cho màn hình Intro
import imgLogo from '@/assets/images/about/Logo.png'; 

// State quản lý hiệu ứng Intro
const introCompleted = ref(false); 
const showLogo = ref(true); 

// Logic Intro Animation 
onMounted(() => {
  // Cuộn lên đầu trang mượt mà ngay khi tải
  window.scrollTo({ top: 0, left: 0, behavior: 'instant' });

  // 1. Sau 0.6 giây, ẩn Logo
  setTimeout(() => {
    showLogo.value = false;
  }, 600);

  // 2. Sau 1.4 giây, hoàn tất Intro (hiện chữ "Chính sách bảo mật" trong 0.8s)
  setTimeout(() => {
    introCompleted.value = true;
  }, 1400);
});
</script>

<template>
  <div class="legal-page relative min-h-screen bg-slate-50 font-sans selection:bg-[#0047AB] selection:text-white overflow-x-hidden">
    
    <div 
      v-if="!introCompleted"
      class="fixed inset-0 z-[100] bg-white flex items-center justify-center overflow-hidden transition-opacity duration-500 ease-out"
      :class="{'opacity-0 pointer-events-none': introCompleted}"
    >
      <div 
        class="relative w-56 h-56 sm:w-64 sm:h-64 md:w-80 md:h-80 rounded-full bg-white border border-slate-100 flex items-center justify-center shadow-[0_20px_50px_rgba(0,0,0,0.05)] transition-all duration-300"
        :class="showLogo ? 'opacity-100 scale-100' : 'opacity-100 scale-105'"
      >
        <transition name="fade-fast">
          <img 
            v-if="showLogo" 
            :src="imgLogo" 
            alt="Goalin Logo" 
            class="absolute w-28 sm:w-36 md:w-48 h-auto object-contain"
          />
        </transition>

        <transition name="fade-fast">
          <div 
            v-if="!showLogo" 
            class="absolute text-transparent bg-clip-text bg-gradient-to-r from-[#0047AB] to-[#3b82f6] text-2xl sm:text-3xl md:text-4xl font-black tracking-tight drop-shadow-sm text-center px-4 leading-tight"
          >
            Chính sách <br>
            <span class="text-transparent bg-clip-text bg-gradient-to-r from-amber-500 to-orange-500">Bảo mật</span>
          </div>
        </transition>
      </div>
    </div>

    <div class="transition-opacity duration-700 delay-200 pb-16 md:pb-24" :class="introCompleted ? 'opacity-100' : 'opacity-0'">
      
      <PageHeader title="Chính sách bảo mật" description="Cam kết bảo vệ dữ liệu và quyền riêng tư của bạn tại Goalin." />

      <div class="container mx-auto px-4 sm:px-6 max-w-5xl -mt-8 md:-mt-10 relative z-10">
        <div class="bg-white p-6 sm:p-10 md:p-14 lg:p-16 rounded-3xl md:rounded-[2.5rem] shadow-xl border border-slate-100">
          
          <h1 class="text-2xl md:text-3xl lg:text-4xl font-black text-slate-900 mb-8 text-center leading-tight tracking-tight uppercase">
            CHÍNH SÁCH BẢO MẬT THÔNG TIN <br class="hidden md:block"> NGƯỜI DÙNG TẠI GOALIN
          </h1>

          <div class="prose prose-blue max-w-none text-lg md:text-xl text-slate-700 leading-relaxed font-medium">
            
            <div class="bg-blue-50/50 rounded-2xl p-6 md:p-8 mb-12 border border-blue-100">
              <h2 class="text-xl md:text-2xl font-black text-[#0047AB] mb-4 flex items-center gap-3">
                <el-icon><CircleCheckFilled /></el-icon> Lời cam kết cao nhất từ Goalin
              </h2>
              <p>
                Sự tin tưởng của bạn là nền tảng để chúng tôi hoạt động. Goalin xin khẳng định một nguyên tắc bất di bất dịch: 
                <strong style="color: #E3342F;">Chúng tôi tuyệt đối KHÔNG bao giờ bán, trao đổi hay cho thuê dữ liệu cá nhân của bạn cho bất kỳ bên thứ ba nào</strong> 
                (như các công ty quảng cáo, trung tâm môi giới) để trục lợi. Dữ liệu của bạn sinh ra tại Goalin và chỉ ở lại Goalin để phục vụ cho chính việc học tập của bạn.
              </p>
            </div>

            <section class="mb-12">
              <h2 class="text-2xl md:text-3xl font-black text-[#0047AB] mb-6 pb-2 border-b-2 border-blue-50">1. Chúng tôi thu thập những thông tin gì từ bạn?</h2>
              <p class="mb-6">Để bạn có thể làm bài kiểm tra tính cách và tham gia các lớp học định hướng một cách suôn sẻ, chúng tôi chỉ xin phép thu thập những thông tin thực sự cần thiết, bao gồm:</p>
              <ul class="space-y-6">
                <li class="flex items-start gap-4">
                  <div class="w-8 h-8 rounded-full bg-blue-100 text-[#0047AB] flex items-center justify-center shrink-0 mt-1 font-bold text-sm">1</div>
                  <span><strong>Thông tin liên lạc cơ bản:</strong> Họ tên, Địa chỉ Email và Số điện thoại. Đây là "chứng minh thư" của bạn trên hệ thống để chúng tôi biết ai đang đặt lịch học.</span>
                </li>
                <li class="flex items-start gap-4">
                  <div class="w-8 h-8 rounded-full bg-blue-100 text-[#0047AB] flex items-center justify-center shrink-0 mt-1 font-bold text-sm">2</div>
                  <span><strong>Kết quả từ bài trắc nghiệm DISC:</strong> Khi bạn trả lời các câu hỏi tính cách, hệ thống sẽ ghi nhận lại các lựa chọn này. Kể cả khi bạn đang làm dở và lưu nháp, chúng tôi cũng giữ lại dữ liệu đó để lần sau bạn vào làm tiếp không bị mất công làm lại từ đầu.</span>
                </li>
                <li class="flex items-start gap-4">
                  <div class="w-8 h-8 rounded-full bg-blue-100 text-[#0047AB] flex items-center justify-center shrink-0 mt-1 font-bold text-sm">3</div>
                  <span><strong>Thông tin trạng thái thanh toán:</strong> Khi bạn mua suất học hoặc nâng cấp để xem chi tiết bài test DISC, bạn sẽ thanh toán qua hệ thống VnPAY. <strong style="color: #E3342F;">Goalin KHÔNG HỀ lưu trữ số thẻ ngân hàng, mã PIN hay mật khẩu ứng dụng ngân hàng của bạn.</strong> Chúng tôi chỉ nhận lại một "tờ biên lai điện tử" từ VnPAY báo rằng: Giao dịch của bạn đã thành công hay thất bại, để từ đó mở khóa suất học cho bạn.</span>
                </li>
              </ul>
            </section>

            <section class="mb-12">
              <h2 class="text-2xl md:text-3xl font-black text-[#0047AB] mb-6 pb-2 border-b-2 border-blue-50">2. Thông tin của bạn được dùng để làm gì?</h2>
              <p class="mb-4">Mọi thông tin thu thập đều xoay quanh việc mang lại trải nghiệm tốt nhất cho bạn:</p>
              <ul class="list-disc pl-6 space-y-4">
                <li><strong>Chấm điểm và phân tích tính cách:</strong> Các câu trả lời DISC của bạn được máy tính phân tích để đưa ra biểu đồ tính cách và những lời khuyên nghề nghiệp chính xác nhất.</li>
                <li><strong>Giữ chỗ và gửi thông báo lịch học:</strong> Email và số điện thoại của bạn được dùng để hệ thống gửi vé vào lớp, link phòng học trực tuyến, hoặc <strong style="color: #E3342F;">gọi điện hỗ trợ khẩn cấp nếu bạn gặp sự cố khi đang thanh toán giữ chỗ 5 phút</strong>.</li>
                <li><strong>Gợi ý lớp học phù hợp:</strong> Dựa vào nhóm tính cách DISC của bạn (ví dụ bạn thuộc nhóm D - Quyết đoán hay nhóm S - Kiên định), hệ thống sẽ gợi ý những lớp định hướng nghề nghiệp sinh ra để dành riêng cho điểm mạnh của bạn.</li>
              </ul>
            </section>

            <section class="mb-12">
              <h2 class="text-2xl md:text-3xl font-black text-[#0047AB] mb-6 pb-2 border-b-2 border-blue-50">3. Ai có quyền nhìn thấy thông tin của bạn?</h2>
              <p class="mb-6 italic">Dữ liệu của bạn được phân quyền vô cùng nghiêm ngặt. Chỉ những người có trách nhiệm trực tiếp mới được xem một phần thông tin của bạn:</p>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div class="p-6 rounded-2xl bg-slate-50 border border-slate-100">
                  <h3 class="font-black text-[#0047AB] mb-3 flex items-center gap-2">
                    <el-icon><View /></el-icon> Giảng viên dạy bạn
                  </h3>
                  <p class="text-base md:text-lg">Họ <strong style="color: #E3342F;">chỉ được xem Tên và Kết quả DISC sơ bộ</strong> để điều chỉnh cách giảng dạy. Tuyệt đối không xem được số điện thoại hay giao dịch.</p>
                </div>
                <div class="p-6 rounded-2xl bg-slate-50 border border-slate-100">
                  <h3 class="font-black text-[#0047AB] mb-3 flex items-center gap-2">
                    <el-icon><Connection /></el-icon> Đội ngũ CSKH
                  </h3>
                  <p class="text-base md:text-lg">Chỉ xem lịch sử đặt chỗ để hỗ trợ khi bạn gọi điện báo lỗi trừ tiền mà chưa có lớp. Không một ai được tự ý đọc dữ liệu nếu bạn không yêu cầu.</p>
                </div>
              </div>
            </section>

            <section class="mb-12">
              <h2 class="text-2xl md:text-3xl font-black text-[#0047AB] mb-6 pb-2 border-b-2 border-blue-50">4. Quyền làm chủ dữ liệu của bạn</h2>
              <p class="mb-4">Đây là thông tin của bạn, và bạn có toàn quyền quyết định với nó:</p>
              <ul class="list-disc pl-6 space-y-4">
                <li>Bạn có thể đăng nhập vào trang cá nhân để chỉnh sửa thông tin liên lạc bất cứ lúc nào.</li>
                <li>Nếu bạn không muốn sử dụng Goalin nữa, bạn có quyền <strong style="color: #E3342F;">yêu cầu xóa bỏ vĩnh viễn tài khoản và toàn bộ lịch sử bài làm DISC</strong> của mình khỏi hệ thống.</li>
              </ul>
            </section>

            <section class="mb-8">
              <h2 class="text-2xl md:text-3xl font-black text-[#0047AB] mb-6 pb-2 border-b-2 border-blue-50">5. Chúng tôi bảo vệ dữ liệu của bạn bằng cách nào?</h2>
              <div class="space-y-8">
                <div class="flex flex-col md:flex-row gap-6 items-center md:items-start">
                  <div class="w-16 h-16 rounded-2xl bg-blue-50 flex items-center justify-center shrink-0">
                    <el-icon :size="32" class="text-[#0047AB]"><Lock /></el-icon>
                  </div>
                  <div>
                    <h3 class="text-xl font-black text-slate-800 mb-2">Đường ống vận chuyển an toàn</h3>
                    <p>Khi bạn gõ mật khẩu hoặc làm bài test, mọi chữ cái đều được "băm nát" thành các ký tự lộn xộn (mã hóa HTTPS). Kẻ gian dù có chặn ở giữa đường mạng cũng không thể đọc được nội dung thực sự.</p>
                  </div>
                </div>
                <div class="flex flex-col md:flex-row gap-6 items-center md:items-start">
                  <div class="w-16 h-16 rounded-2xl bg-blue-50 flex items-center justify-center shrink-0">
                    <el-icon :size="32" class="text-[#0047AB]"><User /></el-icon>
                  </div>
                  <div>
                    <h3 class="text-xl font-black text-slate-800 mb-2">Két sắt kỹ thuật số</h3>
                    <p>Máy chủ Goalin được đặt trong hệ thống bảo mật nhiều lớp, giống như tòa nhà có bảo vệ và camera 24/7. Dữ liệu cũng được sao chép dự phòng thường xuyên để tránh trường hợp hỏng hóc máy móc.</p>
                  </div>
                </div>
              </div>
            </section>

          </div>

          <div class="mt-16 pt-8 border-t-2 border-dashed border-slate-200 text-base md:text-lg font-bold text-slate-400 text-center md:text-right italic">
            Cập nhật lần cuối: 05/03/2026
          </div>
        </div>
      </div>
      
    </div>
  </div>
</template>

<style scoped>
.fade-fast-enter-active,
.fade-fast-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}
.fade-fast-enter-from,
.fade-fast-leave-to {
  opacity: 0;
  transform: scale(0.95);
}

:deep(.prose h2) {
  margin-top: 0;
}
</style>
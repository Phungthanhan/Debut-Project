<script setup lang="ts">
import { ref, onMounted } from 'vue';
import PageHeader from '../components/PageHeader.vue';
import { ElIcon } from 'element-plus';
// [ĐÃ SỬA LỖI]: Thay ShieldCheck bằng CircleCheckFilled
import { Lock, CreditCard, Ticket, WarningFilled, Timer, CircleCheckFilled } from '@element-plus/icons-vue';

// Import Logo cho màn hình Intro
import imgLogo from '@/assets/images/about/Logo.png'; 

// State quản lý hiệu ứng Intro
const introCompleted = ref(false); 
const showLogo = ref(true); 

// Logic Intro Animation
onMounted(() => {
  // Cuộn lên đầu trang mượt mà ngay khi tải
  window.scrollTo({ top: 0, left: 0, behavior: 'instant' });

  // 1. Sau 0.8 giây, ẩn Logo
  setTimeout(() => {
    showLogo.value = false;
  }, 800);

  // 2. Sau 1.8 giây, hoàn tất Intro (hiện chữ "Chính sách thanh toán" trong 1s)
  setTimeout(() => {
    introCompleted.value = true;
  }, 1800);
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
        class="relative w-64 h-64 sm:w-72 sm:h-72 md:w-80 md:h-80 rounded-full bg-white border border-slate-100 flex items-center justify-center shadow-[0_20px_50px_rgba(0,0,0,0.05)] transition-all duration-500"
        :class="showLogo ? 'opacity-100 scale-100' : 'opacity-100 scale-105'"
      >
        <transition name="fade-fast">
          <img 
            v-if="showLogo" 
            :src="imgLogo" 
            alt="Goalin Logo" 
            class="absolute w-32 sm:w-40 md:w-48 h-auto object-contain"
          />
        </transition>

        <transition name="fade-fast">
          <div 
            v-if="!showLogo" 
            class="absolute text-transparent bg-clip-text bg-gradient-to-r from-[#0047AB] to-[#3b82f6] text-3xl sm:text-4xl md:text-5xl font-black tracking-tight drop-shadow-sm text-center px-4 leading-tight"
          >
            Chính sách <br>
            <span class="text-transparent bg-clip-text bg-gradient-to-r from-amber-500 to-orange-500">Thanh toán</span>
          </div>
        </transition>
      </div>
    </div>

    <div class="transition-opacity duration-700 delay-200 pb-16 md:pb-24" :class="introCompleted ? 'opacity-100' : 'opacity-0'">
      
      <PageHeader title="Chính sách Thanh toán & Hoàn tiền" description="Minh bạch - Rõ ràng - Đảm bảo quyền lợi học viên tuyệt đối." />

      <div class="container mx-auto px-4 sm:px-6 max-w-5xl -mt-8 md:-mt-10 relative z-10">
        
        <div class="mb-8 md:mb-10 bg-white border-l-[6px] md:border-l-8 border-orange-500 p-5 sm:p-8 md:p-10 rounded-2xl md:rounded-3xl shadow-[0_15px_40px_rgba(0,0,0,0.1)] relative overflow-hidden group">
          <div class="absolute -right-10 -top-10 text-orange-50 opacity-50 transform rotate-12 group-hover:scale-110 transition-transform duration-500 pointer-events-none hidden sm:block">
            <el-icon :size="200"><Timer /></el-icon>
          </div>
          
          <h3 class="text-orange-600 font-black text-xl sm:text-2xl md:text-3xl mb-4 flex items-start sm:items-center gap-2 sm:gap-3 relative z-10">
            <el-icon class="animate-bounce shrink-0 mt-1 sm:mt-0"><WarningFilled /></el-icon>
            <span>Quy chế Giữ chỗ (Booking Hold) - Khóa an toàn 5 phút</span>
          </h3>
          <p class="text-base sm:text-lg md:text-xl text-slate-700 font-medium leading-relaxed mb-4 relative z-10">
            Dưới góc độ kỹ thuật và quyền lợi, tính năng Giữ chỗ 5 phút sinh ra để bảo vệ chính bạn. Trong các hệ thống giáo dục có giới hạn số lượng, tình trạng "tranh giành" suất học ở những khung giờ vàng là rất phổ biến.
          </p>
          <p class="text-base sm:text-lg md:text-xl text-slate-700 font-medium leading-relaxed mb-6 relative z-10">
            Tại Goalin, ngay khi bạn nhấn nút "Thanh toán", hệ thống sẽ lập tức kích hoạt cơ chế khóa chỗ độc quyền (Lock-seat). Trong <strong class="text-orange-600 font-black">đúng 05 phút tiếp theo</strong>, suất học này thuộc quyền sở hữu tạm thời của riêng bạn, hoàn toàn bất khả xâm phạm. Không một ai khác trên hệ thống có thể đăng ký vào vị trí này.
          </p>
          
          <div class="grid grid-cols-1 sm:grid-cols-2 gap-4 relative z-10">
            <div class="bg-orange-50 rounded-xl p-4 sm:p-5 border border-orange-100">
              <strong class="text-slate-900 text-base sm:text-lg block mb-1 flex items-center gap-2">
                <el-icon class="text-green-600 shrink-0"><CircleCheckFilled /></el-icon> Hoàn tất trong 5 phút:
              </strong>
              <span class="text-slate-600 text-sm sm:text-base md:text-lg">Hệ thống ghi nhận giao dịch, chỗ ngồi chính thức được chuyển quyền sở hữu vĩnh viễn cho bạn.</span>
            </div>
            <div class="bg-slate-50 rounded-xl p-4 sm:p-5 border border-slate-100">
              <strong class="text-slate-900 text-base sm:text-lg block mb-1 flex items-center gap-2">
                <el-icon class="text-red-500 shrink-0"><Timer /></el-icon> Quá 5 phút chưa thanh toán:
              </strong>
              <span class="text-slate-600 text-sm sm:text-base md:text-lg">Lệnh giữ chỗ tự động hết hiệu lực. Hệ thống giải phóng suất học để nhường cơ hội cho người khác.</span>
            </div>
          </div>
        </div>

        <div class="bg-white p-5 sm:p-8 md:p-12 lg:p-16 rounded-2xl md:rounded-[2.5rem] shadow-xl border border-slate-100">
          
          <section class="mb-12 md:mb-16">
            <h2 class="text-xl sm:text-2xl md:text-3xl font-black text-[#0047AB] mb-3 md:mb-4 pb-2 text-center uppercase tracking-tight">
              1. Quy trình thanh toán an toàn
            </h2>
            <p class="text-center text-slate-500 text-base md:text-lg mb-8 md:mb-10 font-medium max-w-2xl mx-auto">
              Toàn bộ luồng thanh toán được thiết kế tối giản để bạn thao tác nhanh chóng trong khoảng thời gian giữ chỗ:
            </p>
            
            <div class="grid grid-cols-1 md:grid-cols-3 gap-6 md:gap-8 relative mt-8 md:mt-12">
              <div class="hidden md:block absolute top-10 lg:top-12 left-[16%] right-[16%] h-1 bg-transparent border-t-2 border-dashed border-blue-200 z-0"></div>
              
              <div class="relative z-10 flex flex-col items-center text-center bg-white p-5 md:p-8 rounded-2xl md:rounded-3xl shadow-md md:shadow-lg border border-slate-100 hover:-translate-y-1 md:hover:-translate-y-2 transition-transform duration-300">
                <div class="w-16 h-16 md:w-20 md:h-20 lg:w-24 lg:h-24 rounded-full bg-blue-50 border-4 border-white flex items-center justify-center text-[#0047AB] mb-4 md:mb-6 shadow-sm md:shadow-md relative">
                  <el-icon :size="32" class="md:text-[36px] lg:text-[42px]"><Lock /></el-icon>
                  <div class="absolute -top-1 -right-1 md:-top-2 md:-right-2 w-6 h-6 md:w-8 md:h-8 bg-[#0047AB] text-white rounded-full flex items-center justify-center font-bold text-sm md:text-base border-2 border-white shadow-sm">1</div>
                </div>
                <h3 class="font-black text-lg md:text-xl lg:text-2xl mb-2 md:mb-3 text-slate-800">Chọn và Khóa chỗ</h3>
                <p class="text-slate-600 text-sm sm:text-base md:text-lg font-medium leading-relaxed">Bạn lựa chọn lịch học phù hợp và nhấn "Đăng ký". Bộ đếm ngược 5 phút bắt đầu kích hoạt.</p>
              </div>

              <div class="relative z-10 flex flex-col items-center text-center bg-white p-5 md:p-8 rounded-2xl md:rounded-3xl shadow-md md:shadow-lg border border-slate-100 hover:-translate-y-1 md:hover:-translate-y-2 transition-transform duration-300">
                <div class="w-16 h-16 md:w-20 md:h-20 lg:w-24 lg:h-24 rounded-full bg-orange-50 border-4 border-white flex items-center justify-center text-orange-500 mb-4 md:mb-6 shadow-sm md:shadow-md relative">
                  <el-icon :size="32" class="md:text-[36px] lg:text-[42px]"><CreditCard /></el-icon>
                  <div class="absolute -top-1 -right-1 md:-top-2 md:-right-2 w-6 h-6 md:w-8 md:h-8 bg-orange-500 text-white rounded-full flex items-center justify-center font-bold text-sm md:text-base border-2 border-white shadow-sm">2</div>
                </div>
                <h3 class="font-black text-lg md:text-xl lg:text-2xl mb-2 md:mb-3 text-slate-800">Xử lý Giao dịch</h3>
                <p class="text-slate-600 text-sm sm:text-base md:text-lg font-medium leading-relaxed">Hệ thống chuyển hướng an toàn sang VnPAY. Bạn có thể quét mã QR, dùng thẻ ATM hoặc thẻ tín dụng.</p>
              </div>

              <div class="relative z-10 flex flex-col items-center text-center bg-white p-5 md:p-8 rounded-2xl md:rounded-3xl shadow-md md:shadow-lg border border-slate-100 hover:-translate-y-1 md:hover:-translate-y-2 transition-transform duration-300">
                <div class="w-16 h-16 md:w-20 md:h-20 lg:w-24 lg:h-24 rounded-full bg-green-50 border-4 border-white flex items-center justify-center text-green-600 mb-4 md:mb-6 shadow-sm md:shadow-md relative">
                  <el-icon :size="32" class="md:text-[36px] lg:text-[42px]"><Ticket /></el-icon>
                  <div class="absolute -top-1 -right-1 md:-top-2 md:-right-2 w-6 h-6 md:w-8 md:h-8 bg-green-600 text-white rounded-full flex items-center justify-center font-bold text-sm md:text-base border-2 border-white shadow-sm">3</div>
                </div>
                <h3 class="font-black text-lg md:text-xl lg:text-2xl mb-2 md:mb-3 text-slate-800">Xác nhận thành công</h3>
                <p class="text-slate-600 text-sm sm:text-base md:text-lg font-medium leading-relaxed">Ngay khi ngân hàng báo biến động số dư, Goalin lập tức gửi vé điện tử và link phòng học qua Email.</p>
              </div>
            </div>
          </section>

          <section class="mb-10 md:mb-14">
            <h2 class="text-xl sm:text-2xl md:text-3xl font-black text-[#0047AB] mb-4 md:mb-6 pb-2 border-b-2 border-blue-50">2. Chính sách Đảm bảo Lịch học & Bảo lưu</h2>
            
            <div class="mb-6 md:mb-8">
              <h3 class="text-lg md:text-xl lg:text-2xl font-black text-slate-900 mb-2 md:mb-3">Cam kết 100% có lớp từ Goalin:</h3>
              <p class="text-base md:text-lg lg:text-xl text-slate-700 font-medium leading-relaxed mb-3">
                Với mục tiêu đặt chất lượng đào tạo lên hàng đầu, học viên đến với Goalin để tiếp thu kiến thức chuẩn hóa, không phụ thuộc vào một cá nhân cụ thể. Toàn bộ đội ngũ giảng viên của chúng tôi đều được đào tạo khắt khe và đạt chuẩn chất lượng đồng đều.
              </p>
              <p class="text-base md:text-lg lg:text-xl text-slate-700 font-medium leading-relaxed bg-blue-50 p-4 md:p-5 rounded-xl md:rounded-2xl border border-blue-100 text-justify">
                Do đó, một khi bạn đã thanh toán thành công, <strong class="text-[#0047AB] font-black">lịch học của bạn là cố định và được đảm bảo diễn ra 100%</strong>. Trong các trường hợp bất khả kháng (giảng viên được phân công gặp sự cố sức khỏe hoặc kỹ thuật), thuật toán của Goalin sẽ tự động điều phối một giảng viên có cùng hạng năng lực thay thế ngay lập tức mà không làm gián đoạn hay thay đổi lịch học của bạn. Bạn chỉ cần vào lớp đúng giờ và tận hưởng buổi học.
              </p>
            </div>

            <div>
              <h3 class="text-lg md:text-xl lg:text-2xl font-black text-slate-900 mb-3 md:mb-4">Quy định từ phía Học viên:</h3>
              <ul class="list-disc pl-5 md:pl-6 space-y-3 md:space-y-4 text-base md:text-lg lg:text-xl text-slate-700 font-medium leading-relaxed">
                <li>
                  <strong class="text-red-600">Hệ thống không hỗ trợ tự hủy lớp và hoàn tiền</strong> sau khi đã thanh toán để tránh làm ảnh hưởng đến tài nguyên chung.
                </li>
                <li>
                  Trong trường hợp có việc đột xuất, bạn cần <strong class="text-slate-900">liên hệ bộ phận CSKH trước 24h</strong> tính đến thời điểm lớp học bắt đầu. Chúng tôi sẽ hỗ trợ bảo lưu toàn bộ học phí để bạn chọn một lịch học khác phù hợp hơn. <strong class="text-red-600">Học viên tự ý bỏ học mà không báo trước sẽ không được hỗ trợ bảo lưu.</strong>
                </li>
              </ul>
            </div>
          </section>

          <section class="mb-4 md:mb-6">
            <h2 class="text-xl sm:text-2xl md:text-3xl font-black text-[#0047AB] mb-4 md:mb-6 pb-2 border-b-2 border-blue-50">3. Quy trình Hoàn tiền (Refund) - Chuẩn mực Quốc tế</h2>
            
            <p class="text-base md:text-lg lg:text-xl text-slate-700 font-medium leading-relaxed mb-4 md:mb-6">
              Vì lịch học được cam kết diễn ra 100%, quy trình hoàn tiền tại Goalin chỉ kích hoạt duy nhất trong trường hợp phát sinh lỗi kỹ thuật viễn thông: <strong class="text-slate-900">Tài khoản ngân hàng của bạn đã bị trừ tiền, nhưng do rớt mạng hoặc hệ thống ngân hàng phản hồi chậm dẫn đến việc quá 5 phút giữ chỗ và bạn không nhận được vé.</strong>
            </p>
            <p class="text-base md:text-lg lg:text-xl text-slate-700 font-medium leading-relaxed mb-6 md:mb-8">
              Để bảo vệ quyền lợi tài chính của học viên, Goalin áp dụng chính sách xử lý giao dịch tuân thủ nghiêm ngặt theo tiêu chuẩn của các tổ chức thẻ quốc tế (như Visa, Mastercard) và Tiêu chuẩn Bảo mật Dữ liệu Thẻ thanh toán (PCI-DSS):
            </p>

            <div class="space-y-4 md:space-y-5">
              <div class="bg-slate-50 p-4 md:p-6 rounded-xl md:rounded-2xl border border-slate-100">
                <strong class="text-lg md:text-xl font-black text-slate-900 block mb-1 md:mb-2">Quy trình đối soát tự động:</strong>
                <span class="text-base md:text-lg lg:text-xl text-slate-700 font-medium leading-relaxed">Hệ thống của chúng tôi liên tục quét (ping) trạng thái với cổng VnPAY. Mọi giao dịch "trừ tiền nhưng không có vé" sẽ được hệ thống tự động ghi nhận là giao dịch lỗi (Failed Transaction).</span>
              </div>
              
              <div class="bg-slate-50 p-4 md:p-6 rounded-xl md:rounded-2xl border border-slate-100">
                <strong class="text-lg md:text-xl font-black text-slate-900 block mb-1 md:mb-2">Thời gian xử lý:</strong>
                <span class="text-base md:text-lg lg:text-xl text-slate-700 font-medium leading-relaxed">Yêu cầu hoàn tiền (Chargeback/Refund) sẽ được tự động gửi về ngân hàng phát hành thẻ của bạn. Thời gian tiền nổi lại vào tài khoản thường mất từ <strong class="text-[#0047AB]">3 đến 5 ngày làm việc</strong>, tuân thủ đúng chu trình thanh toán bù trừ (Clearing) của Ngân hàng Nhà nước.</span>
              </div>

              <div class="bg-slate-50 p-4 md:p-6 rounded-xl md:rounded-2xl border border-slate-100">
                <strong class="text-lg md:text-xl font-black text-slate-900 block mb-1 md:mb-2">Phương thức hoàn trả:</strong>
                <span class="text-base md:text-lg lg:text-xl text-slate-700 font-medium leading-relaxed">Tiền sẽ được <strong class="text-[#0047AB]">hoàn trả 100% về đúng tài khoản ngân hàng hoặc ví điện tử gốc</strong> mà bạn đã sử dụng để thực hiện giao dịch, đảm bảo nguyên tắc chống rửa tiền (AML) toàn cầu.</span>
              </div>
            </div>
          </section>

        </div>

        <div class="mt-8 md:mt-12 pt-4 md:pt-6 border-t-2 border-dashed border-slate-200 text-sm md:text-base lg:text-lg font-bold text-slate-400 text-center md:text-right italic">
          Cập nhật lần cuối: 06/03/2026
        </div>
      </div>
      
    </div>
  </div>
</template>

<style scoped>
/* Hiệu ứng Transition Intro siêu tốc */
.fade-fast-enter-active,
.fade-fast-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}
.fade-fast-enter-from,
.fade-fast-leave-to {
  opacity: 0;
  transform: scale(0.95);
}
</style>
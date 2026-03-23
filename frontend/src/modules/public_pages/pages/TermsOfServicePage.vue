<script setup lang="ts">
import { ref, onMounted } from 'vue';
import PageHeader from '../components/PageHeader.vue';

// [MỚI]: Import Logo cho màn hình Intro
import imgLogo from '@/assets/images/about/Logo.png'; 

// [MỚI]: State quản lý hiệu ứng Intro
const introCompleted = ref(false); 
const showLogo = ref(true); 

// [MỚI]: Logic Intro Animation 
onMounted(() => {
  // Cuộn lên đầu trang mượt mà ngay khi tải
  window.scrollTo({ top: 0, left: 0, behavior: 'instant' });

  // 1. Ẩn Logo sau 0.8s
  setTimeout(() => {
    showLogo.value = false;
  }, 800);

  // 2. Hoàn thành intro, hiện nội dung chính sau 1.8s
  setTimeout(() => {
    introCompleted.value = true;
  }, 1800);
});
</script>

<template>
  <div class="legal-page relative min-h-screen bg-slate-50 font-sans selection:bg-[#0047AB] selection:text-white">
    
    <div 
      v-if="!introCompleted"
      class="fixed inset-0 z-[100] bg-white flex items-center justify-center overflow-hidden transition-opacity duration-500 ease-out"
      :class="{'opacity-0 pointer-events-none': introCompleted}"
    >
      <div 
        class="relative w-56 h-56 sm:w-64 sm:h-64 md:w-80 md:h-80 rounded-full bg-white border border-slate-100 flex items-center justify-center shadow-[0_20px_50px_rgba(0,0,0,0.05)] transition-all duration-500"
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
            Điều khoản <br>
            <span class="text-transparent bg-clip-text bg-gradient-to-r from-amber-500 to-orange-500">Sử dụng</span>
          </div>
        </transition>
      </div>
    </div>

    <div class="transition-opacity duration-700 delay-200 pb-16 md:pb-20" :class="introCompleted ? 'opacity-100' : 'opacity-0'">
      
      <PageHeader title="Điều khoản sử dụng" description="Quy định về quyền và nghĩa vụ khi tham gia Goalin." />

      <div class="container mx-auto px-4 sm:px-6 max-w-5xl -mt-8 md:-mt-10 relative z-10">
        <div class="bg-white p-6 sm:p-8 md:p-12 lg:p-16 rounded-3xl md:rounded-[2rem] shadow-xl border border-slate-100">
          
          <div class="prose prose-blue max-w-none text-base md:text-lg text-slate-700 leading-relaxed font-medium">
            
            <section class="mb-8 md:mb-10">
              <h2 class="text-xl md:text-2xl font-black text-[#0047AB] mb-3 md:mb-4 pb-2 border-b-2 border-blue-50">1. Giới thiệu chung và Chấp thuận điều khoản</h2>
              <p class="mb-3">
                Chào mừng bạn đến với Goalin - Nền tảng công nghệ giáo dục chuyên cung cấp giải pháp đánh giá năng lực và tổ chức các lớp học định hướng trực tuyến. Khi bạn truy cập website, đăng ký tài khoản (dưới hình thức đăng ký trực tiếp hoặc thông qua liên kết bên thứ ba - OAuth2), sử dụng bài Test DISC hoặc tiến hành thanh toán đặt lịch học, điều đó đồng nghĩa với việc bạn đã đọc, hiểu rõ và <strong style="color: #E3342F;">chấp thuận tuân thủ toàn bộ các điều khoản và điều kiện</strong> được quy định tại văn bản này.
              </p>
              <p>
                Goalin bảo lưu quyền sửa đổi, bổ sung hoặc loại bỏ bất kỳ phần nào của Điều khoản sử dụng vào bất cứ lúc nào để phù hợp với quy định pháp luật hoặc sự thay đổi trong mô hình vận hành (Super Admin thiết lập rule mới). Mọi thay đổi sẽ có hiệu lực ngay lập tức khi được cập nhật trên nền tảng. Bạn có trách nhiệm thường xuyên kiểm tra trang này để nắm bắt thông tin mới nhất.
              </p>
            </section>

            <section class="mb-8 md:mb-10">
              <h2 class="text-xl md:text-2xl font-black text-[#0047AB] mb-3 md:mb-4 pb-2 border-b-2 border-blue-50">2. Quy định về Đăng ký và Quản lý Tài khoản</h2>
              <ul class="list-disc pl-5 md:pl-6 space-y-2 md:space-y-3">
                <li><strong>Tính xác thực của thông tin:</strong> Người dùng cam kết cung cấp thông tin cá nhân (Họ tên, Email, Số điện thoại) trung thực, chính xác và cập nhật.</li>
                <li><strong>Bảo mật tài khoản:</strong> Bạn là người duy nhất chịu trách nhiệm bảo mật thông tin đăng nhập của mình. <strong style="color: #E3342F;">Tuyệt đối không được bán, cho thuê, mượn hoặc chia sẻ tài khoản Goalin cho bên thứ ba</strong> dưới bất kỳ hình thức nào nhằm mục đích dùng chung kết quả DISC trả phí hoặc luân phiên tham gia các lớp định hướng.</li>
                <li><strong>Xử lý vi phạm:</strong> Ban quản trị (Office Admin) có toàn quyền đình chỉ, khóa tạm thời hoặc khóa vĩnh viễn tài khoản của bạn mà không cần báo trước nếu phát hiện các hành vi gian lận, phá hoại hệ thống hoặc vi phạm nghiêm trọng các chuẩn mực cộng đồng.</li>
              </ul>
            </section>

            <section class="mb-8 md:mb-10">
              <h2 class="text-xl md:text-2xl font-black text-[#0047AB] mb-3 md:mb-4 pb-2 border-b-2 border-blue-50">3. Quy chế Đặt lịch, Giữ chỗ và Thanh toán</h2>
              <p class="mb-3 italic text-slate-500">Đây là quy chế cốt lõi nhằm đảm bảo tính công bằng cho mọi học sinh trong việc tiếp cận các lớp học có giới hạn số lượng:</p>
              <ul class="list-disc pl-5 md:pl-6 space-y-2 md:space-y-3">
                <li><strong>Cơ chế giữ chỗ tạm thời (Lock-seat):</strong> Để tránh tình trạng tranh chấp vị trí, khi bạn lựa chọn một lớp học và chuyển sang bước thanh toán, hệ thống sẽ <strong style="color: #E3342F;">tự động khóa suất học của bạn trong vòng đúng 5 phút</strong>.</li>
                <li><strong>Quy định thanh toán:</strong> Mọi giao dịch mở khóa kết quả DISC chi tiết hoặc mua vé tham gia lớp định hướng đều được thực hiện qua cổng thanh toán trung gian (VnPAY). Nếu giao dịch không được xác nhận thành công (Success) trong khoảng thời gian 5 phút giữ chỗ, <strong style="color: #E3342F;">hệ thống sẽ tự động hủy lệnh giữ chỗ và nhường cơ hội cho người dùng khác</strong>.</li>
                <li><strong>Xác nhận thành công:</strong> Quyền tham gia lớp học chỉ được xác lập khi trạng thái đơn hàng trên hệ thống Goalin hiển thị "Đã thanh toán thành công" và bạn nhận được email xác nhận kèm link phòng học.</li>
              </ul>
            </section>

            <section class="mb-8 md:mb-10">
              <h2 class="text-xl md:text-2xl font-black text-[#0047AB] mb-3 md:mb-4 pb-2 border-b-2 border-blue-50">4. Quy định về Bài đánh giá tính cách DISC</h2>
              <ul class="list-disc pl-5 md:pl-6 space-y-2 md:space-y-3">
                <li>Hệ thống cung cấp công cụ làm bài test DISC với tính năng lưu nháp (Draft), cho phép bạn tạm dừng và tiếp tục bài làm vào lúc khác.</li>
                <li>Phiên bản miễn phí chỉ cung cấp góc nhìn sơ bộ. Để xem phân tích chuyên sâu, người dùng cần thanh toán phí mở khóa.</li>
                <li><strong style="color: #E3342F;">Lưu ý quan trọng:</strong> Kết quả của bài test DISC chỉ mang tính chất tham khảo, hỗ trợ bạn trong việc tự nhận thức và định hướng phát triển. Goalin không chịu trách nhiệm pháp lý cho bất kỳ quyết định cá nhân, học tập hay nghề nghiệp nào của bạn dựa trên kết quả này.</li>
              </ul>
            </section>

            <section class="mb-8 md:mb-10">
              <h2 class="text-xl md:text-2xl font-black text-[#0047AB] mb-3 md:mb-4 pb-2 border-b-2 border-blue-50">5. Quy chế hoạt động đối với Giảng viên và Đối tác</h2>
              <p class="mb-3">Goalin duy trì tiêu chuẩn khắt khe về chất lượng giảng dạy. Các cá nhân đăng ký vai trò Giảng viên (Lecturer) cần tuân thủ:</p>
              <ul class="list-disc pl-5 md:pl-6 space-y-2 md:space-y-3">
                <li><strong>Quy trình xét duyệt:</strong> Giảng viên bắt buộc phải nộp Hồ sơ năng lực (CV) qua hệ thống và trải qua quy trình đánh giá, chấm điểm và đào tạo nội bộ (Training) từ trung tâm trước khi được phê duyệt tài khoản chính thức.</li>
                <li><strong>Trách nhiệm vận hành:</strong> Giảng viên phải cập nhật chính xác "Lịch rảnh" của mình trên hệ thống để trung tâm sắp xếp lớp học. Khi lớp học đã được mở và có học sinh đăng ký, giảng viên <strong style="color: #E3342F;">không được tự ý hủy lớp hoặc thay đổi thời gian</strong> mà không có lý do chính đáng và sự thông qua của bộ phận vận hành.</li>
              </ul>
            </section>

            <section class="mb-8 md:mb-10">
              <h2 class="text-xl md:text-2xl font-black text-[#0047AB] mb-3 md:mb-4 pb-2 border-b-2 border-blue-50">6. Quyền Sở hữu trí tuệ</h2>
              <p class="mb-3">Toàn bộ tài nguyên số tồn tại trên nền tảng Goalin là tài sản hợp pháp và được bảo hộ của chúng tôi, bao gồm nhưng không giới hạn:</p>
              <ul class="list-disc pl-5 md:pl-6 space-y-2 md:space-y-3 mb-3">
                <li>Bộ câu hỏi trắc nghiệm DISC, thuật toán xử lý dữ liệu hành vi.</li>
                <li>Thiết kế giao diện (UI/UX), cơ sở dữ liệu, logo, và mã nguồn phần mềm.</li>
                <li>Các tài liệu giảng dạy, bài giảng, video ghi hình lớp học định hướng.</li>
              </ul>
              <p>
                <strong style="color: #E3342F;">Nghiêm cấm mọi hành vi sao chép, trích xuất dữ liệu tự động (Crawl data), chỉnh sửa hoặc phân phối lại nội dung nhằm mục đích thương mại</strong> khi chưa có sự đồng ý bằng văn bản có chữ ký của đại diện hợp pháp từ Goalin.
              </p>
            </section>

            <section class="mb-8 md:mb-10">
              <h2 class="text-xl md:text-2xl font-black text-[#0047AB] mb-3 md:mb-4 pb-2 border-b-2 border-blue-50">7. Trách nhiệm và Chuẩn mực hành vi trong Lớp học trực tuyến</h2>
              <p class="mb-3">Goalin hướng tới một môi trường học tập văn minh, tôn trọng và an toàn:</p>
              <ul class="list-disc pl-5 md:pl-6 space-y-2 md:space-y-3">
                <li>Học sinh có trách nhiệm kiểm tra kết nối internet, thiết bị (camera, micro) và tham gia phòng học đúng giờ.</li>
                <li>Giữ thái độ tôn trọng với Giảng viên và các học viên khác. Mọi hành vi sử dụng ngôn từ kích động, phân biệt đối xử, gây rối hoặc phát tán nội dung không lành mạnh trong khung chat sẽ dẫn đến việc <strong style="color: #E3342F;">bị mời ra khỏi lớp học ngay lập tức và cấm sử dụng dịch vụ vĩnh viễn</strong>.</li>
                <li>Không được phép tự ý ghi âm, quay chụp màn hình buổi học nếu chưa được sự cho phép của Giảng viên.</li>
              </ul>
            </section>

            <section class="mb-6 md:mb-8">
              <h2 class="text-xl md:text-2xl font-black text-[#0047AB] mb-3 md:mb-4 pb-2 border-b-2 border-blue-50">8. Miễn trừ trách nhiệm</h2>
              <ul class="list-disc pl-5 md:pl-6 space-y-2 md:space-y-3">
                <li>Nền tảng Goalin được cung cấp trên cơ sở "như hiện trạng". Mặc dù chúng tôi luôn nỗ lực (thông qua các đợt bảo trì của Super Admin) để hệ thống hoạt động ổn định nhất, chúng tôi không đảm bảo website sẽ luôn hoàn toàn không có lỗi kỹ thuật hoặc gián đoạn.</li>
                <li>Chúng tôi được miễn trừ trách nhiệm đối với các sự cố gián đoạn dịch vụ phát sinh từ bên thứ ba (ví dụ: lỗi đường truyền mạng của bạn, bảo trì từ cổng thanh toán VnPAY) hoặc các sự kiện bất khả kháng như thiên tai, đình công, hoặc quyết định của cơ quan nhà nước.</li>
              </ul>
            </section>
          </div>

          <div class="mt-8 md:mt-12 pt-6 border-t-2 border-dashed border-slate-200 text-sm md:text-base font-bold text-slate-400 text-right">
            Cập nhật lần cuối: 04/03/2026
          </div>
        </div>
      </div>
      
    </div>
  </div>
</template>

<style scoped>
/* Hiệu ứng Transition Intro */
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
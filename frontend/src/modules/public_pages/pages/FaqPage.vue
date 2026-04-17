<script setup lang="ts">
import { ref, onMounted } from 'vue';
import PageHeader from '../components/PageHeader.vue';
import { ElCollapse, ElCollapseItem, ElIcon } from 'element-plus';
import { 
  User, Key, Connection, Message, Warning, Delete, Postcard, 
  Aim, Refresh, Trophy, DocumentChecked, Timer, View, Download, 
  Lock, Money, Wallet, CircleCheckFilled, Switch, VideoCamera, RefreshLeft 
} from '@element-plus/icons-vue';

// Import Logo cho Intro
import imgLogo from '@/assets/images/about/Logo.png'; 

// State quản lý Intro
const introCompleted = ref(false); 
const showLogo = ref(true); 

// State Tabs và Collapse
const activeTab = ref('general');
const activeNames = ref(['1']); // Mặc định mở câu hỏi đầu tiên

// Logic Intro Animation
onMounted(() => {
  window.scrollTo({ top: 0, left: 0, behavior: 'instant' });

  setTimeout(() => { showLogo.value = false; }, 800);
  setTimeout(() => { introCompleted.value = true; }, 1800);
});

// Hàm chuyển tab mượt mà
const setTab = (tab: string) => {
  activeTab.value = tab;
  activeNames.value = []; // Đóng tất cả khi chuyển tab
};
</script>

<template>
  <div class="faq-page relative min-h-screen bg-slate-50 font-sans selection:bg-[#0047AB] selection:text-white">
    
    <div 
      v-if="!introCompleted"
      class="fixed inset-0 z-[100] bg-white flex items-center justify-center overflow-hidden transition-opacity duration-500 ease-out"
      :class="{'opacity-0 pointer-events-none': introCompleted}"
    >
      <div 
        class="relative w-64 h-64 md:w-80 md:h-80 rounded-full bg-white border border-slate-100 flex items-center justify-center shadow-[0_20px_50px_rgba(0,0,0,0.05)] transition-all duration-500"
        :class="showLogo ? 'opacity-100 scale-100' : 'opacity-100 scale-105'"
      >
        <transition name="fade-fast">
          <img v-if="showLogo" :src="imgLogo" alt="Goalin Logo" class="absolute w-32 md:w-48 h-auto object-contain" />
        </transition>

        <transition name="fade-fast">
          <div v-if="!showLogo" class="absolute text-transparent bg-clip-text bg-gradient-to-r from-[#0047AB] to-[#3b82f6] text-3xl md:text-4xl font-black tracking-tight drop-shadow-sm text-center px-4 leading-tight">
            Các câu hỏi <br>
            <span class="text-transparent bg-clip-text bg-gradient-to-r from-amber-500 to-orange-500">thường gặp</span>
          </div>
        </transition>
      </div>
    </div>

    <div class="transition-opacity duration-700 delay-200 pb-16 md:pb-24" :class="introCompleted ? 'opacity-100' : 'opacity-0'">
      
      <PageHeader title="Câu hỏi thường gặp" description="Giải đáp nhanh mọi thắc mắc của bạn về hệ thống Goalin." />

      <div class="container mx-auto px-4 sm:px-6 max-w-5xl -mt-8 md:-mt-10 relative z-10">
        <div class="bg-white p-5 sm:p-8 md:p-12 rounded-[2rem] shadow-xl border border-slate-100">
          
          <div class="flex flex-col sm:flex-row gap-3 mb-10 bg-slate-100/50 p-2 rounded-2xl md:rounded-full border border-slate-100">
            <button 
              @click="setTab('general')"
              class="flex-1 flex items-center justify-center gap-2 py-3 px-4 rounded-xl md:rounded-full font-bold text-base transition-all duration-300"
              :class="activeTab === 'general' ? 'bg-[#0047AB] text-white shadow-md transform scale-[1.02]' : 'text-slate-500 hover:bg-white hover:text-slate-800'"
            >
              <el-icon :size="18"><User /></el-icon> Chung & Tài khoản
            </button>
            <button 
              @click="setTab('disc')"
              class="flex-1 flex items-center justify-center gap-2 py-3 px-4 rounded-xl md:rounded-full font-bold text-base transition-all duration-300"
              :class="activeTab === 'disc' ? 'bg-orange-500 text-white shadow-md transform scale-[1.02]' : 'text-slate-500 hover:bg-white hover:text-slate-800'"
            >
              <el-icon :size="18"><DataBoard /></el-icon> Bài Test DISC
            </button>
            <button 
              @click="setTab('payment')"
              class="flex-1 flex items-center justify-center gap-2 py-3 px-4 rounded-xl md:rounded-full font-bold text-base transition-all duration-300"
              :class="activeTab === 'payment' ? 'bg-green-600 text-white shadow-md transform scale-[1.02]' : 'text-slate-500 hover:bg-white hover:text-slate-800'"
            >
              <el-icon :size="18"><Wallet /></el-icon> Thanh toán & Lớp học
            </button>
          </div>

          <div v-show="activeTab === 'general'" class="custom-accordion animate-fade-in">
            <el-collapse v-model="activeNames" accordion>
              
              <el-collapse-item name="1">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-blue-50 text-[#0047AB] flex items-center justify-center shrink-0"><el-icon><User /></el-icon></div>
                    1. Tôi có cần tạo tài khoản để làm bài test không?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  <strong class="text-slate-800">Có, đây là bước bắt buộc.</strong> Tài khoản đóng vai trò như một hồ sơ học tập cá nhân của bạn trên Goalin. Việc đăng ký giúp hệ thống lưu trữ vĩnh viễn kết quả DISC, theo dõi lịch sử làm bài để đánh giá sự thay đổi tính cách theo thời gian, đồng thời là cơ sở để chúng tôi đối chiếu quyền tham gia các lớp định hướng trực tuyến của bạn.
                </div>
              </el-collapse-item>

              <el-collapse-item name="2">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-blue-50 text-[#0047AB] flex items-center justify-center shrink-0"><el-icon><Key /></el-icon></div>
                    2. Tôi quên mật khẩu thì phải làm sao?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  Bạn đừng lo lắng. Tại màn hình Đăng nhập, hãy nhấn vào dòng chữ "Quên mật khẩu" và nhập địa chỉ Email bạn đã dùng để đăng ký. Hệ thống sẽ tự động gửi một đường dẫn (link) đặt lại mật khẩu an toàn vào hộp thư của bạn. <br>
                  <span class="text-[#E3342F] font-bold mt-2 inline-block">Lưu ý:</span> Đường dẫn này chỉ có hiệu lực trong vòng 15 phút để đảm bảo tính bảo mật.
                </div>
              </el-collapse-item>

              <el-collapse-item name="3">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-blue-50 text-[#0047AB] flex items-center justify-center shrink-0"><el-icon><Connection /></el-icon></div>
                    3. Hệ thống hỗ trợ những phương thức đăng nhập nào?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2 space-y-2">
                  Hệ thống Goalin hiện đang hỗ trợ 2 phương thức đăng nhập an toàn và tiện lợi:
                  <ul class="list-disc pl-5 mt-2 space-y-1">
                    <li><strong class="text-slate-800">Đăng nhập tiêu chuẩn:</strong> Đăng ký và đăng nhập bằng địa chỉ Email cá nhân cùng Mật khẩu do bạn tự thiết lập.</li>
                    <li><strong class="text-[#0047AB]">Đăng nhập nhanh bằng Google:</strong> Nhằm tiết kiệm thời gian, bạn có thể sử dụng tính năng đăng nhập một chạm (Google SSO). Hệ thống sẽ tự động đồng bộ tài khoản Google của bạn mà không cần điền form đăng ký thủ công.</li>
                  </ul>
                  <span class="text-slate-500 italic text-sm mt-2 inline-block">*Lưu ý: Để đảm bảo tính bảo mật và đồng nhất dữ liệu học tập, hiện tại Goalin không hỗ trợ đăng nhập thông qua mạng xã hội Facebook.</span>
                </div>
              </el-collapse-item>

              <el-collapse-item name="4">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-blue-50 text-[#0047AB] flex items-center justify-center shrink-0"><el-icon><Message /></el-icon></div>
                    4. Tôi có thể thay đổi địa chỉ Email đã đăng ký không?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  Vì Email là định danh duy nhất (Unique ID) gắn liền với lịch sử thanh toán và kết quả DISC, <strong class="text-slate-800">bạn không thể tự ý thay đổi Email</strong> trong phần cài đặt. Nếu bạn mất quyền truy cập vào Email cũ, vui lòng gửi yêu cầu xác minh danh tính về bộ phận CSKH để được hỗ trợ chuyển đổi dữ liệu sang tài khoản mới.
                </div>
              </el-collapse-item>

              <el-collapse-item name="5">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-red-50 text-red-500 flex items-center justify-center shrink-0"><el-icon><Warning /></el-icon></div>
                    5. Tôi có thể dùng chung tài khoản với bạn bè để tiết kiệm chi phí không?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  <strong class="text-[#E3342F]">Tuyệt đối không.</strong> Mỗi tài khoản gắn liền với một kết quả phân tích tính cách DISC duy nhất. Việc dùng chung tài khoản sẽ làm sai lệch dữ liệu phân tích, dẫn đến việc hệ thống và giảng viên đưa ra những lời khuyên định hướng nghề nghiệp hoàn toàn sai lệch cho bạn. Ngoài ra, hệ thống không cho phép đăng nhập cùng lúc trên nhiều thiết bị trong thời gian diễn ra lớp học.
                </div>
              </el-collapse-item>

              <el-collapse-item name="6">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-blue-50 text-[#0047AB] flex items-center justify-center shrink-0"><el-icon><Delete /></el-icon></div>
                    6. Làm thế nào để tôi xóa hoàn toàn tài khoản và dữ liệu của mình?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  Goalin tôn trọng quyền riêng tư của bạn. Nếu bạn không muốn tiếp tục sử dụng dịch vụ, bạn có thể truy cập mục "Cài đặt tài khoản" và chọn "Yêu cầu xóa tài khoản". Toàn bộ dữ liệu cá nhân, bao gồm kết quả DISC và lịch sử học tập, sẽ được xóa bỏ vĩnh viễn khỏi máy chủ của chúng tôi sau 30 ngày.
                </div>
              </el-collapse-item>

              <el-collapse-item name="7">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-blue-50 text-[#0047AB] flex items-center justify-center shrink-0"><el-icon><Postcard /></el-icon></div>
                    7. Tại sao tôi đăng ký nhưng không nhận được email kích hoạt?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  Thông thường email kích hoạt sẽ đến trong vòng 1-2 phút. Nếu bạn không thấy, vui lòng <strong class="text-slate-800">kiểm tra kỹ thư mục Spam (Thư rác) hoặc Promotions (Quảng cáo)</strong>. Nếu vẫn không có, hãy nhấn nút "Gửi lại mã kích hoạt" trên màn hình hoặc đảm bảo rằng bạn đã nhập đúng chính tả địa chỉ email của mình.
                </div>
              </el-collapse-item>
            </el-collapse>
          </div>

          <div v-show="activeTab === 'disc'" class="custom-accordion animate-fade-in">
            <el-collapse v-model="activeNames" accordion>
              
              <el-collapse-item name="1">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-orange-50 text-orange-500 flex items-center justify-center shrink-0"><el-icon><Aim /></el-icon></div>
                    1. Bài Test DISC này có chính xác không?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  Bài test của Goalin được xây dựng chặt chẽ dựa trên lý thuyết hành vi DISC chuẩn quốc tế, đã được kiểm chứng bởi hàng triệu người dùng toàn cầu. Thuật toán của chúng tôi phân tích các phản xạ tự nhiên của bạn để đưa ra kết quả sát nhất với thực tế. Tuy nhiên, kết quả này là "bức tranh" phản ánh xu hướng hành vi của bạn <strong class="text-slate-800">tại thời điểm hiện tại và môi trường hiện tại</strong>, mang tính chất định hướng chứ không phải là một "nhãn dán" cố định cả đời.
                </div>
              </el-collapse-item>

              <el-collapse-item name="2">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-orange-50 text-orange-500 flex items-center justify-center shrink-0"><el-icon><Refresh /></el-icon></div>
                    2. Tôi có thể làm lại bài test nhiều lần không?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  <strong class="text-slate-800">Có.</strong> Con người luôn phát triển và thay đổi khi tiếp xúc với môi trường làm việc hoặc học tập mới. Các chuyên gia tâm lý khuyến nghị bạn nên <strong class="text-[#0047AB]">thực hiện lại bài test sau mỗi 3 đến 6 tháng</strong>, hoặc khi bạn đứng trước một ngã rẽ quan trọng trong sự nghiệp để xem xu hướng tính cách của mình đã dịch chuyển như thế nào.
                </div>
              </el-collapse-item>

              <el-collapse-item name="3">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-orange-50 text-orange-500 flex items-center justify-center shrink-0"><el-icon><Trophy /></el-icon></div>
                    3. Sự khác biệt giữa kết quả DISC miễn phí và bản trả phí là gì?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2 space-y-3">
                  <p><strong class="text-[#0047AB]">Bản miễn phí:</strong> Cung cấp cho bạn cái nhìn tổng quan nhất, cho biết bạn thuộc nhóm tính cách thống trị nào (D, I, S, hay C) và một vài đặc điểm cơ bản.</p>
                  <p><strong class="text-orange-500">Bản phân tích chi tiết (Trả phí):</strong> Là một báo cáo chuyên sâu. Nó mổ xẻ các điểm mạnh/điểm yếu ẩn sâu, rủi ro khi gặp áp lực (stress), môi trường làm việc lý tưởng, và quan trọng nhất là <strong class="text-slate-800">gợi ý các lộ trình nghề nghiệp (ngành học) phù hợp nhất</strong> với tố chất bẩm sinh của bạn.</p>
                </div>
              </el-collapse-item>

              <el-collapse-item name="4">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-orange-50 text-orange-500 flex items-center justify-center shrink-0"><el-icon><DocumentChecked /></el-icon></div>
                    4. Tôi đang làm bài test nhưng bận việc đột xuất thì có bị mất kết quả không?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  <strong class="text-slate-800">Không.</strong> Goalin được trang bị tính năng <strong class="text-[#0047AB]">Lưu nháp (Draft) tự động</strong>. Nếu bạn vô tình đóng trình duyệt hoặc mất mạng, toàn bộ các câu trả lời trước đó của bạn đã được lưu lại. Lần tới khi đăng nhập, bạn chỉ cần nhấn "Tiếp tục làm bài" để làm tiếp từ đúng câu hỏi bạn đang dừng lại.
                </div>
              </el-collapse-item>

              <el-collapse-item name="5">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-orange-50 text-orange-500 flex items-center justify-center shrink-0"><el-icon><Timer /></el-icon></div>
                    5. Tôi nên làm bài test trong bao lâu và trong trạng thái như thế nào?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  Bài test có độ dài vừa phải, thường mất khoảng <strong class="text-slate-800">10 đến 15 phút</strong> để hoàn thành. Bí quyết để có kết quả chính xác nhất là: Hãy làm bài trong một không gian yên tĩnh, và <strong class="text-[#E3342F]">chọn đáp án xuất hiện đầu tiên trong đầu bạn</strong>. Đừng suy nghĩ quá lâu hay cố gắng chọn đáp án mà bạn "muốn trở thành", hãy chọn đáp án phản ánh đúng con người thật của bạn.
                </div>
              </el-collapse-item>

              <el-collapse-item name="6">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-orange-50 text-orange-500 flex items-center justify-center shrink-0"><el-icon><View /></el-icon></div>
                    6. Giảng viên có biết chi tiết bài test DISC của tôi không?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  Để bảo vệ quyền riêng tư, Giảng viên <strong class="text-slate-800">chỉ nhìn thấy nhóm tính cách cốt lõi</strong> (Ví dụ: Bạn là người nhóm I). Dựa vào thông tin cơ bản này, giảng viên sẽ biết cách điều chỉnh phương pháp giao tiếp trong lớp cho phù hợp với bạn. Các phân tích tâm lý sâu sắc trong báo cáo chi tiết chỉ có duy nhất bạn được quyền xem.
                </div>
              </el-collapse-item>

              <el-collapse-item name="7">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-orange-50 text-orange-500 flex items-center justify-center shrink-0"><el-icon><Download /></el-icon></div>
                    7. Tôi có thể tải báo cáo DISC về máy tính để gửi cho nhà tuyển dụng không?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  <strong class="text-slate-800">Có.</strong> Sau khi mở khóa báo cáo chi tiết, hệ thống cung cấp tính năng Xuất file PDF. Bạn có thể tải toàn bộ tài liệu này về máy tính cá nhân để lưu trữ, in ấn hoặc đính kèm vào hồ sơ xin việc (CV) để tạo ấn tượng chuyên nghiệp với nhà tuyển dụng.
                </div>
              </el-collapse-item>

            </el-collapse>
          </div>

          <div v-show="activeTab === 'payment'" class="custom-accordion animate-fade-in">
            <el-collapse v-model="activeNames" accordion>
              
              <el-collapse-item name="1">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-green-50 text-green-600 flex items-center justify-center shrink-0"><el-icon><Lock /></el-icon></div>
                    1. Tại sao tôi bị mất chỗ dù đã chọn lớp?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  Goalin áp dụng cơ chế <strong class="text-[#0047AB]">Khóa chỗ thông minh (Lock-seat)</strong>. Ngay khi bạn bấm chọn lớp và chuyển sang màn hình thanh toán, hệ thống sẽ "đóng băng" suất học đó cho riêng bạn trong <strong class="text-[#E3342F] font-black">đúng 05 phút</strong>. Đây là thời gian vàng để bạn thao tác chuyển khoản. Nếu đồng hồ đếm ngược kết thúc mà giao dịch chưa hoàn tất, hệ thống bắt buộc phải giải phóng suất học để nhường cơ hội cho người khác.
                </div>
              </el-collapse-item>

              <el-collapse-item name="2">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-green-50 text-green-600 flex items-center justify-center shrink-0"><el-icon><Money /></el-icon></div>
                    2. Tôi đã thanh toán bị trừ tiền nhưng không nhận được email vé mời?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  Trường hợp này rất hiếm khi xảy ra nhưng có thể đến do độ trễ của mạng viễn thông. Trước tiên, vui lòng kiểm tra kỹ hộp thư Spam/Junk. Nếu sau 15 phút vẫn chưa nhận được thư, hãy gọi ngay cho Hotline hỗ trợ khẩn cấp của chúng tôi, cung cấp số điện thoại hoặc mã giao dịch ngân hàng. Office Staff sẽ đối soát ngay lập tức và gửi lại vé thủ công cho bạn. <br>
                  <span class="text-[#E3342F] font-bold mt-2 inline-block">Tiền của bạn luôn được đảm bảo an toàn 100%.</span>
                </div>
              </el-collapse-item>

              <el-collapse-item name="3">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-green-50 text-green-600 flex items-center justify-center shrink-0"><el-icon><Wallet /></el-icon></div>
                    3. Tôi có thể thanh toán bằng những hình thức nào?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  Nền tảng Goalin tích hợp cổng thanh toán an toàn VnPAY. Bạn có thể linh hoạt sử dụng:
                  <ul class="list-disc pl-5 mt-2 space-y-1">
                    <li>Quét mã QR qua ứng dụng Mobile Banking của hơn 40 ngân hàng.</li>
                    <li>Thẻ ATM nội địa (đã đăng ký Internet Banking).</li>
                    <li>Thẻ tín dụng/ghi nợ quốc tế (Visa, Mastercard, JCB).</li>
                    <li>Ví điện tử VnPAY.</li>
                  </ul>
                </div>
              </el-collapse-item>

              <el-collapse-item name="4">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-green-50 text-green-600 flex items-center justify-center shrink-0"><el-icon><CircleCheckFilled /></el-icon></div>
                    4. Điều gì xảy ra nếu lớp học có quá ít học viên hoặc giảng viên gặp sự cố đột xuất?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  Tại Goalin, chúng tôi <strong class="text-green-600">cam kết 100% lịch học diễn ra đúng như dự kiến</strong>. Bạn không cần lo lắng về việc lớp bị hủy do thiếu người hay vắng thầy. Nếu giảng viên phụ trách gặp sự cố bất khả kháng, hệ thống tự động của Goalin sẽ ngay lập tức điều phối một chuyên gia có cùng trình độ thay thế. Lớp học của bạn sẽ luôn được diễn ra xuyên suốt và chất lượng.
                </div>
              </el-collapse-item>

              <el-collapse-item name="5">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-green-50 text-green-600 flex items-center justify-center shrink-0"><el-icon><Switch /></el-icon></div>
                    5. Tôi muốn đổi lịch học sang ngày khác hoặc nhượng vé cho bạn bè có được không?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2 space-y-3">
                  <p><strong class="text-slate-800">Nhượng vé:</strong> Vé tham gia định hướng được gắn chặt với hồ sơ DISC cá nhân của bạn, do đó <strong class="text-[#E3342F]">không thể chuyển nhượng</strong> cho người khác.</p>
                  <p><strong class="text-slate-800">Đổi lịch:</strong> Bạn không thể tự thao tác đổi lịch trên web. Tuy nhiên, nếu có việc đột xuất, hãy liên hệ Hotline CSKH <strong class="text-[#0047AB]">trước 24 tiếng</strong> khi lớp bắt đầu. Chúng tôi sẽ hỗ trợ bảo lưu học phí và chuyển bạn sang một khung giờ khác phù hợp hơn.</p>
                </div>
              </el-collapse-item>

              <el-collapse-item name="6">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-green-50 text-green-600 flex items-center justify-center shrink-0"><el-icon><VideoCamera /></el-icon></div>
                    6. Làm thế nào để tôi vào phòng học trực tuyến khi đến giờ?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  Rất đơn giản. Trước giờ học 15 phút, bạn có thể:
                  <ul class="list-disc pl-5 mt-2 space-y-2">
                    <li>Nhấp vào đường link phòng học (Google Meet/Zoom) được gửi trong Email xác nhận ban đầu.</li>
                    <li>Hoặc đăng nhập vào Goalin, truy cập mục <strong>"Lịch học của tôi" (My Schedule)</strong> và nhấn nút <strong class="text-green-600">"Vào Lớp"</strong> đang sáng đèn.</li>
                  </ul>
                </div>
              </el-collapse-item>

              <el-collapse-item name="7">
                <template #title>
                  <div class="flex items-center gap-3 text-lg md:text-xl font-bold text-slate-800 leading-snug">
                    <div class="w-10 h-10 rounded-full bg-green-50 text-green-600 flex items-center justify-center shrink-0"><el-icon><RefreshLeft /></el-icon></div>
                    7. Quy trình hoàn tiền (Refund) mất bao lâu nếu xảy ra lỗi hệ thống?
                  </div>
                </template>
                <div class="text-base md:text-lg text-slate-600 leading-relaxed pl-2 md:pl-12 pt-2">
                  Trong trường hợp phát sinh giao dịch lỗi (đã trừ tiền ngân hàng nhưng quá 5 phút giữ chỗ nên hệ thống báo thất bại), Goalin sẽ tự động kích hoạt quy trình đối soát với cổng VnPAY. Tiền sẽ được hoàn trả tự động về đúng tài khoản gốc của bạn trong vòng <strong class="text-[#0047AB]">3 đến 5 ngày làm việc</strong>, tuân thủ đúng quy định về thanh toán điện tử của Ngân hàng Nhà nước.
                </div>
              </el-collapse-item>

            </el-collapse>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Hiệu ứng Intro */
.fade-fast-enter-active,
.fade-fast-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}
.fade-fast-enter-from,
.fade-fast-leave-to {
  opacity: 0;
  transform: scale(0.95);
}

/* Hiệu ứng Fade In khi chuyển Tab */
.animate-fade-in {
  animation: fadeIn 0.4s ease-out forwards;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Custom Element Plus Collapse (Đập đi xây lại giao diện Accordion) */
.custom-accordion :deep(.el-collapse) {
  border: none;
}
.custom-accordion :deep(.el-collapse-item) {
  margin-bottom: 16px;
  background: white;
  border-radius: 16px;
  border: 1px solid #f1f5f9; /* slate-100 */
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  transition: all 0.3s ease;
}
.custom-accordion :deep(.el-collapse-item:hover) {
  border-color: #e2e8f0;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
}
.custom-accordion :deep(.el-collapse-item__header) {
  border: none;
  background: transparent;
  padding: 16px 20px;
  height: auto;
  line-height: 1.4;
}
.custom-accordion :deep(.el-collapse-item__wrap) {
  border: none;
  background: transparent;
}
.custom-accordion :deep(.el-collapse-item__content) {
  padding: 0 20px 24px 20px;
}
.custom-accordion :deep(.el-collapse-item__arrow) {
  font-size: 20px;
  color: #64748b; /* slate-500 */
  margin-left: 16px;
}
.custom-accordion :deep(.el-collapse-item.is-active .el-collapse-item__arrow) {
  color: #0047AB;
}
</style>
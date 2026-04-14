<template>
  <div class="page p-4 md:p-8 max-w-[1600px] mx-auto hide-scrollbar">
    <div class="mb-6 flex items-center gap-4">
      <el-button
        circle
        @click="handleBack"
        class="!bg-white hover:!bg-slate-100 border-slate-200 shadow-sm hover-lift"
      >
        <span class="text-xl">←</span>
      </el-button>
      <div>
        <h1 class="text-2xl font-black text-slate-800">
          {{
            store.isCoursePassed
              ? "🎉 Đã hoàn thành khóa học"
              : store.isCoursePending
                ? "⏳ Đang chờ chấm điểm"
                : "Đang học: Khóa học ID #" + courseId
          }}
          {{
            store.isCoursePassed
              ? "🎉 Đã hoàn thành khóa học"
              : "Đang học: " + courseTitle
          }}
        </h1>
        <p class="text-slate-500 text-sm">
          {{
            store.isCoursePassed
              ? "Bạn đã vượt qua bài kiểm tra năng lực xuất sắc!"
              : store.isCoursePending
                ? "Vui lòng chờ chuyên gia trả kết quả."
                : "Hoàn thành 100% tiến độ để mở khóa bài thi."
          }}
          {{
            store.isCoursePassed
              ? "Bạn đã vượt qua bài kiểm tra năng lực xuất sắc!"
              : "Hoàn thành 100% tiến độ để mở khóa bài thi."
          }}
        </p>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8 overflow-hidden">
      <div class="lg:col-span-2 w-full max-w-full min-w-0 flex flex-col gap-6">
        
        <div class="w-full break-words whitespace-pre-wrap overflow-hidden bg-white rounded-3xl shadow-sm border border-slate-100">
          <LessonPlayer
            :lesson="currentLesson"
            :completion-condition="courseCompletionCondition"
            @complete="handleManualNext"
            @auto-complete="handleAutoCompleteSilently"
            @auto-next="handleAutoNextStep"
          />
        </div>

        <div
          v-if="currentLesson && (currentLesson.attachmentUrl || currentLesson.documentUrl)"
          class="bg-white p-5 md:p-6 rounded-3xl shadow-sm border border-blue-100 flex flex-col md:flex-row items-start md:items-center justify-between gap-4 relative overflow-hidden"
        >
          <div class="absolute -right-6 -top-6 text-9xl opacity-5 pointer-events-none">📄</div>
          
          <div class="flex items-center gap-4 relative z-10">
            <div class="w-14 h-14 shrink-0 rounded-2xl bg-blue-50 text-blue-600 flex items-center justify-center text-2xl border border-blue-100 shadow-inner">
              📎
            </div>
            <div>
              <h4 class="font-bold text-slate-800 text-lg mb-0.5">Tài liệu đính kèm bài giảng</h4>
              <p class="text-sm text-slate-500 font-medium">Slide bài giảng, biểu mẫu, file Excel/PDF...</p>
            </div>
          </div>

          <button
            @click="handleDownloadAttachment(currentLesson.attachmentUrl || currentLesson.documentUrl, currentLesson.title)"
            class="w-full md:w-auto px-6 py-3 bg-blue-600 hover:bg-blue-700 text-white font-bold rounded-xl transition-all shadow-md hover:shadow-lg flex items-center justify-center gap-2 relative z-10 group cursor-pointer"
          >
            <span class="text-xl group-hover:-translate-y-1 transition-transform">📥</span> 
            Tải Xuống Ngay
          </button>
        </div>

      </div>

      <div class="flex flex-col gap-6 w-full min-w-0">
        
        <div
          v-if="store.isCoursePassed"
          class="bg-white p-8 rounded-3xl shadow-sm border border-emerald-200 order-first text-center relative overflow-hidden"
        >
          <div class="text-6xl mb-4 relative z-10 animate-bounce">🎉</div>
          <h3 class="font-black text-emerald-600 text-2xl mb-2 relative z-10 uppercase tracking-tight">
            CHÚC MỪNG BẠN!
          </h3>
          <p class="text-slate-600 text-sm mb-8 relative z-10 font-medium px-4">
            Bạn đã vượt qua bài kiểm tra và hoàn thành xuất sắc khóa học này.
            Chứng nhận đã được cấp vào tủ của bạn!
          </p>

          <div class="flex flex-col gap-3 relative z-10 w-full max-w-sm mx-auto">
            <button
              class="w-full h-12 rounded-xl font-bold shadow-md bg-orange-500 hover:bg-orange-600 text-white transition-all flex items-center justify-center disabled:opacity-70 disabled:cursor-not-allowed"
              @click="handleViewCertificate"
              :disabled="isViewingCert"
            >
              <span v-if="isViewingCert" class="animate-spin mr-2 text-xl">⏳</span>
              <span v-else class="mr-2 text-lg">👁️</span>
              {{ isViewingCert ? 'ĐANG TẠO CHỨNG CHỈ...' : 'XEM CHỨNG CHỈ CỦA BẠN' }}
            </button>

            <button
              class="w-full h-12 rounded-xl font-bold bg-white border-2 border-emerald-500 text-emerald-600 hover:bg-emerald-50 transition-all flex items-center justify-center disabled:opacity-50 disabled:cursor-not-allowed"
              @click="router.push({ name: 'AffiliateCourses' })"
              :disabled="isViewingCert"
            >
              Học khóa học tiếp theo
            </button>
          </div>
        </div>

        <LessonSidebar
          :lessons="store.lessonProgresses"
          :current-lesson="currentLesson"
          :is-all-completed="isAllCompleted"
          :is-course-passed="store.isCoursePassed"
          :is-course-pending="store.isCoursePending"
          @select-lesson="selectLesson"
          @start-quiz="handleStartQuiz"
        />

      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useLmsAffiliateStore } from "@/modules/lms_affiliate/stores/lms_affiliate.store";
import { ElMessage, ElMessageBox } from "element-plus";
import LessonPlayer from "../components/LessonPlayer.vue";
import LessonSidebar from "../components/LessonSidebar.vue";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { lmsAffiliateService } from '@/modules/lms_affiliate/services/lms_affiliate.service';

const route = useRoute();
const router = useRouter();
const store = useLmsAffiliateStore();
const courseId = Number(route.params.id);
const currentLesson = ref<any>(null);


// 2. Khai báo biến
const authStore = useAuthStore();
const isViewingCert = ref(false);


// Hàm ép trình duyệt tải file trực tiếp và TỰ ĐẶT TÊN FILE
const handleDownloadAttachment = (url: string, lessonTitle: string) => {
  if (!url) return;

  // 1. Xử lý tên bài giảng thành tên file chuẩn (Không dấu, không khoảng trắng)
  // VD: "Bài 1: Giới thiệu" -> "Tai_lieu_Bai_1_Gioi_thieu"
  let safeTitle = "Tai_lieu_Bai_giang";
  if (lessonTitle) {
    safeTitle = "Tai_lieu_" + lessonTitle
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "") // Xóa dấu tiếng Việt
      .replace(/[^a-zA-Z0-9]/g, "_")  // Đổi ký tự đặc biệt thành dấu gạch dưới
      .replace(/_+/g, "_")            // Xóa dấu gạch dưới thừa
      .replace(/^_|_$/g, "");         // Cắt dấu gạch ở hai đầu
  }

  const fileExtension = url.split('.').pop()?.split('?')[0] || 'pdf';
  const fullFileName = `${safeTitle}.${fileExtension}`;

  // 2. PHÉP THUẬT CLOUDINARY: Chèn cờ fl_attachment:tên_file vào URL
  if (url.includes("cloudinary.com") && url.includes("/upload/")) {
    // Cloudinary sẽ tự động lấy tên này làm tên file tải xuống
    const downloadUrl = url.replace("/upload/", `/upload/fl_attachment:${safeTitle}/`);
    window.location.href = downloadUrl; 
    return;
  }
  
  // 3. Backup cho các link máy chủ khác
  const link = document.createElement("a");
  link.href = url;
  link.download = fullFileName; 
  link.target = "_blank";
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
};

// 3. Hàm xử lý MỞ PDF TRONG TAB MỚI (Đã tích hợp Auto-Polling)
const handleViewCertificate = async () => {
  const userId = authStore.user?.id;
  if (!userId) {
    ElMessage.error("Mất phiên đăng nhập, vui lòng F5 tải lại trang!");
    return;
  }

  isViewingCert.value = true;
  let maxRetries = 6; // Thử hỏi Server tối đa 6 lần (khoảng 18 giây chờ)
  let foundPdf = false;

  try {
    while (maxRetries > 0 && !foundPdf) {
      const res: any = await lmsAffiliateService.getMyCertificates(userId);
      const certs = res.result || res.data || [];
      const cert = certs.find((c: any) => c.courseId === courseId);

      if (!cert) {
        ElMessage.warning("Hệ thống đang khởi tạo chứng chỉ, vui lòng thử lại sau ít phút!");
        isViewingCert.value = false;
        return;
      }

      // 🌟 1. NẾU SERVER ĐÃ VẼ VÀ UPLOAD XONG (Link PDF đã có)
      if (cert.pdfUrl || cert.pdf_url) {
        window.open(cert.pdfUrl || cert.pdf_url, '_blank');
        foundPdf = true;
        break; // Thoát vòng lặp ngay lập tức
      } 
      // 🌟 2. NẾU SERVER VẪN ĐANG VẼ NGẦM (Link PDF đang rỗng)
      else {
        // Chỉ thông báo lần đầu tiên lọt vào vòng lặp
        if (maxRetries === 6) {
          ElMessage.warning("Hệ thống đang in phôi và đóng dấu. Đang tự động mở...");
        }
        
        // Cho Frontend ngủ 3 giây rồi mới gọi API hỏi lại Server
        await new Promise(resolve => setTimeout(resolve, 3000));
        maxRetries--;
      }
    }

    // Nếu hỏi 6 lần (18 giây) mà vẫn chưa có File
    if (!foundPdf) {
       ElMessage.error("Hệ thống đang bận. Bạn vui lòng quay lại Tủ chứng chỉ xem sau nhé!");
    }

  } catch (error) {
    console.error(error);
    ElMessage.error("Không thể kết nối đến máy chủ!");
  } finally {
    isViewingCert.value = false;
  }
};

// Lấy thông tin chi tiết Khóa học từ Store
const currentCourse = computed(() => {
  return store.myCourses.find((c: any) => c.id === courseId);
});

const courseTitle = computed(() => {
  return currentCourse.value
    ? currentCourse.value.title
    : `Khóa học #${courseId}`;
});

// 🌟 ĐÃ THÊM: Computed để lấy điều kiện hoàn thành (Mặc định 90% nếu không tìm thấy)
const courseCompletionCondition = computed(() => {
  if (!currentCourse.value) return 90;
  return (
    currentCourse.value.completionCondition ||
    currentCourse.value.completion_condition ||
    90
  );
});

const isAllCompleted = computed(() => {
  if (!store.lessonProgresses || store.lessonProgresses.length === 0)
    return false;
  return store.lessonProgresses.every((l: any) => l.status === "COMPLETED");
});

const selectLesson = (lesson: any) => {
  currentLesson.value = lesson;
};

const handleAutoCompleteSilently = async (lesson: any) => {
  const lessonId = lesson.id || lesson.lesson_id;

  // Chờ Backend lưu thành công rồi mới update UI
  const success = await store.completeLesson(lessonId);

  if (success) {
    // 1. Cập nhật Store (Thanh menu bên phải xanh lên)
    const index = store.lessonProgresses.findIndex(
      (l: any) => (l.id || l.lesson_id) === lessonId,
    );
    if (index !== -1) store.lessonProgresses[index].status = "COMPLETED";

    // 2. CẬP NHẬT BIẾN HIỂN THỊ (Nút bấm đổi màu ngay lập tức)
    if (
      currentLesson.value &&
      (currentLesson.value.id === lessonId ||
        currentLesson.value.lesson_id === lessonId)
    ) {
      currentLesson.value.status = "COMPLETED";
    }
  }
};

const handleAutoNextStep = () => {
  if (!currentLesson.value) return;
  const currentId = currentLesson.value.id || currentLesson.value.lesson_id;
  const currentIndex = store.lessonProgresses.findIndex(
    (l: any) => (l.id || l.lesson_id) === currentId,
  );
  if (currentIndex !== -1 && currentIndex + 1 < store.lessonProgresses.length) {
    ElMessage.success("Chuyển bài tiếp theo...");
    setTimeout(
      () => selectLesson(store.lessonProgresses[currentIndex + 1]),
      1500,
    );
  }
};

const handleManualNext = async (lesson: any) => {
  if (lesson.status !== "COMPLETED") await handleAutoCompleteSilently(lesson);
  handleAutoNextStep();
};

const handleStartQuiz = () => {
  // 🔥 CHẶN ĐỨNG HÀNH VI LÀM LẠI BÀI NẾU ĐANG CHỜ CHẤM
  if (store.isCoursePending) {
    ElMessageBox.alert(
      "Bài kiểm tra của bạn đang được chuyên gia chấm điểm. Vui lòng chờ kết quả nhé!",
      "Đang chờ duyệt",
      { type: "info" },
    );
    return;
  }

  if (!isAllCompleted.value) {
    ElMessageBox.alert(
      "Bạn cần học xong 100% video trước.",
      "Chưa đủ điều kiện",
      { type: "warning" },
    );
    return;
  }
  router.push({ name: "AffiliateQuizAttempt", params: { id: courseId } });
};

onMounted(async () => {
  // Nếu load trực tiếp từ URL chưa có data khóa học, thì gọi API lấy về để hiển thị tên & %
  if (store.myCourses.length === 0) {
    await store.fetchCourses();
  }

  await store.fetchLessonProgress(courseId);
  if (store.lessonProgresses && store.lessonProgresses.length > 0) {
    const firstLesson =
      store.lessonProgresses.find((l: any) => l.status !== "COMPLETED") ||
      store.lessonProgresses[0];
    currentLesson.value = { ...firstLesson };
  }
});

const handleBack = () => {
  router.back();
};
</script>

<style scoped>
.hide-scrollbar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
.hide-scrollbar::-webkit-scrollbar {
  display: none;
}
</style>

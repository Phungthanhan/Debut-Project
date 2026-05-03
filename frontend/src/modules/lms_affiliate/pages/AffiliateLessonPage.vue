<template>
  <div class="page p-4 md:p-8 max-w-[1600px] mx-auto hide-scrollbar overflow-x-hidden">
    
    <div class="mb-6 flex items-center gap-4 w-full">
      <el-button
        circle
        @click="handleBack"
        class="!bg-white hover:!bg-slate-100 border-slate-200 shadow-sm hover-lift shrink-0"
      >
        <span class="text-xl">←</span>
      </el-button>
      
      <div class="flex-1 min-w-0">
        <h1 class="text-xl md:text-2xl font-black text-slate-800 line-clamp-1 md:line-clamp-2 break-words">
          {{
            store.isCoursePassed
              ? "🎉 Đã hoàn thành khóa học"
              : store.isCoursePending
                ? "⏳ Đang chờ chấm điểm"
                : "Đang học: " + courseTitle
          }}
        </h1>
        <p class="text-slate-500 text-sm mt-1 line-clamp-1 md:line-clamp-2 break-words">
          {{
            store.isCoursePassed
              ? "Bạn đã vượt qua bài kiểm tra năng lực xuất sắc!"
              : store.isCoursePending
                ? "Vui lòng chờ chuyên gia trả kết quả."
                : "Hoàn thành 100% tiến độ để mở khóa bài thi."
          }}
        </p>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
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
          class="bg-white p-5 md:p-6 rounded-3xl shadow-sm border border-blue-100 flex flex-col md:flex-row items-start md:items-center justify-between gap-4 relative overflow-hidden w-full"
        >
          <div class="absolute -right-6 -top-6 text-9xl opacity-5 pointer-events-none">📄</div>
          
          <div class="flex items-center gap-4 relative z-10 flex-1 min-w-0">
            <div class="w-14 h-14 shrink-0 rounded-2xl bg-blue-50 text-blue-600 flex items-center justify-center text-2xl border border-blue-100 shadow-inner">
              📎
            </div>
            <div class="min-w-0">
              <h4 class="font-bold text-slate-800 text-lg mb-0.5 truncate">Tài liệu đính kèm bài giảng</h4>
              <p class="text-sm text-slate-500 font-medium truncate">Slide bài giảng, biểu mẫu, file Excel/PDF...</p>
            </div>
          </div>

          <button
            @click="handleDownloadAttachment(currentLesson.attachmentUrl || currentLesson.documentUrl, currentLesson.title)"
            class="w-full md:w-auto shrink-0 px-6 py-3 bg-blue-600 hover:bg-blue-700 text-white font-bold rounded-xl transition-all shadow-md hover:shadow-lg flex items-center justify-center gap-2 relative z-10 group cursor-pointer"
          >
            <span class="text-xl group-hover:-translate-y-1 transition-transform">📥</span> 
            Tải Xuống Ngay
          </button>
        </div>

      </div>

      <div class="flex flex-col gap-6 w-full min-w-0">
        
        <div
          v-if="store.isCoursePassed"
          class="bg-white p-8 rounded-3xl shadow-sm border border-emerald-200 order-first text-center relative overflow-hidden w-full"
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
              class="w-full h-12 rounded-xl font-bold shadow-[0_8px_20px_-6px_rgba(79,70,229,0.4)] bg-indigo-600 hover:bg-indigo-700 hover:-translate-y-0.5 text-white transition-all flex items-center justify-center px-4"
              @click="router.push({ name: 'AffiliateQuizReview', params: { id: courseId } })"
            >
              <span class="mr-2 text-lg">📝</span>
              <span class="truncate">Xem lại bài làm & Lời phê</span>
            </button>

          

            <button
              class="w-full h-12 rounded-xl font-bold shadow-md bg-orange-500 hover:bg-orange-600 text-white transition-all flex items-center justify-center disabled:opacity-70 disabled:cursor-not-allowed px-4 mt-2"
              @click="handleViewCertificate"
              :disabled="isViewingCert"
            >
              <span v-if="isViewingCert" class="animate-spin mr-2 text-xl">⏳</span>
              <span v-else class="mr-2 text-lg">👁️</span>
              <span class="truncate">{{ isViewingCert ? 'ĐANG TẠO CHỨNG CHỈ...' : 'XEM CHỨNG CHỈ CỦA BẠN' }}</span>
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

    <div class="mt-20 pt-8 relative z-0 w-full">
      <div class="absolute inset-x-0 top-11 h-px border-t-2 border-dashed border-slate-300 -z-10"></div>
      
      <div class="flex justify-center mb-8 relative z-0">
        <div class="bg-white px-8 py-2.5 rounded-full border-2 border-indigo-200 shadow-sm flex items-center gap-3">
          <span class="text-2xl animate-bounce">👇</span> 
          <span class="text-indigo-600 font-black text-sm uppercase tracking-wider text-center">Khu vực Hỏi đáp</span>
        </div>
      </div>

      <div class="w-full bg-gradient-to-b from-indigo-50/30 to-white rounded-[24px] p-1 shadow-sm border border-slate-200 relative z-0">
        <LessonComments v-if="currentLesson" :lesson-id="currentLesson.id || currentLesson.lesson_id" />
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
import LessonComments from "../components/LessonComments.vue"; 
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { lmsAffiliateService } from '@/modules/lms_affiliate/services/lms_affiliate.service';

const route = useRoute();
const router = useRouter();
const store = useLmsAffiliateStore();
const courseId = Number(route.params.id);
const currentLesson = ref<any>(null);

const authStore = useAuthStore();
const isViewingCert = ref(false);

const handleDownloadAttachment = (url: string, lessonTitle: string) => {
  if (!url) return;

  let safeTitle = "Tai_lieu_Bai_giang";
  if (lessonTitle) {
    safeTitle = "Tai_lieu_" + lessonTitle
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "") 
      .replace(/[^a-zA-Z0-9]/g, "_")  
      .replace(/_+/g, "_")            
      .replace(/^_|_$/g, "");         
  }

  const fileExtension = url.split('.').pop()?.split('?')[0] || 'pdf';
  const fullFileName = `${safeTitle}.${fileExtension}`;

  if (url.includes("cloudinary.com") && url.includes("/upload/")) {
    const downloadUrl = url.replace("/upload/", `/upload/fl_attachment:${safeTitle}/`);
    window.location.href = downloadUrl; 
    return;
  }
  
  const link = document.createElement("a");
  link.href = url;
  link.download = fullFileName; 
  link.target = "_blank";
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
};

const handleViewCertificate = async () => {
  const userId = authStore.user?.id;
  if (!userId) {
    ElMessage.error("Mất phiên đăng nhập, vui lòng F5 tải lại trang!");
    return;
  }

  isViewingCert.value = true;
  let maxRetries = 15; 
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

      if (cert.pdfUrl || cert.pdf_url) {
        window.open(cert.pdfUrl || cert.pdf_url, '_blank');
        foundPdf = true;
        break; 
      } 
      else {
        if (maxRetries === 15) {
          ElMessage.warning("Hệ thống đang in phôi và đóng dấu. Vui lòng không đóng trang này...");
        } else if (maxRetries === 8) {
          ElMessage.info("Tiến trình đang mất nhiều thời gian hơn bình thường, xin vui lòng đợi...");
        }
        
        await new Promise(resolve => setTimeout(resolve, 3000));
        maxRetries--;
      }
    }

    if (!foundPdf) {
       ElMessage.error("Hệ thống đang quá tải. Bạn vui lòng quay lại Tủ chứng chỉ xem sau nhé!");
    }

  } catch (error) {
    console.error(error);
    ElMessage.error("Không thể kết nối đến máy chủ!");
  } finally {
    isViewingCert.value = false;
  }
};

const currentCourse = computed(() => {
  return store.myCourses.find((c: any) => c.id === courseId);
});

const courseTitle = computed(() => {
  return currentCourse.value
    ? currentCourse.value.title
    : `Khóa học #${courseId}`;
});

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

  const success = await store.completeLesson(lessonId);

  if (success) {
    const index = store.lessonProgresses.findIndex(
      (l: any) => (l.id || l.lesson_id) === lessonId,
    );
    if (index !== -1) store.lessonProgresses[index].status = "COMPLETED";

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
  if (store.isCoursePending) {
    ElMessageBox.alert(
      "Bài kiểm tra của bạn đang được chuyên gia chấm điểm. Vui lòng chờ kết quả nhé!",
      "Đang chờ duyệt",
      { type: "info" },
    );
    return;
  }

  // 🌟 CHẶN LÀM LẠI: Bảo vệ Ngân hàng đề thi
  if (store.isCoursePassed) {
    ElMessage.success("Bạn đã hoàn thành xuất sắc bài thi này rồi!");
    return;
  }

  /* =========================================================================
     🔮 BACKUP TƯƠNG LAI: LOGIC CHỨC NĂNG ÔN TẬP (COMMENT LẠI CHỜ NGÀY DÙNG)
     =========================================================================
  if (store.isCoursePassed) {
    ElMessageBox.confirm(
      "Bạn đã đỗ khóa học này. Bạn có muốn làm bài ôn tập không? (Bản ôn tập sẽ không lưu tự luận và không tính điểm lại)",
      "Làm bài ôn tập",
      { confirmButtonText: "Ôn tập ngay", cancelButtonText: "Hủy", type: "info" }
    ).then(() => {
      router.push({ name: "AffiliateQuizAttempt", params: { id: courseId } });
    }).catch(() => {});
    return;
  }
  ========================================================================= */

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
  // Thay vì dùng router.back() dễ dính bẫy lịch sử lặp vòng
  // Chuyển thẳng về đích một cách dứt khoát:
  router.push({ name: 'AffiliateCourses' }); 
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
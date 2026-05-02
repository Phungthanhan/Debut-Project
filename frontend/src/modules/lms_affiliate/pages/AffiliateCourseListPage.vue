<template>
  <div class="page p-4 md:p-8 max-w-7xl mx-auto space-y-10 hide-scrollbar">
    
    <div class="relative overflow-hidden rounded-[24px] bg-gradient-to-br from-slate-900 via-indigo-900 to-blue-900 p-8 md:p-12 text-white shadow-xl transition-all hover:shadow-2xl">
      <div class="relative z-10">
        <div class="inline-block bg-white/10 backdrop-blur-md px-4 py-1.5 rounded-full text-xs font-bold uppercase tracking-widest mb-4 border border-white/20 text-indigo-200">
          Hệ thống đào tạo
        </div>
        <h1 class="text-3xl md:text-5xl font-black mb-4 tracking-tight">
          Lộ Trình Trở Thành Chuyên Gia
        </h1>
        <p class="text-indigo-200 max-w-2xl text-base md:text-lg leading-relaxed">
          Hoàn thành các khóa học theo thứ tự để mở khóa toàn bộ đặc quyền
          Affiliate. Chinh phục từng bài giảng để gia tăng doanh thu của bạn!
        </p>
      </div>

      <div class="absolute top-0 right-0 -translate-y-12 translate-x-12 w-80 h-80 bg-blue-500 opacity-20 rounded-full blur-3xl pointer-events-none"></div>
      <div class="absolute bottom-0 right-1/3 translate-y-1/2 w-64 h-64 bg-purple-500 opacity-20 rounded-full blur-3xl pointer-events-none"></div>
      <div class="absolute -bottom-8 -right-8 text-[12rem] opacity-10 rotate-12 pointer-events-none">🎓</div>
    </div>

    <div v-loading="lmsStore.isLoading" class="min-h-[400px] flex flex-col gap-12">
      
      <div v-if="pathCourses.length > 0">
        <div class="flex items-center justify-between mb-6">
          <h2 class="text-xl md:text-2xl font-black text-slate-800 flex items-center gap-3">
            <span class="w-2.5 h-8 bg-indigo-600 rounded-full shadow-sm"></span>
            🎯 Khóa học trong Lộ trình
          </h2>
          <span class="text-sm font-bold text-indigo-600 bg-indigo-50 px-4 py-2 rounded-xl border border-indigo-100">
            {{ pathCourses.length }} khóa
          </span>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
          <CourseCard v-for="(course, index) in pathCourses" :key="course.id" :course="course" :index="index + 1" />
        </div>
      </div>

      <div v-if="publicCourses.length > 0">
        <div class="flex items-center justify-between mb-6">
          <h2 class="text-xl md:text-2xl font-black text-slate-800 flex items-center gap-3">
            <span class="w-2.5 h-8 bg-emerald-500 rounded-full shadow-sm"></span>
            🌍 Thư viện Tự do (Public)
          </h2>
          <span class="text-sm font-bold text-emerald-600 bg-emerald-50 px-4 py-2 rounded-xl border border-emerald-100">
            {{ publicCourses.length }} khóa
          </span>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
          <CourseCard v-for="(course, index) in publicCourses" :key="course.id" :course="course" :index="index + 1" is-public />
        </div>
      </div>

      <div
        v-if="!lmsStore.isLoading && lmsStore.myCourses.length === 0"
        class="flex flex-col items-center justify-center py-20 text-center border-dashed border-2 border-slate-200 bg-slate-50/50 rounded-3xl mt-6"
      >
        <div class="text-6xl mb-4 opacity-50 grayscale">📦</div>
        <h3 class="text-xl font-bold text-slate-700 mb-2">Chưa có khóa học nào</h3>
        <p class="text-slate-500 font-medium">
          Hệ thống đang cập nhật dữ liệu. Vui lòng quay lại sau nhé!
        </p>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, computed, defineComponent, h } from "vue";
import { useRouter } from "vue-router";
import { useLmsAffiliateStore } from "@/modules/lms_affiliate/stores/lms_affiliate.store";

const lmsStore = useLmsAffiliateStore();
const router = useRouter();

onMounted(async () => {
  // 🔥 Gọi song song 2 API: Lấy danh sách khóa học VÀ Lấy lộ trình riêng của User
  await Promise.all([
    lmsStore.fetchCourses(),
    lmsStore.fetchMyLearningPath()
  ]);
});

// ==========================================
// 🌟 LOGIC CHIA 2 MẢNG DỮ LIỆU TỪ BACKEND
// ==========================================

// 1. Tạo một Set chứa ID của tất cả khóa học nằm trong LỘ TRÌNH ĐƯỢC GẮN CHO USER
const userAssignedCourseIds = computed(() => {
  const ids = new Set<number>();
  if (lmsStore.myLearningPaths && lmsStore.myLearningPaths.length > 0) {
    lmsStore.myLearningPaths.forEach((path: any) => {
      if (path.courses && Array.isArray(path.courses)) {
        path.courses.forEach((c: any) => {
          if (c.courseId) ids.add(c.courseId);
        });
      }
    });
  }
  return Array.from(ids);
});

// 2. Lọc Khóa học trong lộ trình: CHỈ LẤY những khóa có ID khớp với danh sách trên
const pathCourses = computed(() => {
  return lmsStore.myCourses.filter((c: any) => userAssignedCourseIds.value.includes(c.id));
});

// 3. Lọc Khóa học Public: Giữ nguyên logic cũ (Chỉ lấy những khóa không bị khóa vào bất kỳ lộ trình nào)
const publicCourses = computed(() => {
  return lmsStore.myCourses.filter((c: any) => c.isInPath === false || c.is_in_path === false || c.isInPath === undefined);
});


// Helper Lấy ảnh khóa học
const getCourseImage = (course: any) => {
  return course.thumbnail_url || course.thumbnailUrl || course.thumbnail || course.image_url || course.imageUrl || course.image || null;
};

// ==========================================
// 🌟 COMPONENT CON: COURSE CARD (Tránh lặp code html)
// ==========================================
const CourseCard = defineComponent({
  props: {
    course: Object,
    index: Number,
    isPublic: Boolean
  },
  setup(props) {
    return () => {
      const c = props.course as any;
      const isUnlocked = c.is_unlocked || c.isUnlocked || c.isUnlocked === undefined;
      const progressInt = parseInt(c.progress) || 0;
      const isCompleted = progressInt === 100;
      const hasImage = getCourseImage(c);

      return h('div', {
        class: `bg-white rounded-2xl flex flex-col p-0 overflow-hidden relative group border-2 transition-all duration-300 shadow-sm ${
          isUnlocked ? 'border-transparent hover:border-blue-200 hover:-translate-y-1 hover:shadow-xl' : 'border-slate-100 opacity-80'
        }`
      }, [
        // STT
        h('div', { class: 'absolute top-3 left-3 z-20 w-8 h-8 rounded-full bg-white/90 backdrop-blur-sm text-slate-800 font-black flex items-center justify-center text-sm shadow-sm border border-white/20' }, props.index),
        
        // Cờ Public (Nếu có)
        props.isPublic && isUnlocked ? h('div', { class: 'absolute top-3 right-3 bg-emerald-500 text-white text-[10px] font-black px-2.5 py-1 rounded-md shadow-md uppercase tracking-wider z-20' }, 'Tự do') : null,

        // Thumbnail
        h('div', { class: 'h-44 bg-slate-100 relative flex items-center justify-center overflow-hidden' }, [
          hasImage ? h('img', { src: hasImage, class: 'absolute inset-0 w-full h-full object-cover transition-transform duration-500 group-hover:scale-105 z-0' }) 
                   : h('div', { class: 'absolute inset-0 bg-gradient-to-br from-indigo-100 to-blue-50 transition-transform duration-500 group-hover:scale-105 z-0' }),
          
          !hasImage ? h('span', { class: 'text-6xl relative z-10 transition-transform duration-500 group-hover:scale-110 group-hover:rotate-3' }, isUnlocked ? "📘" : "📓") : null,

          // Lớp phủ Khóa
          !isUnlocked ? h('div', { class: 'absolute inset-0 bg-slate-900/50 backdrop-blur-sm flex flex-col items-center justify-center text-white z-10 transition-all' }, [
            h('div', { class: 'w-12 h-12 bg-white/20 rounded-full flex items-center justify-center mb-2 shadow-lg backdrop-blur-md' }, h('span', { class: 'text-xl' }, '🔒')),
            h('p', { class: 'text-[11px] font-extrabold uppercase tracking-widest bg-slate-900/60 px-3 py-1 rounded-full' }, 'Chưa mở khóa')
          ]) : null,

          // Lớp phủ Hoàn thành
          isCompleted && !(!isUnlocked) ? h('div', { class: `absolute ${props.isPublic ? 'top-10' : 'top-3'} right-3 bg-gradient-to-r from-emerald-400 to-teal-500 text-white text-[10px] font-black px-3 py-1.5 rounded-full shadow-lg uppercase tracking-wider z-20 flex items-center gap-1 border border-emerald-300/50` }, '✓ Hoàn thành') : null
        ]),

        // Content
        h('div', { class: 'p-5 flex-1 flex flex-col bg-white' }, [
          h('h3', { class: 'text-lg font-bold text-slate-800 mb-4 line-clamp-2 h-14 group-hover:text-blue-600 transition-colors', title: c.title }, c.title),
          
          // Thanh Tiến độ
          h('div', { class: 'mb-5 mt-auto' }, [
            h('div', { class: 'flex items-center justify-between text-xs mb-2 font-bold' }, [
              h('span', { class: !isUnlocked ? 'text-slate-400' : 'text-blue-600' }, 'Tiến độ'),
              h('span', { class: isCompleted ? 'text-emerald-500' : 'text-slate-600' }, c.progress || '0%')
            ]),
            h('div', { class: 'w-full bg-slate-100 rounded-full h-2 overflow-hidden' }, [
              h('div', {
                class: `h-full rounded-full transition-all duration-1000 ease-out ${isCompleted ? 'bg-gradient-to-r from-emerald-400 to-teal-500' : (!isUnlocked ? 'bg-slate-300' : 'bg-gradient-to-r from-blue-500 to-indigo-500')}`,
                style: { width: c.progress ? (c.progress.includes('%') ? c.progress : c.progress + '%') : '0%' }
              })
            ])
          ]),

          // Nút bấm
          isUnlocked 
            ? h('button', {
                class: `w-full rounded-xl h-12 font-bold text-sm transition-all shadow-sm flex items-center justify-center gap-2 ${isCompleted ? 'bg-teal-50 hover:bg-teal-100 text-teal-700 border border-teal-200' : 'bg-blue-600 hover:bg-blue-700 text-white border-none hover:shadow-lg hover:shadow-blue-500/30'}`,
                onClick: () => router.push({ name: 'AffiliateCourseDetail', params: { id: c.id } })
              }, [
                h('span', null, (!c.progress || progressInt === 0) ? '🚀 Bắt đầu ngay' : (isCompleted ? '🔄 Xem lại' : '▶ Tiếp tục học'))
              ])
            : h('button', { class: 'w-full rounded-xl h-12 font-bold bg-slate-50 text-slate-400 border border-slate-200 cursor-not-allowed flex items-center justify-center' }, 'Đang khóa')
        ])
      ]);
    };
  }
});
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
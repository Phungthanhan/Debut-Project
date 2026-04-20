<script setup lang="ts">
import { computed } from "vue";
import { Users, ArrowRight, Zap, CheckCircle2, BookOpen } from "lucide-vue-next";

const props = defineProps<{
  pkg: any; // Chấp nhận any để linh hoạt đọc các trường từ API
  variant: "workshop" | "course";
}>();

const emit = defineEmits(["click-detail"]);

// Định dạng tiền, nếu giá là 0 hoặc null thì hiển thị Miễn phí
const formatPrice = (price: number | null | undefined) => {
  if (price === null || price === undefined || price === 0) return "Miễn phí";
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(price);
};

const handleClick = () => {
  emit("click-detail", props.pkg.id);
};

// MAPPING DỮ LIỆU TỪ API (Hỗ trợ cả snake_case và camelCase để an toàn)
const coverImage = computed(() => {
  return props.pkg.thumbnailUrl || props.pkg.thumbnail_url || 'https://images.unsplash.com/photo-1523240795612-9a054b0db644?q=80&w=800&auto=format&fit=crop';
});

const className = computed(() => props.pkg.name || "Chưa có tên");
const description = computed(() => props.pkg.description || "Chưa có mô tả chi tiết cho gói dịch vụ này.");
const classTypeName = computed(() => props.pkg.class_type_name || props.pkg.classTypeName || "Khóa học");
const targetStudentCount = computed(() => props.pkg.target_student_count || props.pkg.targetStudentCount);
const isPopular = computed(() => props.pkg.is_popular || props.pkg.isPopular || false);

// Các trường này hiện API chưa có, nhưng vẫn giữ lại fallback để dự phòng nếu sau này API update
const difficulty = computed(() => props.pkg.difficultyLevel || props.pkg.difficulty_level);
const enrolledCount = computed(() => props.pkg.totalEnrolled || props.pkg.total_enrolled);
</script>

<template>
  <div
    v-if="variant === 'workshop'"
    class="group relative h-full cursor-pointer hover:-translate-y-3 transition-all duration-500"
    @click="handleClick"
  >
    <div class="absolute inset-0 bg-white/10 rounded-3xl backdrop-blur-md border border-white/20 shadow-xl transition-all group-hover:bg-white/20 group-hover:border-white/30 group-hover:shadow-2xl group-hover:shadow-blue-900/30"></div>

    <div class="relative flex flex-col h-full rounded-3xl overflow-hidden p-4">
      <div class="h-52 relative rounded-2xl overflow-hidden mb-4 shadow-md">
        <div class="absolute inset-0 bg-gradient-to-t from-blue-900/60 to-transparent z-10"></div>
        <img
          :src="coverImage"
          class="w-full h-full object-cover transition-transform duration-700 group-hover:scale-110"
        />
        
        <div v-if="targetStudentCount" class="absolute top-3 left-3 z-20 bg-orange-500 text-white px-3 py-1.5 rounded-xl flex flex-col items-center text-xs font-bold shadow-lg">
          <span class="text-xl leading-none font-extrabold">{{ targetStudentCount }}</span>
          <span class="text-[9px] uppercase">Slots</span>
        </div>
      </div>

      <div class="flex-1 flex flex-col text-white">
        <div class="text-[11px] uppercase tracking-wider text-orange-300 font-bold mb-3 flex items-center gap-2">
          <div class="w-2 h-2 rounded-full bg-orange-400 animate-pulse"></div>
          {{ classTypeName }}
        </div>

        <h3 class="text-2xl font-bold leading-tight mb-3 group-hover:text-orange-200 transition-colors line-clamp-2 drop-shadow-sm">
          {{ className }}
        </h3>

        <p class="text-blue-100 text-sm line-clamp-2 mb-6 opacity-90">
          {{ description }}
        </p>

        <div class="mt-auto flex items-center justify-between border-t border-white/10 pt-4">
          <div class="flex items-center gap-2 text-xs text-gray-300">
            <Users class="w-4 h-4 text-purple-400" />
            <span>Tối đa {{ targetStudentCount || '∞' }} người</span>
          </div>
          <button class="flex items-center gap-1 text-sm font-bold text-white hover:text-purple-300 transition-colors">
            Chi tiết <ArrowRight class="w-4 h-4" />
          </button>
        </div>
      </div>
    </div>
  </div>

  <div
    v-else
    class="group bg-white rounded-2xl border border-gray-100 shadow-sm hover:shadow-xl hover:shadow-blue-100/50 transition-all duration-300 flex flex-col h-full cursor-pointer overflow-hidden relative"
    @click="handleClick"
  >
    <div class="h-52 relative overflow-hidden bg-gray-100">
      <img
        :src="coverImage"
        class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
      />
      
      <div class="absolute top-3 left-3 flex gap-2">
        <div
          v-if="difficulty"
          class="backdrop-blur-md bg-white/90 shadow-sm px-2 py-1 rounded text-xs font-bold uppercase tracking-wide border border-white/50"
          :class="difficulty === 'BEGINNER' ? 'text-emerald-700 bg-emerald-50/90' : difficulty === 'INTERMEDIATE' ? 'text-amber-700 bg-amber-50/90' : 'text-rose-700 bg-rose-50/90'"
        >
          {{ difficulty === "BEGINNER" ? "Cơ bản" : difficulty === "INTERMEDIATE" ? "Trung cấp" : "Nâng cao" }}
        </div>
      </div>

      <div class="absolute top-4 right-4" v-if="!isPopular">
        <span class="inline-block bg-blue-600/90 backdrop-blur text-white text-[10px] font-bold px-3 py-1.5 rounded-lg shadow-sm uppercase tracking-wide">
          {{ classTypeName }}
        </span>
      </div>

      <div
        v-if="isPopular"
        class="absolute top-4 right-4 z-10 bg-orange-500 text-white text-[10px] font-extrabold px-2.5 py-1 rounded-full shadow-sm flex items-center gap-1 animate-bounce"
      >
        <Zap class="w-3 h-3 fill-current" /> HOT
      </div>
    </div>

    <div class="p-6 flex-1 flex flex-col relative">
      <div class="absolute top-0 left-6 right-6 h-1 bg-blue-600 rounded-b-full opacity-0 group-hover:opacity-100 transition-opacity"></div>

      <h3 class="text-xl font-bold text-gray-900 mb-3 line-clamp-2 group-hover:text-blue-700 transition-colors mt-2">
        {{ className }}
      </h3>

      <div class="flex flex-col gap-2 text-sm text-gray-500 mb-5">
        <div class="flex flex-wrap items-center gap-4">
          <div class="flex items-center gap-1.5">
            <Users class="w-4 h-4 text-blue-500" />
            <span>Tối đa {{ targetStudentCount || '∞' }} học viên</span>
          </div>
          <div class="flex items-center gap-1.5">
            <BookOpen class="w-4 h-4 text-emerald-500" />
            <span>Thực chiến</span>
          </div>
        </div>

        <div v-if="enrolledCount && enrolledCount > 0" class="flex items-center gap-1.5 mt-1">
          <span class="text-xs font-bold text-emerald-700 bg-emerald-50 border border-emerald-100 px-2 py-0.5 rounded-md flex items-center gap-1">
            🔥 Đã có {{ enrolledCount }}+ học viên tham gia
          </span>
        </div>
      </div>

      <p class="text-sm text-gray-600 line-clamp-2 mb-6 flex-1 leading-relaxed">
        {{ description }}
      </p>

      <div class="flex items-end justify-between pt-5 border-t border-gray-50 mt-auto">
        <div>
          <div class="text-[11px] text-gray-400 font-bold uppercase mb-1">
            {{ formatPrice(props.pkg.price) === 'Miễn phí' ? 'Trợ giá' : 'Học phí ưu đãi' }}
          </div>
          <div class="text-2xl font-extrabold leading-none" :class="formatPrice(props.pkg.price) === 'Miễn phí' ? 'text-emerald-600' : 'text-orange-600'">
            {{ formatPrice(props.pkg.price) }}
          </div>
        </div>
        <button class="flex items-center gap-2 text-sm font-bold text-blue-600 hover:text-orange-600 transition-colors bg-blue-50 hover:bg-orange-50 px-4 py-2 rounded-xl">
          Chi tiết <ArrowRight class="w-4 h-4" />
        </button>
      </div>
    </div>
  </div>
</template>
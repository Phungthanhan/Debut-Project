<script setup lang="ts">
import { onMounted, computed } from "vue";
import { useRouter, useRoute } from "vue-router";
import { useDiscClientStore } from "../stores/disc.store";

// 🌟 IMPORT THÊM AUTH STORE ĐỂ CHECK ĐĂNG NHẬP
import { useAuthStore } from "@/modules/auth/stores/auth.store";

import { Clock, Document, ArrowRight, PriceTag } from "@element-plus/icons-vue";
import { UserGroupIcon, LightBulbIcon } from "@heroicons/vue/24/outline";

const router = useRouter();
const route = useRoute();
const store = useDiscClientStore();
const authStore = useAuthStore(); // Khởi tạo Auth Store

onMounted(() => {
  store.fetchAvailableTemplates();
});

const uiThemes: Record<string, any> = {
  STUDENT: {
    targetCategory: "Học sinh",
    fallbackDesc:
      "Khám phá tiềm năng, điểm mạnh tự nhiên để định hướng khối thi và chọn ngành học phù hợp nhất với tính cách.",
    targetDetail:
      "Học sinh THPT (Lớp 10 - 12) đang đứng trước ngưỡng cửa chọn khối thi và ngành học Đại học.",
    purposeDetail:
      "Nhận diện thế mạnh bẩm sinh, từ đó tìm ra môi trường học tập và định hướng nghề nghiệp giúp phát huy tối đa năng lực.",
    gradient: "from-emerald-400 via-teal-500 to-teal-600",
    bgBlur: "bg-teal-50/70",
    textColor: "text-teal-700",
    badgeBg: "bg-teal-100",
    imageUrl:
      "https://images.unsplash.com/photo-1434030216411-0b793f4b4173?q=80&w=800&auto=format&fit=crop",
  },
  UNDERGRADUATE: {
    targetCategory: "Sinh viên",
    fallbackDesc:
      "Thấu hiểu bản thân để xây dựng lộ trình phát triển kỹ năng mềm, tối ưu hóa quá trình thực tập và chuẩn bị CV.",
    targetDetail:
      "Sinh viên Đại học, Cao đẳng đang tìm kiếm định hướng thực tập và công việc đầu tiên sau khi ra trường.",
    purposeDetail:
      "Hiểu rõ phong cách làm việc cá nhân, chuẩn bị hành trang kỹ năng mềm và xây dựng CV làm nổi bật cá tính trước nhà tuyển dụng.",
    gradient: "from-blue-500 via-indigo-600 to-indigo-700",
    bgBlur: "bg-blue-50/70",
    textColor: "text-blue-700",
    badgeBg: "bg-blue-100",
    imageUrl:
      "https://images.unsplash.com/photo-1523240795612-9a054b0db644?q=80&w=800&auto=format&fit=crop",
  },
  COMPANY: {
    targetCategory: "Doanh nghiệp",
    fallbackDesc:
      "Đánh giá mức độ phù hợp văn hóa, tối ưu hóa giao tiếp và phát triển kỹ năng làm việc nhóm trong môi trường doanh nghiệp.",
    targetDetail:
      "Ứng viên ứng tuyển, nhân viên nội bộ, quản lý cấp trung hoặc các đội nhóm dự án trong tổ chức.",
    purposeDetail:
      "Đo lường mức độ phù hợp với văn hóa công ty, cải thiện giao tiếp nội bộ và tối ưu hóa chiến lược phân bổ nhân sự.",
    gradient: "from-orange-400 via-red-500 to-red-600",
    bgBlur: "bg-orange-50/70",
    textColor: "text-orange-700",
    badgeBg: "bg-orange-100",
    imageUrl:
      "https://images.unsplash.com/photo-1556761175-5973dc0f32e7?q=80&w=800&auto=format&fit=crop",
  },
  INDIVIDUAL: {
    targetCategory: "Cá nhân & Đi làm",
    fallbackDesc:
      "Định vị phong cách làm việc, cải thiện kỹ năng giao tiếp và tìm kiếm môi trường làm việc lý tưởng để thăng tiến.",
    targetDetail:
      "Người đi làm muốn chuyển ngành, thăng tiến, hoặc bất kỳ cá nhân nào muốn thấu hiểu bản thân sâu sắc hơn.",
    purposeDetail:
      "Giải mã các hành vi vô thức, nắm bắt động lực làm việc để xây dựng lộ trình thăng tiến và đạt được sự cân bằng trong cuộc sống.",
    gradient: "from-purple-500 via-fuchsia-600 to-fuchsia-700",
    bgBlur: "bg-purple-50/70",
    textColor: "text-purple-700",
    badgeBg: "bg-purple-100",
    imageUrl:
      "https://images.unsplash.com/photo-1573497019940-1c28c88b4f3e?q=80&w=800&auto=format&fit=crop",
  },
};

const premiumTemplates = computed(() => {
  return store.availableTemplates.map((template: any, index: number) => {
    const targetApi = (
      template.target_type ||
      template.targetType ||
      template.target ||
      ""
    ).toUpperCase();
    const titleLower = (template.name || template.title || "").toLowerCase();

    let themeKey = "INDIVIDUAL";

    if (targetApi.includes("STUDENT") || titleLower.includes("học sinh")) {
      themeKey = "STUDENT";
    } else if (
      targetApi.includes("UNDERGRADUATE") ||
      titleLower.includes("sinh viên")
    ) {
      themeKey = "UNDERGRADUATE";
    } else if (
      targetApi.includes("COMPANY") ||
      titleLower.includes("doanh nghiệp")
    ) {
      themeKey = "COMPANY";
    }

    const theme = uiThemes[themeKey];
    const rawQuestionCount =
      template.totalQuestions ??
      template.total_questions ??
      template.questionCount ??
      template.questions?.length;
    const displayQuestionCount =
      rawQuestionCount != null ? `${rawQuestionCount} Câu` : "24 Câu";
    const rawDuration = template.estimatedDuration ?? template.duration;
    const displayDuration =
      rawDuration != null ? `~${rawDuration} Phút` : "~10 Phút";
    const rawPrice = template.price || 0;
    const displayPrice =
      rawPrice > 0
        ? new Intl.NumberFormat("vi-VN", {
            style: "currency",
            currency: "VND",
          }).format(rawPrice)
        : "Miễn phí";

    return {
      ...template,
      ...theme,
      displayName:
        template.name || template.title || `Bài Test số ${index + 1}`,
      displayDesc: template.description || theme.fallbackDesc,
      displayQuestionCount: displayQuestionCount,
      displayDuration: displayDuration,
      displayPrice: displayPrice,
      coverImage: template.coverUrl || template.image || theme.imageUrl,
    };
  });
});

// 🌟 LOGIC KIỂM TRA ĐĂNG NHẬP TRƯỚC KHI LÀM BÀI
const handleSelectTest = (id: number) => {
  if (!authStore.isAuthenticated) {
    
    // BƯỚC SỬA: Nhờ Vue Router tự tính toán đường dẫn thực tế của trang "DiscInstruction"
    const targetRoute = router.resolve({ name: "DiscInstruction", params: { id } });
    
    // Đẩy về trang đăng nhập với URL đã được tính toán chính xác
    router.push({
      path: '/auth/login',
      query: { redirect: targetRoute.path } // Gắn chính xác path vào đây
    });
    
  } else {
    // Đã đăng nhập rồi -> Vào thẳng trang làm bài
    router.push({ name: "DiscInstruction", params: { id } });
  }
};
</script>

<template>
  <div
    class="relative w-full py-16 lg:py-24 font-sans bg-transparent overflow-visible"
  >
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 relative z-10">
      <div class="text-center mb-16 lg:mb-20 animate-fade-in-up">
        <div
          class="inline-block px-5 py-2 rounded-full bg-white/80 border border-blue-100 text-blue-700 font-bold text-sm mb-5 shadow-sm backdrop-blur-md"
        >
          Kho Bài Test DISC
        </div>
        <h2
          class="text-4xl md:text-5xl lg:text-6xl font-black text-slate-900 mb-6 tracking-tight"
        >
          Chọn Bài Test
          <span
            class="text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-indigo-600"
            >Phù Hợp</span
          >
        </h2>
        <p
          class="text-slate-600 max-w-2xl mx-auto text-lg md:text-xl font-medium leading-relaxed"
        >
          Dựa vào lý thuyết trên, hãy chọn bài test chuyên biệt để nhận báo cáo
          chuẩn xác nhất về tính cách của bạn.
        </p>
      </div>

      <div v-if="store.loading" class="flex flex-col gap-12">
        <el-skeleton v-for="i in 3" :key="i" animated>
          <template #template>
            <div class="flex flex-col md:flex-row gap-8">
              <el-skeleton-item
                variant="image"
                class="w-full md:w-5/12 aspect-[4/3] rounded-[2rem]"
              />
              <div class="w-full md:w-7/12 space-y-4 py-4">
                <el-skeleton-item
                  variant="text"
                  class="w-32 h-6 rounded-full"
                />
                <el-skeleton-item variant="h1" class="w-3/4 h-8" />
                <el-skeleton-item variant="text" class="w-full h-16" />
                <el-skeleton-item
                  variant="button"
                  class="w-40 h-12 rounded-xl"
                />
              </div>
            </div>
          </template>
        </el-skeleton>
      </div>

      <div
        v-else-if="premiumTemplates.length === 0"
        class="py-20 bg-white/50 backdrop-blur-md rounded-[2rem] shadow-sm border border-slate-100 flex justify-center"
      >
        <el-empty
          description="Hệ thống đang cập nhật các bộ câu hỏi mới."
          :image-size="150"
        />
      </div>

      <div v-else class="flex flex-col gap-16 lg:gap-24">
        <div
          v-for="(item, index) in premiumTemplates"
          :key="item.id"
          class="flex flex-col md:flex-row items-center gap-10 lg:gap-20 group"
          :class="{ 'md:flex-row-reverse': index % 2 !== 0 }"
        >
          <div class="w-full md:w-5/12 relative">
            <div
              class="absolute -inset-3 bg-gradient-to-tr opacity-20 blur-2xl rounded-[2.5rem] transition-all duration-700 ease-out z-0 group-hover:opacity-40 group-hover:scale-105"
              :class="item.gradient"
            ></div>

            <div
              class="relative z-10 w-full aspect-[4/3] rounded-[2rem] shadow-[0_10px_30px_rgba(0,0,0,0.08)] bg-slate-100 transition-all duration-500 ease-out group-hover:shadow-[0_20px_40px_rgba(0,0,0,0.15)] transform-gpu"
            >
              <div
                class="absolute inset-0 rounded-[2rem] overflow-hidden transform-gpu mask-image-fix"
              >
                <img
                  :src="item.coverImage"
                  :alt="item.targetCategory"
                  class="w-full h-full object-cover object-center transform transition-transform duration-700 ease-out group-hover:scale-110"
                />
                <div
                  class="absolute inset-0 bg-gradient-to-t from-black/60 via-black/10 to-transparent opacity-80 pointer-events-none"
                ></div>
              </div>

              <div
                class="absolute inset-0 border-4 border-white rounded-[2rem] pointer-events-none z-20"
              ></div>

              <div
                class="absolute top-5 left-5 px-5 py-2 rounded-full text-xs md:text-sm font-bold uppercase tracking-wider shadow-md backdrop-blur-md bg-white/95 z-30"
                :class="item.textColor"
              >
                {{ item.targetCategory }}
              </div>
            </div>
          </div>

          <div
            class="w-full md:w-7/12 flex flex-col justify-center text-left py-4"
          >
            <h2
              class="text-3xl md:text-4xl lg:text-5xl font-black text-slate-950 mb-4 leading-normal pb-2 group-hover:text-transparent group-hover:bg-clip-text group-hover:bg-gradient-to-r group-hover:from-slate-950 group-hover:to-slate-700 transition-all duration-300"
            >
              {{ item.displayName }}
            </h2>

            <p
              class="text-slate-600 text-base md:text-lg lg:text-xl leading-relaxed mb-8"
            >
              {{ item.displayDesc }}
            </p>

            <div
              class="flex flex-col gap-5 mb-10 bg-white p-6 md:p-7 rounded-[2rem] border border-slate-100 shadow-[0_8px_30px_rgb(0,0,0,0.04)]"
            >
              <div class="flex items-start gap-4">
                <div
                  class="mt-1 flex items-center justify-center w-6 h-6 rounded-full shrink-0"
                  :class="item.badgeBg"
                >
                  <UserGroupIcon class="w-4 h-4" :class="item.textColor" />
                </div>
                <div>
                  <span class="font-bold text-slate-800 text-base md:text-lg"
                    >Dành cho ai:
                  </span>
                  <span
                    class="text-slate-700 text-base md:text-lg leading-relaxed"
                    >{{ item.targetDetail }}</span
                  >
                </div>
              </div>

              <div class="flex items-start gap-4">
                <div
                  class="mt-1 flex items-center justify-center w-6 h-6 rounded-full shrink-0"
                  :class="item.badgeBg"
                >
                  <LightBulbIcon class="w-4 h-4" :class="item.textColor" />
                </div>
                <div>
                  <span class="font-bold text-slate-800 text-base md:text-lg"
                    >Để làm gì:
                  </span>
                  <span
                    class="text-slate-700 text-base md:text-lg leading-relaxed"
                    >{{ item.purposeDetail }}</span
                  >
                </div>
              </div>
            </div>

            <div class="grid grid-cols-3 gap-4 mb-10">
              <div
                class="bg-white p-5 rounded-2xl shadow-sm border border-slate-100 flex flex-col items-center text-center transition-all hover:border-blue-200 hover:shadow-md"
              >
                <div
                  class="w-10 h-10 rounded-full bg-blue-50 flex items-center justify-center text-blue-500 mb-3"
                >
                  <Document class="w-5 h-5" />
                </div>
                <div
                  class="text-sm text-slate-500 font-bold uppercase tracking-wider mb-1.5"
                >
                  Số lượng
                </div>
                <div class="font-extrabold text-slate-900 text-base md:text-lg">
                  {{ item.displayQuestionCount }}
                </div>
              </div>

              <div
                class="bg-white p-5 rounded-2xl shadow-sm border border-slate-100 flex flex-col items-center text-center transition-all hover:border-orange-200 hover:shadow-md"
              >
                <div
                  class="w-10 h-10 rounded-full bg-orange-50 flex items-center justify-center text-orange-500 mb-3"
                >
                  <Clock class="w-5 h-5" />
                </div>
                <div
                  class="text-sm text-slate-500 font-bold uppercase tracking-wider mb-1.5"
                >
                  Thời gian
                </div>
                <div class="font-extrabold text-slate-900 text-base md:text-lg">
                  {{ item.displayDuration }}
                </div>
              </div>

              <div
                class="bg-white p-5 rounded-2xl shadow-sm border border-slate-100 flex flex-col items-center text-center transition-all hover:border-green-200 hover:shadow-md"
              >
                <div
                  class="w-10 h-10 rounded-full bg-green-50 flex items-center justify-center text-green-500 mb-3"
                >
                  <PriceTag class="w-5 h-5" />
                </div>
                <div
                  class="text-sm text-slate-500 font-bold uppercase tracking-wider mb-1.5"
                >
                  Chi phí
                </div>
                <div
                  class="font-extrabold text-base md:text-lg"
                  :class="
                    item.displayPrice === 'Miễn phí'
                      ? 'text-green-600'
                      : 'text-slate-900'
                  "
                >
                  {{ item.displayPrice }}
                </div>
              </div>
            </div>

            <div>
              <button
                @click="handleSelectTest(item.id)"
                class="w-full sm:w-auto px-10 py-4.5 rounded-2xl text-white font-extrabold text-lg flex items-center justify-center gap-3 transition-all duration-300 transform hover:-translate-y-1 hover:shadow-xl active:translate-y-0 active:scale-95 bg-gradient-to-r"
                :class="item.gradient"
              >
                <span>Bắt đầu làm bài</span>
                <el-icon class="transition-transform group-hover:translate-x-2"
                  ><ArrowRight
                /></el-icon>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.animate-fade-in-up {
  animation: fadeInUp 0.8s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

/* Fix mask rách viền trên Safari */
.mask-image-fix {
  -webkit-mask-image: -webkit-radial-gradient(white, black);
}
</style>
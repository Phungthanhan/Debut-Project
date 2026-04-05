<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useFeedbackResultStore } from '@/modules/class_service_management/stores/feedbackResult.store'; // Import store của bạn
import { 
  BarChart3, Star, Users, BookOpen, 
  ChevronRight, CalendarDays, MessageSquare, Loader2
} from 'lucide-vue-next';
import dayjs from 'dayjs'; // Nến bạn có cài dayjs để format ngày

const router = useRouter();
const store = useFeedbackResultStore();
const activeTab = ref('classes');

onMounted(() => {
  store.fetchDashboardStats();
});

// Map dữ liệu từ Store (Dùng computed để data tự động update khi API gọi xong)
const stats = computed(() => store.dashboardStats?.overview || {
  totalFeedbacks: 0,
  avgClassRating: 0,
  avgMentorRating: 0,
  feedbacksThisMonth: 0
});

const recentFeedbacks = computed(() => store.dashboardStats?.recentFeedbacks || []);
const topClasses = computed(() => store.dashboardStats?.topClasses || []);
const topInstructors = computed(() => store.dashboardStats?.topInstructors || []);

// Hàm format ngày giờ
const formatDate = (dateString: string) => {
  if (!dateString) return '';
  return dayjs(dateString).format('DD/MM/YYYY HH:mm'); // Hoặc tự viết hàm JS Date thuần
};

// --- ĐIỀU HƯỚNG ---
const goToFileClassFeedbacks = (classId: number) => router.push(`/admin/classes/${classId}/feedbacks`);
const goToInstructorFeedbacks = (instructorId: number) => router.push(`/admin/instructors/${instructorId}/feedbacks`);
const goToFeedbackDetail = (resultId: number) => router.push(`/admin/feedback-results/${resultId}`);
</script>
<template>
  <div class="page bg-gray-50 min-h-screen pb-10">
    <div class="container mx-auto py-6 px-4 space-y-6">
      
      <div class="flex justify-between items-end">
        <div>
          <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
            <BarChart3 class="w-7 h-7 text-blue-600" /> Thống Kê Feedback
          </h1>
          <p class="text-sm text-gray-500 mt-1">Tổng quan chất lượng đào tạo và phản hồi từ học viên.</p>
        </div>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-blue-100 flex items-center justify-center text-blue-600">
            <MessageSquare class="w-6 h-6" />
          </div>
          <div>
            <p class="text-sm text-gray-500 font-medium">Tổng Feedback</p>
            <h3 class="text-2xl font-bold text-gray-900">{{ stats.totalFeedbacks }}</h3>
          </div>
        </div>

        <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-orange-100 flex items-center justify-center text-orange-500">
            <Star class="w-6 h-6" />
          </div>
          <div>
            <p class="text-sm text-gray-500 font-medium">Trung bình Lớp học</p>
            <div class="flex items-center gap-2">
              <h3 class="text-2xl font-bold text-gray-900">{{ stats.avgClassRating }}</h3>
              <el-rate :model-value="stats.avgClassRating" disabled allow-half class="!h-auto" />
            </div>
          </div>
        </div>

        <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-600">
            <Users class="w-6 h-6" />
          </div>
          <div>
            <p class="text-sm text-gray-500 font-medium">Trung bình Mentor</p>
            <div class="flex items-center gap-2">
              <h3 class="text-2xl font-bold text-gray-900">{{ stats.avgMentorRating }}</h3>
              <el-rate :model-value="stats.avgMentorRating" disabled allow-half class="!h-auto" />
            </div>
          </div>
        </div>

        <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-green-100 flex items-center justify-center text-green-600">
            <CalendarDays class="w-6 h-6" />
          </div>
          <div>
            <p class="text-sm text-gray-500 font-medium">Tháng này</p>
            <h3 class="text-2xl font-bold text-gray-900">+{{ stats.feedbacksThisMonth }}</h3>
          </div>
        </div>
      </div>

      <div class="bg-white rounded-xl shadow-sm border border-gray-200 p-5">
        <el-tabs v-model="activeTab" class="custom-tabs">
          
          <el-tab-pane label="Theo Lớp Học / Sự kiện" name="classes">
            <el-table :data="topClasses" style="width: 100%">
              <el-table-column prop="name" label="Tên Lớp học" min-width="250" />
              <el-table-column prop="type" label="Loại hình" width="150">
                <template #default="scope">
                  <el-tag size="small" type="info">{{ scope.row.type }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="totalFeedbacks" label="Số lượng đánh giá" align="center" width="180" />
              <el-table-column label="Điểm TB" width="150" align="center">
                <template #default="scope">
                  <div class="flex items-center justify-center gap-1 font-bold text-orange-500">
                    {{ scope.row.avgRating }} <Star class="w-4 h-4 fill-current" />
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="Thao tác" width="150" align="right">
                <template #default="scope">
                  <el-button size="small" type="primary" plain @click="goToFileClassFeedbacks(scope.row.id)">
                    Xem DS <ChevronRight class="w-4 h-4 ml-1" />
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="Theo Giảng viên / Mentor" name="instructors">
            <el-table :data="topInstructors" style="width: 100%">
              <el-table-column prop="name" label="Họ tên Giảng viên" min-width="200">
                <template #default="scope">
                  <div class="font-bold text-gray-800 flex items-center gap-2">
                    <div class="w-8 h-8 bg-gray-100 rounded-full flex items-center justify-center">{{ scope.row.name.charAt(0) }}</div>
                    {{ scope.row.name }}
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="role" label="Vai trò" width="150" />
              <el-table-column prop="totalFeedbacks" label="Số đánh giá nhận được" align="center" width="200" />
              <el-table-column label="Điểm TB" width="150" align="center">
                <template #default="scope">
                  <div class="flex items-center justify-center gap-1 font-bold text-orange-500">
                    {{ scope.row.avgRating }} <Star class="w-4 h-4 fill-current" />
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="Thao tác" width="150" align="right">
                <template #default="scope">
                  <el-button size="small" type="primary" plain @click="goToInstructorFeedbacks(scope.row.id)">
                    Xem DS <ChevronRight class="w-4 h-4 ml-1" />
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="Feedback mới nhất" name="recent">
            <el-table :data="recentFeedbacks" style="width: 100%">
              <el-table-column prop="studentName" label="Học viên" min-width="150" />
              <el-table-column prop="targetName" label="Mục tiêu đánh giá (Lớp/Mentor)" min-width="200" />
              <el-table-column label="Mức độ" width="180">
                <template #default="scope">
                  <el-rate :model-value="scope.row.rating" disabled allow-half />
                </template>
              </el-table-column>
              <el-table-column prop="date" label="Thời gian gửi" width="150" align="center" />
              <el-table-column label="Thao tác" width="120" align="right">
                <template #default="scope">
                  <el-button size="small" @click="goToFeedbackDetail(scope.row.id)">
                    Chi tiết
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

        </el-tabs>
      </div>

    </div>
  </div>
</template>

<style scoped>
/* Tuỳ chỉnh nhẹ Element Plus Tabs cho đẹp */
:deep(.el-tabs__item) {
  font-weight: 600;
  color: #6b7280;
}
:deep(.el-tabs__item.is-active) {
  color: #2563eb;
}
:deep(.el-tabs__active-bar) {
  background-color: #2563eb;
}
</style>
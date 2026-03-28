<template>
  <div class="p-4 md:p-6 bg-gray-50 min-h-screen flex flex-col h-[calc(100vh-64px)] overflow-hidden">
    
    <div class="mb-6 shrink-0">
      <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
        Cấu hình Hệ thống <el-icon class="text-gray-500"><Setting /></el-icon>
      </h1>
      <p class="text-gray-500 text-sm mt-1">Điều chỉnh luật chơi, luồng nghiệp vụ và chính sách hoa hồng của toàn bộ nền tảng.</p>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-200 flex-1 flex overflow-hidden">
      <el-tabs v-model="activeTab" tab-position="left" class="w-full h-full ios-settings-tabs">
        
        <el-tab-pane name="crm">
          <template #label><div class="flex items-center gap-2 px-2"><el-icon><Filter /></el-icon> Phễu & CRM</div></template>
          
          <div class="p-6 h-full overflow-y-auto custom-scrollbar">
            <h2 class="text-xl font-bold text-gray-800 mb-6 border-b pb-2">Cấu trúc Phễu Bán Hàng</h2>
            
            <div class="grid grid-cols-1 xl:grid-cols-2 gap-6">
              <el-card shadow="never" class="rounded-xl bg-gray-50/50 border-gray-200">
                <template #header>
                  <div class="flex justify-between items-center font-bold text-gray-700">
                    <span>Quản lý Phễu (Pipelines)</span>
                    <el-button type="primary" size="small" @click="showPipelineModal = true">Tạo Phễu Mới</el-button>
                  </div>
                </template>
                <div class="text-sm text-gray-500 mb-4">Sau khi tạo Phễu, bạn có thể thêm các Cột trạng thái (Stages) và sắp xếp thứ tự của chúng.</div>
                <el-button class="w-full" type="success" plain @click="showStageModal = true">
                  <el-icon class="mr-1"><Plus /></el-icon> Thêm Cột trạng thái mới
                </el-button>
              </el-card>

              <el-card shadow="never" class="rounded-xl bg-red-50/30 border-red-100">
                <template #header>
                  <div class="flex justify-between items-center font-bold text-red-700">
                    <span>Lý do Thất bại (Lost Reasons)</span>
                  </div>
                </template>
                <div class="flex gap-2">
                  <el-input v-model="newLostReason" placeholder="VD: Khách chê đắt..." />
                  <el-button type="danger" :loading="store.loading" @click="handleAddLostReason">Thêm</el-button>
                </div>
              </el-card>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane name="lms">
          <template #label><div class="flex items-center gap-2 px-2"><el-icon><Reading /></el-icon> Học viện (LMS)</div></template>
          
          <div class="p-6 h-full overflow-y-auto custom-scrollbar">
            <h2 class="text-xl font-bold text-gray-800 mb-6 border-b pb-2">Học viện Đào tạo CTV</h2>

            <div class="grid grid-cols-1 xl:grid-cols-2 gap-6">
              <el-card shadow="never" class="rounded-xl bg-blue-50/30 border-blue-100">
                <template #header><span class="font-bold text-blue-800">1. Tạo Khóa học Mới</span></template>
                <el-form label-position="top">
                  <el-form-item label="Tên khóa học">
                    <el-input v-model="courseForm.title" placeholder="VD: Kỹ năng chốt sale thần tốc" />
                  </el-form-item>
                  <el-button type="primary" class="w-full font-bold" @click="handleCreateCourse">Tạo Khóa Học</el-button>
                </el-form>
              </el-card>

              <el-card shadow="never" class="rounded-xl bg-indigo-50/30 border-indigo-100">
                <template #header><span class="font-bold text-indigo-800">2. Thêm Bài Giảng (Video)</span></template>
                <el-form label-position="top">
                  <el-form-item label="Chọn Khóa học">
                    <el-select v-model="lessonForm.course_id" placeholder="Chọn khóa học..." class="w-full">
                      <el-option label="Kỹ năng chốt sale (ID: 1)" :value="1" /> 
                    </el-select>
                  </el-form-item>
                  <el-form-item label="Tiêu đề & Link Youtube">
                    <el-input v-model="lessonForm.title" placeholder="Tiêu đề video..." class="mb-2" />
                    <el-input v-model="lessonForm.video_url" placeholder="https://youtube.com/..." />
                  </el-form-item>
                  <el-button type="primary" plain class="w-full font-bold" @click="handleCreateLesson">Thêm Video</el-button>
                </el-form>
              </el-card>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane name="commission">
          <template #label><div class="flex items-center gap-2 px-2"><el-icon><Money /></el-icon> Hoa hồng & KPI</div></template>
          
          <div class="p-6 h-full overflow-y-auto custom-scrollbar">
            <h2 class="text-xl font-bold text-gray-800 mb-6 border-b pb-2">Chính sách & Chỉ tiêu</h2>

            <el-card shadow="never" class="rounded-xl bg-green-50/30 border-green-100 mb-6">
              <template #header><span class="font-bold text-green-800">Tạo Chiến dịch Hoa hồng mới (Policy)</span></template>
              <div class="flex flex-wrap gap-4 items-end">
                <div class="flex-1 min-w-[200px]">
                  <label class="text-xs font-bold text-gray-500 mb-1 block">Tên chính sách</label>
                  <el-input v-model="policyForm.name" placeholder="VD: Chính sách Bùng nổ Tháng 5" />
                </div>
                <div class="w-48">
                  <label class="text-xs font-bold text-gray-500 mb-1 block">Ngày bắt đầu</label>
                  <el-date-picker v-model="policyForm.start_date" type="date" class="!w-full" />
                </div>
                <el-button type="success" :loading="store.loading" @click="handleCreatePolicy">Lưu Chính Sách</el-button>
              </div>
            </el-card>

            <h3 class="font-bold text-gray-700 mb-3">Định nghĩa KPI Hệ thống (Tham khảo)</h3>
            <el-table :data="store.kpiList" style="width: 100%" border>
              <el-table-column prop="metric" label="Loại Chỉ tiêu" width="180" />
              <el-table-column prop="target_value" label="Mức yêu cầu" />
              <el-table-column prop="period" label="Chu kỳ" width="120" />
            </el-table>
          </div>
        </el-tab-pane>

      </el-tabs>
    </div>

    <el-dialog v-model="showPipelineModal" title="Tạo Phễu Mới" width="400px">
      <el-input v-model="newPipelineName" placeholder="Tên phễu..." />
      <template #footer>
        <el-button type="primary" @click="handleCreatePipeline">Tạo ngay</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="showStageModal" title="Tạo Cột Trạng Thái" width="400px">
      <el-form label-position="top">
        <el-form-item label="Tên cột">
          <el-input v-model="newStage.name" placeholder="VD: Khách net..." />
        </el-form-item>
        <el-form-item label="Màu sắc (Tùy chọn)">
          <el-color-picker v-model="newStage.color" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="handleCreateStage">Thêm Cột</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useAdminSettingsStore } from '../stores/admin-settings.store';
import AdminSettingsService from '../services/admin-settings.service';
import { Setting, Filter, Reading, Money, Plus } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

const store = useAdminSettingsStore();
const activeTab = ref('crm');

onMounted(() => {
  store.fetchKpis(); // Load list KPI khi vào màn hình
});

// === STATE CRM ===
const showPipelineModal = ref(false);
const newPipelineName = ref('');
const handleCreatePipeline = async () => {
  const ok = await store.executeApi(AdminSettingsService.createPipeline({ name: newPipelineName.value }), 'Tạo Phễu thành công!');
  if (ok) { showPipelineModal.value = false; newPipelineName.value = ''; }
};

const showStageModal = ref(false);
const newStage = ref({ pipeline_id: 1, name: '', color: '#3b82f6' }); // Mặc định pipeline 1
const handleCreateStage = async () => {
  const ok = await store.executeApi(AdminSettingsService.createStage(newStage.value), 'Thêm cột thành công!');
  if (ok) { showStageModal.value = false; newStage.value.name = ''; }
};

const newLostReason = ref('');
const handleAddLostReason = async () => {
  if (!newLostReason.value) return;
  const ok = await store.executeApi(AdminSettingsService.createLostReason({ reason_text: newLostReason.value }), 'Đã thêm lý do!');
  if (ok) newLostReason.value = '';
};

// === STATE LMS ===
const courseForm = ref({ title: '', description: '', is_mandatory: false });
const handleCreateCourse = async () => {
  if (!courseForm.value.title) return;
  const ok = await store.executeApi(AdminSettingsService.createCourse(courseForm.value), 'Đã khởi tạo Khóa học!');
  if (ok) courseForm.value.title = '';
};

const lessonForm = ref({ course_id: null as number | null, title: '', video_url: '', content_type: 'VIDEO' });
const handleCreateLesson = async () => {
  if (!lessonForm.value.course_id || !lessonForm.value.title) return;
  const ok = await store.executeApi(AdminSettingsService.createLesson(lessonForm.value as any), 'Đã thêm Bài giảng!');
  if (ok) { lessonForm.value.title = ''; lessonForm.value.video_url = ''; }
};

// === STATE COMMISSION ===
// === STATE COMMISSION ===
const policyForm = ref({ 
  name: '', 
  start_date: new Date().toISOString().split('T')[0] as string | undefined, 
  is_active: true 
});

const handleCreatePolicy = async () => {
  // 1. Chặn ngay nếu Admin chưa điền Tên hoặc lỡ tay xóa Ngày
  if (!policyForm.value.name || !policyForm.value.start_date) {
    ElMessage.warning('Vui lòng nhập Tên chính sách và Ngày bắt đầu!');
    return;
  }

  // 2. Ép kiểu an toàn (Lúc này TypeScript hiểu chắc chắn start_date là string)
  const payload = {
    name: policyForm.value.name,
    start_date: policyForm.value.start_date, 
    is_active: policyForm.value.is_active
  };

  const ok = await store.executeApi(
    AdminSettingsService.createPolicy(payload), 
    'Thiết lập Chính sách mới thành công!'
  );
  
  if (ok) {
    policyForm.value.name = ''; // Reset form sau khi tạo xong
  }
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background-color: #cbd5e1; border-radius: 4px; }

/* Ép kiểu cho Tabs dọc giống iOS/macOS System Settings */
.ios-settings-tabs :deep(.el-tabs__header) {
  width: 250px;
  background-color: #f8fafc;
  border-right: 1px solid #e2e8f0;
  margin-right: 0;
}
.ios-settings-tabs :deep(.el-tabs__item) {
  text-align: left;
  height: 50px;
  line-height: 50px;
  font-weight: bold;
  color: #64748b;
  padding-left: 20px !important;
  transition: all 0.2s;
}
.ios-settings-tabs :deep(.el-tabs__item.is-active) {
  background-color: #e0e7ff;
  color: #4338ca;
}
.ios-settings-tabs :deep(.el-tabs__active-bar) {
  background-color: #4f46e5;
  width: 3px !important;    
  right: 0;
  left: auto;
}
.ios-settings-tabs :deep(.el-tabs__content) {
  height: 100%;
}
.ios-settings-tabs :deep(.el-tab-pane) {
  height: 100%;
}
</style>
<template>
  <div class="bg-white rounded-2xl shadow-sm border border-gray-200 h-[800px] flex flex-col">
    <div v-if="!campaign" class="flex-1 flex flex-col items-center justify-center text-gray-400">
      <el-icon class="text-6xl mb-4 text-gray-200"><Setting /></el-icon>
      <h2 class="text-lg font-bold">Chưa chọn chiến dịch</h2>
      <p class="text-sm">Hãy chọn một chiến dịch bên trái để cấu hình quy tắc.</p>
    </div>

    <template v-else>
      <div class="p-6 border-b border-gray-100">
        <div class="flex justify-between items-start">
          <div>
            <h2 class="text-2xl font-bold text-blue-700">{{ campaign.name }}</h2>
            <p class="text-sm text-gray-500 mt-1">Cấu hình luật phát thưởng riêng biệt cho từng nhóm đối tượng.</p>
          </div>
          <el-button type="success" @click="openModal(null)" class="shadow-md font-bold">+ Thêm Quy Tắc</el-button>
        </div>
      </div>

      <div class="flex-1 p-6 overflow-y-auto bg-gray-50/30" v-loading="loading">
        <el-tabs v-model="activeTab" class="custom-tabs">
          <el-tab-pane label="Dành cho Học Viên (CASH)" name="student">
            <div v-if="studentRules.length === 0" class="text-center py-10 border-2 border-dashed rounded-xl bg-white text-gray-500">
              <p class="font-medium text-gray-600 mb-1">Chưa có quy tắc nào cho Học viên.</p>
              <p class="text-xs text-gray-400">Thêm quy tắc để thưởng tiền mặt (CASH) khi học viên giới thiệu thành công.</p>
              <el-button size="small" type="primary" plain class="mt-4" @click="openModal(null, 'STUDENT')">Thêm Quy Tắc Học Viên</el-button>
            </div>

            <div class="grid gap-4">
              <RuleCard 
                v-for="rule in studentRules" 
                :key="rule.id" 
                :rule="rule"
                @edit="openModal(rule)"
                @delete="handleDelete"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane label="Dành cho Giảng Viên / Sale (POINTS)" name="instructor">
             <div v-if="instructorRules.length === 0" class="text-center py-10 border-2 border-dashed rounded-xl bg-white text-gray-500">
              <p class="font-medium text-gray-600 mb-1">Chưa có quy tắc nào cho Giảng viên.</p>
              <p class="text-xs text-gray-400">Thêm quy tắc để thưởng Điểm Uy Tín (POINTS) cho Giảng viên/Sale.</p>
              <el-button size="small" type="primary" plain class="mt-4" @click="openModal(null, 'INSTRUCTOR')">Thêm Quy Tắc Giảng Viên</el-button>
            </div>

            <div class="grid gap-4">
              <RuleCard 
                v-for="rule in instructorRules" 
                :key="rule.id" 
                :rule="rule"
                @edit="openModal(rule)"
                @delete="handleDelete"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane label="Áp dụng Chung (ALL)" name="all">
             <div v-if="generalRules.length === 0" class="text-center py-10 border-2 border-dashed rounded-xl bg-white text-gray-500">
              <p class="font-medium text-gray-600 mb-1">Chưa có quy tắc chung nào.</p>
              <p class="text-xs text-gray-400">Quy tắc chung sẽ áp dụng cho bất kỳ ai (không phân biệt Role).</p>
            </div>

            <div class="grid gap-4">
              <RuleCard 
                v-for="rule in generalRules" 
                :key="rule.id" 
                :rule="rule"
                @edit="openModal(rule)"
                @delete="handleDelete"
              />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </template>

    <el-dialog v-model="showModal" title="Cấu hình Quy Tắc Thưởng" width="550px">
      <div class="bg-blue-50 border border-blue-100 p-3 rounded-lg mb-4 text-xs text-blue-800 flex gap-2">
        <el-icon class="mt-0.5 text-blue-500"><InfoFilled /></el-icon>
        <p v-if="uiState.targetRole === 'STUDENT'">Bạn đang cấu hình thưởng cho <strong>Học viên</strong>. Loại phần thưởng khuyên dùng là <strong>Tiền mặt (CASH)</strong>.</p>
        <p v-else-if="uiState.targetRole === 'INSTRUCTOR'">Bạn đang cấu hình thưởng cho <strong>Giảng viên/Sale</strong>. Loại phần thưởng khuyên dùng là <strong>Điểm uy tín (POINTS)</strong>.</p>
        <p v-else>Bạn đang cấu hình thưởng cho <strong>Tất cả mọi người</strong>.</p>
      </div>

      <el-form label-position="top">
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Đối tượng Áp dụng (Role)" required>
            <el-select v-model="uiState.targetRole" class="w-full font-bold" @change="handleRoleChange">
              <el-option label="Chỉ Học Viên (Student)" value="STUDENT" />
              <el-option label="Chỉ Giảng Viên/Sale (Instructor)" value="INSTRUCTOR" />
              <el-option label="Áp dụng Chung (Tất cả)" value="ALL" />
            </el-select>
          </el-form-item>

          <el-form-item label="Ai nhận thưởng?" required>
            <el-select v-model="form.beneficiaryType" class="w-full">
              <el-option label="Người giới thiệu (Chủ mã)" value="REFERRER" />
              <el-option label="Khách mới (Người nhập mã)" value="REFEREE" />
            </el-select>
          </el-form-item>
        </div>

        <div class="bg-indigo-50/50 border border-indigo-100 p-4 rounded-xl mt-2 mb-4">
          <h4 class="font-bold text-indigo-800 text-sm mb-3">Cấu hình Giá trị thưởng</h4>
          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="Loại phần thưởng" class="mb-0">
              <el-select v-model="form.rewardType" class="w-full">
                <el-option label="Tiền mặt (CASH)" value="CASH" />
                <el-option label="Điểm Uy Tín (POINTS)" value="REPUTATION_SCORE" />
                <el-option label="Mã giảm giá (VOUCHER)" value="VOUCHER" />
              </el-select>
            </el-form-item>
            <el-form-item label="Cách tính toán" class="mb-0">
              <el-select v-model="uiState.calcMethod" class="w-full">
                <el-option label="Cố định (Fixed)" value="FIXED" />
                <el-option label="Phần trăm (%) theo Đơn" value="PERCENTAGE" />
              </el-select>
            </el-form-item>
          </div>
          
          <el-form-item label="Nhập Giá Trị" class="mt-4 mb-0">
            <el-input-number v-model="form.rewardValue" :min="0" class="!w-full" size="large" />
            <div class="text-[11px] mt-1 font-medium text-gray-500">
              <span v-if="uiState.calcMethod === 'PERCENTAGE'">Thưởng <strong class="text-orange-500">{{ form.rewardValue }}%</strong> nhân với giá trị khóa học mà khách thanh toán.</span>
              <span v-else>
                 Thưởng mức cố định <strong class="text-blue-600">{{ form.rewardValue }} {{ form.rewardType === 'CASH' ? 'VNĐ' : 'Điểm' }}</strong> cho mỗi lượt thành công.
              </span>
            </div>
          </el-form-item>
        </div>
        
        <el-switch v-model="form.isActive" active-text="Kích hoạt quy tắc này ngay lập tức" />
      </el-form>
      
      <template #footer>
        <el-button @click="showModal = false">Hủy</el-button>
        <el-button type="primary" @click="save" :loading="isSubmitting">Lưu Cấu Hình</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, computed } from 'vue';
import request from '@/modules/auth/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Setting, InfoFilled } from '@element-plus/icons-vue';
// Import component hiển thị Card (Bạn có thể tạo file riêng, ở đây tôi code gộp cho dễ nhìn)
import RuleCard from './RuleCard.vue';

const props = defineProps<{ campaign: any }>();
const rules = ref<any[]>([]);
const loading = ref(false);
const activeTab = ref('student');

const showModal = ref(false);
const isSubmitting = ref(false);

// State Form gốc
const form = reactive({ id: null as any, campaignId: 0, beneficiaryType: 'REFERRER', rewardType: 'CASH', rewardValue: 0, isActive: true });
// State JSON
const uiState = reactive({ targetRole: 'STUDENT', calcMethod: 'FIXED' });

// --- COMPUTED: TÁCH DANH SÁCH RULE THEO ROLE ---
const getRoleFromJson = (jsonStr: string) => {
  try { return JSON.parse(jsonStr || '{}').owner_role || 'ALL'; } 
  catch(e) { return 'ALL'; }
};

const studentRules = computed(() => rules.value.filter(r => getRoleFromJson(r.conditionJson) === 'STUDENT'));
const instructorRules = computed(() => rules.value.filter(r => getRoleFromJson(r.conditionJson) === 'INSTRUCTOR'));
const generalRules = computed(() => rules.value.filter(r => getRoleFromJson(r.conditionJson) === 'ALL'));

// --- LIFECYCLE ---
watch(() => props.campaign, async (newCamp) => {
  if (newCamp) await fetchRules(newCamp.id);
  else rules.value = [];
});

// --- METHODS ---
const fetchRules = async (campId: number) => {
  loading.value = true;
  try {
    const res: any = await request.get(`/super-admin/referral-reward-rules?campaignId=${campId}`);
    let payload = res.data || res.result || res;
    rules.value = Array.isArray(payload?.content) ? payload.content : (Array.isArray(payload) ? payload : []);
  } catch (e) {} finally { loading.value = false; }
};

// Gợi ý thông minh khi đổi Role
const handleRoleChange = () => {
  if (uiState.targetRole === 'STUDENT') form.rewardType = 'CASH';
  if (uiState.targetRole === 'INSTRUCTOR') form.rewardType = 'REPUTATION_SCORE';
};

const openModal = (rule: any, defaultRole?: string) => {
  if (rule) {
    Object.assign(form, rule);
    try {
      const p = JSON.parse(rule.conditionJson || '{}');
      uiState.targetRole = p.owner_role || 'ALL';
      uiState.calcMethod = p.calc_method || 'FIXED';
    } catch(e) {}
  } else {
    // Reset Form & Gán Role mặc định tùy vào nút bấm ở Tab nào
    Object.assign(form, { id: null, campaignId: props.campaign.id, beneficiaryType: 'REFERRER', rewardType: 'CASH', rewardValue: 0, isActive: true });
    uiState.targetRole = defaultRole || (activeTab.value === 'student' ? 'STUDENT' : (activeTab.value === 'instructor' ? 'INSTRUCTOR' : 'ALL'));
    uiState.calcMethod = 'FIXED';
    handleRoleChange(); // Gọi hàm tự động đổi CASH/POINT
  }
  showModal.value = true;
};

const save = async () => {
  isSubmitting.value = true;
  const payload = {
    ...form,
    conditionJson: JSON.stringify({ owner_role: uiState.targetRole, calc_method: uiState.calcMethod })
  };

  try {
    if (form.id) await request.patch(`/super-admin/referral-reward-rules/${form.id}`, payload);
    else await request.post('/super-admin/referral-reward-rules', payload);
    showModal.value = false;
    ElMessage.success('Lưu cấu hình thành công');
    await fetchRules(props.campaign.id);
  } catch (e) {} finally { isSubmitting.value = false; }
};

const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('Bạn có chắc muốn xóa Quy tắc này?', 'Xác nhận', { type: 'warning' });
    await request.delete(`/super-admin/referral-reward-rules/${id}`);
    ElMessage.success('Đã xóa');
    fetchRules(props.campaign.id);
  } catch (e) {}
};
</script>

<style scoped>
/* Styling cho Tabs để nó bớt nhàm chán */
.custom-tabs :deep(.el-tabs__item) {
  font-weight: 600;
  color: #64748b;
  font-size: 13px;
}
.custom-tabs :deep(.el-tabs__item.is-active) {
  color: #2563eb;
}
.custom-tabs :deep(.el-tabs__active-bar) {
  background-color: #2563eb;
  height: 3px;
  border-radius: 3px;
}
</style>
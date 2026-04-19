// frontend/src/modules/coaching_group/pages/PathwayManagerPage.vue
<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6 flex justify-between items-center">
      <div>
        <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
          Cấu hình Gói Lộ Trình (Pathways) <el-icon class="text-indigo-600"><Box /></el-icon>
        </h1>
        <p class="text-gray-500 text-sm mt-1">
          Đóng gói các buổi học thành một lộ trình hoàn chỉnh để học viên mua.
        </p>
      </div>
      <BaseButton variant="outline" @click="loadPathways" :loading="loadingList">
        <el-icon class="mr-2"><Refresh /></el-icon> Làm mới danh sách
      </BaseButton>
    </div>

    <div class="grid grid-cols-1 xl:grid-cols-2 gap-6">
      <div class="xl:col-span-1" v-permission="'COACHING_PRODUCT_MANAGE'">
        <el-card shadow="never" class="rounded-xl border-gray-200 sticky top-6">
          <template #header>
            <div class="flex justify-between items-center">
              <h3 class="font-bold text-gray-800 flex items-center gap-2">
                <el-icon class="text-indigo-600" v-if="isEditing"><EditPen /></el-icon>
                <el-icon class="text-indigo-600" v-else><CirclePlus /></el-icon>
                {{ isEditing ? "Cập nhật Gói Lộ Trình" : "Tạo Gói Lộ Trình mới" }}
              </h3>
              <BaseButton v-if="isEditing" variant="ghost" size="sm" @click="cancelEdit">
                Hủy sửa
              </BaseButton>
            </div>
          </template>

          <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
            <div class="grid grid-cols-2 gap-4">
              
              <el-form-item label="Tên Gói (Sản phẩm)" prop="name" class="col-span-2">
                <el-input v-model="form.name" placeholder="VD: Khóa Luyện Thi Định Hướng Khối D" clearable />
              </el-form-item>

              <el-form-item label="Form Feedback (Mẫu đánh giá)" class="col-span-2">
                <el-select v-model="form.feedbackFormId" placeholder="Chọn form đánh giá (Nhóm Coaching)..." class="w-full" clearable filterable>
                  <el-option v-for="f in feedbackForms" :key="f.id" :label="f.name" :value="f.id" />
                </el-select>
              </el-form-item>

              <el-form-item label="Đối tượng (Target)" prop="targetAgeGroup">
                <el-select v-model="form.targetAgeGroup" class="w-full">
                  <el-option label="Lớp 9 - 11" value="TARGET_9_11" />
                  <el-option label="Lớp 12 & Đại học" value="TARGET_12" />
                </el-select>
              </el-form-item>

              <el-form-item label="Giá trọn gói (VNĐ)" prop="price">
                <el-tooltip :disabled="!isEditing" content="Không được sửa Giá của Gói đang kinh doanh. Hãy tạo gói mới!" placement="top">
                  <div>
                    <el-input-number v-model="form.price" :min="0" :max="100000000" :step="100000" class="w-full" controls-position="right" :disabled="isEditing" />
                  </div>
                </el-tooltip>
              </el-form-item>

              <el-form-item label="Tổng số buổi học" prop="totalSessions">
                <el-tooltip :disabled="!isEditing" content="Không được sửa Số buổi học. Hãy tạo gói mới!" placement="top">
                  <div>
                    <el-input-number v-model="form.totalSessions" :min="1" :max="50" @change="handleSessionsChange" class="w-full" controls-position="right" :disabled="isEditing" />
                  </div>
                </el-tooltip>
              </el-form-item>

              <div class="flex gap-2 col-span-2">
                <el-form-item label="Sĩ số Min" prop="minStudents" class="w-1/2">
                  <el-input-number v-model="form.minStudents" :min="1" :max="100" class="w-full" controls-position="right" />
                </el-form-item>
                <el-form-item label="Sĩ số Max" prop="maxStudents" class="w-1/2">
                  <el-input-number v-model="form.maxStudents" :min="1" :max="100" class="w-full" controls-position="right" />
                </el-form-item>
              </div>
            </div>

            <el-divider border-style="dashed">Thiết kế Giáo trình từng buổi</el-divider>

            <div v-for="(session, index) in form.sessions" :key="index" class="flex gap-4 mb-3 items-end">
              <el-form-item :label="`Buổi ${session.sessionIndex}`" class="flex-grow mb-0" :prop="`sessions.${index}.blueprintId`" :rules="{ required: true, message: 'Vui lòng chọn giáo trình', trigger: 'change' }">
                <el-select v-model="session.blueprintId" placeholder="Chọn giáo trình (Blueprint)..." class="w-full" filterable :disabled="isEditing">
                  
                  <el-option 
                    v-for="bp in availableBlueprints" 
                    :key="bp.id" 
                    :label="bp.name" 
                    :value="bp.id" 
                    :disabled="!bp.isActive || isBlueprintSelected(bp.id, index)"
                  >
                    <span class="float-left" :class="bp.isActive ? 'text-gray-800' : 'text-gray-300'">{{ bp.name }}</span>
                    <span v-if="!bp.isActive" class="float-right text-rose-400 text-xs">Đã khóa</span>
                    <span v-else-if="isBlueprintSelected(bp.id, index)" class="float-right text-orange-500 text-xs font-bold bg-orange-50 px-2 rounded">Đã chọn</span>
                  </el-option>
                  
                </el-select>
              </el-form-item>
            </div>

            <BaseButton :variant="isEditing ? 'warning' : 'primary'" class="w-full h-11 mt-4" :loading="isSubmitting" @click="submitPathway">
              {{ isEditing ? "Lưu Thay Đổi" : "Đóng Gói Xuất Bản" }}
            </BaseButton>
          </el-form>
        </el-card>
      </div>

      <div class="xl:col-span-1">
        <el-card shadow="never" class="rounded-xl border-gray-200 h-full">
          <el-table :data="pathways" v-loading="loadingList" stripe border height="600px">
            <el-table-column type="expand">
              <template #default="{ row }">
                <div class="p-6 bg-indigo-50/40 mx-4 my-2 rounded-2xl border border-indigo-100 shadow-inner">
                  <h4 class="font-black text-indigo-800 mb-4 flex items-center gap-2">
                    <el-icon class="text-xl"><Guide /></el-icon> Luồng Giáo Trình Chi Tiết (Flow)
                  </h4>
                  
                  <div class="flex flex-wrap items-center gap-3">
                    <template v-for="(session, idx) in sortSessions(row.sessions)" :key="session.sessionIndex">
                      <div class="bg-white border border-indigo-200 p-4 rounded-xl shadow-sm min-w-[200px] flex-1 max-w-[280px] hover:-translate-y-1 transition-transform">
                        <div class="text-[11px] uppercase tracking-widest font-black text-indigo-500 mb-1.5 flex items-center justify-between">
                          <span>Buổi {{ session.sessionIndex }}</span>
                          <el-icon v-if="session.sessionIndex === 1" class="text-orange-500 text-lg" title="Kickoff Pool"><LocationInformation /></el-icon>
                        </div>
                        <div class="text-sm font-bold text-gray-800 line-clamp-2 leading-snug" :title="getBlueprintName(session.blueprintId)">
                          {{ getBlueprintName(session.blueprintId) }}
                        </div>
                      </div>

                      <div v-if="idx < row.sessions.length - 1" class="flex flex-col items-center justify-center text-indigo-300">
                        <el-icon class="text-2xl font-black"><ArrowRightBold /></el-icon>
                      </div>
                    </template>
                  </div>

                  <div v-if="!row.sessions || row.sessions.length === 0" class="text-sm text-gray-400 italic py-4">
                    Gói lộ trình này chưa có cấu hình buổi học nào.
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="Tên Gói" prop="name" min-width="200">
              <template #default="{ row }">
                <div class="font-bold" :class="row.isActive ? 'text-gray-800' : 'text-gray-400 line-through'">{{ row.name }}</div>
                <div class="text-xs text-gray-500">{{ row.targetAgeGroup }} | {{ row.totalSessions }} buổi</div>
              </template>
            </el-table-column>

            <el-table-column label="Quy mô" width="100" align="center">
              <template #default="{ row }">{{ row.minStudents }} - {{ row.maxStudents }} hs</template>
            </el-table-column>

            <el-table-column label="Giá bán" width="120" align="right">
              <template #default="{ row }">
                <span class="font-bold" :class="row.isActive ? 'text-emerald-600' : 'text-gray-400'">{{ formatCurrency(row.price) }}</span>
              </template>
            </el-table-column>

            <el-table-column label="Bán" width="80" align="center">
              <template #default="{ row }">
                <el-switch v-model="row.isActive" inline-prompt active-text="Bật" inactive-text="Tắt" :disabled="!authStore.hasPermission('COACHING_PRODUCT_MANAGE')" :before-change="() => confirmTogglePathway(row)" />
              </template>
            </el-table-column>

            <el-table-column label="Thao tác" width="80" align="center">
              <template #default="{ row }">
                <BaseButton v-permission="'COACHING_PRODUCT_MANAGE'" variant="ghost" size="sm" class="text-indigo-600" @click="editPathway(row)">Sửa</BaseButton>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import type { FormInstance, FormRules } from "element-plus";
import { ElMessage, ElMessageBox } from "element-plus";
import { Box, EditPen, CirclePlus, Refresh, Guide, ArrowRightBold, LocationInformation } from '@element-plus/icons-vue';
import { useAdminStore } from "../stores/admin.store";
import AdminService, { type PathwayDetailResponse } from "../services/admin.service";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import request from "@/shared/services/request"; 

import BaseButton from '@/shared/components/base/BaseButton.vue';

const feedbackForms = ref<any[]>([]);
const authStore = useAuthStore();
const store = useAdminStore();

const isSubmitting = ref(false);
const loadingList = ref(false);
const isEditing = ref(false);
const editingId = ref<number | null>(null);
const availableBlueprints = ref<any[]>([]);
const pathways = ref<PathwayDetailResponse[]>([]);

const formRef = ref<FormInstance>();
const form = ref({
  name: "",
  targetAgeGroup: "TARGET_9_11",
  price: 1500000,
  totalSessions: 3,
  minStudents: 6,
  maxStudents: 12,
  feedbackFormId: undefined as number | undefined,
  sessions: [
    { sessionIndex: 1, blueprintId: undefined as number | undefined },
    { sessionIndex: 2, blueprintId: undefined as number | undefined },
    { sessionIndex: 3, blueprintId: undefined as number | undefined },
  ],
});

// ==========================================
// BỘ RULES VALIDATE "THÉP" CHO FORM
// ==========================================
const rules = reactive<FormRules>({
  name: [
    { required: true, message: 'Vui lòng nhập tên gói lộ trình', trigger: 'blur' },
    { min: 5, max: 150, message: 'Tên gói phải từ 5 - 150 ký tự', trigger: 'blur' },
    { 
      pattern: /^[\p{L}\p{N}\s\-_.,()&]+$/u, 
      message: 'Tên gói chứa ký tự không hợp lệ! Vui lòng không nhập các ký tự đặc biệt lạ.', 
      trigger: 'blur' 
    }
  ],
  price: [
    { required: true, message: 'Vui lòng thiết lập giá bán', trigger: 'blur' },
    { type: 'number', min: 0, max: 100000000, message: 'Giá bán không hợp lệ (Tối đa 100 triệu)', trigger: 'blur' }
  ],
  minStudents: [
    { required: true, message: 'Bắt buộc nhập', trigger: 'blur' }
  ],
  maxStudents: [
    { required: true, message: 'Bắt buộc nhập', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (value < form.value.minStudents) {
          callback(new Error('Sĩ số Max phải ≥ Sĩ số Min!'));
        } else if (value > 100) {
          callback(new Error('Sĩ số tối đa không vượt quá 100'));
        } else {
          callback(); // Hợp lệ
        }
      }, 
      trigger: 'change' 
    }
  ]
});

// 🔥 THÊM Ở ĐÂY: Hàm check trùng lặp Blueprint phục vụ cho UI
const isBlueprintSelected = (blueprintId: number, currentIndex: number) => {
  return form.value.sessions.some((s, idx) => s.blueprintId === blueprintId && idx !== currentIndex);
};

const formatCurrency = (val: number) => {
  if (!val && val !== 0) return "0 ₫";
  return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(val);
};

const handleSessionsChange = (val: number | undefined) => {
  if (!val) return;
  const currentLength = form.value.sessions.length;
  if (val > currentLength) {
    for (let i = currentLength + 1; i <= val; i++) form.value.sessions.push({ sessionIndex: i, blueprintId: undefined });
  } else if (val < currentLength) {
    form.value.sessions.splice(val);
  }
};

const loadBlueprints = async () => {
  try {
    const res = await AdminService.getAllBlueprints();
    if (res.code === 1000) availableBlueprints.value = res.result || [];
  } catch (e) { console.error(e); }
};

const loadPathways = async () => {
  loadingList.value = true;
  try {
    const res = await AdminService.getAllPathways();
    if (res.code === 1000) pathways.value = res.result || [];
  } catch (e) { ElMessage.error("Không thể tải danh sách Gói lộ trình"); } 
  finally { loadingList.value = false; }
};

const editPathway = (row: any) => {
  isEditing.value = true;
  editingId.value = row.id;
  form.value = {
    name: row.name, targetAgeGroup: row.targetAgeGroup, price: row.price,
    totalSessions: row.totalSessions, minStudents: row.minStudents, maxStudents: row.maxStudents,
    feedbackFormId: row.feedbackFormId, sessions: row.sessions ? [...row.sessions] : [],
  };
};

const cancelEdit = () => {
  isEditing.value = false;
  editingId.value = null;
  form.value = {
    name: "", targetAgeGroup: "TARGET_9_11", feedbackFormId: undefined, price: 1500000,
    totalSessions: 3, minStudents: 6, maxStudents: 12, sessions: [],
  };
  handleSessionsChange(3);
  if (formRef.value) formRef.value.clearValidate();
};

const submitPathway = async () => {
  if (!formRef.value) return;

  // 🔥 THÊM Ở ĐÂY: Chốt chặn Validation trước khi gửi API để kiểm tra trùng lặp
  const selectedIds = form.value.sessions.map(s => s.blueprintId).filter(id => id !== undefined);
  const uniqueIds = new Set(selectedIds);
  if (selectedIds.length !== uniqueIds.size) {
    ElMessage.error('Mỗi buổi học phải chọn một giáo trình (Blueprint) khác nhau!');
    return;
  }
  
  // GỌI HÀM VALIDATE TRƯỚC KHI GỬI API
  await formRef.value.validate(async (valid) => {
    if (!valid) return; // Dừng lại ngay nếu lỗi form

    isSubmitting.value = true;
    try {
      const payload = {
        ...form.value,
        sessions: form.value.sessions.map((s) => ({ sessionIndex: s.sessionIndex, blueprintId: s.blueprintId as number }))
      };
      let success = false;
      if (isEditing.value && editingId.value) {
        success = await store.updatePathway(editingId.value, payload);
      } else {
        const res = await AdminService.createPathway(payload);
        if (res.code === 1000) success = true;
      }
      if (success) {
        if (!isEditing.value) ElMessage.success("Đã đóng gói Lộ Trình thành công!");
        cancelEdit();
        loadPathways();
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || "Lỗi khi xử lý Gói lộ trình");
    } finally {
      isSubmitting.value = false;
    }
  });
};

const confirmTogglePathway = (row: any) => {
  const actionName = row.isActive ? "TẮT" : "BẬT";
  return new Promise<boolean>((resolve, reject) => {
    ElMessageBox.confirm(`Bạn có chắc chắn muốn ${actionName} gói lộ trình "${row.name}" không?`, "Xác nhận thao tác", { confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "warning" })
      .then(async () => {
        const success = await store.togglePathwayStatus(row.id);
        if (success) resolve(true); else reject(new Error("Lỗi API"));
      }).catch(() => reject(new Error("Đã hủy thao tác")));
  });
};

const loadFeedbackForms = async () => {
  try {
    const res: any = await request.get('/admin/feedback-forms', {
      params: { appliesTo: 'GROUP_COACHING', isActive: true, page: 1, size: 100 }
    });
    if (res.code === 1000 || res.code === 200) feedbackForms.value = res.result?.content || res.result || [];
  } catch (e) { console.error("Lỗi tải form feedback", e); }
};

const sortSessions = (sessions: any[]) => {
  if (!sessions) return [];
  // Sắp xếp các buổi học theo đúng thứ tự 1 -> N
  return [...sessions].sort((a, b) => a.sessionIndex - b.sessionIndex);
};

const getBlueprintName = (blueprintId: number) => {
  // Lấy tên Blueprint từ danh sách availableBlueprints đã load sẵn
  const bp = availableBlueprints.value.find(b => b.id === blueprintId);
  return bp ? bp.name : `Giáo trình cũ (ID: ${blueprintId})`;
};

onMounted(() => {
  loadBlueprints();
  loadPathways();
  loadFeedbackForms();
});
</script>
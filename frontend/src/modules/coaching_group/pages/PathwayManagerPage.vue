// frontend/src/modules/coaching_group/pages/PathwayManagerPage.vue
<template>
  <div class="p-4 md:p-8 bg-[#f8fafc] min-h-screen font-sans">
    
    <div class="mb-8 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
      <div>
        <h1 class="text-2xl font-black text-slate-800 tracking-tight flex items-center gap-3">
          <div class="p-2.5 bg-indigo-600 text-white rounded-xl shadow-md shadow-indigo-200">
            <el-icon><Box /></el-icon>
          </div>
          Quản Lý Gói Lộ Trình (Pathways)
        </h1>
        <p class="text-slate-500 text-sm mt-2 font-medium">
          Thiết kế và đóng gói các buổi học thành một lộ trình hoàn chỉnh để xuất bản cho học viên.
        </p>
      </div>
      <BaseButton variant="outline" @click="loadPathways" :loading="loadingList" class="!rounded-xl shadow-sm bg-white hover:bg-slate-50 border-slate-200 text-slate-700">
        <el-icon class="mr-2"><Refresh /></el-icon> Tải lại dữ liệu
      </BaseButton>
    </div>

    <div class="grid grid-cols-1 xl:grid-cols-12 gap-8">
      
      <div class="xl:col-span-4 2xl:col-span-3 flex flex-col gap-6" v-permission="'COACHING_PRODUCT_MANAGE'">
        
        <div class="bg-white rounded-2xl border border-slate-200 shadow-sm sticky top-6 flex flex-col overflow-hidden max-h-[calc(100vh-2rem)]">
          <div class="px-6 py-5 border-b border-slate-100 bg-slate-50/50 flex justify-between items-center z-10">
            <h3 class="font-extrabold text-slate-800 flex items-center gap-2 text-base">
              <span class="flex items-center justify-center w-8 h-8 rounded-lg shadow-sm" :class="isEditing ? 'bg-amber-100 text-amber-700' : 'bg-emerald-100 text-emerald-700'">
                <el-icon v-if="isEditing"><EditPen /></el-icon>
                <el-icon v-else><CirclePlus /></el-icon>
              </span>
              {{ isEditing ? "Cập nhật Lộ Trình" : "Tạo Mới Lộ Trình" }}
            </h3>
            <button v-if="isEditing" @click="cancelEdit" class="text-xs font-bold text-slate-500 hover:text-rose-600 transition-colors bg-white border border-slate-200 hover:border-rose-200 hover:bg-rose-50 px-3 py-1.5 rounded-lg shadow-sm">
              Hủy sửa
            </button>
          </div>

          <div class="flex-1 overflow-y-auto p-6 custom-scrollbar">
            <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
              
              <div class="mb-8">
                <div class="text-xs font-black text-slate-400 uppercase tracking-widest mb-4 flex items-center gap-2">
                  <div class="w-1.5 h-1.5 rounded-full bg-slate-400"></div> Thông tin chung
                </div>
                
                <el-form-item label="Tên Gói Lộ Trình" prop="name" class="font-bold text-slate-700">
                  <el-input v-model="form.name" placeholder="Ví dụ: Lộ trình Web Dev 0 to 1" clearable class="custom-input" />
                </el-form-item>

                <el-form-item label="Đối tượng mục tiêu" prop="targetAgeGroup" class="font-bold text-slate-700">
                  <el-select v-model="form.targetAgeGroup" class="w-full custom-select">
                    <el-option label="Học sinh Lớp 9 - 11" value="TARGET_9_11" />
                    <el-option label="Học sinh Lớp 12 & Sinh viên" value="TARGET_12" />
                  </el-select>
                </el-form-item>

                <el-form-item label="Biểu mẫu Feedback (Sau khi học)" class="font-bold text-slate-700 mb-0">
                  <el-select v-model="form.feedbackFormId" placeholder="-- Chọn form đánh giá --" class="w-full custom-select" clearable filterable>
                    <el-option v-for="f in feedbackForms" :key="f.id" :label="f.name" :value="f.id" />
                  </el-select>
                </el-form-item>
              </div>

              <div class="mb-8 p-5 bg-indigo-50/40 border border-indigo-100 rounded-2xl">
                <div class="text-xs font-black text-indigo-400 uppercase tracking-widest mb-4 flex items-center gap-2">
                  <div class="w-1.5 h-1.5 rounded-full bg-indigo-400"></div> Cấu hình Kinh doanh
                </div>

                <div class="grid grid-cols-2 gap-4">
                  <el-form-item label="Giá trọn gói (VNĐ)" prop="price" class="col-span-2 font-bold text-slate-700">
                    <el-tooltip :disabled="!isEditing" content="Giá đã cố định sau khi phát hành. Hãy tạo gói mới nếu muốn đổi giá!" placement="top">
                      <div class="w-full">
                        <el-input-number v-model="form.price" :min="0" :max="100000000" :step="100000" class="!w-full custom-input-number" controls-position="right" :disabled="isEditing" />
                      </div>
                    </el-tooltip>
                  </el-form-item>

                  <el-form-item label="Tổng số buổi" prop="totalSessions" class="col-span-2 font-bold text-slate-700">
                    <el-tooltip :disabled="!isEditing" content="Số buổi đã cố định. Hãy tạo gói mới nếu muốn thay đổi!" placement="top">
                      <div class="w-full">
                        <el-input-number v-model="form.totalSessions" :min="1" :max="50" @change="handleSessionsChange" class="!w-full custom-input-number" controls-position="right" :disabled="isEditing" />
                      </div>
                    </el-tooltip>
                  </el-form-item>

                  <el-form-item label="Sĩ số Min" prop="minStudents" class="font-bold text-slate-700 mb-0">
                    <el-input-number v-model="form.minStudents" :min="1" :max="100" class="!w-full custom-input-number" controls-position="right" />
                  </el-form-item>

                  <el-form-item label="Sĩ số Max" prop="maxStudents" class="font-bold text-slate-700 mb-0">
                    <el-input-number v-model="form.maxStudents" :min="1" :max="100" class="!w-full custom-input-number" controls-position="right" />
                  </el-form-item>
                </div>
              </div>

              <div>
                <div class="text-xs font-black text-emerald-500 uppercase tracking-widest mb-4 flex items-center gap-2">
                  <div class="w-1.5 h-1.5 rounded-full bg-emerald-500"></div> Xây dựng Lộ trình (Flow)
                </div>

                <div class="relative pl-3 border-l-2 border-emerald-100 ml-3 space-y-5 pb-2">
                  <div v-for="(session, index) in form.sessions" :key="index" class="relative">
                    <div class="absolute -left-[18px] top-3 w-3 h-3 rounded-full bg-white border-2" :class="session.blueprintId ? 'border-emerald-400' : 'border-slate-300'"></div>
                    
                    <div class="bg-white border rounded-xl p-3 shadow-sm transition-colors" :class="session.blueprintId ? 'border-emerald-200' : 'border-slate-200 hover:border-indigo-300'">
                      <div class="text-[10px] font-black text-slate-400 uppercase tracking-widest mb-2">
                        Buổi học thứ {{ session.sessionIndex }}
                      </div>
                      <el-form-item class="!mb-0" :prop="`sessions.${index}.blueprintId`" :rules="{ required: true, message: 'Vui lòng chọn giáo trình', trigger: 'change' }">
                        <el-select v-model="session.blueprintId" placeholder="Map với Blueprint..." class="w-full custom-select" filterable :disabled="isEditing">
                          <el-option 
                            v-for="bp in availableBlueprints" 
                            :key="bp.id" 
                            :label="bp.name" 
                            :value="bp.id" 
                            :disabled="!bp.isActive || isBlueprintSelected(bp.id, index)"
                          >
                            <div class="flex justify-between items-center w-full">
                              <span :class="bp.isActive ? 'text-slate-800 font-semibold' : 'text-slate-400 line-through'">{{ bp.name }}</span>
                              <span v-if="!bp.isActive" class="text-rose-500 text-[10px] font-black uppercase tracking-wider bg-rose-50 px-2 py-0.5 rounded">Khóa</span>
                              <span v-else-if="isBlueprintSelected(bp.id, index)" class="text-orange-500 text-[10px] font-black uppercase tracking-wider bg-orange-50 px-2 py-0.5 rounded">Đã chọn</span>
                            </div>
                          </el-option>
                        </el-select>
                      </el-form-item>
                    </div>
                  </div>
                </div>
              </div>

            </el-form>
          </div>

          <div class="p-4 border-t border-slate-100 bg-white">
            <BaseButton :variant="isEditing ? 'warning' : 'primary'" class="w-full !h-12 text-base shadow-lg shadow-indigo-200/50 !rounded-xl" :loading="isSubmitting" @click="submitPathway">
              <span class="font-extrabold tracking-wide">{{ isEditing ? "LƯU CẬP NHẬT LỘ TRÌNH" : "ĐÓNG GÓI & XUẤT BẢN" }}</span>
            </BaseButton>
          </div>
        </div>
      </div>

      <div class="xl:col-span-8 2xl:col-span-9 flex flex-col h-full">
        <el-card shadow="never" class="rounded-2xl border-slate-200 h-full shadow-sm flex flex-col overflow-hidden w-full">
          <el-table 
            :data="paginatedPathways" 
            v-loading="loadingList" 
            stripe 
            height="calc(100vh - 250px)"
            :header-cell-style="{ background: '#f8fafc', color: '#64748b', fontWeight: '800', textTransform: 'uppercase', fontSize: '11px', letterSpacing: '0.05em' }"
            class="custom-table w-full flex-grow"
          >
            <el-table-column type="expand">
              <template #default="{ row }">
                <div class="p-8 bg-slate-50 mx-4 my-3 rounded-2xl border border-slate-200 shadow-inner">
                  <h4 class="font-black text-slate-700 mb-6 flex items-center gap-2 uppercase tracking-widest text-[11px]">
                    <el-icon class="text-lg text-emerald-500"><Guide /></el-icon> Bản đồ Lộ trình (Journey Map)
                  </h4>
                  
                  <div class="relative flex items-start gap-4 overflow-x-auto pb-6 custom-scrollbar px-2">
                    <div class="absolute top-[38px] left-8 right-8 h-1 bg-slate-200 rounded-full z-0" v-if="row.sessions && row.sessions.length > 1"></div>

                    <template v-for="(session, idx) in sortSessions(row.sessions)" :key="session.sessionIndex">
                      
                      <div class="relative z-10 flex flex-col items-center w-[220px] shrink-0 group cursor-default">
                        
                        <div class="w-10 h-10 rounded-full bg-white border-4 border-slate-100 shadow-sm flex items-center justify-center font-black text-slate-400 mb-3 group-hover:border-indigo-100 group-hover:text-indigo-600 transition-colors z-10">
                          {{ session.sessionIndex }}
                        </div>

                        <div class="bg-white border border-slate-200 w-full p-4 rounded-xl shadow-sm group-hover:-translate-y-1 group-hover:shadow-md group-hover:border-indigo-300 transition-all duration-300">
                          <div class="text-[10px] uppercase tracking-widest font-black text-indigo-500 mb-1.5 flex items-center justify-between">
                            <span>Step {{ session.sessionIndex }}</span>
                            <el-icon v-if="session.sessionIndex === 1" class="text-orange-500 text-sm"><LocationInformation /></el-icon>
                          </div>
                          <div class="text-sm font-bold text-slate-700 line-clamp-3 leading-relaxed" :title="getBlueprintName(session.blueprintId)">
                            {{ getBlueprintName(session.blueprintId) }}
                          </div>
                        </div>

                      </div>
                    </template>
                  </div>

                  <div v-if="!row.sessions || row.sessions.length === 0" class="text-sm font-medium text-slate-400 py-8 text-center border-2 border-dashed border-slate-200 rounded-xl bg-white">
                    Gói lộ trình này hiện đang trống, chưa được thiết lập buổi học nào.
                  </div>
                </div>
              </template>
            </el-table-column>

            <el-table-column label="Thông tin Gói" prop="name" min-width="260">
              <template #default="{ row }">
                <div class="flex items-center gap-3">
                  <div class="w-10 h-10 rounded-lg flex items-center justify-center shrink-0" :class="row.isActive ? 'bg-indigo-50 text-indigo-600' : 'bg-slate-100 text-slate-400'">
                    <el-icon class="text-xl"><Box /></el-icon>
                  </div>
                  <div>
                    <div class="font-extrabold text-[13px] leading-tight" :class="row.isActive ? 'text-slate-800' : 'text-slate-400'">{{ row.name }}</div>
                    <div class="text-[11px] text-slate-500 font-semibold mt-1 flex items-center gap-2">
                      <span class="bg-slate-100 border border-slate-200 px-1.5 py-0.5 rounded text-slate-600">{{ row.targetAgeGroup === 'TARGET_9_11' ? 'Lớp 9-11' : 'Lớp 12+' }}</span>
                      <span class="text-slate-400">•</span>
                      <span>{{ row.totalSessions }} buổi</span>
                    </div>
                  </div>
                </div>
              </template>
            </el-table-column>

            <el-table-column label="Quy mô" width="100" align="center">
              <template #default="{ row }">
                <div class="font-bold text-slate-600 text-xs bg-slate-50 border border-slate-100 py-1 px-2 rounded-lg inline-block">
                  {{ row.minStudents }} - {{ row.maxStudents }}
                </div>
              </template>
            </el-table-column>

            <el-table-column label="Giá bán" width="140" align="right">
              <template #default="{ row }">
                <span class="font-black text-sm tracking-tight" :class="row.isActive ? 'text-emerald-600' : 'text-slate-400'">
                  {{ formatCurrency(row.price) }}
                </span>
              </template>
            </el-table-column>

            <el-table-column label="Xuất bản" width="100" align="center">
              <template #default="{ row }">
                <el-switch 
                  v-model="row.isActive" 
                  inline-prompt 
                  active-text="ON" 
                  inactive-text="OFF" 
                  style="--el-switch-on-color: #10b981; --el-switch-off-color: #cbd5e1"
                  :disabled="!authStore.hasPermission('COACHING_PRODUCT_MANAGE')" 
                  :before-change="() => confirmTogglePathway(row)" 
                />
              </template>
            </el-table-column>

            <el-table-column label="Thao tác" width="90" align="center" fixed="right">
              <template #default="{ row }">
                <button 
                  v-permission="'COACHING_PRODUCT_MANAGE'" 
                  @click="editPathway(row)"
                  class="w-8 h-8 rounded-lg bg-white border border-slate-200 hover:border-indigo-300 hover:bg-indigo-50 hover:text-indigo-600 text-slate-500 flex items-center justify-center transition-all shadow-sm mx-auto"
                  title="Chỉnh sửa Lộ trình"
                >
                  <el-icon><EditPen /></el-icon>
                </button>
              </template>
            </el-table-column>
          </el-table>

          <div class="px-6 py-4 border-t border-slate-100 flex items-center justify-between bg-white mt-auto">
            <span class="text-sm font-medium text-slate-500">
              Tổng số <span class="font-bold text-indigo-600">{{ totalPathways }}</span> lộ trình
            </span>
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="sizes, prev, pager, next"
              :total="totalPathways"
              background
            />
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from "vue";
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

// ==========================================
// STATE PHÂN TRANG (PAGINATION)
// ==========================================
const currentPage = ref(1);
const pageSize = ref(10);

const totalPathways = computed(() => pathways.value.length);
const paginatedPathways = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return pathways.value.slice(start, end);
});

// Form state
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

// HÀM UI: Check trùng Blueprint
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
    if (res.code === 1000) {
      pathways.value = res.result || [];
      currentPage.value = 1; // Reset về trang 1 mỗi khi reload
    }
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

  const selectedIds = form.value.sessions.map(s => s.blueprintId).filter(id => id !== undefined);
  const uniqueIds = new Set(selectedIds);
  if (selectedIds.length !== uniqueIds.size) {
    ElMessage.error('Mỗi buổi học phải chọn một giáo trình (Blueprint) khác nhau!');
    return;
  }
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return; 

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
    ElMessageBox.confirm(`Bạn có chắc chắn muốn ${actionName} xuất bản gói lộ trình "${row.name}" không?`, "Xác nhận thao tác", { confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "warning" })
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
  return [...sessions].sort((a, b) => a.sessionIndex - b.sessionIndex);
};

const getBlueprintName = (blueprintId: number) => {
  const bp = availableBlueprints.value.find(b => b.id === blueprintId);
  return bp ? bp.name : `Giáo trình cũ (ID: ${blueprintId})`;
};

onMounted(() => {
  loadBlueprints();
  loadPathways();
  loadFeedbackForms();
});
</script>

<style scoped>
/* Ghi đè CSS cho Table của Element Plus mượt mà hơn */
.custom-table {
  --el-table-border-color: transparent;
  --el-table-row-hover-bg-color: #f1f5f9;
}
.custom-table :deep(th.el-table__cell) {
  border-bottom: 2px solid #e2e8f0 !important;
}
.custom-table :deep(td.el-table__cell) {
  border-bottom: 1px solid #f1f5f9 !important;
  padding: 12px 0;
}

/* Tùy chỉnh Paginator của Element Plus cho hiện đại */
:deep(.el-pagination.is-background .btn-next),
:deep(.el-pagination.is-background .btn-prev),
:deep(.el-pagination.is-background .el-pager li) {
  background-color: #f1f5f9;
  border-radius: 8px;
  border: 1px solid transparent;
  color: #64748b;
  font-weight: 600;
  transition: all 0.2s;
}
:deep(.el-pagination.is-background .el-pager li:hover) {
  color: #4f46e5;
  border-color: #c7d2fe;
}
:deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #4f46e5 !important;
  color: white;
  box-shadow: 0 4px 6px -1px rgba(79, 70, 229, 0.2);
}

/* Custom CSS cho Form Input để đè style mặc định của Element Plus */
:deep(.custom-input .el-input__wrapper),
:deep(.custom-select .el-input__wrapper),
:deep(.custom-input-number .el-input__wrapper) {
  box-shadow: 0 1px 2px 0 rgb(0 0 0 / 0.05);
  border-radius: 0.5rem;
  background-color: #ffffff;
}
:deep(.custom-input .el-input__wrapper.is-focus),
:deep(.custom-select .el-input__wrapper.is-focus),
:deep(.custom-input-number .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #4f46e5 inset;
}

/* Tùy chỉnh thanh cuộn siêu mượt (Scrollbar) */
.custom-scrollbar::-webkit-scrollbar {
  height: 6px;
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}
</style>
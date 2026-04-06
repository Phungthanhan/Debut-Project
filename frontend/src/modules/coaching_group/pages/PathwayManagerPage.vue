<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6 flex justify-between items-center">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">
          Cấu hình Gói Lộ Trình (Pathways) 📦
        </h1>
        <p class="text-gray-500 text-sm mt-1">
          Đóng gói các buổi học thành một lộ trình hoàn chỉnh để học viên mua.
        </p>
      </div>
      <el-button @click="loadPathways" :loading="loadingList" icon="Refresh"
        >Làm mới danh sách</el-button
      >
    </div>

    <div class="grid grid-cols-1 xl:grid-cols-2 gap-6">
      <div class="xl:col-span-1" v-permission="'COACHING_PRODUCT_MANAGE'">
        <el-card shadow="never" class="rounded-xl border-gray-200 sticky top-6">
          <template #header>
            <div class="flex justify-between items-center">
              <h3 class="font-bold text-gray-800">
                {{
                  isEditing
                    ? "✏️ Cập nhật Gói Lộ Trình"
                    : "✨ Tạo Gói Lộ Trình mới"
                }}
              </h3>
              <el-button
                v-if="isEditing"
                type="info"
                link
                size="small"
                @click="cancelEdit"
                >Hủy sửa</el-button
              >
            </div>
          </template>

          <el-form label-position="top" @submit.prevent>
            <div class="grid grid-cols-2 gap-4">
              <el-form-item label="Tên Gói (Sản phẩm)" class="col-span-2">
                <el-input
                  v-model="form.name"
                  placeholder="VD: Khóa Luyện Thi Định Hướng Khối D"
                />
              </el-form-item>

              <el-form-item label="Form Feedback (Mẫu đánh giá)" class="col-span-2">
                <el-select 
                  v-model="form.feedbackFormId" 
                  placeholder="Chọn form đánh giá (Chỉ hiển thị loại Group Coaching)..." 
                  class="w-full" 
                  clearable 
                  filterable
                >
                  <el-option 
                    v-for="f in feedbackForms" 
                    :key="f.id" 
                    :label="f.name" 
                    :value="f.id" 
                  />
                </el-select>
              </el-form-item>

              <el-form-item label="Đối tượng (Target)">
                <el-select v-model="form.targetAgeGroup" class="w-full">
                  <el-option label="Lớp 9 - 11" value="TARGET_9_11" />
                  <el-option label="Lớp 12" value="TARGET_12" />
                </el-select>
              </el-form-item>

              <el-form-item label="Giá trọn gói (VNĐ)">
                <el-tooltip
                  :disabled="!isEditing"
                  content="Không được sửa Giá của Gói đang kinh doanh. Hãy tạo gói mới!"
                  placement="top"
                >
                  <div>
                    <el-input-number
                      v-model="form.price"
                      :min="0"
                      :step="100000"
                      class="w-full"
                      controls-position="right"
                      :disabled="isEditing"
                    />
                  </div>
                </el-tooltip>
              </el-form-item>

              <el-form-item label="Tổng số buổi học">
                <el-tooltip
                  :disabled="!isEditing"
                  content="Không được sửa Số buổi học. Hãy tạo gói mới!"
                  placement="top"
                >
                  <div>
                    <el-input-number
                      v-model="form.totalSessions"
                      :min="1"
                      :max="20"
                      @change="handleSessionsChange"
                      class="w-full"
                      controls-position="right"
                      :disabled="isEditing"
                    />
                  </div>
                </el-tooltip>
              </el-form-item>

              <div class="flex gap-2">
                <el-form-item label="Sĩ số Min" class="w-1/2">
                  <el-input-number
                    v-model="form.minStudents"
                    :min="1"
                    class="w-full"
                    controls-position="right"
                  />
                </el-form-item>
                <el-form-item label="Sĩ số Max" class="w-1/2">
                  <el-input-number
                    v-model="form.maxStudents"
                    :min="1"
                    class="w-full"
                    controls-position="right"
                  />
                </el-form-item>
              </div>
            </div>

            <el-divider border-style="dashed"
              >Thiết kế Giáo trình từng buổi</el-divider
            >

            <div
              v-for="(session, index) in form.sessions"
              :key="index"
              class="flex gap-4 mb-3 items-end"
            >
              <el-form-item
                :label="`Buổi ${session.sessionIndex}`"
                class="flex-grow mb-0"
              >
                <el-select
                  v-model="session.blueprintId"
                  placeholder="Chọn giáo trình (Blueprint)..."
                  class="w-full"
                  filterable
                  :disabled="isEditing"
                >
                  <el-option
                    v-for="bp in availableBlueprints"
                    :key="bp.id"
                    :label="bp.name"
                    :value="bp.id"
                    :disabled="!bp.isActive"
                  >
                    <span
                      class="float-left"
                      :class="bp.isActive ? 'text-gray-800' : 'text-gray-300'"
                      >{{ bp.name }}</span
                    >
                    <span
                      v-if="!bp.isActive"
                      class="float-right text-red-400 text-xs"
                      >Đã khóa</span
                    >
                  </el-option>
                </el-select>
              </el-form-item>
            </div>

            <el-button
              :type="isEditing ? 'warning' : 'success'"
              size="large"
              class="w-full font-bold mt-4"
              :loading="isSubmitting"
              @click="submitPathway"
            >
              {{ isEditing ? "Lưu Thay Đổi" : "Đóng Gói Xuất Bản" }}
            </el-button>
          </el-form>
        </el-card>
      </div>

      <div class="xl:col-span-1">
        <el-card shadow="never" class="rounded-xl border-gray-200 h-full">
          <el-table
            :data="pathways"
            v-loading="loadingList"
            stripe
            border
            height="600px"
          >
            <el-table-column label="Tên Gói" prop="name" min-width="200">
              <template #default="{ row }">
                <div
                  class="font-bold"
                  :class="
                    row.isActive
                      ? 'text-gray-800'
                      : 'text-gray-400 line-through'
                  "
                >
                  {{ row.name }}
                </div>
                <div class="text-xs text-gray-500">
                  {{ row.targetAgeGroup }} | {{ row.totalSessions }} buổi
                </div>
              </template>
            </el-table-column>

            <el-table-column label="Quy mô" width="100" align="center">
              <template #default="{ row }">
                {{ row.minStudents }} - {{ row.maxStudents }} hs
              </template>
            </el-table-column>

            <el-table-column label="Giá bán" width="120" align="right">
              <template #default="{ row }">
                <span
                  class="font-bold"
                  :class="row.isActive ? 'text-green-600' : 'text-gray-400'"
                  >{{ formatCurrency(row.price) }}</span
                >
              </template>
            </el-table-column>

            <el-table-column label="Bán" width="80" align="center">
              <template #default="{ row }">
                <el-switch
                  v-model="row.isActive"
                  inline-prompt
                  active-text="Bật"
                  inactive-text="Tắt"
                  :disabled="
                    !authStore.hasPermission('COACHING_PRODUCT_MANAGE')
                  "
                  :before-change="() => confirmTogglePathway(row)"
                />
              </template>
            </el-table-column>

            <el-table-column label="Thao tác" width="70" align="center">
              <template #default="{ row }">
                <el-button
                  v-permission="'COACHING_PRODUCT_MANAGE'"
                  type="primary"
                  link
                  size="small"
                  @click="editPathway(row)"
                  >Sửa</el-button
                >
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { useAdminStore } from "../stores/admin.store";
import AdminService, {
  type BlueprintResponse,
  type PathwayDetailResponse,
} from "../services/admin.service";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import request from "@/shared/services/request"; 

const feedbackForms = ref<any[]>([]);
const authStore = useAuthStore();
const store = useAdminStore();
// ... (Phần logic script bên dưới giữ nguyên y hệt của bạn) ...
const isSubmitting = ref(false);
const loadingList = ref(false);
const isEditing = ref(false);
const editingId = ref<number | null>(null);
const availableBlueprints = ref<any[]>([]);
const pathways = ref<PathwayDetailResponse[]>([]);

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

const formatCurrency = (val: number) => {
  if (!val && val !== 0) return "0 ₫";
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(val);
};

const handleSessionsChange = (val: number | undefined) => {
  if (!val) return;
  const currentLength = form.value.sessions.length;
  if (val > currentLength) {
    for (let i = currentLength + 1; i <= val; i++)
      form.value.sessions.push({ sessionIndex: i, blueprintId: undefined });
  } else if (val < currentLength) {
    form.value.sessions.splice(val);
  }
};

const loadBlueprints = async () => {
  try {
    const res = await AdminService.getAllBlueprints();
    if (res.code === 1000) availableBlueprints.value = res.result || [];
  } catch (e) {
    console.error(e);
  }
};

const loadPathways = async () => {
  loadingList.value = true;
  try {
    const res = await AdminService.getAllPathways();
    if (res.code === 1000) pathways.value = res.result || [];
  } catch (e) {
    ElMessage.error("Không thể tải danh sách Gói lộ trình");
  } finally {
    loadingList.value = false;
  }
};

const editPathway = (row: any) => {
  isEditing.value = true;
  editingId.value = row.id;
  form.value = {
    name: row.name,
    targetAgeGroup: row.targetAgeGroup,
    price: row.price,
    totalSessions: row.totalSessions,
    minStudents: row.minStudents,
    maxStudents: row.maxStudents,
    feedbackFormId: row.feedbackFormId,
    sessions: row.sessions ? [...row.sessions] : [],
  };
};

const cancelEdit = () => {
  isEditing.value = false;
  editingId.value = null;
  form.value = {
    name: "",
    targetAgeGroup: "TARGET_9_11",
    feedbackFormId: undefined,
    price: 1500000,
    totalSessions: 3,
    minStudents: 6,
    maxStudents: 12,
    sessions: [],
  };
  handleSessionsChange(3);
};

const submitPathway = async () => {
  if (!form.value.name) return ElMessage.warning("Vui lòng nhập tên Gói");
  const hasEmptySession = form.value.sessions.some((s) => !s.blueprintId);
  if (hasEmptySession)
    return ElMessage.warning(
      "Vui lòng chọn đủ giáo trình cho tất cả các buổi học!",
    );

  isSubmitting.value = true;
  try {
    const payload = {
      ...form.value,
      sessions: form.value.sessions.map((s) => ({
        sessionIndex: s.sessionIndex,
        blueprintId: s.blueprintId as number,
      })),
    };
    let success = false;
    if (isEditing.value && editingId.value) {
      success = await store.updatePathway(editingId.value, payload);
    } else {
      const res = await AdminService.createPathway(payload);
      if (res.code === 1000) success = true;
    }
    if (success) {
      if (!isEditing.value)
        ElMessage.success("Đã đóng gói Lộ Trình thành công!");
      cancelEdit();
      loadPathways();
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Lỗi khi xử lý Gói lộ trình");
  } finally {
    isSubmitting.value = false;
  }
};

const confirmTogglePathway = (row: any) => {
  const actionName = row.isActive ? "TẮT" : "BẬT";
  return new Promise<boolean>((resolve, reject) => {
    ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${actionName} gói lộ trình "${row.name}" không?`,
      "Xác nhận thao tác",
      { confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "warning" },
    )
      .then(async () => {
        const success = await store.togglePathwayStatus(row.id);
        if (success) resolve(true);
        else reject(new Error("Lỗi API"));
      })
      .catch(() => reject(new Error("Đã hủy thao tác")));
  });
};

// 🔥 HÀM TẢI DANH SÁCH FORM FEEDBACK (ĐÃ FIX 404)
const loadFeedbackForms = async () => {
  try {
    const res: any = await request.get('/admin/feedback-forms', {
      params: { 
        appliesTo: 'GROUP_COACHING', 
        isActive: true,
        page: 1,
        size: 100 
      }
    });
    
    if (res.code === 1000 || res.code === 200) {
      feedbackForms.value = res.result?.content || res.result || [];
    }
  } catch (e) {
    console.error("Lỗi tải form feedback", e);
  }
};

onMounted(() => {
  loadBlueprints();
  loadPathways();
  loadFeedbackForms();
});
</script>

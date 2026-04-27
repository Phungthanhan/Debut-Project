<template>
  <div
    class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)] flex flex-col gap-6 bg-slate-50/50"
  >
    <div
      class="flex flex-col sm:flex-row sm:justify-between sm:items-end gap-4"
    >
      <div>
        <h1
          class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-3"
        >
          <span
            class="p-2.5 bg-indigo-600 text-white rounded-xl shadow-lg shadow-indigo-200 flex items-center justify-center"
          >
            <el-icon :size="24"><Document /></el-icon>
          </span>
          Quản lý Mẫu Giao tiếp
        </h1>
        <p class="text-slate-500 font-medium mt-2 ml-1">
          Đồng bộ và chuẩn bị nội dung tự động cho Email, Zalo và SMS.
        </p>
      </div>
      <div class="flex gap-3">
        <el-button
          v-if="activeTab === 'EMAIL'"
          type="primary"
          plain
          @click="store.syncBrevoAction"
          :loading="store.isSyncing"
          class="!rounded-xl font-bold !h-11 shadow-sm"
        >
          <el-icon class="mr-2"><Refresh /></el-icon> Đồng bộ Brevo
        </el-button>

        <el-button
          v-if="activeTab === 'ZALO'"
          type="primary"
          plain
          class="!rounded-xl font-bold !h-11 shadow-sm"
        >
          <el-icon class="mr-2"><Refresh /></el-icon> Đồng bộ Zalo OA
        </el-button>

        <el-button
          v-if="activeTab === 'SMS'"
          type="primary"
          class="!rounded-xl !bg-slate-800 !border-none font-bold shadow-md shadow-slate-300 !h-11 px-6"
          @click="openModal(null)"
        >
          <el-icon class="mr-2"><Plus /></el-icon> Thêm Mẫu SMS
        </el-button>
      </div>
    </div>

    <div
      class="bg-white rounded-3xl border border-slate-100 shadow-sm overflow-hidden flex-1 flex flex-col"
    >
      <el-tabs
        v-model="activeTab"
        class="custom-tabs px-6 pt-4"
        @tab-change="handleTabChange"
      >
        <el-tab-pane name="EMAIL">
          <template #label>
            <div
              class="flex items-center gap-2 font-bold uppercase tracking-wide text-xs"
            >
              <el-icon :size="16"><Message /></el-icon> Email (Brevo)
            </div>
          </template>
        </el-tab-pane>
        <el-tab-pane name="ZALO">
          <template #label>
            <div
              class="flex items-center gap-2 font-bold uppercase tracking-wide text-xs"
            >
              <el-icon :size="16"><ChatDotRound /></el-icon> Zalo ZNS
            </div>
          </template>
        </el-tab-pane>
        <el-tab-pane name="SMS">
          <template #label>
            <div
              class="flex items-center gap-2 font-bold uppercase tracking-wide text-xs"
            >
              <el-icon :size="16"><ChatLineSquare /></el-icon> SMS
            </div>
          </template>
        </el-tab-pane>
      </el-tabs>

      <div class="p-6 flex-1">
        <el-table
          :data="store.templates"
          v-loading="store.isLoading"
          class="w-full border border-slate-50 rounded-2xl overflow-hidden"
        >
          <el-table-column
            prop="providerTemplateId"
            label="ID Đối tác"
            width="120"
            align="center"
          >
            <template #default="scope">
              <span
                class="font-mono font-black text-xs bg-slate-100 text-slate-500 px-3 py-1.5 rounded-lg border border-slate-200"
              >
                #{{ scope.row.providerTemplateId }}
              </span>
            </template>
          </el-table-column>

          <el-table-column prop="name" label="Tên Mẫu">
            <template #default="scope">
              <p class="font-bold text-slate-800">{{ scope.row.name }}</p>
              <p
                class="text-xs text-slate-500 truncate mt-1 flex items-center gap-1"
                v-if="scope.row.subject"
              >
                <el-icon><Discount /></el-icon> {{ scope.row.subject }}
              </p>
            </template>
          </el-table-column>

          <el-table-column label="Biến số yêu cầu" min-width="200">
            <template #default="scope">
              <div class="flex flex-wrap gap-1.5">
                <el-tag
                  v-for="v in scope.row.requiredVariables"
                  :key="v"
                  size="small"
                  type="primary"
                  effect="light"
                  class="!rounded-md !border-indigo-100 !bg-indigo-50 !text-indigo-600 font-mono font-bold"
                >
                  {{ v }}
                </el-tag>
                <span
                  v-if="!scope.row.requiredVariables?.length"
                  class="text-xs text-slate-400 italic bg-slate-50 px-2 py-1 rounded-md"
                  >Không yêu cầu biến</span
                >
              </div>
            </template>
          </el-table-column>

          <el-table-column
            prop="isActive"
            label="Trạng thái"
            width="120"
            align="center"
          >
            <template #default="scope">
              <el-switch
                v-model="scope.row.isActive"
                :before-change="() => handleConfirmToggleStatus(scope.row)"
                @change="toggleStatus(scope.row)"
                class="!scale-110"
                active-color="#10b981"
              />
            </template>
          </el-table-column>

          <el-table-column label="Đồng bộ lúc" width="160" align="center">
            <template #default="scope">
              <span class="text-xs font-medium text-slate-500">{{
                formatDateTime(scope.row.lastSyncedAt)
              }}</span>
            </template>
          </el-table-column>

          <el-table-column
            fixed="right"
            width="160"
            align="right"
            label="Thao tác"
          >
            <template #default="scope">
              <el-button
                circle
                plain
                type="success"
                @click.stop="openTestModal(scope.row)"
                title="Gửi thử nghiệm"
              >
                <el-icon><Position /></el-icon>
              </el-button>

              <el-button
                v-if="activeTab === 'SMS'"
                circle
                plain
                type="primary"
                @click.stop="openModal(scope.row)"
                title="Sửa thông số"
              >
                <el-icon><EditPen /></el-icon>
              </el-button>

              <el-popconfirm
                title="Bạn có chắc muốn xóa mẫu này?"
                @confirm="handleDelete(scope.row.id)"
                confirm-button-text="Xóa"
                cancel-button-text="Hủy"
              >
                <template #reference>
                  <el-button
                    circle
                    plain
                    type="danger"
                    @click.stop
                    title="Xóa mẫu"
                  >
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </template>
              </el-popconfirm>
            </template>
          </el-table-column>

          <template #empty>
            <el-empty
              :description="
                activeTab === 'SMS'
                  ? 'Chưa có mẫu SMS nào'
                  : 'Bấm Đồng bộ để tải mẫu từ hệ thống về'
              "
            />
          </template>
        </el-table>
      </div>
    </div>

    <el-dialog
      v-model="isModalVisible"
      :title="editId ? 'Chỉnh sửa Mẫu SMS' : 'Thêm Mẫu SMS Mới'"
      width="600px"
      class="!rounded-3xl"
      destroy-on-close
    >
      <el-form
        :model="formData"
        :rules="rules"
        ref="formRef"
        label-position="top"
      >
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Kênh gửi">
            <el-select v-model="formData.channel" class="w-full" disabled>
              <el-option label="SMS" value="SMS" />
            </el-select>
          </el-form-item>
          <el-form-item label="Loại chiến dịch" prop="type">
            <el-select v-model="formData.type" class="w-full">
              <el-option label="Chung (General)" value="GENERAL" />
              <el-option label="Chào mừng (Welcome)" value="WELCOME" />
              <el-option label="Khuyến mãi (Promotion)" value="PROMOTION" />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item label="Tên gợi nhớ (Trên CRM)" prop="name">
          <el-input
            v-model="formData.name"
            placeholder="VD: Mẫu chúc mừng sinh nhật"
            class="!rounded-xl !h-11"
          />
        </el-form-item>

        <el-form-item
          label="Provider Template ID (Brandname SMS ID)"
          prop="providerTemplateId"
        >
          <el-input
            v-model="formData.providerTemplateId"
            placeholder="VD: 12345"
            class="!rounded-xl !h-11 font-mono"
          />
        </el-form-item>

        <el-form-item label="Khai báo Biến số (Nếu SMS có dùng biến)">
          <div
            class="w-full bg-slate-50 border border-slate-100 rounded-2xl p-4"
          >
            <div
              v-for="(v, index) in dynamicVars"
              :key="index"
              class="flex items-center gap-2 mb-3"
            >
              <el-select
                v-model="v.value"
                filterable
                allow-create
                default-first-option
                placeholder="Chọn hoặc gõ tên biến..."
                class="flex-1"
              >
                <el-option
                  v-for="av in store.availableVariables"
                  :key="av.key"
                  :label="`${av.key} - ${av.description}`"
                  :value="av.key"
                >
                  <span class="font-bold text-indigo-600">{{ av.key }}</span>
                  <span class="text-xs text-slate-400 ml-2">{{
                    av.description
                  }}</span>
                </el-option>
              </el-select>
              <el-button
                type="danger"
                plain
                circle
                @click="removeVariable(index)"
                class="!shadow-sm"
              >
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
            <el-button
              type="primary"
              plain
              class="!rounded-xl !border-dashed w-full"
              @click="addVariable"
            >
              <el-icon class="mr-1"><Plus /></el-icon> Thêm Biến Số Mới
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="flex justify-end gap-3 mt-4">
          <el-button
            @click="isModalVisible = false"
            class="!rounded-xl !h-10 font-bold"
            >Hủy bỏ</el-button
          >
          <el-button
            type="primary"
            @click="submitForm"
            :loading="isSaving"
            class="!rounded-xl !bg-slate-800 !border-none font-bold !h-10 px-8 shadow-md"
            >Lưu Mẫu SMS</el-button
          >
        </span>
      </template>
    </el-dialog>

    <el-dialog
      v-model="isTestModalVisible"
      title="Thử nghiệm Gửi tin"
      width="450px"
      class="!rounded-3xl"
    >
      <template #header>
        <div class="flex items-center gap-2 text-lg font-black text-slate-800">
          <span class="p-1.5 bg-emerald-100 text-emerald-600 rounded-lg"
            ><el-icon><Promotion /></el-icon
          ></span>
          Thử nghiệm Gửi tin
        </div>
      </template>

      <div class="py-2">
        <p class="text-sm text-slate-500 mb-6 leading-relaxed">
          Bạn đang gửi thử nghiệm mẫu
          <b class="text-indigo-600 bg-indigo-50 px-2 py-0.5 rounded font-mono"
            >#{{ currentTestRow?.providerTemplateId }}</b
          >. Hãy đảm bảo tài khoản nhận test được cấp quyền hợp lệ.
        </p>

        <el-form label-position="top">
          <el-form-item label="Thông tin người nhận" required>
            <el-input
              v-model="testRecipient"
              placeholder="Nhập Email (hoặc SĐT) người nhận test..."
              class="!rounded-xl !h-11"
            >
              <template #prefix
                ><el-icon><User /></el-icon
              ></template>
            </el-input>
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <div class="flex justify-end gap-3">
          <el-button
            @click="isTestModalVisible = false"
            class="!rounded-xl font-bold"
            >Đóng</el-button
          >
          <el-button
            type="success"
            @click="submitTestSend"
            :loading="isSaving"
            class="!rounded-xl !bg-emerald-500 !border-none font-bold shadow-md shadow-emerald-200 px-6"
          >
            <el-icon class="mr-1"><Position /></el-icon> Gửi Ngay
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useCrmTemplateStore } from "../stores/crm-template.store";
import type { FormInstance, FormRules } from "element-plus";
import { ElMessageBox, ElMessage } from "element-plus";
import dayjs from "dayjs";

// --- IMPORT ICONS ---
import {
  Document,
  Refresh,
  Plus,
  Message,
  ChatDotRound,
  ChatLineSquare,
  Position,
  EditPen,
  Delete,
  Discount,
  Promotion,
  User,
} from "@element-plus/icons-vue";

const store = useCrmTemplateStore();

// UI States
const activeTab = ref("EMAIL");
const isModalVisible = ref(false);
const isTestModalVisible = ref(false);
const isSaving = ref(false);
const editId = ref<number | null>(null);

const formRef = ref<FormInstance>();
const formData = ref({
  name: "",
  type: "GENERAL",
  channel: "SMS", // Giờ mặc định là SMS vì form này chỉ dùng cho SMS
  providerTemplateId: "",
  subject: "",
  isActive: true,
});

const dynamicVars = ref<{ value: string }[]>([]);

const testRecipient = ref("");
const currentTestRow = ref<any>(null);

const rules = ref<FormRules>({
  name: [{ required: true, message: "Vui lòng nhập tên mẫu", trigger: "blur" }],
  providerTemplateId: [
    { required: true, message: "Vui lòng nhập ID Đối tác", trigger: "blur" },
  ],
});

onMounted(() => {
  store.fetchTemplates(activeTab.value);
  store.fetchVariables();
});

const handleTabChange = () => {
  store.fetchTemplates(activeTab.value);
};

// --- MODAL LOGIC (CHỈ CÒN DÙNG CHO SMS) ---
const openModal = (row: any = null) => {
  if (row) {
    editId.value = row.id;
    formData.value = {
      name: row.name,
      type: row.type,
      channel: "SMS",
      providerTemplateId: row.providerTemplateId,
      subject: row.subject || "",
      isActive: row.isActive,
    };
    dynamicVars.value = (row.requiredVariables || []).map((v: string) => ({
      value: v,
    }));
  } else {
    editId.value = null;
    formData.value = {
      name: "",
      type: "GENERAL",
      channel: "SMS",
      providerTemplateId: "",
      subject: "",
      isActive: true,
    };
    dynamicVars.value = [];
  }
  isModalVisible.value = true;
};

const addVariable = () => {
  dynamicVars.value.push({ value: "" });
};

const removeVariable = (idx: number) => {
  dynamicVars.value.splice(idx, 1);
};

const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      isSaving.value = true;
      const payload = {
        ...formData.value,
        requiredVariables: dynamicVars.value
          .map((v) => v.value)
          .filter((v) => v.trim() !== ""),
      };

      const success = await store.saveTemplateAction(editId.value, payload);
      if (success) {
        isModalVisible.value = false;
        store.fetchTemplates(activeTab.value);
      }
      isSaving.value = false;
    }
  });
};

// --- HÀM XÁC NHẬN TRƯỚC KHI BẬT/TẮT ---
const handleConfirmToggleStatus = (row: any): Promise<boolean> => {
  const actionText = row.isActive ? 'TẮT' : 'BẬT';
  
  return new Promise((resolve, reject) => {
    ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${actionText} trạng thái của mẫu "${row.name}" không?`,
      'Xác nhận thao tác',
      {
        confirmButtonText: 'Đồng ý',
        cancelButtonText: 'Hủy',
        type: 'warning',
      }
    )
      .then(() => resolve(true)) // Cho phép el-switch thay đổi và gọi @change
      .catch(() => reject(new Error('Đã hủy'))); // Ngăn el-switch thay đổi
  });
};

// --- HÀM LƯU DỮ LIỆU ---
const toggleStatus = async (row: any) => {
  const payload = { ...row };
  // Gọi API lưu trạng thái mới (GIỮ NGUYÊN LOGIC CỦA BẠN)
  const isSuccess = await store.saveTemplateAction(row.id, payload);
  
  // (Tùy chọn) Thêm thông báo UX cho mượt mà
  if (!isSuccess) {
    row.isActive = !row.isActive; // Trả lại trạng thái cũ nếu API lỗi
    ElMessage.error('Có lỗi xảy ra, cập nhật trạng thái thất bại!');
  } else {
    ElMessage.success(`Đã ${row.isActive ? 'BẬT' : 'TẮT'} mẫu "${row.name}" thành công!`);
  }
};

const handleDelete = async (id: number) => {
  const success = await store.deleteTemplateAction(id);
  if (success) store.fetchTemplates(activeTab.value);
};

// --- TEST SEND LOGIC ---
const openTestModal = (row: any) => {
  currentTestRow.value = row;
  testRecipient.value = "";
  isTestModalVisible.value = true;
};

const submitTestSend = async () => {
  if (!testRecipient.value) return;
  isSaving.value = true;
  await store.testSendAction(currentTestRow.value.id, testRecipient.value);
  isSaving.value = false;
  isTestModalVisible.value = false;
};

// --- UTILS ---
const formatDateTime = (dateString?: string) => {
  if (!dateString) return "Chưa đồng bộ";
  return dayjs(dateString).format("DD/MM/YYYY HH:mm");
};
</script>

<style scoped>
:deep(.custom-tabs .el-tabs__item) {
  font-weight: 800;
  color: #94a3b8;
  height: 56px;
  line-height: 56px;
}
:deep(.custom-tabs .el-tabs__item.is-active) {
  color: #4f46e5;
}
:deep(.custom-tabs .el-tabs__active-bar) {
  background-color: #4f46e5;
  height: 3px;
  border-radius: 3px 3px 0 0;
}
:deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: #f1f5f9;
}
</style>

<template>
  <div class="lms-admin-page min-h-screen bg-gradient-to-br from-slate-50 via-amber-50/25 to-indigo-50/40 px-4 py-6 sm:px-6 lg:px-8"><div class="mx-auto max-w-[1500px]">
    <div class="mb-7 flex flex-col gap-6 overflow-hidden rounded-[28px] border border-white/70 bg-white/90 p-6 shadow-xl shadow-amber-100/70 backdrop-blur md:flex-row md:items-center md:justify-between lg:p-8">
      <div
        class="absolute top-0 right-0 w-72 h-72 bg-amber-100 rounded-full blur-[80px] -translate-y-1/2 translate-x-1/4 z-0 pointer-events-none"
      ></div>
      <div class="relative z-10 flex items-center gap-5 w-full md:w-auto">
        <div
          class="w-16 h-16 shrink-0 bg-gradient-to-br from-amber-400 to-orange-500 rounded-2xl flex items-center justify-center shadow-lg shadow-amber-500/30 text-white"
        >
          <Medal class="w-8 h-8" />
        </div>
        <div>
          <h1
            class="text-2xl md:text-3xl font-black text-slate-800 tracking-tight"
          >
            Quản lý Huy hiệu
          </h1>
          <p
            class="text-slate-500 mt-1 text-sm md:text-base font-medium text-pretty"
          >
            Thiết lập luật trao thưởng tự động và vinh danh cá nhân xuất sắc.
          </p>
        </div>
      </div>

      <div class="relative z-10 flex gap-3 w-full md:w-auto">
        <el-button
          @click="openAwardModal"
          class="flex-1 md:flex-none !rounded-xl !h-12 !px-6 !border-none !bg-amber-50 hover:!bg-amber-100 !text-amber-700 !font-bold transition-colors"
        >
          <Gift class="w-5 h-5 mr-2" /> Trao Thủ Công
        </el-button>
        <el-button
          type="primary"
          @click="openCreateModal"
          class="flex-1 md:flex-none !rounded-xl !h-12 !px-6 !border-none !bg-gradient-to-r from-indigo-600 to-blue-600 hover:from-indigo-700 hover:to-blue-700 !font-bold shadow-lg shadow-indigo-500/30 hover:-translate-y-0.5 transition-all"
        >
          <Plus class="w-5 h-5 mr-2" /> Thêm Huy Hiệu
        </el-button>
      </div>
    </div>
<div class="mb-7 flex flex-col gap-4 rounded-[24px] border border-white/80 bg-white/95 p-5 shadow-lg shadow-slate-200/60 backdrop-blur lg:flex-row lg:items-center lg:justify-between">
        <div class="flex w-full flex-col gap-3 sm:flex-row sm:items-center lg:max-w-2xl">
          <el-input
            v-model="searchQuery"
            placeholder="Tìm kiếm tên huy hiệu..."
            clearable
            class="w-full sm:flex-1 !rounded-lg"
          >
            <template #prefix>
              <span class="text-slate-400"><svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg></span>
            </template>
          </el-input>

          <el-select v-model="sortBy" placeholder="Sắp xếp" class="w-full sm:w-48 !rounded-lg">
            <el-option label="Mới nhất" value="newest" />
            <el-option label="Cũ nhất" value="oldest" />
            <el-option label="Tên A-Z" value="az" />
          </el-select>
        </div>

        <div class="self-start rounded-2xl border border-slate-100 bg-slate-50 px-5 py-3 text-sm font-bold text-slate-500 shadow-sm lg:self-center">
          Hiển thị: <span class="text-indigo-600">{{ filteredBadges.length }}</span> huy hiệu
        </div>
      </div>
    <div
      class="bg-white rounded-[2rem] shadow-sm border border-slate-100 overflow-hidden p-4 md:p-6"
    >
      <div class="flex flex-col md:flex-row gap-4 mb-6">
        <el-input
          v-model="searchQuery"
          placeholder="Tìm theo Tên hoặc Mô tả huy hiệu..."
          class="!rounded-xl flex-1"
          size="large"
          clearable
        >
          <template #prefix>
            <Search class="w-4 h-4 text-slate-400" />
          </template>
        </el-input>

        <el-select
          v-model="filterType"
          placeholder="Lọc theo Loại luật"
          class="!rounded-xl w-full md:w-64 shrink-0"
          size="large"
          clearable
        >
          <el-option label="🌟 Tất cả các loại" value="" />
          <el-option label="🖱️ Trao thủ công" value="MANUAL" />
          <el-option label="📈 Mốc EXP" value="EXP_MILESTONE" />
          <el-option label="🎓 Tốt nghiệp Lộ trình" value="PATH_COMPLETED" />
          <el-option label="💯 Điểm Tuyệt đối (Quiz)" value="PERFECT_QUIZ" />
        </el-select>
      </div>

      <el-table
        :data="filteredBadges"
        v-loading="store.isLoading"
        class="w-full custom-table"
        :header-cell-style="{
          background: '#f8fafc',
          color: '#64748b',
          fontWeight: '800',
          textTransform: 'uppercase',
          fontSize: '11px',
          letterSpacing: '0.05em',
          padding: '16px 0',
        }"
      >
        <el-table-column label="Icon" width="100" align="center">
          <template #default="{ row }">
            <div class="relative w-12 h-12 mx-auto">
              <img
                :src="row.iconUrl"
                class="w-full h-full object-contain drop-shadow-sm hover:scale-110 transition-transform"
                v-if="row.iconUrl"
              />
              <div
                v-else
                class="w-full h-full bg-slate-100 rounded-full flex items-center justify-center text-slate-300"
              >
                <Shield />
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="name" label="Tên & Mô tả" min-width="250">
          <template #default="{ row }">
            <div class="flex flex-col">
              <span class="font-black text-slate-700 text-base">{{
                row.name
              }}</span>
              <span class="text-xs text-slate-400 line-clamp-1">{{
                row.description
              }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Luật Trao Tự Động" min-width="220">
          <template #default="{ row }">
            <div
              v-if="row.triggerType === 'MANUAL'"
              class="flex items-center gap-2 text-slate-400"
            >
              <MousePointer2 class="w-4 h-4" />
              <span class="text-xs font-bold italic">Trao thủ công</span>
            </div>

            <div v-else class="flex flex-col gap-1.5">
              <span
                class="inline-flex items-center px-2.5 py-1 rounded-lg text-[10px] font-black uppercase tracking-wider bg-indigo-50 text-indigo-600 border border-indigo-100 w-fit"
              >
                {{ formatTriggerType(row.triggerType) }}
              </span>

              <span
                class="text-xs font-bold"
                :class="!row.triggerValue ? 'text-amber-600' : 'text-slate-600'"
              >
                👉 {{ getTriggerDescription(row) }}
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column
          label="Thao tác"
          width="120"
          align="center"
          fixed="right"
        >
          <template #default="{ row }">
            <div class="flex items-center justify-center gap-2">
              <el-button
                circle
                @click="openEditModal(row)"
                class="!bg-blue-50 hover:!bg-blue-100 !border-none !text-blue-600 transition-colors"
                ><Pencil class="w-4 h-4"
              /></el-button>
              <el-popconfirm
                title="Xóa huy hiệu này?"
                @confirm="handleDelete(row.badgeId)"
              >
                <template #reference>
                  <el-button
                    circle
                    class="!bg-red-50 hover:!bg-red-100 !border-none !text-red-600 transition-colors"
                    ><Trash2 class="w-4 h-4"
                  /></el-button>
                </template>
              </el-popconfirm>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="filteredBadges.length > 0" class="flex justify-end p-4 border-t border-slate-50 mt-2">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredBadges.length"
        />
      </div>
    </div>

    <el-dialog
      v-model="showModal"
      width="550px"
      class="custom-dialog"
      :show-close="false"
    >
      <template #header>
        <div
          class="flex justify-between items-center pb-4 border-b border-slate-100"
        >
          <h2 class="text-xl font-black text-slate-800 flex items-center gap-2">
            <Sparkles class="w-6 h-6 text-indigo-600" />
            {{ isEdit ? "Cập nhật Huy Hiệu" : "Tạo Huy Hiệu Mới" }}
          </h2>
          <el-button
            circle
            @click="showModal = false"
            class="!bg-slate-100 border-none"
            ><X class="w-4 h-4"
          /></el-button>
        </div>
      </template>

      <el-form
        :model="formData"
        :rules="rules"
        ref="formRef"
        label-position="top"
        class="mt-4 space-y-4"
      >
        <el-form-item label="Tên huy hiệu" prop="name">
          <el-input
            v-model="formData.name"
            placeholder="VD: Chiến Thần Học Tập..."
            size="large"
            class="!rounded-xl"
          />
        </el-form-item>

        <div
          class="grid grid-cols-1 md:grid-cols-2 gap-4 bg-slate-50 p-4 rounded-2xl border border-slate-100"
        >
          <el-form-item
            label="Loại luật trao thưởng"
            prop="triggerType"
            class="mb-0"
          >
            <el-select
              v-model="formData.triggerType"
              placeholder="Chọn loại..."
              size="large"
              class="w-full !rounded-xl"
              @change="handleTriggerChange"
            >
              <el-option label="🖱️ Trao thủ công" value="MANUAL" />
              <el-option label="📈 Mốc EXP" value="EXP_MILESTONE" />
              <el-option
                label="🎓 Tốt nghiệp Lộ trình"
                value="PATH_COMPLETED"
              />
              <el-option
                label="💯 Điểm Tuyệt đối (Quiz)"
                value="PERFECT_QUIZ"
              />
            </el-select>
          </el-form-item>

          <el-form-item
            label="Giá trị / Điều kiện áp dụng"
            prop="triggerValue"
            class="mb-0"
          >
            <div
              v-if="formData.triggerType === 'MANUAL'"
              class="w-full h-[40px] flex items-center px-3 bg-slate-200/50 rounded-xl text-sm text-slate-500 font-medium cursor-not-allowed border border-slate-200"
            >
              Chỉ trao khi Admin tự click
            </div>

            <el-input-number
              v-else-if="formData.triggerType === 'EXP_MILESTONE'"
              v-model="formData.triggerValue"
              :min="1"
              :step="100"
              placeholder="VD: 5000"
              size="large"
              class="w-full !rounded-xl custom-number-input"
              controls-position="right"
            />

            <el-select
              v-else-if="formData.triggerType === 'PATH_COMPLETED'"
              v-model="formData.triggerValue"
              filterable
              placeholder="Chọn lộ trình áp dụng..."
              size="large"
              class="w-full !rounded-xl"
            >
              <el-option
                label="🌟 Áp dụng cho MỌI lộ trình"
                value=""
                class="!text-indigo-600 !font-bold"
              />
              <el-option
                v-for="p in lmsAdminStore.paths"
                :key="p.id"
                :label="p.title"
                :value="String(p.id)"
              />
            </el-select>

            <el-select
              v-else-if="formData.triggerType === 'PERFECT_QUIZ'"
              v-model="formData.triggerValue"
              filterable
              placeholder="Chọn khóa học áp dụng..."
              size="large"
              class="w-full !rounded-xl"
            >
              <el-option
                label="🌟 Áp dụng cho MỌI bài thi"
                value=""
                class="!text-indigo-600 !font-bold"
              />
              <el-option
                v-for="c in lmsAdminStore.courses"
                :key="c.id"
                :label="c.title"
                :value="String(c.id)"
              />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item label="Mô tả & Điều kiện">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="Viết mô tả..."
            class="!rounded-xl"
          />
        </el-form-item>

        <el-form-item label="Ảnh Icon (Cloudinary)">
          <el-upload
            class="w-full"
            drag
            :show-file-list="false"
            :http-request="customUpload"
            accept="image/*, .svg, image/svg+xml"
          >
            <div
              v-if="formData.iconUrl"
              class="w-full h-32 flex items-center justify-center relative group"
            >
              <img :src="formData.iconUrl" class="h-full object-contain" />
              <div
                class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center rounded-xl"
              >
                <span class="text-white font-bold text-sm">Đổi ảnh khác</span>
              </div>
            </div>
            <div v-else class="py-4">
              <UploadCloud class="w-10 h-10 mx-auto text-indigo-400 mb-2" />
              <div class="text-xs font-bold text-slate-400 uppercase">
                Kéo thả ảnh vào đây
              </div>
            </div>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="flex gap-3 justify-end pt-4 border-t border-slate-100">
          <el-button @click="showModal = false" class="!rounded-xl font-bold"
            >Hủy</el-button
          >
          <el-button
            type="primary"
            @click="handleSubmit"
            :loading="store.isSaving"
            class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8 shadow-lg shadow-indigo-200"
          >
            {{ isEdit ? "Lưu thay đổi" : "Tạo ngay" }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showAwardModal"
      width="500px"
      class="custom-dialog"
      :show-close="false"
    >
      <template #header>
        <div
          class="flex justify-between items-center pb-4 border-b border-slate-100"
        >
          <h2 class="text-xl font-black text-slate-800 flex items-center gap-2">
            <Gift class="w-6 h-6 text-amber-500" /> Trao Huy Hiệu Thủ Công
          </h2>
          <el-button
            circle
            @click="showAwardModal = false"
            class="!bg-slate-100 border-none text-slate-500"
            ><X class="w-4 h-4"
          /></el-button>
        </div>
      </template>

      <div class="py-2">
        <el-form label-position="top" class="space-y-5">
          <el-form-item
            label="Chọn Nhân sự / CTV"
            required
            class="font-bold text-slate-700"
          >
            <el-select
            <el-select
              v-model="awardData.userId"
              filterable
              placeholder="Gõ tên hoặc SĐT để tìm kiếm..."
              size="large"
              class="w-full !rounded-xl"
            >
              <el-option
                v-for="user in lmsAdminStore.employees"
                :key="user.userId"
                :label="`${user.fullName} - ${user.phone || ''}`"
                :value="user.userId"
              >
                <div class="flex justify-between items-center w-full">
                  <span class="font-bold text-slate-700">{{
                    user.fullName
                  }}</span>
                  <span class="text-xs text-slate-400">{{
                    user.phone || "Chưa cập nhật SĐT"
                  }}</span>
                </div>
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item
            label="Chọn huy hiệu ghi nhận"
            required
            class="font-bold text-slate-700"
          >
            <el-select
              v-model="awardData.badgeId"
              placeholder="Bấm để chọn huy hiệu..."
              size="large"
              class="w-full !rounded-xl"
            >
              <el-option
                v-for="b in store.badges"
                :key="b.badgeId"
                :label="b.name"
                :value="b.badgeId"
                class="!h-14 flex items-center"
              >
                <div class="flex items-center gap-3 w-full py-1">
                  <el-image
                    v-if="b.iconUrl"
                    :src="b.iconUrl"
                    class="w-8 h-8 object-contain drop-shadow-sm"
                  />
                  <Shield v-else class="w-6 h-6 text-slate-400" />
                  <span class="font-bold text-slate-700">{{ b.name }}</span>
                </div>
              </el-option>
            </el-select>
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <div class="pt-4 border-t border-slate-100 flex gap-3 justify-end">
          <el-button
            @click="showAwardModal = false"
            class="!rounded-xl font-bold"
            >Hủy</el-button
          >
          <el-button
            type="success"
            @click="handleAward"
            :loading="store.isAwarding"
            class="!rounded-xl !font-bold !px-8 !bg-emerald-500 hover:!bg-emerald-600 !border-none shadow-lg shadow-emerald-500/30"
          >
            Trao huy hiệu
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { useAdminGamificationStore } from "@/modules/lms_admin/stores/admin_gamification.store";
import { useLmsAdminStore } from "@/modules/lms_admin/stores/lms-admin.store";
import {
  Medal,
  Gift,
  Plus,
  Pencil,
  Trash2,
  X,
  Shield,
  Sparkles,
  UploadCloud,
  MousePointer2,
  Search,
} from "lucide-vue-next";
import request from "@/shared/services/request";

const store = useAdminGamificationStore();
const lmsAdminStore = useLmsAdminStore();

// --- STATE TÌM KIẾM VÀ LỌC ---
const searchQuery = ref("");
const filterType = ref("");

// --- DANH SÁCH LỌC HIỂN THỊ TỰ ĐỘNG ---
const filteredBadges = computed(() => {
  let result = store.badges;

  // Lọc theo loại luật (Trigger Type)
  if (filterType.value) {
    result = result.filter((b: any) => b.triggerType === filterType.value);
  }

  // Tìm kiếm theo Tên & Mô tả
  if (searchQuery.value) {
    const lowerQuery = searchQuery.value.toLowerCase();
    result = result.filter(
      (b: any) =>
        (b.name && b.name.toLowerCase().includes(lowerQuery)) ||
        (b.description && b.description.toLowerCase().includes(lowerQuery)),
    );
  }

  return result;
});

const manualBadges = computed(() => {
  return store.badges.filter((b: any) => b.triggerType === "MANUAL");
});

// --- STATE QUẢN LÝ MODAL CRUD ---
const affiliateList = ref<any[]>([]);
const showModal = ref(false);
const isEdit = ref(false);
const currentId = ref<number | null>(null);
const formRef = ref();

const formData = ref({
  name: "",
  description: "",
  iconUrl: "",
  triggerType: "MANUAL",
  triggerValue: "",
});

// --- STATE QUẢN LÝ MODAL TRAO TAY ---
const showAwardModal = ref(false);
const awardData = ref({
  userId: null as number | null,
  badgeId: null as number | null,
});

// --- LOGIC VALIDATION FORM (BẮT LỖI NGƯỜI DÙNG NHẬP) ---
const validateTriggerValue = (rule: any, value: any, callback: any) => {
  if (formData.value.triggerType === "EXP_MILESTONE") {
    if (!value) return callback(new Error("Vui lòng nhập số EXP cần đạt"));
    if (isNaN(Number(value)) || Number(value) <= 0) {
      return callback(new Error("Mốc EXP phải là một con số dương lớn hơn 0"));
    }
  }
  callback();
};

const rules = {
  name: [
    {
      required: true,
      message: "Tên huy hiệu không được để trống",
      trigger: "blur",
    },
  ],
  triggerType: [
    { required: true, message: "Vui lòng chọn loại luật", trigger: "change" },
  ],
  triggerValue: [{ validator: validateTriggerValue, trigger: "blur" }],
};

// Gợi ý thông minh cho ô nhập giá trị
const triggerValuePlaceholder = computed(() => {
  switch (formData.value.triggerType) {
    case "EXP_MILESTONE":
      return "Nhập số EXP (VD: 5000)";
    case "PATH_COMPLETED":
      return "Để trống (=Mọi lộ trình) hoặc nhập ID lộ trình";
    case "PERFECT_QUIZ":
      return "Để trống (=Mọi khóa học) hoặc nhập ID khóa học";
    default:
      return "Không cần nhập đối với trao thủ công";
  }
});

const formatTriggerType = (type: string) => {
  const map: any = {
    EXP_MILESTONE: "Mốc EXP",
    PATH_COMPLETED: "Tốt nghiệp",
    PERFECT_QUIZ: "Điểm 10/10",
  };
  return map[type] || type;
};

// HÀM DỊCH THUẬT SANG NGÔN NGỮ CON NGƯỜI
const getTriggerDescription = (row: any) => {
  const val = row.triggerValue;

  // Trường hợp không nhập gì = Áp dụng tất cả
  if (!val || val.toString().trim() === "") {
    return "🌟 Áp dụng cho TẤT CẢ";
  }

  switch (row.triggerType) {
    case "EXP_MILESTONE":
      // Định dạng số có dấu chấm (VD: 5.000 EXP)
      return `Đạt mốc ${new Intl.NumberFormat("vi-VN").format(Number(val))} EXP`;

    case "PATH_COMPLETED":
      // Tìm tên lộ trình dựa vào ID
      const path = lmsAdminStore.paths.find(
        (p: any) => String(p.id) === String(val),
      );
      return path ? `Lộ trình: ${path.title}` : `Lộ trình ID: ${val}`;

    case "PERFECT_QUIZ":
      // Tìm tên khóa học dựa vào ID
      const course = lmsAdminStore.courses.find(
        (c: any) => String(c.id) === String(val),
      );
      return course ? `Khóa: ${course.title}` : `Khóa ID: ${val}`;

    default:
      return val;
  }
};

// Xóa trắng ô Giá trị nếu đổi từ EXP sang các loại khác để tránh lỗi
const handleTriggerChange = () => {
  formData.value.triggerValue = "";
};

// --- CÁC HÀM XỬ LÝ SỰ KIỆN GIAO DIỆN ---
const openCreateModal = () => {
  isEdit.value = false;
  currentId.value = null;
  formData.value = {
    name: "",
    description: "",
    iconUrl: "",
    triggerType: "MANUAL",
    triggerValue: "",
  };
  if (formRef.value) formRef.value.resetFields();
  showModal.value = true;
};

const openEditModal = (row: any) => {
  isEdit.value = true;
  currentId.value = row.badgeId;
  formData.value = { ...row };
  showModal.value = true;
};

const handleSubmit = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      const success = isEdit.value
        ? await store.updateBadge(currentId.value!, formData.value)
        : await store.createBadge(formData.value);

      if (success) showModal.value = false;
    } else {
      ElMessage.error("Vui lòng kiểm tra lại các thông tin màu đỏ!");
    }
  });
};

const customUpload = async (options: any) => {
  const fd = new FormData();
  fd.append("file", options.file);
  fd.append("folder", "lms_badges");
  try {
    const res: any = await request.post("/files/upload", fd, {
      headers: {
        "Content-Type": "multipart/form-data",
      },
    });

    let cloudUrl = "";
    if (typeof res === "string") cloudUrl = res;
    else if (res?.result) cloudUrl = res.result;
    else if (res?.data?.result) cloudUrl = res.data.result;
    else if (res?.message && res.message.startsWith("http"))
      cloudUrl = res.message;

    if (cloudUrl) {
      formData.value.iconUrl = cloudUrl;
      ElMessage.success("Đã tải ảnh lên Cloudinary!");
    } else throw new Error("Link rỗng");
  } catch (e) {
    console.error(e);
    ElMessage.error("Lỗi upload, vui lòng thử lại!");
  }
};

const handleDelete = (id: number) => store.deleteBadge(id);

const openAwardModal = () => {
  awardData.value = { userId: null, badgeId: null };
  if (lmsAdminStore.employees.length === 0) {
    lmsAdminStore.fetchEmployeesWithPaths();
  }
  showAwardModal.value = true;
};

const handleAward = async () => {
  if (!awardData.value.userId || !awardData.value.badgeId) {
    return ElMessage.warning("Vui lòng chọn Cộng tác viên và Huy hiệu!");
  }
  const success = await store.awardBadge(
    Number(awardData.value.userId),
    Number(awardData.value.badgeId),
  );
  if (success) showAwardModal.value = false;
};

onMounted(() => {
  // 1. Tải danh sách huy hiệu
  store.fetchBadges();

  // 2. Tải danh sách Khóa học & Lộ trình để lấp đầy Combobox chọn Luật
  if (lmsAdminStore.courses.length === 0) {
    lmsAdminStore.fetchCourses();
  }
  if (lmsAdminStore.paths.length === 0) {
    lmsAdminStore.fetchPaths();
  }
});
</script>

<style>
.custom-table .el-table__inner-wrapper::before {
  display: none;
}
.custom-dialog .el-dialog {
  border-radius: 1.5rem !important;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25) !important;
}
.custom-dialog .el-dialog__header {
  margin-right: 0 !important;
  padding-bottom: 0 !important;
}
</style>

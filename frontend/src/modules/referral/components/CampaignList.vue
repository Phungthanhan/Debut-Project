// frontend/src/modules/referral/components/CampaignList.vue
<template>
  <BaseCard class="h-[800px] flex flex-col p-0 border-none shadow-sm">
    <div
      class="p-4 border-b border-slate-100 bg-slate-50/50 flex justify-between items-center"
    >
      <h2 class="font-bold text-slate-700 uppercase tracking-wide text-sm">
        Danh sách Chiến dịch
      </h2>
      <BaseButton variant="primary" size="sm" @click="openModal(null)">
        + Tạo mới
      </BaseButton>
    </div>

    <div class="flex-1 overflow-y-auto p-3 space-y-3" v-loading="loading">
      <div
        v-if="campaigns.length === 0"
        class="text-center py-10 text-slate-400"
      >
        <p class="text-sm">Chưa có chiến dịch nào.</p>
      </div>

      <div
        v-for="camp in campaigns"
        :key="camp.id"
        @click="selectCamp(camp)"
        class="p-4 rounded-xl border cursor-pointer transition-all duration-200 relative group"
        :class="[
          activeId === camp.id
            ? 'bg-blue-50 border-blue-400 shadow-md'
            : 'bg-white border-slate-100 hover:border-blue-200 hover:bg-slate-50',
          camp.conflictError ? 'border-red-300 bg-red-50/30' : '' // Đổi màu nền nếu có lỗi từ DB
        ]"
      >
        <div
          class="absolute top-4 right-4 flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity"
        >
          <BaseButton
            variant="ghost"
            size="sm"
            class="p-1 text-slate-400 hover:text-blue-600"
            @click.stop="openModal(camp)"
          >
            Sửa
          </BaseButton>
          <BaseButton
            variant="ghost"
            size="sm"
            class="p-1 text-slate-400 hover:text-red-600"
            @click.stop="handleDelete(camp.id)"
          >
            Xóa
          </BaseButton>
        </div>

        <h3
          class="font-bold text-slate-800 pr-16 truncate"
          :class="activeId === camp.id ? 'text-blue-700' : ''"
        >
          {{ camp.name }}
        </h3>
        <p class="text-[11px] text-slate-500 mt-1 font-mono">
          {{ formatDate(camp.startAt) }} - {{ formatDate(camp.endAt) }}
        </p>

        <div class="mt-3 flex items-center justify-between">
          <BaseBadge
            :variant="camp.isActive ? 'success' : 'secondary'"
            class="text-[10px]"
          >
            {{ camp.isActive ? "ĐANG CHẠY" : "ĐÃ TẮT" }}
          </BaseBadge>
        </div>
        
        <div v-if="camp.conflictError" class="mt-3 bg-red-100/50 border border-red-200 p-2 rounded-lg text-xs text-red-600 flex items-start gap-1.5 leading-relaxed">
          <span class="text-[10px]">⚠️</span>
          <span v-html="camp.conflictError"></span>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="showModal"
      :title="form.id ? 'Sửa chiến dịch' : 'Tạo chiến dịch mới'"
      width="500px"
      :close-on-click-modal="false"
    >
      <div v-if="form.id && form.conflictError" class="mb-4 bg-red-50 border border-red-200 p-3 rounded-xl text-sm text-red-600 flex items-start gap-2">
         <span>⚠️</span>
         <div>
            <p class="font-bold mb-1">Chiến dịch đang bị vô hiệu hóa!</p>
            <p class="text-xs">{{ form.conflictError }}</p>
         </div>
      </div>

      <div class="space-y-4 pt-2">
        <div>
          <label class="block text-[13px] font-semibold text-slate-600 mb-1.5">
            Tên chiến dịch <span class="text-red-500">*</span>
          </label>
          <BaseInput
            v-model="form.name"
            placeholder="Ví dụ: Giới thiệu bạn bè 2026..."
            :error="formErrors.name"
            @input="clearError('name')"
          />
        </div>

        <div>
          <label class="block text-[13px] font-semibold text-slate-600 mb-1.5">
            Thời gian áp dụng <span class="text-red-500">*</span>
          </label>
          <el-date-picker
            v-model="form.dateRange"
            type="daterange"
            range-separator="→"
            start-placeholder="Bắt đầu"
            end-placeholder="Kết thúc"
            value-format="YYYY-MM-DD"
            style="width: 100%"
            :disabled-date="disabledPastDates"
            :class="formErrors.dateRange ? 'border-red-500' : ''"
            @change="clearError('dateRange')"
          />
          <span
            v-if="formErrors.dateRange"
            class="text-xs text-red-500 mt-1 block"
            >{{ formErrors.dateRange }}</span
          >
        </div>

        <div class="flex items-center gap-3 mt-4">
          <label class="text-[13px] font-semibold text-slate-600"
            >Trạng thái:</label
          >
          <el-switch
            v-model="form.isActive"
            active-text="Bật"
            inactive-text="Tắt"
          />
          </div>
      </div>

      <template #footer>
        <div class="flex justify-end gap-3 mt-4">
          <BaseButton variant="outline" @click="showModal = false"
            >Hủy</BaseButton
          >
          <BaseButton variant="primary" @click="save" :loading="isSubmitting"
            >Lưu chiến dịch</BaseButton
          >
        </div>
      </template>
    </el-dialog>
  </BaseCard>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { formatDate } from "@/shared/utils/format";
import request from "@/shared/services/request";

// Base Components
import BaseCard from "@/shared/components/base/BaseCard.vue";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseInput from "@/shared/components/base/BaseInput.vue";
import BaseBadge from "@/shared/components/base/BaseBadge.vue";

const emit = defineEmits(["select"]);

const loading = ref(false);
const campaigns = ref<any[]>([]);
const activeId = ref<number | null>(null);

const showModal = ref(false);
const isSubmitting = ref(false);

const form = reactive({
  id: 0,
  name: "",
  isActive: true,
  dateRange: [] as any[],
  conflictError: null as string | null // Thêm trường chứa lỗi vào form
});
const formErrors = reactive({ name: "", dateRange: "" });

onMounted(() => {
  fetchCamps();
});

const fetchCamps = async () => {
  loading.value = true;
  try {
    const res = await request.get("/super-admin/referral-campaigns?limit=100");
    const payload = res.data?.data || res.data?.result || res.data;
    campaigns.value = payload.content || (Array.isArray(payload) ? payload : []);
  } catch (e) {
    ElMessage.error("Lỗi lấy danh sách chiến dịch");
  } finally {
    loading.value = false;
  }
};

const selectCamp = (camp: any) => {
  activeId.value = camp.id;
  emit("select", camp);
};

const clearError = (field: "name" | "dateRange") => {
  formErrors[field] = "";
};

const disabledPastDates = (time: Date) => {
  if (form.id === 0) {
    return time.getTime() < new Date().setHours(0, 0, 0, 0);
  }
  return false;
};

// ==========================================
// HÀM VALIDATE
// ==========================================
const validateForm = (): boolean => {
  let isValid = true;
  formErrors.name = "";
  formErrors.dateRange = "";

  const nameVal = form.name.trim();

  // 1. Check rỗng & độ dài
  if (!nameVal) {
    formErrors.name = "Tên chiến dịch không được để trống";
    isValid = false;
  } else if (nameVal.length < 5) {
    formErrors.name = "Tên chiến dịch phải có ít nhất 5 ký tự";
    isValid = false;
  } else if (/[<>{}\[\]\\/|~@#$%^&*!=]/.test(nameVal)) {
    formErrors.name = "Tên chiến dịch không được chứa ký tự đặc biệt nguy hiểm";
    isValid = false;
  }

  // 2. Check Date
  if (!form.dateRange || form.dateRange.length !== 2) {
    formErrors.dateRange = "Vui lòng chọn khoảng thời gian áp dụng";
    isValid = false;
  }

  return isValid;
};

const openModal = (camp: any) => {
  clearError("name");
  clearError("dateRange");

  if (camp) {
    form.id = camp.id;
    form.name = camp.name;
    form.isActive = camp.isActive;
    form.dateRange = [camp.startAt?.split("T")[0], camp.endAt?.split("T")[0]];
    form.conflictError = camp.conflictError || null; // Hứng lỗi từ record
  } else {
    form.id = 0;
    form.name = "";
    form.isActive = true;
    form.dateRange = [];
    form.conflictError = null;
  }
  showModal.value = true;
};

const save = async () => {
  if (!validateForm()) return;

  // XÓA BỎ LOGIC "SINGLE ACTIVE" CŨ (Vì giờ ta cho chạy nhiều Camp song song nhưng khác thời gian)
  
  isSubmitting.value = true;
  const payload = {
    name: form.name.trim(),
    startAt: `${form.dateRange[0]}T00:00:00`,
    endAt: `${form.dateRange[1]}T23:59:59`,
    isActive: form.isActive, // Nút đã bị disable nếu lỗi, nên sẽ luôn gửi false xuống
  };

  try {
    if (form.id)
      await request.patch(`/super-admin/referral-campaigns/${form.id}`, payload);
    else 
      await request.post("/super-admin/referral-campaigns", payload);

    showModal.value = false;
    ElMessage.success("Lưu thành công");
    await fetchCamps(); 
  } catch (e: any) {
    // 🔥 HIỂN THỊ ĐÚNG LỖI OVERLAP TỪ BACKEND
    const msg = e.response?.data?.message || "Lỗi khi lưu chiến dịch";
    ElMessage.error(msg);
  } finally {
    isSubmitting.value = false;
  }
};

const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm(
      "Bạn có chắc chắn muốn xóa chiến dịch này không?",
      "Cảnh báo",
      { type: "warning", confirmButtonText: "Xóa", cancelButtonText: "Hủy" },
    );
    await request.delete(`/super-admin/referral-campaigns/${id}`);
    ElMessage.success("Đã xóa chiến dịch thành công");

    if (activeId.value === id) {
      activeId.value = null;
      emit("select", null);
    }
    fetchCamps();
  } catch (e: any) {
    if (e !== "cancel") {
      const errMsg = e.response?.data?.message || "";
      
      if (errMsg.includes("constraint") || errMsg.includes("referral_reward_rules")) {
        ElMessageBox.alert(
          `Chiến dịch này đã có dữ liệu Quy tắc thưởng hoặc Lịch sử giới thiệu. 
          Để đảm bảo toàn vẹn dữ liệu kế toán, bạn không thể xóa vĩnh viễn. 
          <br><br><b>💡 Giải pháp:</b> Vui lòng <b>Sửa và TẮT</b> chiến dịch này.`,
          "Không thể xóa Chiến dịch",
          { 
            type: 'error', 
            dangerouslyUseHTMLString: true,
            confirmButtonText: 'Đã hiểu'
          }
        );
      } else {
        ElMessage.error("Xóa thất bại. Vui lòng thử lại sau.");
      }
    }
  }
};
</script>
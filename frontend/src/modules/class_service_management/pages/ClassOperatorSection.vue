<template>
  <div
    class="bg-gradient-to-br from-amber-50 to-orange-50/40 p-5 rounded-2xl border border-amber-200/60 mb-6 transition-all custom-inherit-font shadow-sm relative overflow-hidden"
  >
    <div
      class="absolute -top-6 -right-6 w-20 h-20 bg-amber-100 rounded-full opacity-50 blur-xl"
    ></div>

    <div
      v-if="apiError"
      class="mb-4 p-3 bg-slate-900 text-rose-400 text-xs rounded-xl font-mono shadow-inner border border-slate-800"
    >
      <p>⚠️ Lỗi tải thông tin: {{ apiError }}</p>
    </div>

    <h3
      class="font-extrabold text-amber-800 mb-3 flex items-center gap-2 text-base"
    >
      <div class="p-1.5 bg-amber-100 rounded-lg text-amber-600 shadow-inner">
        <el-icon><UserFilled /></el-icon>
      </div>
      Người phụ trách (Operator)
    </h3>

    <el-form-item
      label="Gán nhân viên phụ trách"
      class="mb-3 font-bold text-slate-700"
    >
      <el-select
        v-model="internalId"
        placeholder="Nhập tên hoặc email để tìm..."
        class="w-full premium-input"
        filterable
        remote
        clearable
        size="large"
        :remote-method="searchOperators"
        :loading="loadingSearch"
        :disabled="isReadOnly || isAccepted"
        @focus="onFocusSearch"
      >
        <el-option
          v-for="op in operatorOptions"
          :key="op.id"
          :label="op.displayLabel"
          :value="op.id"
        >
          <div class="flex flex-col py-1.5 leading-tight">
            <span class="font-bold text-slate-800">{{
              op.fullName || "Chưa có tên"
            }}</span>
            <span class="text-xs text-slate-500 mt-0.5">{{ op.email }}</span>
          </div>
        </el-option>
      </el-select>
    </el-form-item>

    <div
      v-if="internalId"
      class="mt-4 pt-4 border-t border-amber-200/60 relative z-10"
    >
      <div class="flex justify-between items-center mb-3">
        <span
          class="text-xs font-bold text-amber-700/70 tracking-wider uppercase"
          >TRẠNG THÁI:</span
        >
        <el-tag
          :type="statusBadgeType"
          effect="dark"
          class="!rounded-md !px-3 shadow-sm font-semibold"
        >
          {{ displayStatus }}
        </el-tag>
      </div>

      <div
        v-if="isAccepted"
        class="flex justify-between items-center mt-2 bg-emerald-50 px-4 py-3 rounded-xl border border-emerald-200 shadow-sm"
      >
        <div class="text-sm text-emerald-700 font-extrabold flex items-center">
          <el-icon class="mr-2 text-xl text-emerald-500"><CircleCheckFilled /></el-icon>
          Đã sẵn sàng vận hành
        </div>
        
        <el-button 
          v-if="!isReadOnly"
          type="danger" 
          link 
          size="small" 
          class="!font-bold hover:text-rose-600"
          @click="forceChangeOperator"
        >
          <el-icon class="mr-1"><RefreshLeft /></el-icon> Đổi nhân viên
        </el-button>
      </div>

      <div v-else-if="isCurrentUserAssigned" class="flex gap-3 mt-4">
        <el-button
          type="success"
          size="large"
          class="flex-1 !rounded-xl !font-bold shadow-emerald-glow border-none"
          style="background: linear-gradient(135deg, #10b981 0%, #059669 100%)"
          :loading="loadingAction"
          @click="handleRespond('ACCEPTED')"
        >
          <el-icon class="mr-1.5"><Check /></el-icon> Nhận lớp
        </el-button>
        <el-button
          type="danger"
          plain
          size="large"
          class="flex-1 !rounded-xl !font-bold hover:bg-rose-50 border-rose-200 text-rose-600"
          :loading="loadingAction"
          @click="handleRespond('REJECTED')"
        >
          <el-icon class="mr-1.5"><Close /></el-icon> Từ chối
        </el-button>
      </div>

      <div
        v-else
        class="text-xs text-amber-600 font-semibold italic mt-2 bg-white/80 backdrop-blur-sm px-4 py-3 rounded-xl border border-amber-100 shadow-sm flex items-center"
      >
        <el-icon class="mr-2 text-base animate-spin"><Loading /></el-icon> Đang
        chờ nhân viên xác nhận...
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from "vue";
import {
  UserFilled,
  Check,
  Close,
  CircleCheckFilled,
  Loading,
} from "@element-plus/icons-vue";
import request from "@/shared/services/request";
import { ElMessage, ElMessageBox } from "element-plus";
import { useClassStore } from "@/modules/class_service_management/stores/class.store";

const props = defineProps({
  operatorId: { type: [Number, String], default: null },
  operatorStatus: { type: String, default: null },
  classId: { type: [Number, String], default: null },
  isReadOnly: { type: Boolean, default: false },
});
const emit = defineEmits(["update:operatorId", "update:operatorStatus", "refresh"]); 
const classStore = useClassStore();
const currentUserId = computed(() => classStore.currentUserId);
const apiError = ref("");
const operatorOptions = ref<any[]>([]);
const loadingAction = ref(false);
const loadingSearch = ref(false);

const internalId = computed({
  get: () => props.operatorId,
  set: (val) => emit("update:operatorId", val),
});
const displayStatus = computed(() => props.operatorStatus || "PENDING");
const isAccepted = computed(() => props.operatorStatus === "ACCEPTED");

const statusBadgeType = computed(() => {
  if (props.operatorStatus === "ACCEPTED") return "success";
  if (props.operatorStatus === "REJECTED") return "danger";
  return "warning";
});

const isCurrentUserAssigned = computed(() => {
  if (!currentUserId.value || !props.operatorId) return false;
  return Number(currentUserId.value) === Number(props.operatorId);
});

const searchOperators = async (keyword: string) => {
  loadingSearch.value = true;
  try {
    const res: any = await request.get("/admin/classes/search-operators", {
      params: { keyword: keyword, limit: 20 },
    });
    if (res.result) {
      operatorOptions.value = res.result.map((u: any) => ({
        id: u.id,
        email: u.email,
        fullName: u.fullName,
        displayLabel: u.fullName ? `${u.fullName} (${u.email})` : u.email,
      }));
    }
  } catch (e) {
    console.error("Lỗi tìm kiếm", e);
  } finally {
    loadingSearch.value = false;
  }
};

const onFocusSearch = () => {
  if (operatorOptions.value.length === 0) {
    searchOperators("");
  }
};

const loadInitialOperator = async () => {
  if (props.operatorId) {
    await searchOperators("");
  }
};

// 🌟 HÀM MỚI: Ép buộc đổi Operator khi đã Accepted
const forceChangeOperator = async () => {
  try {
    await ElMessageBox.confirm(
      "Nhân viên này đã xác nhận nhận lớp. Bạn có chắc chắn muốn gỡ bỏ và chọn người khác không?",
      "Cảnh báo đổi nhân sự",
      {
        confirmButtonText: "Đồng ý đổi",
        cancelButtonText: "Hủy",
        type: "warning",
      }
    );
    
    // 1. Reset giá trị trên màn hình
    internalId.value = "" as any;
    
    // 2. Bắn tín hiệu ra Component cha (classCreate) để cập nhật Form
    emit("update:operatorId", null);
    emit("update:operatorStatus", "PENDING"); // Đưa về trạng thái chờ
    
    // 3. Thông báo cho Admin biết cần bấm Lưu
    ElMessage.info("Đã mở khóa. Vui lòng chọn nhân viên mới và bấm 'Lưu Tất Cả' để hoàn tất!");
    
  } catch (error) {
  }
};

const handleRespond = async (status: string) => {
  if (!props.classId) {
    emit("update:operatorStatus", status); // Báo ra ngoài là trạng thái đã đổi
    if (status === 'ACCEPTED') {
      ElMessage.success("Đã ghi nhận Chấp nhận (Hãy bấm Lưu Tất Cả để hoàn tất)");
    } else {
      ElMessage.warning("Đã ghi nhận Từ chối (Hãy bấm Lưu Tất Cả để hoàn tất)");
    }
    return;
  }

  // 🔥 TRƯỜNG HỢP 2: Đang ở màn Cập Nhật (Đã có classId) -> Gọi API như cũ
  loadingAction.value = true;
  try {
    await request.post(
      `/admin/classes/${props.classId}/operator-respond`,
      null,
      { params: { status } },
    );
    ElMessage.success("Đã cập nhật trạng thái!");
    emit("refresh");
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Lỗi thao tác");
  } finally {
    loadingAction.value = false;
  }
};

onMounted(() => {
  loadInitialOperator();
});
watch(
  () => props.operatorId,
  (newVal) => {
    if (newVal && operatorOptions.value.length === 0) {
      loadInitialOperator();
    }
  },
);
</script>

<style scoped>
.custom-inherit-font {
  font-family: inherit !important;
}
.shadow-emerald-glow {
  box-shadow: 0 4px 14px rgba(16, 185, 129, 0.4);
}
:deep(.premium-input .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background-color: #fff;
  transition: all 0.3s;
}
:deep(.premium-input .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #f59e0b inset;
  background-color: #fff;
}
.el-select-dropdown__item {
  height: auto !important;
  line-height: 1.5 !important;
  padding-top: 10px !important;
  padding-bottom: 10px !important;
  white-space: normal !important; 
}
</style>

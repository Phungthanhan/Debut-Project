<template>
  <div
    class="bg-orange-50 p-4 rounded border border-orange-200 mb-4 transition-all"
  >
    <div
      v-if="apiError"
      class="mb-3 p-3 bg-gray-900 text-red-400 text-xs rounded font-mono"
    >
      <p>⚠️ Lỗi tải thông tin: {{ apiError }}</p>
    </div>

    <h3 class="font-bold text-orange-800 mb-2 flex items-center gap-2">
      <el-icon><UserFilled /></el-icon> Người phụ trách (Operator)
    </h3>

    <el-form-item label="Gán Operator" class="mb-2">
      <el-select
        v-model="internalId"
        placeholder="Nhập tên hoặc email để tìm..."
        class="w-full"
        filterable
        remote
        clearable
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
          <div class="flex flex-col py-1 leading-tight">
            <span class="font-medium text-gray-800">{{
              op.fullName || "Chưa có tên"
            }}</span>
            <span class="text-xs text-gray-400">{{ op.email }}</span>
          </div>
        </el-option>
      </el-select>
    </el-form-item>

    <div v-if="internalId" class="mt-3 pt-3 border-t border-orange-200">
      <div class="flex justify-between items-center mb-2">
        <span class="text-xs font-semibold text-gray-500">TRẠNG THÁI:</span>
        <el-tag :type="statusBadgeType" effect="dark" size="small">
          {{ displayStatus }}
        </el-tag>
      </div>

      <div
        v-if="isAccepted"
        class="text-xs text-green-700 font-bold flex items-center mt-1 bg-green-50 p-2 rounded border border-green-100"
      >
        <el-icon class="mr-1 text-lg"><CircleCheckFilled /></el-icon> Đã sẵn
        sàng vận hành
      </div>

      <div v-else-if="isCurrentUserAssigned" class="flex gap-2 mt-3">
        <el-button
          type="success"
          size="small"
          class="flex-1"
          :loading="loadingAction"
          @click="handleRespond('ACCEPTED')"
        >
          <el-icon class="mr-1"><Check /></el-icon> Nhận lớp
        </el-button>
        <el-button
          type="danger"
          plain
          size="small"
          class="flex-1"
          :loading="loadingAction"
          @click="handleRespond('REJECTED')"
        >
          <el-icon class="mr-1"><Close /></el-icon> Từ chối
        </el-button>
      </div>

      <div
        v-else
        class="text-xs text-orange-600 italic mt-1 bg-white p-2 rounded border border-orange-100"
      >
        <el-icon class="mr-1"><Loading /></el-icon> Đang chờ nhân viên xác
        nhận...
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
import { ElMessage } from "element-plus";
// 🔥 IMPORT STORE
import { useClassStore } from "@/modules/class_service_management/stores/class.store";

const props = defineProps({
  operatorId: { type: [Number, String], default: null },
  operatorStatus: { type: String, default: null },
  classId: { type: [Number, String], default: null },
  isReadOnly: { type: Boolean, default: false },
});

const emit = defineEmits(["update:operatorId", "refresh"]);
const classStore = useClassStore(); // 🔥 Khởi tạo store

// State
// 🔥 Lấy User ID từ Store (đã được load ở trang cha)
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

// Logic check xem User đang login có phải là Operator được gán không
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

const handleRespond = async (status: string) => {
  if (!props.classId) return;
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
  // Không cần gọi loadCurrentUser() nữa vì Store đã lo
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

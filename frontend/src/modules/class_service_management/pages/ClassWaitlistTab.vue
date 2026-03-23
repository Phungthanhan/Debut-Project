<template>
  <div
    class="waitlist-tab h-full flex flex-col custom-inherit-font bg-white rounded-2xl p-2"
  >
    <div class="flex justify-between items-center mb-5 px-2">
      <div class="flex items-center gap-3">
        <div
          class="w-10 h-10 rounded-xl bg-amber-50 text-amber-500 flex items-center justify-center border border-amber-100 shadow-inner"
        >
          <el-icon :size="20"><Clock /></el-icon>
        </div>
        <div>
          <h3 class="text-lg font-extrabold text-slate-800 tracking-tight">
            Danh sách chờ (Waitlist)
          </h3>
          <p class="text-xs font-medium text-slate-500 mt-0.5">
            Học viên đang đợi xếp lớp
          </p>
        </div>
      </div>

      <el-button
        type="primary"
        class="!rounded-xl !font-bold shadow-sm"
        :disabled="selectedStudents.length === 0"
        @click="openInviteDialog"
      >
        <el-icon class="mr-1.5"><Position /></el-icon> Gửi lời mời ({{
          selectedStudents.length
        }})
      </el-button>
    </div>

    <div
      class="flex-1 overflow-hidden border border-slate-100 rounded-2xl shadow-sm"
    >
      <el-table
        :data="waitlists"
        style="width: 100%; height: 100%"
        v-loading="isLoading"
        @selection-change="handleSelectionChange"
        class="custom-clean-table"
        :header-cell-style="{
          background: '#f8fafc',
          color: '#64748b',
          fontWeight: '700',
          textTransform: 'uppercase',
          fontSize: '11px',
          letterSpacing: '0.05em',
          borderBottom: '1px solid #f1f5f9',
        }"
        :cell-style="{ borderBottom: '1px solid #f1f5f9' }"
      >
        <el-table-column type="selection" width="55" align="center" />

        <el-table-column label="Họ và Tên" min-width="180">
          <template #default="scope">
            <span class="font-extrabold text-slate-800">{{
              scope.row.studentName
            }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Email liên hệ" min-width="200">
          <template #default="scope">
            <span class="text-slate-600 font-medium">{{
              scope.row.studentEmail
            }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Ngày đăng ký chờ" width="180">
          <template #default="scope">
            <span class="text-sm text-slate-500 font-medium flex items-center">
              <el-icon class="mr-1.5 text-slate-400"><Clock /></el-icon>
              {{ formatDateTime(scope.row.createdAt) }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="140" align="center">
          <template #default="scope">
            <el-tag
              type="warning"
              effect="dark"
              class="!rounded-md !px-3 font-bold shadow-sm border-none"
              >ĐANG CHỜ</el-tag
            >
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      v-model="inviteDialog.visible"
      title="📨 Gửi lời mời vào lớp"
      width="520px"
      append-to-body
      class="premium-dialog custom-inherit-font"
    >
      <div class="px-2 mb-4">
        <div
          class="bg-indigo-50 border border-indigo-200 text-indigo-800 px-4 py-3 rounded-2xl mb-6 flex gap-3 items-center shadow-sm"
        >
          <el-icon class="text-2xl text-indigo-500"><Position /></el-icon>
          <span class="text-sm font-medium"
            >Bạn đang chuẩn bị gửi lời mời trực tiếp cho
            <b class="font-extrabold text-base">{{
              selectedStudents.length
            }}</b>
            học viên từ Waitlist.</span
          >
        </div>

        <el-form label-position="top">
          <el-form-item class="font-bold text-slate-700">
            <template #label>
              <span class="text-sm tracking-wide"
                >Chọn lớp để phân bổ (* có thể chọn lớp khác)</span
              >
            </template>
            <el-select
              v-model="inviteDialog.invitedClassId"
              placeholder="Gõ để tìm chọn lớp học..."
              class="w-full premium-input"
              size="large"
              filterable
            >
              <el-option
                v-for="c in classOptions"
                :key="c.id"
                :label="c.title"
                :value="c.id"
              >
                <div class="flex justify-between items-center w-full">
                  <span class="font-bold text-slate-800">{{ c.title }}</span>
                  <span
                    class="text-xs bg-slate-100 text-slate-500 px-2 py-0.5 rounded-md font-mono border border-slate-200"
                  >
                    Sĩ số: {{ c.currentStudents || 0 }}/{{
                      c.targetStudentCount
                    }}
                  </span>
                </div>
              </el-option>
            </el-select>
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <div
          class="flex justify-end gap-3 pt-4 border-t border-slate-100 mt-2 custom-inherit-font"
        >
          <el-button
            size="large"
            class="!rounded-xl hover:bg-slate-50"
            @click="inviteDialog.visible = false"
            >Hủy</el-button
          >
          <el-button
            type="primary"
            size="large"
            :loading="inviteDialog.loading"
            @click="submitInvite"
            class="!rounded-xl !px-8 !font-bold shadow-indigo-glow border-none"
            style="
              background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
            "
          >
            Xác nhận Mời
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import request from "@/shared/services/request";
import { ElMessage } from "element-plus";
import { Clock, Position } from "@element-plus/icons-vue";
import moment from "moment";

const props = defineProps<{ classId: number | string }>();

const isLoading = ref(false);
const waitlists = ref<any[]>([]);
const selectedStudents = ref<any[]>([]);

const inviteDialog = reactive({
  visible: false,
  loading: false,
  invitedClassId: null as number | null,
});
const classOptions = ref<any[]>([]);

const formatDateTime = (date: any) => {
  return date ? moment(date).format("DD/MM/YYYY HH:mm") : "";
};

const fetchWaitlists = async () => {
  isLoading.value = true;
  try {
    const res: any = await request.get(
      `/api/classes/${props.classId}/waitlist`,
    );
    waitlists.value = res || [];
  } catch (error) {
    ElMessage.error("Lỗi khi tải danh sách chờ");
  } finally {
    isLoading.value = false;
  }
};

const handleSelectionChange = (val: any[]) => {
  selectedStudents.value = val;
};

const openInviteDialog = async () => {
  inviteDialog.invitedClassId = Number(props.classId);
  inviteDialog.visible = true;
  try {
    const res: any = await request.get(`/admin/classes`, {
      params: { size: 100, status: "OPEN" },
    });
    classOptions.value = res.result?.content || res.result || [];
  } catch (error) {
    console.warn("Không tải được ds lớp", error);
  }
};

const submitInvite = async () => {
  if (!inviteDialog.invitedClassId)
    return ElMessage.warning("Vui lòng chọn lớp học để mời!");
  inviteDialog.loading = true;
  try {
    const payload = {
      waitlistIds: selectedStudents.value.map((s) => s.id),
      invitedClassId: inviteDialog.invitedClassId,
    };
    await request.post(`/api/classes/waitlist/invite`, payload);
    ElMessage.success("Đã gửi lời mời thành công!");
    inviteDialog.visible = false;
    selectedStudents.value = [];
    fetchWaitlists();
  } catch (error) {
    ElMessage.error("Có lỗi xảy ra khi gửi lời mời");
  } finally {
    inviteDialog.loading = false;
  }
};

onMounted(() => {
  if (props.classId) fetchWaitlists();
});
</script>

<style scoped>
.custom-inherit-font {
  font-family: inherit !important;
}
.shadow-indigo-glow {
  box-shadow: 0 4px 14px rgba(99, 102, 241, 0.4);
}

/* Custom Inputs Premium */
:deep(.premium-input .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background-color: #f8fafc;
  transition: all 0.3s;
}
:deep(.premium-input .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #6366f1 inset;
  background-color: #fff;
}

/* Custom Dialog Premium */
:deep(.premium-dialog) {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}
:deep(.premium-dialog .el-dialog__header) {
  padding: 24px 24px 10px;
  font-weight: 800;
  font-family: inherit !important;
}
:deep(.premium-dialog .el-dialog__title) {
  font-weight: 800;
  font-size: 1.25rem;
  color: #1e293b;
  font-family: inherit !important;
}

/* Custom Table không viền cứng */
:deep(.custom-clean-table.el-table) {
  --el-table-border-color: #f1f5f9;
  --el-table-bg-color: transparent;
}
:deep(.custom-clean-table.el-table th.el-table__cell) {
  border-right: none !important;
}
:deep(.custom-clean-table.el-table td.el-table__cell) {
  border-right: none !important;
}
:deep(.custom-clean-table.el-table::before),
:deep(.custom-clean-table.el-table::after) {
  display: none;
}
</style>

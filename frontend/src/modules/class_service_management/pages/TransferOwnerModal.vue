<template>
  <el-dialog
    v-model="visible"
    title="🔄 Chuyển Quyền Sở Hữu (Transfer Ownership)"
    width="520px"
    @close="handleClose"
    class="premium-dialog custom-inherit-font"
  >
    <div v-if="classData" class="mb-6 px-1 custom-inherit-font">
      <div
        class="bg-amber-50 border border-amber-200 text-amber-800 px-4 py-3 rounded-2xl mb-5 flex gap-3 items-start shadow-sm"
      >
        <el-icon class="text-xl mt-0.5 text-amber-500"
          ><WarningFilled
        /></el-icon>
        <div>
          <span class="text-sm font-extrabold block mb-1"
            >Hành động quan trọng!</span
          >
          <span class="text-sm font-medium leading-relaxed opacity-90"
            >Bạn đang chuyển toàn bộ quyền quản lý của lớp này sang cho nhân
            viên khác. Owner cũ sẽ mất quyền kiểm soát.</span
          >
        </div>
      </div>

      <div
        class="mt-4 p-4 bg-slate-50 rounded-2xl border border-slate-100 shadow-inner"
      >
        <div class="flex items-center justify-between mb-2">
          <span class="text-slate-500 text-sm font-medium">Lớp học:</span>
          <span class="font-bold text-slate-800 truncate max-w-[250px]">{{
            classData.title
          }}</span>
        </div>
        <div class="flex items-center justify-between">
          <span class="text-slate-500 text-sm font-medium"
            >Owner hiện tại:</span
          >
          <span
            class="font-bold text-indigo-600 bg-indigo-50 px-2.5 py-1 rounded-lg border border-indigo-100"
          >
            {{ classData.owner?.email || "Chưa có" }}
          </span>
        </div>
      </div>
    </div>

    <el-form label-position="top" class="px-1 custom-inherit-font">
      <el-form-item class="font-bold text-slate-700">
        <template #label>
          <span class="text-sm tracking-wide"
            >Chọn nhân viên tiếp quản mới (New Owner)</span
          >
        </template>
        <el-select
          v-model="newOwnerId"
          filterable
          remote
          reserve-keyword
          placeholder="Nhập email hoặc tên để tìm..."
          :remote-method="searchUsers"
          :loading="searching"
          class="w-full premium-input"
          size="large"
        >
          <template #prefix>
            <el-icon class="text-slate-400"><Search /></el-icon>
          </template>
          <el-option
            v-for="user in userOptions"
            :key="user.id"
            :label="`${user.fullName} (${user.email})`"
            :value="user.id"
          >
            <div class="flex flex-col leading-tight py-1">
              <span class="font-bold text-slate-800">{{ user.fullName }}</span>
              <span class="text-xs text-slate-500">{{ user.email }}</span>
            </div>
          </el-option>
        </el-select>
      </el-form-item>
    </el-form>

    <template #footer>
      <div
        class="flex justify-end gap-3 pt-4 border-t border-slate-100 mt-2 custom-inherit-font"
      >
        <el-button
          size="large"
          class="!rounded-xl !font-semibold hover:bg-slate-50"
          @click="handleClose"
          >Hủy</el-button
        >
        <el-button
          type="primary"
          size="large"
          :loading="submitting"
          @click="handleSubmit"
          :disabled="!newOwnerId"
          class="!rounded-xl !px-6 !font-bold border-none"
          :style="
            newOwnerId
              ? 'background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); box-shadow: 0 4px 14px rgba(245, 158, 11, 0.3);'
              : ''
          "
        >
          Xác nhận chuyển quyền
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from "vue";
import { ElMessage, ElMessageBox } from "element-plus"; // Nhớ import thêm ElMessageBox ở trên cùng
import { ClassService } from "../services/class.service";
import { WarningFilled, Search } from "@element-plus/icons-vue";

const props = defineProps({ visible: Boolean, classData: Object });
const emit = defineEmits(["update:visible", "success"]);

const visible = ref(false);
const newOwnerId = ref<number | null>(null);
const userOptions = ref<any[]>([]);
const searching = ref(false);
const submitting = ref(false);

watch(
  () => props.visible,
  (val) => {
    visible.value = val;
    if (val) {
      newOwnerId.value = null;
      userOptions.value = [];
    }
  },
);

const handleClose = () => {
  emit("update:visible", false);
};

const searchUsers = async (query: string) => {
  if (!query) return;
  searching.value = true;
  try {
    const res: any = await ClassService.searchOperators(query);
    if (res.code === 1000) userOptions.value = res.result.content || res.result;
  } catch (e) {
    console.error(e);
  } finally {
    searching.value = false;
  }
};

const handleSubmit = async () => {
  if (!newOwnerId.value) return;

  // Tìm thông tin nhân viên mới để hiển thị trong câu hỏi xác nhận
  const selectedUser = userOptions.value.find((u) => u.id === newOwnerId.value);
  const newOwnerName = selectedUser
    ? `${selectedUser.fullName} (${selectedUser.email})`
    : "nhân viên này";

  try {
    // 🔥 BƯỚC XÁC NHẬN (Confirm)
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn chuyển quyền sở hữu lớp học "${props.classData?.title}" sang cho <b>${newOwnerName}</b> không? <br/><br/><small style="color: red">* Hành động này không thể hoàn tác sau khi thực hiện.</small>`,
      "Xác nhận chuyển quyền",
      {
        confirmButtonText: "Xác nhận chuyển",
        cancelButtonText: "Hủy bỏ",
        type: "warning",
        dangerouslyUseHTMLString: true, // Cho phép dùng thẻ <b> và <br/>
        customClass: "premium-confirm-box", // Tùy chọn: để sếp custom CSS sau này
      },
    );

    // Nếu bấm OK thì mới chạy xuống dưới
    submitting.value = true;
    const res: any = await ClassService.transferOwner(
      props.classData?.id,
      newOwnerId.value,
    );

    if (res.code === 1000) {
      ElMessage.success("Đã chuyển quyền sở hữu thành công!");
      emit("success");
      handleClose();
    } else {
      ElMessage.error(res.message);
    }
  } catch (e: any) {
    if (e !== "cancel") {
      // Nếu không phải người dùng bấm nút Hủy thì mới báo lỗi
      ElMessage.error(e.response?.data?.message || "Lỗi khi chuyển quyền");
    }
  } finally {
    submitting.value = false;
  }
};
</script>

<style scoped>
.custom-inherit-font {
  font-family: inherit !important;
}
:deep(.premium-input .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background-color: #f8fafc;
  transition: all 0.3s;
}
:deep(.premium-input .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #f59e0b inset;
  background-color: #fff;
}
:deep(.premium-dialog) {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}
:deep(.premium-dialog .el-dialog__header) {
  padding: 24px 24px 10px;
}
:deep(.premium-dialog .el-dialog__title) {
  font-weight: 800;
  font-size: 1.2rem;
  color: #1e293b;
  font-family: inherit !important;
}
</style>

<template>
  <el-dialog
    v-model="visible"
    title="🔄 Chuyển quyền sở hữu lớp (Transfer Ownership)"
    width="500px"
    @close="handleClose"
  >
    <div v-if="classData" class="mb-4">
      <el-alert
        title="Hành động quan trọng!"
        type="warning"
        description="Bạn đang chuyển toàn bộ quyền quản lý của lớp này sang cho nhân viên khác. Owner cũ sẽ mất quyền kiểm soát."
        show-icon
        :closable="false"
      />
      <div class="mt-3 p-3 bg-gray-50 rounded border">
        <p><strong>Lớp:</strong> {{ classData.title }}</p>
        <p>
          <strong>Owner hiện tại:</strong>
          {{ classData.owner?.email || "Chưa có" }}
        </p>
      </div>
    </div>

    <el-form label-position="top">
      <el-form-item label="Chọn nhân viên tiếp quản mới (New Owner)">
        <el-select
          v-model="newOwnerId"
          filterable
          remote
          reserve-keyword
          placeholder="Nhập email hoặc tên để tìm..."
          :remote-method="searchUsers"
          :loading="searching"
          style="width: 100%"
        >
          <el-option
            v-for="user in userOptions"
            :key="user.id"
            :label="`${user.fullName} (${user.email})`"
            :value="user.id"
          />
        </el-select>
      </el-form-item>
    </el-form>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">Hủy</el-button>
        <el-button
          type="primary"
          :loading="submitting"
          @click="handleSubmit"
          :disabled="!newOwnerId"
        >
          Xác nhận chuyển
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from "vue";
import { ElMessage } from "element-plus";
import { ClassService } from "../services/class.service"; // ✅ Chỉ dùng ClassService

const props = defineProps({
  visible: Boolean,
  classData: Object,
});

const emit = defineEmits(["update:visible", "success"]);

const visible = ref(false);
const newOwnerId = ref<number | null>(null);
const userOptions = ref([]);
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

// 🔥 SỬA: Dùng ClassService để gọi đúng API trong AdminClassController
const searchUsers = async (query: string) => {
  if (!query) return;
  searching.value = true;
  try {
    // Gọi vào: GET /admin/classes/search-operators?keyword=...
    const res: any = await ClassService.searchOperators(query);
    if (res.code === 1000) {
      userOptions.value = res.result.content || res.result;
    }
  } catch (e) {
    console.error(e);
  } finally {
    searching.value = false;
  }
};

const handleSubmit = async () => {
  if (!newOwnerId.value) return;
  submitting.value = true;
  try {
    const res: any = await ClassService.transferOwner(
      props.classData.id,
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
    ElMessage.error(e.response?.data?.message || "Lỗi khi chuyển quyền");
  } finally {
    submitting.value = false;
  }
};
</script>
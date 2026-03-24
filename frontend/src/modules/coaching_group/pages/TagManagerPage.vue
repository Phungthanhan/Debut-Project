<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800">Quản lý Thẻ (Tags) 🏷️</h1>
      <p class="text-gray-500 text-sm mt-1">
        Tạo các thẻ dùng để phân loại học viên và điều kiện mở lớp.
      </p>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <div class="md:col-span-1">
        <el-card shadow="never" class="rounded-xl border-gray-200">
          <template #header><h3 class="font-bold">Tạo Thẻ mới</h3></template>

          <el-form label-position="top" @submit.prevent>
            <el-form-item label="Mã thẻ (Tag Key)">
              <el-input
                v-model="form.tagKey"
                placeholder="VD: DISC_D, TARGET_12"
                class="uppercase"
              />
              <div class="text-xs text-gray-400 mt-1">
                Nên viết hoa, không dấu, cách nhau bởi dấu gạch dưới.
              </div>
            </el-form-item>

            <el-form-item label="Tên hiển thị (Tag Name)">
              <el-input
                v-model="form.tagName"
                placeholder="VD: Nhóm tính cách D"
              />
            </el-form-item>

            <el-form-item>
              <el-checkbox v-model="form.isSystem"
                >Là thẻ hệ thống (Không cho phép xóa)</el-checkbox
              >
            </el-form-item>

            <el-button
              v-permission="'COACHING_TAG_CREATE'"
              type="primary"
              class="w-full font-bold"
              :loading="isSubmitting"
              @click="submitTag"
            >
              <el-icon class="mr-2"><Plus /></el-icon> Thêm Thẻ
            </el-button>
          </el-form>
        </el-card>
      </div>

      <div class="md:col-span-2">
        <el-card shadow="never" class="rounded-xl border-gray-200 h-full">
          <el-table
            :data="tags"
            v-loading="loadingTags"
            stripe
            border
            height="500px"
          >
            <el-table-column label="ID" prop="id" width="70" align="center" />

            <el-table-column label="Mã thẻ (Tag Key)" width="180">
              <template #default="{ row }">
                <el-tag effect="light" class="font-mono font-bold">{{
                  row.tagKey
                }}</el-tag>
              </template>
            </el-table-column>

            <el-table-column
              label="Tên hiển thị"
              prop="tagName"
              min-width="180"
            />

            <el-table-column label="Loại thẻ" width="140" align="center">
              <template #default="{ row }">
                <el-tag :type="row.isSystem ? 'danger' : 'info'" size="small">
                  {{ row.isSystem ? "Hệ thống" : "Tùy chỉnh" }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="Thao tác" width="100" align="center">
              <template #default="{ row }">
                <el-button
                  v-permission="'COACHING_TAG_DELETE'"
                  type="danger"
                  circle
                  plain
                  size="small"
                  :disabled="row.isSystem"
                  :title="
                    row.isSystem ? 'Không thể xóa thẻ hệ thống' : 'Xóa thẻ này'
                  "
                  @click="handleDelete(row)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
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
import AdminService, { type TagResponse } from "../services/admin.service";
import { Plus, Collection, Delete } from "@element-plus/icons-vue"; // Bổ sung Delete
import { ElMessage, ElMessageBox } from "element-plus"; // Bổ sung ElMessageBox
const isSubmitting = ref(false);
const loadingTags = ref(false);
const form = ref({ tagKey: "", tagName: "", isSystem: false });
const tags = ref<TagResponse[]>([]);

const loadTags = async () => {
  loadingTags.value = true;
  try {
    const res = await AdminService.getAllTags();
    if (res.code === 1000) tags.value = res.result || [];
  } catch (e) {
    ElMessage.error("Không thể tải danh sách thẻ");
  } finally {
    loadingTags.value = false;
  }
};

const submitTag = async () => {
  if (!form.value.tagKey || !form.value.tagName) {
    return ElMessage.warning("Vui lòng điền đủ Mã thẻ và Tên hiển thị");
  }

  isSubmitting.value = true;
  try {
    const payload = {
      tagKey: form.value.tagKey.toUpperCase(),
      tagName: form.value.tagName,
      isSystem: form.value.isSystem,
    };
    const res = await AdminService.createTag(payload);
    if (res.code === 1000) {
      ElMessage.success("Tạo Thẻ thành công!");
      form.value = { tagKey: "", tagName: "", isSystem: false };
      loadTags(); // Cập nhật lại bảng
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Lỗi khi tạo thẻ");
  } finally {
    isSubmitting.value = false;
  }
};

const handleDelete = async (row: TagResponse) => {
  if (row.isSystem) return; // Bảo hiểm 2 lớp (Dù đã disable nút ở UI)

  try {
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn xóa thẻ "${row.tagName}" (${row.tagKey}) không?`,
      "Cảnh báo xóa",
      { confirmButtonText: "Xóa ngay", cancelButtonText: "Hủy", type: "error" },
    );

    const res = await AdminService.deleteTag(row.id);
    if (res.code === 1000) {
      ElMessage.success("Đã xóa thẻ thành công!");
      loadTags(); // Load lại bảng sau khi xóa
    }
  } catch (error: any) {
    if (error !== "cancel") {
      ElMessage.error(error.response?.data?.message || "Lỗi khi xóa thẻ");
    }
  }
};

onMounted(() => {
  loadTags();
});
</script>

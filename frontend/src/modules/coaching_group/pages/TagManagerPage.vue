<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
        <el-icon class="text-indigo-600"><Collection /></el-icon> Quản lý Thẻ (Tags)
      </h1>
      <p class="text-gray-500 text-sm mt-1">
        Tạo các thẻ dùng để phân loại học viên và điều kiện mở lớp.
      </p>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <div class="md:col-span-1">
        <BaseCard class="p-0 overflow-hidden">
          <div class="p-4 bg-gray-50 border-b border-gray-100">
            <h3 class="font-bold text-gray-800 flex items-center gap-2">
              <el-icon class="text-indigo-600"><Plus /></el-icon> Tạo Thẻ mới
            </h3>
          </div>

          <div class="p-6">
            <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
              
              <el-form-item label="Mã thẻ (Tag Key)" prop="tagKey">
                <el-input
                  v-model="form.tagKey"
                  placeholder="VD: DISC_D, TARGET_12"
                  class="uppercase"
                  clearable
                />
                <div class="text-xs text-gray-400 mt-1">
                  Chỉ dùng CHỮ IN HOA, SỐ và DẤU GẠCH DƯỚI (Không khoảng trắng).
                </div>
              </el-form-item>

              <el-form-item label="Tên hiển thị (Tag Name)" prop="tagName">
                <el-input
                  v-model="form.tagName"
                  placeholder="VD: Nhóm tính cách D"
                  clearable
                />
              </el-form-item>

              <el-form-item>
                <el-checkbox v-model="form.isSystem">Là thẻ hệ thống (Không cho phép xóa)</el-checkbox>
              </el-form-item>

              <BaseButton
                v-permission="'COACHING_TAG_CREATE'"
                variant="primary"
                class="w-full h-11 font-bold mt-2"
                :loading="isSubmitting"
                @click="submitTag"
              >
                <el-icon class="mr-2"><Plus /></el-icon> Thêm Thẻ Mới
              </BaseButton>
            </el-form>
          </div>
        </BaseCard>
      </div>

      <div class="md:col-span-2">
        <BaseCard class="p-0 overflow-hidden h-full">
          <el-table
            :data="tags"
            v-loading="loadingTags"
            stripe
            height="500px"
          >
            <el-table-column label="ID" prop="id" width="70" align="center">
              <template #default="{ row }">
                <span class="text-gray-500 font-bold">#{{ row.id }}</span>
              </template>
            </el-table-column>

            <el-table-column label="Mã thẻ (Tag Key)" width="180">
              <template #default="{ row }">
                <BaseBadge variant="secondary" class="font-mono uppercase">{{ row.tagKey }}</BaseBadge>
              </template>
            </el-table-column>

            <el-table-column
              label="Tên hiển thị"
              prop="tagName"
              min-width="180"
            >
              <template #default="{ row }">
                <span class="font-medium text-gray-800">{{ row.tagName }}</span>
              </template>
            </el-table-column>

            <el-table-column label="Loại thẻ" width="140" align="center">
              <template #default="{ row }">
                <BaseBadge :variant="row.isSystem ? 'destructive' : 'primary'" size="sm">
                  {{ row.isSystem ? "Hệ thống" : "Tùy chỉnh" }}
                </BaseBadge>
              </template>
            </el-table-column>
            
            <el-table-column label="Thao tác" width="100" align="center" fixed="right">
              <template #default="{ row }">
                <BaseButton
                  v-permission="'COACHING_TAG_DELETE'"
                  variant="destructive"
                  size="icon"
                  :disabled="row.isSystem"
                  :title="row.isSystem ? 'Không thể xóa thẻ hệ thống' : 'Xóa thẻ này'"
                  @click="handleDelete(row)"
                >
                  <el-icon><Delete /></el-icon>
                </BaseButton>
              </template>
            </el-table-column>
          </el-table>
        </BaseCard>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import type { FormInstance, FormRules } from "element-plus";
import AdminService, { type TagResponse } from "../services/admin.service";
import { Plus, Collection, Delete } from "@element-plus/icons-vue"; 
import { ElMessage, ElMessageBox } from "element-plus"; 

import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseCard from '@/shared/components/base/BaseCard.vue';
import BaseBadge from '@/shared/components/base/BaseBadge.vue';

const isSubmitting = ref(false);
const loadingTags = ref(false);
const formRef = ref<FormInstance>();
const tags = ref<TagResponse[]>([]);

const form = ref({ 
  tagKey: "", 
  tagName: "", 
  isSystem: false 
});

// ==========================================
// BỘ RULES VALIDATE THẺ
// ==========================================
const rules = reactive<FormRules>({
  tagKey: [
    { required: true, message: 'Bắt buộc nhập mã thẻ', trigger: 'blur' },
    { min: 3, max: 50, message: 'Độ dài từ 3 đến 50 ký tự', trigger: 'blur' },
    { 
      // LUẬT THÉP: Chỉ cho phép A-Z, 0-9 và dấu gạch dưới _. 
      // Không khoảng trắng, không dấu tiếng Việt.
      pattern: /^[A-Z0-9_]+$/, 
      message: 'Chỉ chấp nhận CHỮ IN HOA, SỐ và DẤU GẠCH DƯỚI (_)', 
      trigger: 'blur' 
    }
  ],
  tagName: [
    { required: true, message: 'Bắt buộc nhập tên hiển thị', trigger: 'blur' },
    { min: 2, max: 100, message: 'Độ dài từ 2 đến 100 ký tự', trigger: 'blur' },
    { 
      // ANTI-XSS: Chặn các ký tự tạo thẻ HTML
      pattern: /^[^<>]*$/, 
      message: 'Tên không được chứa ký tự < hoặc >', 
      trigger: 'blur' 
    }
  ]
});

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
  if (!formRef.value) return;

  // GỌI HÀM VALIDATE TRƯỚC KHI SUBMIT API
  await formRef.value.validate(async (valid) => {
    if (!valid) return;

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
        if (formRef.value) formRef.value.clearValidate();
        loadTags(); 
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || "Lỗi khi tạo thẻ");
    } finally {
      isSubmitting.value = false;
    }
  });
};

const handleDelete = async (row: TagResponse) => {
  if (row.isSystem) return; 

  try {
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn xóa thẻ "${row.tagName}" (${row.tagKey}) không?`,
      "Cảnh báo xóa",
      { confirmButtonText: "Xóa ngay", cancelButtonText: "Hủy", type: "error" },
    );

    const res = await AdminService.deleteTag(row.id);
    if (res.code === 1000) {
      ElMessage.success("Đã xóa thẻ thành công!");
      loadTags(); 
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
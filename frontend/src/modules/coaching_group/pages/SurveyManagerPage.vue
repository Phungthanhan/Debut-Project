<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div
      class="mb-6 flex flex-col md:flex-row justify-between items-start md:items-center gap-4"
    >
      <div>
        <h1 class="text-2xl font-bold text-gray-800">
          Quản lý Khảo sát (Surveys) 📋
        </h1>
        <p class="text-gray-500 text-sm mt-1">
          Danh sách các bài kiểm tra, đánh giá tính cách có gắn luật rẽ nhánh
          (Tag).
        </p>
      </div>

      <el-button
        v-permission="'COACHING_SURVEY_MANAGE'"
        type="primary"
        @click="goToBuilder()"
        size="large"
        class="font-bold shadow-md"
      >
        <el-icon class="mr-2"><Plus /></el-icon> Tạo Khảo Sát Mới
      </el-button>
    </div>

    <el-card shadow="never" class="rounded-xl border-gray-200">
      <el-table
        :data="surveys"
        v-loading="loadingSurveys"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column label="ID" prop="id" width="80" align="center">
          <template #default="{ row }">
            <span class="font-bold text-gray-500">#{{ row.id }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Thông tin Khảo sát" min-width="250">
          <template #default="{ row }">
            <div class="font-bold text-gray-800 text-base mb-1">
              {{ row.title }}
            </div>
            <div class="text-xs text-gray-500 truncate" v-if="row.description">
              {{ row.description }}
            </div>
          </template>
        </el-table-column>

        <el-table-column
          label="Ngày tạo"
          prop="createdAt"
          width="180"
          align="center"
        >
          <template #default="{ row }">
            <span class="text-sm text-gray-600">{{
              formatDate(row.createdAt)
            }}</span>
          </template>
        </el-table-column>

        <el-table-column
          label="Hành động"
          width="150"
          align="center"
          fixed="right"
        >
          <template #default="{ row }">
            <el-button
              v-permission="'COACHING_SURVEY_MANAGE'"
              type="primary"
              plain
              size="small"
              @click="goToBuilder(row.id)"
            >
              <el-icon><Edit /></el-icon>
            </el-button>

            <el-popconfirm
              title="Bạn có chắc muốn xóa khảo sát này?"
              confirm-button-text="Xóa"
              cancel-button-text="Hủy"
              @confirm="handleDelete(row.id)"
            >
              <template #reference>
                <el-button
                  v-permission="'COACHING_SURVEY_MANAGE'"
                  type="danger"
                  plain
                  size="small"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <template #empty>
        <el-empty description="Chưa có bài khảo sát nào." />
      </template>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { storeToRefs } from "pinia";
import { useRouter } from "vue-router";
import { useAdminStore } from "../stores/admin.store";
import { Plus, Edit, Delete } from "@element-plus/icons-vue";

const router = useRouter();
const adminStore = useAdminStore();
const { surveys, loadingSurveys } = storeToRefs(adminStore);

const formatDate = (dateString: string) => {
  if (!dateString) return "";
  return new Intl.DateTimeFormat("vi-VN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
  }).format(new Date(dateString));
};

const goToBuilder = (id?: number) => {
  if (id) {
    router.push(`/admin/coaching-group/surveys/builder/${id}`);
  } else {
    router.push("/admin/coaching-group/surveys/builder");
  }
};

const handleDelete = async (id: number) => {
  await adminStore.deleteSurvey(id);
};

onMounted(() => {
  adminStore.fetchSurveys();
});
</script>

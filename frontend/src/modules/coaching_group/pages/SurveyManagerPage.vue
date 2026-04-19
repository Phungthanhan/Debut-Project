<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">
          Quản lý Khảo sát (Surveys)
        </h1>
        <p class="text-gray-500 text-sm mt-1">
          Danh sách các bài kiểm tra, đánh giá tính cách có gắn luật rẽ nhánh (Tag).
        </p>
      </div>

      <BaseButton
        v-permission="'COACHING_SURVEY_MANAGE'"
        variant="primary"
        size="lg"
        @click="goToBuilder()"
      >
        <el-icon class="mr-2"><Plus /></el-icon> Tạo Khảo Sát Mới
      </BaseButton>
    </div>

    <BaseCard class="p-0 border-gray-200 shadow-never rounded-xl overflow-hidden">
      <el-table
        :data="surveys"
        v-loading="loadingSurveys"
        stripe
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

        <el-table-column label="Ngày tạo" prop="createdAt" width="180" align="center">
          <template #default="{ row }">
            <span class="text-sm text-gray-600">{{ formatDate(row.createdAt) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Hành động" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <div class="flex items-center justify-center gap-2">
              <el-tooltip content="Xem Thống kê Phản hồi" placement="top">
                <BaseButton
                  v-permission="'COACHING_SURVEY_VIEW'"
                  variant="outline"
                  size="sm"
                  class="text-emerald-600 hover:bg-emerald-50 border-emerald-200"
                  @click="goToAnalytics(row.id)"
                >
                  <el-icon><PieChart /></el-icon>
                </BaseButton>
              </el-tooltip>

              <el-tooltip content="Sửa Khảo sát & Luật" placement="top">
                <BaseButton v-permission="'COACHING_SURVEY_MANAGE'" variant="outline" size="sm" @click="goToBuilder(row.id)">
                  <el-icon><Edit /></el-icon>
                </BaseButton>
              </el-tooltip>

              <el-popconfirm title="Bạn có chắc muốn xóa khảo sát này?" confirm-button-text="Xóa" cancel-button-text="Hủy" @confirm="handleDelete(row.id)">
                <template #reference>
                  <span>
                    <el-tooltip content="Xóa" placement="top">
                      <BaseButton v-permission="'COACHING_SURVEY_MANAGE'" variant="destructive" size="sm">
                        <el-icon><Delete /></el-icon>
                      </BaseButton>
                    </el-tooltip>
                  </span>
                </template>
              </el-popconfirm>
            </div>
          </template>
        </el-table-column>

        <template #empty>
          <div class="py-10 text-gray-400 flex flex-col items-center">
            <el-icon class="text-4xl mb-2"><Document /></el-icon>
            <p>Chưa có bài khảo sát nào.</p>
          </div>
        </template>
      </el-table>
    </BaseCard>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { storeToRefs } from "pinia";
import { useRouter } from "vue-router";
import { useAdminStore } from "../stores/admin.store";
import { Plus, Edit, Delete, Document, PieChart } from "@element-plus/icons-vue";
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseCard from '@/shared/components/base/BaseCard.vue';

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

const goToAnalytics = (id: number) => {
  router.push(`/admin/coaching-group/surveys/analytics/${id}`);
};

onMounted(() => {
  adminStore.fetchSurveys();
});
</script>
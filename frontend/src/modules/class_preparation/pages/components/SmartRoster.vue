<!-- frontend/src/modules/class_preparation/pages/components/SmartRoster.vue -->
<template>
  <el-card shadow="never" class="relative">
    <template #header>
      <div class="flex justify-between items-center">
        <h3 class="font-bold text-gray-700">
          Danh sách học viên ({{ students.length }})
        </h3>
        <el-input
          v-model="search"
          placeholder="Tìm tên..."
          style="width: 200px"
          size="small"
          prefix-icon="Search"
        />
      </div>
    </template>

    <div
      class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4"
    >
      <div
        v-for="s in filteredStudents"
        :key="s.student_id"
        class="border rounded-lg p-4 hover:shadow-lg transition cursor-pointer bg-white relative group"
        @click="$emit('select', s.student_id)"
      >
        <div class="absolute top-2 right-2 flex items-center gap-2">
          <el-tag
            v-if="s.is_hot_lead"
            type="danger"
            effect="dark"
            size="small"
            round
            >🔥 Hot</el-tag
          >

          <el-tooltip content="Ghi nhận Lead CRM" placement="top">
            <el-button
              size="small"
              circle
              @click.stop="openLeadCapture(s.student_id)"
              class="!border-none !bg-indigo-50 !text-indigo-600 hover:!bg-indigo-500 hover:!text-white transition-colors shadow-sm opacity-0 group-hover:opacity-100"
            >
              ⚡
            </el-button>
          </el-tooltip>
        </div>

        <div class="flex items-center gap-3 mb-3">
          <el-avatar
            :size="40"
            :src="s.avatar"
            class="bg-blue-100 text-blue-600 font-bold shrink-0"
          >
            {{ s.full_name?.charAt(0) || "U" }}
          </el-avatar>
          
          <div class="flex-1 min-w-0">
            <div class="font-bold text-gray-800 truncate pr-6" :title="s.full_name">
              {{ s.full_name }}
            </div>
            <div class="text-xs text-gray-500 truncate" :title="s.school_name">
              {{ s.school_name }}
            </div>
          </div>
        </div>

        <div class="flex flex-wrap gap-2 text-xs">
          <el-tag size="small" effect="plain">{{
            formatGrade(s.grade)
          }}</el-tag>
          <el-tag size="small" :type="getDiscColor(s.disc_type)" effect="light">
            {{ s.disc_type }}
          </el-tag>
        </div>
      </div>
    </div>

    <el-empty
      v-if="filteredStudents.length === 0"
      description="Không tìm thấy học viên"
    />

    <QuickCaptureDrawer ref="quickCaptureRef" />
  </el-card>
</template>

<script setup lang="ts">
import { ref, computed } from "vue";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import type { StudentCardResponse } from "../../services/class_preparation.service";
import QuickCaptureDrawer from "@/modules/customer_relationship_management/pages/components/QuickCaptureDrawer.vue";

const props = defineProps<{
  students: StudentCardResponse[];
}>();

const emit = defineEmits(["select"]);
const search = ref("");
const route = useRoute();

const quickCaptureRef = ref<InstanceType<typeof QuickCaptureDrawer>>();

// 🌟 Hàm mở Drawer được cập nhật
const openLeadCapture = (studentId: number) => {
  // Lấy ID lớp thật từ URL (Ép kiểu về Number)
  const realClassId = Number(route.params.id);

  if (!realClassId) {
    ElMessage.error("Không xác định được ID lớp học!");
    return;
  }

  if (quickCaptureRef.value) {
    // Truyền 3 tham số: ID lớp thật, ID học sinh thật, và Mảng học sinh thật
    quickCaptureRef.value.open(realClassId, studentId, props.students);
  }
};

const filteredStudents = computed(() => {
  if (!search.value) return props.students;
  return props.students.filter((s) =>
    s.full_name.toLowerCase().includes(search.value.toLowerCase()),
  );
});

const formatGrade = (val: string) => {
  if (val === "GRADE_12") return "Lớp 12";
  if (val === "GRADE_11") return "Lớp 11";
  if (val === "UNIVERSITY") return "Đại học";
  return val;
};

const getDiscColor = (type: string | null) => {
  if (!type) return "info";

  if (type.startsWith("D")) return "danger";
  if (type.startsWith("I")) return "warning";
  if (type.startsWith("S")) return "success";
  if (type.startsWith("C")) return "info";

  return "info";
};
</script>

<template>
  <div class="h-full flex flex-col md:flex-row gap-6 p-2 md:p-4">
    <div
      class="w-full md:w-5/12 bg-white p-6 rounded-2xl border border-slate-100 shadow-[0_4px_20px_-4px_rgba(0,0,0,0.05)] h-fit relative overflow-hidden"
    >
      <div
        class="absolute top-0 left-0 right-0 h-1.5 bg-gradient-to-r from-orange-400 to-red-400"
      ></div>

      <h3
        class="text-xl font-extrabold text-slate-800 mb-6 flex items-center gap-2"
      >
        <div
          class="w-10 h-10 rounded-xl bg-orange-100 text-orange-600 flex items-center justify-center"
        >
          <el-icon><Warning /></el-icon>
        </div>
        Tạo báo cáo sự cố
      </h3>

      <el-form :model="form" label-position="top" size="large">
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Loại sự cố" class="font-bold text-slate-700">
            <el-select
              v-model="form.type"
              placeholder="Chọn loại"
              class="w-full custom-select"
            >
              <el-option label="Kỹ thuật" value="TECHNICAL" />
              <el-option label="Giảng viên" value="TEACHER" />
              <el-option label="Học viên" value="STUDENT" />
              <el-option label="Khác" value="OTHER" />
            </el-select>
          </el-form-item>

          <el-form-item label="Mức độ" class="font-bold text-slate-700">
            <el-select
              v-model="form.severity"
              placeholder="Mức độ"
              class="w-full custom-select"
            >
              <el-option label="Thấp" value="LOW" />
              <el-option label="Trung bình" value="MEDIUM" />
              <el-option label="Cao" value="HIGH" />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item
          label="Mô tả chi tiết"
          class="font-bold text-slate-700 mt-2"
        >
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="5"
            placeholder="Mô tả cụ thể sự việc đã xảy ra..."
            class="custom-textarea"
          />
        </el-form-item>

        <el-button
          v-permission="'OPERATING_ACTION_EXECUTE'"
          type="warning"
          class="w-full !rounded-xl !h-12 font-bold text-base shadow-sm hover:shadow-md mt-2"
          :loading="store.processing"
          @click="submitIncident"
        >
          <el-icon class="mr-2 text-lg"><Promotion /></el-icon> GỬI BÁO CÁO
        </el-button>
      </el-form>
    </div>

    <div
      class="w-full md:w-7/12 bg-slate-50/50 p-6 rounded-2xl border border-slate-200 h-full overflow-auto"
    >
      <h3
        class="text-xl font-extrabold text-slate-800 mb-6 flex items-center gap-2"
      >
        <div
          class="w-10 h-10 rounded-xl bg-slate-200 text-slate-600 flex items-center justify-center"
        >
          <el-icon><Clock /></el-icon>
        </div>
        Lịch sử báo cáo
        <span
          class="bg-slate-200 text-slate-600 text-sm px-2 py-0.5 rounded-md"
          >{{ store.incidents.length }}</span
        >
      </h3>

      <div
        v-if="store.incidents.length === 0"
        class="flex flex-col items-center justify-center py-16 text-slate-400"
      >
        <el-empty
          description="Lớp học diễn ra suôn sẻ, chưa có sự cố nào"
          :image-size="120"
        />
      </div>

      <div v-else class="pl-2">
        <el-timeline>
          <el-timeline-item
            v-for="item in store.incidents"
            :key="item.id"
            :timestamp="formatTime(item.created_at)"
            placement="top"
            :type="getSeverityColor(item.severity)"
            :hollow="true"
            size="large"
          >
            <div
              class="bg-white p-4 rounded-xl border border-slate-100 shadow-sm hover:shadow-md transition-shadow ml-2 relative"
            >
              <div
                class="absolute w-3 h-3 bg-white border-l border-t border-slate-100 transform -rotate-45 top-4 -left-1.5"
              ></div>

              <div class="flex justify-between items-start mb-2 relative z-10">
                <el-tag
                  :type="getSeverityColor(item.severity)"
                  effect="light"
                  class="!border-none font-bold !rounded-md"
                >
                  {{ getTypeName(item.type) }}
                </el-tag>
                <span
                  class="text-xs font-bold"
                  :class="
                    item.severity === 'HIGH'
                      ? 'text-red-500'
                      : item.severity === 'MEDIUM'
                        ? 'text-orange-500'
                        : 'text-slate-400'
                  "
                >
                  Mức: {{ item.severity }}
                </span>
              </div>
              <p
                class="text-slate-700 text-sm whitespace-pre-line leading-relaxed relative z-10"
              >
                {{ item.description }}
              </p>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useOperatingStore } from "../../stores/operating.store";
import { Warning, Clock, Promotion } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import type {
  ScheduleType,
  IncidentRequest,
} from "../../services/operating.service";
import dayjs from "dayjs";

const props = defineProps<{
  scheduleId: number;
  type: ScheduleType;
}>();

const store = useOperatingStore();

const form = ref<IncidentRequest>({
  type: "TECHNICAL",
  severity: "LOW",
  description: "",
});

// --- UTILS ---
const formatTime = (date: string) => dayjs(date).format("HH:mm - DD/MM/YYYY");

const getSeverityColor = (severity: string) => {
  if (severity === "HIGH") return "danger";
  if (severity === "MEDIUM") return "warning";
  return "info";
};

const getTypeName = (type: string) => {
  const map: Record<string, string> = {
    TECHNICAL: "Kỹ thuật",
    TEACHER: "Giảng viên",
    STUDENT: "Học viên",
    OTHER: "Khác",
  };
  return map[type] || type;
};

// --- ACTIONS ---
const submitIncident = async () => {
  if (!form.value.description || form.value.description.trim() === "") {
    ElMessage.warning("Vui lòng nhập mô tả sự cố.");
    return;
  }

  await store.logIncident(props.scheduleId, props.type, form.value);

  form.value = {
    type: "TECHNICAL",
    severity: "LOW",
    description: "",
  };
};

onMounted(() => {
  store.fetchIncidents(props.scheduleId, props.type);
});
</script>

<style scoped>
:deep(.el-timeline-item__timestamp) {
  color: #64748b;
  font-weight: 600;
  font-size: 13px;
  margin-bottom: 8px;
}
:deep(.custom-select .el-input__wrapper),
:deep(.custom-textarea .el-textarea__inner) {
  background-color: #f8fafc;
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  transition: all 0.2s;
}
:deep(.custom-select .el-input__wrapper.is-focus),
:deep(.custom-textarea .el-textarea__inner:focus) {
  background-color: #ffffff;
  box-shadow: 0 0 0 2px rgba(249, 115, 22, 0.3) inset !important; /* Cam nhạt */
}
</style>

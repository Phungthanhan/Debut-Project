<script setup lang="ts">
import { ref, watch, computed, reactive } from "vue";
import {
  ElMessage,
  ElMessageBox,
  type FormInstance,
  type FormRules,
} from "element-plus";
import {
  Check,
  Plus,
  Download,
  Upload,
  InfoFilled,
  Refresh,
  EditPen,
} from "@element-plus/icons-vue";
import * as XLSX from "xlsx";
import { useDiscStore } from "../../stores/disc.store";
import DiscService, { type DiscScoringRule } from "../../services/disc.service";

import { useAuthStore } from "@/modules/auth/stores/auth.store";

interface FactorData {
  D: number[];
  I: number[];
  S: number[];
  C: number[];
}

const discStore = useDiscStore();
const authStore = useAuthStore();

const rules = ref<DiscScoringRule[]>([]);
const loading = ref(false);
const creating = ref(false);
const showCreateDialog = ref(false);
const activeTab = ref("graph1_most");

const editingId = ref<number | null>(null);
const templateId = computed(() => discStore.currentTemplate?.id);

// --- CẤU HÌNH SỐ CÂU HỎI (DYNAMIC) ---
const newRuleForm = ref({
  name: "",
  description: "",
  type: "CUSTOM",
  questionCount: 28,
});

// ==========================================
// 1. VALIDATION & FORMATTER (THÊM MỚI)
// ==========================================
const ruleFormRef = ref<FormInstance>();

const validateNotBlank = (rule: any, value: string, callback: any) => {
  if (!value || value.trim().length === 0) {
    callback(new Error("Tên cấu hình không được để trống!"));
  } else {
    callback();
  }
};

const ruleFormRules = reactive<FormRules>({
  name: [
    { validator: validateNotBlank, trigger: ["blur", "change"] },
    {
      pattern: /^[^@#$%^*{}\[\]\\]+$/,
      message: "Không chứa ký tự đặc biệt (@, #, $, %...)",
      trigger: "blur",
    },
  ],
});

// Chặn vật lý khi gõ
const handleNameInput = (val: string) => {
  let s = val.replace(/^\s+/, "");
  s = s.replace(/<[^>]*>?/gm, ""); // Chặn HTML
  newRuleForm.value.name = s;
};

const handleDescInput = (val: string) => {
  let s = val.replace(/^\s+/, "");
  s = s.replace(/<[^>]*>?/gm, ""); // Chặn HTML
  newRuleForm.value.description = s;
};
// ==========================================

const maxQuestions = computed(() => newRuleForm.value.questionCount || 28);
const sizeNormal = computed(() => maxQuestions.value + 1);
const sizeDiff = computed(() => maxQuestions.value * 2 + 1);

const createArray = (size: number) => Array(size).fill(0);

const scoringData = reactive({
  graph1_most: { D: [], I: [], S: [], C: [] } as FactorData,
  graph2_least: { D: [], I: [], S: [], C: [] } as FactorData,
  graph3_diff: { D: [], I: [], S: [], C: [] } as FactorData,
});

const initScoringData = () => {
  const sNorm = sizeNormal.value;
  const sDiff = sizeDiff.value;

  scoringData.graph1_most = {
    D: createArray(sNorm),
    I: createArray(sNorm),
    S: createArray(sNorm),
    C: createArray(sNorm),
  };
  scoringData.graph2_least = {
    D: createArray(sNorm),
    I: createArray(sNorm),
    S: createArray(sNorm),
    C: createArray(sNorm),
  };
  scoringData.graph3_diff = {
    D: createArray(sDiff),
    I: createArray(sDiff),
    S: createArray(sDiff),
    C: createArray(sDiff),
  };
};

watch(
  () => newRuleForm.value.questionCount,
  (newVal) => {
    if (!editingId.value) {
      initScoringData();
    }
  },
  { immediate: true },
);

// --- API FETCH ---
const fetchRules = async () => {
  if (!templateId.value) return;
  loading.value = true;
  try {
    const res = await DiscService.getScoringRules(templateId.value);
    if (res.code === 1000) rules.value = res.result;
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

watch(
  templateId,
  (newId) => {
    if (newId) fetchRules();
  },
  { immediate: true },
);

// --- EXCEL LOGIC ---
const downloadTemplate = () => {
  const rows = [];
  const Q = maxQuestions.value;
  const TOTAL_DIFF = sizeDiff.value;
  const TOTAL_NORM = sizeNormal.value;

  rows.push([
    `System Index (Max ${Q} Questions)`,
    "Raw Score (Most/Least)",
    "Diff Score (Graph 3)",
    "Most_D",
    "Most_I",
    "Most_S",
    "Most_C",
    "Least_D",
    "Least_I",
    "Least_S",
    "Least_C",
    "Diff_D",
    "Diff_I",
    "Diff_S",
    "Diff_C",
  ]);

  for (let i = 0; i < TOTAL_DIFF; i++) {
    const diffValue = i - Q;
    const rawValue = i < TOTAL_NORM ? i : "";
    const sampleVal = Math.round((i / TOTAL_DIFF) * 100);
    const sampleNormal =
      i < TOTAL_NORM ? Math.round((i / TOTAL_NORM) * 100) : "";

    rows.push([
      i,
      rawValue,
      diffValue,
      i < TOTAL_NORM ? sampleNormal : "",
      i < TOTAL_NORM ? sampleNormal : "",
      i < TOTAL_NORM ? sampleNormal : "",
      i < TOTAL_NORM ? sampleNormal : "",
      i < TOTAL_NORM ? sampleNormal : "",
      i < TOTAL_NORM ? sampleNormal : "",
      i < TOTAL_NORM ? sampleNormal : "",
      i < TOTAL_NORM ? sampleNormal : "",
      sampleVal,
      sampleVal,
      sampleVal,
      sampleVal,
    ]);
  }

  const ws = XLSX.utils.aoa_to_sheet(rows);
  ws["!cols"] = [
    { wch: 25 },
    { wch: 20 },
    { wch: 20 },
    { wch: 8 },
    { wch: 8 },
    { wch: 8 },
    { wch: 8 },
  ];
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, "Config");
  XLSX.writeFile(wb, `DISC_Norms_${Q}Questions.xlsx`);
};

const handleFileUpload = (file: File) => {
  const reader = new FileReader();
  reader.onload = (e) => {
    try {
      const data = new Uint8Array(e.target?.result as ArrayBuffer);
      const workbook = XLSX.read(data, { type: "array" });
      const sheetName = workbook.SheetNames[0];
      if (!sheetName)
        return ElMessage.error("File lỗi: Không tìm thấy Sheet nào.");

      const sheet = workbook.Sheets[sheetName];
      if (!sheet)
        return ElMessage.error("File lỗi: Không thể đọc dữ liệu Sheet.");

      const jsonData: any[] = XLSX.utils.sheet_to_json(sheet);

      if (jsonData.length < sizeNormal.value) {
        ElMessage.error(
          `File Excel không khớp! Cần ít nhất ${sizeNormal.value} dòng.`,
        );
        return;
      }

      if (!editingId.value) initScoringData();

      for (let i = 0; i < sizeDiff.value; i++) {
        const row = jsonData[i];
        if (!row) continue;
        if (i < sizeNormal.value) {
          scoringData.graph1_most.D[i] = row["Most_D"] || 0;
          scoringData.graph1_most.I[i] = row["Most_I"] || 0;
          scoringData.graph1_most.S[i] = row["Most_S"] || 0;
          scoringData.graph1_most.C[i] = row["Most_C"] || 0;
          scoringData.graph2_least.D[i] = row["Least_D"] || 0;
          scoringData.graph2_least.I[i] = row["Least_I"] || 0;
          scoringData.graph2_least.S[i] = row["Least_S"] || 0;
          scoringData.graph2_least.C[i] = row["Least_C"] || 0;
        }
        scoringData.graph3_diff.D[i] = row["Diff_D"] || 0;
        scoringData.graph3_diff.I[i] = row["Diff_I"] || 0;
        scoringData.graph3_diff.S[i] = row["Diff_S"] || 0;
        scoringData.graph3_diff.C[i] = row["Diff_C"] || 0;
      }
      ElMessage.success("Import thành công!");
    } catch (err) {
      ElMessage.error("Lỗi đọc file Excel.");
    }
  };
  reader.readAsArrayBuffer(file);
  return false;
};

const handleEdit = (row: DiscScoringRule) => {
  editingId.value = row.id;
  newRuleForm.value.name = row.name;
  newRuleForm.value.description = row.description || "";
  const rawConfig =
    (row as any).ruleConfig ||
    (row as any).config ||
    (row as any).rule_config ||
    {};
  const qCount = rawConfig.meta_questions || 28;
  newRuleForm.value.questionCount = qCount;

  setTimeout(() => {
    if (rawConfig.norms) {
      scoringData.graph1_most = JSON.parse(
        JSON.stringify(rawConfig.norms.graph1_most || {}),
      );
      scoringData.graph2_least = JSON.parse(
        JSON.stringify(rawConfig.norms.graph2_least || {}),
      );
      scoringData.graph3_diff = JSON.parse(
        JSON.stringify(rawConfig.norms.graph3_diff || {}),
      );
    } else {
      initScoringData();
    }
    showCreateDialog.value = true;
  }, 50);
};

const handleSave = async () => {
  if (!ruleFormRef.value) return;

  // KÍCH HOẠT QUÉT FORM TRƯỚC KHI LƯU
  await ruleFormRef.value.validate(async (valid) => {
    if (valid) {
      if (!templateId.value) return;

      creating.value = true;
      try {
        const payload = {
          name: newRuleForm.value.name.trim(),
          description: newRuleForm.value.description.trim(),
          type: `${newRuleForm.value.questionCount}_POINTS_DETAILED`,
          ruleConfig: {
            norms: {
              graph1_most: scoringData.graph1_most,
              graph2_least: scoringData.graph2_least,
              graph3_diff: scoringData.graph3_diff,
            },
            method: "DISC_CLASSIC_3_GRAPHS",
            meta_questions: newRuleForm.value.questionCount,
          },
        };

        let res;
        if (editingId.value) {
          res = await DiscService.updateScoringRule(
            templateId.value,
            editingId.value,
            payload,
          );
          ElMessage.success("Cập nhật thành công");
        } else {
          res = await DiscService.createScoringRule(templateId.value, payload);
          ElMessage.success("Tạo mới thành công");
        }

        if (res.code === 1000) {
          showCreateDialog.value = false;
          fetchRules();
          handleCloseDialog();
        }
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi khi lưu cấu hình");
      } finally {
        creating.value = false;
      }
    } else {
      ElMessage.warning("Vui lòng kiểm tra lại các trường bị lỗi!");
    }
  });
};

const handleCloseDialog = () => {
  editingId.value = null;
  newRuleForm.value.name = "";
  newRuleForm.value.description = "";
  newRuleForm.value.questionCount = 28;
  initScoringData();
  // Clear lỗi form khi đóng
  if (ruleFormRef.value) ruleFormRef.value.clearValidate();
};

const handleActivate = (rule: DiscScoringRule) => {
  if (!templateId.value) return;
  ElMessageBox.confirm(
    `Bạn có chắc muốn áp dụng phiên bản "${rule.name}"?`,
    "Xác nhận kích hoạt",
    { confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "warning" },
  ).then(async () => {
    try {
      await DiscService.activateScoringRule(templateId.value!, rule.id);
      ElMessage.success("Đã kích hoạt cấu hình mới");
      fetchRules();
    } catch (e) {
      ElMessage.error("Lỗi kích hoạt");
    }
  });
};

const getRuleLabel = (type: string) => {
  if (type && type.includes("_POINTS_DETAILED")) {
    return `Thang ${type.split("_")[0]} câu`;
  }
  return type;
};
</script>

<template>
  <div class="py-4 font-sans">
    <div class="flex justify-between items-center mb-6">
      <div>
        <h3 class="text-lg font-bold text-gray-800">
          Quản lý thang điểm (Flexible)
        </h3>
        <p class="text-sm text-gray-500">
          Cấu hình quy đổi điểm thô sang điểm biểu đồ
        </p>
      </div>
      <el-button
        v-permission="'DISC_TEMPLATE_UPDATE'"
        type="primary"
        :icon="Plus"
        @click="
          showCreateDialog = true;
          editingId = null;
        "
      >
        Tạo cấu hình mới
      </el-button>
    </div>

    <el-table
      :data="rules"
      stripe
      border
      v-loading="loading"
      class="shadow-sm rounded-lg overflow-hidden"
    >
      <el-table-column label="Version" width="80" :align="'center'"
        ><template #default="{ row }"
          >v{{ row.version }}</template
        ></el-table-column
      >
      <el-table-column label="Tên cấu hình" prop="name" min-width="200" />
      <el-table-column label="Loại" width="150" :align="'center'">
        <template #default="{ row }"
          ><el-tag effect="plain">{{
            getRuleLabel(row.type)
          }}</el-tag></template
        >
      </el-table-column>
      <el-table-column label="Trạng thái" width="100" :align="'center'">
        <template #default="{ row }"
          ><el-tag :type="row.isActive ? 'success' : 'info'">{{
            row.isActive ? "Active" : "History"
          }}</el-tag></template
        >
      </el-table-column>

      <el-table-column label="Thao tác" width="180" :align="'center'">
        <template #default="{ row }">
          <div class="flex justify-center gap-2">
            <el-button
              v-if="authStore.hasPermission('DISC_TEMPLATE_UPDATE')"
              type="warning"
              link
              size="small"
              :icon="EditPen"
              @click="handleEdit(row)"
            >
              Sửa
            </el-button>

            <el-button
              v-if="
                !row.isActive && authStore.hasPermission('DISC_TEMPLATE_UPDATE')
              "
              type="primary"
              link
              size="small"
              :icon="Check"
              @click="handleActivate(row)"
            >
              Áp dụng
            </el-button>
            <span
              v-else-if="row.isActive"
              class="text-xs text-green-600 font-bold flex items-center pt-1"
            >
              <el-icon><Check /></el-icon> Active
            </span>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="showCreateDialog"
      :title="editingId ? 'Cập nhật thang điểm' : 'Thiết lập thang điểm mới'"
      width="1100px"
      top="2vh"
      destroy-on-close
      append-to-body
      @closed="handleCloseDialog"
    >
      <div
        class="bg-indigo-50 p-4 rounded-lg mb-4 border border-indigo-100 flex flex-col gap-3"
      >
        <div class="flex items-center gap-2 text-indigo-800 font-bold">
          <el-icon><InfoFilled /></el-icon> Bước 1: Xác định số câu hỏi của bài
          Test
        </div>
        <div class="flex items-center gap-4 pl-6">
          <span class="text-sm text-gray-700 font-medium"
            >Số lượng câu hỏi:</span
          >
          <el-input-number
            v-model="newRuleForm.questionCount"
            :min="5"
            :max="100"
            class="!w-32"
          />
          <span class="text-xs text-gray-500 italic"
            >Hệ thống sẽ tạo bảng tương ứng với
            <b>{{ newRuleForm.questionCount }}</b> câu.</span
          >
        </div>
      </div>

      <div
        class="bg-white p-4 rounded-lg mb-4 border border-gray-200 flex justify-between items-center shadow-sm"
      >
        <div class="text-sm text-gray-600 pl-2">
          <b>Bước 2:</b> Tải file mẫu Excel, điền số liệu rồi Upload lại.
        </div>
        <div class="flex gap-2">
          <el-button size="small" :icon="Download" @click="downloadTemplate"
            >Tải mẫu Excel</el-button
          >
          <el-upload
            v-if="authStore.hasPermission('DISC_TEMPLATE_UPDATE')"
            action="#"
            :show-file-list="false"
            accept=".xlsx, .xls"
            :before-upload="handleFileUpload"
          >
            <el-button size="small" type="success" :icon="Upload"
              >Upload Excel</el-button
            >
          </el-upload>
        </div>
      </div>

      <el-form
        ref="ruleFormRef"
        :model="newRuleForm"
        :rules="ruleFormRules"
        label-position="top"
        class="mb-2"
      >
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <el-form-item label="Tên cấu hình (Bắt buộc)" prop="name">
            <el-input
              v-model="newRuleForm.name"
              placeholder="VD: Thang điểm chuẩn 2026"
              maxlength="100"
              show-word-limit
              @input="handleNameInput"
            />
          </el-form-item>
          <el-form-item label="Mô tả" prop="description">
            <el-input
              v-model="newRuleForm.description"
              placeholder="Ghi chú thêm..."
              maxlength="200"
              show-word-limit
              @input="handleDescInput"
            />
          </el-form-item>
        </div>
      </el-form>

      <el-tabs v-model="activeTab" type="border-card">
        <el-tab-pane label="Biểu đồ 1 (Most)" name="graph1_most">
          <div class="h-[400px] overflow-auto custom-scrollbar">
            <table class="w-full text-sm border text-center">
              <thead class="bg-gray-100 sticky top-0 z-10 font-bold shadow-sm">
                <tr>
                  <th class="p-2 border bg-gray-50">Raw Score</th>
                  <th class="p-2 border text-red-600 bg-red-50">D</th>
                  <th class="p-2 border text-yellow-600 bg-yellow-50">I</th>
                  <th class="p-2 border text-green-600 bg-green-50">S</th>
                  <th class="p-2 border text-blue-600 bg-blue-50">C</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="(val, idx) in sizeNormal"
                  :key="idx"
                  class="hover:bg-blue-50 transition-colors"
                >
                  <td class="bg-gray-50 font-bold text-xs border p-2">
                    {{ idx }}
                  </td>
                  <td class="border p-0">
                    <el-input-number
                      v-model="scoringData.graph1_most.D[idx]"
                      :controls="false"
                      class="w-full !border-none"
                      :min="0"
                      :max="100"
                    />
                  </td>
                  <td class="border p-0">
                    <el-input-number
                      v-model="scoringData.graph1_most.I[idx]"
                      :controls="false"
                      class="w-full !border-none"
                      :min="0"
                      :max="100"
                    />
                  </td>
                  <td class="border p-0">
                    <el-input-number
                      v-model="scoringData.graph1_most.S[idx]"
                      :controls="false"
                      class="w-full !border-none"
                      :min="0"
                      :max="100"
                    />
                  </td>
                  <td class="border p-0">
                    <el-input-number
                      v-model="scoringData.graph1_most.C[idx]"
                      :controls="false"
                      class="w-full !border-none"
                      :min="0"
                      :max="100"
                    />
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="Biểu đồ 2 (Least)" name="graph2_least">
          <div class="h-[400px] overflow-auto custom-scrollbar">
            <table class="w-full text-sm border text-center">
              <thead class="bg-gray-100 sticky top-0 z-10 font-bold shadow-sm">
                <tr>
                  <th class="p-2 border bg-gray-50">Raw Score</th>
                  <th class="p-2 border text-red-600 bg-red-50">D</th>
                  <th class="p-2 border text-yellow-600 bg-yellow-50">I</th>
                  <th class="p-2 border text-green-600 bg-green-50">S</th>
                  <th class="p-2 border text-blue-600 bg-blue-50">C</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="(val, idx) in sizeNormal"
                  :key="idx"
                  class="hover:bg-blue-50 transition-colors"
                >
                  <td class="bg-gray-50 font-bold text-xs border p-2">
                    {{ idx }}
                  </td>
                  <td class="border p-0">
                    <el-input-number
                      v-model="scoringData.graph2_least.D[idx]"
                      :controls="false"
                      class="w-full !border-none"
                      :min="0"
                      :max="100"
                    />
                  </td>
                  <td class="border p-0">
                    <el-input-number
                      v-model="scoringData.graph2_least.I[idx]"
                      :controls="false"
                      class="w-full !border-none"
                      :min="0"
                      :max="100"
                    />
                  </td>
                  <td class="border p-0">
                    <el-input-number
                      v-model="scoringData.graph2_least.S[idx]"
                      :controls="false"
                      class="w-full !border-none"
                      :min="0"
                      :max="100"
                    />
                  </td>
                  <td class="border p-0">
                    <el-input-number
                      v-model="scoringData.graph2_least.C[idx]"
                      :controls="false"
                      class="w-full !border-none"
                      :min="0"
                      :max="100"
                    />
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="Biểu đồ 3 (Diff)" name="graph3_diff">
          <div class="h-[400px] overflow-auto custom-scrollbar">
            <div
              class="p-2 bg-orange-50 text-orange-800 text-xs border-b sticky top-0 z-20 font-medium"
            >
              Dải điểm hiệu số cho bài test <b>{{ maxQuestions }} câu</b> chạy
              từ <b>-{{ maxQuestions }}</b> đến <b>+{{ maxQuestions }}</b
              >.
            </div>
            <table class="w-full text-sm border text-center">
              <thead
                class="bg-gray-100 sticky top-[33px] z-10 font-bold shadow-sm"
              >
                <tr>
                  <th class="w-20 border bg-gray-50 text-gray-400 font-normal">
                    Index
                  </th>
                  <th
                    class="bg-orange-100 text-orange-700 border border-orange-200"
                  >
                    Hiệu số
                  </th>
                  <th class="p-2 border text-red-600 bg-red-50">D</th>
                  <th class="p-2 border text-yellow-600 bg-yellow-50">I</th>
                  <th class="p-2 border text-green-600 bg-green-50">S</th>
                  <th class="p-2 border text-blue-600 bg-blue-50">C</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="(val, idx) in sizeDiff"
                  :key="idx"
                  class="hover:bg-orange-50 transition-colors"
                >
                  <td class="bg-gray-50 text-gray-400 text-xs border p-2">
                    {{ idx }}
                  </td>
                  <td class="bg-orange-50 font-bold text-orange-700 border p-2">
                    {{ idx - maxQuestions }}
                  </td>

                  <td class="border p-0">
                    <el-input-number
                      v-model="scoringData.graph3_diff.D[idx]"
                      :controls="false"
                      class="w-full !border-none"
                      :min="0"
                      :max="100"
                    />
                  </td>
                  <td class="border p-0">
                    <el-input-number
                      v-model="scoringData.graph3_diff.I[idx]"
                      :controls="false"
                      class="w-full !border-none"
                      :min="0"
                      :max="100"
                    />
                  </td>
                  <td class="border p-0">
                    <el-input-number
                      v-model="scoringData.graph3_diff.S[idx]"
                      :controls="false"
                      class="w-full !border-none"
                      :min="0"
                      :max="100"
                    />
                  </td>
                  <td class="border p-0">
                    <el-input-number
                      v-model="scoringData.graph3_diff.C[idx]"
                      :controls="false"
                      class="w-full !border-none"
                      :min="0"
                      :max="100"
                    />
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-tab-pane>
      </el-tabs>

      <template #footer>
        <div class="flex justify-between items-center w-full">
          <el-button
            v-if="authStore.hasPermission('DISC_TEMPLATE_UPDATE')"
            type="info"
            link
            :icon="Refresh"
            @click="initScoringData"
            >Reset Data</el-button
          >
          <div v-else></div>
          <div class="flex gap-3">
            <el-button @click="showCreateDialog = false">Hủy</el-button>
            <el-button
              v-permission="'DISC_TEMPLATE_UPDATE'"
              type="primary"
              :loading="creating"
              @click="handleSave"
            >
              <el-icon class="mr-1"><Check /></el-icon>
              {{ editingId ? "Cập nhật" : "Lưu mới" }}
            </el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
:deep(table .el-input-number .el-input__inner) {
  text-align: center;
  border: none;
  background: transparent;
  box-shadow: none;
  font-size: 13px;
  height: 36px;
  font-weight: 500;
  color: #374151;
}
:deep(table .el-input__wrapper) {
  box-shadow: none !important;
  padding: 0;
  background-color: transparent;
  border-radius: 0;
}
:deep(table .el-input__wrapper.is-focus) {
  background-color: #ffffff;
  box-shadow: inset 0 0 0 2px #3b82f6 !important;
  z-index: 5;
}
:deep(.el-input-number .el-input-number__decrease),
:deep(.el-input-number .el-input-number__increase) {
  display: none;
}
.custom-scrollbar::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: #f1f5f9;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 4px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}
</style>

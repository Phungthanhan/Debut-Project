<template>
  <div
    class="relative min-h-screen p-6 lg:p-10 overflow-hidden bg-background z-0"
    v-loading="store.isLoading"
  >
    <div
      class="absolute top-[-10%] left-[-10%] w-[40%] h-[40%] rounded-full bg-primary/10 blur-[120px] -z-10 pointer-events-none"
    ></div>
    <div
      class="absolute bottom-[-10%] right-[-5%] w-[30%] h-[40%] rounded-full bg-orange-500/10 blur-[120px] -z-10 pointer-events-none"
    ></div>

    <div class="max-w-6xl mx-auto space-y-8 relative z-10">
      <div
        class="flex flex-col md:flex-row md:items-center justify-between gap-6 p-8 rounded-3xl shadow-sm border border-white/40 bg-card/80 backdrop-blur-xl backdrop-saturate-150"
      >
        <div class="flex items-start gap-5">
          <div
            class="flex-shrink-0 w-16 h-16 rounded-2xl bg-gradient-to-br from-primary/20 to-primary/5 border border-primary/10 flex items-center justify-center shadow-inner"
          >
            <span class="text-3xl drop-shadow-md">⚙️</span>
          </div>
          <div>
            <h1 class="text-3xl font-extrabold text-foreground tracking-tight">
              Engine Chấm Điểm
              <span
                class="text-transparent bg-clip-text bg-gradient-to-r from-primary to-indigo-500"
                >Lead AI</span
              >
            </h1>
            <p
              class="text-muted-foreground mt-2 text-[15px] max-w-2xl leading-relaxed"
            >
              Thiết lập trọng số cho các hành vi của học viên. Hệ thống sẽ tự
              động tổng hợp và phân loại phễu khách hàng
              <span
                class="font-bold text-red-500 bg-red-50 px-2 py-0.5 rounded-md"
                >HOT</span
              >,
              <span
                class="font-bold text-orange-500 bg-orange-50 px-2 py-0.5 rounded-md"
                >WARM</span
              >.
            </p>
          </div>
        </div>

        <div
          v-show="activeTab === 'scoring'"
          class="flex items-center gap-3 shrink-0 animate-in fade-in duration-300"
        >
          <el-button
            @click="store.fetchRules()"
            :disabled="store.isSaving"
            class="!rounded-xl !h-12 !px-5 !border-border !text-foreground hover:!bg-muted transition-all"
          >
            <span class="text-lg mr-2">🔄</span> Làm mới
          </el-button>
          <el-button
            type="primary"
            :loading="store.isSaving"
            @click="submitForm"
            class="!rounded-xl !h-12 !px-8 !font-bold !bg-primary hover:!bg-primary/90 !border-none shadow-[0_8px_20px_-6px_hsl(var(--primary))] hover:shadow-[0_12px_25px_-6px_hsl(var(--primary))] transition-all hover:-translate-y-1"
          >
            <span class="text-lg mr-2">💾</span> Lưu Cấu Hình
          </el-button>
        </div>
      </div>

      <div
        class="flex items-center gap-2 p-1.5 bg-card/60 backdrop-blur-md border border-white/40 rounded-2xl w-fit shadow-sm"
      >
        <button
          @click="activeTab = 'scoring'"
          :class="
            activeTab === 'scoring'
              ? 'bg-primary text-primary-foreground shadow-md'
              : 'text-muted-foreground hover:text-foreground hover:bg-white/50'
          "
          class="px-6 py-3 rounded-xl font-semibold text-sm transition-all duration-300 flex items-center gap-2"
        >
          <span class="text-lg">🎯</span> Quy tắc chấm điểm
        </button>
        <button
          @click="activeTab = 'tags'"
          :class="
            activeTab === 'tags'
              ? 'bg-indigo-500 text-white shadow-md'
              : 'text-muted-foreground hover:text-foreground hover:bg-white/50'
          "
          class="px-6 py-3 rounded-xl font-semibold text-sm transition-all duration-300 flex items-center gap-2"
        >
          <span class="text-lg">🏷️</span> Quản lý Nhãn (Tags)
        </button>
      </div>

      <div
        v-show="activeTab === 'scoring'"
        class="animate-in fade-in slide-in-from-bottom-4 duration-500"
      >
        <el-form
          :model="localForm"
          :rules="rules"
          ref="ruleFormRef"
          label-position="top"
        >
          <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">
            <div
              class="group bg-card rounded-[var(--radius)] p-7 shadow-sm border border-border hover:border-primary/30 hover:shadow-md transition-all duration-300 relative overflow-hidden"
            >
              <div
                class="absolute top-0 left-0 w-1 h-full bg-yellow-400 opacity-0 group-hover:opacity-100 transition-opacity"
              ></div>
              <h2
                class="text-xl font-bold mb-6 flex items-center gap-3 text-foreground"
              >
                <div class="p-2.5 bg-yellow-100 rounded-xl text-yellow-600">
                  <span class="text-xl">⭐</span>
                </div>
                1. Đánh giá từ Giảng viên
              </h2>
              <div class="space-y-5">
                <el-form-item prop="ratingWeight.5_star">
                  <template #label
                    ><span class="font-semibold text-foreground"
                      >Mức 5 Sao (Rất quan tâm)</span
                    ></template
                  >
                  <el-input-number
                    v-model="localForm.ratingWeight['5_star']"
                    :min="0"
                    :max="100"
                    class="w-full !rounded-xl"
                    controls-position="right"
                    size="large"
                  />
                </el-form-item>
                <el-form-item prop="ratingWeight.4_star">
                  <template #label
                    ><span class="font-semibold text-foreground"
                      >Mức 4 Sao (Quan tâm vừa)</span
                    ></template
                  >
                  <el-input-number
                    v-model="localForm.ratingWeight['4_star']"
                    :min="0"
                    :max="100"
                    class="w-full !rounded-xl"
                    controls-position="right"
                    size="large"
                  />
                </el-form-item>
                <el-form-item prop="ratingWeight.3_star" class="mb-0">
                  <template #label
                    ><span class="font-semibold text-foreground"
                      >Mức 3 Sao (Bình thường)</span
                    ></template
                  >
                  <el-input-number
                    v-model="localForm.ratingWeight['3_star']"
                    :min="0"
                    :max="100"
                    class="w-full !rounded-xl"
                    controls-position="right"
                    size="large"
                  />
                </el-form-item>
              </div>
            </div>

            <div class="space-y-8">
              <div
                class="group bg-card rounded-[var(--radius)] p-7 shadow-sm border border-border hover:border-primary/30 hover:shadow-md transition-all duration-300 relative overflow-hidden"
              >
                <div
                  class="absolute top-0 left-0 w-1 h-full bg-purple-500 opacity-0 group-hover:opacity-100 transition-opacity"
                ></div>
                <h2
                  class="text-xl font-bold mb-6 flex items-center gap-3 text-foreground"
                >
                  <div class="p-2.5 bg-purple-100 rounded-xl text-purple-600">
                    <span class="text-xl">🧠</span>
                  </div>
                  2. Tương tác Bài test DISC
                </h2>
                <div class="grid grid-cols-2 gap-6">
                  <el-tooltip
                    content="Cộng điểm khi học sinh hoàn thành test"
                    placement="top"
                    effect="light"
                  >
                    <el-form-item prop="discWeight.per_test" class="mb-0">
                      <template #label
                        ><span class="font-semibold text-foreground"
                          >Điểm cộng/lượt</span
                        ></template
                      >
                      <el-input-number
                        v-model="localForm.discWeight.per_test"
                        :min="0"
                        :max="50"
                        class="w-full !rounded-xl"
                        controls-position="right"
                        size="large"
                      />
                    </el-form-item>
                  </el-tooltip>
                  <el-tooltip
                    content="Ngưỡng max tránh spam điểm"
                    placement="top"
                    effect="light"
                  >
                    <el-form-item prop="discWeight.max_score" class="mb-0">
                      <template #label
                        ><span class="font-semibold text-foreground"
                          >Điểm trần (Max)</span
                        ></template
                      >
                      <el-input-number
                        v-model="localForm.discWeight.max_score"
                        :min="0"
                        :max="100"
                        class="w-full !rounded-xl"
                        controls-position="right"
                        size="large"
                      />
                    </el-form-item>
                  </el-tooltip>
                </div>
              </div>

              <div
                class="group bg-card rounded-[var(--radius)] p-7 shadow-sm border border-border hover:border-primary/30 hover:shadow-md transition-all duration-300 relative overflow-hidden"
              >
                <div
                  class="absolute top-0 left-0 w-1 h-full bg-teal-500 opacity-0 group-hover:opacity-100 transition-opacity"
                ></div>
                <h2
                  class="text-xl font-bold mb-6 flex items-center gap-3 text-foreground"
                >
                  <div class="p-2.5 bg-teal-100 rounded-xl text-teal-600">
                    <span class="text-xl">📅</span>
                  </div>
                  3. Điểm Chuyên cần
                </h2>
                <div class="grid grid-cols-2 gap-6">
                  <el-form-item
                    prop="attendanceWeight.above_70_percent"
                    class="mb-0"
                  >
                    <template #label
                      ><span class="font-semibold text-foreground"
                        >Đi học ≥ 70%</span
                      ></template
                    >
                    <el-input-number
                      v-model="localForm.attendanceWeight.above_70_percent"
                      :min="0"
                      :max="50"
                      class="w-full !rounded-xl"
                      controls-position="right"
                      size="large"
                    />
                  </el-form-item>
                  <el-form-item
                    prop="attendanceWeight.below_70_percent"
                    class="mb-0"
                  >
                    <template #label
                      ><span class="font-semibold text-foreground"
                        >Đi học < 70%</span
                      ></template
                    >
                    <el-input-number
                      v-model="localForm.attendanceWeight.below_70_percent"
                      :min="0"
                      :max="50"
                      class="w-full !rounded-xl"
                      controls-position="right"
                      size="large"
                    />
                  </el-form-item>
                </div>
              </div>
            </div>

            <div
              class="lg:col-span-2 relative p-[2px] rounded-[calc(var(--radius)+4px)] bg-gradient-to-r from-primary/30 via-orange-400/30 to-red-500/30 shadow-lg"
            >
              <div class="bg-card rounded-[var(--radius)] p-8 h-full">
                <h2
                  class="text-2xl font-bold mb-8 flex items-center gap-3 text-foreground"
                >
                  <div class="p-3 bg-primary/10 rounded-2xl text-primary">
                    <span class="text-2xl">🎯</span>
                  </div>
                  4. Ngưỡng Phân Loại Lead Tự Động
                </h2>
                <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
                  <div
                    class="relative p-6 rounded-2xl border-2 border-red-100 bg-gradient-to-b from-red-50/50 to-transparent overflow-hidden group hover:border-red-300 transition-colors"
                  >
                    <div
                      class="absolute right-0 top-0 w-24 h-24 bg-red-500/5 rounded-bl-full pointer-events-none"
                    ></div>
                    <el-form-item prop="threshold.hot_min" class="mb-0">
                      <template #label>
                        <div
                          class="flex items-center gap-2 font-extrabold text-red-600 text-lg mb-1"
                        >
                          <span class="animate-pulse">🔥</span> Ngưỡng tối thiểu
                          (HOT Lead)
                        </div>
                      </template>
                      <el-input-number
                        v-model="localForm.threshold.hot_min"
                        :min="0"
                        :max="200"
                        class="w-full shadow-sm"
                        controls-position="right"
                        size="large"
                      />
                    </el-form-item>
                    <div
                      class="mt-4 flex items-center gap-2 text-sm text-red-700 bg-red-100/50 px-4 py-2.5 rounded-lg border border-red-100"
                    >
                      <span class="font-bold">Hành động:</span> ≥
                      {{ localForm.threshold.hot_min }} điểm -> Đẩy thẳng cho
                      Sale VIP.
                    </div>
                  </div>

                  <div
                    class="relative p-6 rounded-2xl border-2 border-orange-100 bg-gradient-to-b from-orange-50/50 to-transparent overflow-hidden group hover:border-orange-300 transition-colors"
                  >
                    <div
                      class="absolute right-0 top-0 w-24 h-24 bg-orange-500/5 rounded-bl-full pointer-events-none"
                    ></div>
                    <el-form-item prop="threshold.warm_min" class="mb-0">
                      <template #label>
                        <div
                          class="flex items-center gap-2 font-extrabold text-orange-500 text-lg mb-1"
                        >
                          ☀️ Ngưỡng trung bình (WARM Lead)
                        </div>
                      </template>
                      <el-input-number
                        v-model="localForm.threshold.warm_min"
                        :min="0"
                        :max="200"
                        class="w-full shadow-sm"
                        controls-position="right"
                        size="large"
                      />
                    </el-form-item>
                    <div
                      class="mt-4 flex items-center gap-2 text-sm text-orange-700 bg-orange-100/50 px-4 py-2.5 rounded-lg border border-orange-100"
                    >
                      <span class="font-bold">Hành động:</span> Từ
                      {{ localForm.threshold.warm_min }} ->
                      {{ localForm.threshold.hot_min - 1 }} điểm.
                    </div>
                  </div>
                </div>

                <div class="mt-6 flex justify-center">
                  <div
                    class="inline-flex items-center gap-2 px-6 py-2 rounded-full bg-slate-100 border border-slate-200 text-slate-500 text-sm font-medium"
                  >
                    ❄️ Hệ thống tự động xếp loại
                    <span class="font-bold text-slate-700">COLD Lead</span> nếu
                    điểm dưới {{ localForm.threshold.warm_min }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-form>
      </div>

      <div
        v-show="activeTab === 'tags'"
        class="animate-in fade-in slide-in-from-bottom-4 duration-500"
      >
        <TagManagementTab />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useCrmConfigStore } from "../stores/crm-config.store";
import { ElMessageBox, ElMessage } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import TagManagementTab from "./components/TagManagementTab.vue";

// State quản lý Tab
const activeTab = ref("scoring");

const store = useCrmConfigStore();
const ruleFormRef = ref<FormInstance>();

const localForm = ref({
  ratingWeight: { "5_star": 50, "4_star": 30, "3_star": 10 },
  discWeight: { per_test: 15, max_score: 30 },
  attendanceWeight: { above_70_percent: 20, below_70_percent: 0 },
  threshold: { hot_min: 80, warm_min: 50 },
});

const validateThresholds = (rule: any, value: any, callback: any) => {
  if (localForm.value.threshold.warm_min >= localForm.value.threshold.hot_min) {
    callback(new Error("Điểm WARM phải nhỏ hơn điểm HOT"));
  } else {
    callback();
  }
};

const rules: FormRules = {
  "threshold.hot_min": [
    { required: true, message: "Bắt buộc nhập", trigger: "blur" },
    { validator: validateThresholds, trigger: "change" },
  ],
  "threshold.warm_min": [
    { required: true, message: "Bắt buộc nhập", trigger: "blur" },
    { validator: validateThresholds, trigger: "change" },
  ],
};

onMounted(async () => {
  await store.fetchRules();
  if (store.rules) {
    localForm.value = JSON.parse(JSON.stringify(store.rules));
  }
});

const submitForm = async () => {
  if (!ruleFormRef.value) return;

  await ruleFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await ElMessageBox.confirm(
          "Việc thay đổi cấu hình sẽ lập tức áp dụng cho các Lead mới được tạo. Bạn có chắc chắn muốn lưu các thay đổi này không?",
          "⚠️ Cảnh báo cấu hình",
          {
            confirmButtonText: "Đồng ý Lưu",
            cancelButtonText: "Hủy bỏ",
            type: "warning",
            center: true,
          },
        );

        await store.updateRules(localForm.value);
      } catch (error) {
        ElMessage({
          type: "info",
          message: "Đã hủy thao tác lưu",
        });
      }
    } else {
      ElMessage.error("Vui lòng kiểm tra lại các trường bị lỗi đỏ!");
    }
  });
};
</script>

<style scoped>
/* Xóa bỏ thiết kế góc cạnh cũ của Element Plus, ép nó theo biến --radius của Tailwind */
:deep(.el-input-number .el-input__wrapper) {
  padding-top: 6px;
  padding-bottom: 6px;
  border-radius: var(--radius, 0.75rem);
  background-color: hsl(var(--muted) / 0.3);
  box-shadow: 0 0 0 1px hsl(var(--border)) inset;
  transition: all 0.25s ease;
}

:deep(.el-input-number .el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px hsl(var(--primary) / 0.5) inset;
  background-color: hsl(var(--card));
}

:deep(.el-input-number .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px hsl(var(--ring)) inset !important;
  background-color: hsl(var(--card));
}

/* Fix nút tăng giảm số bo góc chuẩn */
:deep(.el-input-number__increase),
:deep(.el-input-number__decrease) {
  background-color: transparent !important;
  border-color: hsl(var(--border)) !important;
}

/* Căn chỉnh Error Message đẹp hơn */
:deep(.el-form-item__error) {
  padding-top: 6px;
  font-weight: 500;
}
</style>

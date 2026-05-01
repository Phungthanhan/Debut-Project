<script setup lang="ts">
import { ref, onMounted, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import DiscClientService from "../services/disc.service";

const route = useRoute();
const router = useRouter();

const surveyId = Number(route.params.id);
const discAttemptId = Number(route.query.discAttemptId);

const survey = ref<{ title: string; questions: any[] } | null>(null);
const answers = ref<Record<string, any>>({});
const loading = ref(false);
const submitting = ref(false);

onMounted(async () => {
  if (!surveyId || !discAttemptId) return;

  loading.value = true;
  try {
    const res = await DiscClientService.getSurveyDetail(surveyId);
    if (res.code === 1000) {
      survey.value = res.result;

      // 1. Init Model cho các câu trả lời
      survey.value?.questions.forEach((q: any) => {
        if (q.type === "MULTIPLE_CHOICE") {
          answers.value[q.id.toString()] = []; // Mảng cho Checkbox
        } else {
          answers.value[q.id.toString()] = ""; // Chuỗi cho Text/Radio
        }
      });

      // 2. KHÔI PHỤC DỮ LIỆU NHÁP (Nếu người dùng F5 hoặc lỡ thoát)
      const draftKey = `survey_draft_${surveyId}_${discAttemptId}`;
      const savedDraft = localStorage.getItem(draftKey);
      if (savedDraft) {
        try {
          Object.assign(answers.value, JSON.parse(savedDraft));
        } catch (e) {
          console.error("Lỗi đọc dữ liệu nháp Survey", e);
        }
      }

      // 3. THEO DÕI THAY ĐỔI VÀ LƯU NHÁP
      watch(
        answers,
        (newVal) => {
          localStorage.setItem(draftKey, JSON.stringify(newVal));
        },
        { deep: true },
      );
    }
  } catch (e) {
    ElMessage.error("Lỗi tải form khảo sát");
  } finally {
    loading.value = false;
  }
});

const handleSubmit = async () => {
  // Check validation
  let isAllAnswered = true;
  for (const q of survey.value?.questions || []) {
    const ans = answers.value[q.id.toString()];
    if (!ans || (Array.isArray(ans) && ans.length === 0)) {
      isAllAnswered = false;
      break;
    }
  }

  if (!isAllAnswered) {
    ElMessage.warning(
      "Vui lòng trả lời tất cả các câu hỏi trước khi hoàn tất!",
    );
    return;
  }

  try {
    await ElMessageBox.confirm(
      'Bạn đã kiểm tra kỹ thông tin chưa? Nhấn "Hoàn tất" để gửi nhé!',
      "Xác nhận gửi",
      {
        confirmButtonText: "Hoàn tất",
        cancelButtonText: "Xem lại",
        type: "info",
      },
    );
  } catch (cancel) {
    return;
  }

  submitting.value = true;
  try {
    const res = await DiscClientService.submitSurvey(
      surveyId,
      discAttemptId,
      answers.value,
    );
    if (res.code === 1000) {
      // XÓA BẢN NHÁP KHI GỬI THÀNH CÔNG
      localStorage.removeItem(`survey_draft_${surveyId}_${discAttemptId}`);

      ElMessage.success("Tuyệt vời! Hệ thống đang xử lý dữ liệu của bạn...");
      router.push({ name: "DiscResult", params: { id: discAttemptId } });
    }
  } catch (e) {
    ElMessage.error("Gửi khảo sát thất bại");
  } finally {
    submitting.value = false;
  }
};
</script>

<template>
  <div class="bg-slate-50 min-h-screen py-10">
    <div class="container mx-auto max-w-3xl px-4">
      <div
        v-if="survey"
        class="bg-white p-8 rounded-2xl shadow-sm border border-slate-200"
      >
        <div class="text-center mb-8 border-b pb-6">
          <h1 class="text-3xl font-bold text-slate-800">{{ survey.title }}</h1>
          <p class="text-slate-500 mt-2">
            Vui lòng cung cấp thêm thông tin để AI đưa ra lời khuyên chính xác
            nhất cho bạn.
          </p>
        </div>

        <div class="space-y-8">
          <div v-for="(q, idx) in survey.questions" :key="q.id">
            <label class="font-bold text-slate-800 text-lg mb-3 block">
              {{ idx + 1 }}. {{ q.text }}
            </label>

            <div v-if="q.type === 'TEXT'">
              <el-input
                v-model="answers[q.id]"
                type="textarea"
                :rows="3"
                placeholder="Nhập câu trả lời của bạn..."
              />
            </div>

            <div
              v-else-if="q.type === 'SINGLE_CHOICE'"
              class="flex flex-col gap-3"
            >
              <el-radio-group
                v-model="answers[q.id]"
                class="flex flex-col items-start gap-2"
              >
                <el-radio
                  v-for="opt in q.options"
                  :key="opt"
                  :value="opt"
                  size="large"
                  border
                  class="!mr-0 w-full !rounded-lg"
                >
                  {{ opt }}
                </el-radio>
              </el-radio-group>
            </div>

            <div v-else-if="q.type === 'MULTIPLE_CHOICE'">
              <el-checkbox-group
                v-model="answers[q.id]"
                class="flex flex-col gap-2"
              >
                <el-checkbox
                  v-for="opt in q.options"
                  :key="opt"
                  :value="opt"
                  size="large"
                  border
                  class="!mr-0 w-full !rounded-lg"
                >
                  {{ opt }}
                </el-checkbox>
              </el-checkbox-group>
            </div>
          </div>
        </div>

        <div class="mt-10 pt-6 border-t border-slate-100 flex justify-end">
          <el-button
            type="primary"
            size="large"
            class="!px-10 !h-12 !font-bold"
            :loading="submitting"
            @click="handleSubmit"
          >
            Hoàn tất gửi dữ liệu
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

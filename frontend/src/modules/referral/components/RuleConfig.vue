<template>
  <div
    class="bg-white rounded-2xl shadow-sm border border-gray-200 h-[800px] flex flex-col"
  >
    <div
      v-if="!campaign"
      class="flex-1 flex flex-col items-center justify-center text-gray-400"
    >
      <Settings class="text-6xl mb-4 text-gray-200" />
      <h2 class="text-lg font-bold">Chưa chọn chiến dịch</h2>
      <p class="text-sm">
        Hãy chọn một chiến dịch bên trái để cấu hình quy tắc.
      </p>
    </div>

    <template v-else>
      <div class="p-6 border-b border-gray-100">
        <div class="flex justify-between items-start">
          <div>
            <h2 class="text-2xl font-bold text-blue-700">
              {{ campaign.name }}
            </h2>
            <p class="text-sm text-gray-500 mt-1">
              Cấu hình luật phát thưởng riêng biệt cho từng nhóm đối tượng.
            </p>
          </div>
          <BaseButton
            variant="primary"
            @click="openModal(null)"
            class="shadow-md font-bold"
            >+ Thêm Quy Tắc</BaseButton
          >
        </div>
      </div>

      <div class="flex-1 p-6 overflow-y-auto bg-gray-50/30" v-loading="loading">
        <el-tabs v-model="activeTab" class="custom-tabs">
          <el-tab-pane label="Dành cho Học Viên" name="student">
            <div
              v-if="studentRules.length === 0"
              class="text-center py-10 border-2 border-dashed rounded-xl bg-white text-gray-500"
            >
              <p class="font-medium text-gray-600 mb-1">
                Chưa có quy tắc nào cho Học viên.
              </p>
              <BaseButton
                size="sm"
                variant="outline"
                class="mt-4"
                @click="openModal(null, 'STUDENT')"
                >Thêm Quy Tắc Học Viên</BaseButton
              >
            </div>
            <div class="grid gap-4 mt-4">
              <RuleCard
                v-for="rule in studentRules"
                :key="rule.id"
                :rule="rule"
                @edit="openModal(rule)"
                @delete="handleDelete"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane label="Dành cho Giảng Viên" name="instructor">
            <div
              v-if="instructorRules.length === 0"
              class="text-center py-10 border-2 border-dashed rounded-xl bg-white text-gray-500"
            >
              <p class="font-medium text-gray-600">
                Chưa có quy tắc nào cho Giảng viên.
              </p>
              <BaseButton
                size="sm"
                variant="outline"
                class="mt-4"
                @click="openModal(null, 'INSTRUCTOR')"
                >Thêm Quy Tắc Giảng Viên</BaseButton
              >
            </div>
            <div class="grid gap-4 mt-4">
              <RuleCard
                v-for="rule in instructorRules"
                :key="rule.id"
                :rule="rule"
                @edit="openModal(rule)"
                @delete="handleDelete"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane label="Áp dụng Chung" name="all">
            <div class="grid gap-4 mt-4">
              <RuleCard
                v-for="rule in generalRules"
                :key="rule.id"
                :rule="rule"
                @edit="openModal(rule)"
                @delete="handleDelete"
              />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </template>

    <el-dialog
      v-model="showModal"
      title="Cấu hình Quy Tắc Thưởng"
      width="580px"
    >
      <div
        class="bg-blue-50 border border-blue-100 p-3 rounded-lg mb-4 text-xs text-blue-800 flex gap-2"
      >
        <Info class="w-4 h-4 text-blue-500 shrink-0" />
        <p v-if="uiState.targetRole === 'STUDENT'">
          Đang cấu hình thưởng cho <strong>Học viên</strong>. Khuyên dùng:
          <strong>CASH</strong>.
        </p>
        <p v-else-if="uiState.targetRole === 'INSTRUCTOR'">
          Đang cấu hình thưởng cho <strong>Giảng viên</strong>. Khuyên dùng:
          <strong>POINTS</strong>.
        </p>
        <p v-else>Cấu hình thưởng chung cho mọi đối tượng.</p>
      </div>

      <div class="space-y-4">
        <div class="grid grid-cols-2 gap-4">
          <div>
            <label class="block text-[13px] font-bold text-gray-700 mb-1.5"
              >Đối tượng Áp dụng</label
            >
            <BaseSelect v-model="uiState.targetRole" @change="handleRoleChange">
              <option value="STUDENT">Chỉ Học Viên</option>
              <option value="INSTRUCTOR">Chỉ Giảng Viên</option>
              <option value="ALL">Áp dụng Chung</option>
            </BaseSelect>
          </div>

          <div>
            <label class="block text-[13px] font-bold text-gray-700 mb-1.5"
              >Ai nhận thưởng?</label
            >
            <BaseSelect v-model="form.beneficiaryType">
              <option value="REFERRER">Người giới thiệu (REFERRER)</option>
              <option value="REFEREE">Khách mới (REFEREE)</option>
            </BaseSelect>
          </div>
        </div>

        <div class="bg-gray-50 border border-gray-200 p-5 rounded-xl">
          <h4 class="font-bold text-gray-800 text-sm mb-4">
            Cấu hình Giá trị thưởng
          </h4>
          <div class="grid grid-cols-2 gap-4 mb-4">
            <div>
              <label class="block text-[12px] font-bold text-gray-500 mb-1"
                >Loại phần thưởng</label
              >
              <BaseSelect v-model="form.rewardType">
                <option value="CASH">Tiền mặt (CASH)</option>
                <option value="REPUTATION_SCORE">Điểm Uy Tín</option>
                <option value="VOUCHER">Voucher</option>
              </BaseSelect>
            </div>
            <div>
              <label class="block text-[12px] font-bold text-gray-500 mb-1"
                >Cách tính toán</label
              >
              <BaseSelect v-model="uiState.calcMethod">
                <option value="FIXED">Cố định (Fixed)</option>
                <option value="PERCENTAGE">Phần trăm (%)</option>
              </BaseSelect>
            </div>
          </div>

          <div>
            <label class="block text-[12px] font-bold text-gray-500 mb-1">Giá trị</label>
            <el-input-number
              v-model="form.rewardValue"
              :min="0"
              :step="uiState.calcMethod === 'PERCENTAGE' ? 1 : 10000"
              :max="uiState.calcMethod === 'PERCENTAGE' ? 100 : 999999999"
              class="!w-full"
              placeholder="0"
              controls-position="right"
            />
          </div>
        </div>

        <div class="flex items-center gap-3">
          <el-switch v-model="form.isActive" />
          <span class="text-[13px] font-semibold text-gray-600"
            >Kích hoạt quy tắc này</span
          >
        </div>
      </div>

      <template #footer>
        <div class="flex justify-end gap-3 mt-4">
          <BaseButton variant="outline" @click="showModal = false"
            >Hủy</BaseButton
          >
          <BaseButton variant="primary" @click="save" :loading="isSubmitting"
            >Lưu Cấu Hình</BaseButton
          >
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, computed } from "vue";
import request from "@/modules/auth/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";
import { Settings, Info } from "lucide-vue-next";
import RuleCard from "./RuleCard.vue";

// Base Components
import BaseCard from "@/shared/components/base/BaseCard.vue";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseSelect from "@/shared/components/base/BaseSelect.vue";
import BaseInput from "@/shared/components/base/BaseInput.vue";

const props = defineProps<{ campaign: any }>();
const rules = ref<any[]>([]);
const loading = ref(false);
const activeTab = ref("student");
const showModal = ref(false);
const isSubmitting = ref(false);

const form = reactive({
  id: null as any,
  campaignId: 0,
  beneficiaryType: "REFERRER",
  rewardType: "CASH",
  rewardValue: 0,
  isActive: true,
});
const uiState = reactive({ targetRole: "STUDENT", calcMethod: "FIXED" });

const getRoleFromJson = (jsonStr: string) => {
  try {
    return JSON.parse(jsonStr || "{}").owner_role || "ALL";
  } catch (e) {
    return "ALL";
  }
};

const studentRules = computed(() =>
  rules.value.filter((r) => getRoleFromJson(r.conditionJson) === "STUDENT"),
);
const instructorRules = computed(() =>
  rules.value.filter((r) => getRoleFromJson(r.conditionJson) === "INSTRUCTOR"),
);
const generalRules = computed(() =>
  rules.value.filter((r) => getRoleFromJson(r.conditionJson) === "ALL"),
);

watch(
  () => props.campaign,
  async (newCamp) => {
    if (newCamp) await fetchRules(newCamp.id);
    else rules.value = [];
  },
  { immediate: true },
);

const fetchRules = async (campId: number) => {
  loading.value = true;
  try {
    const res: any = await request.get(
      `/super-admin/referral-reward-rules?campaignId=${campId}`,
    );
    let payload = res.data?.data || res.data?.result || res.data || res;
    rules.value = Array.isArray(payload?.content)
      ? payload.content
      : Array.isArray(payload)
        ? payload
        : [];
  } finally {
    loading.value = false;
  }
};

const handleRoleChange = () => {
  if (uiState.targetRole === "STUDENT") form.rewardType = "CASH";
  if (uiState.targetRole === "INSTRUCTOR") form.rewardType = "REPUTATION_SCORE";
};

const openModal = (rule: any, defaultRole?: string) => {
  if (rule) {
    Object.assign(form, rule);
    if (form.beneficiaryType)
      form.beneficiaryType = form.beneficiaryType.toUpperCase();
    try {
      const p = JSON.parse(rule.conditionJson || "{}");
      uiState.targetRole = p.owner_role || "ALL";
      uiState.calcMethod = p.calc_method || "FIXED";
    } catch (e) {}
  } else {
    Object.assign(form, {
      id: null,
      campaignId: props.campaign.id,
      beneficiaryType: "REFERRER",
      rewardType: "CASH",
      rewardValue: 0,
      isActive: true,
    });
    uiState.targetRole =
      defaultRole ||
      (activeTab.value === "student"
        ? "STUDENT"
        : activeTab.value === "instructor"
          ? "INSTRUCTOR"
          : "ALL");
    uiState.calcMethod = "FIXED";
    handleRoleChange();
  }
  showModal.value = true;
};

const save = async () => {
  // FIX 3: BỔ SUNG VALIDATE CHỐNG NHẬP BẬY
  if (form.rewardValue === null || form.rewardValue === undefined) {
    return ElMessage.warning("Vui lòng nhập giá trị thưởng!");
  }
  if (form.rewardValue < 0) {
    return ElMessage.warning("Giá trị thưởng không được là số âm!");
  }
  if (uiState.calcMethod === 'PERCENTAGE' && form.rewardValue > 100) {
    return ElMessage.warning("Phần trăm thưởng không được vượt quá 100%!");
  }

  isSubmitting.value = true;
  const payload = {
    ...form,
    rewardValue: Number(form.rewardValue),
    beneficiaryType: form.beneficiaryType.toUpperCase(),
    conditionJson: JSON.stringify({
      owner_role: uiState.targetRole,
      calc_method: uiState.calcMethod,
    }),
  };

  try {
    if (form.id)
      await request.patch(
        `/super-admin/referral-reward-rules/${form.id}`,
        payload,
      );
    else await request.post("/super-admin/referral-reward-rules", payload);
    showModal.value = false;
    ElMessage.success("Lưu thành công");
    await fetchRules(props.campaign.id);
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Lỗi lưu dữ liệu");
  } finally {
    isSubmitting.value = false;
  }
};

const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm("Xác nhận xóa?", "Cảnh báo", {
      type: "warning",
    });
    await request.delete(`/super-admin/referral-reward-rules/${id}`);
    ElMessage.success("Đã xóa");
    fetchRules(props.campaign.id);
  } catch (e) {}
};
</script>

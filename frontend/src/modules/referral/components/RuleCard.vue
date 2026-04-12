<template>
  <div
    class="bg-white border rounded-xl p-5 shadow-sm relative transition-all hover:shadow-md group"
    :class="rule.isActive ? 'border-slate-200' : 'border-red-100 opacity-75'"
  >
    <div
      class="absolute top-4 right-4 flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity"
    >
      <BaseButton
        variant="ghost"
        size="sm"
        class="p-1 text-slate-400 hover:text-blue-600"
        @click="$emit('edit', rule)"
      >
        Sửa
      </BaseButton>
      <BaseButton
        variant="ghost"
        size="sm"
        class="p-1 text-slate-400 hover:text-red-600"
        @click="$emit('delete', rule.id)"
      >
        Xóa
      </BaseButton>
    </div>

    <div class="flex gap-2 mb-3">
      <BaseBadge
        :variant="rule.isActive ? 'success' : 'destructive'"
        class="text-[10px]"
      >
        {{ rule.isActive ? "ĐANG BẬT" : "ĐÃ TẮT" }}
      </BaseBadge>
      <BaseBadge
        :variant="rule.beneficiaryType === 'REFERRER' ? 'primary' : 'warning'"
        class="text-[10px]"
      >
        Đối tượng nhận:
        {{
          rule.beneficiaryType === "REFERRER"
            ? "Người Giới Thiệu"
            : "Khách Hàng Mới"
        }}
      </BaseBadge>
    </div>

    <div class="flex flex-col sm:flex-row gap-4 mt-4">
      <div class="flex-1 bg-slate-50 p-3 rounded-lg border border-slate-100">
        <p class="text-[10px] uppercase font-bold text-slate-400 mb-1">
          Điều kiện áp dụng
        </p>
        <p class="text-sm font-semibold text-slate-700">
          {{ getConditionText() }}
        </p>
      </div>

      <div class="flex-1 bg-blue-50/50 p-3 rounded-lg border border-blue-100">
        <p class="text-[10px] uppercase font-bold text-blue-400 mb-1">
          Mức thưởng
        </p>
        <p class="text-lg font-bold" :class="getRewardColor()">
          {{ formatRewardVal() }}
        </p>
        <p
          class="text-[11px] font-medium text-slate-500 mt-0.5 flex items-center gap-1"
        >
          {{ getRewardTypeName() }}
        </p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { formatCurrency } from "@/shared/utils/format";
import BaseBadge from "@/shared/components/base/BaseBadge.vue";
import BaseButton from "@/shared/components/base/BaseButton.vue";

const props = defineProps<{ rule: any }>();
const emit = defineEmits(["edit", "delete"]);

const parseJson = () => {
  try {
    return JSON.parse(props.rule.conditionJson || "{}");
  } catch (e) {
    return {};
  }
};

const getConditionText = () => {
  const parsed = parseJson();
  const roleMap: Record<string, string> = {
    STUDENT: "Học viên",
    INSTRUCTOR: "Giảng viên",
    ALL: "Tất cả mọi người",
  };
  const roleText = roleMap[parsed.owner_role] || "Không xác định";
  return `Áp dụng cho Link/Mã của: ${roleText}`;
};

const formatRewardVal = () => {
  const method = parseJson().calc_method || "FIXED";
  if (method === "PERCENTAGE") return `${props.rule.rewardValue}% / Đơn hàng`;

  if (props.rule.rewardType === "CASH")
    return formatCurrency(props.rule.rewardValue);

  return `+${props.rule.rewardValue} Điểm`;
};

const getRewardTypeName = () => {
  const map: Record<string, string> = {
    CASH: "Tiền mặt (CASH)",
    REPUTATION_SCORE: "Điểm Uy Tín (POINTS)",
    VOUCHER: "Mã Giảm Giá",
  };
  return map[props.rule.rewardType] || props.rule.rewardType;
};

const getRewardColor = () => {
  const map: Record<string, string> = {
    CASH: "text-emerald-600",
    REPUTATION_SCORE: "text-amber-500",
    VOUCHER: "text-purple-600",
  };
  return map[props.rule.rewardType] || "text-blue-600";
};
</script>

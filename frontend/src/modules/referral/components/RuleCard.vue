<template>
  <div class="bg-white border rounded-xl p-5 shadow-sm relative transition-all hover:shadow-md group" :class="rule.isActive ? 'border-gray-200' : 'border-red-100 opacity-75'">
    <div class="absolute top-4 right-4 flex gap-2 opacity-0 group-hover:opacity-100 transition-opacity">
      <el-button size="small" circle icon="Edit" @click="$emit('edit', rule)" />
      <el-button size="small" circle icon="Delete" type="danger" plain @click="$emit('delete', rule.id)" />
    </div>

    <div class="flex gap-2 mb-3">
      <el-tag size="small" :type="rule.isActive ? 'success' : 'danger'" effect="dark">{{ rule.isActive ? 'ĐANG BẬT' : 'ĐÃ TẮT' }}</el-tag>
      <el-tag size="small" :type="rule.beneficiaryType === 'REFERRER' ? 'primary' : 'warning'" effect="plain">
        Đối tượng nhận: {{ rule.beneficiaryType === 'REFERRER' ? 'Người Giới Thiệu' : 'Khách Hàng Mới' }}
      </el-tag>
    </div>

    <div class="flex flex-col sm:flex-row gap-4 mt-4">
      <div class="flex-1 bg-gray-50 p-3 rounded-lg border border-gray-100">
        <p class="text-[10px] uppercase font-bold text-gray-400 mb-1">Cơ chế Thưởng</p>
        <p class="text-xl font-black" :class="getRewardColor()">
          {{ formatReward() }}
        </p>
      </div>
      <div class="flex-1 bg-gray-50 p-3 rounded-lg border border-gray-100">
        <p class="text-[10px] uppercase font-bold text-gray-400 mb-1">Loại phần thưởng</p>
        <p class="text-sm font-bold text-gray-700 flex items-center gap-2">
           <el-icon :class="getRewardColor()"><component :is="getRewardIcon()" /></el-icon>
           {{ getRewardTypeName() }}
        </p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Money, Medal, Ticket } from '@element-plus/icons-vue';

const props = defineProps<{ rule: any }>();
const emit = defineEmits(['edit', 'delete']);

// Helpers UI
const parseJson = () => {
  try { return JSON.parse(props.rule.conditionJson || '{}'); } 
  catch(e) { return {}; }
};

const formatReward = () => {
  const method = parseJson().calc_method || 'FIXED';
  if (method === 'PERCENTAGE') return `${props.rule.rewardValue}% / Đơn hàng`;
  
  if (props.rule.rewardType === 'CASH') 
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(props.rule.rewardValue);
  
  return `+${props.rule.rewardValue} Điểm`;
};

const getRewardTypeName = () => {
  const map: Record<string, string> = { 'CASH': 'Tiền mặt (CASH)', 'REPUTATION_SCORE': 'Điểm Uy Tín (POINTS)', 'VOUCHER': 'Mã Giảm Giá' };
  return map[props.rule.rewardType] || props.rule.rewardType;
};

const getRewardColor = () => {
  const map: Record<string, string> = { 'CASH': 'text-green-600', 'REPUTATION_SCORE': 'text-indigo-600', 'VOUCHER': 'text-orange-500' };
  return map[props.rule.rewardType] || 'text-gray-800';
};

const getRewardIcon = () => {
  const map: Record<string, any> = { 'CASH': Money, 'REPUTATION_SCORE': Medal, 'VOUCHER': Ticket };
  return map[props.rule.rewardType] || Money;
};
</script>
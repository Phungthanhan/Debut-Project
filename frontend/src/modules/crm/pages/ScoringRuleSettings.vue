<template>
  <div class="p-6 max-w-5xl mx-auto">
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue';
import { useCrmConfigStore } from '../stores/crm-config.store';
import type { FormInstance, FormRules } from 'element-plus';

const store = useCrmConfigStore();
const ruleFormRef = ref<FormInstance>();

// Copy state từ store ra form local để edit (Tránh mutate trực tiếp store khi chưa bấm Lưu)
const localForm = ref({
  ratingWeight: { '5_star': 50, '4_star': 30, '3_star': 10 },
  discWeight: { per_test: 15, max_score: 30 },
  attendanceWeight: { '100_percent': 20, above_80_percent: 10 },
  threshold: { hot_min: 80, warm_min: 50 }
});

// Custom Validator xử lý Edge Case (Mục 2 bên dưới)
const validateThresholds = (rule: any, value: any, callback: any) => {
  if (localForm.value.threshold.warm_min >= localForm.value.threshold.hot_min) {
    callback(new Error('Điểm WARM phải nhỏ hơn điểm HOT'));
  } else {
    callback();
  }
};

const rules: FormRules = {
  'threshold.hot_min': [
    { required: true, message: 'Bắt buộc nhập', trigger: 'blur' },
    { validator: validateThresholds, trigger: 'blur' }
  ]
};

onMounted(async () => {
  await store.fetchRules();
  if (store.rules) {
    localForm.value = JSON.parse(JSON.stringify(store.rules)); // Deep copy
  }
});

const submitForm = async () => {
  if (!ruleFormRef.value) return;
  await ruleFormRef.value.validate(async (valid) => {
    if (valid) {
      await store.updateRules(localForm.value);
    }
  });
};
</script>
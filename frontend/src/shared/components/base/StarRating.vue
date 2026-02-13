<template>
  <div class="star-rating-container" :class="{ 'interactive': !readonly, 'disabled': disabled }"
    :title="displayValue + '/' + max" @mouseleave="onMouseLeave">
    <div class="stars-wrapper" :style="{ width: (max * size) + (max * gap) + 'px', height: size + 'px' }">
      <div v-for="n in max" :key="n" class="star-item" :style="{
        width: size + 'px',
        height: size + 'px',
        left: ((n - 1) * (size + gap)) + 'px'
      }" @mousemove="onMouseMove($event, n)" @click="onClick">
        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 576 512" :width="size" :height="size">
          <defs>
            <linearGradient :id="`grad-${uid}-${n}`" x1="0" x2="1">
              <stop offset="0%" :stop-color="getColor(n)" />
              <stop :offset="getFillPercent(n) + '%'" :stop-color="getColor(n)" />
              <stop :offset="getFillPercent(n) + '%'" stop-color="#e5e7eb" />
              <stop offset="100%" stop-color="#e5e7eb" />
            </linearGradient>
          </defs>

          <path :fill="`url(#grad-${uid}-${n})`"
            d="M316.9 18C311.6 7 300.4 0 288.1 0s-23.4 7-28.8 18L195 150.3 51.4 171.5c-12 1.8-22 10.2-25.7 21.7s-.7 24.2 7.9 32.7L137.8 329 113.2 474.7c-2 12 3 24.2 12.9 31.3s23 8 33.8 2.3l128.3-68.5 128.3 68.5c10.8 5.7 23.9 4.9 33.8-2.3s14.9-19.3 12.9-31.3L438.5 329 542.7 225.9c8.6-8.5 11.7-21.2 7.9-32.7s-13.7-19.9-25.7-21.7L381.2 150.3 316.9 18z" />
        </svg>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, getCurrentInstance } from 'vue';

const props = defineProps({
  modelValue: { type: Number, default: 0 },
  max: { type: Number, default: 5 },
  size: { type: Number, default: 30 },
  readonly: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false },
  step: { type: Number, default: 1 }, // Để 0.5 nếu muốn chọn lẻ, để 1 nếu muốn chọn chẵn như CSS cũ
  gap: { type: Number, default: 4 } // Khoảng cách giữa các sao
});

const emit = defineEmits(['update:modelValue']);
const uid = getCurrentInstance()?.uid; // ID duy nhất cho gradient

// State lưu giá trị khi hover
const hoverValue = ref < number | null > (null);

// Giá trị hiển thị thực tế
const displayValue = computed(() => {
  return hoverValue.value !== null ? hoverValue.value : props.modelValue;
});

// Logic màu sắc giống CSS mẫu
const getColor = (index: number) => {
  // Chỉ tô màu nếu sao nằm trong vùng active (nhỏ hơn hoặc bằng giá trị hiển thị)
  // Nếu displayValue = 3.5, thì sao 1,2,3,4 đều cần lấy màu để fill (sao 4 fill 1 nửa)

  // Logic CSS cũ: Màu dựa trên mức độ đánh giá tổng thể
  const v = Math.ceil(displayValue.value);

  if (v <= 1) return '#ef4444'; // Đỏ (Bad)
  if (v <= 2) return '#e06c2b'; // Cam (Okay)
  if (v <= 3) return '#eab308'; // Vàng (Good)
  if (v <= 4) return '#19c37d'; // Lục (Great)
  return '#ab68ff';             // Tím (Excellent)
};

// Tính % fill của từng ngôi sao (để hỗ trợ 3.5 sao)
const getFillPercent = (index: number) => {
  const val = displayValue.value;
  if (index <= val) return 100; // Đầy
  if (index - 1 < val && index > val) return (val - (index - 1)) * 100; // Cắt lẻ
  return 0; // Rỗng
};

// --- Xử lý chuột ---
const onMouseMove = (event: MouseEvent, index: number) => {
  if (props.readonly || props.disabled) return;

  const target = event.currentTarget as HTMLElement;
  const rect = target.getBoundingClientRect();
  const offsetX = event.clientX - rect.left;
  const width = rect.width;

  let newVal = index;
  // Logic chọn nửa sao
  if (props.step < 1) {
    if (offsetX < width / 2) newVal = index - 0.5;
  }
  hoverValue.value = newVal;
};

const onMouseLeave = () => {
  if (props.readonly || props.disabled) return;
  hoverValue.value = null;
};

const onClick = () => {
  if (props.readonly || props.disabled) return;
  if (hoverValue.value !== null) {
    emit('update:modelValue', hoverValue.value);
  }
};
</script>

<style scoped>
.star-rating-container {
  display: inline-block;
  line-height: 0;
  user-select: none;
}

.stars-wrapper {
  position: relative;
  display: flex;
}

.star-item {
  position: absolute;
  /* Để fix cứng vị trí, tránh layout shift */
  top: 0;
  transition: transform 0.2s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  /* Hiệu ứng nảy */
}

/* Hiệu ứng phóng to khi hover (chỉ khi active) */
.interactive .star-item:hover {
  transform: scale(1.2);
  z-index: 10;
}

.disabled {
  opacity: 0.6;
  filter: grayscale(100%);
  cursor: not-allowed;
}

.interactive {
  cursor: pointer;
}
</style>
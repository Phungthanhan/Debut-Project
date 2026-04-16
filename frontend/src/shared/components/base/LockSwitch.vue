<script setup lang="ts">
import { computed } from 'vue';

const props = defineProps<{
    modelValue: boolean; // true = Active (Mở khóa), false = Archived (Đóng khóa)
    id?: string | number; // ID để label for hoạt động đúng nếu có nhiều dòng
}>();

const emit = defineEmits(['update:modelValue', 'change']);

// Tạo ID duy nhất cho mỗi dòng
const uniqueId = computed(() => `inpLock_${props.id || Math.random().toString(36).substr(2, 9)}`);

const handleChange = (e: Event) => {
    const isChecked = (e.target as HTMLInputElement).checked;
    emit('update:modelValue', isChecked);
    emit('change', isChecked);
};
</script>

<template>
    <div class="lock-switch-container">
        <input :id="uniqueId" type="checkbox" class="inpLock" :checked="modelValue" @change="handleChange">
        <label class="btn-lock" :for="uniqueId" title="Click để thay đổi trạng thái">
            <svg width="18" height="20" viewBox="0 0 36 40">
                <path class="lockb"
                    d="M27 27C27 34.1797 21.1797 40 14 40C6.8203 40 1 34.1797 1 27C1 19.8203 6.8203 14 14 14C21.1797 14 27 19.8203 27 27ZM15.6298 26.5191C16.4544 25.9845 17 25.056 17 24C17 22.3431 15.6569 21 14 21C12.3431 21 11 22.3431 11 24C11 25.056 11.5456 25.9845 12.3702 26.5191L11 32H17L15.6298 26.5191Z">
                </path>
                <path class="lock" d="M6 21V10C6 5.58172 9.58172 2 14 2V2C18.4183 2 22 5.58172 22 10V21"></path>
                <path class="bling" d="M29 20L31 22"></path>
                <path class="bling" d="M31.5 15H34.5"></path>
                <path class="bling" d="M29 10L31 8"></path>
            </svg>
        </label>
    </div>
</template>

<style scoped>
/* Container để căn chỉnh */
.lock-switch-container {
    display: flex;
    align-items: center;
    justify-content: center;
}

/* CSS Gốc của bạn (Đã chỉnh scale kích thước nhỏ lại cho phù hợp table) */
.btn-lock {
    position: relative;
    /* Sửa từ absolute để nằm gọn trong cell table */
    display: inline-block;
    background: #ff5b5b;
    /* Màu đỏ (Archived/Locked) */
    width: 32px;
    /* Giảm kích thước xuống 1 nửa (Gốc 64px) */
    height: 32px;
    /* Giảm kích thước xuống 1 nửa */
    box-sizing: border-box;
    padding: 6px 0 0 9px;
    /* Chỉnh padding tương ứng */
    border-radius: 50%;
    cursor: pointer;
    -webkit-tap-highlight-color: transparent;
    transition: background 0.3s;
}

.btn-lock svg {
    fill: none;
    transform: translate3d(0, 0, 0);
}

.btn-lock svg .bling {
    stroke: #fff;
    stroke-width: 2.5;
    stroke-linecap: round;
    stroke-dasharray: 3;
    stroke-dashoffset: 15;
    transition: all 0.3s ease;
}

.btn-lock svg .lock {
    stroke: #fff;
    stroke-width: 4;
    stroke-linejoin: round;
    stroke-linecap: round;
    stroke-dasharray: 36;
    transition: all 0.4s ease;
}

.btn-lock svg .lockb {
    fill: #fff;
    fill-rule: evenodd;
    clip-rule: evenodd;
    transform: rotate(8deg);
    transform-origin: 14px 20px;
    transition: all 0.2s ease;
}

.inpLock {
    display: none;
}

/* Checked state (Active/Unlocked) */
.inpLock:checked+label {
    background: #20cca5;
    /* Màu xanh (Active) */
}

.inpLock:checked+label svg {
    opacity: 1;
}

.inpLock:checked+label svg .bling {
    animation: bling6132 0.3s linear forwards;
    animation-delay: 0.2s;
}

.inpLock:checked+label svg .lock {
    stroke-dasharray: 48;
    animation: locked 0.3s linear forwards;
}

.inpLock:checked+label svg .lockb {
    transform: rotate(0);
    transform-origin: 14px 22px;
}

@keyframes bling6132 {
    50% {
        stroke-dasharray: 3;
        stroke-dashoffset: 12;
    }

    100% {
        stroke-dasharray: 3;
        stroke-dashoffset: 9;
    }
}

@keyframes locked {
    50% {
        transform: translateY(1px);
    }
}
</style>
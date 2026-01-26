<script setup lang="ts">
import { computed } from 'vue';

// Định nghĩa Props
const props = defineProps({
    // Trạng thái loading: true = hiện xương, false = hiện nội dung thật
    loading: {
        type: Boolean,
        default: false
    },
    // Số lượng dòng skeleton muốn hiển thị (VD: 5 dòng trong bảng)
    rows: {
        type: Number,
        default: 3
    },
    // Kiểu hiển thị: 'list' (avatar + text) hoặc 'text' (chỉ text)
    variant: {
        type: String as () => 'list' | 'text' | 'card',
        default: 'list'
    }
});
</script>

<template>
    <el-skeleton :loading="loading" animated>

        <template #template>

            <div v-if="variant === 'list'">
                <div v-for="i in rows" :key="i" class="flex items-center gap-4 mb-4 p-2">
                    <el-skeleton-item variant="circle" style="width: 40px; height: 40px; flex-shrink: 0" />

                    <div class="flex-1 flex flex-col gap-2">
                        <el-skeleton-item variant="text" style="width: 30%" />
                        <el-skeleton-item variant="text" style="width: 80%" />
                    </div>
                </div>
            </div>

            <div v-else-if="variant === 'text'" class="space-y-4">
                <div v-for="i in rows" :key="i">
                    <el-skeleton-item variant="p" style="width: 100%" class="mb-2" />
                    <el-skeleton-item variant="text" style="width: 60%" />
                </div>
            </div>

            <div v-else-if="variant === 'card'" class="grid grid-cols-1 md:grid-cols-3 gap-6">
                <div v-for="i in rows" :key="i" class="border rounded-lg p-4">
                    <el-skeleton-item variant="image" style="width: 100%; height: 160px; margin-bottom: 16px" />
                    <el-skeleton-item variant="h3" style="width: 50%; margin-bottom: 8px" />
                    <el-skeleton-item variant="text" style="width: 100%" />
                </div>
            </div>

        </template>

        <template #default>
            <slot />
        </template>

    </el-skeleton>
</template>

<style scoped>
/* Không cần style nhiều vì dùng class của Tailwind và Element Plus */
</style>
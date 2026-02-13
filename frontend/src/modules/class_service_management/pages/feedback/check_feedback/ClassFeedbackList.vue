<script setup lang="ts">
import { ref, onMounted, h } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElDialog } from 'element-plus';

import BaseButton from "@/shared/components/base/BaseButton.vue";
import DataTable from "@/shared/components/base/BaseTable.vue";
import type { FeedbackDetail } from "../../../services/feedback-result.service";

import { useFeedbackResultStore } from "@/modules/class_service_management/stores/feedbackResult.store";
import { storeToRefs } from "pinia";

const route = useRoute();
const router = useRouter();
const classId = Number(route.params.id);

const store = useFeedbackResultStore();
const { results: feedbacks, loading } = storeToRefs(store);

const showDetail = ref(false);
const selectedFeedback = ref<FeedbackDetail | null>(null);

const loadData = () => {
    if (route.name === 'admin-instructor-feedbacks') {
        store.fetchByInstructor(classId);
    } else {
        store.fetchByClass(classId);
    }
};

const viewDetail = (id: number) => {
    router.push({
        name: 'admin-feedback-result-detail',
        params: { id: id }
    });
};

// Table Columns 
const columns = [
    {
        key: 'studentName',
        label: 'Học viên',
        render: (val: string) => h('span', { class: 'font-medium text-gray-900' }, val)
    },
    {
        key: 'formName',
        label: 'Form đánh giá'
    },
    {
        key: 'submittedAt',
        label: 'Thời gian nộp',
        render: (val: string) => h('span', new Date(val).toLocaleString('vi-VN'))
    },
    {
        key: 'actions',
        label: '',
        render: (_: any, row: any) => h(BaseButton, {
            size: 'sm', variant: 'outline', onClick: () => viewDetail(row.id)
        }, () => 'Xem chi tiết')
    }
];

onMounted(loadData);
</script>

<template>
    <div class="p-6 space-y-6">
        <div class="flex items-center gap-4">
            <BaseButton variant="outline" size="icon" @click="router.back()">←</BaseButton>
            <div>
                <h1 class="text-2xl font-bold text-gray-900">Kết quả Feedback</h1>
                <p class="text-sm text-gray-500">Danh sách phản hồi</p>
            </div>
        </div>

        <div class="bg-white p-4 rounded-lg shadow-sm border border-gray-200">
            <DataTable :data="feedbacks" :columns="columns" :loading="loading" />
        </div>

        <ElDialog v-model="showDetail" title="Chi tiết bài đánh giá" width="600px">
            <div v-if="selectedFeedback" class="space-y-6 py-2">
                <div class="bg-gray-50 p-4 rounded-md border">
                    <h3 class="font-bold text-gray-900 mb-2">Thông tin chung</h3>
                    <div class="grid grid-cols-2 gap-2 text-sm">
                        <p><span class="text-gray-500">Học viên:</span> {{ selectedFeedback.studentName }}</p>
                        <p><span class="text-gray-500">Lớp:</span> {{ selectedFeedback.className }}</p>
                        <p><span class="text-gray-500">Thời gian:</span> {{ new
                            Date(selectedFeedback.submittedAt).toLocaleString('vi-VN') }}</p>
                    </div>
                </div>

                <div>
                    <h3 class="font-bold text-gray-900 mb-3 border-b pb-2">Nội dung trả lời</h3>
                    <div class="space-y-4">
                        <div v-for="(ans, idx) in selectedFeedback.answers" :key="idx"
                            class="border-b border-gray-100 last:border-0 pb-3 last:pb-0">
                            <p class="text-sm font-bold text-gray-800 mb-1">Q{{ idx + 1 }}: {{ ans.questionContent }}
                            </p>
                            <p class="text-sm text-gray-600 bg-blue-50 p-2 rounded border border-blue-100">
                                {{ ans.answerValue || '(Không trả lời)' }}
                            </p>
                        </div>
                    </div>
                </div>
            </div>
        </ElDialog>
    </div>
</template>
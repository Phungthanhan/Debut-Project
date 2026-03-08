<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { CheckCircle, XCircle, Headset } from 'lucide-vue-next';
import BaseButton from "@/shared/components/base/BaseButton.vue";
// Import hàm gọi API vừa tạo ở Bước 2
import { CoachingOperatorService } from '@/modules/class_service_management/services/coaching.service';

const route = useRoute();
const router = useRouter();
const sessionId = ref<number | null>(null);
const loading = ref(false);
const isSuccess = ref(false);
const statusMessage = ref("");

onMounted(() => {
    if (route.query.sessionId) {
        sessionId.value = Number(route.query.sessionId);
    } else {
        ElMessage.error("Đường dẫn không hợp lệ!");
        router.push('/');
    }
});

const handleDecision = async (isAccepted: boolean) => {
    if (!sessionId.value) return;

    const actionText = isAccepted ? 'CHẤP NHẬN' : 'TỪ CHỐI';

    try {
        await ElMessageBox.confirm(
            `Bạn có chắc chắn muốn ${actionText} hỗ trợ lớp Coaching này không?`,
            "Xác nhận quyết định",
            { confirmButtonText: 'Đồng ý', cancelButtonText: 'Hủy', type: isAccepted ? 'success' : 'warning' }
        );

        loading.value = true;
        if (isAccepted) {
            await CoachingOperatorService.acceptClass(sessionId.value);
            statusMessage.value = "Tuyệt vời! Bạn đã nhận lớp thành công. Google Calendar sẽ sớm được cập nhật quyền Host cho bạn.";
        } else {
            await CoachingOperatorService.declineClass(sessionId.value);
            statusMessage.value = "Bạn đã từ chối nhận lớp. Hệ thống đã báo lại cho Admin để phân công người khác.";
        }

        isSuccess.value = true;
    } catch (e: any) {
        // Nếu User cancel MessageBox thì không làm gì
    } finally {
        loading.value = false;
    }
};
</script>

<template>
    <div class="min-h-screen bg-gray-50 flex items-center justify-center p-4">
        <div class="max-w-md w-full bg-white rounded-2xl shadow-xl overflow-hidden border border-gray-100 p-8 text-center"
            v-loading="loading">

            <div class="w-20 h-20 bg-blue-50 text-blue-600 rounded-full flex items-center justify-center mx-auto mb-6">
                <Headset class="w-10 h-10" />
            </div>

            <template v-if="!isSuccess">
                <h2 class="text-2xl font-bold text-gray-800 mb-2">Yêu cầu hỗ trợ lớp học</h2>
                <p class="text-gray-500 mb-8">Bạn vừa nhận được lời mời làm Trợ giảng (Quản lý Record & Kỹ thuật). Vui
                    lòng đưa ra quyết định của bạn.</p>

                <div class="flex flex-col gap-4">
                    <BaseButton @click="handleDecision(true)" variant="default"
                        class="!bg-emerald-600 hover:!bg-emerald-700 !text-white !py-6 !text-lg !font-bold rounded-xl shadow-lg shadow-emerald-200">
                        <CheckCircle class="w-6 h-6 mr-2" /> TÔI NHẬN LỚP NÀY
                    </BaseButton>

                    <BaseButton @click="handleDecision(false)" variant="outline"
                        class="!text-red-500 !border-red-200 hover:!bg-red-50 !py-6 !text-lg font-semibold rounded-xl">
                        <XCircle class="w-6 h-6 mr-2" /> TỪ CHỐI
                    </BaseButton>
                </div>
            </template>

            <template v-else>
                <h2 class="text-2xl font-bold text-emerald-600 mb-4">Xử lý thành công!</h2>
                <p class="text-gray-600 mb-8 font-medium leading-relaxed">{{ statusMessage }}</p>
                <BaseButton @click="router.push('/')" variant="outline">
                    Quay về Trang chủ
                </BaseButton>
            </template>

        </div>
    </div>
</template>
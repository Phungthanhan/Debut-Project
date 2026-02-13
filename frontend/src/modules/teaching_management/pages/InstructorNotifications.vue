<script setup lang="ts">
import { ref, onMounted } from "vue";
import { Bell } from "lucide-vue-next";

// 👇 IMPORT STORE
import { useInstructorStore } from "@/modules/teaching_management/stores/instructor.store";
import { storeToRefs } from "pinia";

const store = useInstructorStore();
const { notifications, totalNotifications, loading } = storeToRefs(store);

const currentPage = ref(1);

const fetchNotifications = () => {
    store.fetchNotifications(currentPage.value, 10);
};

const handlePageChange = (val: number) => {
    currentPage.value = val;
    fetchNotifications();
};

onMounted(() => fetchNotifications());
</script>

<template>
    <div class="max-w-3xl mx-auto p-6">
        <h2 class="text-2xl font-bold mb-6 flex items-center gap-2">
            <Bell class="text-blue-600" /> Thông Báo Lớp Học
        </h2>

        <div v-loading="loading" class="space-y-4">
            <div v-if="notifications.length === 0" class="text-center py-10 text-gray-400">
                Không có thông báo nào
            </div>

            <div v-for="noti in notifications" :key="noti.id"
                class="p-4 bg-white border border-gray-200 rounded-lg shadow-sm hover:shadow-md transition-shadow"
                :class="{ 'border-l-4 border-l-blue-500': !noti.isRead }">
                <div class="flex justify-between items-start">
                    <h3 class="font-bold text-gray-800">{{ noti.title }}</h3>
                    <span class="text-xs text-gray-400">{{ new Date(noti.createdAt).toLocaleString('vi-VN') }}</span>
                </div>
                <p class="text-gray-600 mt-1 text-sm">{{ noti.content }}</p>
            </div>
        </div>

        <div class="mt-6 flex justify-center" v-if="totalNotifications > 0">
            <el-pagination background layout="prev, pager, next" :total="totalNotifications" :page-size="10"
                v-model:current-page="currentPage" @current-change="handlePageChange" />
        </div>
    </div>
</template>
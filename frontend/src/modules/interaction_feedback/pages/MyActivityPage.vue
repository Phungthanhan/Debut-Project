<template>
    <div class="max-w-7xl mx-auto p-6 bg-gray-50 min-h-screen">
        <div class="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
            <div class="p-6 border-b border-gray-100">
                <h1 class="text-2xl font-bold text-gray-800">Hoạt Động Của Tôi</h1>
                <p class="text-gray-500 text-sm mt-1">Quản lý các khóa học, workshop và lịch sử giao dịch cá nhân</p>
            </div>

            <div class="flex border-b border-gray-200 bg-gray-50 px-6 overflow-x-auto">
                <button v-for="tab in tabs" :key="tab.id" @click="activeTab = tab.id"
                    class="px-6 py-4 font-medium text-sm transition-all relative whitespace-nowrap"
                    :class="activeTab === tab.id ? 'text-blue-600 font-bold bg-white border-t-2 border-blue-500 border-x border-gray-200 -mb-[1px] rounded-t' : 'text-gray-500 hover:text-blue-500 hover:bg-gray-100'">
                    {{ tab.label }}
                </button>
            </div>

            <div class="p-6 min-h-[400px]">

                <div v-if="['enrollment', 'public_class'].includes(activeTab)" class="animate-fade-in">
                    
                    <div v-if="currentDisplayList.length === 0" class="text-center py-16">
                        <div class="bg-blue-50 w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4">
                            <span class="text-3xl">📚</span>
                        </div>
                        <h3 class="text-lg font-bold text-gray-800">Bạn chưa tham gia {{ activeTab === 'enrollment' ? 'Workshop' : 'Lớp học' }} nào</h3>
                        <p class="text-gray-500 mb-6">Hãy khám phá các chương trình thú vị ngay hôm nay!</p>
                        <router-link to="/community"
                            class="bg-blue-600 text-white px-6 py-2 rounded-lg font-bold hover:bg-blue-700 transition shadow-lg hover:shadow-xl transform hover:-translate-y-1 inline-block">
                            Khám Phá Ngay
                        </router-link>
                    </div>

                    <div v-else class="overflow-x-auto rounded-lg border border-gray-200">
                        <table class="w-full text-left border-collapse">
                            <thead>
                                <tr class="bg-gray-100 text-gray-600 text-sm uppercase tracking-wider">
                                    <th class="p-4 font-semibold border-b w-5/12">Thông tin {{ activeTab === 'enrollment' ? 'Workshop' : 'Lớp Học' }}</th>
                                    <th class="p-4 font-semibold border-b w-2/12">Ngày Đăng Ký</th>
                                    <th class="p-4 font-semibold border-b w-2/12 text-center">Trạng Thái</th>
                                    <th class="p-4 font-semibold border-b w-3/12 text-right">Thao Tác</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-gray-100">
                                <tr v-for="item in currentDisplayList" :key="item.id"
                                    class="hover:bg-blue-50/50 transition duration-150">

                                    <td class="p-4 align-top">
                                        <div class="flex gap-4">
                                            <div class="w-20 h-20 bg-gray-200 rounded-lg flex-shrink-0 overflow-hidden shadow-sm border border-gray-100">
                                                <img :src="item.classThumbnail || 'https://placehold.co/100'"
                                                    class="w-full h-full object-cover" alt="Course">
                                            </div>
                                            <div class="flex-1">
                                                <div class="font-bold text-gray-800 text-base line-clamp-2 leading-tight"
                                                    :title="item.classTitle">
                                                    {{ item.classTitle || 'Đang cập nhật tên...' }}
                                                </div>
                                                
                                                <div class="text-[13px] text-gray-500 mt-1.5 space-y-0.5">
                                                    <div v-if="item.instructorName || item.instructorEmail">
                                                        👨‍🏫 Giảng viên: <span class="font-medium text-gray-700">{{ item.instructorName || item.instructorEmail }}</span>
                                                    </div>
                                                    <div v-if="item.startDate">
                                                        🕒 Bắt đầu: <span class="font-medium text-blue-600">{{ formatDate(item.startDate) }}</span>
                                                    </div>
                                                </div>

                                                <div class="flex items-center gap-2 mt-2">
                                                    <span class="text-xs bg-gray-100 text-gray-600 px-2 py-0.5 rounded font-mono">ID: #{{ item.classId }}</span>
                                                    <span class="text-xs text-blue-700 bg-blue-50 px-2 py-0.5 rounded font-bold" v-if="item.classPrice && item.classPrice > 0">
                                                        {{ formatCurrency(item.classPrice) }}
                                                    </span>
                                                    <span v-else class="text-xs text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded font-bold">Miễn phí</span>
                                                </div>

                                                <div class="flex flex-wrap items-center gap-2 mt-3" v-if="['REGISTERED', 'COMPLETED'].includes(item.status?.toUpperCase())">
                                                    <a v-if="item.zaloGroupLink" 
                                                       :href="item.zaloGroupLink" 
                                                       target="_blank" 
                                                       class="text-[12px] bg-blue-500 text-white hover:bg-blue-600 px-3 py-1.5 rounded-md font-medium transition flex items-center gap-1.5 shadow-sm">
                                                        <svg xmlns="http://www.w3.org/2000/svg" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z"/></svg>
                                                        Nhóm Zalo
                                                    </a>
                                                    
                                                    <a v-if="item.meetingUrl" 
                                                       :href="item.meetingUrl" 
                                                       target="_blank" 
                                                       class="text-[12px] bg-emerald-500 text-white hover:bg-emerald-600 px-3 py-1.5 rounded-md font-medium transition flex items-center gap-1.5 shadow-sm">
                                                        <svg xmlns="http://www.w3.org/2000/svg" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="23 7 16 12 23 17 23 7"/><rect x="1" y="5" width="15" height="14" rx="2" ry="2"/></svg>
                                                        Vào Học Meet
                                                    </a>
                                                </div>
                                            </div>
                                        </div>
                                    </td>

                                    <td class="p-4 text-gray-600 text-sm font-medium align-middle">
                                        {{ formatDate(item.enrolledAt) }}
                                    </td>

                                   <td class="p-4 align-middle text-center">
                                        <div class="flex flex-col items-center gap-2">
                                            <span
                                                class="px-3 py-1.5 rounded-full text-xs font-bold uppercase tracking-wide inline-block shadow-sm border"
                                                :class="getStatusColor(getRealStatus(item))">
                                                {{ translateStatus(getRealStatus(item)) }}
                                            </span>

                                            <div v-if="['RATED', 'COMPLETED'].includes(getRealStatus(item)) && item.rating"
                                                class="flex items-center justify-center bg-yellow-50 px-2 py-1 rounded border border-yellow-100"
                                                title="Điểm đánh giá của bạn">
                                                <StarRating :model-value="item.rating" :readonly="true" :size="14" />
                                                <span class="ml-1 text-xs font-bold text-yellow-700">{{ item.rating }}</span>
                                            </div>
                                        </div>
                                    </td>

                                    <td class="p-4 align-middle text-right">
                                        <div class="flex justify-end gap-2 flex-wrap">
                                            
                                            <template v-if="getRealStatus(item) === 'COMPLETED'">
    <button 
        @click="handleOpenRating({ 
            id: item.classId, 
            title: item.classTitle, 
            formId: item.feedbackFormId || 1,
            typeName: item.classTypeId === 1 ? 'Lớp Đại Trà' : 'Workshop' 
        })"
        class="flex items-center gap-1 bg-yellow-400 text-yellow-900 px-4 py-2 rounded-lg hover:bg-yellow-500 text-xs font-bold shadow-md transition transform hover:scale-105 border border-yellow-500">
        <span>⭐</span> Làm Đánh Giá
    </button>
</template>

<button v-else-if="getRealStatus(item) === 'RATED'"212   
    @click="handleOpenRating({ 
        id: item.classId, 
        title: item.classTitle, 
        formId: item.feedbackFormId || 1,
        typeName: item.classTypeId === 1 ? 'Lớp Đại Trà' : 'Workshop' 
    }, true)"
    class="flex items-center gap-1 bg-purple-50 text-purple-700 border border-purple-200 px-4 py-2 rounded-lg hover:bg-purple-100 text-xs font-bold transition shadow-sm">
    <span>👁️</span> Xem Đánh Giá
</button>

                                            <button
                                                v-if="canCancel(item)"
                                                @click="cancelEnroll(item.id)"
                                                class="text-red-500 hover:bg-red-50 px-3 py-1.5 rounded-lg text-xs font-bold transition border border-transparent hover:border-red-100">
                                                Hủy Đăng Ký
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>

                <div v-if="activeTab === 'transaction'" class="animate-fade-in">
                    <div v-if="myTransactions.length === 0" class="text-center py-10 text-gray-500">Chưa có giao dịch nào.</div>
                    <div v-else class="overflow-x-auto rounded-lg border border-gray-200">
                        <table class="w-full text-left border-collapse">
                            <thead>
                                <tr class="bg-gray-100 text-gray-600 text-sm uppercase">
                                    <th class="p-4 font-semibold border-b">Mã GD</th>
                                    <th class="p-4 font-semibold border-b">Nội Dung</th>
                                    <th class="p-4 font-semibold border-b">Số Tiền</th>
                                    <th class="p-4 font-semibold border-b">Ngày GD</th>
                                    <th class="p-4 font-semibold border-b">Trạng Thái</th>
                                    <th class="p-4 font-semibold border-b text-right">Hoàn Tiền</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-gray-100">
                                <tr v-for="tx in myTransactions" :key="tx.id" class="hover:bg-gray-50">
                                    <td class="p-4 font-mono text-blue-600 font-bold">#{{ tx.id }}</td>
                                    <td class="p-4 text-sm text-gray-800 font-medium">{{ tx.classEntity?.title || tx.description || 'Thanh toán khóa học' }}</td>
                                    <td class="p-4 font-bold text-gray-900">{{ formatCurrency(tx.amount) }}</td>
                                    <td class="p-4 text-sm text-gray-500">{{ formatDate(tx.createdAt) }}</td>
                                    <td class="p-4">
                                        <span class="px-2 py-1 rounded text-xs font-bold border" :class="tx.status === 'SUCCESS' ? 'bg-green-100 text-green-700 border-green-200' : 'bg-red-100 text-red-700 border-red-200'">{{ tx.status }}</span>
                                    </td>
                                    <td class="p-4 text-right">
                                        <div v-if="getRefundByTxId(tx.id)">
                                            <span class="px-2 py-1 rounded text-xs font-bold border cursor-help" :title="'Lý do: ' + getRefundByTxId(tx.id)?.reason" :class="getRefundColor(getRefundByTxId(tx.id)?.status || '')">{{ getRefundByTxId(tx.id)?.status }}</span>
                                        </div>
                                        <button v-else-if="tx.status === 'SUCCESS'" @click="openRefundModal(tx.id)" class="text-red-600 border border-red-200 hover:bg-red-50 px-3 py-1 rounded text-xs font-bold transition">↩ Yêu cầu</button>
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>

                <div v-if="activeTab === 'feedback'" class="animate-fade-in">
                   <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
                        <div class="md:col-span-1">
                            <div class="bg-blue-50 p-6 rounded-xl border border-blue-100 sticky top-4">
                                <h3 class="font-bold text-lg mb-4 text-blue-800 flex items-center gap-2">📩 Gửi Khiếu Nại</h3>
                                <div class="space-y-4">
                                    <div>
                                        <label class="text-xs font-bold text-blue-400 uppercase mb-1 block">Tiêu đề</label>
                                        <input v-model="fbForm.title" type="text" placeholder="Ví dụ: Lỗi thanh toán..." class="border p-3 rounded-lg w-full focus:ring-2 focus:ring-blue-400 outline-none bg-white shadow-sm" />
                                    </div>
                                    <div>
                                        <label class="text-xs font-bold text-blue-400 uppercase mb-1 block">Nội dung</label>
                                        <textarea v-model="fbForm.description" rows="4" placeholder="Mô tả chi tiết..." class="border p-3 rounded-lg w-full focus:ring-2 focus:ring-blue-400 outline-none bg-white shadow-sm"></textarea>
                                    </div>
                                    <button @click="sendFeedback" class="w-full bg-blue-600 text-white py-3 rounded-lg hover:bg-blue-700 transition font-bold shadow-md">Gửi Ngay</button>
                                </div>
                            </div>
                        </div>
                        <div class="md:col-span-2">
                            <h3 class="font-bold text-gray-800 mb-4 text-lg border-l-4 border-blue-500 pl-3">Lịch Sử Khiếu Nại</h3>
                            <div v-if="myFeedbacks.length === 0" class="text-center text-gray-400 py-10 border-2 border-dashed rounded-lg bg-gray-50">Bạn chưa gửi khiếu nại nào.</div>
                            <div v-else class="space-y-4">
                                <div v-for="fb in myFeedbacks" :key="fb.id" class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm hover:shadow-md transition relative pl-6 overflow-hidden group">
                                    <div class="absolute left-0 top-0 bottom-0 w-1.5" :class="fb.status === 'PROCESSED' ? 'bg-green-500' : 'bg-yellow-500'"></div>
                                    <div class="flex justify-between items-start">
                                        <div>
                                            <h4 class="font-bold text-gray-800 text-lg">{{ fb.title }}</h4>
                                            <div class="flex items-center gap-3 mt-1 text-sm">
                                                <span class="px-2 py-0.5 rounded text-xs font-bold uppercase" :class="getFeedbackStatusClass(fb.status)">{{ fb.status }}</span>
                                                <span class="text-gray-400">•</span>
                                                <span class="text-gray-500">{{ formatDate(fb.created_at || fb.createdAt) }}</span>
                                            </div>
                                            <p class="text-gray-600 mt-3 line-clamp-2 text-sm">{{ fb.description }}</p>
                                        </div>
                                        <button @click="viewFeedbackDetail(fb)" class="text-gray-400 hover:text-blue-600 transition">
                                            <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <RatingModal ref="ratingModalRef" @rating-success="loadData" />

        <div v-if="showRefundModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-4 animate-fade-in">
            <div class="bg-white rounded-2xl shadow-2xl w-full max-w-md p-6 transform transition-all scale-100">
                <h3 class="text-xl font-bold text-red-600 mb-1">Yêu Cầu Hoàn Tiền</h3>
                <p class="text-sm text-gray-500 mb-6">Mã giao dịch: <span class="font-mono bg-gray-100 px-1 rounded">#{{ rfForm.paymentTransactionId }}</span></p>
                <label class="block text-sm font-bold text-gray-700 mb-2">Lý do hoàn tiền <span class="text-red-500">*</span></label>
                <textarea v-model="rfForm.reason" rows="3" class="w-full border p-3 rounded-xl focus:ring-2 focus:ring-red-500 outline-none mb-6 resize-none bg-gray-50" placeholder="Vui lòng nhập lý do chi tiết..."></textarea>
                <div class="flex justify-end gap-3">
                    <button @click="showRefundModal = false" class="px-5 py-2.5 text-gray-600 hover:bg-gray-100 rounded-xl font-medium transition">Đóng</button>
                    <button @click="sendRefund" class="px-5 py-2.5 bg-red-600 text-white font-bold rounded-xl hover:bg-red-700 shadow-lg shadow-red-200 transition">Gửi Yêu Cầu</button>
                </div>
            </div>
        </div>

        <div v-if="selectedFeedback" class="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-4 animate-fade-in">
            <div class="bg-white rounded-2xl shadow-2xl w-full max-w-lg p-8 relative">
                <button @click="selectedFeedback = null" class="absolute top-4 right-4 text-gray-400 hover:text-gray-600 text-2xl w-8 h-8 flex items-center justify-center rounded-full hover:bg-gray-100 transition">&times;</button>
                <h3 class="text-xl font-bold text-gray-800 mb-6 pr-8">Chi tiết khiếu nại #{{ selectedFeedback.id }}</h3>
                <div class="space-y-6">
                    <div>
                        <label class="text-xs font-bold text-gray-400 uppercase tracking-wider">Tiêu đề</label>
                        <p class="font-bold text-lg text-gray-800 mt-1">{{ selectedFeedback.title }}</p>
                    </div>
                    <div>
                        <label class="text-xs font-bold text-gray-400 uppercase tracking-wider">Nội dung</label>
                        <div class="bg-gray-50 p-4 rounded-xl border border-gray-100 mt-2 text-gray-700 leading-relaxed">{{ selectedFeedback.description }}</div>
                    </div>
                    <div class="flex items-center justify-between pt-4 border-t">
                        <span class="px-3 py-1 rounded-full text-xs font-bold uppercase" :class="getFeedbackStatusClass(selectedFeedback.status)">{{ selectedFeedback.status }}</span>
                        <span class="text-gray-400 text-sm">{{ formatDate(selectedFeedback.created_at || selectedFeedback.createdAt) }}</span>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch, shallowRef, defineAsyncComponent } from 'vue';
import { useInteractionStore } from "@/modules/interaction_feedback/stores/interaction.store";
import { storeToRefs } from "pinia";
import StarRating from '@/shared/components/base/StarRating.vue';

const RatingModal = defineAsyncComponent(() =>
    import('@/modules/interaction_feedback/pages/components/RatingModal.vue')
);

const ratingModalRef = shallowRef<any>(null);
const store = useInteractionStore();
const { myEnrollments, myTransactions, myRefunds, myFeedbacks } = storeToRefs(store);

// -- STATE --
const activeTab = ref<string>('enrollment');
const fbForm = ref({ title: '', description: '' });
const rfForm = ref({ paymentTransactionId: '' as string | number, reason: '' });
const showRefundModal = ref(false);
const selectedFeedback = ref<any>(null);

// 🛠️ ĐÃ CẬP NHẬT: Thêm tab Lớp Đại Trà
const tabs = [
    { id: 'enrollment', label: 'Workshop Của Tôi' },
    { id: 'public_class', label: 'Lớp Đại Trà' }, 
    { id: 'transaction', label: 'Lịch Sử Giao Dịch' },
    { id: 'feedback', label: 'Khiếu Nại & Góp Ý' }
];

// 🛠️ ĐÃ CẬP NHẬT: Tách dữ liệu dựa vào classTypeId (Giả sử 3 = Workshop, 1 = Lớp đại trà. Bạn điều chỉnh lại ID cho khớp với DB của bạn nhé)
const workshopList = computed(() => {
    // Lọc những lớp là Workshop (hoặc null dự phòng cho dữ liệu cũ)
    return myEnrollments.value.filter((item: any) => item.classTypeId === 3 || !item.classTypeId);
});

const publicClassList = computed(() => {
    // Lọc những lớp là Lớp Đại Trà
    return myEnrollments.value.filter((item: any) => item.classTypeId === 1);
});

// Quyết định danh sách nào được hiển thị dựa vào Tab đang mở
const currentDisplayList = computed(() => {
    return activeTab.value === 'public_class' ? publicClassList.value : workshopList.value;
});

// -- UTILS --
const getRealStatus = (item: any) => {
    const dbStatus = item.status?.toUpperCase() || '';
    
    if (['CANCELLED', 'RATED', 'REGISTERED_PENDING'].includes(dbStatus)) return dbStatus;
    if (item.startDate) {
        const now = new Date().getTime();
        const start = new Date(item.startDate).getTime();
                const end = item.endDate ? new Date(item.endDate).getTime() : start + (12 * 60 * 60 * 1000); 

        if (now < start) {
            return 'REGISTERED'; 
        } else if (now >= start && now <= end) {
            return 'IN_PROGRESS'; 
        } else if (now > end) {
            return 'COMPLETED'; 
        }
    }
    return dbStatus; 
};

// Hàm kiểm tra xem có được phép hủy không
const canCancel = (item: any) => {
    const currentStatus = getRealStatus(item);
    
    if (['REGISTERED', 'REGISTERED_PENDING'].includes(currentStatus)) {
        if (item.startDate) {
            const now = new Date().getTime();
            const start = new Date(item.startDate).getTime();
            return now < start; 
        }
        return true;
    }
    return false;
};

const formatDate = (d?: string | null) => {
    if (!d) return '-';
    return new Date(d).toLocaleDateString('vi-VN', {
        year: 'numeric', month: '2-digit', day: '2-digit',
        hour: '2-digit', minute: '2-digit'
    });
};

const formatCurrency = (n: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(n);

const translateStatus = (s: string) => {
    const map: Record<string, string> = {
        'REGISTERED': 'Đã Đăng Ký',
        'REGISTERED_PENDING': 'Chờ Duyệt',
        'IN_PROGRESS': 'Đang Diễn Ra',
        'COMPLETED': 'Đã Kết Thúc',    
        'CANCELLED': 'Đã Hủy',
        'RATED': 'Đã Đánh Giá'
    };
    return map[s?.toUpperCase()] || s;
};

const getStatusColor = (s: string) => {
    const status = s?.toUpperCase();
    if (status === 'IN_PROGRESS') return 'bg-orange-100 text-orange-700 border border-orange-200 animate-pulse'; // Hiệu ứng nhấp nháy cho lớp đang diễn ra
    if (status === 'COMPLETED') return 'bg-green-100 text-green-700 border border-green-200';
    if (status === 'RATED') return 'bg-purple-100 text-purple-700 border border-purple-200';
    if (status === 'REGISTERED') return 'bg-blue-100 text-blue-700 border border-blue-200';
    if (status === 'CANCELLED') return 'bg-gray-100 text-gray-500 border border-gray-200';
    return 'bg-yellow-100 text-yellow-700 border border-yellow-200';
};

const getRefundColor = (status: string) => {
    const s = status?.toLowerCase();
    if (s === 'approved' || s === 'refunded') return 'bg-green-100 text-green-700 border-green-200';
    if (s === 'rejected') return 'bg-red-50 text-red-500 border-red-100 line-through';
    return 'bg-orange-100 text-orange-700 border-orange-200';
};

const getFeedbackStatusClass = (status: string) => {
    return status?.toUpperCase() === 'PROCESSED' ? 'bg-green-100 text-green-700' : 'bg-yellow-100 text-yellow-700';
};

const getRefundByTxId = (txId: number) => myRefunds.value.find((r: any) => Number(r.paymentTransactionId) === txId);

// -- ACTIONS --
const loadData = async () => {
    // Gộp chung gọi API vì bảng Participation đã chứa chung cả Lớp và Workshop
    if (['enrollment', 'public_class'].includes(activeTab.value)) {
        store.fetchMyEnrollments();
    } else if (activeTab.value === 'transaction') {
        await Promise.all([
            store.fetchMyTransactions(),
            store.fetchMyRefunds()
        ]);
    } else if (activeTab.value === 'feedback') {
        store.fetchMyFeedbacks();
    }
};

const handleOpenRating = (program: any, isViewOnly = false) => {
    if (ratingModalRef.value) ratingModalRef.value.open(program, isViewOnly);
};

const openRefundModal = (txId: number) => {
    rfForm.value.paymentTransactionId = txId;
    rfForm.value.reason = '';
    showRefundModal.value = true;
};

const sendRefund = async () => {
    if (!rfForm.value.reason.trim()) return alert("Vui lòng nhập lý do!");

    const success = await store.createRefundRequest({
        paymentTransactionId: Number(rfForm.value.paymentTransactionId),
        reason: rfForm.value.reason,
        requestType: 'COMPLAINT_AFTER_CLASS'
    });

    if (success) {
        showRefundModal.value = false;
        loadData();
    }
};

const sendFeedback = async () => {
    if (!fbForm.value.title.trim()) return alert("Vui lòng nhập tiêu đề!");

    if (!fbForm.value.description.trim()) {
        return alert("Vui lòng nhập nội dung chi tiết!");
    }

    const success = await store.createComplaint(fbForm.value);

    if (success) {
        fbForm.value = { title: '', description: '' };
        loadData();
    }
};

const viewFeedbackDetail = (item: any) => { selectedFeedback.value = item; };

const cancelEnroll = async (id: number) => {
    if (!confirm('Bạn có chắc chắn muốn hủy đăng ký khóa học này không?')) return;

    const success = await store.cancelEnrollment(id);
    if (success) loadData();
};

watch(activeTab, loadData);
onMounted(loadData);
</script>

<style scoped>
.animate-fade-in {
    animation: fadeIn 0.4s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes fadeIn {
    from {
        opacity: 0;
        transform: translateY(10px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}
</style>
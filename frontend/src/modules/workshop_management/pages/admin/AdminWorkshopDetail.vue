<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Save, UploadCloud, Users, Calendar, Link as IconLink, Download, ArrowLeft, Ban, Lock, Clock, Video, Wand2, Headset } from 'lucide-vue-next';
import axios from 'axios';
import { useWorkshopStore, type WorkshopRules } from '@/modules/workshop_management/stores/workshop.store';
import { storeToRefs } from 'pinia';
import { UserService, type UserShortInfo } from "@/modules/user/services/user.service";

const route = useRoute();
const router = useRouter();
const workshopId = Number(route.params.id);

const store = useWorkshopStore();
const { currentWorkshop: workshop, loading, feedbackForms } = storeToRefs(store);

const operators = ref<UserShortInfo[]>([]);

const statusDisplay = computed(() => {
    if (!workshop.value?.status) return { type: 'info', label: 'UNKNOWN' };
    
    const status = workshop.value.status.toLowerCase();
    const map: Record<string, { type: string, label: string }> = {
        'draft': { type: 'info', label: 'Bản nháp' },
        'open': { type: 'success', label: 'Đang mở đăng ký' },
        'in_progress': { type: 'warning', label: 'Đang diễn ra' },
        'completed': { type: 'primary', label: 'Đã hoàn thành' },
        'rated': { type: 'success', label: 'Đã đánh giá' },
        'cancelled': { type: 'danger', label: 'Đã hủy' }
    };
    
    return map[status] || { type: 'info', label: status.toUpperCase() };
});

// 🛠️ HÀM TÍNH TOÁN LOGIC LOCAL TIME ĐỂ LƯU
const calculateEndString = (startStr: string, durationHours: number) => {
    if (!startStr) return null;
    const date = new Date(startStr.replace('T', ' '));
    if (isNaN(date.getTime())) return null;
    const endDate = new Date(date.getTime() + (durationHours * 60 * 60 * 1000));
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${endDate.getFullYear()}-${pad(endDate.getMonth() + 1)}-${pad(endDate.getDate())}T${pad(endDate.getHours())}:${pad(endDate.getMinutes())}:${pad(endDate.getSeconds())}`;
};

// Form Model (Local)
const infoForm = reactive({
    startDate: '',
    duration: 2,
    price: 0,
    meetingUrl: '',
    googleEventId: '', 
    operatorId: null as number | null ,
    feedbackFormId: null as number | null
});

const workshopFeedbackForms = computed(() => {
    return (feedbackForms.value || []).filter((f: any) => f.appliesTo === 'WORKSHOP' && f.isActive);
});

const rulesForm = reactive<WorkshopRules>({
    zaloGroupLink: '',
    maxParticipants: 50,
    targetStudentGrades: [],
    conversionCtaLink: ''
});

const gradeOptions = [10, 11, 12];

// --- STATES CHO GOOGLE MEET ---
const isConnecting = ref(false);
const isGeneratingMeet = ref(false);

// --- COMPUTED STATUS ---
const isEditable = computed(() => workshop.value?.status?.toUpperCase() === 'DRAFT');

const isInstructorConfirmed = computed(() => {
    if (!workshop.value) return false;
    return !!workshop.value.confirmedBy || !!workshop.value.workshopProposal?.confirmedBy;
});

// 🛠️ Điều kiện Mở Đăng Ký giờ bắt buộc phải có Trợ giảng
// 🌟 SỬA ĐIỀU KIỆN MỞ ĐĂNG KÝ
const canPublish = computed(() => {
    const hasStartTime = !!infoForm.startDate && infoForm.duration > 0;
    const hasPrice = infoForm.price !== null;
    const instructorReady = isInstructorConfirmed.value;
    const operatorReady = !!infoForm.operatorId && workshop.value?.operatorStatus === 'ACCEPTED';
    
    return hasStartTime && hasPrice && instructorReady && operatorReady;
});
const canGenerateMeet = computed(() => {
    return isInstructorConfirmed.value && workshop.value?.operatorStatus === 'ACCEPTED';
});

const handleDateChange = (val: any) => {
    infoForm.startDate = val || '';
};

// Hiển thị giờ kết thúc dự kiến
const calculatedEndTimeDisplay = computed(() => {
    const endStr = calculateEndString(infoForm.startDate, infoForm.duration);
    if (!endStr) return '...';
    return new Date(endStr.replace('T', ' ')).toLocaleString('vi-VN');
});

// 🛠️ HÀM VALIDATE NGÀY
const disabledPastDates = (time: Date) => {
    return time.getTime() < new Date().setHours(0, 0, 0, 0);
};

// 🛠️ HÀM VALIDATE GIỜ/PHÚT
const disabledPastTime = (selectedDate: Date) => {
    const now = new Date();
    if (selectedDate.getDate() !== now.getDate() || selectedDate.getMonth() !== now.getMonth()) {
        return { disabledHours: () => [], disabledMinutes: () => [], disabledSeconds: () => [] };
    }
    const currentHour = now.getHours();
    const currentMinute = now.getMinutes();
    return {
        disabledHours: () => Array.from({ length: currentHour }, (_, i) => i),
        disabledMinutes: (hour: number) => hour === currentHour ? Array.from({ length: currentMinute }, (_, i) => i) : [],
        disabledSeconds: () => []
    };
};

// --- LOGIC LẤY DANH SÁCH TRỢ GIẢNG ---
const loadOperators = async () => {
    try {
        const res = await UserService.getByRole('OFFICE_STAFF') as any;
        operators.value = (res.result && Array.isArray(res.result.content)) ? res.result.content : (res.result || []);
    } catch (e) {
        console.error("Không tải được danh sách Trợ giảng");
    }
};

const generateRealMeetLink = async () => {
    if (!canGenerateMeet.value) {
        return ElMessage.warning("Cần có xác nhận từ Giảng viên và Trợ giảng (Đã nhận) mới có thể tạo link tự động!");
    }
    isGeneratingMeet.value = true;
    try {
        const token = localStorage.getItem("accessToken") || localStorage.getItem("token");
        const BACKEND_URL = "http://localhost:8080/api/v1";

        const payload = { title: workshop.value?.title || 'Workshop Goalin' };

        const res = await axios.post(`${BACKEND_URL}/integrations/generate-meet`, payload, {
            headers: { Authorization: `Bearer ${token}` }
        });

        if (res.data.code === 1000 && res.data.result) {
            infoForm.meetingUrl = res.data.result.link;
            infoForm.googleEventId = res.data.result.googleEventId; 

            ElMessage.success("Đã tạo phòng Google Meet thành công!");
        } else {
            ElMessage.error(res.data?.message || "Không lấy được link.");
        }
    } catch (e: any) {
        const msg = e.response?.data?.message || e.message || "";
        if (msg.includes("chưa kết nối") || msg.includes("Token")) {
            ElMessage.warning("Tài khoản của bạn chưa kết nối Google Calendar. Vui lòng bấm 'Kết nối Google' trước!");
        } else {
            ElMessage.error("Lỗi tạo Meet: " + msg);
        }
    } finally {
        isGeneratingMeet.value = false;
    }
};

// --- ACTIONS ---
const fetchDetail = async () => {
    if (!workshopId || isNaN(workshopId)) return ElMessage.error("Đường dẫn không hợp lệ");
    await store.fetchWorkshopDetail(workshopId);

    if (workshop.value) {
        infoForm.startDate = (workshop.value.startDate && workshop.value.startDate.split('.')[0]) || '';
        infoForm.price = workshop.value.price || 0;
        infoForm.meetingUrl = workshop.value.meetingUrl || '';
        infoForm.operatorId = workshop.value.operatorId || null;
        infoForm.googleEventId = workshop.value.googleEventId || '';
        infoForm.feedbackFormId = workshop.value.feedbackFormId || null;

        if (workshop.value.startDate && workshop.value.endDate) {
            const s = new Date(workshop.value.startDate.replace('T', ' ')).getTime();
            const e = new Date(workshop.value.endDate.replace('T', ' ')).getTime();
            if (!isNaN(s) && !isNaN(e)) {
                const diffHours = (e - s) / 3600000;
                infoForm.duration = Math.round(diffHours * 10) / 10;
            }
        }

        if (workshop.value.workshopRules) {
            rulesForm.zaloGroupLink = workshop.value.workshopRules.zaloGroupLink || '';
            rulesForm.maxParticipants = workshop.value.workshopRules.maxParticipants || 50;
            rulesForm.targetStudentGrades = workshop.value.workshopRules.targetStudentGrades || [];
            rulesForm.conversionCtaLink = workshop.value.workshopRules.conversionCtaLink || '';
        }
    }
};

const handleBack = () => router.back();

const saveInfo = async () => {
    if (!infoForm.startDate) return ElMessage.warning("Vui lòng chọn ngày bắt đầu");

    const endStr = calculateEndString(infoForm.startDate, infoForm.duration);

    const success = await store.updateWorkshopInfo(workshopId, {
        startDate: infoForm.startDate,
        endDate: endStr,
        price: infoForm.price,
        meetingUrl: infoForm.meetingUrl,
        operatorId: infoForm.operatorId, 
        googleEventId: infoForm.googleEventId, 
        feedbackFormId: infoForm.feedbackFormId
    });
    if (success) {
        ElMessage.success("Lưu cấu hình thời gian và giá thành công!");
        fetchDetail();
    }
};

const saveRules = async () => {
    const success = await store.updateRules(workshopId, rulesForm);
    if (success) {
        ElMessage.success("Lưu cấu hình quy tắc thành công!");
        fetchDetail();
    }
};

const handlePublish = async () => {
    if (!isInstructorConfirmed.value) return ElMessage.warning("Giảng viên chưa xác nhận lịch dạy, không thể mở đăng ký!");
    if (!infoForm.operatorId) return ElMessage.warning("Bạn chưa gán Trợ giảng cho Workshop này!");
    if (!canPublish.value) return ElMessage.warning("Vui lòng đảm bảo thông tin Lớp học đầy đủ trước khi Mở đăng ký!");

    try {
        await ElMessageBox.confirm(
            'Sau khi mở đăng ký, bạn sẽ KHÔNG THỂ CHỈNH SỬA thông tin Workshop nữa. Bạn có chắc chắn?',
            'Xác nhận Mở Đăng Ký',
            { confirmButtonText: 'Mở ngay (Khóa chỉnh sửa)', cancelButtonText: 'Hủy', type: 'warning' }
        );
        await store.publishWorkshop(workshopId);
        ElMessage.success("Đã mở đăng ký Workshop thành công!");
        fetchDetail();
    } catch { }
};

const handleCancel = async () => {
    try {
        const { value } = await ElMessageBox.prompt('Vui lòng nhập lý do hủy Workshop này', 'Xác nhận Hủy', {
            confirmButtonText: 'Xác nhận Hủy',
            cancelButtonText: 'Quay lại',
            inputType: 'textarea',
            inputPlaceholder: 'Nhập lý do chi tiết...',
            inputPattern: /\S+/,
            inputErrorMessage: 'Lý do không được để trống'
        });

        const success = await store.cancelWorkshop(workshopId, value);
        if (success) {
            router.push({ name: 'admin-workshop-proposals' });
        }
    } catch (e) { }
};

const handleExport = () => {
    store.exportRegistrations(workshopId);
};

onMounted(() => {
    fetchDetail();
    loadOperators(); 
    store.fetchActiveFeedbackForms();
});
</script>

<template>
    <div class="p-6 bg-gray-50 min-h-screen" v-loading="loading">
        <div class="flex justify-between items-start mb-6" v-if="workshop">

            <div class="flex items-center gap-4">
                <button @click="handleBack"
                    class="p-2 rounded-full hover:bg-white hover:shadow transition text-gray-600">
                    <ArrowLeft class="w-6 h-6" />
                </button>

                <div>
                    <el-tag :type="statusDisplay.type" effect="dark" class="font-bold uppercase tracking-wide">
                        {{ statusDisplay.label }}
                    </el-tag>
                    <div class="flex gap-3 mt-2 items-center">
                        <el-tag
                            :type="workshop.status === 'open' ? 'success' : (workshop.status === 'cancelled' ? 'danger' : 'info')"
                            effect="dark">
                            {{ workshop.status?.toUpperCase() }}
                        </el-tag>
                        <span class="text-gray-500 text-sm">ID: #{{ workshop.id }}</span>

                        <template v-if="isEditable">
                            <el-tag v-if="isInstructorConfirmed" type="success" size="small" plain>
                                ✅ GV Đã Xác Nhận
                            </el-tag>
                            <el-tag v-else type="warning" size="small" plain>⏳ Chờ GV Xác Nhận</el-tag>
                        </template>
                    </div>
                </div>
            </div>

            <div class="flex gap-3">
                <button v-permission="'WORKSHOP_VIEW'" @click="handleExport"
                    class="flex items-center gap-2 px-4 py-2 bg-white border border-gray-300 rounded hover:bg-gray-50 transition">
                    <Download class="w-4 h-4" /> Xuất DS
                </button>

                <button v-permission="'WORKSHOP_MANAGE'" 
                    v-if="['draft', 'open'].includes(workshop.status?.toLowerCase())" 
                    @click="handleCancel"
                    class="flex items-center gap-2 px-4 py-2 bg-red-50 text-red-600 border border-red-100 rounded hover:bg-red-100 transition font-medium">
                    <Ban class="w-4 h-4" /> Hủy Workshop
                </button>

                <div v-if="!isEditable && workshop" class="mb-6 p-4 rounded-lg flex items-center gap-3 border"
                    :class="workshop.status?.toLowerCase() === 'cancelled' ? 'bg-red-50 border-red-100 text-red-700' : 'bg-blue-50 border-blue-100 text-blue-700'">
                    <Lock class="w-5 h-5" />
                    <span class="font-medium">
                        Workshop đang ở trạng thái <b>{{ statusDisplay.label }}</b>. Thông tin đã bị khóa và không thể chỉnh sửa.
                    </span>
                </div>

                <button v-permission="'WORKSHOP_MANAGE'" v-if="isEditable" @click="handlePublish" :disabled="!canPublish" :class="[
                    'flex items-center gap-2 px-6 py-2 rounded text-white font-bold shadow-lg transition',
                    canPublish ? 'bg-green-600 hover:bg-green-700 shadow-green-200 cursor-pointer' : 'bg-gray-400 cursor-not-allowed shadow-none opacity-70'
                ]"
                    :title="!isInstructorConfirmed ? 'Giảng viên chưa xác nhận lịch' : (!infoForm.operatorId ? 'Vui lòng gán trợ giảng trước' : '')">
                    <UploadCloud class="w-4 h-4" /> MỞ ĐĂNG KÝ
                </button>
            </div>
        </div>

        <div v-if="!isEditable && workshop" class="mb-6 p-4 rounded-lg flex items-center gap-3 border"
            :class="workshop.status === 'cancelled' ? 'bg-red-50 border-red-100 text-red-700' : 'bg-blue-50 border-blue-100 text-blue-700'">
            <Lock class="w-5 h-5" />
            <span class="font-medium">
                Workshop đang ở trạng thái <b>{{ workshop.status?.toUpperCase() }}</b>. Thông tin đã bị khóa và không
                thể chỉnh
                sửa.
            </span>
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6" v-if="workshop">
            <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100 relative overflow-hidden">
                <h3 class="font-bold text-lg mb-4 flex items-center gap-2 text-blue-600">
                    <Calendar class="w-5 h-5" /> Thông Tin Lịch Học & Trợ Giảng
                </h3>

                <div class="space-y-5">
                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-1">Ngày giờ bắt đầu *</label>
                            <el-date-picker :model-value="infoForm.startDate" @update:model-value="handleDateChange"
                                type="datetime" class="!w-full" size="large" format="DD/MM/YYYY HH:mm"
                                value-format="YYYY-MM-DDTHH:mm:ss" :disabled="!isEditable"
                                :disabled-date="disabledPastDates" :disabled-time="disabledPastTime" :editable="false"
                                placeholder="VD: 20/02/2026 15:00" />
                        </div>
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-1">Thời lượng (Tiếng) *</label>
                            <el-input-number v-model="infoForm.duration" :min="0.5" :step="0.5" class="!w-full"
                                size="large" :disabled="!isEditable" controls-position="right" />
                        </div>
                    </div>

                    <div>
                        <div class="flex justify-between items-center mb-1">
                            <label class="block text-sm font-medium text-gray-700">Trợ giảng (Quản lý Kỹ thuật)
                                *</label>
                            <el-tag v-if="workshop.operatorStatus === 'ACCEPTED'" type="success" size="small"
                                effect="light">Đã
                                nhận</el-tag>
                            <el-tag
                                v-else-if="workshop.operatorStatus === 'REJECTED' || workshop.operatorStatus === 'DECLINED'"
                                type="danger" size="small" effect="light">Từ chối</el-tag>
                            <el-tag v-else-if="workshop.operatorStatus === 'PENDING'" type="warning" size="small"
                                effect="light">Đang chờ</el-tag>
                        </div>
                        <el-select v-model="infoForm.operatorId" placeholder="Chọn nhân viên hỗ trợ" class="!w-full"
                            size="large" clearable filterable :disabled="!isEditable">
                            <template #prefix>
                                <Headset class="w-4 h-4 text-gray-400" />
                            </template>
                            <el-option v-for="op in operators" :key="op.id" :label="op.fullName || op.email"
                                :value="op.id">
                                <span style="float: left">{{ op.fullName || op.email }}</span>
                                <span style="float: right; color: #8492a6; font-size: 13px">{{ op.email }}</span>
                            </el-option>
                        </el-select>
                        <div v-if="workshop.operatorStatus === 'REJECTED' || workshop.operatorStatus === 'DECLINED'"
                            class="text-xs text-red-500 mt-1 font-medium animate-pulse">
                            ⚠️ Trợ giảng cũ đã từ chối. Vui lòng chọn người mới và lưu lại!
                        </div>
                    </div>

                    <div>
                        <div class="flex justify-between items-center mb-1">
                            <label class="block text-sm font-medium text-gray-700">Link Google Meet / Zoom</label>
                            <div v-if="isEditable" class="flex gap-2">
                                
                                <el-tooltip
                                    :content="!canGenerateMeet ? 'Chờ Giảng viên và Trợ giảng xác nhận để tạo link' : 'Tạo link Google Meet tự động'"
                                    placement="top"
                                >
                                    <span>
                                        <button @click.prevent="generateRealMeetLink" :disabled="isGeneratingMeet || !canGenerateMeet"
                                            class="text-xs flex items-center gap-1 font-medium transition disabled:opacity-50"
                                            :class="canGenerateMeet ? 'text-emerald-600 hover:text-emerald-800' : 'text-gray-400 cursor-not-allowed'">
                                            <Wand2 class="w-3 h-3" /> {{ isGeneratingMeet ? 'Đang tạo...' : 'Tạo tự động' }}
                                        </button>
                                    </span>
                                </el-tooltip>
                                
                            </div>
                        </div>
                        <el-input v-model="infoForm.meetingUrl" size="large" :disabled="!isEditable"
                            placeholder="Nhập thủ công hoặc tạo tự động...">
                            <template #prefix><Video class="w-4 h-4 text-gray-500" /></template>
                        </el-input>
                    </div>

                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Giá vé tham dự (VNĐ)</label>
                        <el-input-number v-model="infoForm.price" :min="0" :step="50000" class="!w-full" size="large"
                            :disabled="!isEditable" />
                    </div>

                    <div class="p-3 bg-indigo-50/50 rounded-lg border border-indigo-100">
                        <label class="block text-sm font-medium text-indigo-700 mb-1">Form Đánh Giá Workshop</label>
                        <el-select v-model="infoForm.feedbackFormId" placeholder="Chọn form đánh giá" class="!w-full"
                            size="large" clearable :disabled="!isEditable">
                            <el-option v-for="f in workshopFeedbackForms" :key="f.id" :label="f.name" :value="f.id" />
                        </el-select>
                    </div>

                    <button v-permission="'WORKSHOP_MANAGE'" v-if="isEditable" @click="saveInfo"
                class="mt-2 w-full py-3 bg-blue-600 text-white font-bold rounded-lg hover:bg-blue-700 shadow-md shadow-blue-200 transition flex justify-center gap-2">
                <Save class="w-4 h-4" /> LƯU THÔNG TIN & MỜI TRỢ GIẢNG
            </button>
                </div>
            </div>

            <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100 relative overflow-hidden">
                <div v-if="!isEditable" class="absolute inset-0 bg-gray-50/30 z-10 pointer-events-none"></div>

                <h3 class="font-bold text-lg mb-4 flex items-center gap-2 text-purple-600">
                    <Users class="w-5 h-5" /> Cấu Hình Phễu (Rules)
                </h3>
                <div class="space-y-4">
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Link nhóm Zalo (Giữ chân)</label>
                        <el-input v-model="rulesForm.zaloGroupLink" placeholder="https://zalo.me/g/..." size="large"
                            :disabled="!isEditable">
                            <template #prefix>
                                <IconLink class="w-4 h-4" />
                            </template>
                        </el-input>
                    </div>

                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-1">Max Participants</label>
                            <el-input-number v-model="rulesForm.maxParticipants" :min="1" class="!w-full" size="large"
                                :disabled="!isEditable" />
                        </div>
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-1">Khối lớp mục tiêu</label>
                            <el-select v-model="rulesForm.targetStudentGrades" multiple placeholder="Chọn khối"
                                size="large" class="!w-full" :disabled="!isEditable">
                                <el-option v-for="g in gradeOptions" :key="g" :label="'Lớp ' + g" :value="g" />
                            </el-select>
                        </div>
                    </div>

                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Link chuyển đổi (CTA)</label>
                        <el-input v-model="rulesForm.conversionCtaLink" placeholder="Link bán hàng cuối phễu..."
                            size="large" :disabled="!isEditable" />
                    </div>

                    <button v-permission="'WORKSHOP_MANAGE'" v-if="isEditable" @click="saveRules"
                class="mt-2 w-full py-2 bg-purple-50 text-purple-600 font-bold rounded hover:bg-purple-100 transition flex justify-center gap-2">
                <Save class="w-4 h-4" /> Lưu Quy Tắc
            </button>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* Không cần thay đổi gì thêm ở style */
</style>
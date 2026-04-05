<script setup lang="ts">
import { ref, reactive, watch, computed } from 'vue';
import { ElDialog, ElMessage, ElTimePicker, ElInputNumber } from 'element-plus';
import {
    Calendar as CalendarIcon, Trash2, Video, Clock, DollarSign, CalendarDays, Layers, Wand2, Copy, Link as LinkIcon
} from "lucide-vue-next";
import { DateFormatter, getLocalTimeZone, parseDate, today, CalendarDate } from '@internationalized/date';
import BaseButton from "@/shared/components/base/BaseButton.vue";
import CoachingDatePickerDialog from './CoachingDatePickerDialog.vue';
import request from "@/shared/services/request";
import { useCoachingStore, type CoachingSession } from "@/modules/class_service_management/stores/coaching.store";

const store = useCoachingStore();
const slotLoadingStates = ref<Record<number, boolean>>({});
const props = defineProps<{ modelValue: boolean; sessionData?: CoachingSession; }>();
const emit = defineEmits<{ (e: 'update:modelValue', val: boolean): void; (e: 'success'): void; }>();

interface SlotUiItem { date: string; startHour: string; endHour: string; topic: string; meetingLink: string; }

const scheduleForm = reactive({
    id: 0, courseStartDate: "", courseStartHour: "08:00", courseEndDate: "", courseEndHour: "17:00", meetingLink: "", googleEventId: "", cost: 0, slots: [] as SlotUiItem[]
});

const df = new DateFormatter('vi-VN', { dateStyle: 'full' });
const showPicker = ref(false);
const pickerTarget = ref<'COURSE_START' | 'COURSE_END' | 'SLOT'>('COURSE_START');
const currentSlotIndex = ref(-1);
const pickerMinDate = ref<CalendarDate | undefined>();
const pickerMaxDate = ref<CalendarDate | undefined>();
const pickerInitialDate = ref<string>("");
const isGeneratingMeet = ref(false);


// --- API TẠO LỊCH & MEET ---
const generateSlotMeetLink = async (index: number) => {
    if (!canGenerateMeet.value) {
        return ElMessage.warning("Cần có xác nhận từ Trợ giảng VÀ Học viên đã thanh toán mới có thể tạo link!");
    }
    slotLoadingStates.value[index] = true;
    try {
        const payload = {
            operatorId: (props.sessionData as any)?.operatorId || null,
            title: `Buổi ${index + 1}: ` + (props.sessionData?.title || 'Coaching')
        };
        const res = await request.post<any, any>('/integrations/generate-meet', payload);
        if (res.code === 1000 && res.result && scheduleForm.slots[index]) {
            scheduleForm.slots[index].meetingLink = res.result;
            ElMessage.success(`Đã tạo lịch & link riêng cho buổi số ${index + 1}`);
        } else ElMessage.error("Không tạo được link.");
    } catch (e: any) {
        const msg = e.response?.data?.message || "Lỗi hệ thống, vui lòng thử lại sau.";
        ElMessage.error("Lỗi: " + msg);
    } finally { slotLoadingStates.value[index] = false; }
};

const generateRealMeetLink = async () => {
    if (!canGenerateMeet.value) {
        return ElMessage.warning("Cần có xác nhận từ Trợ giảng VÀ Học viên đã thanh toán mới có thể tạo lịch!");
    }
    isGeneratingMeet.value = true;
    try {
        const payload = {
            operatorId: (props.sessionData as any)?.operatorId || null,
            title: props.sessionData?.title || 'Lớp Coaching'
        };

        const res = await request.post<any, any>('/integrations/generate-meet', payload);
        if (res.code === 1000 && res.result) {
            scheduleForm.meetingLink = res.result.link || res.result;
            scheduleForm.googleEventId = res.result.eventId || res.result.googleEventId || "";

            ElMessage.success("Đã tạo Lịch trên Google Calendar thành công!");
            syncLinkToSlots();
        } else ElMessage.error(res.message || "Không lấy được link.");
    } catch (e: any) {
        ElMessage.error("Lỗi tạo Lịch: " + (e.response?.data?.message || "Vui lòng kết nối Google trước."));
    }
    finally { isGeneratingMeet.value = false; }
};

const canGenerateMeet = computed(() => {
    if (!props.sessionData) return false;
    return props.sessionData.operatorStatus === 'ACCEPTED' && props.sessionData.isPaid === true;
});

const syncLinkToSlots = () => {
    if (!scheduleForm.meetingLink?.trim() || scheduleForm.slots.length === 0) return;
    scheduleForm.slots.forEach(slot => { slot.meetingLink = scheduleForm.meetingLink; });
};

watch(() => props.modelValue, (val) => {
    if (val && props.sessionData) {
        const row = props.sessionData as any;
        scheduleForm.id = row.id || 0;
        scheduleForm.meetingLink = row.meetingLink || "";
        scheduleForm.cost = row.cost || 0;
        if (row.startTime) { const [d, t] = row.startTime.split('T'); scheduleForm.courseStartDate = d; scheduleForm.courseStartHour = t?.slice(0, 5) || "08:00"; }
        else { scheduleForm.courseStartDate = ""; scheduleForm.courseStartHour = "08:00"; }
        if (row.endTime) { const [d, t] = row.endTime.split('T'); scheduleForm.courseEndDate = d; scheduleForm.courseEndHour = t?.slice(0, 5) || "17:00"; }
        else { scheduleForm.courseEndDate = ""; scheduleForm.courseEndHour = "17:00"; }
        if (row.slots && Array.isArray(row.slots)) {
            scheduleForm.slots = row.slots.map((s: any) => ({
                date: s.startTime?.split('T')[0] || "",
                startHour: s.startTime?.split('T')[1]?.slice(0, 5) || "08:00",
                endHour: s.endTime?.split('T')[1]?.slice(0, 5) || "10:00",
                topic: s.topic || "",
                meetingLink: s.meetingLink || ""
            }));
        } else { scheduleForm.slots = []; }
    }
});

const addSlot = () => scheduleForm.slots.push({ date: "", startHour: "08:00", endHour: "10:00", topic: "", meetingLink: "" });
const removeSlot = (index: number) => scheduleForm.slots.splice(index, 1);

const openDatePicker = (target: 'COURSE_START' | 'COURSE_END' | 'SLOT', slotIndex: number = -1) => {
    pickerTarget.value = target; currentSlotIndex.value = slotIndex;
    if (target === 'COURSE_START') pickerInitialDate.value = scheduleForm.courseStartDate;
    else if (target === 'COURSE_END') pickerInitialDate.value = scheduleForm.courseEndDate;
    else if (target === 'SLOT') pickerInitialDate.value = scheduleForm.slots[slotIndex]?.date ?? "";
    const todayDate = today(getLocalTimeZone());
    if (target === 'SLOT') {
        if (!scheduleForm.courseStartDate || !scheduleForm.courseEndDate) { ElMessage.warning("Vui lòng chọn thời gian toàn khóa trước!"); return; }
        pickerMinDate.value = parseDate(scheduleForm.courseStartDate); pickerMaxDate.value = parseDate(scheduleForm.courseEndDate);
    } else { pickerMinDate.value = todayDate; pickerMaxDate.value = undefined; }
    showPicker.value = true;
};

const onDateSelected = (dateStr: string) => {
    if (pickerTarget.value === 'COURSE_START') { scheduleForm.courseStartDate = dateStr; if (scheduleForm.courseEndDate && scheduleForm.courseEndDate < dateStr) scheduleForm.courseEndDate = ""; }
    else if (pickerTarget.value === 'COURSE_END') { if (scheduleForm.courseStartDate && dateStr < scheduleForm.courseStartDate) return ElMessage.error("Ngày kết thúc < Ngày bắt đầu"); scheduleForm.courseEndDate = dateStr; }
    else if (pickerTarget.value === 'SLOT') { const slot = scheduleForm.slots[currentSlotIndex.value]; if (slot) slot.date = dateStr; }
};

const validateConflicts = () => {
    const slots = scheduleForm.slots;
    const slotsByDate: Record<string, SlotUiItem[]> = {};
    for (let i = 0; i < slots.length; i++) {
        const s = slots[i];
        if (!s || !s.date) continue;
        if (!slotsByDate[s.date]) slotsByDate[s.date] = [];
        slotsByDate[s.date]!.push(s);
    }
    for (const date in slotsByDate) {
        const daySlots = slotsByDate[date];
        if (!daySlots) continue;
        daySlots.sort((a, b) => a.startHour.localeCompare(b.startHour));
        for (let i = 0; i < daySlots.length - 1; i++) {
            const current = daySlots[i];
            const next = daySlots[i + 1];
            if (current && next && next.startHour < current.endHour) {
                ElMessage.error(`Trùng lịch ngày ${new Date(date).toLocaleDateString('vi-VN')}: ${current.startHour}-${current.endHour} trùng với ${next.startHour}-${next.endHour}`);
                return false;
            }
        }
    }
    return true;
};

const validateSlotConstraints = (courseStart: Date, courseEnd: Date) => {
    const slots = scheduleForm.slots;
    for (let i = 0; i < slots.length; i++) {
        const s = slots[i];
        if (!s) continue;
        if (!s.topic || s.topic.trim() === '') { ElMessage.error(`Buổi học số ${i + 1}: Vui lòng nhập nội dung buổi học.`); return false; }
        if (s.date && s.startHour && s.endHour) {
            if (s.startHour >= s.endHour) { ElMessage.error(`Lỗi tại buổi số ${i + 1}: Giờ kết thúc phải lớn hơn giờ bắt đầu!`); return false; }
            const slotStartTime = new Date(`${s.date}T${s.startHour}:00`);
            const slotEndTime = new Date(`${s.date}T${s.endHour}:00`);
            if (slotStartTime < courseStart) { ElMessage.error(`Lỗi tại buổi số ${i + 1}: Giờ bắt đầu sớm hơn thời gian bắt đầu khóa học!`); return false; }
            if (slotEndTime > courseEnd) { ElMessage.error(`Lỗi tại buổi số ${i + 1}: Giờ kết thúc vượt quá thời gian kết thúc khóa học!`); return false; }
        }
    }
    return true;
};

const handleScheduleSubmit = async () => {
    // 🔥 BỔ SUNG VALIDATE: Bắt buộc phải có ít nhất 1 buổi học
    if (scheduleForm.slots.length === 0) {
        return ElMessage.error("Vui lòng thêm ít nhất 1 buổi học trước khi lưu!");
    }

    if (!scheduleForm.courseStartDate || !scheduleForm.courseEndDate) return ElMessage.error("Thiếu thời gian toàn khóa");
    const fullStartTimeStr = `${scheduleForm.courseStartDate}T${scheduleForm.courseStartHour}:00`;
    const fullEndTimeStr = `${scheduleForm.courseEndDate}T${scheduleForm.courseEndHour}:00`;
    const fullStartTime = new Date(fullStartTimeStr);
    const fullEndTime = new Date(fullEndTimeStr);

    if (fullStartTime >= fullEndTime) return ElMessage.error("Thời gian toàn khóa không hợp lệ (Bắt đầu phải trước Kết thúc)");
    if (!validateConflicts()) return;
    if (!validateSlotConstraints(fullStartTime, fullEndTime)) return;

    if (scheduleForm.meetingLink) {
        scheduleForm.slots.forEach(s => { if (!s.meetingLink) s.meetingLink = scheduleForm.meetingLink; });
    }

    const payloadSlots = scheduleForm.slots.map(slot => {
        if (!slot.date || !slot.startHour || !slot.endHour) return null;
        return { startTime: `${slot.date}T${slot.startHour}:00`, endTime: `${slot.date}T${slot.endHour}:00`, topic: slot.topic, meetingLink: slot.meetingLink };
    }).filter(Boolean);

    // 🔥 BẢO VỆ LỚP 2: Đề phòng các slot trống bị filter(Boolean) lọc mất sạch
    if (payloadSlots.length === 0) {
        return ElMessage.error("Vui lòng nhập đầy đủ ngày và giờ cho buổi học!");
    }

    const success = await store.saveSchedule(scheduleForm.id, {
        startTime: fullStartTimeStr,
        endTime: fullEndTimeStr,
        meetingLink: scheduleForm.meetingLink,
        googleEventId: scheduleForm.googleEventId,
        cost: scheduleForm.cost,
        slots: payloadSlots
    });

    if (success) {
        emit('update:modelValue', false);
        emit('success');
    }
};
</script>

<template>
    <ElDialog :model-value="modelValue" @update:model-value="(val) => emit('update:modelValue', val)" width="950px"
        top="5vh" append-to-body class="coaching-schedule-modal">
        <template #header>
            <div class="flex items-center gap-3 text-lg font-bold text-gray-800">
                <div class="bg-orange-100 text-orange-600 p-2 rounded-lg">
                    <CalendarDays class="w-5 h-5" />
                </div>
                <span>Xếp lịch & Thanh toán</span>
            </div>
        </template>

        <div class="py-4 px-2 max-h-[75vh] overflow-y-auto space-y-6">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm relative overflow-hidden group">
                    <div class="absolute top-0 left-0 w-1 h-full bg-blue-500"></div>
                    <h3 class="font-bold text-gray-800 mb-4 text-sm uppercase tracking-wide flex items-center gap-2">
                        <Clock class="w-4 h-4 text-blue-500" /> Thời gian khóa học
                    </h3>
                    <div class="space-y-4">
                        <div class="flex flex-col gap-1.5">
                            <label class="text-xs font-semibold text-gray-500">Ngày bắt đầu</label>
                            <div class="grid grid-cols-5 gap-2">
                                <div @click="openDatePicker('COURSE_START')"
                                    class="col-span-3 border border-gray-200 p-2.5 rounded-lg bg-gray-50 text-sm cursor-pointer hover:border-blue-400 hover:bg-white transition-all flex items-center gap-2">
                                    <CalendarIcon class="w-4 h-4 text-gray-400" /><span
                                        class="font-medium text-gray-900" v-if="scheduleForm.courseStartDate">{{
                                            df.format(parseDate(scheduleForm.courseStartDate).toDate(getLocalTimeZone()))
                                        }}</span><span v-else class="text-gray-400 italic">Chọn ngày...</span>
                                </div>
                                <div class="col-span-2">
                                    <ElTimePicker v-model="scheduleForm.courseStartHour" format="HH:mm"
                                        value-format="HH:mm" placeholder="Giờ" class="!w-full" size="large" />
                                </div>
                            </div>
                        </div>
                        <div class="flex flex-col gap-1.5">
                            <label class="text-xs font-semibold text-gray-500">Ngày kết thúc</label>
                            <div class="grid grid-cols-5 gap-2">
                                <div @click="openDatePicker('COURSE_END')"
                                    class="col-span-3 border border-gray-200 p-2.5 rounded-lg bg-gray-50 text-sm cursor-pointer hover:border-blue-400 hover:bg-white transition-all flex items-center gap-2">
                                    <CalendarIcon class="w-4 h-4 text-gray-400" /><span
                                        class="font-medium text-gray-900" v-if="scheduleForm.courseEndDate">{{
                                            df.format(parseDate(scheduleForm.courseEndDate).toDate(getLocalTimeZone()))
                                        }}</span><span v-else class="text-gray-400 italic">Chọn ngày...</span>
                                </div>
                                <div class="col-span-2">
                                    <ElTimePicker v-model="scheduleForm.courseEndHour" format="HH:mm"
                                        value-format="HH:mm" placeholder="Giờ" class="!w-full" size="large" />
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm relative overflow-hidden">
                    <div class="absolute top-0 left-0 w-1 h-full bg-emerald-500"></div>
                    <h3 class="font-bold text-gray-800 mb-4 text-sm uppercase tracking-wide flex items-center gap-2">
                        <DollarSign class="w-4 h-4 text-emerald-500" /> Tài chính & Online
                    </h3>
                    <div class="space-y-5">
                        <div>
                            <label class="block text-xs font-semibold text-gray-500 mb-1.5">Tổng học phí (VNĐ)</label>
                            <ElInputNumber v-model="scheduleForm.cost" :min="0" :step="50000" controls-position="right"
                                class="!w-full" size="large" />
                        </div>

                        <div>
                            <label class="block text-xs font-semibold text-gray-500 mb-1.5">Link Meeting chung</label>
                            <div class="flex gap-2 mb-2">
                                <div class="relative flex-1">
                                    <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                        <Video class="w-4 h-4 text-emerald-600" />
                                    </div>
                                    <input type="text" v-model="scheduleForm.meetingLink"
                                        placeholder="Bấm nút 'Tạo Meet' để lấy link..."
                                        class="w-full border border-gray-200 bg-gray-100 pl-10 p-2.5 rounded-lg text-sm outline-none focus:border-emerald-500 text-emerald-700 font-medium" />
                                </div>
                            </div>

                            <div class="flex gap-2 flex-wrap mt-3">
                               <el-tooltip
                                    :content="!canGenerateMeet ? 'Chờ Trợ giảng nhận và Học viên thanh toán' : 'Tạo Lịch trên Calendar & Mời Trợ giảng'"
                                    placement="top"
                                >
                                    <span class="flex-1 flex">
                                        <BaseButton size="sm" variant="default" @click.prevent="generateRealMeetLink"
                                            :loading="isGeneratingMeet" :disabled="isGeneratingMeet || !canGenerateMeet"
                                            :class="`flex-1 w-full ${canGenerateMeet ? '!bg-emerald-600 hover:!bg-emerald-700 !text-white' : '!bg-gray-300 !text-gray-500 cursor-not-allowed !border-transparent'}`">
                                            <Wand2 class="w-3.5 h-3.5 mr-1.5" />
                                            {{ isGeneratingMeet ? 'Đang xử lý...' : 'Tạo Lịch & Mời Trợ Giảng' }}
                                        </BaseButton>
                                    </span>
                                </el-tooltip>

                                <BaseButton size="sm" variant="outline" @click="syncLinkToSlots"
                                    class="!border-emerald-200 !text-emerald-700 hover:!bg-emerald-50">
                                    <Copy class="w-3.5 h-3.5 mr-1.5" /> Áp dụng
                                </BaseButton>
                            </div>
                        </div>

                        <div class="bg-blue-50/70 p-2.5 rounded-lg border border-blue-100 flex gap-2 items-start">
                            <div class="mt-1 w-1.5 h-1.5 rounded-full bg-blue-500 shrink-0"></div>
                            <span class="text-[11px] text-blue-800 leading-relaxed">
                                Hệ thống sẽ gửi email chứa Link và Sự kiện Lịch vào hộp thư của Trợ giảng để họ tham
                                gia.
                            </span>
                        </div>
                    </div>
                </div>
            </div>

            <div class="bg-gray-50/80 p-5 rounded-2xl border border-gray-200">
                <div class="flex justify-between items-center mb-5">
                    <h3 class="font-bold text-gray-800 flex items-center gap-2">
                        <Layers class="w-5 h-5 text-indigo-500" />
                        Chi tiết các buổi học
                        <span class="bg-indigo-100 text-indigo-700 text-xs px-2 py-0.5 rounded-full">{{
                            scheduleForm.slots.length }}</span>
                    </h3>
                    <BaseButton size="sm" variant="default" @click="addSlot"
                        class="!bg-indigo-600 hover:!bg-indigo-700 shadow-md shadow-indigo-200">
                        <Plus class="w-4 h-4 mr-1" /> Thêm buổi học
                    </BaseButton>
                </div>

                <div class="space-y-4">
                    <div v-for="(slot, index) in scheduleForm.slots" :key="index"
                        class="bg-white p-5 rounded-xl border border-gray-200 shadow-sm hover:shadow-md hover:border-indigo-300 transition-all relative group">

                        <button @click="removeSlot(index)"
                            class="absolute top-4 right-4 text-gray-300 hover:text-red-500 hover:bg-red-50 p-2 rounded-lg transition-all opacity-0 group-hover:opacity-100">
                            <Trash2 class="w-4 h-4" />
                        </button>

                        <div class="grid grid-cols-1 lg:grid-cols-12 gap-6">
                            <div class="lg:col-span-4 space-y-4 border-r border-gray-100 lg:pr-6">
                                <div>
                                    <label
                                        class="text-[11px] font-bold text-gray-400 uppercase block mb-1.5 tracking-wider">Ngày
                                        học</label>
                                    <div @click="openDatePicker('SLOT', index)"
                                        class="w-full border border-gray-200 p-2.5 rounded-lg text-sm cursor-pointer hover:border-indigo-400 hover:bg-indigo-50/30 transition-all flex items-center gap-2 bg-gray-50">
                                        <CalendarIcon class="w-4 h-4 text-indigo-500" />
                                        <span v-if="slot.date" class="font-bold text-gray-800">{{
                                            df.format(parseDate(slot.date).toDate(getLocalTimeZone())) }}</span>
                                        <span v-else class="text-gray-400 italic">Chọn ngày...</span>
                                    </div>
                                </div>
                                <div class="grid grid-cols-2 gap-3">
                                    <div>
                                        <label
                                            class="text-[11px] font-bold text-gray-400 uppercase block mb-1.5 tracking-wider">Từ
                                            giờ</label>
                                        <ElTimePicker v-model="slot.startHour" format="HH:mm" value-format="HH:mm"
                                            placeholder="08:00" class="!w-full" />
                                    </div>
                                    <div>
                                        <label
                                            class="text-[11px] font-bold text-gray-400 uppercase block mb-1.5 tracking-wider">Đến
                                            giờ</label>
                                        <ElTimePicker v-model="slot.endHour" format="HH:mm" value-format="HH:mm"
                                            placeholder="10:00" class="!w-full" />
                                    </div>
                                </div>
                            </div>

                            <div class="lg:col-span-8 space-y-4">
                                <div>
                                    <label
                                        class="text-[11px] font-bold text-gray-400 uppercase block mb-1.5 tracking-wider">Chủ
                                        đề / Nội dung <span class="text-red-500">*</span></label>
                                    <input type="text" v-model="slot.topic"
                                        class="w-full border border-gray-200 p-2.5 rounded-lg text-sm font-medium outline-none focus:border-indigo-500 focus:ring-2 focus:ring-indigo-100 transition-all"
                                        placeholder="VD: Giới thiệu Spring MVC..." />
                                </div>
                                <div>
                                    <label
                                        class="text-[11px] font-bold text-gray-400 uppercase block mb-1.5 tracking-wider">Link
                                        Google Meet (Buổi này)</label>
                                    <div class="flex gap-2">
                                        <div class="relative flex-1">
                                            <div
                                                class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                                <Video class="w-4 h-4 text-gray-400" />
                                            </div>
                                            <input type="text" v-model="slot.meetingLink"
                                                placeholder="Sẽ tự động điền link chung..."
                                                class="w-full border border-gray-200 pl-10 p-2.5 rounded-lg text-sm outline-none focus:border-indigo-500 text-gray-700 bg-gray-50" />
                                        </div>
                                        <el-tooltip
                                            :content="!canGenerateMeet ? 'Chờ Trợ giảng nhận và Học viên thanh toán' : 'Tạo link riêng chỉ cho buổi này'"
                                            placement="top"
                                        >
                                            <span>
                                                <BaseButton size="sm" variant="outline" @click.prevent="generateSlotMeetLink(index)"
                                                    :loading="slotLoadingStates[index]" :disabled="slotLoadingStates[index] || !canGenerateMeet"
                                                    :class="`!px-3 ${canGenerateMeet ? '!border-indigo-200 !text-indigo-600 hover:!bg-indigo-50' : '!border-gray-200 !text-gray-400 !bg-gray-100 cursor-not-allowed'}`">
                                                    <span v-if="!slotLoadingStates[index]">
                                                        <Wand2 class="w-4 h-4" />
                                                    </span>
                                                </BaseButton>
                                            </span>
                                        </el-tooltip>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <template #footer>
            <div class="flex justify-end gap-3 pt-2">
                <BaseButton variant="outline" @click="emit('update:modelValue', false)" class="!px-6">Hủy bỏ
                </BaseButton>
                <BaseButton 
                    v-permission="'COACHING_MANAGE_SCHEDULE'"
                    variant="default" @click="handleScheduleSubmit"
                    class="!bg-orange-600 hover:!bg-orange-700 !text-white shadow-md shadow-orange-200 !px-6">
                    Lưu Lịch & Cập nhật
                </BaseButton>
            </div>
        </template>
    </ElDialog>
    <CoachingDatePickerDialog v-model="showPicker" :initial-date="pickerInitialDate" :min-date="pickerMinDate"
        :max-date="pickerMaxDate" @confirm="onDateSelected" />
</template>

<style scoped>
:deep(.coaching-schedule-modal) {
    @apply rounded-2xl overflow-hidden;
}

:deep(.el-dialog__header) {
    @apply py-5 px-6 border-b border-gray-100 bg-white;
    margin-right: 0 !important;
}

:deep(.el-dialog__body) {
    @apply bg-white;
}

:deep(.el-dialog__footer) {
    @apply py-4 px-6 border-t border-gray-100 bg-gray-50/50;
}
</style>
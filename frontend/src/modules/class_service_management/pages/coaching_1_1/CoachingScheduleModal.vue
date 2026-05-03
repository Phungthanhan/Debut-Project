<script setup lang="ts">
import { ref, reactive, watch, computed } from 'vue';
import { ElDialog, ElMessage, ElTimePicker, ElInputNumber } from 'element-plus';
import moment from "moment";
import { Calendar as CalendarIcon, Trash2, Video, Clock, DollarSign, CalendarDays, Layers, Wand2, Copy, Plus } from "lucide-vue-next";
import { DateFormatter, getLocalTimeZone, parseDate, today, CalendarDate } from '@internationalized/date';
import BaseButton from "@/shared/components/base/BaseButton.vue";
import CoachingDatePickerDialog from './CoachingDatePickerDialog.vue';
import request from "@/shared/services/request";
import { useCoachingStore, type CoachingSession } from "@/modules/class_service_management/stores/coaching.store";

const store = useCoachingStore();
const slotLoadingStates = ref<Record<number, boolean>>({});
const props = defineProps<{ modelValue: boolean; sessionData?: CoachingSession; }>();
const emit = defineEmits<{ (e: 'update:modelValue', val: boolean): void; (e: 'success'): void; }>();
const isLocked = computed(() => !!props.sessionData?.isPaid);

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
const scheduleFormRef = ref();

const urlValidator = (rule: any, value: any, callback: any) => {
    if (!value || String(value).trim() === '') return callback();
    const strVal = String(value).trim();
    if (strVal.length < 3) return callback(new Error("Link phải >= 3 ký tự!"));
    if (strVal.length > 255) return callback(new Error("Link không vượt quá 255 ký tự!"));
    if (/[<>]/.test(strVal)) return callback(new Error("Không được chứa ký tự đặc biệt (<, >)!"));
    const urlPattern = /^(https?:\/\/)?([\da-z\.-]+)\.([a-z\.]{2,6})([\/\w \.-]*)*\/?$/;
    if (!urlPattern.test(strVal)) return callback(new Error("Không đúng định dạng URL!"));
    callback();
};

const scheduleRules = reactive({
    cost: [
        { required: true, message: 'Vui lòng nhập học phí', trigger: 'blur' },
        { type: 'number', min: 0, max: 100000000, message: 'Học phí từ 0 đến 100.000.000 VNĐ', trigger: 'blur' }
    ],
    meetingLink: [{ validator: urlValidator, trigger: 'blur' }]
});
const slotTopicRules = [
    { required: true, message: "Vui lòng nhập chủ đề!", trigger: "blur" },
    { min: 3, message: "Tối thiểu 3 ký tự!", trigger: "blur" },
    { max: 150, message: "Tối đa 150 ký tự!", trigger: "blur" },
    { pattern: /^[\p{L}0-9\s]+$/u, message: "Không chứa ký tự đặc biệt!", trigger: "blur" }
];
const slotLinkRules = [{ validator: urlValidator, trigger: 'blur' }];

const generateSlotMeetLink = async (index: number) => {
    if (!canGenerateMeet.value) { 
        return ElMessage.warning("Cần có xác nhận từ Trợ giảng VÀ Học viên đã thanh toán mới có thể tạo link!"); 
    }
       
    const slot = scheduleForm.slots[index];
    if (!slot) {
        return ElMessage.error("Không tìm thấy thông tin buổi học!");
    }

    if (!slot.date || !slot.startHour || !slot.endHour) {
        return ElMessage.warning("Vui lòng chọn đầy đủ ngày và giờ cho buổi học này trước khi tạo Meet!");
    }

    slotLoadingStates.value[index] = true;
    try {
        const payload = { 
            operatorId: (props.sessionData as any)?.operatorId || null, 
            title: `Buổi ${index + 1}: ` + (props.sessionData?.title || 'Coaching'),
            startTime: moment(`${slot.date}T${slot.startHour}:00`).format("YYYY-MM-DDTHH:mm:ss"),
            endTime: moment(`${slot.date}T${slot.endHour}:00`).format("YYYY-MM-DDTHH:mm:ss")
        };

        const res = await request.post<any, any>('/integrations/generate-meet', payload);
        
        if (res.code === 1000 && res.result) {
            slot.meetingLink = res.result.link || res.result; 
            
            ElMessage.success(`Đã tạo lịch & link riêng cho buổi số ${index + 1}`);
        } else {
            ElMessage.error("Không tạo được link.");
        }
    } catch (e: any) { 
        ElMessage.error("Lỗi: " + (e.response?.data?.message || "Vui lòng thử lại sau.")); 
    } finally { 
        slotLoadingStates.value[index] = false; 
    }
};

const generateRealMeetLink = async () => {
    if (!canGenerateMeet.value) { 
        return ElMessage.warning("Cần có xác nhận từ Trợ giảng VÀ Học viên đã thanh toán mới có thể tạo lịch!"); 
    }
    
    isGeneratingMeet.value = true;
    try {
        const payload = { 
            operatorId: (props.sessionData as any)?.operatorId || null, 
            title: props.sessionData?.title || 'Lớp Coaching',
            startTime: moment(`${scheduleForm.courseStartDate}T${scheduleForm.courseStartHour}:00`).format("YYYY-MM-DDTHH:mm:ss"),
            endTime: moment(`${scheduleForm.courseEndDate}T${scheduleForm.courseEndHour}:00`).format("YYYY-MM-DDTHH:mm:ss")
        };

        const res = await request.post<any, any>('/integrations/generate-meet', payload);
        
        if (res.code === 1000 && res.result) {
            scheduleForm.meetingLink = res.result.link || res.result;
            scheduleForm.googleEventId = res.result.eventId || res.result.googleEventId || "";
            ElMessage.success("Đã tạo Lịch trên Google Calendar thành công!");
            
        } else {
            ElMessage.error(res.message || "Không lấy được link.");
        }
    } catch (e: any) { 
        ElMessage.error("Lỗi tạo Lịch: " + (e.response?.data?.message || "Vui lòng kết nối Google trước.")); 
    } finally { 
        isGeneratingMeet.value = false; 
    }
};

const canGenerateMeet = computed(() => {
    if (!props.sessionData) return false;
    return props.sessionData.operatorStatus === 'ACCEPTED' && props.sessionData.isPaid === true;
});

const syncLinkToSlots = () => {
    if (!scheduleForm.meetingLink?.trim()) {
        return ElMessage.warning("Vui lòng nhập Link Meeting chung trước!");
    }
    
    if (scheduleForm.slots.length === 0) {
        return ElMessage.info("Chưa có buổi học nào để áp dụng.");
    }

    scheduleForm.slots.forEach(slot => { 
        slot.meetingLink = scheduleForm.meetingLink; 
    });

    ElMessage.success(`Đã áp dụng link chung cho toàn bộ ${scheduleForm.slots.length} buổi học.`);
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
                topic: s.topic || "", meetingLink: s.meetingLink || ""
            }));
        } else { scheduleForm.slots = []; }
        if (scheduleFormRef.value) scheduleFormRef.value.clearValidate();
    }
});

const isAlreadyScheduled = computed(() => {
    return props.sessionData && (props.sessionData as any).slots?.length > 0;
});

const MAX_SLOTS = 30;
const addSlot = () => {
    if (scheduleForm.slots.length >= MAX_SLOTS) { return ElMessage.warning(`Chỉ được phép tối đa ${MAX_SLOTS} buổi học!`); }
    scheduleForm.slots.push({ date: "", startHour: "08:00", endHour: "10:00", topic: "", meetingLink: "" });
};
const removeSlot = (index: number) => scheduleForm.slots.splice(index, 1);

const openDatePicker = (target: 'COURSE_START' | 'COURSE_END' | 'SLOT', slotIndex: number = -1) => {
    pickerTarget.value = target;
    currentSlotIndex.value = slotIndex;
    
    const todayDate = today(getLocalTimeZone());
    const maxLimit = todayDate.add({ months: 3 });

    if (target === 'COURSE_START') { 
        pickerMinDate.value = todayDate;
        pickerMaxDate.value = maxLimit;
        pickerInitialDate.value = scheduleForm.courseStartDate;
    }
    else if (target === 'COURSE_END') { 
        pickerMinDate.value = scheduleForm.courseStartDate ? parseDate(scheduleForm.courseStartDate) : todayDate;
        pickerMaxDate.value = maxLimit;
        pickerInitialDate.value = scheduleForm.courseEndDate; 
    }
    else if (target === 'SLOT') { 
        if (!scheduleForm.courseStartDate || !scheduleForm.courseEndDate) { return ElMessage.warning("Vui lòng chọn thời gian toàn khóa trước!"); }
        pickerMinDate.value = parseDate(scheduleForm.courseStartDate); 
        pickerMaxDate.value = parseDate(scheduleForm.courseEndDate);
        pickerInitialDate.value = scheduleForm.slots[slotIndex]?.date ?? "";
    }
    showPicker.value = true;
};

const onDateSelected = (dateStr: string) => {
    if (pickerTarget.value === 'COURSE_START') { scheduleForm.courseStartDate = dateStr;
    if (scheduleForm.courseEndDate && scheduleForm.courseEndDate < dateStr) scheduleForm.courseEndDate = ""; }
    else if (pickerTarget.value === 'COURSE_END') { if (scheduleForm.courseStartDate && dateStr < scheduleForm.courseStartDate) return ElMessage.error("Ngày kết thúc < Ngày bắt đầu");
    scheduleForm.courseEndDate = dateStr; }
    else if (pickerTarget.value === 'SLOT') { const slot = scheduleForm.slots[currentSlotIndex.value];
    if (slot) slot.date = dateStr; }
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
    const now = new Date();
    for (let i = 0; i < slots.length; i++) {
        const s = slots[i];
        if (!s) continue;
        if (s.date && s.startHour && s.endHour) {
            const slotStartTime = new Date(`${s.date}T${s.startHour}:00`);
            if (slotStartTime < now) { ElMessage.error(`Lỗi tại buổi số ${i + 1}: Không thể xếp lịch trong quá khứ!`); return false; }
            if (s.startHour >= s.endHour) { ElMessage.error(`Lỗi tại buổi số ${i + 1}: Giờ kết thúc phải > giờ bắt đầu!`); return false; }
            if (s.startHour < "06:00") { ElMessage.error(`Lỗi tại buổi số ${i + 1}: Không được xếp lịch trước 06:00!`); return false; }
            if (s.endHour > "22:00") { ElMessage.error(`Lỗi tại buổi số ${i + 1}: Không được kết thúc sau 22:00!`); return false; }
            const slotEndTime = new Date(`${s.date}T${s.endHour}:00`);
            if (slotStartTime < courseStart) { ElMessage.error(`Lỗi tại buổi số ${i + 1}: Sớm hơn thời gian bắt đầu khóa học!`); return false; }
            if (slotEndTime > courseEnd) { ElMessage.error(`Lỗi tại buổi số ${i + 1}: Vượt quá thời gian kết thúc khóa học!`); return false; }
        }
    }
    return true;
};

const handleScheduleSubmit = async () => {
    if (!scheduleFormRef.value) return;
    if (scheduleForm.slots.length === 0) { return ElMessage.error("Vui lòng thêm ít nhất 1 buổi học trước khi lưu!"); }
    if (!scheduleForm.courseStartDate || !scheduleForm.courseEndDate) return ElMessage.error("Thiếu thời gian toàn khóa");
    
    const fullStartTimeStr = `${scheduleForm.courseStartDate}T${scheduleForm.courseStartHour}:00`;
    const fullEndTimeStr = `${scheduleForm.courseEndDate}T${scheduleForm.courseEndHour}:00`;
    const fullStartTime = new Date(fullStartTimeStr);
    const fullEndTime = new Date(fullEndTimeStr);
    
    if (fullStartTime >= fullEndTime) return ElMessage.error("Thời gian toàn khóa không hợp lệ (Bắt đầu phải trước Kết thúc)");
    if (!validateConflicts()) return;
    if (!validateSlotConstraints(fullStartTime, fullEndTime)) return;

    if (!scheduleForm.meetingLink && canGenerateMeet.value) {
        ElMessage.info("Đang tự động tạo Link Google Meet...");
        await generateRealMeetLink(); 
    
    }

    if (scheduleForm.meetingLink) { 
        scheduleForm.slots.forEach(s => { 
            if (!s.meetingLink) s.meetingLink = scheduleForm.meetingLink; 
        });
    }

    const payloadSlots = scheduleForm.slots.map(slot => {
        if (!slot.date || !slot.startHour || !slot.endHour) return null;
        return { startTime: `${slot.date}T${slot.startHour}:00`, endTime: `${slot.date}T${slot.endHour}:00`, topic: slot.topic, meetingLink: slot.meetingLink };
    }).filter(Boolean);
    
    if (payloadSlots.length === 0) { return ElMessage.error("Vui lòng nhập đầy đủ ngày và giờ cho buổi học!"); }

    await scheduleFormRef.value.validate(async (valid: boolean) => {
        if (valid) {
            const currentOperatorId = (props.sessionData as any)?.operatorId || null;
            const currentInstructorId = (props.sessionData as any)?.instructorId || null;
            const success = await store.saveSchedule(scheduleForm.id, {
                startTime: fullStartTimeStr, endTime: fullEndTimeStr,
                meetingLink: scheduleForm.meetingLink, googleEventId: scheduleForm.googleEventId,
                cost: scheduleForm.cost, slots: payloadSlots, operatorId: currentOperatorId,
                instructorId: currentInstructorId
            });
            if (success) { emit('update:modelValue', false); emit('success'); }
        } else {
            ElMessage.warning("Vui lòng kiểm tra lại các trường bị báo lỗi màu đỏ!");
        }
    });
};
</script>

<template>
    <ElDialog :model-value="modelValue" @update:model-value="(val) => emit('update:modelValue', val)" width="min(960px, 94vw)"
        top="4vh" append-to-body class="coaching-schedule-modal">
        <template #header>
            <div class="flex items-start gap-3">
                <div class="rounded-2xl bg-orange-100 p-2.5 text-orange-600">
                    <CalendarDays class="w-5 h-5" />
                </div>
                <div>
                    <div class="text-lg font-black text-slate-900">Xếp lịch & Thanh toán</div>
                    <p class="mt-1 text-sm font-medium text-slate-500">Thiết lập thời gian toàn khóa, học phí và từng buổi coaching.</p>
                </div>
            </div>
        </template>

        <el-form ref="scheduleFormRef" :model="scheduleForm" :rules="scheduleRules" label-position="top">
            <div class="schedule-scroll max-h-[75vh] space-y-6 overflow-y-auto px-1 py-4 sm:px-2">
                <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                    <div class="schedule-section-card border-blue-100">
                        <div class="absolute inset-x-0 top-0 h-1 bg-gradient-to-r from-blue-500 to-indigo-500"></div>
                        <h3 class="mb-5 flex items-center gap-2 text-sm font-black uppercase tracking-wide text-slate-800">
                            <Clock class="w-4 h-4 text-blue-500" /> Thời gian khóa học
                        </h3>
                        <div class="space-y-4">
                            <div class="flex flex-col gap-1.5">
                                <label class="field-label">Ngày bắt đầu</label>
                                <div class="grid grid-cols-1 gap-2 sm:grid-cols-5">
                                    <div @click="!isLocked && openDatePicker('COURSE_START')"
                                        class="date-trigger sm:col-span-3">
                                        <CalendarIcon class="w-4 h-4 text-blue-500" /><span
                                            class="font-semibold text-slate-900" v-if="scheduleForm.courseStartDate">{{
                                                df.format(parseDate(scheduleForm.courseStartDate).toDate(getLocalTimeZone()))
                                            }}</span><span v-else class="text-slate-400">Chọn ngày...</span>
                                    </div>
                                    <div class="sm:col-span-2">
                                        <ElTimePicker v-model="scheduleForm.courseStartHour" :disabled="isLocked" format="HH:mm"
                                            value-format="HH:mm" placeholder="Giờ" class="!w-full" size="large" />
                                    </div>
                                </div>
                            </div>
                            <div class="flex flex-col gap-1.5">
                                <label class="field-label">Ngày kết thúc</label>
                                <div class="grid grid-cols-1 gap-2 sm:grid-cols-5">
                                    <div @click="!isLocked && openDatePicker('COURSE_END')"
                                        class="date-trigger sm:col-span-3">
                                        <CalendarIcon class="w-4 h-4 text-blue-500" /><span
                                            class="font-semibold text-slate-900" v-if="scheduleForm.courseEndDate">{{
                                                df.format(parseDate(scheduleForm.courseEndDate).toDate(getLocalTimeZone()))
                                            }}</span><span v-else class="text-slate-400">Chọn ngày...</span>
                                    </div>
                                    <div class="sm:col-span-2">
                                        <ElTimePicker :disabled="isLocked" v-model="scheduleForm.courseEndHour" format="HH:mm"
                                            value-format="HH:mm" placeholder="Giờ" class="!w-full" size="large" />
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="schedule-section-card border-emerald-100">
                        <div class="absolute inset-x-0 top-0 h-1 bg-gradient-to-r from-emerald-500 to-teal-500"></div>
                        <h3 class="mb-5 flex items-center gap-2 text-sm font-black uppercase tracking-wide text-slate-800">
                            <DollarSign class="w-4 h-4 text-emerald-500" /> Tài chính & Online
                        </h3>
                        <div class="space-y-3">
                            <el-form-item prop="cost" class="!mb-0">
                                <template #label><span class="field-label">Tổng học phí (VNĐ)</span></template>
                            <ElInputNumber v-model="scheduleForm.cost" :disabled="isLocked || isAlreadyScheduled" :min="0" :step="50000" controls-position="right" class="!w-full" size="large" />
                            </el-form-item>

                            <el-form-item prop="meetingLink" class="!mb-0">
                                <template #label><span class="field-label">Link Meeting chung</span></template>
                                <div class="flex gap-2 w-full">
                                    <el-input v-model="scheduleForm.meetingLink" placeholder="Bấm tạo Meet để lấy link..." size="large" maxlength="255" clearable>
                                        <template #prefix><Video class="w-4 h-4 text-gray-500" /></template>
                                    </el-input>
                                </div>
                            </el-form-item>

                            <div class="flex gap-2 flex-wrap mt-2">
                                <el-tooltip :content="!canGenerateMeet ? 'Chờ Trợ giảng nhận và Học viên thanh toán' : 'Tạo Lịch trên Calendar & Mời Trợ giảng'" placement="top">
                                    <span class="flex-1 flex">
                                        <BaseButton size="sm" variant="default" @click.prevent="generateRealMeetLink"
                                            :loading="isGeneratingMeet" :disabled="isGeneratingMeet || !canGenerateMeet"
                                            :class="`flex-1 w-full ${canGenerateMeet ? '!bg-emerald-600 hover:!bg-emerald-700 !text-white' : '!bg-gray-300 !text-gray-500 cursor-not-allowed !border-transparent'}`">
                                            <Wand2 class="w-3.5 h-3.5 mr-1.5" /> {{ isGeneratingMeet ? 'Đang xử lý...' : 'Tạo Lịch & Mời Trợ Giảng' }}
                                        </BaseButton>
                                    </span>
                                </el-tooltip>
                                <BaseButton size="sm" variant="outline" @click.prevent="syncLinkToSlots" class="!border-emerald-200 !text-emerald-700 hover:!bg-emerald-50">
                                    <Copy class="w-3.5 h-3.5 mr-1.5" /> Áp dụng
                                </BaseButton>
                            </div>

                            <div class="mt-3 flex items-start gap-2 rounded-xl border border-blue-100 bg-blue-50/80 p-3">
                                <div class="mt-1.5 h-1.5 w-1.5 shrink-0 rounded-full bg-blue-500"></div>
                                <span class="text-xs leading-relaxed text-blue-800">Hệ thống sẽ gửi email chứa Link và Sự kiện Lịch vào hộp thư của Trợ giảng để họ tham gia.</span>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="rounded-3xl border border-indigo-100 bg-indigo-50/40 p-4 sm:p-5">
                    <div class="mb-5 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                        <h3 class="flex items-center gap-2 font-black text-slate-900">
                            <Layers class="w-5 h-5 text-indigo-500" /> Chi tiết các buổi học
                            <span class="bg-indigo-100 text-indigo-700 text-xs px-2 py-0.5 rounded-full">{{ scheduleForm.slots.length }}</span>
                        </h3>
                        <BaseButton size="sm" variant="default" v-if="!isLocked" @click.prevent="addSlot" class="!bg-indigo-600 hover:!bg-indigo-700 shadow-md shadow-indigo-200">
                            <Plus class="w-4 h-4 mr-1" /> Thêm buổi học
                        </BaseButton>
                    </div>

                    <el-empty v-if="scheduleForm.slots.length === 0" description="Chưa có buổi học nào" :image-size="110" class="rounded-2xl bg-white py-8">
                        <template #extra>
                            <BaseButton size="sm" variant="default" @click.prevent="addSlot" class="!bg-indigo-600 hover:!bg-indigo-700">
                                <Plus class="w-4 h-4 mr-1" /> Thêm buổi đầu tiên
                            </BaseButton>
                        </template>
                    </el-empty>

                    <div v-else class="space-y-4">
                        <div v-for="(slot, index) in scheduleForm.slots" :key="index"
                            class="group relative rounded-2xl border border-white bg-white p-4 shadow-sm transition-all hover:-translate-y-0.5 hover:border-indigo-200 hover:shadow-lg hover:shadow-indigo-100/70 sm:p-5">
                            
                            <button v-if="!isLocked" @click.prevent="removeSlot(index)"
                                class="absolute right-4 top-4 z-10 rounded-xl p-2 text-slate-300 opacity-100 transition-all hover:bg-red-50 hover:text-red-500 sm:opacity-0 sm:group-hover:opacity-100">
                                <Trash2 class="w-4 h-4" />
                            </button>

                            <div class="grid grid-cols-1 lg:grid-cols-12 gap-6">
                                <div class="space-y-4 lg:col-span-4 lg:border-r lg:border-slate-100 lg:pr-6">
                                    <div class="inline-flex rounded-full bg-indigo-50 px-3 py-1 text-xs font-black text-indigo-700">
                                        Buổi {{ index + 1 }}
                                    </div>
                                    <div>
                                        <label class="field-label">Ngày học</label>
                                        <div @click="!isLocked && openDatePicker('SLOT', index)"
                                            class="date-trigger bg-slate-50 hover:border-indigo-400 hover:bg-indigo-50/40">
                                            <CalendarIcon class="w-4 h-4 text-indigo-500" />
                                            <span v-if="slot.date" class="font-bold text-slate-800">{{ df.format(parseDate(slot.date).toDate(getLocalTimeZone())) }}</span>
                                            <span v-else class="text-slate-400">Chọn ngày...</span>
                                        </div>
                                    </div>
                                    <div class="grid grid-cols-2 gap-3">
                                        <div>
                                            <label class="field-label">Từ giờ</label>
                                            <ElTimePicker :disabled="isLocked" v-model="slot.startHour" format="HH:mm" value-format="HH:mm" placeholder="08:00" class="!w-full" />
                                        </div>
                                        <div>
                                            <label class="field-label">Đến giờ</label>
                                            <ElTimePicker :disabled="isLocked" v-model="slot.endHour" format="HH:mm" value-format="HH:mm" placeholder="10:00" class="!w-full" />
                                        </div>
                                    </div>
                                </div>

                                <div class="lg:col-span-8 space-y-2">
                                    <el-form-item :prop="'slots.' + index + '.topic'" :rules="slotTopicRules" class="!mb-2">
                                        <template #label><span class="field-label">Chủ đề / Nội dung </span></template>
                                        <el-input :disabled="isLocked" v-model="slot.topic" placeholder="VD: Giới thiệu Spring MVC..." maxlength="150" show-word-limit />
                                    </el-form-item>

                                    <el-form-item :prop="'slots.' + index + '.meetingLink'" :rules="slotLinkRules" class="!mb-0">
                                        <template #label><span class="field-label">Link Google Meet (Buổi này)</span></template>
                                        <div class="flex w-full flex-col gap-2 sm:flex-row">
                                            <el-input v-model="slot.meetingLink" placeholder="Tự động điền chung..." maxlength="255" class="flex-1">
                                                <template #prefix><Video class="w-4 h-4 text-gray-400" /></template>
                                            </el-input>
                                            <el-tooltip :content="!canGenerateMeet ? 'Chờ Trợ giảng nhận và Học viên thanh toán' : 'Tạo link riêng chỉ cho buổi này'" placement="top">
                                                <span>
                                                    <BaseButton size="sm" variant="outline" @click.prevent="generateSlotMeetLink(index)"
                                                        :loading="slotLoadingStates[index]" :disabled="slotLoadingStates[index] || !canGenerateMeet"
                                                        :class="`!h-8 !px-3 ${canGenerateMeet ? '!border-indigo-200 !text-indigo-600 hover:!bg-indigo-50' : '!border-gray-200 !text-gray-400 !bg-gray-100 cursor-not-allowed'}`">
                                                        <span v-if="!slotLoadingStates[index]"><Wand2 class="w-4 h-4" /></span>
                                                    </BaseButton>
                                                </span>
                                            </el-tooltip>
                                        </div>
                                    </el-form-item>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </el-form>

        <template #footer>
            <div class="flex flex-col-reverse gap-3 pt-2 sm:flex-row sm:justify-end">
                <BaseButton variant="outline" @click="emit('update:modelValue', false)" class="!h-11 !px-6">Hủy bỏ</BaseButton>
                <BaseButton v-permission="'COACHING_MANAGE_SCHEDULE'" variant="default" @click="handleScheduleSubmit"
                    class="!h-11 !bg-orange-600 !px-6 !text-white shadow-md shadow-orange-200 hover:!bg-orange-700">
                    Lưu Lịch & Cập nhật
                </BaseButton>
            </div>
        </template>
    </ElDialog>
    <CoachingDatePickerDialog v-model="showPicker" :initial-date="pickerInitialDate" :min-date="pickerMinDate" :max-date="pickerMaxDate" @confirm="onDateSelected" />
</template>

<style scoped lang="postcss">
:deep(.coaching-schedule-modal) { @apply overflow-hidden rounded-[28px]; }
:deep(.el-dialog__header) { @apply border-b border-slate-100 bg-white px-6 py-5; margin-right: 0 !important; }
:deep(.el-dialog__body) { @apply bg-slate-50/60 px-4 py-0 sm:px-6; }
:deep(.el-dialog__footer) { @apply border-t border-slate-100 bg-white px-6 py-4; }
:deep(.el-form-item) { margin-bottom: 12px; }
:deep(.el-input__wrapper),
:deep(.el-select__wrapper) { border-radius: 12px; }

.schedule-section-card {
    @apply relative overflow-hidden rounded-3xl border bg-white p-5 shadow-sm;
}

.field-label {
    @apply mb-1.5  text-[11px] font-black uppercase tracking-wider text-slate-500;
}

.date-trigger {
    @apply flex min-h-10 w-full cursor-pointer items-center gap-2 rounded-xl border border-slate-200 bg-white p-2.5 text-sm transition-all hover:border-blue-400 hover:bg-blue-50/40;
}

.schedule-scroll {
    scrollbar-width: thin;
    scrollbar-color: #cbd5e1 transparent;
}
</style>
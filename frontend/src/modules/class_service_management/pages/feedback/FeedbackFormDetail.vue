<script setup lang="ts">
import { ref, onMounted, h } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessageBox, ElTag, ElTooltip, ElButton, ElEmpty, ElMessage } from "element-plus";
import { ArrowLeft, Plus, Trash2, Edit, Copy } from "lucide-vue-next";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseSwitch from "@/shared/components/base/BaseSwitch.vue";
import FeedbackInfoCard from "./components/FeedbackInfoCard.vue";
import FeedbackQuestionModal from "./components/FeedbackQuestionModal.vue";
import DataTable from "@/shared/components/base/BaseTable.vue";
import { useFeedbackFormStore } from "@/modules/class_service_management/stores/feedbackForm.store";
import { storeToRefs } from "pinia";
import type { FeedbackQuestion, FeedbackForm } from "../../services/feedback.service";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();
const formId = Number(route.params.id);
const store = useFeedbackFormStore();
const { currentForm: formDetail, instructorQuestion, customQuestions, loading } = storeToRefs(store);
const showQModal = ref(false);
const editingQuestion = ref<FeedbackQuestion | null>(null);

const checkFormUsageWarning = async (actionName: string) => {
    try {
        await ElMessageBox.confirm(
            `CẢNH BÁO: Nếu Form này đã được gán cho lớp học và có học viên đánh giá, việc ${actionName} sẽ làm SAI LỆCH lịch sử dữ liệu của học viên cũ.<br><br>Khuyến nghị: Thay vì sửa, hãy <b>Tạo bản sao (Clone)</b> Form này thành một Version mới. Bạn vẫn muốn tiếp tục ghi đè?`,
            "Nguy cơ sai lệch dữ liệu",
            { type: 'error', dangerouslyUseHTMLString: true, confirmButtonText: 'Vẫn ghi đè', cancelButtonText: 'Hủy thao tác' }
        );
        return true;
    } catch { return false; }
};

onMounted(() => { store.fetchFormFullDetail(formId); });

const handleToggleInstructor = (turnOn: boolean) => { store.toggleInstructorQuestion(formId, turnOn); };

const handleSaveInfo = async (newInfo: FeedbackForm) => {
    const success = await store.updateFormInfo(formId, newInfo);
    if (success) router.push('/admin/feedback-forms');
};

const handleDeleteQuestion = async (id: number) => {
    const isConfirmed = await checkFormUsageWarning('XÓA câu hỏi');
    if (!isConfirmed) return;
    await store.deleteQuestion(formId, id);
};

const handleSaveQuestion = async (q: FeedbackQuestion) => {
    const success = await store.saveQuestion(formId, q);
    if (success) showQModal.value = false;
};

const openAdd = () => { editingQuestion.value = null; showQModal.value = true; };
const openEdit = async (q: FeedbackQuestion) => {
    const isConfirmed = await checkFormUsageWarning('SỬA câu hỏi');
    if (!isConfirmed) return;
    editingQuestion.value = q;
    showQModal.value = true;
};

const handleCloneForm = async () => {
    try {
        await ElMessageBox.confirm(
            "Tạo một bản sao mới của Form này (Bao gồm toàn bộ câu hỏi)?",
            "Nhân bản Form",
            { type: 'info', confirmButtonText: 'Tạo bản sao', cancelButtonText: 'Hủy' }
        );
        const res = await store.cloneForm(formId);
        if (res) {
            ElMessage.success("Đã tạo bản sao! Đang chuyển hướng sang Form mới...");
            router.push(`/admin/feedback-forms/${res.id}`);
        }
    } catch { }
};

const typeMap: Record<string, string> = {
    'rating': 'Đánh giá', 'text': 'Văn bản',
    'multiple_choice': 'Trắc nghiệm', 'checkbox': 'Hộp kiểm'
};

const typeColorMap: Record<string, string> = {
    'rating': 'text-amber-700 bg-amber-50 border-amber-200',
    'text': 'text-blue-700 bg-blue-50 border-blue-200',
    'multiple_choice': 'text-violet-700 bg-violet-50 border-violet-200',
    'checkbox': 'text-emerald-700 bg-emerald-50 border-emerald-200',
};

const questionColumns = [
    {
        key: 'content', label: 'Nội dung câu hỏi', minWidth: '280px',
        render: (val: string) => h('p', { class: 'font-semibold text-gray-800 leading-snug text-sm' }, val)
    },
    {
        key: 'questionType', label: 'Loại', width: '130px', align: 'center',
        render: (val: string) => {
            const color = typeColorMap[val] || 'text-gray-600 bg-gray-100 border-gray-200';
            return h('span', { class: `inline-flex items-center px-2.5 py-1 rounded-full text-xs font-semibold border ${color}` }, typeMap[val] || val);
        }
    },
    { key: 'orderIndex', label: 'STT', width: '70px', align: 'center' },
    {
        key: 'isRequired', label: 'Bắt buộc', width: '100px', align: 'center',
        render: (_: any, row: any) => {
            const val = row.obligatory ?? row.isRequired ?? row.is_required;
            const isReq = val === true || val === 'true' || val === 1 || val === '1';
            return h('span', {
                class: `inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-bold border ${isReq ? 'text-red-600 bg-red-50 border-red-200' : 'text-gray-400 bg-gray-50 border-gray-200'}`
            }, isReq ? 'Bắt buộc' : 'Tùy chọn');
        }
    },
    {
        key: 'actions', label: '', width: '90px', align: 'center', fixed: 'right',
        render: (_: any, row: any) => {
            const btns = [];
            if (authStore.hasPermission('FEEDBACK_FORM_UPDATE')) {
                btns.push(h(ElTooltip, { content: 'Sửa', placement: 'top', effect: 'dark' }, {
                    default: () => h('button', {
                        class: 'p-1.5 rounded-lg text-blue-500 hover:bg-blue-50 transition',
                        onClick: () => openEdit(row)
                    }, [h(Edit, { size: 14 })])
                }));
            }
            if (authStore.hasPermission('FEEDBACK_FORM_DELETE')) {
                btns.push(h(ElTooltip, { content: 'Xóa', placement: 'top', effect: 'dark' }, {
                    default: () => h('button', {
                        class: 'p-1.5 rounded-lg text-red-500 hover:bg-red-50 transition',
                        onClick: () => handleDeleteQuestion(row.id!)
                    }, [h(Trash2, { size: 14 })])
                }));
            }
            return h('div', { class: 'flex justify-center gap-1.5 opacity-0 group-hover:opacity-100 transition' }, btns);
        }
    }
];
</script>

<template>
    <div class="min-h-screen bg-gray-50 pb-12">
        <div class="max-w-5xl mx-auto py-6 px-4">

            <!-- Back nav -->
            <div class="flex items-center gap-3 mb-6">
                <button @click="router.push('/admin/feedback-forms')"
                    class="w-9 h-9 rounded-xl bg-white border border-gray-200 flex items-center justify-center text-gray-500 hover:text-blue-600 hover:border-blue-300 transition shadow-sm shrink-0">
                    <ArrowLeft class="w-4 h-4" />
                </button>
                <div>
                    <h1 class="text-xl font-bold text-gray-800">Cấu hình Mẫu Đánh Giá</h1>
                    <p class="text-xs text-gray-400 mt-0.5">Chỉnh sửa thông tin và danh sách câu hỏi của form</p>
                </div>
            </div>

            <div v-loading="loading">
                <div v-if="formDetail" class="grid grid-cols-1 lg:grid-cols-12 gap-5">

                    <!-- LEFT sidebar -->
                    <div class="lg:col-span-4 space-y-4">

                        <!-- Info card -->
                        <FeedbackInfoCard v-model="formDetail" @save="() => handleSaveInfo(formDetail!)" />

                        <!-- System config card -->
                        <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-5 space-y-3">
                            <h3 class="text-sm font-bold text-gray-700 uppercase tracking-wider pb-2 border-b border-gray-100">
                                Cấu hình hệ thống
                            </h3>

                            <!-- Default: disabled -->
                            <div class="flex items-center justify-between px-3 py-2.5 bg-gray-50 border border-gray-200 rounded-xl opacity-70">
                                <span class="text-sm text-gray-600 font-medium">1. Đánh giá chung lớp học</span>
                                <span class="text-xs font-bold text-gray-400 bg-white px-2 py-0.5 rounded-full border border-gray-200">Mặc định</span>
                            </div>

                            <!-- Instructor toggle -->
                            <div class="flex items-center justify-between px-3 py-2.5 border rounded-xl transition"
                                :class="instructorQuestion ? 'bg-indigo-50 border-indigo-200' : 'bg-white border-gray-200'">
                                <div>
                                    <p class="text-sm font-medium"
                                        :class="instructorQuestion ? 'text-indigo-800' : 'text-gray-500'">
                                        {{ formDetail.appliesTo === 'GROUP_COACHING'
                                            ? '2. Đánh giá Mentor trong Lộ trình'
                                            : '2. Đánh giá giảng viên' }}
                                    </p>
                                    <p v-if="formDetail.appliesTo === 'GROUP_COACHING'"
                                        class="text-[10px] mt-0.5"
                                        :class="instructorQuestion ? 'text-indigo-500' : 'text-gray-400'">
                                        Hệ thống sẽ tự tìm Mentor đã dạy học viên này.
                                    </p>
                                </div>
                                <div class="flex items-center gap-2 shrink-0">
                                    <span class="text-xs font-bold"
                                        :class="instructorQuestion ? 'text-indigo-600' : 'text-gray-400'">
                                        {{ instructorQuestion ? 'Đang bật' : 'Đang tắt' }}
                                    </span>
                                    <div v-permission="'FEEDBACK_FORM_UPDATE'">
                                        <BaseSwitch :model-value="!!instructorQuestion"
                                            @update:model-value="handleToggleInstructor" size="sm" />
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- RIGHT: Questions -->
                    <div class="lg:col-span-8 space-y-4">

                        <!-- Questions header card -->
                        <div class="bg-white rounded-2xl border border-gray-100 shadow-sm px-5 py-4 flex items-center justify-between">
                            <h2 class="text-base font-bold text-gray-800 flex items-center gap-2">
                                Danh sách câu hỏi
                                <span class="bg-blue-100 text-blue-700 text-xs px-2 py-0.5 rounded-full font-bold">
                                    {{ customQuestions.length }}
                                </span>
                            </h2>
                            <div class="flex gap-2">
                                <button v-permission="'FEEDBACK_FORM_CREATE'" @click="handleCloneForm"
                                    class="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl text-xs font-semibold text-gray-600 bg-white border border-gray-200 hover:bg-gray-50 transition shadow-sm">
                                    <Copy class="w-3.5 h-3.5 shrink-0" /> Tạo bản sao
                                </button>
                                <button v-permission="'FEEDBACK_FORM_UPDATE'" @click="openAdd"
                                    class="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl text-xs font-bold text-white bg-blue-600 hover:bg-blue-700 shadow-sm shadow-blue-200 transition">
                                    <Plus class="w-3.5 h-3.5 shrink-0" /> Thêm câu hỏi
                                </button>
                            </div>
                        </div>

                        <!-- Questions table -->
                        <div class="bg-white rounded-2xl border border-gray-100 shadow-sm overflow-hidden">
                            <DataTable v-if="customQuestions.length > 0"
                                :data="customQuestions"
                                :columns="questionColumns"
                                header-cell-class-name="!bg-gray-50/60 !text-gray-400 !font-semibold !uppercase !text-xs !py-3 !tracking-wide"
                                row-class-name="hover:bg-blue-50/20 transition group" />
                            <el-empty v-else description="Chưa có câu hỏi tùy chỉnh nào" class="py-12" />
                        </div>
                    </div>
                </div>

                <el-empty v-if="!loading && !formDetail" description="Không tìm thấy thông tin Form" class="py-24" />
            </div>
        </div>

        <FeedbackQuestionModal v-model="showQModal" :edit-data="editingQuestion"
            :existing-questions="customQuestions" :next-order-index="customQuestions.length + 1" @submit="handleSaveQuestion" />
    </div>
</template>

<style scoped>
:deep(td) { vertical-align: middle !important; }
</style>

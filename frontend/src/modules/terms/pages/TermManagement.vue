<template>
  <div class="page min-h-screen bg-slate-50 p-4 md:p-6 lg:p-8 custom-inherit-font">
    <div class="max-w-7xl mx-auto space-y-6">
      
      <div class="bg-white rounded-2xl shadow-sm border border-slate-200 p-6 flex flex-col md:flex-row justify-between items-start md:items-center gap-4 transition-all hover:shadow-md">
        <div class="flex items-center gap-5">
          <div class="w-14 h-14 rounded-2xl bg-indigo-50 text-indigo-600 flex items-center justify-center border border-indigo-100 shadow-inner">
            <el-icon :size="28"><Document /></el-icon>
          </div>
          <div>
            <h1 class="text-2xl md:text-3xl font-bold text-slate-800 tracking-tight">
              Quản lý Điều khoản (ToS)
            </h1>
            <p class="text-slate-500 mt-1 text-sm">
              Thiết lập và cập nhật các phiên bản Điều khoản Hệ thống hoặc Nội quy cho từng Lớp học.
            </p>
          </div>
        </div>
        <el-button
          type="primary"
          class="!rounded-xl !h-12 !px-6 !text-base !font-semibold shadow-indigo-glow border-none transition-transform hover:-translate-y-0.5"
          style="background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%)"
          @click="openCreateDialog"
        >
          <el-icon class="mr-2"><Plus /></el-icon> Soạn điều khoản mới
        </el-button>
      </div>

      <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden">
        <div class="p-4 border-b border-slate-100 flex gap-4">
          <el-radio-group v-model="filter.type" size="large" @change="fetchTerms" class="custom-radio-tabs">
            <el-radio-button label="SYSTEM">Hệ thống</el-radio-button>
            <el-radio-button label="CLASS">Lớp học</el-radio-button>
          </el-radio-group>
        </div>

        <el-table v-loading="loading" :data="tableData" style="width: 100%" class="custom-clean-table">
          <el-table-column prop="id" label="ID" width="80" align="center">
             <template #default="{ row }">
              <span class="text-slate-400 font-medium">#{{ row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="title" label="Tên văn bản / Điều khoản" min-width="250">
            <template #default="{ row }">
              <div class="font-bold text-slate-800">{{ row.title }}</div>
              <div class="text-[10px] text-indigo-500 font-bold uppercase mt-0.5">Version: {{ row.version }}</div>
            </template>
          </el-table-column>
          <el-table-column v-if="filter.type === 'CLASS'" prop="referenceId" label="Mã Lớp" width="100" align="center">
             <template #default="{ row }">
              <el-tag size="small" effect="plain" type="info">Lớp #{{ row.referenceId }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="Trạng thái" width="150" align="center">
            <template #default="{ row }">
              <el-tag :type="row.isActive ? 'success' : 'info'" effect="dark" class="!rounded-full !px-3 font-bold border-none shadow-sm">
                {{ row.isActive ? 'ĐANG ÁP DỤNG' : 'BẢN CŨ/NHÁP' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="Ngày phát hành" width="180" align="center">
            <template #default="{ row }">
              <div class="text-slate-600 text-sm">{{ formatDate(row.createdAt) }}</div>
            </template>
          </el-table-column>
          
          <el-table-column fixed="right" label="Thao tác" width="100" align="center">
            <template #default="{ row }">
              <el-tooltip content="Xem chi tiết nội dung" placement="top">
                <el-button type="primary" plain circle size="small" @click="previewTerm(row)">
                  <el-icon><View /></el-icon>
                </el-button>
              </el-tooltip>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      title="✨ Soạn thảo văn bản pháp lý mới"
      width="900px"
      top="5vh"
      destroy-on-close
      class="premium-dialog"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top" class="premium-form">
        <el-row :gutter="24">
          <el-col :span="18">
            <el-form-item label="Tiêu đề văn bản (*)" prop="title" class="font-bold text-slate-700">
              <el-input v-model="form.title" placeholder="VD: Điều khoản sử dụng hệ thống năm 2026..." size="large" class="premium-input" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="Phiên bản" prop="version" class="font-bold text-slate-700">
              <el-input v-model="form.version" placeholder="1.0" size="large" class="premium-input" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="Phạm vi áp dụng (*)" prop="termType" class="font-bold text-slate-700">
              <el-select v-model="form.termType" size="large" class="w-full premium-input">
                <el-option label="Hệ thống (Toàn bộ User)" value="SYSTEM" />
                
                <el-option label="Lớp học thông thường" value="CLASS" /> 
                
                <el-option label="Coaching 1:1" value="COACHING_1_1" />
                
                <el-option label="Coaching Group" value="GROUP_COACHING" /> 
                
                <el-option label="Workshop / Sự kiện" value="WORKSHOP" />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="12" v-if="form.termType !== 'SYSTEM'">
            <el-form-item 
              :label="`Tìm & Chọn ${getTermTypeName(form.termType)} (*)`" 
              prop="referenceId" 
              class="font-bold text-slate-700"
            >
              <el-select
                v-model="form.referenceId"
                filterable
                remote
                reserve-keyword
                :placeholder="`Gõ tên ${getTermTypeName(form.termType)} để tìm...`"
                :remote-method="handleRemoteSearch"
                :loading="searchLoading"
                size="large"
                class="w-full premium-input"
              >
                <el-option
                  v-for="item in searchOptions"
                  :key="item.id"
                  :label="`[#${item.id}] ${item.name}`"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="Nội dung chi tiết (*)" prop="content" class="font-bold text-slate-700 mt-2">
          <div class="editor-wrapper border border-slate-200 rounded-xl overflow-hidden w-full">
            <QuillEditor
              v-model:content="form.content"
              contentType="html"
              theme="snow"
              toolbar="full"
              class="bg-white min-h-[350px] text-base"
              placeholder="Nhập nội dung điều khoản tại đây. Bạn có thể in đậm, chèn danh sách, v.v."
            />
          </div>
        </el-form-item>

        <el-form-item class="mb-0">
          <div class="bg-indigo-50 p-4 rounded-2xl border border-indigo-100 w-full flex justify-between items-center shadow-sm">
            <div>
              <div class="font-extrabold text-indigo-800">Kích hoạt ngay lập tức?</div>
              <div class="text-xs text-indigo-600 mt-0.5">Bản này sẽ thay thế bản cũ và bắt buộc người dùng đồng ý để tiếp tục.</div>
            </div>
            <el-switch v-model="form.isActive" active-color="#10b981" />
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="flex justify-end gap-3 pt-4 border-t border-slate-100">
          <el-button size="large" class="!rounded-xl" @click="dialogVisible = false">Hủy bỏ</el-button>
          <el-button type="primary" size="large" class="!rounded-xl !px-8 !font-bold shadow-indigo-glow border-none" :loading="isSubmitting" @click="submitForm">
            <el-icon class="mr-2"><Check /></el-icon> Lưu & Phát hành
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="previewVisible" :title="previewData.title" width="750px" class="premium-dialog">
      <div class="flex items-center gap-3 mb-5 pb-5 border-b border-slate-100">
        <el-tag type="info" class="!font-bold">Version: {{ previewData.version }}</el-tag>
        <el-tag :type="previewData.isActive ? 'success' : 'info'" class="!font-bold">
          {{ previewData.isActive ? 'ĐANG ÁP DỤNG' : 'KHÔNG ÁP DỤNG' }}
        </el-tag>
      </div>
      <div class="ql-editor !p-0 max-h-[60vh] overflow-y-auto custom-scrollbar" v-html="previewData.content"></div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { Document, Plus, View, Check } from '@element-plus/icons-vue';
import dayjs from 'dayjs';

import { useTermStore } from '../store/term.store';
import { TermService } from '../service/term.service';

import { QuillEditor } from '@vueup/vue-quill';
import '@vueup/vue-quill/dist/vue-quill.snow.css';

const termStore = useTermStore();

const isSubmitting = ref(false);
const dialogVisible = ref(false);
const previewVisible = ref(false);
const formRef = ref();

const filter = reactive({ type: 'SYSTEM' });
const tableData = computed(() => termStore.adminTerms);
const loading = computed(() => termStore.loading);
const previewData = ref<any>({});

const searchLoading = ref(false);
const searchOptions = ref<any[]>([]);

// 🌟 1. KHAI BÁO FORM TRƯỚC TIÊN (Quan trọng nhất để không bị lỗi)
const form = reactive({
  title: '',
  content: '',
  termType: 'SYSTEM',
  referenceId: null as number | null,
  version: '1.0',
  isActive: true
});

// 🌟 2. CHUYỂN RULES THÀNH COMPUTED (Nằm dưới form)
const rules = computed(() => ({
  title: [{ required: true, message: 'Vui lòng nhập tiêu đề văn bản', trigger: 'blur' }],
  termType: [{ required: true, message: 'Vui lòng chọn loại áp dụng', trigger: 'change' }],
  content: [{ required: true, message: 'Nội dung điều khoản không được để trống', trigger: 'blur' }],
  referenceId: [
    { 
      required: form.termType !== 'SYSTEM', 
      message: 'Vui lòng chọn thực thể liên kết', 
      trigger: 'change' 
    }
  ]
}));

// 🌟 3. WATCHER ĐẶT Ở ĐÂY (Nằm dưới form)
watch(() => form.termType, () => {
  form.referenceId = null;
  searchOptions.value = [];
  if (timeout) clearTimeout(timeout);
});

// Hàm hỗ trợ hiển thị Label
const getTermTypeName = (type: string) => {
  const map: Record<string, string> = {
    // 🌟 CHỖ NÀY CŨNG ĐỔI THÀNH CLASS
    CLASS: 'Lớp học', 
    COACHING_1_1: 'Lớp Coaching 1:1',
    GROUP_COACHING: 'Lớp Coaching Group',
    WORKSHOP: 'Workshop'
  };
  return map[type] || 'Dịch vụ';
};

// Hàm tìm kiếm có Debounce (Chống lag)
let timeout: any;
const handleRemoteSearch = (query: string) => {
  if (query.length < 2) {
    searchOptions.value = [];
    return;
  }

  if (timeout) clearTimeout(timeout);
  searchLoading.value = true;

  timeout = setTimeout(async () => {
    try {
      const res: any = await TermService.getSuggestions(form.termType, query);
      searchOptions.value = res.result || [];
    } catch (error) {
      console.error("Lỗi tìm kiếm gợi ý:", error);
      searchOptions.value = [];
    } finally {
      searchLoading.value = false;
    }
  }, 500);
};

const fetchTerms = async () => {
  try {
    await termStore.fetchAdminTerms(filter.type);
  } catch (error) {
    ElMessage.error('Lỗi khi tải danh sách điều khoản');
  }
};

const openCreateDialog = () => {
  form.title = '';
  form.content = '';
  form.termType = filter.type;
  form.referenceId = null;
  form.version = (tableData.value.length + 1).toFixed(1);
  form.isActive = true;
  dialogVisible.value = true;
};

const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      if (form.content.trim() === '' || form.content === '<p><br></p>') {
        return ElMessage.warning('Vui lòng soạn thảo nội dung điều khoản!');
      }

      isSubmitting.value = true;
      try {
        await termStore.createNewTerm(form);
        ElMessage.success('Phát hành điều khoản thành công!');
        dialogVisible.value = false;
        fetchTerms();
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || 'Lỗi hệ thống khi lưu');
      } finally {
        isSubmitting.value = false;
      }
    }
  });
};

const previewTerm = (row: any) => {
  previewData.value = row;
  previewVisible.value = true;
};

const formatDate = (date: string) => date ? dayjs(date).format('DD/MM/YYYY HH:mm') : '--';

onMounted(() => {
  fetchTerms();
});
</script>

<style scoped>
.custom-inherit-font { font-family: inherit !important; }
.shadow-indigo-glow { box-shadow: 0 4px 14px rgba(99, 102, 241, 0.4); }

/* Customizing Quill Editor */
:deep(.ql-toolbar.ql-snow) {
  border: none !important;
  border-bottom: 1px solid #e2e8f0 !important;
  background-color: #f8fafc;
  padding: 12px !important;
}
:deep(.ql-container.ql-snow) {
  border: none !important;
  font-family: inherit !important;
}
:deep(.ql-editor) {
  min-height: 350px;
  font-size: 16px;
  line-height: 1.6;
  color: #1e293b;
}

/* Custom Table Styles */
:deep(.custom-clean-table.el-table) {
  --el-table-header-bg-color: #f8fafc;
}
:deep(.custom-clean-table.el-table th.el-table__cell) {
  color: #64748b;
  font-size: 11px;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
</style>
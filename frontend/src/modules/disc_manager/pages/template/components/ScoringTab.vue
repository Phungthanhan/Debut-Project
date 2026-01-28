<script setup lang="ts">
import { ref, watch, computed, reactive } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Check, Plus, Download, Upload, Document, InfoFilled } from '@element-plus/icons-vue';
import * as XLSX from 'xlsx'; // Import thư viện Excel vừa cài
import { useDiscStore } from '../../../stores/disc.store';
import DiscService, { type DiscScoringRule } from '../../../services/disc.service';

const discStore = useDiscStore();
const rules = ref<DiscScoringRule[]>([]);
const loading = ref(false);
const creating = ref(false);
const activeTab = ref('graph1_most'); // Tab đang chọn trong Dialog

const templateId = computed(() => discStore.currentTemplate?.id);

// --- CẤU TRÚC DỮ LIỆU ---
// Hàm tạo mảng rỗng 29 phần tử (cho điểm Raw từ 0 đến 28)
const createEmptyArray = () => Array(29).fill(0);

// Dữ liệu Reactive lưu trữ cấu hình của 3 biểu đồ
const scoringData = reactive({
    graph1_most: { D: createEmptyArray(), I: createEmptyArray(), S: createEmptyArray(), C: createEmptyArray() },
    graph2_least: { D: createEmptyArray(), I: createEmptyArray(), S: createEmptyArray(), C: createEmptyArray() },
    graph3_diff: { D: createEmptyArray(), I: createEmptyArray(), S: createEmptyArray(), C: createEmptyArray() }
});

// Form tạo Rule mới
const showCreateDialog = ref(false);
const newRuleForm = ref({
    name: '',
    description: '',
    type: '28_POINTS_DETAILED' // Đánh dấu đây là loại cấu hình chi tiết
});

// Load danh sách Rules
const fetchRules = async () => {
    if (!templateId.value) return;
    loading.value = true;
    try {
        const res = await DiscService.getScoringRules(templateId.value);
        if (res.code === 1000) {
            rules.value = res.result;
        }
    } catch (e) {
        console.error(e);
        ElMessage.error('Không tải được danh sách cấu hình');
    } finally {
        loading.value = false;
    }
};

watch(templateId, (newId) => {
    if (newId) fetchRules();
}, { immediate: true });

// --- XỬ LÝ EXCEL ---

// 1. Tải file mẫu Excel (Generate từ Code)
// Cập nhật hàm downloadTemplate
const downloadTemplate = () => {
    const rows = [];
    
    // 1. Header (Giữ nguyên)
    rows.push([
        "RawScore (Câu đúng)", 
        "Most_D", "Most_I", "Most_S", "Most_C", 
        "Least_D", "Least_I", "Least_S", "Least_C", 
        "Diff_D", "Diff_I", "Diff_S", "Diff_C"
    ]);
    
    // 2. Sinh dữ liệu mẫu (Sample Data) thay vì số 0
    for (let i = 0; i <= 28; i++) {
        // Công thức giả lập: Map tuyến tính từ 0 câu -> 0 điểm, 28 câu -> 100 điểm
        // Math.round((i / 28) * 100)
        
        let baseVal = Math.round((i / 28) * 100);
        
        // Biến tấu một chút cho từng nhóm để dữ liệu trông "thực" hơn (không bị trùng nhau chằn chặn)
        // Lưu ý: Đây chỉ là gợi ý, Admin cần sửa lại theo chuẩn tâm lý học của họ
        
        // Nhóm D: Tăng nhanh ở đoạn đầu (Dễ đạt điểm cao)
        let dVal = Math.min(100, Math.round(baseVal * 1.1));
        
        // Nhóm I: Tuyến tính chuẩn
        let iVal = baseVal;
        
        // Nhóm S: Tăng chậm (Khó đạt điểm cao)
        let sVal = Math.round(baseVal * 0.9);
        
        // Nhóm C: Giống nhóm D nhưng lệch xíu
        let cVal = Math.min(100, baseVal + 2);

        // Đẩy vào hàng (Row)
        rows.push([
            i,          // Raw Score
            dVal, iVal, sVal, cVal, // Most
            dVal, iVal, sVal, cVal, // Least (Tạm dùng chung logic giả lập)
            dVal, iVal, sVal, cVal  // Diff (Tạm dùng chung logic giả lập)
        ]);
    }

    // 3. Xuất file
    const ws = XLSX.utils.aoa_to_sheet(rows);
    
    // Tinh chỉnh độ rộng cột cho đẹp (Optional)
    ws['!cols'] = [
        { wch: 20 }, // Cột Raw Score rộng hơn
        { wch: 8 }, { wch: 8 }, { wch: 8 }, { wch: 8 }, // Most
        { wch: 8 }, { wch: 8 }, { wch: 8 }, { wch: 8 }, // Least
        { wch: 8 }, { wch: 8 }, { wch: 8 }, { wch: 8 }  // Diff
    ];

    const wb = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(wb, ws, "DISC_Norms_Sample");
    
    // Đổi tên file để Admin biết đây là file có dữ liệu mẫu
    XLSX.writeFile(wb, "DISC_Sample_Data_V1.xlsx");
};

// 2. Import (Đọc) file Excel
const handleFileUpload = (file: File) => {
    const reader = new FileReader();
    
    reader.onload = (e) => {
        try {
            const data = new Uint8Array(e.target?.result as ArrayBuffer);
            const workbook = XLSX.read(data, { type: 'array' });
            
            // Đọc Sheet đầu tiên
            const firstSheetName = workbook.SheetNames[0];

            // [FIX LỖI HERE] Kiểm tra nếu không tìm thấy tên sheet thì báo lỗi và dừng lại
            if (!firstSheetName) {
                ElMessage.error("File Excel không hợp lệ hoặc không có dữ liệu.");
                return;
            }

            // Lúc này TypeScript đã hiểu firstSheetName chắc chắn là string
            const worksheet = workbook.Sheets[firstSheetName];
            
            // Chuyển sang JSON
            if (!worksheet) {
                ElMessage.error("Không thể đọc dữ liệu từ sheet này.");
                return;
            }
            
            // Lúc này TypeScript đã biết worksheet chắc chắn tồn tại (không phải undefined)
            const jsonData: any[] = XLSX.utils.sheet_to_json(worksheet);

            // Validate sơ bộ
            if (jsonData.length < 29) {
                ElMessage.warning("File Excel không đủ 29 dòng dữ liệu (0-28 câu). Vui lòng kiểm tra lại.");
                return;
            }

            // Map dữ liệu từ Excel vào biến Reactive
            // Lưu ý: Tên cột trong Excel phải khớp với lúc mình tạo (hoặc check flexible)
            for (let i = 0; i < 29; i++) {
                const row = jsonData[i];
                
                // Graph 1: Most
                scoringData.graph1_most.D[i] = row["Most_D"] || 0;
                scoringData.graph1_most.I[i] = row["Most_I"] || 0;
                scoringData.graph1_most.S[i] = row["Most_S"] || 0;
                scoringData.graph1_most.C[i] = row["Most_C"] || 0;

                // Graph 2: Least
                scoringData.graph2_least.D[i] = row["Least_D"] || 0;
                scoringData.graph2_least.I[i] = row["Least_I"] || 0;
                scoringData.graph2_least.S[i] = row["Least_S"] || 0;
                scoringData.graph2_least.C[i] = row["Least_C"] || 0;
                
                // Graph 3: Diff
                scoringData.graph3_diff.D[i] = row["Diff_D"] || 0;
                scoringData.graph3_diff.I[i] = row["Diff_I"] || 0;
                scoringData.graph3_diff.S[i] = row["Diff_S"] || 0;
                scoringData.graph3_diff.C[i] = row["Diff_C"] || 0;
            }
            ElMessage.success("Đã nhập dữ liệu từ Excel thành công! Vui lòng kiểm tra lại bảng bên dưới.");

        } catch (err) {
            console.error(err);
            ElMessage.error("Lỗi khi đọc file Excel. Hãy đảm bảo bạn dùng đúng file mẫu.");
        }
    };
    reader.readAsArrayBuffer(file);
    return false; // Ngăn chặn upload mặc định của trình duyệt
};

// --- ACTIONS LƯU & KÍCH HOẠT ---

const handleCreate = async () => {
    if (!templateId.value) return;
    if (!newRuleForm.value.name.trim()) {
        ElMessage.warning('Vui lòng nhập tên phiên bản cấu hình');
        return;
    }

    creating.value = true;
    try {
        // Gom dữ liệu thành cấu trúc JSON chuẩn Cách 1
        const finalConfig = {
            norms: {
                graph1_most: scoringData.graph1_most,
                graph2_least: scoringData.graph2_least,
                graph3_diff: scoringData.graph3_diff,
            },
            method: "DISC_CLASSIC_3_GRAPHS"
        };

        const payload = {
            name: newRuleForm.value.name,
            description: newRuleForm.value.description || "Cấu hình được Import từ Excel",
            type: newRuleForm.value.type,
            ruleConfig: finalConfig
        };

        const res = await DiscService.createScoringRule(templateId.value, payload);

        if (res.code === 1000) {
            ElMessage.success('Tạo cấu hình mới thành công');
            showCreateDialog.value = false;
            fetchRules();
            newRuleForm.value.name = ''; // Reset tên
        }
    } catch (e: any) {
        const msg = e.response?.data?.message || 'Lỗi khi lưu cấu hình';
        ElMessage.error(msg);
    } finally {
        creating.value = false;
    }
};

const handleActivate = (rule: DiscScoringRule) => {
    if (!templateId.value) return;
    ElMessageBox.confirm(
        `Bạn có chắc muốn kích hoạt phiên bản "${rule.name || ('v' + rule.version)}"?`,
        'Xác nhận kích hoạt',
        { confirmButtonText: 'Đồng ý', cancelButtonText: 'Hủy', type: 'warning' }
    ).then(async () => {
        try {
            await DiscService.activateScoringRule(templateId.value!, rule.id);
            ElMessage.success('Kích hoạt thành công');
            fetchRules();
        } catch (e) {
            ElMessage.error('Lỗi kích hoạt');
        }
    });
};

const getRuleLabel = (type: string) => {
    const map: Record<string, string> = {
        '28_POINTS_DETAILED': 'Thang 28 câu (3 Biểu đồ)',
        '28_POINTS': 'Thang 28 câu (Cơ bản)',
        '24_POINTS': 'Thang 24 câu (Rút gọn)'
    };
    return map[type] || type;
};
</script>

<template>
    <div class="py-4">
        <div class="flex justify-between items-center mb-6">
            <div>
                <h3 class="text-lg font-bold text-gray-800">Quản lý phiên bản chấm điểm</h3>
                <p class="text-sm text-gray-500">Cấu hình thang điểm quy đổi (Norming Tables) cho 3 biểu đồ DISC</p>
            </div>
            <el-button type="primary" :icon="Plus" @click="showCreateDialog = true">
                Tạo cấu hình mới
            </el-button>
        </div>

        <el-table :data="rules" stripe border v-loading="loading">
            <el-table-column label="Version" width="80" :align="'center'">
                <template #default="{ row }">
                    <span class="font-bold text-blue-600">v{{ row.version }}</span>
                </template>
            </el-table-column>
            
            <el-table-column label="Tên cấu hình" prop="name" min-width="200" />

            <el-table-column label="Loại thang điểm" width="220">
                <template #default="{ row }">
                    <el-tag effect="plain">{{ getRuleLabel(row.type) }}</el-tag>
                </template>
            </el-table-column>

            <el-table-column label="Trạng thái" width="120" :align="'center'">
                <template #default="{ row }">
                    <el-tag v-if="row.isActive" type="success" effect="dark">Đang dùng</el-tag>
                    <el-tag v-else type="info">Lịch sử</el-tag>
                </template>
            </el-table-column>

            <el-table-column label="Ngày tạo" width="160">
                <template #default="{ row }">
                    <span class="text-sm">{{ new Date(row.createdAt).toLocaleDateString('vi-VN') }}</span>
                </template>
            </el-table-column>

            <el-table-column label="Thao tác" width="120" :align="'center'">
                <template #default="{ row }">
                    <el-button v-if="!row.isActive" type="primary" link size="small" :icon="Check" 
                        @click="handleActivate(row)">
                        Áp dụng
                    </el-button>
                </template>
            </el-table-column>
        </el-table>

        <el-dialog v-model="showCreateDialog" title="Thiết lập thang điểm chi tiết (Norming Table)" width="1100px" top="3vh" destroy-on-close append-to-body>
            
            <div class="bg-blue-50 p-4 rounded-lg mb-5 border border-blue-100 flex justify-between items-center">
                <div class="text-sm text-blue-800 flex gap-3 items-center">
                    <el-icon class="text-xl"><InfoFilled /></el-icon>
                    <div>
                        <p class="font-bold">Quy trình chuẩn:</p>
                        <p>1. Tải file mẫu &rarr; 2. Điền số liệu trên Excel &rarr; 3. Upload file lên đây để hệ thống tự đọc.</p>
                    </div>
                </div>
                <div class="flex gap-3">
                    <el-button plain :icon="Download" @click="downloadTemplate">
                        1. Tải File Mẫu
                    </el-button>
                    
                    <el-upload
                        action="#"
                        :show-file-list="false"
                        accept=".xlsx, .xls"
                        :before-upload="handleFileUpload"
                    >
                        <el-button type="success" :icon="Upload">
                            2. Upload Excel
                        </el-button>
                    </el-upload>
                </div>
            </div>

            <el-form label-position="top">
                <el-form-item label="Tên phiên bản cấu hình" required>
                    <el-input v-model="newRuleForm.name" placeholder="Ví dụ: Quy đổi điểm chuẩn 2026 (Import từ Excel)" />
                </el-form-item>
                <el-form-item label="Mô tả chi tiết">
                    <el-input v-model="newRuleForm.description" type="textarea" placeholder="Ghi chú thêm về phiên bản này..." />
                </el-form-item>

                <el-tabs v-model="activeTab" type="border-card" class="mt-2">
                    
                    <el-tab-pane label="Biểu đồ 1: Công chúng (Most)" name="graph1_most">
                        <div class="h-[400px] overflow-auto border-t">
                            <table class="w-full text-sm border-collapse text-center">
                                <thead class="bg-gray-100 sticky top-0 z-10 font-bold text-gray-700">
                                    <tr>
                                        <th class="border p-2 w-24 bg-gray-50">Raw Score</th>
                                        <th class="border p-2 text-red-600">D (%)</th>
                                        <th class="border p-2 text-yellow-600">I (%)</th>
                                        <th class="border p-2 text-green-600">S (%)</th>
                                        <th class="border p-2 text-blue-600">C (%)</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr v-for="(val, idx) in 29" :key="idx" class="hover:bg-gray-50">
                                        <td class="border p-2 font-bold bg-gray-50 text-gray-500">{{ idx }}</td>
                                        <td class="border p-0"><el-input-number v-model="scoringData.graph1_most.D[idx]" :controls="false" class="w-full !border-none" /></td>
                                        <td class="border p-0"><el-input-number v-model="scoringData.graph1_most.I[idx]" :controls="false" class="w-full" /></td>
                                        <td class="border p-0"><el-input-number v-model="scoringData.graph1_most.S[idx]" :controls="false" class="w-full" /></td>
                                        <td class="border p-0"><el-input-number v-model="scoringData.graph1_most.C[idx]" :controls="false" class="w-full" /></td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </el-tab-pane>

                    <el-tab-pane label="Biểu đồ 2: Áp lực (Least)" name="graph2_least">
                        <div class="h-[400px] overflow-auto border-t">
                             <table class="w-full text-sm border-collapse text-center">
                                <thead class="bg-gray-100 sticky top-0 z-10 font-bold text-gray-700">
                                    <tr>
                                        <th class="border p-2 w-24 bg-gray-50">Raw Score</th>
                                        <th class="border p-2 text-red-600">D (%)</th>
                                        <th class="border p-2 text-yellow-600">I (%)</th>
                                        <th class="border p-2 text-green-600">S (%)</th>
                                        <th class="border p-2 text-blue-600">C (%)</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr v-for="(val, idx) in 29" :key="idx" class="hover:bg-gray-50">
                                        <td class="border p-2 font-bold bg-gray-50 text-gray-500">{{ idx }}</td>
                                        <td class="border p-0"><el-input-number v-model="scoringData.graph2_least.D[idx]" :controls="false" class="w-full" /></td>
                                        <td class="border p-0"><el-input-number v-model="scoringData.graph2_least.I[idx]" :controls="false" class="w-full" /></td>
                                        <td class="border p-0"><el-input-number v-model="scoringData.graph2_least.S[idx]" :controls="false" class="w-full" /></td>
                                        <td class="border p-0"><el-input-number v-model="scoringData.graph2_least.C[idx]" :controls="false" class="w-full" /></td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </el-tab-pane>

                    <el-tab-pane label="Biểu đồ 3: Tổng quan (Diff)" name="graph3_diff">
                        <div class="h-[400px] overflow-auto border-t">
                            <table class="w-full text-sm border-collapse text-center">
                                <thead class="bg-gray-100 sticky top-0 z-10 font-bold text-gray-700">
                                    <tr>
                                        <th class="border p-2 w-24 bg-gray-50">Index (0-28)</th>
                                        <th class="border p-2 text-red-600">D (%)</th>
                                        <th class="border p-2 text-yellow-600">I (%)</th>
                                        <th class="border p-2 text-green-600">S (%)</th>
                                        <th class="border p-2 text-blue-600">C (%)</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr v-for="(val, idx) in 29" :key="idx" class="hover:bg-gray-50">
                                        <td class="border p-2 font-bold bg-gray-50 text-gray-500">{{ idx }}</td>
                                        <td class="border p-0"><el-input-number v-model="scoringData.graph3_diff.D[idx]" :controls="false" class="w-full" /></td>
                                        <td class="border p-0"><el-input-number v-model="scoringData.graph3_diff.I[idx]" :controls="false" class="w-full" /></td>
                                        <td class="border p-0"><el-input-number v-model="scoringData.graph3_diff.S[idx]" :controls="false" class="w-full" /></td>
                                        <td class="border p-0"><el-input-number v-model="scoringData.graph3_diff.C[idx]" :controls="false" class="w-full" /></td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </el-tab-pane>
                </el-tabs>

            </el-form>
            <template #footer>
                <el-button @click="showCreateDialog = false">Hủy</el-button>
                <el-button type="primary" :loading="creating" @click="handleCreate">
                    <el-icon class="mr-1"><Check /></el-icon> Lưu cấu hình
                </el-button>
            </template>
        </el-dialog>
    </div>
</template>

<style scoped>
/* 1. Chỉ tác động vào các ô nhập liệu trong bảng (Table) */
/* Thêm class .el-table hoặc cấu trúc bảng cụ thể vào trước */
:deep(table .el-input-number .el-input__inner) {
    text-align: center;
    border: none;
    background: transparent;
    box-shadow: none;
    font-size: 13px;
    height: 32px;
}

/* 2. QUAN TRỌNG: Chỉ xóa viền của input NẰM TRONG TABLE */
:deep(table .el-input__wrapper) {
    box-shadow: none !important; /* Xóa viền */
    padding: 0;
    background-color: transparent;
}

/* 3. Hiệu ứng khi focus (chỉ trong bảng) */
:deep(table .el-input__wrapper.is-focus) {
    background-color: #e6f7ff; 
    box-shadow: inset 0 0 0 1px #1890ff !important;
}

/* 4. Ẩn nút tăng giảm */
:deep(.el-input-number .el-input-number__decrease),
:deep(.el-input-number .el-input-number__increase) {
    display: none;
}
</style>
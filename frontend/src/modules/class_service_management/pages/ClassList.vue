<template>
  <div
    class="page class-list-page min-h-screen bg-slate-50 p-4 md:p-6 lg:p-8 custom-inherit-font"
  >
    <div class="max-w-7xl mx-auto space-y-6">
      <div
        class="bg-white rounded-2xl shadow-sm border border-slate-200 p-6 flex flex-col md:flex-row justify-between items-start md:items-center gap-4 transition-all hover:shadow-md"
      >
        <div class="flex items-center gap-5">
          <div
            class="w-14 h-14 rounded-2xl bg-indigo-50 text-indigo-600 flex items-center justify-center border border-indigo-100"
          >
            <el-icon :size="28"><Platform /></el-icon>
          </div>
          <div>
            <h1
              class="text-2xl md:text-3xl font-bold text-slate-800 tracking-tight"
            >
              Quản lý Lớp học
            </h1>
            <p class="text-slate-500 mt-1 text-sm">
              Danh sách chi tiết, trạng thái và lịch trình các lớp học của bạn.
            </p>
          </div>
        </div>
        <el-button
          type="primary"
          class="!rounded-xl !h-12 !px-6 !text-base !font-semibold shadow-sm hover:shadow-md transition-all"
          color="#4f46e5"
          @click="$router.push('/admin/classes/create')"
        >
          <el-icon class="mr-2"><Plus /></el-icon> Tạo lớp mới
        </el-button>
      </div>

      <div class="bg-white rounded-2xl shadow-sm border border-slate-200 p-5 space-y-4">
        <div class="flex flex-wrap gap-4 items-center">
            <el-input
              v-model="filter.keyword"
              placeholder="Tìm kiếm theo Tên lớp hoặc ID..."
              class="w-full md:flex-1 custom-radius"
              size="large"
              clearable
            >
              <template #prefix><el-icon class="text-slate-400"><Search /></el-icon></template>
            </el-input>

            <el-select
              v-model="filter.capacity"
              placeholder="Lọc sĩ số"
              clearable
              size="large"
              class="w-full md:w-48 custom-radius"
            >
                <el-option label="Dưới 20 học viên" value="0-19" />
                <el-option label="Từ 20 - 50 học viên" value="20-50" />
                <el-option label="Trên 50 học viên" value="51-9999" />
            </el-select>

            <el-select
              v-model="filter.status"
              placeholder="Tất cả trạng thái"
              clearable
              size="large"
              class="w-full md:w-64 custom-radius"
            >
                <el-option label="Tất cả trạng thái" value="" />
                <el-option label="⚠️ Chờ duyệt (Pending)" value="PENDING_DECISION" />
                <el-option label="📝 Nháp (Draft)" value="DRAFT" />
                <el-option label="🟢 Đang mở (Open)" value="OPEN" />
                <el-option label="🔒 Đã chốt (Confirmed)" value="CONFIRMED" />
                <el-option label="🏁 Đã đóng (Closed)" value="CLOSED" />
                <el-option label="❌ Đã hủy (Cancelled)" value="CANCELLED" />
            </el-select>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-4 gap-4 pt-4 border-t border-slate-100">
    <el-select v-model="filter.sortDir" placeholder="Sắp xếp" class="w-full custom-radius">
        <el-option label="Mới nhất trước" value="desc" />
        <el-option label="Cũ nhất trước" value="asc" />
    </el-select>
            <el-select
                v-model="filter.instructorId"
                placeholder="Lọc theo Giảng viên"
                clearable filterable
                class="w-full custom-radius"
            >
                <el-option v-for="inst in instructorOptions" :key="inst.id" :label="inst.fullName || inst.email" :value="inst.id" />
            </el-select>

            <el-select
                v-model="filter.ownerId"
                placeholder="Lọc theo Owner (Người tạo)"
                clearable filterable
                class="w-full custom-radius"
            >
                <el-option v-for="owner in ownerOptions" :key="owner.id" :label="owner.fullName || owner.email" :value="owner.id" />
            </el-select>

            <el-date-picker
                v-model="filter.dateRange"
                type="daterange"
                range-separator="-"
                start-placeholder="Từ ngày tạo"
                end-placeholder="Đến ngày tạo"
                format="DD/MM/YYYY"
                value-format="YYYY-MM-DD"
                class="!w-full custom-radius"
            />
        </div>
      </div>
      <div
        class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden"
      >
      <el-table
          v-loading="loading"
          :data="tableData"
          style="width: 100%"
          class="custom-clean-table"
        >
          <el-table-column
            prop="id"
            label="ID"
            width="80"
            align="center"
            fixed="left"
          >
            <template #default="{ row }">
              <span class="text-slate-400 font-medium">#{{ row.id }}</span>
            </template>
          </el-table-column>

          <el-table-column label="Thông tin lớp học" min-width="300">
            <template #default="{ row }">
              <div class="py-2 pr-4">
                  <el-tooltip
                    class="box-item"
                    effect="dark"
                    :content="row.title"
                    placement="top-start"
                    :disabled="row.title.length < 30" 
                  >
                    <div
                      class="font-bold text-slate-800 text-base mb-1 hover:text-indigo-600 transition-colors cursor-pointer line-clamp-1"
                    >
                      {{ row.title }}
                    </div>
                  </el-tooltip>

                  <div class="text-xs text-slate-500 line-clamp-2 mb-2">
                    {{ row.description }}
                  </div>
                  <div class="flex flex-wrap gap-2 mt-2">
                  <span
                    class="inline-flex items-center gap-1 px-2.5 py-1 rounded-md bg-amber-50 text-amber-600 text-xs font-medium border border-amber-100"
                  >
                    <el-icon><Calendar /></el-icon>
                    Hạn ĐK: {{ formatDate(row.registrationDeadline) }}
                  </span>

                  <span
                    class="inline-flex items-center gap-1 px-2.5 py-1 rounded-md bg-emerald-50 text-emerald-600 text-xs font-medium border border-emerald-100"
                  >
                    <el-icon><Clock /></el-icon>
                    Lịch học: {{ getScheduleTime(row) }}
                  </span>

                  <el-tooltip content="Bấm vào đây để thay đổi Người phụ trách" placement="top">
                    <span
                      @click="openTransferModal(row)"
                      class="inline-flex items-center gap-1 px-2.5 py-1 rounded-md bg-indigo-50 text-indigo-600 text-xs font-medium border border-indigo-100 cursor-pointer hover:bg-indigo-100 hover:shadow-sm transition-all"
                    >
                      👑 Owner: {{ row.owner?.email || row.owner?.email || 'Chưa gán' }}
                      <el-icon class="ml-1"><Edit /></el-icon>
                    </span>
                  </el-tooltip>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Giảng viên" min-width="220">
            <template #default="{ row }">
              <div v-if="row.instructor" class="flex items-center gap-3 py-1">
                <el-avatar
                  :size="38"
                  class="flex-shrink-0 bg-slate-100 text-slate-400"
                  icon="UserFilled"
                  src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"
                />
                <div class="flex flex-col overflow-hidden">
                  <span class="text-sm font-semibold text-slate-700 truncate">
                    {{ row.instructor.fullName || row.instructorName }}
                  </span>
                  <span class="text-xs text-slate-400 truncate">
                    {{ row.instructor.email || row.instructorEmail }}
                  </span>
                </div>
              </div>
              <div
                v-else-if="row.instructorId"
                class="text-sm text-slate-400 italic"
              >
                ID: {{ row.instructorId }} (Đang tải...)
              </div>
              <el-tag
                v-else
                type="info"
                size="small"
                class="!rounded-md border-dashed border-slate-300 bg-slate-50 text-slate-500"
              >
                Chưa phân công
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="Học phí" width="140" align="right">
            <template #default="{ row }">
              <span
                class="font-medium text-emerald-600 bg-emerald-50 px-2.5 py-1 rounded-md border border-emerald-100 text-sm"
              >
                {{ formatCurrency(row.price) }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="Sĩ số" width="120" align="center">
            <template #default="{ row }">
              <div
                class="flex flex-col items-center justify-center w-full px-2"
              >
                <span
                  class="text-sm font-semibold"
                  :class="
                    row.status === 'PENDING_DECISION'
                      ? 'text-rose-500'
                      : 'text-slate-700'
                  "
                >
                  {{ row.currentStudents || 0 }}
                  <span class="text-slate-400 font-normal"
                    >/ {{ row.targetStudentCount }}</span
                  >
                </span>
                <div
                  class="w-full bg-slate-100 h-1.5 rounded-full mt-1.5 overflow-hidden"
                  v-if="row.targetStudentCount > 0"
                >
                  <div
                    class="h-full rounded-full transition-all duration-500"
                    :class="
                      row.status === 'PENDING_DECISION'
                        ? 'bg-rose-400'
                        : 'bg-indigo-500'
                    "
                    :style="`width: ${Math.min(((row.currentStudents || 0) / row.targetStudentCount) * 100, 100)}%`"
                  ></div>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Trạng thái" width="150" align="center">
            <template #default="{ row }">
              <el-tag
                :type="getStatusColor(row.status)"
                effect="light"
                class="!rounded-full !px-3 !border-none font-medium shadow-sm"
              >
                {{ getStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>

        <el-table-column
            fixed="right"
            label="Thao tác"
            width="280"
            align="center"
          >
            <template #default="{ row }">
              <div class="flex justify-center items-center gap-2 flex-wrap py-1">
                
                <template v-if="row.status === 'PENDING_DECISION'">
                  <el-button 
                    type="danger" 
                    icon="Warning" 
                    class="animate-pulse shadow-sm !font-bold" 
                    size="small" 
                    @click="openDecisionModal(row)"
                  >
                    Xử lý gấp
                  </el-button>
                </template>

                <template v-else>
                  <el-button 
                    v-if="row.hasPendingSOS" 
                    size="small" 
                    class="!border-none !bg-amber-50 hover:!bg-amber-100 group transition-all duration-300 shadow-sm hover:shadow shadow-amber-200/50"
                    @click="handleStopSOS(row.id, row.title)"
                  >
                    <div class="flex items-center gap-1.5 px-1">
                      <el-icon class="text-amber-600 group-hover:rotate-90 transition-transform duration-500">
                        <CircleCloseFilled />
                      </el-icon>
                      <span class="font-extrabold text-[10px] tracking-tight text-amber-700 uppercase">
                        Dừng Tìm
                      </span>
                    </div>
                  </el-button>

                  <el-button 
                    v-else-if="['OPEN', 'CONFIRMED'].includes(row.status)" 
                    type="danger" 
                    plain 
                    size="small" 
                    class="shadow-sm border-rose-300"
                    @click="openSubstituteModal(row)"
                  >
                    <span class="font-extrabold text-[11px] tracking-widest text-rose-600">SOS</span>
                  </el-button>

                  <el-tooltip content="Chỉnh sửa chi tiết" placement="top" v-if="['DRAFT', 'OPEN'].includes(row.status)">
                    <el-button type="primary" plain circle size="small" @click="handleEdit(row.id)">
                      <el-icon><Edit /></el-icon>
                    </el-button>
                  </el-tooltip>

                  <el-tooltip content="Xem chi tiết" placement="top" v-else>
                    <el-button type="info" plain circle size="small" @click="handleEdit(row.id)">
                      <el-icon><View /></el-icon>
                    </el-button>
                  </el-tooltip>

                  <el-tooltip content="Đổi Trợ giảng" placement="top" v-if="['DRAFT', 'OPEN'].includes(row.status)">
                    <el-button type="warning" plain circle size="small" @click="openOperatorModal(row)">
                      <el-icon><User /></el-icon>
                    </el-button>
                  </el-tooltip>

                  <el-tooltip content="Quét điều kiện lớp" placement="top" v-if="row.status === 'OPEN'">
                    <el-button type="info" plain circle size="small" @click="handleScanClass(row.id)">
                      <el-icon class="text-blue-500"><Refresh /></el-icon>
                    </el-button>
                  </el-tooltip>

                  <el-tooltip content="Mở lớp" placement="top" v-if="row.status === 'DRAFT'">
                    <el-button type="success" plain circle size="small" @click="handlePublish(row.id)">
                      <el-icon><VideoPlay /></el-icon>
                    </el-button>
                  </el-tooltip>

                  <el-tooltip content="Chốt lớp" placement="top" v-if="row.status === 'OPEN'">
                    <el-button type="success" plain circle size="small" @click="handleConfirm(row.id)">
                      <el-icon><CircleCheck /></el-icon>
                    </el-button>
                  </el-tooltip>

                  <el-tooltip content="Hoàn thành lớp" placement="top" v-if="['CONFIRMED', 'STUDYING'].includes(row.status)">
                    <el-button type="success" plain circle size="small" @click="handleComplete(row)">
                      <el-icon><Finished /></el-icon>
                    </el-button>
                  </el-tooltip>

                  <el-tooltip content="Xóa bản nháp" placement="top" v-if="row.status === 'DRAFT'">
                    <el-button type="danger" plain circle size="small" @click="handleDelete(row.id)">
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </el-tooltip>

                  <el-tooltip content="Hủy lớp" placement="top" v-if="row.status === 'OPEN'">
                    <el-button type="danger" plain circle size="small" @click="handleCancel(row.id)">
                      <el-icon><CircleClose /></el-icon>
                    </el-button>
                  </el-tooltip>
                </template>

              </div>
            </template>
          </el-table-column>
        </el-table>

        <div
          class="flex flex-col md:flex-row justify-between items-center p-4 bg-white border-t border-slate-100 gap-4"
        >
          <span class="text-sm text-slate-500"
            >Tổng cộng: <b class="text-indigo-600 font-extrabold text-base">{{ total }}</b> lớp học</span
          >
          <el-pagination
            background
            layout="sizes, prev, pager, next, jumper"
            :page-sizes="[5, 10, 20, 50, 100]"
            :total="total"
            :page-size="filter.limit"
            :pager-count="5"
            :current-page="filter.page"
            @current-change="handlePageChange"
            @size-change="handleSizeChange"
          />
        </div>
      </div>
    </div>

    <ClassDecisionModal
      v-model:visible="decisionModal.visible"
      :class-data="decisionModal.data"
      @success="fetchData"
    />
    <TransferOwnerModal
      v-model:visible="transferModal.visible"
      :class-data="transferModal.data"
      @success="fetchData"
    />
    <SubstituteRequestModal
      v-model:visible="substituteModal.visible"
      :class-data="substituteModal.classData"
      :schedule-data="substituteModal.scheduleData"
      @success="fetchData"
    />

    <el-dialog
      v-model="operatorModal.visible"
      title="Phân công / Đổi Trợ Giảng"
      width="450px"
      class="premium-dialog custom-inherit-font"
      destroy-on-close
    >
      <div class="px-2 pb-4">
        <el-form label-position="top">
          <el-form-item label="Chọn Trợ giảng mới" class="font-bold text-slate-700">
            <el-select
              v-model="operatorModal.operatorId"
              placeholder="-- Chọn người phụ trách --"
              class="w-full premium-input"
              size="large"
              clearable
              filterable
            >
              <el-option
                v-for="op in ownerOptions"
                :key="op.id"
                :label="op.fullName ? `${op.fullName} (${op.email})` : op.email"
                :value="op.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="Trạng thái hiện tại" v-if="operatorModal.operatorId" class="font-bold text-slate-700">
            <el-tag
              :type="operatorModal.operatorStatus === 'ACCEPTED' ? 'success' : operatorModal.operatorStatus === 'REJECTED' ? 'danger' : 'warning'"
              effect="light"
              class="!rounded-md !px-4 !py-1 font-bold text-sm shadow-sm border-none"
            >
              {{ 
                operatorModal.operatorStatus === 'ACCEPTED' ? '✅ Đã đồng ý (Accepted)' : 
                operatorModal.operatorStatus === 'REJECTED' ? '❌ Từ chối (Rejected)' : 
                '⏳ Chờ xác nhận (Pending)' 
              }}
            </el-tag>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3 pt-4 border-t border-slate-100">
          <el-button @click="operatorModal.visible = false" class="!px-6 !rounded-xl">Hủy</el-button>
          <el-button 
            type="primary" 
            @click="submitChangeOperator" 
            :loading="operatorModal.loading" 
            class="!px-6 !rounded-xl font-bold"
          >
            Lưu Thay Đổi
          </el-button>
        </div>
      </template>
    </el-dialog>
    <el-dialog
      v-model="cancelModal.visible"
      title="Xác nhận Hủy Lớp"
      width="450px"
      class="premium-dialog custom-inherit-font"
      destroy-on-close
    >
      <div class="px-2 pb-4">
        <el-form label-position="top">
          <el-form-item label="Nhập lý do hủy lớp (*)" class="font-bold text-slate-700">
            <el-input
              v-model="cancelModal.reason"
              type="textarea"
              :rows="3"
              placeholder="VD: Lớp không đủ học viên, GV báo ốm..."
              class="premium-input"
            />
          </el-form-item>

          <div class="mt-2 p-3 bg-rose-50 border border-rose-100 rounded-xl">
            <el-checkbox v-model="cancelModal.isInstructorFault">
              <span class="text-rose-600 font-bold">
                Lỗi do Giảng viên bỏ lớp
              </span>
            </el-checkbox>
            <p class="text-xs text-rose-500 mt-1 ml-6 leading-relaxed">
              Đánh dấu mục này hệ thống sẽ tự động trừ <b>50 điểm KPI</b> của Giảng viên hiện tại và tự động đóng các yêu cầu SOS (nếu có).
            </p>
          </div>
        </el-form>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3 pt-4 border-t border-slate-100">
          <el-button @click="cancelModal.visible = false" class="!px-6 !rounded-xl">Đóng</el-button>
          <el-button 
            type="danger" 
            @click="submitCancelClass" 
            :loading="cancelModal.loading" 
            class="!px-6 !rounded-xl font-bold"
          >
            Hủy Lớp Ngay
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox, ElDatePicker, ElSelect, ElOption } from "element-plus";
import {
  Plus,
  Search,
  Refresh, 
  Calendar,
  View,
  Platform,
} from "@element-plus/icons-vue";
import dayjs from "dayjs";

import request from "@/shared/services/request";
import { ClassService } from "../services/class.service";
import { useClassStore } from "@/modules/class_service_management/stores/class.store"; 
import ClassDecisionModal from "@/modules/class_service_management/pages/ClassDecisionModal.vue";
import TransferOwnerModal from "@/modules/class_service_management/pages/TransferOwnerModal.vue";
import SubstituteRequestModal from "@/modules/class_service_management/pages/SubstituteRequestModal.vue";

const classStore = useClassStore();
const router = useRouter();
const loading = ref(false);
const tableData = ref([]);
const total = ref(0);
const filter = reactive({ 
  page: 1, limit: 5, keyword: "", status: "", class_type_id: 1,
  instructorId: null as number | null, ownerId: null as number | null,
  dateRange: null as any,
  capacity: "",
  sortDir: "desc" 
});

const instructorOptions = computed(() => classStore.instructors);
const ownerOptions = ref<any[]>([]);


const loadFilterOptions = async () => {
  await classStore.fetchInstructors(); // Lấy GV từ store
  try {
    const res: any = await ClassService.searchOperators(""); // Lấy Admin/Operator làm Owner
    if (res.result) ownerOptions.value = res.result;
  } catch (e) {}
};

const decisionModal = reactive({ visible: false, data: undefined as any });
const transferModal = reactive({ visible: false, data: undefined as any });
const substituteModal = reactive({
  visible: false,
  classData: undefined as any,
  scheduleData: undefined as any,
});

const openSubstituteModal = (row: any) => {
  substituteModal.classData = row;
  substituteModal.scheduleData = null;
  substituteModal.visible = true;
};

const fetchData = async () => {
  loading.value = true;
  try {
    const apiParams: any = { ...filter };

    if (apiParams.dateRange && apiParams.dateRange.length === 2) {
      apiParams.startDate = apiParams.dateRange[0] + "T00:00:00";
      apiParams.endDate = apiParams.dateRange[1] + "T23:59:59";
    }
    delete apiParams.dateRange;

    if (apiParams.capacity) {
      const [min, max] = apiParams.capacity.split('-');
      apiParams.minStudent = Number(min); 
      apiParams.maxStudent = Number(max);
    }
    delete apiParams.capacity; 

    apiParams.sort = "createdAt," + apiParams.sortDir; 
    delete apiParams.sortDir;

    const res: any = await ClassService.getClasses(apiParams);
    
    if (res.code === 1000 || res.code === 200) {
      if (res.result && res.result.content !== undefined) {
        tableData.value = res.result.content;

        // 🌟 1. THÊM DÒNG LOG NÀY ĐỂ BẮT TẬN TAY CẤU TRÚC BACKEND:
        console.log("🚀 [DEBUG] Dữ liệu phân trang BE trả về:", res.result);

        // 🌟 2. QUÉT SẠCH MỌI CẤU TRÚC PHÂN TRANG CỦA SPRING BOOT:
        total.value = 
          res.result.totalElements ??        
          res.result.total_elements ??      
          res.result.total ??                
          res.result.page?.totalElements ??  
          res.result.meta?.total ??         
          res.result.content.length ?? 0;    
          
      } else {
        tableData.value = Array.isArray(res.result) ? res.result : [];
        total.value = Array.isArray(res.result) ? res.result.length : 0;
      }
    }
  } catch (error) {
    ElMessage.error("Không thể tải danh sách lớp học");
  } finally {
    loading.value = false;
  }
};

watch(
  () => [filter.keyword, filter.status, filter.capacity, filter.instructorId, filter.ownerId, filter.dateRange, filter.sortDir], 
  (newValues, oldValues) => {
    if (JSON.stringify(newValues) !== JSON.stringify(oldValues)) {
      filter.page = 1; 
      fetchData();
    }
  },
  { deep: true }
);

// 🌟 HÀM MỚI: Gọi API quét lớp thủ công
const handleScanClass = async (id: number) => {
  try {
    await ElMessageBox.confirm(
      "Hệ thống sẽ kiểm tra sĩ số, hạn đăng ký và các điều kiện khác để xem lớp này có cần xử lý gấp không. Bạn muốn tiếp tục?", 
      "Quét kiểm tra lớp", 
      {
        confirmButtonText: "Quét ngay",
        cancelButtonText: "Hủy",
        type: "info",
      }
    );
    await ClassService.scanClass(id); 
    ElMessage.success("Đã quét xong! Dữ liệu đang được làm mới.");
    fetchData();
  } catch (e: any) {
    if (e !== "cancel") {
      ElMessage.error(e.response?.data?.message || "Lỗi khi quét lớp");
    }
  }
};

const openDecisionModal = (row: any) => {
  decisionModal.data = row;
  decisionModal.visible = true;
};
const openTransferModal = (row: any) => {
  transferModal.data = row;
  transferModal.visible = true;
};

const handlePublish = async (id: number) => {
  try {
    await ElMessageBox.confirm("Mở tuyển sinh lớp này?", "Xác nhận", {
      type: "warning",
      confirmButtonText: "Mở lớp",
    });
    await ClassService.publishClass(id);
    ElMessage.success("Mở lớp thành công!");
    fetchData();
  } catch (e: any) {
    if (e !== "cancel") {
      ElMessage.error(e.response?.data?.message || "Lỗi mở lớp");
    }
  }
};

const handleDelete = async (id: number) => {
  try {
    const { value: reason } = await ElMessageBox.prompt(
      "Vui lòng nhập lý do xóa bản nháp này:",
      "Xác nhận xóa vĩnh viễn",
      { 
        confirmButtonText: "Xóa Lớp", 
        cancelButtonText: "Đóng",
        confirmButtonClass: "el-button--danger",
        inputValidator: (value) => {
          if (!value || value.trim() === '') return 'Lý do hủy không được để trống!';
          if (value.length < 5) return 'Lý do phải có ít nhất 5 ký tự!';
          if (value.length > 255) return 'Lý do không được vượt quá 255 ký tự!';
          if (/[<>]/.test(value)) return 'Lý do không được chứa ký tự đặc biệt (<, >)!';
          return true; 
        }
      }
    );
    await ClassService.deleteClass(id); 
    ElMessage.success("Đã xóa lớp nháp");
    fetchData();
  } catch (e: any) {
    if (e !== "cancel") ElMessage.error("Lỗi xóa lớp");
  }
};

// 🌟 STATE QUẢN LÝ MODAL HỦY LỚP
const cancelModal = reactive({
  visible: false,
  loading: false,
  classId: null as number | null,
  reason: "",
  isInstructorFault: false
});

// Hàm mở Modal khi ấn nút X (Hủy) trên bảng
const handleCancel = (id: number) => {
  cancelModal.classId = id;
  cancelModal.reason = "";
  cancelModal.isInstructorFault = false;
  cancelModal.visible = true;
};

// Hàm gửi API
const submitCancelClass = async () => {
  // Validate bằng tay (y hệt code cũ của bạn)
  const val = cancelModal.reason;
  if (!val || val.trim() === '') return ElMessage.warning('Lý do hủy không được để trống!');
  if (val.length < 5) return ElMessage.warning('Lý do phải có ít nhất 5 ký tự!');
  if (val.length > 255) return ElMessage.warning('Lý do không được vượt quá 255 ký tự!');
  if (/[<>]/.test(val)) return ElMessage.warning('Lý do không được chứa ký tự đặc biệt (<, >)!');

  cancelModal.loading = true;
  try {
    // Gọi API truyền Object thay vì chỉ truyền String
    await ClassService.cancelClass(Number(cancelModal.classId), {
      reason: cancelModal.reason,
      isInstructorFault: cancelModal.isInstructorFault
    });
    
    ElMessage.success("Đã hủy lớp thành công!");
    cancelModal.visible = false;
    fetchData(); // Tải lại bảng
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Lỗi khi hủy lớp");
  } finally {
    cancelModal.loading = false;
  }
};

// 🌟 ĐÃ SỬA: Quét toàn bộ các biến có thể chứa thông tin lịch học
const getScheduleTime = (row: any) => {
  // 1. Trường hợp Backend trả về mảng schedules
  if (row.schedules && row.schedules.length > 0) {
    const s = row.schedules[0];
    const date = dayjs(s.startTime || s.start).format("DD/MM/YYYY");
    const start = dayjs(s.startTime || s.start).format("HH:mm");
    const end = dayjs(s.endTime || s.end).format("HH:mm");
    return `${date} (${start} - ${end})`;
  }
  
  // 2. Trường hợp Backend trả về trực tiếp startTime / endTime ở ngoài
  if (row.startTime && row.endTime) {
    const date = dayjs(row.startTime).format("DD/MM/YYYY");
    const start = dayjs(row.startTime).format("HH:mm");
    const end = dayjs(row.endTime).format("HH:mm");
    return `${date} (${start} - ${end})`;
  }

  return "Chưa xếp lịch";
};

// 🌟 ĐÃ SỬA: Hàm hoàn thành lớp có validate thời gian
const handleComplete = async (row: any) => {
  // 1. Validate thời gian
  const endDateTimeStr = getClassEndTime(row);
  
  if (endDateTimeStr) {
    const endTime = dayjs(endDateTimeStr);
    const now = dayjs();
    
    if (now.isBefore(endTime)) {
      ElMessage.warning(`Chưa đến hạn! Lớp học này dự kiến kết thúc vào lúc ${endTime.format('HH:mm DD/MM/YYYY')}.`);
      return;
    }
  } else {
    // Nếu lớp hoàn toàn chưa được xếp lịch (không có endTime)
    ElMessage.error("Lớp học này chưa có lịch trình kết thúc rõ ràng để hoàn thành!");
    return;
  }

  // 2. Xác nhận
  try {
    await ElMessageBox.confirm(
      `Đánh dấu hoàn thành lớp "${row.title}"? Lớp sẽ được chuyển sang trạng thái COMPLETED.`, 
      "Xác nhận hoàn thành", 
      {
        confirmButtonText: "Đã hoàn thành",
        cancelButtonText: "Hủy",
        type: "success",
      }
    );
    
    // 3. Gọi API (Lưu ý: Đảm bảo ClassService của bạn có hàm completeClass, hoặc dùng closeClass nếu BE map status theo API đó)
    await ClassService.completeClass(row.id); 
    
    ElMessage.success("Đã hoàn thành lớp học thành công!");
    fetchData();
  } catch (e: any) {
    if (e !== "cancel") {
      ElMessage.error(e.response?.data?.message || "Lỗi khi cập nhật trạng thái lớp");
    }
  }
};

const handleConfirm = async (id: number) => {
  try {
    // Thêm đoạn xác nhận này vào để an toàn
    await ElMessageBox.confirm("Bạn có chắc chắn muốn chốt lớp này không?", "Xác nhận", {
      confirmButtonText: "Chốt lớp",
      cancelButtonText: "Hủy",
      type: "warning",
    });

    await ClassService.confirmClass(id);
    ElMessage.success("Đã chốt lớp!");
    fetchData();
  } catch (e: any) {
    if (e !== "cancel") ElMessage.error(e.response?.data?.message || "Lỗi chốt lớp");
  }
};

const handleStopSOS = async (id: number, title: string) => {
  try {
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn dừng tìm kiếm giảng viên dạy thay cho lớp "${title}"? Tất cả lời mời đã gửi sẽ bị hủy.`,
      "Dừng tìm kiếm SOS",
      {
        confirmButtonText: "Xác nhận dừng",
        cancelButtonText: "Bỏ qua",
        type: "warning",
      }
    );
    await ClassService.stopSOS(id);
    
    ElMessage.success("Đã dừng tìm kiếm và gỡ bỏ các lời mời.");
    fetchData();
  } catch (e: any) {
    if (e !== "cancel") {
      ElMessage.error(e.response?.data?.message || "Lỗi khi dừng tìm kiếm");
    }
  }
};

const handleEdit = (id: number) => {
  router.push(`/admin/classes/${id}/edit`);
};
const handlePageChange = (page: number) => {
  filter.page = page;
  fetchData();
};
const handleSizeChange = (size: number) => {
  filter.limit = size;
  filter.page = 1; // Tự động quay về trang 1 khi đổi số lượng
  fetchData();
};

const formatCurrency = (value: number) =>
  new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(
    value,
  );
const formatDate = (date: string) =>
  date ? dayjs(date).format("DD/MM/YYYY HH:mm") : "--";

const getStatusColor = (status: string) => {
  switch (status) {
    case "DRAFT": return "info";
    case "OPEN": return "success";
    case "CONFIRMED": return "primary";
    case "STUDYING": return "warning"; 
    case "PENDING_DECISION": return "danger";
    case "CLOSED": return "info";
    case "CANCELLED": return "danger";
    case "COMPLETED": return "success";
    default: return "info";
  }
};

const getStatusLabel = (status: string) => {
  switch (status) {
    case "PENDING_DECISION": return "Chờ duyệt";
    case "CONFIRMED": return "Đã chốt";
    case "STUDYING": return "Đang học"; 
    case "DRAFT": return "Nháp";
    case "OPEN": return "Đang mở";
    case "CLOSED": return "Đã đóng";
    case "CANCELLED": return "Đã hủy";
    case "COMPLETED": return "Đã hoàn thành";
    default: return status;
  }
};

const operatorModal = reactive({
  visible: false,
  loading: false,
  classId: null as number | null,
  operatorId: null as number | null,
  operatorStatus: null as string | null
});

const openOperatorModal = (row: any) => {
  operatorModal.classId = row.id;
  // Gán giá trị cũ nếu có
  operatorModal.operatorId = row.operatorId || row.operator?.id || null;
  operatorModal.operatorStatus = row.operatorStatus || 'PENDING';
  operatorModal.visible = true;
};

const submitChangeOperator = async () => {
  if (!operatorModal.operatorId) {
    return ElMessage.warning("Vui lòng chọn Trợ giảng!");
  }
  
  operatorModal.loading = true;
  try {
    // Sử dụng ClassService thay vì request trực tiếp
    await ClassService.changeOperator(
      Number(operatorModal.classId), 
      operatorModal.operatorId
    );
    
    ElMessage.success("Đổi trợ giảng thành công!");
    operatorModal.visible = false;
    fetchData(); // Tải lại danh sách lớp học
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Có lỗi xảy ra khi đổi trợ giảng");
  } finally {
    operatorModal.loading = false;
  }
};

// 🌟 HÀM MỚI: Lấy thời gian kết thúc cuối cùng của lớp
const getClassEndTime = (row: any) => {
  if (row.schedules && row.schedules.length > 0) {
    const lastSession = [...row.schedules].sort((a, b) => 
      dayjs(b.endTime || b.end).valueOf() - dayjs(a.endTime || a.end).valueOf()
    )[0];
    return lastSession.endTime || lastSession.end;
  }
  if (row.endTime) {
    return row.endTime;
  }
  return null;
};

onMounted(() => {
  loadFilterOptions(); 
  fetchData();
});
</script>

<style scoped>
/* 1. KẾ THỪA FONT CHỮ TOÀN BỘ TỪ SYSTEM/PORTAL CỦA BẠN */
.custom-inherit-font {
  font-family: inherit !important;
}
.shadow-amber-glow {
  animation: amber-pulse 2s infinite;
}

@keyframes amber-pulse {
  0% { box-shadow: 0 0 0 0 rgba(245, 158, 11, 0.4); }
  70% { box-shadow: 0 0 0 6px rgba(245, 158, 11, 0); }
  100% { box-shadow: 0 0 0 0 rgba(245, 158, 11, 0); }
}

/* 2. CHỈNH SỬA LẠI CSS TABLE ĐỂ KHÔNG PHÁ VỠ CẤU TRÚC MẶC ĐỊNH */
:deep(.custom-clean-table.el-table) {
  --el-table-border-color: #f1f5f9;
  --el-table-header-bg-color: #f8fafc;
  --el-table-row-hover-bg-color: #f8fafc;
  --el-table-bg-color: #ffffff;
}
:deep(.custom-clean-table.el-table th.el-table__cell) {
  color: #64748b;
  font-weight: 600;
  text-transform: uppercase;
  font-size: 11px;
  letter-spacing: 0.05em;
  border-right: none !important;
  background-color: #f8fafc !important;
}
:deep(.custom-clean-table.el-table td.el-table__cell) {
  border-right: none !important;
}
:deep(.custom-clean-table.el-table::before) {
  display: none;
}

/* 3. INPUT VÀ SELECT BO GÓC NHẸ NHÀNG */
:deep(.custom-radius .el-input__wrapper),
:deep(.custom-radius .el-select__wrapper) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background-color: #fff;
}
:deep(.custom-radius .el-input__wrapper.is-focus),
:deep(.custom-radius .el-select__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #4f46e5 inset;
}

/* 4. HIỆU ỨNG NHẤP NHÁY VÀ GLOW CHO NÚT CẢNH BÁO (Warning) */
.animate-pulse {
  animation: pulse 1.5s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}
@keyframes pulse {
  0%,
  100% {
    opacity: 1;
    transform: scale(1);
    box-shadow: 0 0 0 0 rgba(244, 63, 94, 0.7);
  }
  50% {
    opacity: 0.8;
    transform: scale(1.05);
    box-shadow: 0 0 0 6px rgba(244, 63, 94, 0);
  }
}

/* Xóa viền đen ở các el-button khi active (Lỗi mặc định của trình duyệt) */
:deep(.el-button:focus) {
  outline: none;
}
:deep(.el-popper) {
  max-width: 400px;
  line-height: 1.4;
  font-size: 13px;
  border-radius: 8px !important;
}
</style>

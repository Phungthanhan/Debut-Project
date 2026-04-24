<template>
  <div class="p-6 max-w-7xl mx-auto hide-scrollbar bg-[#F8FAFC] min-h-screen">
    <div class="flex flex-col sm:flex-row sm:justify-between sm:items-center gap-4 mb-8 bg-white p-6 md:p-8 rounded-3xl border border-gray-200 shadow-sm relative overflow-hidden">
      <div class="relative z-10">
        <div class="inline-flex items-center gap-2 bg-indigo-50 text-indigo-600 px-3 py-1.5 rounded-full text-xs font-bold uppercase tracking-wider mb-4 border border-indigo-100">
          <Users class="w-4 h-4" /> Quản trị Nhân sự
        </div>
        <h1 class="text-3xl font-black text-gray-900 tracking-tight flex items-center gap-3">
          Điều phối Lộ trình Học tập
        </h1>
        <p class="text-gray-500 text-base mt-2 max-w-2xl leading-relaxed">
          Theo dõi tiến độ, điểm số và điều phối lộ trình đào tạo bắt buộc cho mạng lưới Nhân sự & Đối tác.
        </p>
      </div>
      <div class="relative z-10">
        <el-button @click="fetchData" size="large" class="!rounded-xl !p-3 hover-lift shadow-sm border-gray-200 text-gray-600 hover:text-indigo-600">
          <RefreshCcw class="w-5 h-5" />
        </el-button>
      </div>
      <div class="absolute top-0 right-0 -translate-y-1/4 translate-x-1/4 w-48 h-48 bg-gradient-to-br from-indigo-50 to-blue-50 opacity-80 rounded-full blur-3xl pointer-events-none"></div>
    </div>

    <div class="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm mb-6 flex flex-wrap gap-4 items-center justify-between transition-all">
      <div class="flex flex-wrap gap-4 flex-1">
        <el-input v-model="searchQuery" placeholder="Tìm tên hoặc SĐT..." class="!rounded-xl w-full sm:w-64" size="large" clearable>
          <template #prefix><Search class="w-4 h-4 text-gray-400" /></template>
        </el-input>
        
        <el-select v-model="filterStatus" placeholder="Trạng thái gán" size="large" class="w-full sm:w-48 !rounded-xl" clearable>
          <template #prefix><Filter class="w-4 h-4 text-gray-400" /></template>
          <el-option label="Đã có lộ trình" value="assigned" />
          <el-option label="Chưa gán lộ trình" value="unassigned" />
        </el-select>

        <el-select v-model="filterPathId" placeholder="Lọc theo Lộ trình" size="large" class="w-full sm:w-64 !rounded-xl" clearable filterable>
          <template #prefix><Map class="w-4 h-4 text-gray-400" /></template>
          <el-option v-for="p in store.paths" :key="p.id" :label="p.title" :value="p.id" />
        </el-select>

        <el-date-picker
          v-model="filterDateRange"
          type="daterange"
          range-separator="-"
          start-placeholder="Hạn chót từ"
          end-placeholder="Đến ngày"
          format="DD/MM/YYYY"
          size="large"
          class="!rounded-xl !w-full sm:!w-72"
          clearable
        />
      </div>

      <div v-if="selectedUsers.length > 1" class="flex items-center gap-4 animate-fade-in bg-indigo-50/80 px-5 py-2.5 rounded-xl border border-indigo-100 mt-2 xl:mt-0 shadow-sm">
        <span class="text-sm font-semibold text-gray-600 flex items-center gap-2">
          <CheckSquare class="w-4 h-4 text-indigo-500" />
          Đã chọn: <span class="text-indigo-600 font-black text-lg">{{ selectedUsers.length }}</span> nhân sự
        </span>
        <div class="h-6 w-px bg-indigo-200"></div>
        <el-button type="primary" class="!rounded-lg !bg-indigo-600 !border-none font-bold shadow-md shadow-indigo-200 hover-lift" @click="showBulkModal = true">
          <Zap class="w-4 h-4 mr-2" /> Gán chung
        </el-button>
      </div>
    </div>

    <div class="bg-white rounded-3xl border border-gray-100 shadow-sm overflow-hidden p-2">
      <el-table
        :data="filteredTableData"
        v-loading="store.isLoading"
        class="custom-table"
        style="width: 100%"
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" :selectable="canSelectRow" />

        <el-table-column label="Thông tin nhân sự" min-width="240">
          <template #default="{ row }">
            <div class="flex items-center gap-4 py-2">
              <el-avatar :size="46" class="!bg-indigo-50 !text-indigo-600 font-black text-lg border border-indigo-100">
                {{ row.fullName ? row.fullName.charAt(0).toUpperCase() : "U" }}
              </el-avatar>
              <div>
                <p class="font-bold text-gray-900 text-sm">{{ row.fullName || "Chưa cập nhật tên" }}</p>
                <p class="text-xs font-medium text-gray-500 mt-1 flex items-center gap-1.5">
                  <Phone class="w-3 h-3 text-gray-400" /> {{ row.phone || "Chưa cập nhật" }}
                </p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Lộ trình đang tham gia" min-width="260">
          <template #default="{ row }">
            <div v-if="row.activePaths && row.activePaths.length > 0" class="flex flex-col gap-2.5 py-2">
              
              <div v-for="(path, index) in row.activePaths" :key="index" 
                    class="flex items-center justify-between px-3 py-2 bg-white rounded-xl border border-gray-200 shadow-sm transition-all hover:border-red-200 hover:bg-red-50/30 group">
                
                <div class="flex items-center gap-2 text-gray-700 text-xs font-bold pr-2">
                  <Map class="w-4 h-4 shrink-0 text-indigo-500" /> 
                  <span class="line-clamp-2 leading-tight uppercase tracking-tighter">{{ path.pathName }}</span>
                </div>
                
                <el-tooltip content="Gỡ lộ trình này" placement="top">
                  <button @click.stop="handleUnassignPath(row, path)" 
                          class="flex items-center justify-center w-7 h-7 rounded-lg bg-red-50 text-red-500 border border-red-100 hover:bg-red-500 hover:text-white transition-all shrink-0 shadow-sm">
                    <Trash2 class="w-4 h-4" /> </button>
                </el-tooltip>
              </div>

            </div>
            <div v-else>
              <span class="inline-flex items-center gap-1.5 px-3 py-1.5 bg-gray-50 text-gray-400 text-xs font-semibold rounded-lg border border-gray-100 italic">
                <LayoutTemplate class="w-3.5 h-3.5" /> Chưa phân bổ
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Tiến độ học tập" min-width="280">
          <template #default="{ row }">
            <template v-if="row.currentPathId">
              <div class="mb-2">
                <div v-if="row.isCompletedIntro" class="flex items-center gap-1.5 text-emerald-600 font-bold text-sm">
                  <GraduationCap class="w-4 h-4" /> Đã Tốt nghiệp
                </div>
                <div v-else-if="row.pathDeadlineAt">
                  <div v-if="getDaysLeft(row.pathDeadlineAt) < 0" class="flex items-center gap-1.5 text-red-500 font-bold text-sm">
                    <AlertCircle class="w-4 h-4" /> Đã quá hạn 
                    <span class="text-xs font-medium text-red-400">({{ formatDate(row.pathDeadlineAt) }})</span>
                  </div>
                  <div v-else-if="getDaysLeft(row.pathDeadlineAt) <= 2" class="flex items-center gap-1.5 text-amber-500 font-bold text-sm">
                    <AlertTriangle class="w-4 h-4" /> Còn {{ getDaysLeft(row.pathDeadlineAt) }} ngày 
                    <span class="text-xs font-medium text-amber-400">({{ formatDate(row.pathDeadlineAt) }})</span>
                  </div>
                  <div v-else class="flex items-center gap-1.5 text-blue-600 font-bold text-sm">
                    <Clock class="w-4 h-4" /> Đang tiến hành 
                    <span class="text-xs font-medium text-blue-400">({{ formatDate(row.pathDeadlineAt) }})</span>
                  </div>
                </div>
                <div v-else class="flex items-center gap-1.5 text-gray-500 font-bold text-sm">
                  <Infinity class="w-4 h-4" /> Không giới hạn hạn chót
                </div>
              </div>

              <div class="flex items-center gap-3 mt-3">
                <el-progress :percentage="row.progress || 0" :color="getProgressColor(row.progress || 0)" class="flex-1" :show-text="false" :stroke-width="8" />
                <span class="text-xs font-black w-10 text-right" :class="(row.progress || 0) === 100 ? 'text-emerald-600' : 'text-gray-700'">{{ row.progress || 0 }}%</span>
              </div>
              <div class="text-[11px] font-medium text-gray-400 mt-1 mb-3">Hoàn thành: {{ row.completedCourses || 0 }}/{{ row.totalCourses || 0 }} khóa học</div>

              <div v-if="(row.progress || 0) > 0" class="mt-3 pt-3 border-t border-gray-50 flex items-center justify-between">
                <span class="text-xs font-semibold text-gray-400 flex items-center gap-1"><FileText class="w-3.5 h-3.5"/> Bài kiểm tra:</span>
                
                <span v-if="row.quizStatus === 'COMPLETED' && row.isPassed" class="inline-flex items-center gap-1 px-2 py-1 bg-emerald-50 text-emerald-700 rounded text-[11px] font-bold border border-emerald-100">
                  <CheckCircle2 class="w-3 h-3" /> Đạt ({{ row.quizScore }})
                </span>
                <span v-else-if="row.quizStatus === 'COMPLETED' && !row.isPassed" class="inline-flex items-center gap-1 px-2 py-1 bg-red-50 text-red-700 rounded text-[11px] font-bold border border-red-100">
                  <XCircle class="w-3 h-3" /> Trượt ({{ row.quizScore }})
                </span>
                <span v-else-if="row.quizStatus === 'PENDING'" class="inline-flex items-center gap-1 px-2 py-1 bg-amber-50 text-amber-700 rounded text-[11px] font-bold border border-amber-100">
                  <Hourglass class="w-3 h-3" /> Chờ chấm
                </span>
                <span v-else class="inline-flex items-center gap-1 px-2 py-1 bg-gray-50 text-gray-500 rounded text-[11px] font-medium border border-gray-200">
                  <MinusCircle class="w-3 h-3" /> Chưa làm
                </span>
              </div>
            </template>
            <template v-else>
              <div class="flex items-center gap-2 text-gray-400 italic text-sm py-4">
                <FolderMinus class="w-4 h-4" /> Chưa phát sinh dữ liệu
              </div>
            </template>
          </template>
        </el-table-column>

        <el-table-column label="Điều phối" width="240" align="right">
          <template #default="{ row }">
            <div class="flex flex-col gap-2.5">
              <el-button 
                type="primary" 
                class="!font-bold !rounded-lg w-full !ml-0 shadow-sm"
                @click="openAssignModal(row)"
              >
                <Plus class="w-4 h-4 mr-1" /> Gán thêm lộ trình
              </el-button>
              
              <el-button 
                v-if="row.currentPathId"
                class="!font-semibold !rounded-lg w-full !ml-0 border-gray-200 text-gray-600 hover:text-indigo-600 hover:border-indigo-300 hover:bg-indigo-50 transition-colors flex items-center justify-center gap-2" 
                @click="openExtendModal(row)"
              >
                <CalendarClock class="w-4 h-4" /> Gia hạn Deadline
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="showExtendModal" width="450px" class="!rounded-3xl custom-dialog" :show-close="false">
      <template #header>
        <div class="flex items-center gap-3 text-gray-900 font-black text-xl">
          <CalendarClock class="w-6 h-6 text-indigo-600" /> Gia hạn Lộ trình
        </div>
      </template>
      <div class="space-y-5">
        <div class="bg-gray-50 p-4 rounded-xl border border-gray-200 flex items-center gap-3">
          <div class="w-10 h-10 rounded-full bg-white flex items-center justify-center border border-gray-200 shadow-sm">
            <User class="w-5 h-5 text-gray-500" />
          </div>
          <div>
            <p class="text-xs text-gray-500 font-semibold uppercase tracking-wider">Nhân sự thực hiện</p>
            <p class="text-base font-black text-gray-900">{{ selectedUserToExtend?.fullName }}</p>
          </div>
        </div>

        <div>
          <label class="block text-sm font-bold text-gray-700 mb-2">Chọn Lộ trình cần gia hạn</label>
          <el-select v-model="selectedPathToExtendId" placeholder="Chọn lộ trình..." size="large" class="w-full !rounded-xl" @change="onPathExtendChange">
            <el-option v-for="path in selectedUserToExtend?.activePaths" 
                        :key="path.pathId" 
                        :label="path.pathName" 
                        :value="path.pathId" />
          </el-select>
        </div>

        <div>
          <label class="block text-sm font-bold text-gray-700 mb-2">Cập nhật Hạn chót mới (Deadline)</label>
          <el-date-picker
            v-model="newDeadline"
            type="datetime"
            placeholder="Chọn ngày và giờ..."
            format="DD/MM/YYYY HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
            size="large"
            class="!w-full !rounded-xl"
            :disabled-date="disabledPastDates"
          />
        </div>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3 pt-2">
          <el-button @click="showExtendModal = false" class="!rounded-xl !h-11 px-6 font-semibold text-gray-600 border-gray-200">Hủy bỏ</el-button>
          <el-button type="primary" @click="executeExtendDeadline" :loading="store.isSubmitting" class="!rounded-xl !h-11 px-8 !bg-indigo-600 !border-none font-bold hover-lift shadow-md shadow-indigo-200">Lưu thay đổi</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="showAssignModal" width="450px" class="!rounded-3xl custom-dialog" :show-close="false">
      <template #header>
        <div class="flex items-center gap-3 text-gray-900 font-black text-xl">
          <Map class="w-6 h-6 text-indigo-600" /> Gán lộ trình mới
        </div>
      </template>
      <div class="space-y-5">
        <div class="bg-gray-50 p-4 rounded-xl border border-gray-200 flex items-center gap-3">
          <div class="w-10 h-10 rounded-full bg-white flex items-center justify-center border border-gray-200 shadow-sm">
            <User class="w-5 h-5 text-gray-500" />
          </div>
          <div>
            <p class="text-xs text-gray-500 font-semibold uppercase tracking-wider">Nhân sự</p>
            <p class="text-base font-black text-gray-900">{{ selectedUserToAssign?.fullName }}</p>
          </div>
        </div>

        <div>
          <label class="block text-sm font-bold text-gray-700 mb-2">Chọn Lộ trình đào tạo</label>
          <el-select v-model="newPathToAssignId" placeholder="-- Chọn lộ trình --" size="large" class="w-full !rounded-xl" filterable>
            <el-option 
              v-for="p in store.paths" 
              :key="p.id" 
              :label="p.title" 
              :value="p.id"
              :disabled="isPathAlreadyAssigned(p.id)"
            >
              <div class="flex items-center justify-between w-full">
                <div class="flex items-center gap-2 font-medium" :class="isPathAlreadyAssigned(p.id) ? 'text-gray-400' : 'text-gray-700'">
                  <Map class="w-4 h-4" :class="isPathAlreadyAssigned(p.id) ? 'text-gray-400' : 'text-indigo-400'" /> 
                  {{ p.title }}
                </div>
                <span v-if="isPathAlreadyAssigned(p.id)" class="text-xs text-red-400 font-bold italic">Đã tham gia</span>
              </div>
            </el-option>
          </el-select>
        </div>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3 pt-2">
          <el-button @click="showAssignModal = false" class="!rounded-xl !h-11 px-6 font-semibold text-gray-600 border-gray-200">Hủy bỏ</el-button>
          <el-button type="primary" @click="executeSingleAssign" :loading="store.isSubmitting" class="!rounded-xl !h-11 px-8 !bg-indigo-600 !border-none font-bold hover-lift shadow-md shadow-indigo-200">
            Lưu phân bổ
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="showBulkModal" width="450px" class="!rounded-3xl custom-dialog" :show-close="false">
      <template #header>
        <div class="flex items-center gap-3 text-gray-900 font-black text-xl">
          <Zap class="w-6 h-6 text-indigo-600" /> Phân bổ Hàng loạt
        </div>
      </template>
      <div class="space-y-5">
        <div class="bg-indigo-50 p-4 rounded-xl border border-indigo-100 flex gap-3">
          <Info class="w-5 h-5 text-indigo-500 shrink-0 mt-0.5" />
          <p class="text-sm text-indigo-900 font-medium leading-relaxed">
            Hệ thống sẽ áp dụng Lộ trình mới cho <b class="text-indigo-700 font-black text-base">{{ selectedUsers.length }}</b> nhân sự hợp lệ đã được tick chọn (Bỏ qua những người đã tốt nghiệp).
          </p>
        </div>
        <div>
          <label class="block text-sm font-bold text-gray-700 mb-2">Chọn Lộ trình chuẩn</label>
          <el-select v-model="bulkPathId" placeholder="-- Click để chọn lộ trình --" size="large" class="w-full !rounded-xl" filterable>
            <el-option v-for="p in store.paths" :key="p.id" :label="p.title" :value="p.id">
                <div class="flex items-center gap-2 font-medium text-gray-700"><Map class="w-4 h-4 text-indigo-400" /> {{ p.title }}</div>
            </el-option>
          </el-select>
        </div>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3 pt-2">
          <el-button @click="showBulkModal = false" 
                    class="!rounded-xl !h-11 px-6 font-bold text-gray-500 bg-gray-100 border-none hover:!bg-gray-200 transition-all">
            Hủy
          </el-button>
          
          <el-button type="primary" @click="executeBulkAssign" :loading="store.isSubmitting" 
                    class="!rounded-xl !h-11 px-8 !bg-indigo-600 !border-none font-bold hover-lift shadow-md shadow-indigo-200">
            Thực thi ngay
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useLmsAdminStore } from "../stores/lms-admin.store";
import { ElMessage, ElMessageBox } from "element-plus";
import dayjs from "dayjs";

// IMPORT 100% SVG ICONS TỪ LUCIDE
import {
  Users, Plus, RefreshCcw, Search, Filter, Map, CheckSquare, Zap, Phone, LayoutTemplate,
  GraduationCap, AlertCircle, AlertTriangle, Clock, Infinity, FileText, CheckCircle2,
  XCircle, Hourglass, MinusCircle, FolderMinus, CalendarClock, User, Info, Trash2
} from "lucide-vue-next";

const store = useLmsAdminStore();

// --- STATE ---
const searchQuery = ref("");
const filterStatus = ref("");
const filterPathId = ref<number | null>(null);
const filterDateRange = ref<any>(null);
const selectedPathToExtendId = ref<number | null>(null);
const selectedUsers = ref<number[]>([]);
const showBulkModal = ref(false);
const bulkPathId = ref<number | null>(null);
const showAssignModal = ref(false);
const selectedUserToAssign = ref<any>(null);
const newPathToAssignId = ref<number | null>(null);
const showExtendModal = ref(false);
const selectedUserToExtend = ref<any>(null);
const newDeadline = ref<string>("");
const localEmployees = ref<any[]>([]);

const openAssignModal = (row: any) => {
  selectedUserToAssign.value = row;
  newPathToAssignId.value = null; // Mặc định là trống
  showAssignModal.value = true;
};

const executeSingleAssign = async () => {
  if (!newPathToAssignId.value) {
    ElMessage.warning("Vui lòng chọn một lộ trình để gán!");
    return;
  }

  const success = await store.assignPathToEmployee(selectedUserToAssign.value.userId, newPathToAssignId.value);
  if (success) {
    showAssignModal.value = false;
    ElMessage({
      message: 'Đã gán thêm lộ trình. Lưu ý: Bảng này đang hiển thị Lộ trình gần nhất của nhân sự.',
      type: 'success',
      duration: 5000
    });
    fetchData(); 
  }
};

const onPathExtendChange = (val: number) => {
  const selectedPath = selectedUserToExtend.value?.activePaths?.find((p: any) => p.pathId === val);
  if (selectedPath && selectedPath.deadlineAt) {
    newDeadline.value = selectedPath.deadlineAt;
  } else {
    newDeadline.value = dayjs().add(7, "day").format("YYYY-MM-DDTHH:mm:ss");
  }
};

const isPathAlreadyAssigned = (pathId: number) => {
  if (!selectedUserToAssign.value || !selectedUserToAssign.value.activePaths) return false;
  return selectedUserToAssign.value.activePaths.some((ap: any) => ap.pathId === pathId);
};

const handleUnassignPath = async (row: any, path: any) => {
  try {
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn gỡ "${path.pathName}" khỏi nhân sự ${row.fullName}? Mọi tiến độ dở dang của nhân sự với lộ trình này sẽ bị xóa.`,
      'Cảnh báo Gỡ Lộ trình',
      { confirmButtonText: 'Đồng ý gỡ', cancelButtonText: 'Hủy bỏ', type: 'error', customClass: 'custom-confirm-box' }
    );
  } catch (e) {
    return; 
  }

  const success = await store.unassignPath(row.userId, path.pathId);
  if (success) {
    fetchData(); 
  }
};

// --- METHODS ---
const fetchData = async () => {
  await store.fetchPaths();
  await store.fetchEmployeesWithPaths();
  localEmployees.value = store.employees.map((e) => ({
    ...e,
    selectedPathId: e.currentPathId,
  }));
};

const canSelectRow = (row: any) => {
  return !row.isCompletedIntro;
};

const filteredTableData = computed(() => {
  return localEmployees.value.filter((e) => {
    const searchLower = searchQuery.value.toLowerCase();
    const matchSearch = (e.fullName || "").toLowerCase().includes(searchLower) || (e.phone || "").includes(searchLower);

    let matchStatus = true;
    if (filterStatus.value === "assigned") matchStatus = !!e.currentPathId;
    if (filterStatus.value === "unassigned") matchStatus = !e.currentPathId;

    const matchPath = filterPathId.value ? e.currentPathId === filterPathId.value : true;

    let matchDate = true;
    if (filterDateRange.value && filterDateRange.value.length === 2) {
      if (!e.pathDeadlineAt) matchDate = false;
      else {
        const startTimestamp = dayjs(filterDateRange.value[0]).startOf('day').valueOf();
        const endTimestamp = dayjs(filterDateRange.value[1]).endOf('day').valueOf();
        const userDeadlineTimestamp = dayjs(e.pathDeadlineAt).valueOf();
        matchDate = userDeadlineTimestamp >= startTimestamp && userDeadlineTimestamp <= endTimestamp;
      }
    }

    return matchSearch && matchStatus && matchPath && matchDate;
  });
});

const handleSelectionChange = (rows: any[]) => {
  selectedUsers.value = rows.map((r) => r.userId);
};

const executeBulkAssign = async () => {
  if (selectedUsers.value.length === 0) return;

  if (!bulkPathId.value) {
    ElMessage.warning("Vui lòng chọn một lộ trình để phân bổ hàng loạt!");
    return;
  }

  try {
    await ElMessageBox.confirm(
      `Thao tác này sẽ áp dụng Lộ trình mới cho ${selectedUsers.value.length} nhân sự. Lịch sử học tập dở dang của họ (nếu có) có thể bị ảnh hưởng. Bạn có chắc chắn?`,
      'Xác nhận Phân bổ hàng loạt',
      { confirmButtonText: 'Tiến hành gán', cancelButtonText: 'Hủy thao tác', type: 'info', customClass: 'custom-confirm-box' }
    );
  } catch (e) {
      return;
  }

  const success = await store.bulkAssignPathToEmployees(selectedUsers.value, bulkPathId.value);
  if (success) {
    showBulkModal.value = false;
    bulkPathId.value = null;
    fetchData();
  }
};

const getProgressColor = (percentage: number) => {
  if (percentage < 30) return '#ef4444'; // Red
  if (percentage < 80) return '#f59e0b'; // Amber
  return '#10b981'; // Emerald
};

const formatDate = (dateString: string) => {
  if (!dateString) return "";
  return dayjs(dateString).format("DD/MM/YYYY HH:mm");
};

const getDaysLeft = (dateString: string) => {
  if (!dateString) return 999;
  return dayjs(dateString).diff(dayjs(), "day");
};

const disabledPastDates = (time: Date) => {
  return time.getTime() < Date.now() - 8.64e7; // Không cho chọn ngày trong quá khứ
};

const openExtendModal = (row: any) => {
  selectedUserToExtend.value = row;
  selectedPathToExtendId.value = row.currentPathId; 
  newDeadline.value = row.pathDeadlineAt || dayjs().add(7, "day").format("YYYY-MM-DDTHH:mm:ss");
  showExtendModal.value = true;
};

const executeExtendDeadline = async () => {
  if (!selectedPathToExtendId.value) {
    ElMessage.warning("Vui lòng chọn lộ trình cần gia hạn!");
    return;
  }
  if (!newDeadline.value) {
    ElMessage.warning("Vui lòng chọn ngày hạn chót mới!");
    return;
  }
  
  const success = await store.extendDeadline(
    selectedUserToExtend.value.userId, 
    { pathId: selectedPathToExtendId.value, newDeadline: newDeadline.value }
  );
  
  if (success) {
    showExtendModal.value = false;
    fetchData();
  }
};

onMounted(() => {
  fetchData();
});
</script>

<style scoped>
/* Apple-inspired Table Styling */
.custom-table {
  --el-table-border-color: #f1f5f9;
  --el-table-header-bg-color: #f8fafc;
  --el-table-header-text-color: #64748b;
  border-radius: 12px;
}
:deep(.el-table th.el-table__cell) {
  font-weight: 800 !important;
  text-transform: uppercase;
  font-size: 11px;
  letter-spacing: 0.05em;
  padding: 16px 0;
}
:deep(.el-table__row) {
  transition: background-color 0.2s ease;
}
:deep(.el-table__row:hover > td.el-table__cell) {
  background-color: #f8fafc !important;
}

/* Customizing Select inputs */
:deep(.el-select .el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
}
:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #4f46e5 inset !important;
}

/* Customizing Dialogs to look like iOS modals */
:deep(.custom-dialog) {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}
:deep(.custom-dialog .el-dialog__header) {
  background: #ffffff;
  margin-bottom: 0;
  padding: 24px 24px 16px;
  border-bottom: 1px solid #f1f5f9;
}
:deep(.custom-dialog .el-dialog__body) {
  padding: 24px;
  background: #ffffff;
}
:deep(.custom-dialog .el-dialog__footer) {
  padding: 16px 24px 24px;
  border-top: 1px solid #f1f5f9;
  background: #f8fafc;
}

/* Smooth hover animations */
.hover-lift {
  transition: transform 0.2s cubic-bezier(0.4, 0, 0.2, 1), box-shadow 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}
.hover-lift:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 15px -3px rgba(79, 70, 229, 0.2), 0 4px 6px -2px rgba(79, 70, 229, 0.1);
}
</style>
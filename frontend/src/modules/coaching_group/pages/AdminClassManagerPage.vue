<template>
  <div class="p-6 bg-gray-50 min-h-screen font-sans">
    
    <div class="mb-8">
      <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4 mb-6">
        <div>
          <h1 class="text-2xl font-black text-gray-900 tracking-tight">Sở Chỉ Huy: Vận Hành Lớp Học 🚀</h1>
          <p class="text-gray-500 text-sm mt-1">Điều phối Giáo trình, Mentor và giám sát chất lượng các chặng Coaching.</p>
        </div>
        <el-button v-permission="'COACHING_CLASS_CREATE'" type="primary" size="large" class="font-bold shadow-lg shadow-indigo-200 px-6 rounded-xl" @click="openCreateDrawer">
  <el-icon class="mr-2"><Plus /></el-icon> KHỞI TẠO LỚP MỚI
</el-button>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div class="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-blue-50 text-blue-600 flex items-center justify-center"><el-icon class="text-2xl"><DataLine /></el-icon></div>
          <div>
            <div class="text-xs font-bold text-gray-400 uppercase tracking-wider">Tổng Lớp Đang Chạy</div>
            <div class="text-2xl font-black text-gray-800">{{ statistics.inProgressCount || 0 }}</div>
          </div>
        </div>
        <div class="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-orange-50 text-orange-500 flex items-center justify-center"><el-icon class="text-2xl"><Warning /></el-icon></div>
          <div>
            <div class="text-xs font-bold text-gray-400 uppercase tracking-wider">Lớp Nháp (Cần Duyệt)</div>
            <div class="text-2xl font-black text-gray-800">{{ statistics.draftCount || 0 }}</div>
          </div>
        </div>
        <div class="bg-white p-5 rounded-2xl border border-gray-100 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-green-50 text-green-600 flex items-center justify-center"><el-icon class="text-2xl"><UserFilled /></el-icon></div>
          <div>
            <div class="text-xs font-bold text-gray-400 uppercase tracking-wider">Tổng Học Viên Mới</div>
            <div class="text-2xl font-black text-gray-800">{{ statistics.totalEnrolledStudents || 0 }}</div>
          </div>
        </div>
      </div>
    </div>

    <el-card shadow="never" class="rounded-2xl border-gray-200">
      
      <div class="mb-6 flex flex-col xl:flex-row justify-between items-start xl:items-center gap-4">
        <div class="flex items-center gap-2 overflow-x-auto w-full xl:w-auto pb-2 xl:pb-0">
          <span class="text-sm font-bold text-gray-500 whitespace-nowrap">Lọc theo:</span>
          <el-radio-group v-model="statusFilter" @change="handleFilterChange" size="default" class="flex-shrink-0">
            <el-radio-button label="">Tất cả</el-radio-button>
            <el-radio-button label="DRAFT">Nháp</el-radio-button>
            <el-radio-button label="OPEN">Chờ khai giảng</el-radio-button>
            <el-radio-button label="IN_PROGRESS">Đang học</el-radio-button>
            <el-radio-button label="COMPLETED">Đã xong</el-radio-button>
            <el-radio-button label="CANCELLED">Đã hủy</el-radio-button>
          </el-radio-group>
        </div>

        <div class="w-full xl:w-80">
          <el-input
            v-model="searchQuery"
            placeholder="Tìm theo Mã, Tên Lớp, Mentor..."
            clearable
            size="large"
            :prefix-icon="Search"
            class="shadow-sm"
          />
        </div>
      </div>

      <el-table :data="paginatedClasses" v-loading="loadingClasses" style="width: 100%" :header-cell-style="{background:'#f8fafc', color:'#4b5563', fontWeight:'bold'}">
        
        <el-table-column label="Mã Lớp" prop="id" width="100" align="center">
          <template #default="{ row }"><span class="font-black text-indigo-900 bg-indigo-50 px-2 py-1 rounded-md">#{{ row.id }}</span></template>
        </el-table-column>

        <el-table-column label="Thông tin Lớp" min-width="250">
          <template #default="{ row }">
            <div class="font-bold text-gray-900 text-base mb-1">{{ row.title }}</div>
            <div class="flex gap-2 items-center mt-1">
              <span class="text-[10px] bg-gray-100 text-gray-600 px-2 py-0.5 rounded font-bold border border-gray-200 uppercase">
                BP-{{ row.blueprintId }}
              </span>
              <span class="text-xs text-gray-500 font-medium truncate">{{ getBlueprintName(row.blueprintId) }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Mentor Phụ Trách" min-width="220">
          <template #default="{ row }">
            <div v-if="row.instructorId" class="flex items-center gap-3">
              <el-avatar :size="32" class="bg-indigo-600 text-white font-bold shadow-sm">{{ row.instructorName?.charAt(0) || 'M' }}</el-avatar>
              <div class="flex flex-col">
                <span class="font-bold text-gray-800 text-sm leading-tight">{{ row.instructorName }}</span>
                <span class="text-[11px] text-gray-400 leading-tight">Mã GV: {{ row.instructorId }}</span>
              </div>
            </div>
            <span v-else class="text-orange-600 text-xs font-bold bg-orange-50 px-2 py-1 rounded border border-orange-100">⚠ Chưa phân công</span>
          </template>
        </el-table-column>

        <el-table-column label="Lịch Học & Sĩ Số" min-width="180">
          <template #default="{ row }">
            <div class="text-sm font-medium text-gray-700 flex items-center gap-1.5 mb-1.5">
              <el-icon class="text-indigo-400"><Calendar /></el-icon> {{ formatDate(row.startDate) }}
            </div>
            <el-tooltip content="Xem chi tiết học viên" placement="top">
              <div class="inline-flex items-center gap-1.5 bg-blue-50 text-blue-700 px-2 py-0.5 rounded text-xs font-bold cursor-pointer hover:bg-blue-100 transition-colors" @click="viewStudents(row.id, row.title)">
                <el-icon><UserFilled /></el-icon> {{ row.enrolledCount || 0 }} / {{ row.capacity || 0 }} học viên
              </div>
            </el-tooltip>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="140" align="center">
          <template #default="{ row }">
            <div class="flex flex-col gap-1 items-center">
              <el-tag :type="getStatusType(row.status)" effect="dark" class="font-bold w-full rounded-md border-0 shadow-sm">
                {{ formatStatus(row.status) }}
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="" width="140" align="right" fixed="right">
          <template #default="{ row }">
            <div class="flex justify-end gap-1.5">
              <el-tooltip content="Vào phòng học (Dự giờ)" placement="top">
                <el-button 
                  type="success" 
                  plain circle 
                  size="small" 
                  :disabled="!row.meetingUrl" 
                  @click="handleJoinMeet(row.meetingUrl)"
                >
                  <el-icon><VideoCamera /></el-icon>
                </el-button>
              </el-tooltip>

              <el-tooltip content="Cài đặt Lớp" placement="top">
        <el-button v-permission="'COACHING_CLASS_UPDATE'" type="primary" plain circle size="small" @click="openEditDrawer(row)">
          <el-icon><Setting /></el-icon>
        </el-button>
      </el-tooltip>

      <el-tooltip content="Hủy lớp khẩn cấp" placement="top">
        <el-popconfirm title="Học viên sẽ được nhả về Bể chờ. Tiếp tục?" confirm-button-text="Xác nhận Hủy" confirm-button-type="danger" @confirm="handleCancelClass(row.id)">
          <template #reference>
            <el-button v-permission="'COACHING_CLASS_CANCEL'" type="danger" plain circle size="small" :disabled="['COMPLETED', 'CANCELLED'].includes(row.status)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </template>
        </el-popconfirm>
      </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-6 flex justify-between items-center bg-gray-50 px-4 py-3 rounded-xl border border-gray-100">
        <div class="text-sm font-medium text-gray-500">
          Tổng cộng <strong class="text-indigo-600">{{ filteredClasses.length }}</strong> lớp
        </div>
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :background="true"
          layout="sizes, prev, pager, next, jumper"
          :total="filteredClasses.length"
        />
      </div>

    </el-card>

    <el-drawer v-model="isDrawerVisible" :title="formMode === 'CREATE' ? '🚀 KHỞI TẠO LỚP MỚI' : '⚙️ CÀI ĐẶT LỚP HỌC'" size="500px" destroy-on-close>
      <div class="px-2 h-full flex flex-col">
        
        <div v-if="formMode === 'EDIT'" class="bg-indigo-50 p-4 rounded-xl border border-indigo-100 mb-6 flex justify-between items-center">
          <div>
            <div class="text-xs font-bold text-indigo-400 uppercase">Đang thao tác trên lớp</div>
            <div class="text-lg font-black text-indigo-900 leading-tight mt-1">{{ formData.title }}</div>
          </div>
          <el-tag :type="formData.operatorStatus === 'ACCEPTED' ? 'success' : 'warning'" effect="dark" class="font-bold">
            OPERATOR: {{ formData.operatorStatus || 'PENDING' }}
          </el-tag>
        </div>

        <el-form label-position="top" class="flex-1 space-y-2">
          
          <el-form-item label="Tên Lớp (Hiển thị cho học viên)" required>
            <el-input v-model="formData.title" placeholder="VD: Coaching Lãnh Đạo K1 - Chặng 2" size="large" class="font-medium" />
          </el-form-item>

          <el-form-item label="Chọn Gói Lộ Trình & Chặng học" required v-if="formMode === 'CREATE'">
            <el-select 
              v-model="formData.blueprintId" 
              @change="handleBlueprintChange" 
              placeholder="🔍 Tìm kiếm Lộ trình..." 
              class="w-full" 
              filterable 
              size="large"
            >
              <el-option-group
                v-for="pw in pathways"
                :key="pw.id"
                :label="`📦 ${pw.name} (Tuổi: ${formatAgeGroup(pw.targetAgeGroup)} | Sĩ số: ${pw.minStudents}-${pw.maxStudents})`"
              >
                <el-option
                  v-for="session in pw.sessions"
                  :key="session.blueprintId"
                  :label="`Chặng ${session.sessionIndex}: ${getBlueprintName(session.blueprintId)}`"
                  :value="session.blueprintId"
                  class="!h-auto py-2"
                >
                  <div class="flex items-center justify-between w-full border-b border-gray-50 pb-1 last:border-0">
                    <div class="flex flex-col leading-tight">
                      <span class="font-bold text-indigo-700 text-sm">Chặng {{ session.sessionIndex }}:</span>
                      <span class="font-medium text-gray-700 text-sm mt-0.5">{{ getBlueprintName(session.blueprintId) }}</span>
                    </div>
                    <span class="text-[10px] font-bold bg-gray-100 text-gray-500 px-2 py-1 rounded-md ml-2 shrink-0">ID: {{ session.blueprintId }}</span>
                  </div>
                </el-option>
              </el-option-group>
            </el-select>
          </el-form-item>

          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="Phân công Mentor" required>
              <el-select 
                v-model="formData.coachId" 
                placeholder="🔍 Tìm Mentor..." 
                class="w-full" 
                filterable 
                size="large"
                :filter-method="filterCoach"
              >
                <el-option
                  v-for="coach in filteredCoaches"
                  :key="coach.id"
                  :label="coach.fullName"
                  :value="coach.id"
                  class="!h-auto py-2"
                >
                  <div class="flex items-center gap-3">
                    <el-avatar :size="32" class="bg-gray-100 text-gray-600">{{ coach.fullName?.charAt(0) }}</el-avatar>
                    <div class="flex flex-col leading-tight">
                      <span class="font-bold text-gray-800">{{ coach.fullName }}</span>
                      <span class="text-xs text-gray-500">{{ coach.email || 'Không có email' }}</span>
                    </div>
                    <el-tag v-if="coach.discType" size="small" type="success" class="ml-auto" effect="plain">{{ coach.discType }}</el-tag>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>

            <el-form-item label="Vận Hành (Operator)" required>
              <el-select 
                v-model="formData.operatorId" 
                placeholder="🔍 Nhập Email hoặc Tên Operator..." 
                class="w-full" 
                filterable 
                remote
                :remote-method="searchOp"
                size="large"
              >
                <el-option 
                  v-for="op in coachingOperators" 
                  :key="op.id" 
                  :label="`${op.fullName} - ${op.email}`" 
                  :value="op.id"
                  class="!h-auto py-2"
                >
                  <div class="flex items-center gap-3">
                    <el-avatar :size="32" class="bg-blue-100 text-blue-700 font-bold">
                      {{ op.fullName?.charAt(0) || 'O' }}
                    </el-avatar>
                    <div class="flex flex-col leading-tight">
                      <span class="font-bold text-gray-800">{{ op.fullName }}</span>
                      <span class="text-xs text-gray-500">{{ op.email }}</span>
                    </div>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
          </div>

          <div class="grid grid-cols-2 gap-4" v-if="formMode === 'EDIT'">
            <el-form-item label="Link Google Meet">
              <div class="flex flex-col w-full gap-1">
                 <el-input v-model="formData.meetingUrl" placeholder="Bỏ trống, hệ thống sẽ tự tạo khi Mở Lớp..." size="large">
                    <template #prefix><el-icon><VideoCamera /></el-icon></template>
                 </el-input>
                 <p class="text-[11px] text-gray-500 italic mt-1">Nếu để trống, hệ thống sẽ tự động tạo Link Meet khi bạn bấm <b>"MỞ LỚP"</b>.</p>
              </div>
            </el-form-item>
          </div>

          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="Sĩ số tối đa" required>
              <el-input-number v-model="formData.capacity" :min="1" :max="100" class="w-full" controls-position="right" size="large" />
            </el-form-item>
            <el-form-item label="Lịch khai giảng" required>
              <el-input 
                v-model="formData.timeSlot" 
                type="datetime-local" 
                class="w-full" 
                size="large" 
                :min="currentDateTime" 
              />
            </el-form-item>
          </div>

          <div v-if="formMode === 'EDIT'" class="mt-6 pt-4 border-t border-gray-200">
            <h4 class="text-sm font-bold text-gray-800 mb-4 flex items-center gap-2">
              <el-icon><Document /></el-icon> Lịch sử thao tác (Audit Log)
            </h4>
            <div v-loading="loadingLogs" class="max-h-60 overflow-y-auto pr-2 custom-scrollbar">
              <el-timeline v-if="classLogs.length > 0">
                <el-timeline-item 
                  v-for="log in classLogs" 
                  :key="log.id" 
                  :timestamp="formatDate(log.createdAt)"
                  :color="log.action.includes('CREATE') ? '#10b981' : (log.action.includes('ACCEPT') ? '#3b82f6' : '#94a3b8')"
                >
                  <div class="text-sm leading-tight">
                    <span class="font-bold text-indigo-700">{{ log.userName || 'Hệ thống' }}</span> 
                    <span class="text-gray-600 text-xs ml-1">({{ log.action }})</span>
                    <p class="text-xs text-gray-500 mt-1 italic">"{{ log.details }}"</p>
                  </div>
                </el-timeline-item>
              </el-timeline>
              <div v-else class="text-xs text-gray-400 text-center py-4">Chưa có lịch sử thao tác nào.</div>
            </div>
          </div>

        </el-form>

        <div class="mt-auto pt-6 border-t border-gray-100 flex gap-3">
          <el-button size="large" @click="isDrawerVisible = false">Đóng</el-button>
          
          <template v-if="formMode === 'EDIT'">
            <el-button size="large" type="info" plain @click="submitForm('SAVE')" class="flex-1">Lưu Nháp</el-button>
            <el-tooltip 
              :content="
                formData.operatorStatus !== 'ACCEPTED' ? 'Trợ giảng chưa xác nhận nhận lớp!' :
                formData.enrolledCount === 0 ? 'Lớp chưa có học viên nào (Sĩ số = 0)!' : 
                'Click để khai giảng'
              " 
              placement="top"
            >
                <span class="flex-1">
                  <el-button 
                    v-permission="'COACHING_CLASS_APPROVE'"
                    type="success" 
                    size="large" 
                    class="font-bold shadow-md w-full" 
                    :disabled="formData.operatorStatus !== 'ACCEPTED' || formData.enrolledCount === 0 || formData.status === 'OPEN'"
                    @click="submitForm('PUBLISH')"
                  >
                    <el-icon class="mr-2"><Promotion /></el-icon> {{ formData.status === 'OPEN' ? 'ĐÃ MỞ' : 'MỞ LỚP' }}
                  </el-button>
                </span>
              </el-tooltip>
          </template>
          
          <template v-else>
            <el-button v-permission="'COACHING_CLASS_CREATE'" type="primary" size="large" class="flex-1 font-bold shadow-md" :loading="isSubmitting" @click="submitForm('CREATE')">
      TẠO LỚP & GỬI YÊU CẦU OPERATOR
    </el-button>
          </template>
        </div>
      </div>
    </el-drawer>

    <el-drawer v-model="isStudentDrawerVisible" :title="`👥 Sĩ số Lớp học: ${selectedClassTitle}`" size="450px">
      <div v-loading="loadingStudents" class="h-full flex flex-col">
        
        <div class="bg-blue-50 p-3 rounded-lg border border-blue-100 mb-4 flex justify-between items-center">
          <div>
            <span class="text-sm font-bold text-blue-900 block">Tổng học viên: <span class="text-lg font-black text-blue-700 ml-1">{{ draftStudents.length }}</span></span>
          </div>
          <el-button v-permission="'COACHING_POOL_MOVE'" type="primary" size="small" class="font-bold shadow-sm" @click="openAddStudentModal">
    <el-icon class="mr-1"><Plus /></el-icon> Thêm Học Viên
  </el-button>
        </div>

        <div v-if="draftStudents.length === 0" class="flex-1 flex flex-col items-center justify-center text-center p-6 border-2 border-dashed border-gray-200 rounded-xl bg-gray-50">
          <el-icon class="text-5xl text-gray-300 mb-3"><User /></el-icon>
          <p class="text-gray-500 font-medium">Lớp đang trống.<br/>Chưa có học sinh nào được gán vào lớp này.</p>
        </div>
        
        <div v-else class="flex-1 overflow-y-auto space-y-3 pr-2 custom-scrollbar pb-6">
          <div v-for="stu in draftStudents" :key="stu.studentId" 
               class="flex items-center gap-3 p-3 bg-white border border-gray-200 rounded-xl shadow-sm hover:border-indigo-300 transition-colors group">
            
            <el-avatar :size="42" class="shadow-sm border-2 border-white bg-indigo-100 text-indigo-700 font-bold">
              {{ stu.studentName?.charAt(0) || 'U' }}
            </el-avatar>
            
            <div class="flex-1 min-w-0">
              <div class="font-bold text-gray-900 truncate text-sm mb-1">{{ stu.studentName }}</div>
              
              <div class="flex flex-col gap-1.5 mt-1">
                <div class="flex items-center gap-1.5">
                  <el-tag v-if="stu.bookingStatus === 'CONFIRMED'" size="small" type="success" effect="dark" class="font-bold border-0">
                    ✅ Đã chốt suất
                  </el-tag>
                  <el-tag v-else-if="stu.bookingStatus === 'MATCHED'" size="small" type="warning" effect="dark" class="font-bold border-0">
                    ⏳ Đang giục nộp tiền
                  </el-tag>
                  <el-tag v-else size="small" type="info" effect="dark" class="font-bold border-0">
                    📝 Mới đề xuất
                  </el-tag>
                  
                  <el-tag v-if="stu.discType" size="small" type="danger" effect="plain" class="font-bold border-red-200 text-red-600">
                    {{ stu.discType }}
                  </el-tag>
                </div>
                
                <div class="flex items-center gap-2 text-[11px] font-medium bg-gray-50 px-2 py-1 rounded w-fit border border-gray-100 mt-1">
                  <span class="text-gray-500">Cọc 30%: <span class="text-gray-800 font-bold">{{ formatVND(stu.depositAmount) }}</span></span>
                  <span class="text-gray-300">|</span>
                  <span v-if="stu.bookingStatus === 'CONFIRMED'" class="text-green-600 font-bold flex items-center gap-1">
                    <el-icon><Check /></el-icon> Đã nộp đủ: {{ formatVND(stu.totalPackagePrice) }}
                  </span>
                  <span v-else class="text-orange-600 font-bold flex items-center gap-1 animate-pulse">
                    <el-icon><Warning /></el-icon> Còn nợ 70%
                  </span>
                </div>
              </div>
            </div>
            
            <div class="shrink-0">
              <el-popconfirm title="Đá học viên này về Bể chờ?" confirm-button-text="Xóa" confirm-button-type="danger" @confirm="removeStudent(stu.classId, stu.studentId)">
                <template #reference>
                  <el-button v-permission="'COACHING_CLASS_KICK_STUDENT'" type="danger" plain circle size="small" class="opacity-0 group-hover:opacity-100 transition-opacity">
                    <el-icon><Delete /></el-icon> 
                  </el-button>
                </template>
              </el-popconfirm>
            </div>
          </div>
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="isAddStudentModalVisible" title="🎣 Vớt Học Viên Từ Bể Chờ" width="500px" append-to-body>
      <div v-if="availableStudentsPool.length === 0" class="text-center py-10 text-gray-500">
        Hiện không có học sinh nào trong Bể chờ phù hợp với Chặng học này.
      </div>
      <div v-else class="space-y-3 max-h-[400px] overflow-y-auto pr-2 custom-scrollbar">
        <div v-for="poolStu in availableStudentsPool" :key="poolStu.studentId" class="flex items-center justify-between p-3 border border-gray-200 rounded-xl bg-gray-50 hover:bg-white transition-colors">
          <div class="flex items-center gap-3">
            <el-avatar :size="36" class="bg-blue-100 text-blue-700">{{ poolStu.studentName?.charAt(0) || 'U' }}</el-avatar>
            <div>
              <div class="font-bold text-gray-800 text-sm">{{ poolStu.studentName }}</div>
              <div class="text-[10px] text-gray-500">ID: {{ poolStu.studentId }} <span v-if="poolStu.discType" class="ml-1 text-red-500 font-bold">[{{ poolStu.discType }}]</span></div>
            </div>
          </div>
          <el-button type="primary" size="small" plain @click="handleAddStudent(poolStu.studentId)">
            + Chọn
          </el-button>
        </div>
      </div>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { storeToRefs } from 'pinia';
import { useAdminStore } from '../stores/admin.store';
import { Plus, Edit, Delete, Calendar, Setting, VideoCamera, DataLine, Warning, UserFilled, Check, User, WarningFilled, Document, Promotion, RefreshLeft, Search } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import axios from 'axios';

const isGeneratingMeet = ref(false);
const adminStore = useAdminStore();
const { 
  coachingClasses, loadingClasses, availableCoaches, draftStudents, 
  loadingStudents, blueprints, pathways, availableStudentsPool, 
  coachingOperators, classLogs, loadingLogs, statistics 
} = storeToRefs(adminStore);

// 🔥 KHAI BÁO STATE TÌM KIẾM & PHÂN TRANG 🔥
const statusFilter = ref('');
const searchQuery = ref('');
const currentPage = ref(1);
const pageSize = ref(10);

const isAddStudentModalVisible = ref(false);

// Tính toán thời gian hiện tại để làm mốc chặn (Block ngày trong quá khứ)
const currentDateTime = computed(() => {
  const now = new Date();
  const tzOffset = now.getTimezoneOffset() * 60000;
  return new Date(now.getTime() - tzOffset).toISOString().slice(0, 16);
});


// Drawer Form State
const isDrawerVisible = ref(false);
const formMode = ref<'CREATE' | 'EDIT'>('CREATE');
const selectedClassId = ref<number>(0);
const isSubmitting = ref(false);
const formData = ref({
  id: null as number | null,
  title: '',
  blueprintId: null as number | null,
  coachId: null as number | null,
  operatorId: null as number | null,
  operatorStatus: '',
  capacity: 10,
  timeSlot: '',
  status: 'DRAFT',
  meetingUrl: '',
  googleEventId: '',
  enrolledCount: 0
});

// 🔥 COMPUTED CHO TÌM KIẾM (Client-side) 🔥
const filteredClasses = computed(() => {
  let result = coachingClasses.value;
  
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase();
    result = result.filter(c => 
      (c.title && c.title.toLowerCase().includes(q)) || 
      (c.id && c.id.toString().includes(q)) ||
      (c.instructorName && c.instructorName.toLowerCase().includes(q))
    );
  }
  return result;
});

// 🔥 COMPUTED CHO PHÂN TRANG (Cắt mảng đã lọc) 🔥
const paginatedClasses = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredClasses.value.slice(start, end);
});

// Khi thay đổi Tab Radio hoặc Gõ tìm kiếm, ép nó nhảy về trang 1
watch(searchQuery, () => {
  currentPage.value = 1;
});

const handleFilterChange = (val: string) => {
  currentPage.value = 1; // Reset trang 1 khi lọc
  adminStore.fetchCoachingClasses(val);
};

const searchOp = (query: string) => {
  if (query) adminStore.searchOperators(query);
};

// Custom Search Mentor
const searchCoachQuery = ref('');
const filteredCoaches = computed(() => {
  if (!searchCoachQuery.value) return availableCoaches.value;
  const q = searchCoachQuery.value.toLowerCase();
  return availableCoaches.value.filter(c => 
    (c.fullName && c.fullName.toLowerCase().includes(q)) || 
    (c.email && c.email.toLowerCase().includes(q))
  );
});
const filterCoach = (query: string) => { searchCoachQuery.value = query; };

// Drawer Student State
const isStudentDrawerVisible = ref(false);
const selectedClassTitle = ref('');

onMounted(async () => {
  adminStore.fetchCoachingClasses();
  if(adminStore.fetchClassStatistics) adminStore.fetchClassStatistics();

  if (availableCoaches.value.length === 0) adminStore.fetchAvailableCoaches();
  if (blueprints.value?.length === 0 && adminStore.fetchBlueprints) adminStore.fetchBlueprints();
  if (pathways.value?.length === 0 && adminStore.fetchPathways) adminStore.fetchPathways();
});

// Helpers
const formatAgeGroup = (age: string) => {
  if (!age) return 'Chung';
  if (age === 'TARGET_9_11') return '9-11 tuổi';
  if (age === 'TARGET_12_15') return '12-15 tuổi';
  if (age === 'TARGET_16_18') return '16-18 tuổi';
  return age;
};

const handleBlueprintChange = (selectedBlueprintId: number) => {
  if (!pathways.value) return;
  for (const pw of pathways.value) {
    if (pw.sessions && pw.sessions.some((s: any) => s.blueprintId === selectedBlueprintId)) {
      formData.value.capacity = pw.maxStudents || 10;
      ElMessage.success(`Đã tự động cấu hình sĩ số tối đa là ${pw.maxStudents} học viên!`);
      break;
    }
  }
};

const formatDate = (date: string) => {
  if (!date) return 'Đang sắp xếp';
  const d = new Date(date);
  return `${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')} - ${d.getDate()}/${d.getMonth()+1}/${d.getFullYear()}`;
};

const getBlueprintName = (id: number) => {
  if (!blueprints.value) return '';
  const bp = blueprints.value.find(b => b.id === id);
  return bp ? bp.name : 'Không xác định';
};

const getStatusType = (s: string) => ({ DRAFT: 'info', OPEN: 'primary', IN_PROGRESS: 'success', COMPLETED: 'warning', CANCELLED: 'danger' }[s] || 'info');
const formatStatus = (s: string) => ({ DRAFT: 'NHÁP (CẦN DUYỆT)', OPEN: 'MỞ BÁN', IN_PROGRESS: 'ĐANG HỌC', COMPLETED: 'ĐÃ TỐT NGHIỆP', CANCELLED: 'ĐÃ HỦY' }[s] || s);

// Actions
const openCreateDrawer = () => {
  formMode.value = 'CREATE';
  formData.value = { id: null, title: '', blueprintId: null, coachId: null, operatorId: null, operatorStatus: '', capacity: 10, timeSlot: '', status: 'DRAFT',meetingUrl: '',
  googleEventId: '',enrolledCount: 0 };
  isDrawerVisible.value = true;
};

const openEditDrawer = async (row: any) => {
  formMode.value = 'EDIT';
  let formattedTimeSlot = '';
  if (row.startDate) {
     const d = new Date(row.startDate);
     formattedTimeSlot = new Date(d.getTime() - (d.getTimezoneOffset() * 60000)).toISOString().slice(0, 16);
  }
  
  formData.value = { 
    id: row.id, title: row.title, blueprintId: row.blueprintId,
    coachId: row.instructorId, 
    operatorId: row.operatorId,
    operatorStatus: row.operatorStatus, 
    capacity: row.capacity || 10,
    timeSlot: formattedTimeSlot, status: row.status,
    meetingUrl: row.meetingUrl || '', 
    googleEventId: row.googleEventId || '',
    enrolledCount: row.enrolledCount || 0,
  };
  
  isDrawerVisible.value = true;
  
  if (row.operatorId && row.operatorName) {
    adminStore.coachingOperators = [{
      id: row.operatorId,
      fullName: row.operatorName,
      email: 'Đã phân công' 
    }];
  } else {
    adminStore.searchOperators('');
  }

  await adminStore.fetchClassLogs(row.id);
};

const formatVND = (val: number | undefined) => {
  if (!val) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};

const submitForm = async (actionType: 'CREATE' | 'SAVE' | 'PUBLISH') => {
  if (!formData.value.title || !formData.value.coachId || !formData.value.timeSlot || !formData.value.operatorId) {
    return ElMessage.warning('Vui lòng điền đầy đủ Mentor, OPERATOR và Lịch!');
  }
  isSubmitting.value = true;
  try {
    if (actionType === 'CREATE') {
      if (!formData.value.blueprintId) return ElMessage.warning('Vui lòng chọn Giáo trình (Blueprint)');
      formData.value.status = 'DRAFT'; // Ép thành DRAFT
      const success = await adminStore.createManualClass({...formData.value});
      if (success) isDrawerVisible.value = false;
    } else {
        if (!formData.value.id) return;

        // 🔥 XỬ LÝ KHI BẤM "MỞ LỚP"
        if (actionType === 'PUBLISH') {
          // 1. Chặn nếu chưa có học viên
          if (formData.value.enrolledCount === 0) {
            return ElMessage.warning("Không thể mở lớp khi chưa có học viên nào!");
          }

          // 2. Nếu ô Link Meet trống -> Tự động gọi API tạo Link
          if (!formData.value.meetingUrl || formData.value.meetingUrl.trim() === '') {
            try {
              const token = localStorage.getItem("accessToken") || localStorage.getItem("token");
              const res = await axios.post(`http://localhost:8080/api/v1/integrations/generate-meet`, 
                { title: formData.value.title }, 
                { headers: { Authorization: `Bearer ${token}` } }
              );
              
              if (res.data.code === 1000 && res.data.result) {
                formData.value.meetingUrl = res.data.result.link;
                formData.value.googleEventId = res.data.result.googleEventId;
                ElMessage.success("Đã tự động tạo Link Meet!");
              } else {
                return ElMessage.error(res.data?.message || "Không thể tạo link Meet tự động. Vui lòng nhập thủ công.");
              }
            } catch (e: any) {
              return ElMessage.error("Lỗi tạo Meet: " + (e.response?.data?.message || e.message));
            }
          }

          // 3. Cập nhật Link Meet mới vào Database trước
          await adminStore.updateClass(formData.value.id, {...formData.value});

          // 4. Gọi API duyệt mở lớp
          const success = await adminStore.approveDraftClass(formData.value.id, {
            coachId: formData.value.coachId,
            timeSlot: formData.value.timeSlot
          });

          if (success) {
            isDrawerVisible.value = false;
            await adminStore.fetchCoachingClasses();
            if (adminStore.fetchClassStatistics) adminStore.fetchClassStatistics();
          }

        } else {
          // Xử lý nút LƯU NHÁP
          const success = await adminStore.updateClass(formData.value.id, {...formData.value});
          if (success) {
            ElMessage.success('Đã lưu thay đổi');
            isDrawerVisible.value = false;
          }
        }
      }
  } finally {
    isSubmitting.value = false;
  }
};

const handleJoinMeet = (url: string) => {
  if (!url) {
    ElMessage.warning('Lớp học này chưa có link Meet!');
    return;
  }
  // Đảm bảo link luôn có http/https để trình duyệt mở đúng tab
  const finalUrl = url.startsWith('http') ? url : `https://${url}`;
  window.open(finalUrl, '_blank');
};

const handleCancelClass = async (id: number) => {
  await adminStore.cancelClass(id);
};

const viewStudents = async (id: number, title: string) => {
  selectedClassId.value = id; 
  selectedClassTitle.value = title;
  isStudentDrawerVisible.value = true;
  await adminStore.fetchStudentsInClass(id);
};

const removeStudent = async (classId: number, studentId: number) => {
  const success = await adminStore.removeStudentFromClass(classId, studentId);
  if (success) {
    ElMessage.success("Đã trả học viên về Bể chờ!");
    await adminStore.fetchStudentsInClass(classId);
    await adminStore.fetchCoachingClasses(); 
    if(adminStore.fetchClassStatistics) adminStore.fetchClassStatistics();
  }
};

const openAddStudentModal = async () => {
  if (!selectedClassId.value) return;
  await adminStore.fetchAvailableStudentsForClass(selectedClassId.value);
  isAddStudentModalVisible.value = true;
};

const handleAddStudent = async (studentId: number) => {
  const success = await adminStore.addStudentToClass(selectedClassId.value, studentId);
  if (success) {
    isAddStudentModalVisible.value = false;
    await adminStore.fetchStudentsInClass(selectedClassId.value);
    await adminStore.fetchCoachingClasses();
    if(adminStore.fetchClassStatistics) adminStore.fetchClassStatistics();
  }
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #94a3b8; }
</style>
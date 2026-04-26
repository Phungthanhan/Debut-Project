<template>
  <div class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)]">
    
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center mb-6 gap-4">
      <div>
        <h1 class="text-3xl font-bold text-slate-800 tracking-tight">👥 Quản Lý Đội Sale & KPI</h1>
        <p class="text-slate-500 mt-1">Điều phối khách hàng, phân quyền luồng và thiết lập mục tiêu</p>
      </div>
      
      <el-button type="primary" size="large" class="!rounded-xl !bg-indigo-600 !border-none shadow-md shadow-indigo-200" @click="showDistributeModal = true">
        <span class="mr-2">🎲</span> Chia Số Tự Động (Ao Chung)
      </el-button>
    </div>

    <div class="bg-white rounded-2xl border border-slate-200 shadow-sm p-2">
      <el-tabs v-model="activeTab" class="crm-staff-tabs px-4 pt-2">
        
        <el-tab-pane label="Sức Tải & Phân Luồng" name="capacity">
          <div class="py-4">
            <el-table :data="store.staffList" style="width: 100%" v-loading="store.isLoading" :header-cell-style="{ background: '#f8fafc', color: '#475569' }">
              
              <el-table-column label="Nhân viên" min-width="180">
                <template #default="{ row }">
                  <div class="flex items-center gap-3">
                    <div class="w-10 h-10 rounded-full bg-indigo-50 text-indigo-600 flex items-center justify-center font-bold">
                      {{ row.staffName ? row.staffName.charAt(0) : row.userId }}
                    </div>
                    <div>
                      <p class="font-bold text-slate-800">{{ row.staffName || 'Nhân viên #' + row.userId }}</p>
                      <p class="text-xs text-slate-500">ID: {{ row.userId }}</p>
                    </div>
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="Luồng phụ trách (Pipeline)" min-width="220">
                <template #default="{ row }">
                  <div class="flex flex-wrap gap-1 items-center">
                    <el-tag 
                      v-for="conf in row.pipelineConfigs" :key="conf.pipelineId" 
                      size="small" type="info" 
                      class="!rounded-md !border-none !bg-slate-100 !text-slate-600 font-bold"
                    >
                      {{ getPipelineName(conf.pipelineId) }}
                    </el-tag>
                    <span v-if="!row.pipelineConfigs?.length" class="text-xs text-rose-500 italic font-medium">Chưa phân luồng</span>
                    
                    <el-button link type="primary" class="!ml-2" @click="openPipelineAssignModal(row)">
                      <el-icon><EditPen /></el-icon>
                    </el-button>
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="Sức chứa TỔNG" min-width="200">
                <template #default="{ row }">
                  <div class="pr-6">
                    <div class="flex justify-between text-xs font-bold mb-1 items-center">
                      <span :class="getCapacityColor(row.currentLeadsCount, row.maxLeadsCapacity).text">
                        Đang chăm: {{ row.currentLeadsCount }} / Tối đa: {{ row.maxLeadsCapacity }}
                      </span>
                      <el-button link type="primary" class="!p-0 !h-auto" @click="handleEditCapacity(row)">
                        <el-icon class="mr-1"><EditPen /></el-icon>
                      </el-button>
                    </div>
                    <el-progress 
                      :percentage="Math.min((row.currentLeadsCount / row.maxLeadsCapacity) * 100, 100) || 0" 
                      :show-text="false" 
                      :color="getCapacityColor(row.currentLeadsCount, row.maxLeadsCapacity).hex" 
                      :stroke-width="8" 
                    />
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="Auto-Receive" width="130" align="center">
                <template #default="{ row }">
                  <el-switch 
                    v-model="row.isAutoReceive" 
                    inline-prompt active-text="ON" inactive-text="OFF" class="!scale-110" 
                    style="--el-switch-on-color: #10b981; --el-switch-off-color: #cbd5e1" 
                    @change="handleToggleStatus(row)" 
                  />
                </template>
              </el-table-column>

              <el-table-column label="Thao tác" width="220" align="center" fixed="right">
                <template #default="{ row }">
                  <div class="flex flex-col gap-2">
                    <el-button type="info" plain size="small" class="!rounded-lg !m-0" @click="$router.push(`staff-workspace/${row.userId}`)">
                      👁️ Xem Bàn Làm Việc
                    </el-button>
                    <el-button type="primary" plain size="small" class="!rounded-lg !m-0" @click="openReassignModal(row)">
                      🔄 Rút & Chuyển
                    </el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="📡 Radar Sức Chứa (Luồng)" name="radar">
          <div class="py-4">
            <div class="flex items-center gap-4 mb-6 bg-slate-50 p-4 rounded-xl border border-slate-100">
              <span class="font-bold text-slate-700">🔍 Chọn Luồng (Pipeline) để soi:</span>
              <el-select v-model="radarPipelineId" class="w-64" placeholder="Chọn luồng..." @change="loadRadarStats">
                <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
              </el-select>
            </div>

            <div v-if="store.currentRadarStat" v-loading="store.isRadarLoading" class="animate-fade-in">
              <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-6">
                <div class="bg-indigo-50 p-5 rounded-2xl border border-indigo-100">
                  <p class="text-xs font-black text-indigo-400 uppercase tracking-widest mb-1">Tổng Quân Số</p>
                  <p class="text-3xl font-black text-indigo-700">{{ store.currentRadarStat.totalSales }} Sale</p>
                </div>
                <div class="bg-blue-50 p-5 rounded-2xl border border-blue-100">
                  <p class="text-xs font-black text-blue-400 uppercase tracking-widest mb-1">Đang Ôm Số (In-progress)</p>
                  <p class="text-3xl font-black text-blue-700">{{ store.currentRadarStat.currentTotalLeads }} Khách</p>
                </div>
                <div class="bg-emerald-50 p-5 rounded-2xl border border-emerald-100">
                  <p class="text-xs font-black text-emerald-400 uppercase tracking-widest mb-1">Tổng Sức Chứa</p>
                  <div class="flex items-baseline gap-2">
                    <p class="text-3xl font-black text-emerald-700">{{ store.currentRadarStat.totalCapacity }}</p>
                    <span class="text-sm font-bold text-emerald-600">(Còn dư {{ Math.max(0, store.currentRadarStat.totalCapacity - store.currentRadarStat.currentTotalLeads) }})</span>
                  </div>
                </div>
              </div>

              <h3 class="font-black text-slate-700 mb-3">Chi tiết từng nhân sự trong luồng:</h3>
              <el-table :data="store.currentRadarStat.staffDetails" border class="!rounded-xl shadow-sm">
                <el-table-column label="Sale Phụ Trách" prop="staffName" min-width="150" />
                <el-table-column label="Trạng Thái Nhận Số" width="160" align="center">
                  <template #default="{row}">
                    <el-tag :type="row.active ? 'success' : 'danger'" effect="dark" class="!font-bold !border-none !rounded-md">
                      {{ row.active ? 'ĐANG BẬT ON' : 'ĐANG TẮT OFF' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="Sức tải TẠI LUỒNG NÀY" min-width="250">
                  <template #default="{row}">
                    <div class="flex justify-between text-xs font-bold mb-1 items-center">
                      <span :class="getCapacityColor(row.currentLeads, row.maxCapacity).text">
                        Đang ôm: {{ row.currentLeads }} / Giới hạn: {{ row.maxCapacity }}
                      </span>
                    </div>
                    <el-progress 
                      :percentage="Math.min((row.currentLeads / row.maxCapacity) * 100, 100) || 0" 
                      :show-text="false" 
                      :color="getCapacityColor(row.currentLeads, row.maxCapacity).hex" 
                      :stroke-width="8" 
                    />
                  </template>
                </el-table-column>
              </el-table>
            </div>
            
            <div v-else-if="!store.isRadarLoading && radarPipelineId" class="text-center py-10 text-slate-400">
              Chưa có dữ liệu hoặc không có Sale nào được gán vào luồng này.
            </div>
            <div v-else class="text-center py-10 text-slate-400 italic">
              Vui lòng chọn một luồng ở phía trên để xem báo cáo sức chứa.
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="Giao Chỉ Tiêu KPI" name="kpi">
          <div class="py-4">
            <div class="flex flex-col xl:flex-row justify-between items-start xl:items-center gap-4 mb-6 bg-slate-50 p-4 rounded-xl border border-slate-100">
              <div class="flex flex-wrap items-center gap-3">
                <div class="flex items-center gap-2 font-bold text-slate-700 mr-2">
                  <span>📅 Chọn Tháng giao KPI:</span>
                </div>
                <div class="w-48 ml-2">
                  <el-date-picker 
                    v-model="filterKpiValue" 
                    type="month" 
                    format="MM/YYYY" 
                    value-format="MM-YYYY" 
                    placeholder="Chọn tháng" 
                    :clearable="false" 
                    @change="loadKpis" 
                    class="w-full" 
                  />
                </div>
              </div>

              <div class="flex gap-2">
                <el-button type="primary" plain class="!rounded-xl font-bold border-indigo-200 text-indigo-600" @click="showImportKpiModal = true">
                  <span class="mr-2">📥</span> Nạp File Excel
                </el-button>
                <el-button v-if="hasDraftKpis" type="success" class="!rounded-xl font-bold shadow-md shadow-emerald-200" @click="handleLockKpi" :loading="store.isSubmitting">
                  <span class="mr-2">🔒</span> Chốt KPI (Ban Hành)
                </el-button>
              </div>
            </div>

            <el-table :data="store.staffList" style="width: 100%" v-loading="store.isLoading" :header-cell-style="{ background: '#f8fafc', color: '#475569' }">
              <el-table-column label="Nhân viên" min-width="150">
                <template #default="{ row }">
                  <span class="font-bold text-slate-800">{{ row.staffName || 'Nhân viên #' + row.userId }}</span>
                </template>
              </el-table-column>

              <el-table-column label="Chỉ tiêu Khách chốt" min-width="140">
                <template #default="{ row }">
                  <div v-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" class="flex items-center gap-1">
                    <span class="text-slate-400 line-through text-xs font-medium">{{ getStaffKpi(row.userId)?.targetLeads }}</span>
                    <span class="text-slate-300 text-xs">➔</span>
                    <span class="font-black text-orange-500">{{ getStaffKpi(row.userId)?.proposedTargetLeads }}</span>
                  </div>
                  <span v-else class="font-bold text-blue-600">{{ getStaffKpi(row.userId)?.targetLeads || 0 }} khách</span>
                </template>
              </el-table-column>

              <el-table-column label="Chỉ tiêu Doanh thu" min-width="180">
                <template #default="{ row }">
                  <div v-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" class="flex flex-col justify-center">
                    <span class="text-slate-400 line-through text-[11px] font-medium leading-none mb-1">{{ formatCurrency(getStaffKpi(row.userId)?.targetRevenue) }}</span>
                    <span class="font-black text-orange-500 text-sm leading-none">{{ formatCurrency(getStaffKpi(row.userId)?.proposedTargetRevenue) }}</span>
                  </div>
                  <span v-else class="font-bold text-emerald-600">{{ formatCurrency(getStaffKpi(row.userId)?.targetRevenue) }}</span>
                </template>
              </el-table-column>

              <el-table-column label="Deadline" min-width="120">
                <template #default="{ row }">
                  <div v-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" class="flex flex-col justify-center">
                    <span class="text-slate-400 line-through text-[11px] font-medium leading-none mb-1">{{ formatDate(getStaffKpi(row.userId)?.deadline) }}</span>
                    <span class="font-black text-orange-500 text-xs leading-none">{{ formatDate(getStaffKpi(row.userId)?.proposedDeadline) }}</span>
                  </div>
                  <span v-else class="text-slate-500 font-medium">{{ formatDate(getStaffKpi(row.userId)?.deadline) || '-' }}</span>
                </template>
              </el-table-column>

              <el-table-column label="Trạng thái" width="140" align="center">
                <template #default="{ row }">
                  <el-tag v-if="getStaffKpi(row.userId)?.status === 'LOCKED'" type="success" effect="dark" class="!rounded-md !border-none !font-bold">ĐÃ CHỐT</el-tag>
                  <el-tag v-else-if="getStaffKpi(row.userId)?.status === 'DRAFT'" type="warning" effect="light" class="!rounded-md !border-none !font-bold">BẢN NHÁP</el-tag>
                  <el-tooltip v-else-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" :content="`Lý do: ${getStaffKpi(row.userId)?.reviseReason}`" placement="top">
                    <el-tag type="danger" effect="light" class="!rounded-md !border-none !font-bold cursor-help">CHỜ DUYỆT SỬA</el-tag>
                  </el-tooltip>
                  <span v-else class="text-xs text-slate-400 italic">Chưa giao</span>
                </template>
              </el-table-column>

              <el-table-column label="Thao tác" width="160" align="center">
                <template #default="{ row }">
                  <div v-if="getStaffKpi(row.userId)?.status === 'PENDING_APPROVAL'" class="flex flex-col gap-1 items-center">
                    <span class="text-[10px] text-orange-400 font-bold bg-orange-50 px-2 py-0.5 rounded-md w-full text-center">⏳ Đang chờ Sale</span>
                    <el-button type="danger" link class="!text-[11px] !font-black !m-0" @click="handleCancelKpiRevision(getStaffKpi(row.userId)?.id)">
                      Hủy Yêu cầu
                    </el-button>
                  </div>
                  <el-button v-else-if="getStaffKpi(row.userId)?.status === 'LOCKED'" type="danger" text bg class="!rounded-lg !text-xs !font-bold" @click="openReviseKpiModal(row.userId)">
                    📝 Sửa
                  </el-button>
                  <el-button v-else type="warning" text bg class="!rounded-lg !text-xs !font-bold" @click="openKpiModal(row.userId)">
                    ✏️ Nhập thủ công
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="Phân Quyền & Cấp Tài Khoản" name="roles">
          <div class="py-4 px-2">
            <el-radio-group v-model="activeRoleTab" class="mb-6 crm-staff-tabs">
              <el-radio-button label="bulk">Cấp Hàng Loạt (Bulk)</el-radio-button>
              <el-radio-button label="manual">Gán Thủ Công (Tìm kiếm)</el-radio-button>
              <el-radio-button label="automation">Tự Động Hóa (Automation)</el-radio-button>
              <el-radio-button label="guide">Hướng dẫn (FAQ)</el-radio-button>
            </el-radio-group>

            <div v-if="activeRoleTab === 'bulk'" class="animate-fade-in">
              <div class="flex justify-between items-center mb-4 bg-indigo-50 p-4 rounded-xl border border-indigo-100">
                <div>
                  <p class="font-bold text-indigo-900">Danh sách nhân sự chưa được cấp quyền CRM</p>
                  <p class="text-xs text-indigo-500 font-medium">Tick chọn các User và phân quyền cho họ.</p>
                </div>
                <div class="flex gap-2">
                  <el-button type="success" :disabled="selectedNoRoleUsers.length === 0" :loading="store.isAssigning" @click="handleBulkAssign('SALE')" class="!font-bold !rounded-lg shadow-sm">
                    Gán quyền SALE ({{ selectedNoRoleUsers.length }})
                  </el-button>
                  <el-button type="primary" :disabled="selectedNoRoleUsers.length === 0" :loading="store.isAssigning" @click="handleBulkAssign('OFFICE_STAFF')" class="!bg-indigo-600 !border-none !font-bold !rounded-lg shadow-sm">
                    Gán quyền OFFICE STAFF ({{ selectedNoRoleUsers.length }})
                  </el-button>
                </div>
              </div>

              <el-table :data="store.noRoleUsers" @selection-change="(val) => selectedNoRoleUsers = val" border class="!rounded-xl shadow-sm">
                <el-table-column type="selection" width="50" align="center" />
                <el-table-column label="ID" prop="id" width="80" align="center" />
                <el-table-column label="Tên Nhân Sự" prop="fullName" min-width="180" />
                <el-table-column label="Email" prop="email" min-width="200" />
              </el-table>
            </div>

            <div v-if="activeRoleTab === 'manual'" class="animate-fade-in max-w-xl mx-auto mt-10">
              <div class="bg-white p-8 rounded-2xl border border-slate-200 shadow-sm">
                <h3 class="font-black text-slate-800 text-xl mb-6 text-center">Gán Quyền Đơn Lẻ</h3>
                <el-form label-position="top">
                  <el-form-item label="1. Chọn tài khoản cần gán quyền" required>
                    <el-select 
                      v-model="manualAssignForm.userId" 
                      filterable 
                      remote
                      reserve-keyword
                      placeholder="Gõ tên, SĐT hoặc email (ít nhất 2 ký tự)..."
                      :remote-method="searchNoRoleUsers"
                      :loading="isSearchingUsers"
                      class="w-full"
                    >
                      <el-option 
                        v-for="u in searchResultUsers" 
                        :key="u.id" 
                        :label="`${u.fullName || 'User'} (${u.email || u.phone})`" 
                        :value="u.id" 
                      />
                    </el-select>
                  </el-form-item>
                  
                  <el-form-item label="2. Chọn chức danh bổ nhiệm" required>
                    <el-radio-group v-model="manualAssignForm.roleName" class="w-full flex flex-col gap-3">
                      <el-radio value="SALE" class="!h-auto !p-4 !border !border-slate-200 !rounded-xl w-full mx-0 shadow-sm" border>
                        <div class="flex flex-col ml-2">
                          <span class="font-bold text-slate-800">Nhân viên Tuyển Sinh (SALE)</span>
                          <span class="text-xs text-slate-500 mt-1 whitespace-normal">Được cấp bàn làm việc riêng, nhận khách từ Ao chung và quản lý Kanban.</span>
                        </div>
                      </el-radio>
                      <el-radio value="OFFICE_STAFF" class="!h-auto !p-4 !border !border-slate-200 !rounded-xl w-full mx-0 shadow-sm" border>
                        <div class="flex flex-col ml-2">
                          <span class="font-bold text-indigo-700">Quản trị viên Văn phòng (OFFICE STAFF)</span>
                          <span class="text-xs text-slate-500 mt-1 whitespace-normal">Hỗ trợ các công việc giấy tờ, không bị đè KPI doanh thu.</span>
                        </div>
                      </el-radio>
                    </el-radio-group>
                  </el-form-item>
                  
                  <el-button type="primary" class="w-full !rounded-xl !bg-indigo-600 !border-none !font-bold mt-4" size="large" :loading="store.isAssigning" :disabled="!manualAssignForm.userId || !manualAssignForm.roleName" @click="handleManualAssign">
                    Xác nhận Bổ Nhiệm
                  </el-button>
                </el-form>
              </div>
            </div>

            <div v-if="activeRoleTab === 'automation'" class="animate-fade-in max-w-4xl mx-auto mt-6">
              <div class="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
                <div class="flex justify-between items-center mb-6">
                  <div>
                    <h3 class="font-black text-slate-800 text-xl">Luật Tự Động Phân Quyền</h3>
                    <p class="text-slate-500 mt-1 text-sm">Hệ thống sẽ quét mỗi 60 giây và tự động cấp quyền/tạo profile cho nhân sự.</p>
                  </div>
                  <el-button type="primary" disabled class="!bg-indigo-600 !border-none !rounded-xl font-bold shadow-md">Thêm Luật Mới (Comming Soon)</el-button>
                </div>

                <el-table :data="automationRules" v-loading="isLoadingRules" border class="!rounded-xl shadow-sm">
                  <el-table-column label="Tên quy tắc" prop="ruleName" min-width="200">
                    <template #default="{ row }"><span class="font-bold text-slate-700">{{ row.ruleName }}</span></template>
                  </el-table-column>
                  <el-table-column label="Điều kiện" min-width="200">
                    <template #default="{ row }">
                      <el-tag size="small" type="warning" class="!font-bold !rounded mr-2">{{ row.conditionType }}</el-tag>
                      <span class="font-medium text-slate-600">{{ row.conditionValue }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="Quyền tự cấp" prop="assignRoleName" width="150" align="center">
                    <template #default="{ row }">
                      <el-tag type="success" effect="dark" class="!font-bold !rounded-md">{{ row.assignRoleName }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="Bật/Tắt" width="100" align="center">
                    <template #default="{ row }">
                      <el-switch v-model="row.isActive" @change="toggleAutomationRule(row)" style="--el-switch-on-color: #10b981;" />
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </div>

            <div v-if="activeRoleTab === 'guide'" class="animate-fade-in max-w-3xl">
              <el-alert type="info" show-icon :closable="false" class="mb-4 !rounded-xl border border-blue-100">
                <template #title><span class="font-bold text-blue-800">Tại sao phải Phân Quyền (Roles)?</span></template>
                <p class="text-xs text-blue-700 mt-1">Hệ thống Goalin yêu cầu mỗi User phải có quyền tương ứng để truy cập đúng tính năng. Việc này cũng tự động tạo Không gian làm việc (Profile) cho họ.</p>
              </el-alert>

              <el-collapse class="!border-none rounded-xl overflow-hidden bg-white shadow-sm border border-slate-200">
                <el-collapse-item title="👨‍💼 Quyền SALE là gì?" name="1" class="px-4">
                  <p class="text-sm text-slate-600">Là nhân sự trực tiếp đem lại doanh thu. Có bàn làm việc Kanban, có bảng KPI, được tự động hứng khách từ luồng Auto-Distribute.</p>
                </el-collapse-item>
                <el-collapse-item title="🏢 Quyền OFFICE STAFF khác gì?" name="2" class="px-4">
                  <p class="text-sm text-slate-600">Là nhân sự hỗ trợ nội bộ. Không bị áp KPI, không nhận khách tự động, nhưng được phép view dữ liệu và xem báo cáo để phục vụ Kế toán/Hành chính.</p>
                </el-collapse-item>
                <el-collapse-item title="🗑️ Làm sao để thu hồi quyền?" name="3" class="px-4">
                  <p class="text-sm text-slate-600">Việc gỡ quyền trực tiếp có thể gây đứt gãy luồng Data. Hãy dùng tính năng <b>"Rút & Chuyển"</b> để bàn giao khách, sau đó <b>Tắt (OFF) Trạng thái nhận số</b> của họ ở Tab "Sức tải".</p>
                </el-collapse-item>
              </el-collapse>
            </div>

          </div>
        </el-tab-pane>

      </el-tabs>
    </div>

    <el-dialog v-model="showDistributeModal" title="🎲 Chia Số Tự Động (Auto Distribute)" width="450px" class="!rounded-2xl" @closed="selectedPipelineId = null">
      <div class="bg-indigo-50 border border-indigo-200 text-indigo-700 p-3 rounded-xl text-sm mb-4">
        Hệ thống sẽ vét khách từ "Ao chung" của Luồng bạn chọn và chia đều cho các Sale đang bật ON.
      </div>
      <el-form label-position="top">
        <el-form-item label="Chọn Luồng (Pipeline)" required>
          <el-select v-model="selectedPipelineId" class="w-full" placeholder="Chọn Pipeline...">
            <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDistributeModal = false" class="!rounded-lg">Hủy</el-button>
        <el-button type="primary" @click="handleConfirmDistribute" :loading="store.isSubmitting" :disabled="!selectedPipelineId" class="!rounded-lg !bg-indigo-600 !border-none">
          Bắt đầu Chia số
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showPipelineModal" :title="`🔗 Phân công & Cấp mức trần cho Sale #${assignPipelineForm.userId}`" width="500px" class="!rounded-2xl" @closed="selectedPipelinesForAssign = []">
      <p class="text-sm text-slate-500 mb-4">Chọn các luồng nhân viên này được phép chăm, và đặt "Sức chứa tối đa" cho riêng từng luồng.</p>
      
      <div class="mb-4">
        <label class="block font-bold text-slate-700 mb-1">1. Các luồng được phép truy cập:</label>
        <el-select v-model="selectedPipelinesForAssign" multiple class="w-full" placeholder="Chọn luồng..." @change="syncPipelineConfigList">
          <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>
      </div>

      <div v-if="assignPipelineForm.pipelines.length > 0" class="bg-slate-50 p-4 rounded-xl border border-slate-100">
        <label class="block font-bold text-slate-700 mb-3">2. Đặt mức trần (Capacity) độc lập:</label>
        <div v-for="config in assignPipelineForm.pipelines" :key="config.pipelineId" class="flex justify-between items-center mb-3 pb-3 border-b border-slate-200/50 last:mb-0 last:pb-0 last:border-none">
          <span class="font-bold text-sm text-indigo-700">{{ getPipelineName(config.pipelineId) }}</span>
          <div class="flex items-center gap-2">
            <span class="text-xs font-bold text-slate-400">Tối đa:</span>
            <el-input-number v-model="config.maxCapacity" :min="1" size="small" class="!w-24" />
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showPipelineModal = false" class="!rounded-lg font-bold">Hủy</el-button>
        <el-button type="primary" @click="submitPipelineAssign" :loading="store.isSubmitting" class="!rounded-lg !bg-indigo-600 !border-none font-bold">Lưu phân công</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showRevocationModal" title="⚠️ Xử lý Khách Hàng Tồn Đọng" width="600px" class="!rounded-2xl" @closed="danglingAction = 'KEEP'; newAssigneeIdForRevocation = null;">
      <el-alert type="warning" show-icon :closable="false" class="mb-4 !rounded-xl !bg-orange-50 border border-orange-200">
        <template #title>
          <span class="font-black text-orange-800 text-base">Nhân viên này đang chăm sóc {{ affectedLeadsCount }} khách hàng thuộc các luồng vừa bị tước quyền!</span>
        </template>
        <p class="text-sm font-medium text-orange-700 mt-2">Bạn muốn xử lý số khách đang dang dở này như thế nào?</p>
      </el-alert>
      <el-radio-group v-model="danglingAction" class="w-full flex flex-col gap-3">
        <el-radio value="KEEP" class="!h-auto !p-4 !border !border-slate-200 !rounded-xl w-full mx-0 shadow-sm hover:border-indigo-400 transition-all" border>
          <div class="flex flex-col ml-2 whitespace-normal">
            <span class="font-bold text-slate-800 text-[15px]">A. Cho phép làm nốt (Khuyên dùng)</span>
            <span class="text-sm text-slate-500 mt-1 leading-snug">Sale vẫn tiếp tục chăm sóc {{ affectedLeadsCount }} khách cũ cho đến khi chốt.</span>
          </div>
        </el-radio>
        <el-radio value="REASSIGN" class="!h-auto !p-4 !border !border-slate-200 !rounded-xl w-full mx-0 shadow-sm hover:border-indigo-400 transition-all" border>
          <div class="flex flex-col ml-2 whitespace-normal">
            <span class="font-bold text-slate-800 text-[15px]">B. Chuyển giao ngay (Reassign)</span>
            <span class="text-sm text-slate-500 mt-1 mb-2 leading-snug">Bàn giao {{ affectedLeadsCount }} khách này sang cho Sale khác.</span>
            <div v-if="danglingAction === 'REASSIGN'" class="mt-2 w-full pr-4" @click.prevent>
              <el-select v-model="newAssigneeIdForRevocation" class="w-full" placeholder="Chọn Sale nhận bàn giao..."><el-option v-for="staff in store.staffList.filter(s => s.userId !== assignPipelineForm.userId)" :key="staff.userId" :label="staff.staffName || 'Sale #' + staff.userId" :value="staff.userId" /></el-select>
            </div>
          </div>
        </el-radio>
        <el-radio value="RETURN_TO_POOL" class="!h-auto !p-4 !border !border-rose-200 !rounded-xl w-full mx-0 shadow-sm hover:bg-rose-50 transition-all" border>
          <div class="flex flex-col ml-2 whitespace-normal">
            <span class="font-bold text-rose-600 text-[15px]">C. Ép thu hồi về Ao Chung</span>
            <span class="text-sm text-rose-500 mt-1 leading-snug">Ném {{ affectedLeadsCount }} khách này về Ao chung để chia lại.</span>
          </div>
        </el-radio>
      </el-radio-group>
      <template #footer>
        <el-button @click="showRevocationModal = false" class="!rounded-lg font-bold">Hủy bỏ</el-button>
        <el-button type="primary" @click="confirmPipelineAssign" :loading="store.isSubmitting" :disabled="danglingAction === 'REASSIGN' && !newAssigneeIdForRevocation" class="!rounded-lg !bg-indigo-600 !border-none font-bold px-6">Xác nhận thực thi</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showReassignModal" :title="`🔄 Điều chuyển khách của Sale #${reassignForm.sourceStaffId}`" width="850px" class="!rounded-2xl" @closed="resetReassignModal">
      <div class="flex gap-4 mb-4 items-center bg-orange-50 p-3 rounded-xl border border-orange-100">
        <div class="flex-1">
           <label class="block text-xs font-bold text-orange-800 mb-1">Chuyển sang cho nhân viên (Bắt buộc):</label>
           <el-select v-model="reassignForm.newAssigneeId" class="w-full" placeholder="Chọn Sale nhận khách...">
             <el-option v-for="staff in store.staffList.filter(s => s.userId !== reassignForm.sourceStaffId)" :key="staff.userId" :label="staff.staffName || 'Sale #' + staff.userId" :value="staff.userId" />
           </el-select>
        </div>
      </div>
      <p class="font-bold text-slate-800 mb-3">Danh sách khách hàng <span class="text-rose-500 uppercase text-xs">(Đã gom theo luồng)</span>:</p>
      <div v-loading="isLoadingStaffLeads" class="max-h-[450px] overflow-y-auto pr-2 custom-scrollbar">
        <el-empty v-if="Object.keys(groupedStaffLeads).length === 0" description="Nhân viên này hiện không cầm khách nào đang chăm sóc." :image-size="80" />
        <div v-for="(leads, pId) in groupedStaffLeads" :key="pId" class="mb-5 last:mb-0 border border-indigo-100 rounded-xl overflow-hidden shadow-sm">
          <div class="bg-indigo-50/50 px-4 py-2 border-b border-indigo-100 flex justify-between items-center">
            <span class="font-black text-indigo-800 uppercase tracking-wide text-sm flex items-center gap-2"><span class="text-lg">📁</span> {{ getPipelineName(pId) }}</span>
            <el-tag type="info" effect="plain" class="!rounded-md !font-bold !bg-white">Đang có: {{ leads.length }} khách</el-tag>
          </div>
          <el-table :data="leads" size="small" @selection-change="(val: any[]) => handleGroupedLeadSelection(pId, val)" class="!border-none">
            <el-table-column type="selection" width="50" align="center" />
            <el-table-column label="Thông tin Khách" min-width="180">
              <template #default="{ row }">
                <div class="font-bold text-slate-800">{{ row.studentName || 'Khách vãng lai' }}</div>
                <div class="text-xs text-slate-500">{{ row.phone }}</div>
              </template>
            </el-table-column>
            <el-table-column label="Nguồn" prop="utmSource" width="120" align="center" />
            <el-table-column label="Tiềm năng" width="130" align="right">
              <template #default="{ row }"><span class="font-bold text-emerald-600">{{ formatCurrency(row.expectedRevenue) }}</span></template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      <template #footer>
        <div class="flex justify-between items-center w-full">
          <span class="text-sm font-bold text-slate-500">Đã tick chọn: <b class="text-indigo-600 text-xl">{{ reassignSelectedLeads.length }}</b> khách</span>
          <div>
            <el-button @click="showReassignModal = false" class="!rounded-lg font-bold">Hủy</el-button>
            <el-button type="primary" @click="handleReassign" :loading="store.isSubmitting" :disabled="!reassignForm.newAssigneeId || reassignSelectedLeads.length === 0" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8 shadow-md">🚀 Xác nhận Chuyển</el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="showKpiModal" :title="`✏️ Nhập Nháp KPI (${kpiForm.targetPeriod})`" width="450px" class="!rounded-2xl">
      <div class="bg-blue-50 text-blue-700 p-3 rounded-lg text-sm font-medium mb-4">Bạn đang tạo bản nháp KPI cho <b>Nhân viên #{{ kpiForm.salesId }}</b>. Bản nháp này Sale sẽ chưa nhìn thấy.</div>
      <el-form :model="kpiForm" label-position="top">
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Số Lead Cần Chốt"><el-input-number v-model="kpiForm.targetLeads" :min="0" class="w-full" /></el-form-item>
          <el-form-item label="Doanh Thu (VNĐ)"><el-input-number v-model="kpiForm.targetRevenue" :min="0" :step="1000000" class="w-full" /></el-form-item>
        </div>
        <el-form-item label="Thời hạn hoàn thành (Deadline)" required>
          <el-date-picker v-model="kpiForm.deadline" type="date" format="DD/MM/YYYY" value-format="YYYY-MM-DD" placeholder="Chọn ngày hết hạn" class="w-full" :disabled-date="disabledPastDates" />
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="showKpiModal = false" class="!rounded-lg">Hủy</el-button><el-button type="primary" @click="handleSaveKpi" :loading="store.isSubmitting" :disabled="!kpiForm.deadline" class="!rounded-lg !bg-indigo-600 !border-none">Lưu Bản Nháp</el-button></template>
    </el-dialog>

    <el-dialog v-model="showReviseKpiModal" :title="`📝 Yêu cầu Điều chỉnh KPI (${reviseForm.targetPeriod})`" width="450px" class="!rounded-2xl">
      <el-alert type="error" :closable="false" class="mb-4 !rounded-xl !bg-rose-50 border border-rose-200">
        <template #title><span class="font-black text-rose-800 text-sm">Cảnh báo: Bản ghi này đã bị khóa!</span></template>
        <p class="text-xs font-medium text-rose-700 mt-1">Việc thay đổi sẽ không được áp dụng ngay. Một thông báo sẽ được gửi đến Sale để họ xác nhận đồng ý với chỉ tiêu mới này.</p>
      </el-alert>
      <el-form :model="reviseForm" label-position="top">
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Số Lead MỚI"><el-input-number v-model="reviseForm.targetLeads" :min="0" class="w-full" /></el-form-item>
          <el-form-item label="Doanh Thu MỚI (VNĐ)"><el-input-number v-model="reviseForm.targetRevenue" :min="0" :step="1000000" class="w-full" /></el-form-item>
        </div>
        <el-form-item label="Hạn chót MỚI (Deadline)" required>
          <el-date-picker v-model="reviseForm.deadline" type="date" format="DD/MM/YYYY" value-format="YYYY-MM-DD" class="w-full" :disabled-date="disabledPastDates" />
        </el-form-item>
        <el-form-item label="Lý do điều chỉnh (Bắt buộc)" required>
          <el-input type="textarea" v-model="reviseForm.reason" rows="3" placeholder="VD: Công ty cắt giảm ngân sách quảng cáo, giảm target xuống..." class="!font-medium" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReviseKpiModal = false" class="!rounded-lg">Hủy</el-button>
        <el-button type="danger" @click="submitReviseKpi" :loading="store.isSubmitting" :disabled="!reviseForm.reason || reviseForm.reason.length < 5" class="!rounded-lg font-bold">Gửi Yêu Cầu Cho Sale</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showImportKpiModal" :title="`📥 Nạp KPI từ Excel (${filterKpiValue})`" width="800px" class="!rounded-2xl" @closed="previewKpiData = []">
      <div v-if="previewKpiData.length === 0" class="space-y-4">
        <div class="flex items-center justify-between p-4 bg-indigo-50 rounded-2xl border border-indigo-100">
          <div class="flex items-center gap-3">
            <span class="text-2xl">📋</span>
            <div>
              <p class="text-sm font-black text-indigo-900">Chưa có file mẫu chuẩn?</p>
              <p class="text-xs text-indigo-500 font-medium">Bấm tải file mẫu chứa sẵn danh sách toàn bộ Sale để điền.</p>
            </div>
          </div>
          <el-button type="primary" link class="!font-black" @click="downloadKpiTemplate">TẢI FILE MẪU</el-button>
        </div>
        <el-upload drag action="#" :auto-upload="false" :limit="1" :on-change="handleKpiFileChange" accept=".xlsx">
          <el-icon class="el-icon--upload"><upload-filled /></el-icon>
          <div class="el-upload__text">Kéo thả file Excel vào đây hoặc <em>nhấp để chọn</em></div>
        </el-upload>
      </div>
      <div v-else>
        <div class="flex justify-between items-center mb-2">
          <p class="text-sm font-bold text-slate-800">Xem trước Dữ liệu ({{ previewKpiData.length }} dòng hợp lệ)</p>
          <el-button link type="primary" @click="previewKpiData = []">Tải file khác</el-button>
        </div>
        <el-table :data="previewKpiData" max-height="300" border size="small" class="!rounded-lg shadow-sm">
          <el-table-column label="Sale ID" prop="salesId" width="80" align="center" />
          <el-table-column label="Tên Nhân Viên" prop="staffName" min-width="150" />
          <el-table-column label="Số Lead" prop="targetLeads" width="100" align="center" />
          <el-table-column label="Doanh Thu" width="120" align="right">
            <template #default="{ row }"><span class="font-bold text-emerald-600">{{ formatCurrency(row.targetRevenue) }}</span></template>
          </el-table-column>
          <el-table-column label="Deadline" prop="deadline" width="120" align="center" />
        </el-table>
      </div>
      <template #footer v-if="previewKpiData.length > 0">
        <el-button @click="showImportKpiModal = false" class="!rounded-lg">Hủy</el-button>
        <el-button type="primary" @click="submitBulkKpi" :loading="store.isSubmitting" class="!rounded-lg !bg-indigo-600 !border-none font-bold">Xác nhận Nạp (Lưu Nháp)</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import * as XLSX from 'xlsx';
import { ref, reactive, onMounted, computed } from 'vue';
import { useCrmStaffManagerStore } from '../stores/crm-staff-manager.store';
import { useCrmSettingsStore } from '../stores/crm-settings.store';
import { crmLeadService } from '../services/crm-lead.service'; 
import { EditPen, UploadFilled } from '@element-plus/icons-vue';
import dayjs from 'dayjs';
import { useAppStore } from '@/stores/app.store';
import { ElMessageBox, ElMessage } from 'element-plus'; 
import { crmStaffManagerService } from '../services/crm-staff-manager.service';

const store = useCrmStaffManagerStore();
const appStore = useAppStore(); 
const settingsStore = useCrmSettingsStore(); 

const activeTab = ref('capacity'); 
const activeRoleTab = ref('bulk'); 

// Hàm xử lý chặn chọn ngày quá khứ cho DatePicker (TS)
const disabledPastDates = (time: Date) => {
  return time.getTime() < Date.now() - 86400000;
};

// --- STATES MODAL CHIA SỐ ---
const showDistributeModal = ref(false);
const selectedPipelineId = ref<number | null>(null);

// --- STATES PHÂN QUYỀN ---
const selectedNoRoleUsers = ref<any[]>([]);
const manualAssignForm = reactive({ userId: null, roleName: '' });
const isSearchingUsers = ref(false);
const searchResultUsers = ref<any[]>([]);
const automationRules = ref<any[]>([]);
const isLoadingRules = ref(false);

// --- RADAR STATE ---
const radarPipelineId = ref<number | null>(null);

const loadRadarStats = () => {
  if (radarPipelineId.value) store.fetchPipelineStaffStatsAction(radarPipelineId.value);
};

// --- TRẠNG THÁI BỘ LỌC KPI ---
const filterKpiType = ref('MONTH'); 
const filterKpiValue = ref(dayjs().format('MM-YYYY')); 

// --- STATES LUỒNG MỚI (ĐA SỨC CHỨA) ---
const showPipelineModal = ref(false);
const selectedPipelinesForAssign = ref<number[]>([]);
const assignPipelineForm = reactive({ 
  userId: 0, 
  pipelines: [] as { pipelineId: number, maxCapacity: number }[] 
});
const showRevocationModal = ref(false);
const affectedLeadsCount = ref(0);
const danglingAction = ref('KEEP'); 
const newAssigneeIdForRevocation = ref<number | null>(null);

// --- STATES REASSIGN (CHUYỂN KHÁCH) ---
const showReassignModal = ref(false);
const isLoadingStaffLeads = ref(false);
const sourceStaffLeads = ref<any[]>([]);
const reassignSelectedLeads = ref<any[]>([]); 
const reassignForm = reactive({ sourceStaffId: 0, newAssigneeId: null as number | null });
const selectedLeadsByPipeline = ref<Record<string, any[]>>({});

// --- STATES KPI THỦ CÔNG & REVISE & IMPORT ---
const showKpiModal = ref(false);
const currentEditKpiId = ref<number | null>(null);
const kpiForm = reactive({ salesId: 0, periodType: '', targetPeriod: '', targetLeads: 0, targetRevenue: 0, deadline: '' });
const showReviseKpiModal = ref(false);
const reviseForm = reactive({ id: 0, targetPeriod: '', targetLeads: 0, targetRevenue: 0, deadline: '', reason: '' });
const showImportKpiModal = ref(false);
const previewKpiData = ref<any[]>([]);

onMounted(() => {
  store.fetchStaffStatus();
  settingsStore.fetchPipelines(); 
  loadKpis();
  store.fetchNoRoleUsers(); 
  loadAutomationRules(); // 🌟 Đã bật lại tải luật tự động
});

const hasDraftKpis = computed(() => {
  return store.kpiList.some(k => k.status === 'DRAFT');
});

// =====================================
// 🌟 LOGIC PHÂN QUYỀN (ROLE ASSIGNMENT)
// =====================================

const searchNoRoleUsers = async (query: string) => {
  if (query && query.length >= 2) {
    isSearchingUsers.value = true;
    try {
      const res: any = await crmStaffManagerService.searchUsersNoRole(query);
      // Đã sửa bóc tách Payload chuẩn xác
      searchResultUsers.value = res.data?.result || res.result || [];
    } catch (e) {
      console.error(e);
    } finally {
      isSearchingUsers.value = false;
    }
  } else {
    searchResultUsers.value = [];
  }
};

const loadAutomationRules = async () => {
  isLoadingRules.value = true;
  try {
    const res: any = await crmStaffManagerService.getAutomationRules();
    // Đã sửa bóc tách Payload chuẩn xác
    automationRules.value = res.data?.result || res.result || [];
  } finally {
    isLoadingRules.value = false;
  }
};

const toggleAutomationRule = async (row: any) => {
  try {
    await crmStaffManagerService.toggleAutomationRule(row.id, row.isActive);
    ElMessage.success("Đã cập nhật trạng thái luật");
  } catch (e) {
    row.isActive = !row.isActive; // Revert nếu lỗi
    ElMessage.error("Lỗi cập nhật");
  }
};

const handleBulkAssign = (roleName: string) => {
  if (selectedNoRoleUsers.value.length === 0) return;
  const userIds = selectedNoRoleUsers.value.map(u => u.id);
  
  ElMessageBox.confirm(`Bạn có chắc chắn muốn cấp quyền ${roleName} cho ${userIds.length} tài khoản này? Việc này sẽ tự động tạo Không gian làm việc CRM cho họ.`, 'Xác nhận cấp quyền', {
    confirmButtonText: 'Đồng ý', cancelButtonText: 'Hủy', type: 'warning'
  }).then(async () => {
    const success = await store.assignRolesAction(userIds, roleName);
    if (success) {
      selectedNoRoleUsers.value = [];
      store.fetchNoRoleUsers(); 
      store.fetchStaffStatus(); 
    }
  }).catch(() => {});
};

const handleManualAssign = async () => {
  if (!manualAssignForm.userId || !manualAssignForm.roleName) return;
  const success = await store.assignRolesAction([manualAssignForm.userId], manualAssignForm.roleName);
  if (success) {
    manualAssignForm.userId = null;
    manualAssignForm.roleName = '';
    store.fetchNoRoleUsers(); 
    store.fetchStaffStatus(); 
  }
};

// =====================================
// PHÂN CÔNG LUỒNG ĐA SỨC CHỨA
// =====================================
const getPipelineName = (pid: number | string) => {
  if (pid === 'UNKNOWN') return '⚠️ KHÁCH BỊ LỖI (CHƯA CÓ LUỒNG)';
  const p = settingsStore.pipelines.find(x => x.id == pid); 
  return p ? p.name : `Luồng #${pid}`;
};

const openPipelineAssignModal = (row: any) => {
  assignPipelineForm.userId = row.userId; 
  const configs = row.pipelineConfigs || [];
  selectedPipelinesForAssign.value = configs.map((c: any) => c.pipelineId);
  assignPipelineForm.pipelines = configs.map((c: any) => ({
    pipelineId: c.pipelineId,
    maxCapacity: c.maxCapacity
  }));
  showPipelineModal.value = true;
};

const syncPipelineConfigList = (newIds: number[]) => {
  const newPipelines: any[] = [];
  newIds.forEach(id => {
    const existing = assignPipelineForm.pipelines.find(p => p.pipelineId === id);
    newPipelines.push(existing ? existing : { pipelineId: id, maxCapacity: 10 });
  });
  assignPipelineForm.pipelines = newPipelines;
};

const submitPipelineAssign = async () => {
  const ids = assignPipelineForm.pipelines.map(p => p.pipelineId);
  const analysis = await store.analyzeRevocationAction(assignPipelineForm.userId, ids);
  
  if (analysis && analysis.hasRevokedPipelines && analysis.affectedLeadsCount > 0) {
    affectedLeadsCount.value = analysis.affectedLeadsCount; 
    showRevocationModal.value = true;
  } else {
    confirmPipelineAssign();
  }
};

const confirmPipelineAssign = async () => {
  const payload = {
    pipelines: assignPipelineForm.pipelines, 
    danglingAction: showRevocationModal.value ? danglingAction.value : null,
    newAssigneeId: danglingAction.value === 'REASSIGN' ? newAssigneeIdForRevocation.value : null
  };
  const success = await store.updateAllowedPipelinesAction(assignPipelineForm.userId, payload);
  if (success) { 
    showPipelineModal.value = false; 
    showRevocationModal.value = false; 
    if (radarPipelineId.value) loadRadarStats();
  }
};

const handleToggleStatus = async (row: any) => {
  const success = await store.toggleStatus(row.userId);
  if (!success) row.isAutoReceive = !row.isAutoReceive; 
};

const handleEditCapacity = (row: any) => {
  ElMessageBox.prompt('Nhập tổng sức chứa tối đa của nhân viên (Capacity):', 'Sửa sức chứa tổng', {
    confirmButtonText: 'Lưu', cancelButtonText: 'Hủy', inputPattern: /^[0-9]+$/, inputErrorMessage: 'Số nguyên', inputValue: row.maxLeadsCapacity?.toString() || '0'
  }).then(({ value }) => { store.updateCapacityAction(row.userId, parseInt(value)); }).catch(() => {});
};

const handleConfirmDistribute = async () => {
  if (!selectedPipelineId.value) return;
  const success = await store.triggerAutoDistribute(selectedPipelineId.value);
  if (success) showDistributeModal.value = false;
};

// =====================================
// LOGIC KPI ĐA KỲ
// =====================================
const loadKpis = () => { if (filterKpiType.value && filterKpiValue.value) store.fetchKpis(filterKpiType.value, filterKpiValue.value); };
const getStaffKpi = (staffId: number) => { return store.kpiList.find(k => k.salesId === staffId); };

const openKpiModal = (staffId: number) => {
  const existingKpi = getStaffKpi(staffId);
  kpiForm.salesId = staffId; kpiForm.periodType = filterKpiType.value; kpiForm.targetPeriod = filterKpiValue.value;
  if (existingKpi) {
    currentEditKpiId.value = existingKpi.id || null;
    kpiForm.targetLeads = existingKpi.targetLeads; kpiForm.targetRevenue = existingKpi.targetRevenue; kpiForm.deadline = existingKpi.deadline || '';
  } else {
    currentEditKpiId.value = null; kpiForm.targetLeads = 0; kpiForm.targetRevenue = 0; kpiForm.deadline = '';
  }
  showKpiModal.value = true;
};

const handleSaveKpi = async () => {
  const success = await store.saveKpi({ id: currentEditKpiId.value || undefined, ...kpiForm });
  if (success) { showKpiModal.value = false; loadKpis(); }
};

const openReviseKpiModal = (staffId: number) => {
  const existingKpi = getStaffKpi(staffId);
  if(!existingKpi || !existingKpi.id) return;
  reviseForm.id = existingKpi.id;
  reviseForm.targetPeriod = existingKpi.targetPeriod;
  reviseForm.targetLeads = existingKpi.targetLeads;
  reviseForm.targetRevenue = existingKpi.targetRevenue;
  reviseForm.deadline = existingKpi.deadline || '';
  reviseForm.reason = ''; 
  showReviseKpiModal.value = true;
};

const submitReviseKpi = async () => {
  const success = await store.reviseKpiAction(reviseForm.id, { 
    targetLeads: reviseForm.targetLeads, targetRevenue: reviseForm.targetRevenue, 
    deadline: reviseForm.deadline, reason: reviseForm.reason 
  });
  if (success) { showReviseKpiModal.value = false; loadKpis(); }
};

const handleLockKpi = () => {
  ElMessageBox.confirm(`Bạn có chắc chắn muốn CHỐT và BAN HÀNH KPI cho kỳ [${filterKpiValue.value}]? Sau khi chốt, các Sale sẽ thấy được mục tiêu và bạn không thể sửa trực tiếp được nữa.`, 'Xác nhận Ban hành', {
    confirmButtonText: '🔒 Chốt & Ban Hành', cancelButtonText: 'Hủy', type: 'success'
  }).then(async () => {
    await store.lockKpisAction(filterKpiType.value, filterKpiValue.value);
  }).catch(() => {});
};

const downloadKpiTemplate = () => {
  const defaultDeadline = filterKpiType.value === 'MONTH' ? dayjs(`01-${filterKpiValue.value}`, "DD-MM-YYYY").endOf('month').format('YYYY-MM-DD') : '';
  const rows = [ ["ID Nhân Viên", "Tên Nhân Viên", "Số Lead Cần Chốt", "Doanh Thu (VNĐ)", "Hạn Chót (YYYY-MM-DD)"] ];
  store.staffList.forEach(staff => {
    rows.push([staff.userId.toString(), staff.staffName || `Nhân viên ${staff.userId}`, "50", "100000000", defaultDeadline]);
  });
  const ws = XLSX.utils.aoa_to_sheet(rows);
  ws['!cols'] = [{ wch: 15 }, { wch: 25 }, { wch: 20 }, { wch: 20 }, { wch: 25 }];
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, "KPI_Template");
  XLSX.writeFile(wb, `Mau_Giao_KPI_${filterKpiValue.value}.xlsx`);
};

const handleKpiFileChange = (file: any) => {
  const reader = new FileReader();
  reader.onload = (e) => {
    const data = new Uint8Array(e.target?.result as ArrayBuffer);
    const workbook = XLSX.read(data, { type: 'array' });
    const sheetName = workbook.SheetNames[0];
    if (!sheetName) return ElMessage.error("File rỗng!");
    const worksheet = workbook.Sheets[sheetName];
    if (!worksheet) return ElMessage.error("Lỗi đọc sheet!");
    
    const sheetData = XLSX.utils.sheet_to_json(worksheet, { header: 1 });
    const parsedData: any[] = [];
    for (let i = 1; i < sheetData.length; i++) {
      const row: any = sheetData[i];
      if (row.length === 0 || !row[0]) continue; 
      parsedData.push({
        salesId: parseInt(row[0]), staffName: row[1],
        targetLeads: parseInt(row[2]) || 0, targetRevenue: parseFloat(row[3]) || 0,
        deadline: row[4] || ''
      });
    }
    previewKpiData.value = parsedData;
  };
  reader.readAsArrayBuffer(file.raw);
};

const submitBulkKpi = async () => {
  if (previewKpiData.value.length === 0) return;
  const payload = {
    periodType: filterKpiType.value, targetPeriod: filterKpiValue.value,
    items: previewKpiData.value.map(p => ({
      salesId: p.salesId, targetLeads: p.targetLeads, targetRevenue: p.targetRevenue, deadline: p.deadline
    }))
  };
  const success = await store.importBulkKpisAction(payload);
  if (success) { showImportKpiModal.value = false; previewKpiData.value = []; }
};

const handleCancelKpiRevision = (kpiId?: number) => {
  if (!kpiId) return; 
  ElMessageBox.confirm('Bạn có chắc chắn muốn thu hồi đề xuất thay đổi KPI này?', 'Thu hồi', {
    confirmButtonText: 'Đồng ý', cancelButtonText: 'Hủy', type: 'warning'
  }).then(async () => {
    const success = await store.cancelKpiRevisionAction(kpiId);
    if(success) loadKpis();
  }).catch(() => {});
};

// =====================================
// LOGIC REASSIGN (CHUYỂN KHÁCH)
// =====================================
const groupedStaffLeads = computed(() => {
  const groups: Record<string, any[]> = {};
  sourceStaffLeads.value.forEach(lead => {
    const pId = lead.pipelineId ? String(lead.pipelineId) : 'UNKNOWN';
    if (!groups[pId]) groups[pId] = [];
    groups[pId].push(lead);
  });
  return groups;
});

const handleGroupedLeadSelection = (pId: string | number, val: any[]) => {
  selectedLeadsByPipeline.value[String(pId)] = val;
  reassignSelectedLeads.value = Object.values(selectedLeadsByPipeline.value).flat();
};

const resetReassignModal = () => {
  reassignSelectedLeads.value = [];
  selectedLeadsByPipeline.value = {};
  sourceStaffLeads.value = [];
  reassignForm.newAssigneeId = null;
};

const openReassignModal = async (row: any) => {
  resetReassignModal();
  reassignForm.sourceStaffId = row.userId; 
  showReassignModal.value = true; 
  isLoadingStaffLeads.value = true;
  try {
    const data = await store.getActiveLeadsForReassignAction(row.userId);
    sourceStaffLeads.value = data;
  } catch (e) { console.error(e); } 
  finally { isLoadingStaffLeads.value = false; }
};

const handleReassign = async () => {
  if (!reassignForm.newAssigneeId || reassignSelectedLeads.value.length === 0) return;
  const leadIds = reassignSelectedLeads.value.map(row => row.id);
  const success = await store.reassignLeads({ leadIds, newAssigneeId: reassignForm.newAssigneeId });
  if (success) showReassignModal.value = false;
};

// --- UTILS UI ---
const formatCurrency = (value?: number) => {
  if (!value) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};
const formatDate = (dateStr?: string) => {
  if (!dateStr) return '';
  const [yyyy, mm, dd] = dateStr.split('-');
  return `${dd}/${mm}/${yyyy}`;
};
const getCapacityColor = (current: number, max: number) => {
  const ratio = current / (max || 1);
  if (ratio >= 0.9) return { text: 'text-red-600', hex: '#ef4444' };
  if (ratio >= 0.7) return { text: 'text-orange-500', hex: '#f97316' };
  return { text: 'text-emerald-600', hex: '#10b981' };
};

</script>

<style scoped>
.animate-fade-in { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
:deep(.crm-staff-tabs .el-tabs__item) { font-weight: 600; color: #64748b; font-size: 16px; padding: 0 24px; }
:deep(.crm-staff-tabs .el-tabs__item.is-active) { color: #4f46e5; }
:deep(.crm-staff-tabs .el-tabs__active-bar) { background-color: #4f46e5; height: 3px; border-radius: 3px; }
</style>
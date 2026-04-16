<template>
  <div class="p-6 max-w-[1600px] mx-auto min-h-[calc(100vh-80px)] flex flex-col" v-loading="store.isLoading || isExporting || isLoadingStats">
    
    <el-tabs v-model="activeTab" class="crm-lead-tabs custom-tabs">
      
      <el-tab-pane label="Quản lý Lead Tổng & Ao Chung" name="main">
        <div class="py-4 flex flex-col h-full">
          
          <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
            <div 
              v-for="pool in store.poolSummaries" :key="pool.pipelineId"
              class="bg-white p-5 rounded-3xl border border-slate-100 shadow-sm hover:shadow-md transition-all cursor-pointer group"
              @click="filterByPool(pool.pipelineId)"
            >
              <div class="flex justify-between items-start mb-2">
                <div class="p-2 bg-indigo-50 text-indigo-600 rounded-xl group-hover:bg-indigo-600 group-hover:text-white transition-colors">
                  <span class="text-xl">🏝️</span>
                </div>
                <el-tag type="warning" effect="light" class="!rounded-lg !font-bold !border-none">Ao chung</el-tag>
              </div>
              <h3 class="text-xs font-black text-slate-400 uppercase tracking-widest mb-1">{{ pool.pipelineName }}</h3>
              <div class="flex items-baseline gap-2">
                <span class="text-3xl font-black text-slate-800">{{ pool.unassignedCount }}</span>
                <span class="text-xs font-bold text-slate-400">/ Tổng {{ pool.totalLeads }}</span>
              </div>
            </div>

            <div v-if="store.poolSummaries.length === 0" class="col-span-full py-4 text-center text-slate-400 text-sm italic">
              Đang tải dữ liệu các luồng vận hành...
            </div>
          </div>

          <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-6 shrink-0">
            <div>
              <h1 class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-3">
                📇 Quản lý Lead Tổng
              </h1>
              <p class="text-slate-500 mt-1 font-medium">Bể chứa và điều phối dữ liệu khách hàng toàn hệ thống</p>
            </div>
            
            <div class="flex gap-3">
              <el-button 
                size="large" 
                class="!rounded-xl !border-slate-200 !text-slate-600 shadow-sm hover:!bg-slate-50"
                @click="showImportModal = true"
              >
                <span class="mr-2">📥</span> Import Excel
              </el-button>

              <el-button 
                type="primary" 
                size="large" 
                class="!rounded-xl !bg-indigo-600 !border-none shadow-lg shadow-indigo-100 font-bold"
                @click="showCreateModal = true"
              >
                <span class="mr-2">➕</span> Tạo mới
              </el-button>
            </div>
          </div>

          <div class="bg-white p-5 rounded-3xl border border-slate-100 mb-6 shadow-sm shrink-0">
            <div class="flex flex-wrap gap-4 items-center">
              <el-input 
                v-model="filterParams.keyword" 
                placeholder="🔍 Tìm tên, SĐT, Email..." 
                class="!w-72"
                clearable 
                @keyup.enter="handleSearch" 
              />
              
              <el-select v-model="filterParams.pipelineId" placeholder="Tất cả Pipeline" clearable @change="handleSearch" class="!w-48">
                <el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
              </el-select>

              <el-select v-model="filterParams.utmSource" placeholder="Nguồn khách (Tất cả)" clearable @change="handleSearch" class="!w-48">
                <el-option v-for="source in settingsStore.leadSources" :key="source.code" :label="source.name" :value="source.code" />
              </el-select>

              <el-checkbox 
                v-model="onlyPool" 
                label="Chỉ hiện khách vô chủ (Ao chung)" 
                border 
                class="!rounded-xl !h-10 !font-bold !m-0" 
                @change="handleSearch" 
              />

              <div class="ml-auto flex gap-2">
                <el-button @click="resetFilters" class="!rounded-xl font-bold">Đặt lại</el-button>
                <el-button 
                  type="primary" 
                  @click="handleSearch" 
                  class="!rounded-xl !bg-slate-800 !border-none font-black px-8"
                >
                  LỌC DỮ LIỆU
                </el-button>
              </div>
            </div>
          </div>

          <div v-if="selectedLeads.length > 0" class="bg-indigo-50 border border-indigo-200 p-3 rounded-2xl mb-4 flex justify-between items-center animate-fade-in shrink-0">
            <span class="text-sm font-bold text-indigo-800 ml-2">Đã chọn: <span class="text-lg">{{ selectedLeads.length }}</span> khách hàng</span>
            
            <div class="flex gap-2">
              <el-button type="primary" @click="showMovePipelineModal = true" class="!rounded-xl !bg-indigo-600 !border-none font-bold shadow-md shadow-indigo-200">
                🔄 Chuyển sang Bể khác
              </el-button>

              <el-button 
                v-if="onlyPool && filterParams.pipelineId" 
                type="warning" 
                @click="openManualDistributeModal" 
                class="!rounded-xl !bg-orange-500 !border-none font-black shadow-md shadow-orange-200 text-white"
              >
                🎯 Phát Bài Thủ Công ({{ selectedLeads.length }})
              </el-button>

              <el-button 
                v-if="onlyPool && filterParams.pipelineId" 
                type="success" 
                @click="showAutoDistributeModal = true" 
                class="!rounded-xl !bg-emerald-500 !border-none font-black shadow-md shadow-emerald-200"
              >
                🎲 Vét Ao & Chia Đều
              </el-button>
            </div>
          </div>

          <div class="bg-white border border-slate-100 rounded-3xl overflow-hidden shadow-sm flex-1 flex flex-col">
            
            <el-table :data="store.leads" style="width: 100%" class="flex-1 overflow-auto" @selection-change="handleSelectionChange">
              
              <el-table-column type="selection" width="55" align="center" />

              <el-table-column label="Thông tin Khách hàng" min-width="280">
                <template #default="{ row }">
                  <div class="flex items-center gap-4 py-1">
                    <div class="w-11 h-11 rounded-2xl bg-indigo-50 text-indigo-600 flex items-center justify-center font-black shrink-0 border border-indigo-100">
                      {{ (row.studentName || 'U').charAt(0).toUpperCase() }}
                    </div>
                    <div class="min-w-0">
                      <p class="font-bold text-slate-800 text-sm truncate" :title="row.studentName">{{ row.studentName || 'Chưa rõ tên' }}</p>
                      <p class="text-xs text-slate-400 font-bold mt-0.5 flex items-center gap-1">
                        <span class="text-indigo-400">📞</span> {{ row.phone || 'Không có SĐT' }}
                      </p>
                    </div>
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="Tình trạng" width="160" align="center">
                <template #default="{ row }">
                  <div v-if="isWon(row.stageId)" class="bg-emerald-50 text-emerald-600 font-black px-2 py-1.5 rounded-lg text-[11px] border border-emerald-100 uppercase tracking-widest shadow-sm">
                    🏆 Thành công
                  </div>
                  <div v-else-if="isLost(row.stageId)" class="bg-rose-50 text-rose-600 font-black px-2 py-1.5 rounded-lg text-[11px] border border-rose-100 uppercase tracking-widest shadow-sm">
                    🚫 Thất bại
                  </div>
                  <div v-else-if="!row.assignedTo" class="bg-amber-50 text-amber-600 font-black px-2 py-1.5 rounded-lg text-[11px] border border-amber-100 uppercase tracking-widest shadow-sm">
                    📥 Chưa chăm (Ao)
                  </div>
                  <div v-else class="bg-indigo-50 text-indigo-600 font-black px-2 py-1.5 rounded-lg text-[11px] border border-indigo-100 uppercase tracking-widest shadow-sm">
                    🔥 Đang chăm sóc
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="Phụ trách" width="200">
                <template #default="{ row }">
                  <div v-if="row.assignedTo" class="flex items-center gap-2">
                    <img :src="`https://ui-avatars.com/api/?name=S${row.assignedTo}&background=random`" class="w-6 h-6 rounded-full" />
                    <span class="font-bold text-slate-600 text-xs">Sale ID: #{{ row.assignedTo }}</span>
                  </div>
                  <el-tag v-else type="warning" class="!bg-orange-50 !text-orange-600 !border-none !font-black !rounded-md">Chưa có chủ</el-tag>
                </template>
              </el-table-column>

              <el-table-column label="Doanh thu dự kiến" width="160" align="right">
                <template #default="{ row }">
                  <span class="font-black text-slate-700 text-sm">{{ formatCurrency(row.expectedRevenue) }}</span>
                </template>
              </el-table-column>

              <el-table-column prop="utmSource" label="Nguồn" width="140" align="center">
                <template #default="{ row }">
                  <span class="text-[10px] font-black text-slate-500 bg-slate-100 px-2 py-1 rounded-md uppercase tracking-tighter">
                    {{ row.utmSource || 'DIRECT' }}
                  </span>
                </template>
              </el-table-column>
              
              <el-table-column label="Thao tác" width="100" align="center" fixed="right">
                <template #default="{ row }">
                  <el-button circle @click="openLeadDetail(row.id)" class="!bg-slate-50 !border-none hover:!bg-indigo-50 hover:!text-indigo-600">
                    <el-icon><View /></el-icon>
                  </el-button>
                </template>
              </el-table-column>

              <template #empty>
                <div class="py-20 text-center">
                  <el-empty description="Không tìm thấy khách hàng nào phù hợp bộ lọc" />
                </div>
              </template>
            </el-table>

            <div class="p-5 border-t border-slate-50 flex justify-between items-center bg-slate-50/30">
              <span class="text-[10px] font-black text-slate-400 uppercase tracking-widest ml-2">
                Tổng cộng: {{ store.totalElements }} khách hàng
              </span>
              <el-pagination
                v-model:current-page="filterParams.page"
                v-model:page-size="filterParams.size"
                :page-sizes="[10, 20, 50, 100]"
                :pager-count="5" 
                layout="total, sizes, prev, pager, next, jumper"
                :total="store.totalElements || 0"
                @current-change="loadData"
                @size-change="handleSizeChange"
                background
              />
            </div>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="Báo Cáo & Đối Soát Kế Toán" name="lost_analysis">
        <div class="py-4">
          
          <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
            
            <div class="bg-slate-50 p-6 rounded-3xl border border-slate-100 shadow-inner flex flex-col justify-between">
              <div>
                <h2 class="text-xl font-black text-slate-800 flex items-center gap-2 mb-2">
                  <span>📉</span> Phân tích Khách hàng Thất bại
                </h2>
                <p class="text-sm font-medium text-slate-500 mb-4">Xem thống kê và xuất danh sách khách từ chối, rớt deal.</p>
                <div class="flex flex-col gap-2 mb-6">
                  <span class="text-xs font-bold text-slate-600 uppercase tracking-widest">Kỳ báo cáo:</span>
                  <el-date-picker
                    v-model="lostExportDateRange"
                    type="daterange"
                    range-separator="Đến"
                    start-placeholder="Ngày bắt đầu"
                    end-placeholder="Ngày kết thúc"
                    format="DD/MM/YYYY"
                    value-format="YYYY-MM-DD"
                    class="w-full"
                    @change="fetchLostStats" 
                  />
                </div>
              </div>
              <el-button 
                type="info" 
                class="w-full !rounded-xl !font-black !h-12 shadow-sm border-slate-300"
                :disabled="!lostExportDateRange || lostExportDateRange.length !== 2"
                @click="handleRequestOtp('LOST')"
                :loading="isRequestingOtp && currentExportAction === 'LOST'"
              >
                <el-icon class="mr-2"><Lock /></el-icon> GỬI MÃ OTP XUẤT FILE RỚT
              </el-button>
            </div>

            <div class="bg-emerald-50/50 p-6 rounded-3xl border border-emerald-100 shadow-inner flex flex-col justify-between">
              <div>
                <h2 class="text-xl font-black text-emerald-800 flex items-center gap-2 mb-2">
                  <span>💰</span> Đối soát Doanh Thu (Kế Toán)
                </h2>
                <p class="text-sm font-medium text-emerald-600 mb-4">Xuất file khách chốt thành công kèm Mã giao dịch để dò Sao kê.</p>
                <div class="flex flex-col gap-2 mb-6">
                  <span class="text-xs font-bold text-emerald-700 uppercase tracking-widest">Kỳ đối soát:</span>
                  <el-date-picker
                    v-model="wonExportDateRange"
                    type="daterange"
                    range-separator="Đến"
                    start-placeholder="Ngày bắt đầu"
                    end-placeholder="Ngày kết thúc"
                    format="DD/MM/YYYY"
                    value-format="YYYY-MM-DD"
                    class="w-full"
                  />
                </div>
              </div>
              <el-button 
                type="success" 
                class="w-full !rounded-xl !bg-emerald-500 !border-none !font-black !h-12 shadow-md shadow-emerald-200"
                :disabled="!wonExportDateRange || wonExportDateRange.length !== 2"
                @click="handleRequestOtp('WON')"
                :loading="isRequestingOtp && currentExportAction === 'WON'"
              >
                <el-icon class="mr-2"><Lock /></el-icon> GỬI MÃ OTP XUẤT DOANH THU
              </el-button>
            </div>

          </div>

          <div class="bg-white p-6 rounded-3xl border border-slate-100 shadow-sm" v-loading="isLoadingStats">
            <h3 class="text-lg font-black text-slate-800 mb-6 border-b border-slate-100 pb-4 flex justify-between">
              <span>📊 Top Lý do khách hàng từ chối dịch vụ</span>
              <span v-if="lostStats.length > 0" class="text-sm text-slate-400 font-medium">Cập nhật theo chu kỳ đã chọn ở thẻ "Khách Rớt"</span>
            </h3>
            
            <div v-if="lostStats.length > 0" class="space-y-5">
              <div v-for="(stat, index) in lostStats" :key="stat.reasonId" class="group">
                <div class="flex justify-between items-end mb-1">
                  <div class="flex items-center gap-2">
                    <span class="text-sm font-black text-slate-400">#{{ index + 1 }}</span>
                    <span class="font-bold text-slate-700">{{ stat.reasonName }}</span>
                  </div>
                  <div class="text-right">
                    <span class="font-black text-slate-800">{{ stat.count }}</span>
                    <span class="text-xs font-bold text-slate-400 ml-1">khách ({{ stat.percentage }}%)</span>
                  </div>
                </div>
                <el-progress 
                  :percentage="stat.percentage" 
                  :show-text="false" 
                  :stroke-width="12" 
                  :color="index === 0 ? '#ef4444' : (index === 1 ? '#f97316' : '#cbd5e1')" 
                  class="group-hover:opacity-80 transition-opacity"
                />
              </div>
            </div>

            <div v-else class="text-center py-12">
              <span class="text-6xl grayscale opacity-20 block mb-4">📈</span>
              <p class="font-bold text-slate-400">{{ (!lostExportDateRange || lostExportDateRange.length === 0) ? 'Vui lòng chọn khoảng thời gian ở trên để xem thống kê.' : 'Không có dữ liệu khách rớt trong khoảng thời gian này.' }}</p>
            </div>
          </div>

        </div>
      </el-tab-pane>

    </el-tabs>

    <el-dialog v-model="showCreateModal" title="➕ Thêm Khách Hàng Mới" width="550px" class="!rounded-3xl" @closed="resetCreateForm">
      <div class="py-2">
        <el-alert title="Bạn đang tạo khách thủ công" type="info" description="Khách hàng này sẽ được đưa vào cột đầu tiên của Luồng chăm sóc bạn chọn." show-icon :closable="false" class="mb-6 !rounded-xl" />
        <el-form label-position="top">
          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="1. Họ và Tên" required><el-input v-model="createForm.rawName" placeholder="VD: Nguyễn Văn A..." /></el-form-item>
            <el-form-item label="2. Số điện thoại" required><el-input v-model="createForm.rawPhone" placeholder="VD: 0987654321..." /></el-form-item>
          </div>
          <el-form-item label="3. Chọn luồng (Pipeline) đổ vào" required>
            <el-select v-model="createForm.pipelineId" class="w-full" placeholder="Chọn Pipeline đích..."><el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" /></el-select>
          </el-form-item>
          <div class="grid grid-cols-2 gap-4">
   <el-form-item label="4. Dịch vụ quan tâm / Nhu cầu">
      <el-input v-model="createForm.rawDemand" placeholder="VD: Khóa DISC, Tư vấn 1-1..." clearable />
   </el-form-item>
   <el-form-item label="5. Nguồn khách (UTM)" required>
      <el-select v-model="createForm.utmSource" class="w-full" placeholder="Chọn nguồn khách...">
         <el-option v-for="source in settingsStore.leadSources" :key="source.code" :label="source.name" :value="source.code" />
      </el-select>
   </el-form-item>
</div>
        </el-form>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3">
          <el-button @click="showCreateModal = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button type="primary" @click="handleCreateLead" :loading="store.isSubmitting" :disabled="!createForm.rawName || !createForm.rawPhone || !createForm.pipelineId || !createForm.utmSource" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8">Xác nhận tạo</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="showMovePipelineModal" title="🔄 Chuyển Bể (Cross-Pipeline Transfer)" width="450px" class="!rounded-3xl" @closed="targetPipelineId = null">
        <div class="mb-4 text-sm text-slate-600 bg-slate-50 p-3 rounded-xl border border-slate-100">Bạn đang chuyển <b class="text-indigo-600">{{ selectedLeads.length }}</b> khách hàng sang một luồng khác. Khách sẽ được tự động đưa về <b class="text-rose-500">cột đầu tiên (Ao chung)</b> của luồng mới để Sale chia nhau nhận lại.</div>
        <el-form label-position="top"><el-form-item label="Chọn Luồng (Pipeline) đích" required><el-select v-model="targetPipelineId" class="w-full" placeholder="Chọn Pipeline..."><el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" /></el-select></el-form-item></el-form>
        <template #footer><el-button @click="showMovePipelineModal = false" class="!rounded-xl font-bold">Hủy bỏ</el-button><el-button type="primary" @click="confirmMovePipeline" :loading="store.isSubmitting" :disabled="!targetPipelineId" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-6">Xác nhận Chuyển</el-button></template>
    </el-dialog>

    <el-dialog v-model="showImportModal" :title="importStep === 1 ? '📥 Bước 1: Tải lên & Phân tích file Excel' : '🔍 Bước 2: Duyệt trùng lặp & Chốt nạp'" :width="importStep === 1 ? '550px' : '900px'" class="!rounded-3xl transition-all duration-300" @closed="closeImportModal">
        <div v-if="importStep === 1" class="space-y-6">
        <div class="flex items-center justify-between p-4 bg-indigo-50 rounded-2xl border border-indigo-100"><div class="flex items-center gap-3"><span class="text-2xl">📋</span><div><p class="text-sm font-black text-indigo-900">Chưa có file mẫu chuẩn?</p></div></div><el-button type="primary" link class="!font-black" @click="downloadTemplate">TẢI FILE MẪU</el-button></div>
        <el-form label-position="top">
          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="Pipeline đích" required><el-select v-model="importForm.pipelineId" class="w-full"><el-option v-for="p in settingsStore.pipelines" :key="p.id" :label="p.name" :value="p.id" /></el-select></el-form-item>
            <el-form-item label="Nguồn khách" required><el-select v-model="importForm.utmSource" class="w-full"><el-option v-for="source in settingsStore.leadSources" :key="source.code" :label="source.name" :value="source.code" /></el-select></el-form-item>
          </div>
          <el-form-item label="Tải file (.xlsx)" required><el-upload drag action="#" :auto-upload="false" :limit="1" :on-change="handleFileChange" accept=".xlsx"><el-icon class="el-icon--upload"><upload-filled /></el-icon><div class="el-upload__text">Kéo thả file vào đây</div></el-upload></el-form-item>
        </el-form>
      </div>
      <div v-else-if="importStep === 2 && analyzeResult" class="py-2 animate-fade-in">
        <div class="grid grid-cols-3 gap-4 mb-6">
          <div class="p-4 bg-slate-50 rounded-2xl"><p class="text-[10px] font-black text-slate-400">Tổng dòng</p><p class="text-xl font-black text-slate-700">{{ analyzeResult.totalRows }}</p></div>
          <div class="p-4 bg-emerald-50 rounded-2xl"><p class="text-[10px] font-black text-emerald-400">Hợp lệ</p><p class="text-xl font-black text-emerald-600">{{ analyzeResult.validRows?.length || 0 }}</p></div>
          <div class="p-4 bg-rose-50 rounded-2xl"><p class="text-[10px] font-black text-rose-400">Lỗi</p><p class="text-xl font-black text-rose-600">{{ analyzeResult.errorDetails?.length || 0 }}</p></div>
        </div>
        <div v-if="analyzeResult.conflictRows?.length > 0" class="mb-4">
           <el-table :data="analyzeResult.conflictRows" max-height="350" border size="small" class="!rounded-xl overflow-hidden shadow-sm">
              <el-table-column label="Dòng" width="60" prop="rowIndex"></el-table-column>
              <el-table-column label="SĐT Trùng" width="110"><template #default="{row}"><span class="font-black text-rose-500">{{row.phone}}</span></template></el-table-column>
              <el-table-column label="Dữ liệu ĐANG CÓ"><template #default="{row}"><div class="text-xs font-bold">{{row.existingName}}</div></template></el-table-column>
              <el-table-column label="Dữ liệu MỚI EXCEL"><template #default="{row}"><div class="text-xs font-bold text-indigo-600">{{row.excelData.rawName}}</div></template></el-table-column>
              <el-table-column label="QUYẾT ĐỊNH" width="180" fixed="right"><template #default="{row}">
                <el-select v-model="conflictDecisions[row.rowIndex]" size="small"><el-option label="❌ Bỏ qua" value="skip" /><el-option label="🔄 Ghi đè" value="overwrite" /><el-option label="➕ Tạo mới" value="create" /></el-select>
              </template></el-table-column>
           </el-table>
        </div>
      </div>
      <template #footer>
        <div v-if="importStep === 1" class="flex justify-end gap-3"><el-button @click="closeImportModal" class="!rounded-xl font-bold">Hủy bỏ</el-button><el-button type="primary" @click="startAnalyze" :loading="store.isSubmitting" :disabled="!importForm.file || !importForm.pipelineId || !importForm.utmSource" class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8">Phân tích</el-button></div>
        <div v-else-if="importStep === 2" class="flex justify-between w-full"><el-button @click="importStep = 1" class="!rounded-xl font-bold">⬅️ Quay lại</el-button><el-button type="success" @click="submitConfirm" :loading="store.isSubmitting" class="!rounded-xl !bg-emerald-500 !border-none font-black px-10">CHỐT & NẠP</el-button></div>
      </template>
    </el-dialog>

    <el-dialog v-model="showOtpModal" :title="currentExportAction === 'WON' ? '🔐 Bảo mật cấp 2 (Kế toán)' : '🔐 Bảo mật cấp 2 (Quản lý)'" width="400px" class="!rounded-3xl" @closed="otpCode = ''">
      <div class="text-center py-4">
        <div class="w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4" :class="currentExportAction === 'WON' ? 'bg-emerald-50 text-emerald-500' : 'bg-rose-50 text-rose-500'">
          <el-icon class="text-3xl"><Message /></el-icon>
        </div>
        <p class="font-bold text-slate-800 mb-1">Kiểm tra Email của bạn!</p>
        <p class="text-sm text-slate-500 px-4 mb-6">Chúng tôi vừa gửi mã OTP 6 chữ số để tải file <b :class="currentExportAction === 'WON' ? 'text-emerald-600' : 'text-rose-600'">{{ currentExportAction === 'WON' ? 'Đối soát Doanh thu' : 'Phân tích Khách rớt' }}</b>.</p>
        
        <el-input v-model="otpCode" placeholder="Nhập mã 6 số..." maxlength="6" class="!w-48 !text-center text-2xl tracking-[0.5em] font-black input-otp-custom" :class="currentExportAction === 'WON' ? 'text-emerald-600' : 'text-rose-600'" clearable @keyup.enter="handleVerifyAndExport" />
      </div>
      <template #footer>
        <el-button @click="showOtpModal = false" class="!rounded-xl font-bold w-full mb-2">Hủy bỏ</el-button>
        <el-button :type="currentExportAction === 'WON' ? 'success' : 'danger'" @click="handleVerifyAndExport" :loading="isExporting" :disabled="otpCode.length !== 6" class="!rounded-xl !font-black w-full !ml-0 shadow-md">
          XÁC NHẬN & TẢI XUỐNG
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showAutoDistributeModal" title="🎲 Vét Ao & Chia Số Tự Động" width="450px" class="!rounded-3xl">
      <div class="text-center py-4">
        <div class="text-6xl mb-4">🎰</div>
        <h3 class="text-lg font-black text-slate-800 mb-2">
          Bạn chuẩn bị xả trạm Luồng <span class="text-indigo-600">{{ getPipelineName(filterParams.pipelineId) }}</span>
        </h3>
        <p class="text-sm text-slate-500 px-4 mb-4">Hệ thống sẽ vét toàn bộ khách hàng đang bơ vơ trong Ao chung của luồng này và tự động chia đều cho các Sale đang bật ON (nhưng chưa đầy sức chứa).</p>
      </div>
      <template #footer>
        <div class="flex justify-between">
          <el-button @click="showAutoDistributeModal = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button type="success" @click="handleAutoDistribute" :loading="isDistributing" class="!rounded-xl !bg-emerald-500 !border-none font-black px-8 shadow-md">
            BẮT ĐẦU CHIA SỐ
          </el-button>
        </div>
      </template>
    </el-dialog>

    <ManualDistributeModal ref="manualDistributeModalRef" @success="handleManualDistributeSuccess" />
    
    <CrmLeadDetailDrawer ref="leadDetailDrawerRef" />
  </div>
</template>

<script setup lang="ts">
import * as XLSX from 'xlsx';
import { ref, reactive, onMounted } from 'vue';
import { View, UploadFilled, Lock, Message } from '@element-plus/icons-vue';
import { useCrmLeadStore } from '../stores/crm-lead.store';
import { crmLeadService } from '../services/crm-lead.service';
import { useCrmSettingsStore } from '../stores/crm-settings.store';
import CrmLeadDetailDrawer from './components/CrmLeadDetailDrawer.vue';
import ManualDistributeModal from './components/ManualDistributeModal.vue'; // 🌟 Import Component mới
import { useAppStore } from '@/stores/app.store';
import dayjs from 'dayjs';
import { crmSettingService } from '../services/crm-settings.service';

const store = useCrmLeadStore();
const settingsStore = useCrmSettingsStore();
const appStore = useAppStore();
const leadDetailDrawerRef = ref(null);
const manualDistributeModalRef = ref<any>(null); // 🌟 Khai báo Ref cho Modal mới

const activeTab = ref('main');
const onlyPool = ref(false);
const showCreateModal = ref(false);
const showImportModal = ref(false);
const dateRange = ref([]);
const showAutoDistributeModal = ref(false);
const isDistributing = ref(false);

const filterParams = reactive({
  page: 1, size: 20, keyword: '', utmSource: '', stageId: null as number | null, pipelineId: null as number | null, unassignedOnly: false, fromDate: '', toDate: ''
});

const createForm = reactive({ studentId: null, rawName: '', rawPhone: '', pipelineId: null as number | null, rawDemand: null as number | null, utmSource: null as string | null });

const importStep = ref(1); 
const analyzeResult = ref<any>(null);
const conflictDecisions = ref<Record<number, string>>({});
const importForm = reactive({ file: null as File | null, pipelineId: null as number | null, utmSource: null as string | null });

const selectedLeads = ref<any[]>([]);
const showMovePipelineModal = ref(false);
const targetPipelineId = ref<number | null>(null);

const lostExportDateRange = ref<string[]>([]);
const wonExportDateRange = ref<string[]>([]);
const currentExportAction = ref<'LOST' | 'WON' | null>(null);

const isRequestingOtp = ref(false);
const isExporting = ref(false);
const showOtpModal = ref(false);
const otpCode = ref('');

const lostStats = ref<any[]>([]);
const isLoadingStats = ref(false);
const globalStages = ref<any[]>([]);

onMounted(async () => {
  await store.fetchPoolSummaries(); 
  await settingsStore.fetchPipelines(); 
  await settingsStore.fetchLeadSources(); 
  for (const p of settingsStore.pipelines) {
    try {
      const res: any = await crmSettingService.getStages(p.id!); 
      globalStages.value.push(...(res.result || res.data || []));
    } catch (error) {}
  }
  loadData();
});

const isWon = (stageId: number) => { const s = globalStages.value.find(x => x.id === stageId); return s ? s.isWonStage : false; };
const isLost = (stageId: number) => { const s = globalStages.value.find(x => x.id === stageId); return s ? s.isLostStage : false; };

const loadData = () => {
  filterParams.unassignedOnly = onlyPool.value;
  if (dateRange.value?.length === 2) {
    filterParams.fromDate = dateRange.value[0] + 'T00:00:00'; filterParams.toDate = dateRange.value[1] + 'T23:59:59';
  } else { filterParams.fromDate = ''; filterParams.toDate = ''; }
  store.fetchLeads({ ...filterParams, page: filterParams.page - 1 });
};

const handleSearch = () => { filterParams.page = 1; loadData(); };
const resetFilters = () => { filterParams.keyword = ''; filterParams.utmSource = ''; filterParams.pipelineId = null; filterParams.stageId = null; onlyPool.value = false; dateRange.value = []; handleSearch(); };
const filterByPool = (pid: number) => { filterParams.pipelineId = pid; onlyPool.value = true; handleSearch(); };
const handleSelectionChange = (val: any[]) => { selectedLeads.value = val; };

// 🌟 HÀM MỞ TRẠM ĐIỀU PHỐI (Manual Distribute)
const openManualDistributeModal = () => {
  if (!filterParams.pipelineId) {
    appStore.notifyError("Vui lòng chọn 1 Pipeline cụ thể trên bộ lọc trước khi Phát bài.");
    return;
  }
  const leadIds = selectedLeads.value.map((l: any) => l.id);
  manualDistributeModalRef.value?.open(leadIds, filterParams.pipelineId);
};

// 🌟 HÀM XỬ LÝ KHI CHIA TAY THÀNH CÔNG
const handleManualDistributeSuccess = () => {
  selectedLeads.value = []; // Bỏ tick chọn
  loadData();               // Refresh lại bảng
  store.fetchPoolSummaries(); // Cập nhật lại số đếm ở thanh Pool trên cùng
};

const confirmMovePipeline = async () => {
  if (!targetPipelineId.value || selectedLeads.value.length === 0) return;
  const success = await store.moveLeadsPipelineAction(targetPipelineId.value, selectedLeads.value.map(l => l.id));
  if (success) { showMovePipelineModal.value = false; selectedLeads.value = []; loadData(); }
};

const handleCreateLead = async () => {
  if (!createForm.rawName || !createForm.rawPhone || !createForm.pipelineId || !createForm.utmSource) return;
  const success = await store.createNewLead({ ...createForm });
  if (success) { showCreateModal.value = false; resetCreateForm(); loadData(); store.fetchPoolSummaries(); }
};
const resetCreateForm = () => { createForm.rawName = ''; createForm.rawPhone = ''; createForm.pipelineId = null; createForm.rawDemand = null; createForm.utmSource = null; };

const handleFileChange = (file: any) => { importForm.file = file.raw; };
const downloadTemplate = async () => {
  try {
    const response: any = await crmLeadService.downloadImportTemplate();
    
    // Tạo URL từ Blob response để tải file
    const url = window.URL.createObjectURL(new Blob([response]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', 'Template_Import_Lead.xlsx'); // Tên file tải về
    document.body.appendChild(link);
    link.click();
    
    // Dọn dẹp
    document.body.removeChild(link);
    window.URL.revokeObjectURL(url);
  } catch (error) {
    appStore.notifyError("Lỗi khi tải file Excel mẫu từ hệ thống!");
  }
};

const startAnalyze = async () => {
  // Validate cơ bản (trên UI đã có validate disabled nhưng chặn thêm ở logic)
  if (!importForm.file || !importForm.pipelineId || !importForm.utmSource) return;

  // Gọi Store action để phân tích file
  const result = await store.analyzeImportAction(importForm.file);
  
  if (result) {
    analyzeResult.value = result;
    
    // Khởi tạo quyết định mặc định (Ví dụ: 'skip' - Bỏ qua) cho các dòng bị trùng lặp
    conflictDecisions.value = {};
    if (result.conflictRows && result.conflictRows.length > 0) {
      result.conflictRows.forEach((row: any) => {
        conflictDecisions.value[row.rowIndex] = 'skip'; 
      });
    }
    
    // Chuyển sang Bước 2: Hiển thị bảng duyệt
    importStep.value = 2; 
  }
};

const submitConfirm = async () => {
  // Thêm type : any[] để sửa lỗi 7034 và 7005
  const leadsToCreate: any[] = [];
  const leadsToOverwrite: any[] = [];

  // 1. Đưa tất cả các dòng Hợp lệ (không trùng) vào mảng Tạo mới
  if (analyzeResult.value?.validRows) {
    leadsToCreate.push(...analyzeResult.value.validRows);
  }

  // 2. Xử lý các dòng Trùng lặp (conflictRows) dựa trên Quyết định của người dùng (conflictDecisions)
  if (analyzeResult.value?.conflictRows && analyzeResult.value.conflictRows.length > 0) {
    
    // Thêm type : any cho biến row để sửa lỗi 7006
    analyzeResult.value.conflictRows.forEach((row: any) => {
      const decision = conflictDecisions.value[row.rowIndex];

      if (decision === 'create') {
        // Cố tình tạo mới dù bị trùng
        leadsToCreate.push(row.excelData);
      } else if (decision === 'overwrite') {
        // Ghi đè lên ID cũ
        leadsToOverwrite.push({
          existingLeadId: row.existingId || row.existingLeadId || row.id, // Vẫn nhớ check lại tên biến ID nhé
          newData: row.excelData
        });
      }
      // Nếu decision === 'skip' (Bỏ qua), chúng ta không push vào mảng nào cả.
    });
  }

  // 3. Đóng gói Payload CHUẨN cho Backend Java
  const payload = {
    pipelineId: importForm.pipelineId,
    utmSource: importForm.utmSource,
    leadsToCreate: leadsToCreate.length > 0 ? leadsToCreate : null,
    leadsToOverwrite: leadsToOverwrite.length > 0 ? leadsToOverwrite : null,
  };

  // 4. Gửi Request
  const success = await store.confirmImportAction(payload);
  
  if (success) {
    closeImportModal(); // Đóng Modal
    loadData();         // Load lại bảng dữ liệu
    store.fetchPoolSummaries(); // Cập nhật lại số đếm ở trên thẻ Ao
  }
};
const closeImportModal = () => { showImportModal.value = false; setTimeout(() => { importStep.value = 1; analyzeResult.value = null; conflictDecisions.value = {}; importForm.file = null; importForm.pipelineId = null; importForm.utmSource = null; }, 300); };

const fetchLostStats = async () => {
  if (!lostExportDateRange.value || lostExportDateRange.value.length !== 2) { lostStats.value = []; return; }
  isLoadingStats.value = true;
  try {
    const startDate = lostExportDateRange.value[0] + 'T00:00:00';
    const endDate = lostExportDateRange.value[1] + 'T23:59:59';
    const res: any = await crmLeadService.getLostReasonStats({ startDate, endDate });
    lostStats.value = res.result || res.data || [];
  } catch (error) { appStore.notifyError("Lỗi khi tải thống kê rớt khách."); } 
  finally { isLoadingStats.value = false; }
};

const handleRequestOtp = async (actionType: 'LOST' | 'WON') => {
  const dates = actionType === 'LOST' ? lostExportDateRange.value : wonExportDateRange.value;
  if (!dates || dates.length !== 2) return;
  
  currentExportAction.value = actionType;
  isRequestingOtp.value = true;
  try {
    await crmLeadService.requestLostLeadsOtp(); 
    appStore.notifySuccess("Đã gửi mã OTP. Vui lòng kiểm tra màn hình log (DEV) hoặc Email.");
    otpCode.value = '';
    showOtpModal.value = true;
  } catch (error: any) {
    appStore.notifyError(error.response?.data?.message || "Lỗi khi yêu cầu mã OTP");
  } finally {
    isRequestingOtp.value = false;
  }
};

const handleVerifyAndExport = async () => {
  if (otpCode.value.length !== 6) return;

  isExporting.value = true;
  try {
    const isLost = currentExportAction.value === 'LOST';
    const dates = isLost ? lostExportDateRange.value : wonExportDateRange.value;
    const startDate = dates[0] + 'T00:00:00';
    const endDate = dates[1] + 'T23:59:59';

    const apiCall = isLost 
      ? crmLeadService.downloadLostLeads({ startDate, endDate, otp: otpCode.value })
      : crmLeadService.downloadWonLeads({ startDate, endDate, otp: otpCode.value });

    const res: any = await apiCall;
    const data = res.result || res.data;

    if (!data || data.length === 0) {
      appStore.notifyError(isLost ? "Không có khách rớt!" : "Không có khách chốt đơn trong ngày này!");
      showOtpModal.value = false;
      return;
    }

    let excelData = [];
    if (isLost) {
      excelData = data.map((lead: any, index: number) => ({
        "STT": index + 1,
        "Tên Khách Hàng": lead.studentName || 'Chưa rõ',
        "Số Điện Thoại": lead.phone || 'Chưa rõ',
        "Nguồn Khách": lead.utmSource || 'N/A',
        "Giá trị hụt (VNĐ)": lead.expectedRevenue || 0,
        "Ngày Báo Rớt": dayjs(lead.lostDate).format('DD/MM/YYYY HH:mm'),
        "Người Phụ Trách": lead.assigneeName || 'N/A',
        "Lý Do Thất Bại": lead.lostReason || 'Không ghi rõ lý do' 
      }));
    } else {
      excelData = data.map((lead: any, index: number) => ({
        "STT": index + 1,
        "Tên Khách Hàng": lead.studentName || 'Chưa rõ',
        "Số Điện Thoại": lead.phone || 'Chưa rõ',
        "Nguồn Khách": lead.utmSource || 'N/A',
        "Sale Phụ Trách (ID)": lead.saleId ? `Sale #${lead.saleId}` : 'N/A',
        "Doanh Thu Thực Tế (VNĐ)": lead.actualRevenue || 0,
        "Mã Giao Dịch (Kế toán check)": lead.transactionCode || 'Bỏ qua',
        "Ngày Chốt Đơn": lead.closingDate ? dayjs(lead.closingDate).format('DD/MM/YYYY HH:mm') : 'N/A',
      }));
    }

    const worksheet = XLSX.utils.json_to_sheet(excelData);
    worksheet['!cols'] = [{ wch: 5 }, { wch: 25 }, { wch: 15 }, { wch: 15 }, { wch: 20 }, { wch: 20 }, { wch: 20 }, { wch: 40 }];
    const workbook = XLSX.utils.book_new();
    
    const sheetName = isLost ? "Khach_Rot" : "Doanh_Thu_Chot";
    const fileNamePrefix = isLost ? "Phan_Tich_Khach_Rot" : "Doi_Soat_Doanh_Thu";

    XLSX.utils.book_append_sheet(workbook, worksheet, sheetName);
    const fileName = `${fileNamePrefix}_${dayjs(startDate).format('MM_YYYY')}_Den_${dayjs(endDate).format('MM_YYYY')}.xlsx`;
    
    XLSX.writeFile(workbook, fileName);
    appStore.notifySuccess("Xác minh thành công! Đang tải file Excel...");
    showOtpModal.value = false;

  } catch (error: any) {
    appStore.notifyError(error.response?.data?.message || "Sai mã OTP hoặc lỗi lấy dữ liệu.");
  } finally {
    isExporting.value = false;
  }
};

const openLeadDetail = (id: number) => { (leadDetailDrawerRef.value as any)?.open(id); };
const formatCurrency = (val: number) => { if (!val) return '0 đ'; return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val); };
const getPipelineName = (pid: number | null) => {
  if (!pid) return '';
  const p = settingsStore.pipelines.find(x => x.id === pid);
  return p ? p.name : '';
};
const handleAutoDistribute = async () => {
  if (!filterParams.pipelineId) return;
  isDistributing.value = true;
  
  try {
    const res: any = await crmLeadService.distributeAuto(filterParams.pipelineId);
    const msg = res.result || res.data || res;
    
    appStore.notifySuccess(typeof msg === 'string' ? msg : 'Đã chia số tự động thành công!');
    
    showAutoDistributeModal.value = false;
    selectedLeads.value = []; 
    
    loadData(); 
    store.fetchPoolSummaries(); 
    
  } catch (error: any) {
    appStore.notifyError(error.response?.data?.message || 'Lỗi khi chia số tự động');
  } finally {
    isDistributing.value = false;
  }
};

const handleSizeChange = (newSize: number) => {
  filterParams.size = newSize;
  filterParams.page = 1; // Bắt buộc: Reset về trang 1 khi đổi số lượng để tránh lỗi vượt quá số trang hiện có
  loadData();
};
</script>

<style scoped>
/* Giữ nguyên các style cũ của bác */
:deep(.custom-tabs .el-tabs__item) { font-weight: 800; color: #94a3b8; font-size: 16px; padding: 0 32px; height: 50px; }
:deep(.custom-tabs .el-tabs__item.is-active) { color: #1e293b; }
:deep(.custom-tabs .el-tabs__active-bar) { background-color: #4f46e5; height: 4px; border-radius: 4px; }
:deep(.custom-tabs .el-tabs__nav-wrap::after) { height: 1px; background-color: #f1f5f9; }
:deep(.input-otp-custom .el-input__inner) { text-align: center; letter-spacing: 0.5em; font-weight: 900; font-size: 1.5rem; }
.animate-fade-in { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
::-webkit-scrollbar { width: 6px; height: 6px; }
::-webkit-scrollbar-track { background: transparent; }
::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
::-webkit-scrollbar-thumb:hover { background: #94a3b8; }
:deep(.el-table .cell) { line-height: 1.4; }
</style>
<template>
  <div
    class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)]"
    v-loading="store.isLoading"
  >
    <div class="mb-8">
      <h1
        class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-3"
      >
        <span
          class="p-2.5 bg-indigo-600 text-white rounded-xl shadow-lg shadow-indigo-200"
        >
          <svg
            class="w-6 h-6"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z"
            ></path>
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
            ></path>
          </svg>
        </span>
        Cấu hình Hệ thống CRM
      </h1>
      <p class="text-slate-500 mt-2 font-medium ml-1">
        Định nghĩa luồng vận hành, các bước tư vấn và kịch bản chăm sóc khách
        hàng
      </p>
    </div>

    <div
      class="bg-white rounded-3xl border border-slate-200 shadow-sm overflow-hidden"
    >
      <el-tabs
        v-model="activeTab"
        class="crm-settings-tabs"
        @tab-change="handleTabChange"
      >
        <el-tab-pane name="pipelines">
          <template #label>
            <span class="px-4 py-2 flex items-center gap-2">
              <svg
                class="w-5 h-5"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zM14 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zM14 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z"
                ></path>
              </svg>
              Luồng Bán Hàng
            </span>
          </template>
          <div class="p-6">
            <div class="flex justify-between items-center mb-6">
              <p
                class="text-xs text-slate-400 font-bold uppercase tracking-widest"
              >
                Danh sách các phễu đang hoạt động
              </p>
              <el-button
                type="primary"
                @click="openModal('pipeline')"
                class="!rounded-xl !bg-indigo-600 !border-none font-bold shadow-md shadow-indigo-100 flex items-center gap-1"
              >
                <svg
                  class="w-4 h-4"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M12 4v16m8-8H4"
                  ></path>
                </svg>
                Thêm Pipeline
              </el-button>
            </div>

            <el-table
              :data="store.pipelines"
              class="border border-slate-100 rounded-2xl overflow-hidden"
            >
              <el-table-column prop="id" label="ID" width="80" align="center" />
              <el-table-column label="Tên Luồng Bán Hàng">
                <template #default="{ row }">
                  <span class="font-black text-slate-700">{{ row.name }}</span>
                </template>
              </el-table-column>
              <el-table-column label="Trạng thái" width="150" align="center">
                <template #default="{ row }">
                  <el-tag
                    :type="row.isActive !== false ? 'success' : 'info'"
                    effect="dark"
                    class="!rounded-lg !font-black !border-none px-3"
                  >
                    {{ row.isActive !== false ? "ĐANG BẬT" : "ĐÃ TẮT" }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="Thao tác" width="200" align="center">
                <template #default="{ row }">
                  <el-button
                    type="primary"
                    link
                    class="!font-black"
                    @click="openModal('pipeline', row)"
                    >SỬA</el-button
                  >
                  <el-button
                    type="danger"
                    link
                    class="!font-black ml-4"
                    @click="confirmDeletePipeline(row)"
                    >XÓA</el-button
                  >
                </template>
              </el-table-column>
              <el-table-column
                label="Tích hợp (Webhook)"
                min-width="150"
                align="center"
              >
                <template #default="{ row }">
                  <el-button
                    plain
                    size="small"
                    type="success"
                    class="!font-bold !rounded-lg"
                    @click="store.copyWebhookAction(row.id, row.webhookToken)"
                  >
                    Copy URL Hứng Data
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane name="stages">
          <template #label>
            <span class="px-4 py-2 flex items-center gap-2">
              <svg
                class="w-5 h-5"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M9 17v-2m3 2v-4m3 4v-6m2 10H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
                ></path>
              </svg>
              Bước Tư Vấn
            </span>
          </template>
          <div class="p-6">
            <div
              class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-8 bg-slate-50 p-5 rounded-2xl border border-slate-100"
            >
              <div class="flex items-center gap-4">
                <span
                  class="font-bold text-slate-500 uppercase text-xs tracking-wider"
                  >Đang xem Pipeline:</span
                >
                <el-select
                  v-model="selectedPipelineId"
                  @change="loadStages"
                  class="!w-64"
                >
                  <el-option
                    v-for="p in store.pipelines"
                    :key="p.id"
                    :label="p.name"
                    :value="p.id!"
                  />
                </el-select>
              </div>
              <el-button
                type="primary"
                @click="openModal('stage')"
                :disabled="!selectedPipelineId"
                class="!rounded-xl !bg-indigo-600 !border-none font-bold flex items-center gap-1"
              >
                <svg
                  class="w-4 h-4"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M12 4v16m8-8H4"
                  ></path>
                </svg>
                Thêm Bước
              </el-button>
            </div>

            <el-table
              :data="store.stages"
              class="border border-slate-100 rounded-2xl overflow-hidden"
            >
              <el-table-column label="Thứ tự" width="100" align="center">
                <template #default="{ row }">
                  <div
                    class="w-8 h-8 rounded-xl bg-slate-100 flex items-center justify-center font-black text-slate-500 mx-auto text-xs border border-slate-200"
                  >
                    {{ row.orderIndex }}
                  </div>
                </template>
              </el-table-column>

              <el-table-column label="Tên cột Kanban" min-width="200">
                <template #default="{ row }">
                  <div class="flex items-center gap-3">
                    <span
                      class="w-4 h-4 rounded-full shadow-sm border border-white"
                      :style="{ backgroundColor: row.color }"
                    ></span>
                    <span class="font-bold text-slate-800">{{ row.name }}</span>
                    <el-tag
                      v-if="row.isWonStage"
                      type="success"
                      size="small"
                      effect="plain"
                      class="!rounded-full !border-none !bg-emerald-50 !text-emerald-600 font-bold ml-2 text-[10px]"
                      >THÀNH CÔNG (WON)</el-tag
                    >
                    <el-tag
                      v-if="row.isLostStage"
                      type="danger"
                      size="small"
                      effect="plain"
                      class="!rounded-full !border-none !bg-rose-50 !text-rose-600 font-bold ml-2 text-[10px]"
                      >THẤT BẠI (LOST)</el-tag
                    >
                  </div>
                </template>
              </el-table-column>

              <el-table-column
                label="Xác suất chốt (%)"
                width="150"
                align="center"
              >
                <template #default="{ row }">
                  <span class="font-black text-amber-500"
                    >{{ row.probability || 0 }}%</span
                  >
                </template>
              </el-table-column>

              <el-table-column label="Thao tác" width="160" align="center">
                <template #default="{ row }">
                  <el-button
                    type="primary"
                    link
                    class="!font-black"
                    @click="openModal('stage', row)"
                    >SỬA</el-button
                  >
                  <el-button
                    type="danger"
                    link
                    class="!font-black ml-2"
                    @click="handleDeleteStage(row)"
                    >XÓA</el-button
                  >
                </template>
              </el-table-column>
              <template #empty
                ><el-empty description="Vui lòng chọn Pipeline để xem các bước"
              /></template>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane name="lostReasons">
          <template #label>
            <span class="px-4 py-2 flex items-center gap-2">
              <svg
                class="w-5 h-5"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636"
                ></path>
              </svg>
              Lý Do Thất Bại
            </span>
          </template>
          <div class="p-6">
            <div class="flex justify-end mb-6">
              <el-button
                type="primary"
                @click="openModal('lostReason')"
                class="!rounded-xl !bg-indigo-600 !border-none font-bold shadow-md shadow-indigo-100 flex items-center gap-1"
              >
                <svg
                  class="w-4 h-4"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M12 4v16m8-8H4"
                  ></path>
                </svg>
                Thêm Lý do
              </el-button>
            </div>
            <el-table
              :data="store.lostReasons"
              class="border border-slate-100 rounded-2xl overflow-hidden"
            >
              <el-table-column
                prop="id"
                label="Mã ID"
                width="100"
                align="center"
              >
                <template #default="{ row }"
                  ><span class="text-xs font-bold text-slate-400"
                    >#{{ row.id }}</span
                  ></template
                >
              </el-table-column>
              <el-table-column prop="name" label="Nội dung lý do">
                <template #default="{ row }"
                  ><span class="font-bold text-slate-700">{{
                    row.name
                  }}</span></template
                >
              </el-table-column>
              <el-table-column label="Trạng thái" width="150" align="center">
                <template #default="{ row }">
                  <el-tag
                    :type="row.isActive !== false ? 'success' : 'info'"
                    effect="light"
                    class="!rounded-lg !font-black !border-none px-3"
                  >
                    {{ row.isActive !== false ? "HIỂN THỊ" : "ĐÃ ẨN" }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="Thao tác" width="120" align="center">
                <template #default="{ row }">
                  <el-button
                    type="primary"
                    link
                    class="!font-black"
                    @click="openModal('lostReason', row)"
                    >SỬA</el-button
                  >
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane name="tags">
          <template #label>
            <span class="px-4 py-2 flex items-center gap-2">
              <svg
                class="w-5 h-5"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z"
                ></path>
              </svg>
              Nhãn (Tags)
            </span>
          </template>
          <div class="p-6">
            <div
              class="flex flex-col sm:flex-row sm:justify-between sm:items-center gap-4 mb-6"
            >
              <p class="text-sm text-slate-500 font-medium">
                Tạo danh mục Nhãn để Sale phân loại khách hàng.
              </p>

              <div class="flex flex-wrap gap-4 w-full sm:w-auto">
                <el-input
                  v-model="filterTag.keyword"
                  placeholder="Tìm kiếm tên, mã..."
                  clearable
                  class="!w-48"
                />
                <el-select
                  v-model="filterTag.status"
                  placeholder="Trạng thái"
                  clearable
                  class="!w-36"
                >
                  <el-option label="ĐANG BẬT" :value="true" />
                  <el-option label="ĐÃ TẮT" :value="false" />
                </el-select>

                <el-button
                  type="primary"
                  @click="openModal('tag')"
                  class="!rounded-xl !bg-indigo-600 !border-none font-bold shadow-md shadow-indigo-100 flex items-center gap-1"
                >
                  <svg
                    class="w-4 h-4"
                    fill="none"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                  >
                    <path
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      stroke-width="2"
                      d="M12 4v16m8-8H4"
                    ></path>
                  </svg>
                  Thêm Nhãn
                </el-button>
              </div>
            </div>

            <el-table
              :data="filteredTags"
              class="border border-slate-100 rounded-2xl overflow-hidden"
            >
              <el-table-column
                prop="code"
                label="Mã Code"
                width="150"
                align="center"
              >
                <template #default="{ row }"
                  ><span
                    class="text-xs font-mono font-black text-slate-400 bg-slate-100 px-2 py-1 rounded-md"
                    >{{ row.code }}</span
                  ></template
                >
              </el-table-column>

              <el-table-column label="Hiển thị thực tế (Giao diện)">
                <template #default="{ row }">
                  <span
                    class="inline-flex items-center gap-1.5 px-3 py-1 rounded-md font-black text-xs border"
                    :style="{
                      backgroundColor: row.color + '1A',
                      color: row.color,
                      borderColor: row.color + '33',
                    }"
                  >
                    <span
                      class="w-2 h-2 rounded-full"
                      :style="{ backgroundColor: row.color }"
                    ></span>
                    {{ row.name }}
                  </span>
                </template>
              </el-table-column>

              <el-table-column label="Trạng thái" width="150" align="center">
                <template #default="{ row }">
                  <el-switch
                    v-model="row.isActive"
                    inline-prompt
                    active-text="BẬT"
                    inactive-text="TẮT"
                    :before-change="() => handleConfirmToggleTag(row)"
                    @change="handleToggleTag(row)"
                    class="!scale-110"
                  />
                </template>
              </el-table-column>

              <el-table-column label="Thao tác" width="120" align="center">
                <template #default="{ row }">
                  <el-button
                    type="primary"
                    link
                    class="!font-black"
                    @click="openModal('tag', row)"
                    >SỬA</el-button
                  >
                </template>
              </el-table-column>
              <template #empty
                ><el-empty description="Không tìm thấy nhãn nào phù hợp"
              /></template>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane name="auditLogs">
          <template #label>
            <span class="px-4 py-2 flex items-center gap-2">
              <svg
                class="w-5 h-5"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z"
                ></path>
              </svg>
              Nhật ký Hệ thống
            </span>
          </template>
          <div class="p-6 bg-slate-50 min-h-[500px]">
            <CrmAuditLogList />
          </div>
        </el-tab-pane>
      </el-tabs>
      <!-- DÁN CỤC NÀY VÀO NGAY DƯỚI THẺ </el-tabs> </div> -->

    <el-dialog
      v-model="deleteConfirmVisible"
      title="⚠️ Xác nhận di tản dữ liệu"
      width="450px"
      class="!rounded-3xl"
      append-to-body
    >
      <div class="py-2">
        <div class="p-4 bg-rose-50 border border-rose-100 rounded-2xl mb-6">
          <p class="text-sm text-rose-600 font-bold leading-relaxed">
            Hệ thống phát hiện luồng <span class="underline font-black">{{ pipelineToDelete?.name }}</span> đang có dữ liệu. 
            Vui lòng chọn một Pipeline khác để tiếp nhận những khách hàng chưa chốt đơn.
          </p>
        </div>

        <el-form label-position="top">
          <el-form-item label="Chọn luồng nhận khách di tản" required>
            <el-select v-model="fallbackPipelineId" class="w-full" placeholder="Chọn Pipeline nhận nuôi...">
              <el-option v-for="p in availableFallbacks" :key="p.id" :label="p.name" :value="p.id" />
            </el-select>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="flex gap-3 justify-end">
          <el-button @click="deleteConfirmVisible = false" class="!rounded-xl font-bold">Hủy bỏ</el-button>
          <el-button type="danger" @click="handleFinalDelete" :loading="store.isSubmitting" :disabled="!fallbackPipelineId" class="!rounded-xl !bg-rose-600 !border-none font-bold px-8">
            Di tản & Xóa vĩnh viễn
          </el-button>
        </div>
      </template>
    </el-dialog>
    </div>

    <el-dialog
      v-model="modalStates.pipeline"
      :title="formTitle"
      width="400px"
      class="!rounded-3xl"
    >
      <el-form
        ref="pipelineFormRef"
        :model="pipelineForm"
        :rules="pipelineRules"
        label-position="top"
      >
        <el-form-item label="Tên Luồng Bán Hàng" prop="name">
          <el-input
            v-model="pipelineForm.name"
            placeholder="VD: Bán lẻ, Doanh nghiệp..."
            class="!font-bold"
          />
        </el-form-item>
        <div
          class="p-4 bg-slate-50 rounded-2xl border border-slate-100 flex justify-between items-center mt-6"
        >
          <span class="text-sm font-bold text-slate-700"
            >Trạng thái vận hành</span
          >
          <el-switch
            v-model="pipelineForm.isActive"
            active-color="#10b981"
            inactive-color="#cbd5e1"
          />
        </div>
      </el-form>
      <template #footer>
        <el-button
          @click="modalStates.pipeline = false"
          class="!rounded-xl font-bold"
          >Hủy</el-button
        >
        <el-button
          type="primary"
          @click="handleSavePipeline"
          :loading="store.isSubmitting"
          class="!rounded-xl !bg-indigo-600 !border-none font-bold"
          >Lưu Thay Đổi</el-button
        >
      </template>
    </el-dialog>

    <el-dialog
      v-model="modalStates.stage"
      :title="formTitle"
      width="500px"
      class="!rounded-3xl"
    >
      <el-form
        ref="stageFormRef"
        :model="stageForm"
        :rules="stageRules"
        label-position="top"
      >
        <el-form-item label="Tên cột Kanban" prop="name">
          <el-input
            v-model="stageForm.name"
            placeholder="VD: Mới, Đang tư vấn, Chốt..."
            class="!font-bold"
          />
        </el-form-item>

        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Thứ tự (Trái -> Phải)" prop="orderIndex">
            <el-input-number
              v-model="stageForm.orderIndex"
              :min="1"
              class="w-full"
            />
          </el-form-item>
          <el-form-item label="Xác suất chốt đơn (%)">
            <el-input-number
              v-model="stageForm.probability"
              :min="0"
              :max="100"
              class="w-full"
            />
          </el-form-item>
        </div>

        <el-form-item label="Màu sắc đại diện thẻ">
          <div class="flex items-center gap-3">
            <el-color-picker
              v-model="stageForm.color"
              :predefine="[
                '#6366f1',
                '#3b82f6',
                '#10b981',
                '#f59e0b',
                '#ef4444',
                '#8b5cf6',
              ]"
            />
            <span
              class="text-sm font-mono font-bold text-slate-500 uppercase"
              >{{ stageForm.color }}</span
            >
          </div>
        </el-form-item>

        <div class="mt-6 border-t border-slate-100 pt-4 space-y-3">
          <p
            class="text-xs font-black text-slate-400 uppercase tracking-widest mb-2"
          >
            Đặc tính cột
          </p>
          <el-checkbox
            v-model="stageForm.isWonStage"
            border
            class="w-full !rounded-xl !h-12 !flex !items-center !mr-0 hover:border-emerald-300 transition-colors"
            :class="{
              '!bg-emerald-50 !border-emerald-500': stageForm.isWonStage,
            }"
          >
            <span
              class="font-bold ml-1"
              :class="
                stageForm.isWonStage ? 'text-emerald-700' : 'text-slate-600'
              "
              >Cột khách CHỐT DEAL (WON)</span
            >
          </el-checkbox>
          <el-checkbox
            v-model="stageForm.isLostStage"
            border
            class="w-full !rounded-xl !h-12 !flex !items-center !mr-0 hover:border-rose-300 transition-colors"
            :class="{ '!bg-rose-50 !border-rose-500': stageForm.isLostStage }"
          >
            <span
              class="font-bold ml-1"
              :class="
                stageForm.isLostStage ? 'text-rose-700' : 'text-slate-600'
              "
              >Cột khách THẤT BẠI (LOST)</span
            >
          </el-checkbox>
        </div>
      </el-form>
      <template #footer>
        <el-button
          @click="modalStates.stage = false"
          class="!rounded-xl font-bold"
          >Hủy</el-button
        >
        <el-button
          type="primary"
          @click="handleSaveStage"
          :loading="store.isSubmitting"
          class="!rounded-xl !bg-indigo-600 !border-none font-bold"
          >Lưu Thông Số</el-button
        >
      </template>
    </el-dialog>

    <el-dialog
      v-model="modalStates.lostReason"
      :title="formTitle"
      width="400px"
      class="!rounded-3xl"
    >
      <el-form
        ref="lostReasonFormRef"
        :model="lostReasonForm"
        :rules="lostReasonRules"
        label-position="top"
      >
        <el-form-item label="Nội dung lý do thất bại" prop="name">
          <el-input
            v-model="lostReasonForm.name"
            placeholder="VD: Khách chê đắt..."
            class="!font-bold"
          />
        </el-form-item>
        <div
          class="p-4 bg-slate-50 rounded-2xl border border-slate-100 flex justify-between items-center mt-6"
        >
          <span class="text-sm font-bold text-slate-700"
            >Cho phép chọn lý do này</span
          >
          <el-switch
            v-model="lostReasonForm.isActive"
            active-color="#10b981"
            inactive-color="#cbd5e1"
          />
        </div>
      </el-form>
      <template #footer>
        <el-button
          @click="modalStates.lostReason = false"
          class="!rounded-xl font-bold"
          >Hủy</el-button
        >
        <el-button
          type="primary"
          @click="handleSaveLostReason"
          :loading="store.isSubmitting"
          class="!rounded-xl !bg-indigo-600 !border-none font-bold"
          >Lưu Lý Do</el-button
        >
      </template>
    </el-dialog>

    <el-dialog
      v-model="modalStates.tag"
      :title="formTitle"
      width="450px"
      class="!rounded-3xl"
    >
      <el-form
        ref="tagFormRef"
        :model="tagForm"
        :rules="tagRules"
        label-position="top"
      >
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Tên hiển thị" prop="name">
            <el-input
              v-model="tagForm.name"
              placeholder="VD: Khách VIP..."
              class="!font-bold"
            />
          </el-form-item>
          <el-form-item label="Mã Code" prop="code">
            <el-input
              v-model="tagForm.code"
              placeholder="VD: VIP"
              class="!font-mono uppercase"
              :disabled="isEditMode"
            />
          </el-form-item>
        </div>

        <el-form-item label="Màu sắc đại diện nhãn">
          <div
            class="flex items-center gap-4 bg-slate-50 p-4 rounded-2xl border border-slate-100 w-full"
          >
            <el-color-picker
              v-model="tagForm.color"
              :predefine="[
                '#ef4444',
                '#f97316',
                '#f59e0b',
                '#10b981',
                '#3b82f6',
                '#6366f1',
                '#8b5cf6',
                '#ec4899',
                '#64748b',
              ]"
            />
            <div class="ml-auto">
              <span class="text-xs font-bold text-slate-400 block mb-1"
                >Xem trước:</span
              >
              <span
                class="inline-flex items-center gap-1.5 px-3 py-1 rounded-md font-black text-xs border"
                :style="{
                  backgroundColor: tagForm.color + '1A',
                  color: tagForm.color,
                  borderColor: tagForm.color + '33',
                }"
              >
                <span
                  class="w-2 h-2 rounded-full"
                  :style="{ backgroundColor: tagForm.color }"
                ></span>
                {{ tagForm.name || "Tên Nhãn" }}
              </span>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button
          @click="modalStates.tag = false"
          class="!rounded-xl font-bold"
          >Hủy</el-button
        >
        <el-button
          type="primary"
          @click="handleSaveTag"
          :loading="store.isSubmitting"
          class="!rounded-xl !bg-indigo-600 !border-none font-bold px-8"
          >Lưu Nhãn</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from "vue";
import { useCrmSettingsStore } from "../stores/crm-settings.store";
import { ElMessage, ElMessageBox } from "element-plus";
import CrmAuditLogList from "./components/CrmAuditLogList.vue";

const store = useCrmSettingsStore();

// --- STATE QUẢN LÝ ---
const activeTab = ref("pipelines");
const selectedPipelineId = ref<number | null>(null);
const modalStates = reactive({
  pipeline: false,
  stage: false,
  lostReason: false,
  tag: false,
});
const isEditMode = ref(false);

// --- BỘ LỌC TAGS ---
const filterTag = reactive({
  keyword: "",
  status: null as boolean | null,
});

const filteredTags = computed(() => {
  return store.tags.filter((tag) => {
    // 1. Lọc theo từ khóa
    const keywordMatch =
      !filterTag.keyword ||
      tag.name.toLowerCase().includes(filterTag.keyword.toLowerCase()) ||
      tag.code.toLowerCase().includes(filterTag.keyword.toLowerCase());

    // 🌟 2. ĐÃ FIX TRIỆT ĐỂ: Chỉ lọc khi status đúng là kiểu Boolean (true/false)
    // Nếu bấm X (trả về '', null, hay undefined), typeof sẽ không phải boolean -> Trả về true (Hiển thị hết)
    const statusMatch =
      typeof filterTag.status !== "boolean" ||
      tag.isActive === filterTag.status;

    return keywordMatch && statusMatch;
  });
});

// --- VALIDATION RULES & REFS ---
const pipelineFormRef = ref();
const stageFormRef = ref();
const lostReasonFormRef = ref();
const tagFormRef = ref();

const pipelineRules = {
  name: [
    {
      required: true,
      message: "Vui lòng nhập tên Luồng bán hàng",
      trigger: "blur",
    },
  ],
};

const stageRules = {
  name: [{ required: true, message: "Vui lòng nhập tên cột", trigger: "blur" }],
  orderIndex: [
    {
      required: true,
      type: "number",
      min: 1,
      message: "Thứ tự phải lớn hơn 0",
      trigger: "blur",
    },
  ],
};

const lostReasonRules = {
  name: [
    {
      required: true,
      message: "Vui lòng nhập nội dung lý do",
      trigger: "blur",
    },
  ],
};

const tagRules = {
  name: [
    { required: true, message: "Vui lòng nhập tên nhãn", trigger: "blur" },
  ],
  code: [
    { required: true, message: "Vui lòng nhập mã Code", trigger: "blur" },
    {
      pattern: /^[a-zA-Z0-9_]+$/,
      message: "Mã Code không chứa khoảng trắng và ký tự đặc biệt",
      trigger: "blur",
    },
  ],
};

// --- DI TẢN LOGIC ---
const deleteConfirmVisible = ref(false);
const pipelineToDelete = ref<any>(null);
const fallbackPipelineId = ref<number | null>(null);
const availableFallbacks = computed(() =>
  store.pipelines.filter((p) => p.id !== pipelineToDelete.value?.id),
);
const formTitle = computed(() =>
  isEditMode.value ? "Chỉnh sửa thông tin" : "Thêm mới dữ liệu",
);

// --- FORMS CHUẨN ---
const pipelineForm = reactive({ id: 0, name: "", isActive: true });
const stageForm = reactive({
  id: 0,
  pipelineId: 0,
  name: "",
  color: "#6366f1",
  orderIndex: 1,
  probability: 10,
  isWonStage: false,
  isLostStage: false,
});
const lostReasonForm = reactive({ id: 0, name: "", isActive: true });
const tagForm = reactive({
  id: 0,
  code: "",
  name: "",
  color: "#ef4444",
  isActive: true,
});

watch(
  () => stageForm.isWonStage,
  (newVal) => {
    if (newVal) stageForm.isLostStage = false;
  },
);
watch(
  () => stageForm.isLostStage,
  (newVal) => {
    if (newVal) stageForm.isWonStage = false;
  },
);

onMounted(async () => {
  await store.fetchPipelines();
  if (store.pipelines.length > 0)
    selectedPipelineId.value = store.pipelines[0]!.id!;
});

const handleTabChange = (tabName: any) => {
  if (tabName === "stages" && selectedPipelineId.value) loadStages();
  if (tabName === "lostReasons" && store.lostReasons.length === 0)
    store.fetchLostReasons();
  if (tabName === "tags" && store.tags.length === 0) store.fetchAllTags();
};

const loadStages = () => {
  if (selectedPipelineId.value) store.fetchStages(selectedPipelineId.value);
};

// --- LOGIC XÓA ---
const confirmDeletePipeline = async (row: any) => {
  if (store.pipelines.length <= 1)
    return ElMessage.error("Hệ thống phải có ít nhất một luồng hoạt động.");
  pipelineToDelete.value = row;
  fallbackPipelineId.value = null;
  const leadCount = await store.countLeadsInPipelineAction(row.id);

  if (leadCount > 0) {
    deleteConfirmVisible.value = true;
  } else {
    ElMessageBox.confirm(`Xóa vĩnh viễn luồng "${row.name}"?`, "Xác nhận xóa", {
      type: "warning",
    })
      .then(async () => {
        if (await store.deletePipelineAction(row.id)) {
          if (selectedPipelineId.value === row.id)
            selectedPipelineId.value = store.pipelines[0]?.id || null;
        }
      })
      .catch(() => {});
  }
};

const handleFinalDelete = async () => {
  if (!pipelineToDelete.value || !fallbackPipelineId.value) return;
  if (
    await store.deletePipelineAction(
      pipelineToDelete.value.id,
      fallbackPipelineId.value,
    )
  ) {
    deleteConfirmVisible.value = false;
    if (selectedPipelineId.value === pipelineToDelete.value?.id)
      selectedPipelineId.value = store.pipelines[0]?.id || null;
  }
};

const handleDeleteStage = (row: any) => {
  ElMessageBox.confirm(`Xóa bước "${row.name}"?`, "Cảnh báo", { type: "error" })
    .then(() => {
      store.deleteStageAction(row.id, row.pipelineId);
    })
    .catch(() => {});
};

const openModal = (
  type: "pipeline" | "stage" | "lostReason" | "tag",
  data?: any,
) => {
  isEditMode.value = !!data;
  modalStates[type] = true;

  // Clear validation errors khi mở modal
  setTimeout(() => {
    if (type === "pipeline") pipelineFormRef.value?.clearValidate();
    if (type === "stage") stageFormRef.value?.clearValidate();
    if (type === "lostReason") lostReasonFormRef.value?.clearValidate();
    if (type === "tag") tagFormRef.value?.clearValidate();
  }, 10);

  if (type === "pipeline") {
    Object.assign(pipelineForm, {
      id: data?.id || 0,
      name: data?.name || "",
      isActive: data?.isActive !== false,
    });
  } else if (type === "stage") {
    Object.assign(stageForm, {
      id: data?.id || 0,
      pipelineId: data?.pipelineId || selectedPipelineId.value,
      name: data?.name || "",
      color: data?.color || "#6366f1",
      orderIndex: data?.orderIndex || store.stages.length + 1,
      probability: data?.probability || 10,
      isWonStage: data?.isWonStage || false,
      isLostStage: data?.isLostStage || false,
    });
  } else if (type === "lostReason") {
    Object.assign(lostReasonForm, {
      id: data?.id || 0,
      name: data?.name || "",
      isActive: data?.isActive !== false,
    });
  } else if (type === "tag") {
    Object.assign(tagForm, {
      id: data?.id || 0,
      code: data?.code || "",
      name: data?.name || "",
      color: data?.color || "#ef4444",
      isActive: data?.isActive !== false,
    });
  }
};

// --- HANDLERS LƯU DỮ LIỆU (CÓ VALIDATE) ---
const handleSavePipeline = async () => {
  await pipelineFormRef.value.validate(async (valid: boolean) => {
    if (
      valid &&
      (await store.savePipeline({
        ...pipelineForm,
        id: pipelineForm.id || undefined,
      }))
    )
      modalStates.pipeline = false;
  });
};

const handleSaveStage = async () => {
  await stageFormRef.value.validate(async (valid: boolean) => {
    if (
      valid &&
      (await store.saveStage({ ...stageForm, id: stageForm.id || undefined }))
    )
      modalStates.stage = false;
  });
};

const handleSaveLostReason = async () => {
  await lostReasonFormRef.value.validate(async (valid: boolean) => {
    if (
      valid &&
      (await store.saveLostReason({
        ...lostReasonForm,
        id: lostReasonForm.id || undefined,
      }))
    )
      modalStates.lostReason = false;
  });
};

const handleSaveTag = async () => {
  await tagFormRef.value.validate(async (valid: boolean) => {
    if (
      valid &&
      (await store.saveTagAction({ ...tagForm, id: tagForm.id || undefined }))
    )
      modalStates.tag = false;
  });
};

// --- HÀM XÁC NHẬN TRƯỚC KHI BẬT/TẮT ---
const handleConfirmToggleTag = (row: any): Promise<boolean> => {
  // Vì lúc này v-model chưa đổi, nên nếu row.isActive = true nghĩa là đang chuẩn bị TẮT
  const actionText = row.isActive ? 'TẮT' : 'BẬT';
  
  return new Promise((resolve, reject) => {
    ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${actionText} trạng thái của nhãn "${row.name}" không?`,
      'Xác nhận thao tác',
      {
        confirmButtonText: 'Đồng ý',
        cancelButtonText: 'Hủy',
        type: 'warning',
      }
    )
      .then(() => {
        resolve(true); // Nhấn "Đồng ý" -> Cho phép el-switch đổi trạng thái và trigger @change
      })
      .catch(() => {
        reject(new Error('Đã hủy')); // Nhấn "Hủy" -> Ngăn el-switch đổi trạng thái
      });
  });
};

// --- HÀM GỌI API SAU KHI ĐÃ XÁC NHẬN ---
const handleToggleTag = async (row: any) => {
  const isSuccess = await store.toggleTagStatusAction(row.id);
  
  if (!isSuccess) {
    // Nếu gọi API thất bại, rollback lại trạng thái giao diện
    row.isActive = !row.isActive;
    ElMessage.error('Có lỗi xảy ra, cập nhật trạng thái thất bại!');
  } else {
    // Nếu thành công (Tùy chọn hiển thị thông báo)
    ElMessage.success(`Đã ${row.isActive ? 'BẬT' : 'TẮT'} nhãn "${row.name}" thành công!`);
  }
};
</script>

<style scoped>
:deep(.crm-settings-tabs .el-tabs__item) {
  font-weight: 800;
  color: #94a3b8;
  font-size: 13px;
  height: 64px;
  line-height: 64px;
}
:deep(.crm-settings-tabs .el-tabs__item.is-active) {
  color: #4f46e5;
}
:deep(.crm-settings-tabs .el-tabs__active-bar) {
  background-color: #4f46e5;
  height: 3px;
  border-radius: 3px 3px 0 0;
}
:deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: #f1f5f9;
}
</style>

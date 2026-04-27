<template>
  <div
    class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)] flex flex-col gap-6 bg-slate-50/50"
  >
    <div
      class="flex flex-col sm:flex-row sm:justify-between sm:items-end gap-4"
    >
      <div>
        <h1
          class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-3"
        >
          <span
            class="p-2.5 bg-indigo-600 text-white rounded-xl shadow-lg shadow-indigo-200 flex items-center justify-center"
          >
            <el-icon :size="24"><Filter /></el-icon>
          </span>
          Phân khúc Khách hàng
        </h1>
        <p class="text-slate-500 font-medium mt-2 ml-1">
          Gom nhóm khách hàng tự động để chạy chiến dịch hoặc điều phối.
        </p>
      </div>
      <el-button
        type="primary"
        class="!rounded-xl !bg-slate-800 !border-none font-bold shadow-md shadow-slate-300 !h-11 px-6 flex items-center gap-2"
        @click="openModal(null)"
      >
        <el-icon><Plus /></el-icon> Tạo Phân Khúc Mới
      </el-button>
    </div>

    <div
      class="bg-white rounded-3xl border border-slate-100 shadow-sm p-4 flex-1"
    >
      <el-table
        :data="store.segments"
        v-loading="store.isLoading"
        class="w-full"
      >
        <el-table-column prop="name" label="Tên Phân Khúc" min-width="250">
          <template #default="scope">
            <p class="font-bold text-slate-800">{{ scope.row.name }}</p>
            <p class="text-xs text-slate-500 line-clamp-1 mt-1">
              {{ scope.row.description }}
            </p>
          </template>
        </el-table-column>

        <el-table-column label="Điều kiện lọc" min-width="150" align="center">
          <template #default="scope">
            <span
              class="inline-flex items-center gap-1.5 text-xs font-mono font-bold bg-indigo-50 text-indigo-600 px-3 py-1.5 rounded-lg border border-indigo-100"
            >
              <el-icon><Operation /></el-icon>
              {{ Object.keys(scope.row.filtersJson || {}).length }} điều kiện
            </span>
          </template>
        </el-table-column>

        <el-table-column label="Quy mô" width="140" align="center">
          <template #default="scope">
            <div class="flex flex-col items-center justify-center">
              <el-tag
                :type="scope.row.totalLeads > 0 ? 'success' : 'info'"
                effect="dark"
                class="!rounded-lg !font-black shadow-sm !border-none px-3"
              >
                <div class="flex items-center gap-1.5">
                  <el-icon><User /></el-icon>
                  {{
                    scope.row.totalLeads
                      ? new Intl.NumberFormat("vi-VN").format(
                          scope.row.totalLeads,
                        )
                      : 0
                  }}
                  khách
                </div>
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column
          prop="isActive"
          label="Trạng thái"
          width="120"
          align="center"
        >
          <template #default="scope">
            <el-switch
              v-model="scope.row.isActive"
              :before-change="() => handleConfirmToggleStatus(scope.row)"
              @change="toggleStatus(scope.row)"
              class="!scale-110"
            />
          </template>
        </el-table-column>

        <el-table-column
          fixed="right"
          label="Thao tác"
          width="220"
          align="right"
        >
          <template #default="scope">
            <div class="flex items-center justify-end gap-3">
              <el-dropdown
                trigger="click"
                @command="(cmd: string) => handleQuickAction(cmd, scope.row)"
              >
                <el-button
                  type="success"
                  size="small"
                  class="!rounded-lg font-bold shadow-sm shadow-emerald-100"
                >
                  Sử dụng <el-icon class="ml-1"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <!-- <el-dropdown-item
                      command="distribute"
                      :disabled="scope.row.totalLeads === 0"
                      class="font-bold text-slate-700 flex items-center gap-2"
                    >
                      <el-icon><Share /></el-icon> Chia số tệp này
                    </el-dropdown-item> -->
                    <el-dropdown-item
                      command="export"
                      :disabled="scope.row.totalLeads === 0"
                      class="font-bold text-slate-700 flex items-center gap-2"
                    >
                      <el-icon><Download /></el-icon> Xuất Excel
                    </el-dropdown-item>
                    <el-dropdown-item divided></el-dropdown-item>
                    <el-dropdown-item
                      command="campaign"
                      class="font-bold text-indigo-600 flex items-center gap-2"
                    >
                      <el-icon><Promotion /></el-icon> Chạy chiến dịch
                      Email/Zalo
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>

              <el-button
                circle
                plain
                type="primary"
                size="small"
                @click="openModal(scope.row)"
                title="Sửa"
              >
                <el-icon><EditPen /></el-icon>
              </el-button>
              <el-popconfirm
                title="Xóa phân khúc này?"
                @confirm="handleDelete(scope.row.id)"
                confirm-button-text="Xóa"
                cancel-button-text="Hủy"
              >
                <template #reference>
                  <el-button
                    circle
                    plain
                    type="danger"
                    size="small"
                    title="Xóa"
                  >
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </template>
              </el-popconfirm>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      v-model="isModalVisible"
      :title="editId ? 'Chỉnh sửa Phân Khúc' : 'Tạo Phân Khúc Mới'"
      width="900px"
      class="!rounded-3xl custom-dialog"
      top="5vh"
      destroy-on-close
    >
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div class="flex flex-col gap-4">
          <el-form
            :model="formData"
            :rules="rules"
            ref="formRef"
            label-position="top"
          >
            <el-form-item label="Tên Phân Khúc" prop="name">
              <el-input
                v-model="formData.name"
                placeholder="VD: Khách hàng Facebook bỏ quên"
                class="!rounded-xl"
              />
            </el-form-item>
            <el-form-item label="Mô tả">
              <el-input
                type="textarea"
                v-model="formData.description"
                placeholder="Ghi chú mục đích dùng bộ lọc..."
                rows="2"
                class="!rounded-xl"
              />
            </el-form-item>

            <div
              class="bg-slate-50 border border-slate-200 rounded-2xl p-4 mt-2"
            >
              <h3
                class="text-sm font-black text-slate-700 mb-3 flex justify-between items-center"
              >
                <span class="flex items-center gap-2"
                  ><el-icon><Filter /></el-icon> Bộ lọc điều kiện (AND)</span
                >
                <el-dropdown trigger="click" @command="addRule">
                  <el-button
                    type="primary"
                    plain
                    size="small"
                    class="!rounded-lg flex items-center gap-1"
                  >
                    <el-icon><Plus /></el-icon> Thêm điều kiện
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item
                        command="pipelineId"
                        :disabled="activeFilters.has('pipelineId')"
                        >Luồng Kanban</el-dropdown-item
                      >
                      <el-dropdown-item
                        command="stageIds"
                        :disabled="activeFilters.has('stageIds')"
                        >Giai đoạn</el-dropdown-item
                      >
                      <el-dropdown-item
                        command="tagIds"
                        :disabled="activeFilters.has('tagIds')"
                        >Nhãn (Tags)</el-dropdown-item
                      >
                      <el-dropdown-item
                        command="assignedTo"
                        :disabled="activeFilters.has('assignedTo')"
                        >Người phụ trách</el-dropdown-item
                      >
                      <el-dropdown-item
                        command="daysInactive"
                        :disabled="activeFilters.has('daysInactive')"
                        >Bỏ quên (Days Inactive)</el-dropdown-item
                      >
                      <el-dropdown-item divided></el-dropdown-item>
                      <el-dropdown-item
                        command="minExpectedRevenue"
                        :disabled="activeFilters.has('minExpectedRevenue')"
                        class="!text-emerald-600 font-bold flex items-center gap-2"
                      >
                        <el-icon><Money /></el-icon> Doanh thu dự kiến (Tối
                        thiểu)
                      </el-dropdown-item>
                      <el-dropdown-item
                        command="excludeTagIds"
                        :disabled="activeFilters.has('excludeTagIds')"
                        class="!text-rose-600 font-bold flex items-center gap-2"
                      >
                        <el-icon><CircleClose /></el-icon> Loại trừ Nhãn (Tag)
                      </el-dropdown-item>
                      <el-dropdown-item
                        command="excludeStageIds"
                        :disabled="activeFilters.has('excludeStageIds')"
                        class="!text-rose-600 font-bold flex items-center gap-2"
                      >
                        <el-icon><CircleClose /></el-icon> Loại trừ Cột (Stage)
                      </el-dropdown-item>
                      <el-dropdown-item
                        command="utmSource"
                        :disabled="activeFilters.has('utmSource')"
                        >Nguồn khách (Source)</el-dropdown-item
                      >
                      <el-dropdown-item
                        command="dateRange"
                        :disabled="activeFilters.has('dateRange')"
                        >Ngày tạo thẻ</el-dropdown-item
                      >
                      <el-dropdown-item
                        command="createdInLastDays"
                        :disabled="activeFilters.has('createdInLastDays')"
                        >Ngày tạo thẻ (Động)</el-dropdown-item
                      >
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </h3>

              <div
                v-if="activeFilters.size === 0"
                class="text-center text-xs text-slate-400 py-6 bg-white rounded-xl border border-dashed border-slate-200 italic"
              >
                Chưa có điều kiện nào. Tất cả khách hàng sẽ lọt vào lưới.
              </div>

              <div class="space-y-3">
                <div
                  v-if="activeFilters.has('utmSource')"
                  class="flex items-start gap-2 bg-white p-2.5 rounded-xl border border-slate-100 shadow-sm"
                >
                  <div class="flex-1">
                    <span
                      class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1"
                      >Nguồn khách hàng</span
                    >
                    <el-select
                      v-model="filters.utmSource"
                      placeholder="Chọn nguồn khách..."
                      class="w-full"
                      clearable
                      filterable
                    >
                      <el-option
                        v-for="src in masterData.sources"
                        :key="src.code"
                        :label="src.name"
                        :value="src.code"
                      />
                    </el-select>
                  </div>
                  <el-button
                    type="danger"
                    plain
                    text
                    circle
                    @click="removeRule('utmSource')"
                    ><el-icon><Close /></el-icon
                  ></el-button>
                </div>

                <div
                  v-if="activeFilters.has('dateRange')"
                  class="flex items-start gap-2 bg-white p-2.5 rounded-xl border border-slate-100 shadow-sm"
                >
                  <div class="flex-1">
                    <span
                      class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1"
                      >Thời gian tạo thẻ</span
                    >
                    <el-date-picker
                      v-model="filters.dateRange"
                      type="daterange"
                      range-separator="đến"
                      start-placeholder="Từ ngày"
                      end-placeholder="Đến ngày"
                      format="DD/MM/YYYY"
                      value-format="YYYY-MM-DD"
                      class="!w-full"
                    />
                  </div>
                  <el-button
                    type="danger"
                    plain
                    text
                    circle
                    @click="removeRule('dateRange')"
                    ><el-icon><Close /></el-icon
                  ></el-button>
                </div>

                <div
                  v-if="activeFilters.has('pipelineId')"
                  class="flex items-start gap-2 bg-white p-2.5 rounded-xl border border-slate-100 shadow-sm"
                >
                  <div class="flex-1">
                    <span
                      class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1"
                      >Luồng Kanban</span
                    >
                    <el-select
                      v-model="filters.pipelineId"
                      placeholder="Chọn luồng"
                      class="w-full"
                      clearable
                      filterable
                      @change="handlePipelineChange"
                    >
                      <el-option
                        v-for="p in masterData.pipelines"
                        :key="p.id"
                        :label="p.name"
                        :value="p.id"
                      />
                    </el-select>
                  </div>
                  <el-button
                    type="danger"
                    plain
                    text
                    circle
                    @click="removeRule('pipelineId')"
                    ><el-icon><Close /></el-icon
                  ></el-button>
                </div>

                <div
                  v-if="activeFilters.has('stageIds')"
                  class="flex items-start gap-2 bg-white p-2.5 rounded-xl border border-slate-100 shadow-sm"
                >
                  <div class="flex-1">
                    <span
                      class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1"
                    >
                      Giai đoạn Kanban
                      <span
                        v-if="!filters.pipelineId"
                        class="text-rose-400 normal-case font-medium"
                        >(Vui lòng chọn Luồng trước)</span
                      >
                    </span>
                    <el-select
                      v-model="filters.stageIds"
                      multiple
                      placeholder="Có ÍT NHẤT 1 trong các cột"
                      class="w-full"
                      clearable
                      :disabled="!filters.pipelineId"
                    >
                      <el-option
                        v-for="s in masterData.stages"
                        :key="s.id"
                        :label="s.name"
                        :value="s.id"
                      />
                    </el-select>
                  </div>
                  <el-button
                    type="danger"
                    plain
                    text
                    circle
                    @click="removeRule('stageIds')"
                    ><el-icon><Close /></el-icon
                  ></el-button>
                </div>

                <div
                  v-if="activeFilters.has('tagIds')"
                  class="flex items-start gap-2 bg-white p-2.5 rounded-xl border border-slate-100 shadow-sm"
                >
                  <div class="flex-1">
                    <span
                      class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1"
                      >Nhãn / Thẻ (Tags)</span
                    >
                    <el-select
                      v-model="filters.tagIds"
                      multiple
                      placeholder="Có ÍT NHẤT 1 trong các thẻ"
                      class="w-full"
                      clearable
                      filterable
                    >
                      <el-option
                        v-for="t in masterData.tags"
                        :key="t.id"
                        :label="t.name"
                        :value="t.id"
                      >
                        <span :style="{ color: t.color }" class="font-bold"
                          >●</span
                        >
                        {{ t.name }}
                      </el-option>
                    </el-select>
                  </div>
                  <el-button
                    type="danger"
                    plain
                    text
                    circle
                    @click="removeRule('tagIds')"
                    ><el-icon><Close /></el-icon
                  ></el-button>
                </div>

                <div
                  v-if="activeFilters.has('assignedTo')"
                  class="flex items-start gap-2 bg-white p-2.5 rounded-xl border border-slate-100 shadow-sm"
                >
                  <div class="flex-1">
                    <span
                      class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1"
                      >Người phụ trách</span
                    >
                    <el-select
                      v-model="filters.assignedTo"
                      placeholder="Chọn Sale"
                      class="w-full"
                      clearable
                      filterable
                    >
                      <el-option
                        label="-- Khách chưa chia (Trong Ao) --"
                        :value="null"
                      />
                      <el-option
                        v-for="staff in masterData.staffs"
                        :key="staff.userId"
                        :label="staff.fullName || `Nhân viên #${staff.userId}`"
                        :value="staff.userId"
                      />
                    </el-select>
                  </div>
                  <el-button
                    type="danger"
                    plain
                    text
                    circle
                    @click="removeRule('assignedTo')"
                    ><el-icon><Close /></el-icon
                  ></el-button>
                </div>

                <div
                  v-if="activeFilters.has('daysInactive')"
                  class="flex items-start gap-2 bg-white p-2.5 rounded-xl border border-slate-100 shadow-sm"
                >
                  <div class="flex-1">
                    <span
                      class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1"
                      >Số ngày bỏ quên</span
                    >
                    <div class="flex items-center gap-2">
                      <span class="text-sm font-medium">Lớn hơn</span>
                      <el-input-number
                        v-model="filters.daysInactive"
                        :min="1"
                        class="!w-24"
                      />
                      <span class="text-sm font-medium">ngày</span>
                    </div>
                  </div>
                  <el-button
                    type="danger"
                    plain
                    text
                    circle
                    @click="removeRule('daysInactive')"
                    ><el-icon><Close /></el-icon
                  ></el-button>
                </div>

                <div
                  v-if="activeFilters.has('createdInLastDays')"
                  class="flex items-start gap-2 bg-white p-2.5 rounded-xl border border-slate-100 shadow-sm"
                >
                  <div class="flex-1">
                    <span
                      class="text-[10px] font-bold text-slate-400 uppercase tracking-wide block mb-1"
                      >Thời gian tạo thẻ (Tương đối)</span
                    >
                    <div class="flex items-center gap-2">
                      <span class="text-sm font-medium">Trong</span>
                      <el-input-number
                        v-model="filters.createdInLastDays"
                        :min="1"
                        class="!w-24"
                      />
                      <span class="text-sm font-medium">ngày qua</span>
                    </div>
                  </div>
                  <el-button
                    type="danger"
                    plain
                    text
                    circle
                    @click="removeRule('createdInLastDays')"
                    ><el-icon><Close /></el-icon
                  ></el-button>
                </div>

                <div
                  v-if="activeFilters.has('excludeTagIds')"
                  class="flex items-start gap-2 bg-rose-50/50 p-2.5 rounded-xl border border-rose-200 shadow-sm"
                >
                  <div class="flex-1">
                    <span
                      class="text-[10px] font-black text-rose-600 uppercase tracking-wide block mb-1 flex items-center gap-1"
                      ><el-icon><CircleClose /></el-icon> Loại trừ Nhãn
                      (Tags)</span
                    >
                    <el-select
                      v-model="filters.excludeTagIds"
                      multiple
                      placeholder="Khách hàng KHÔNG CÓ bất kỳ thẻ nào dưới đây..."
                      class="w-full"
                      clearable
                      filterable
                    >
                      <el-option
                        v-for="t in masterData.tags"
                        :key="t.id"
                        :label="t.name"
                        :value="t.id"
                      >
                        <span :style="{ color: t.color }" class="font-bold"
                          >●</span
                        >
                        {{ t.name }}
                      </el-option>
                    </el-select>
                  </div>
                  <el-button
                    type="danger"
                    plain
                    text
                    circle
                    @click="removeRule('excludeTagIds')"
                    ><el-icon><Close /></el-icon
                  ></el-button>
                </div>

                <div
                  v-if="activeFilters.has('excludeStageIds')"
                  class="flex items-start gap-2 bg-rose-50/50 p-2.5 rounded-xl border border-rose-200 shadow-sm"
                >
                  <div class="flex-1">
                    <span
                      class="text-[10px] font-black text-rose-600 uppercase tracking-wide block mb-1 flex items-center gap-1"
                    >
                      <el-icon><CircleClose /></el-icon> Loại trừ Giai đoạn
                      <span
                        v-if="!filters.pipelineId"
                        class="text-rose-400 normal-case font-medium ml-1"
                        >(Cần chọn Luồng trước)</span
                      >
                    </span>
                    <el-select
                      v-model="filters.excludeStageIds"
                      multiple
                      placeholder="Khách hàng KHÔNG NẰM TRONG các cột này..."
                      class="w-full"
                      clearable
                      :disabled="!filters.pipelineId"
                    >
                      <el-option
                        v-for="s in masterData.stages"
                        :key="s.id"
                        :label="s.name"
                        :value="s.id"
                      />
                    </el-select>
                  </div>
                  <el-button
                    type="danger"
                    plain
                    text
                    circle
                    @click="removeRule('excludeStageIds')"
                    ><el-icon><Close /></el-icon
                  ></el-button>
                </div>

                <div
                  v-if="activeFilters.has('minExpectedRevenue')"
                  class="flex items-start gap-2 bg-emerald-50/50 p-2.5 rounded-xl border border-emerald-200 shadow-sm"
                >
                  <div class="flex-1">
                    <span
                      class="text-[10px] font-black text-emerald-600 uppercase tracking-wide block mb-1 flex items-center gap-1"
                      ><el-icon><Money /></el-icon> Doanh thu dự kiến</span
                    >
                    <div class="flex items-center gap-2">
                      <span class="text-sm font-medium">Lớn hơn hoặc bằng</span>
                      <el-input-number
                        v-model="filters.minExpectedRevenue"
                        :min="0"
                        :step="1000000"
                        class="!w-48"
                      />
                      <span class="text-sm font-medium">VNĐ</span>
                    </div>
                  </div>
                  <el-button
                    type="danger"
                    plain
                    text
                    circle
                    @click="removeRule('minExpectedRevenue')"
                    ><el-icon><Close /></el-icon
                  ></el-button>
                </div>
              </div>
            </div>
          </el-form>
        </div>

        <div
          class="bg-indigo-50/50 rounded-2xl border border-indigo-100 flex flex-col overflow-hidden"
        >
          <div
            class="p-4 border-b border-indigo-100 bg-white flex justify-between items-center"
          >
            <h3 class="font-black text-indigo-900 flex items-center gap-2">
              <el-icon :size="18"><View /></el-icon> Xem trước (Live Preview)
            </h3>
            <el-button
              type="success"
              size="small"
              @click="handlePreview"
              :loading="store.isPreviewing"
              class="!rounded-lg font-bold shadow-md shadow-emerald-200"
            >
              Lọc Thử Ngay
            </el-button>
          </div>

          <div
            class="p-4 flex-1 overflow-y-auto max-h-[450px] custom-scrollbar bg-slate-50/30"
          >
            <el-table
              v-if="store.previewLeads.length > 0"
              :data="store.previewLeads"
              size="small"
              class="!rounded-xl overflow-hidden shadow-sm border border-slate-200"
            >
              <el-table-column label="Khách hàng" min-width="140">
                <template #default="{ row }">
                  <p class="font-bold text-slate-800 text-xs truncate">
                    {{ row.name }}
                  </p>
                  <p class="text-[10px] text-slate-500 font-mono mt-0.5">
                    {{ row.phone }}
                  </p>
                </template>
              </el-table-column>

              <el-table-column
                v-if="activeFilters.has('utmSource')"
                prop="utmSource"
                label="Nguồn"
                width="90"
              >
                <template #default="{ row }">
                  <el-tag
                    size="small"
                    type="info"
                    class="!text-[9px] uppercase font-bold !border-slate-200 !bg-slate-100 !text-slate-600"
                  >
                    {{ row.utmSource || "N/A" }}
                  </el-tag>
                </template>
              </el-table-column>

              <el-table-column
                v-if="activeFilters.has('minExpectedRevenue')"
                label="Doanh thu"
                width="110"
                align="right"
              >
                <template #default="{ row }">
                  <span class="text-xs font-black text-emerald-600">{{
                    formatCurrency(row.expectedRevenue)
                  }}</span>
                </template>
              </el-table-column>

              <el-table-column
                v-if="activeFilters.has('assignedTo')"
                label="Phụ trách"
                width="90"
                align="center"
              >
                <template #default="{ row }">
                  <span
                    class="text-[10px] font-bold text-slate-600 bg-slate-200/60 px-2 py-1 rounded-md"
                  >
                    {{
                      row.assignedTo ? "Sale #" + row.assignedTo : "Trong Ao"
                    }}
                  </span>
                </template>
              </el-table-column>

              <el-table-column
                v-if="
                  activeFilters.has('dateRange') ||
                  activeFilters.has('createdInLastDays')
                "
                label="Ngày tạo thẻ"
                width="115"
                align="center"
              >
                <template #default="{ row }">
                  <span class="text-[10px] font-medium text-slate-500">{{
                    formatDateTime(row.createdAt)
                  }}</span>
                </template>
              </el-table-column>

              <el-table-column
                v-if="
                  activeFilters.has('stageIds') ||
                  activeFilters.has('excludeStageIds')
                "
                label="Cột ID"
                width="70"
                align="center"
              >
                <template #default="{ row }">
                  <span
                    class="text-[10px] font-bold text-indigo-600 bg-indigo-50 border border-indigo-100 px-2 py-0.5 rounded"
                    >#{{ row.stageId }}</span
                  >
                </template>
              </el-table-column>
            </el-table>

            <p
              v-if="store.previewLeads.length > 0"
              class="text-[11px] text-center text-slate-400 font-medium mt-4"
            >
              Hiển thị tối đa 20 khách hàng mẫu từ hệ thống.
            </p>

            <el-empty
              v-else-if="!store.isPreviewing"
              description="Bấm 'Lọc Thử Ngay' để xem kết quả"
              :image-size="80"
            />
          </div>
        </div>
      </div>

      <template #footer>
        <span class="flex justify-between items-center w-full">
          <el-switch
            v-model="formData.isActive"
            active-text="Kích hoạt phân khúc"
            class="font-medium"
          />
          <div class="flex gap-3">
            <el-button @click="isModalVisible = false" class="!rounded-xl !h-10"
              >Hủy bỏ</el-button
            >
            <el-button
              type="primary"
              @click="submitForm"
              :loading="store.isSaving"
              class="!rounded-xl !bg-slate-800 !border-none font-bold !h-10 px-6 shadow-md"
            >
              Lưu Phân Khúc
            </el-button>
          </div>
        </span>
      </template>
    </el-dialog>

    <ManualDistributeModal
      ref="manualDistributeModalRef"
      @success="handleManualDistributeSuccess"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from "vue";
import { useCrmSegmentStore } from "../stores/crm-segment.store";
import { crmMasterDataService } from "../services/crm-segment.service";
import type { FormInstance, FormRules } from "element-plus";
import dayjs from "dayjs";
import { ElMessageBox, ElMessage } from "element-plus"; // <-- THÊM DÒNG NÀY VÀO
import { useAppStore } from "@/stores/app.store";
import ManualDistributeModal from "./components/ManualDistributeModal.vue";

// --- IMPORT ICONS ---
import {
  Filter,
  Plus,
  Operation,
  User,
  ArrowDown,
  Share,
  Download,
  Promotion,
  EditPen,
  Delete,
  Money,
  CircleClose,
  Close,
  View,
} from "@element-plus/icons-vue";

const store = useCrmSegmentStore();
const appStore = useAppStore();
const isModalVisible = ref(false);
const editId = ref<number | null>(null);
const formRef = ref<FormInstance>();
const formData = ref({ name: "", description: "", isActive: true });
const manualDistributeModalRef = ref<any>(null);

const activeFilters = ref<Set<string>>(new Set());
const filters = reactive<Record<string, any>>({
  pipelineId: null,
  stageIds: [],
  tagIds: [],
  daysInactive: 7,
  assignedTo: undefined,
  utmSource: "",
  dateRange: [],
  createdInLastDays: 30,
  excludeTagIds: [],
  excludeStageIds: [],
  minExpectedRevenue: 0,
});

const masterData = reactive({
  pipelines: [] as any[],
  stages: [] as any[],
  tags: [] as any[],
  staffs: [] as any[],
  sources: [] as any[],
});

const rules = ref<FormRules>({
  name: [
    { required: true, message: "Vui lòng nhập tên phân khúc", trigger: "blur" },
  ],
});

const fetchMasterData = async () => {
  try {
    const [pipelinesRes, tagsRes, sourcesRes, staffsRes]: any =
      await Promise.all([
        crmMasterDataService.getPipelines(),
        crmMasterDataService.getTags(),
        crmMasterDataService.getLeadSources(),
        crmMasterDataService.getStaffs(),
      ]);

    masterData.pipelines = store.extractData(pipelinesRes, []);
    masterData.tags = store.extractData(tagsRes, []);
    masterData.sources = store.extractData(sourcesRes, []);
    masterData.staffs = store.extractData(staffsRes, []);
  } catch (error) {
    console.error("Lỗi tải Master Data Phân khúc:", error);
  }
};

onMounted(() => {
  store.fetchSegments();
  fetchMasterData();
});

const handlePipelineChange = async (newPipelineId: number | null) => {
  filters.stageIds = [];
  if (newPipelineId) {
    try {
      const res: any =
        await crmMasterDataService.getStagesByPipeline(newPipelineId);
      masterData.stages = store.extractData(res, []);
    } catch (e) {
      console.error(e);
    }
  } else {
    masterData.stages = [];
  }
};

const addRule = (command: string) => {
  activeFilters.value.add(command);
};

const removeRule = (command: string) => {
  activeFilters.value.delete(command);
  if (command === "stageIds" || command === "tagIds") filters[command] = [];
  else if (command === "daysInactive") filters[command] = 7;
  else if (command === "createdInLastDays") filters[command] = 30;
  else if (command === "dateRange") filters[command] = [];
  else if (command === "utmSource") filters[command] = "";
  else if (command === "excludeTagIds" || command === "excludeStageIds")
    filters[command] = [];
  else if (command === "minExpectedRevenue") filters[command] = 0;
  else filters[command] = null;
};

const buildFiltersJson = () => {
  const json: Record<string, any> = {};
  if (activeFilters.value.has("pipelineId"))
    json.pipelineId = filters.pipelineId;
  if (activeFilters.value.has("stageIds")) json.stageIds = filters.stageIds;
  if (activeFilters.value.has("tagIds")) json.tagIds = filters.tagIds;
  if (activeFilters.value.has("daysInactive"))
    json.daysInactive = filters.daysInactive;
  if (activeFilters.value.has("assignedTo"))
    json.assignedTo = filters.assignedTo;
  if (activeFilters.value.has("utmSource") && filters.utmSource)
    json.utmSource = filters.utmSource;
  if (activeFilters.value.has("dateRange") && filters.dateRange?.length === 2)
    json.dateRange = filters.dateRange;
  if (activeFilters.value.has("createdInLastDays"))
    json.createdInLastDays = filters.createdInLastDays;
  if (
    activeFilters.value.has("excludeTagIds") &&
    filters.excludeTagIds.length > 0
  )
    json.excludeTagIds = filters.excludeTagIds;
  if (
    activeFilters.value.has("excludeStageIds") &&
    filters.excludeStageIds.length > 0
  )
    json.excludeStageIds = filters.excludeStageIds;
  if (
    activeFilters.value.has("minExpectedRevenue") &&
    filters.minExpectedRevenue > 0
  )
    json.minExpectedRevenue = filters.minExpectedRevenue;
  return json;
};

const openModal = async (row: any = null) => {
  // 🌟 FIX UX: Clear validation lỗi cũ khi mở modal
  setTimeout(() => {
    formRef.value?.clearValidate();
  }, 10);

  store.previewLeads = [];
  activeFilters.value.clear();
  masterData.stages = [];

  if (row) {
    editId.value = row.id;
    formData.value = {
      name: row.name,
      description: row.description || "",
      isActive: row.isActive,
    };

    const json = row.filtersJson || {};
    if (json.pipelineId !== undefined) {
      activeFilters.value.add("pipelineId");
      filters.pipelineId = json.pipelineId;
      await handlePipelineChange(json.pipelineId);
    }
    if (json.stageIds) {
      activeFilters.value.add("stageIds");
      filters.stageIds = json.stageIds;
    }
    if (json.tagIds) {
      activeFilters.value.add("tagIds");
      filters.tagIds = json.tagIds;
    }
    if (json.daysInactive !== undefined) {
      activeFilters.value.add("daysInactive");
      filters.daysInactive = json.daysInactive;
    }
    if (json.assignedTo !== undefined) {
      activeFilters.value.add("assignedTo");
      filters.assignedTo = json.assignedTo;
    }
    if (json.utmSource) {
      activeFilters.value.add("utmSource");
      filters.utmSource = json.utmSource;
    }
    if (json.dateRange) {
      activeFilters.value.add("dateRange");
      filters.dateRange = json.dateRange;
    }
    if (json.createdInLastDays !== undefined) {
      activeFilters.value.add("createdInLastDays");
      filters.createdInLastDays = json.createdInLastDays;
    }
    if (json.excludeTagIds) {
      activeFilters.value.add("excludeTagIds");
      filters.excludeTagIds = json.excludeTagIds;
    }
    if (json.excludeStageIds) {
      activeFilters.value.add("excludeStageIds");
      filters.excludeStageIds = json.excludeStageIds;
    }
    if (json.minExpectedRevenue !== undefined) {
      activeFilters.value.add("minExpectedRevenue");
      filters.minExpectedRevenue = json.minExpectedRevenue;
    }
  } else {
    editId.value = null;
    formData.value = { name: "", description: "", isActive: true };
    filters.pipelineId = null;
    filters.stageIds = [];
    filters.tagIds = [];
    filters.daysInactive = 7;
    filters.assignedTo = null;
    filters.utmSource = "";
    filters.dateRange = [];
    filters.createdInLastDays = 30;
    filters.excludeTagIds = [];
    filters.excludeStageIds = [];
    filters.minExpectedRevenue = 0;
  }
  isModalVisible.value = true;
};

const handlePreview = () => {
  store.previewAction(buildFiltersJson());
};

const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      const payload = { ...formData.value, filtersJson: buildFiltersJson() };
      const success = await store.saveSegmentAction(editId.value, payload);
      if (success) {
        isModalVisible.value = false;
        store.fetchSegments();
      }
    }
  });
};

// --- HÀM XÁC NHẬN TRƯỚC KHI BẬT/TẮT ---
const handleConfirmToggleStatus = (row: any): Promise<boolean> => {
  const actionText = row.isActive ? 'TẮT' : 'BẬT';
  
  return new Promise((resolve, reject) => {
    ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${actionText} trạng thái của phân khúc "${row.name}" không?`,
      'Xác nhận thao tác',
      {
        confirmButtonText: 'Đồng ý',
        cancelButtonText: 'Hủy',
        type: 'warning',
      }
    )
      .then(() => resolve(true)) // Người dùng chọn "Đồng ý" -> Cho phép gạt switch
      .catch(() => reject(new Error('Đã hủy'))); // Người dùng chọn "Hủy" -> Ngăn switch gạt
  });
};

// --- HÀM XỬ LÝ LƯU (GIỮ NGUYÊN LOGIC GỐC CỦA BẠN) ---
const toggleStatus = async (row: any) => {
  // Vẫn gọi đúng action của bạn
  const success = await store.saveSegmentAction(row.id, { ...row });
  
  // (Tùy chọn UX) Thêm thông báo và rollback nếu lỗi
  if (!success) {
    row.isActive = !row.isActive; // Trả lại giao diện nếu API gọi thất bại
    ElMessage.error('Có lỗi xảy ra, cập nhật trạng thái thất bại!');
  } else {
    ElMessage.success(`Đã ${row.isActive ? 'BẬT' : 'TẮT'} phân khúc "${row.name}" thành công!`);
  }
};

const handleDelete = async (id: number) => {
  const success = await store.deleteSegmentAction(id);
  if (success) store.fetchSegments();
};

const formatDateTime = (dateString?: string) => {
  return dateString ? dayjs(dateString).format("DD/MM/YYYY HH:mm") : "";
};

const handleQuickAction = async (command: string, segment: any) => {
  if (segment.totalLeads === 0 && command !== "campaign") {
    appStore.notifyError(
      "Phân khúc này đang trống, không có dữ liệu để thao tác!",
    );
    return;
  }

  switch (command) {
    case "export":
      try {
        appStore.notifySuccess(
          `Đang trích xuất dữ liệu phân khúc: ${segment.name}...`,
        );
        const response: any = await crmMasterDataService.exportSegmentExcel(
          segment.id,
        );
        const url = window.URL.createObjectURL(new Blob([response]));
        const link = document.createElement("a");
        link.href = url;
        link.setAttribute(
          "download",
          `PhanKhuc_${segment.name.replace(/\s+/g, "_")}_${dayjs().format("DDMMYYYY")}.xlsx`,
        );
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        window.URL.revokeObjectURL(url);
      } catch (error) {
        appStore.notifyError("Lỗi khi xuất file Excel!");
      }
      break;
    case "distribute":
      // 🌟 THÊM ĐOẠN CHECK NÀY: Bắt buộc Phân khúc phải thuộc 1 Luồng cụ thể
      const filters = segment.filtersJson || {};
      if (!filters.pipelineId) {
        appStore.notifyError(
          "Để chia số, phân khúc này BẮT BUỘC phải có điều kiện lọc theo 'Luồng Kanban'!",
        );
        return;
      }

      try {
        const res: any = await crmMasterDataService.getLeadIdsBySegment(
          segment.id,
        );
        const leadIds = res.result || res.data || [];

        if (leadIds.length > 0) {
          // 🌟 SỬA DÒNG NÀY: Truyền filters.pipelineId vào thay vì null
          manualDistributeModalRef.value?.open(leadIds, filters.pipelineId);
        }
      } catch (error) {
        appStore.notifyError("Không thể lấy danh sách khách hàng để chia số.");
      }
      break;
    case "campaign":
      appStore.notifySuccess(
        `Đã chọn tệp "${segment.name}" cho chiến dịch mới.`,
      );
      break;
  }
};

const handleManualDistributeSuccess = () => {
  store.fetchSegments();
};

const formatCurrency = (val?: number) => {
  if (!val) return "0 đ";
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(val);
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
  width: 5px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}
.custom-scrollbar:hover::-webkit-scrollbar-thumb {
  background: #94a3b8;
}
</style>

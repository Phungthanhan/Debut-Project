<template>
  <div
    class="h-[calc(100vh-60px)] flex flex-col bg-slate-50/50 overflow-hidden relative"
  >
    <div
      class="h-16 bg-white border-b border-slate-200 px-6 flex items-center justify-between shrink-0 shadow-sm z-20"
    >
      <div class="flex items-center gap-4">
        <el-button
          circle
          plain
          @click="$router.push({ name: 'CrmCampaignManager' })"
          class="hover:bg-slate-100 !shadow-sm"
        >
          <el-icon><Back /></el-icon>
        </el-button>
        <el-input
          v-model="store.campaignInfo.name"
          class="!w-64 !text-lg font-bold border-none shadow-none focus:ring-0"
          placeholder="Tên chiến dịch..."
        />
        <el-tag
          :type="store.campaignInfo.isActive ? 'success' : 'info'"
          effect="dark"
          class="!font-black !rounded-md ml-2 border-none shadow-sm"
        >
          <span class="flex items-center gap-1.5">
            <el-icon v-if="store.campaignInfo.isActive"><VideoPlay /></el-icon>
            <el-icon v-else><VideoPause /></el-icon>
            {{ store.campaignInfo.isActive ? "ĐANG CHẠY" : "BẢN NHÁP" }}
          </span>
        </el-tag>
      </div>

      <div class="flex gap-3 items-center">
        <el-button
          @click="isCampaignSettingVisible = true"
          class="!rounded-xl font-bold !h-10"
          plain
        >
          <el-icon class="mr-1.5"><Setting /></el-icon> Cấu hình Kịch bản
        </el-button>
        <el-button
          @click="handleSaveDraft"
          :loading="store.isSaving"
          class="!rounded-xl font-bold !h-10"
          plain
          type="info"
        >
          <el-icon class="mr-1.5"><Files /></el-icon> Lưu Nháp
        </el-button>
        <el-button
          type="success"
          @click="handleSaveAndPublish"
          :loading="store.isSaving"
          class="!rounded-xl !bg-emerald-600 !border-none font-bold !h-10 px-6 shadow-md shadow-emerald-200"
        >
          <el-icon class="mr-1.5"><UploadFilled /></el-icon> LƯU & KÍCH HOẠT
        </el-button>
      </div>
    </div>

    <div class="flex-1 relative bg-slate-50/50">
      <VueFlow
        v-model="elements"
        :default-zoom="1"
        :min-zoom="0.2"
        :max-zoom="4"
        fit-view-on-init
      >
        <Background pattern-color="#cbd5e1" :gap="20" />
        <Controls position="top-left" />
        <MiniMap position="bottom-right" />

        <template #node-addNode="nodeProps">
          <Handle
            type="target"
            :position="Position.Top"
            class="opacity-0 pointer-events-none"
          />
          <el-dropdown
            trigger="click"
            @command="
              (cmd: string) =>
                handleAddNode(
                  nodeProps.data.rawNode,
                  cmd,
                  nodeProps.data.isFalse,
                )
            "
          >
            <div
              class="w-10 h-10 border-2 border-dashed border-slate-300 rounded-full bg-white/80 flex items-center justify-center hover:bg-indigo-50 hover:border-indigo-400 cursor-pointer text-slate-400 hover:text-indigo-600 transition-all shadow-sm backdrop-blur-sm"
            >
              <el-icon :size="18"><Plus /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item
                  command="ACTION_SEND_EMAIL"
                  class="font-bold text-slate-700 flex items-center gap-2"
                  ><el-icon class="text-blue-500"><Message /></el-icon> Gửi
                  Email</el-dropdown-item
                >
                <el-dropdown-item
                  command="ACTION_SEND_ZALO"
                  class="font-bold text-slate-700 flex items-center gap-2"
                  ><el-icon class="text-indigo-500"><ChatDotRound /></el-icon>
                  Gửi Zalo ZNS</el-dropdown-item
                >
                <el-dropdown-item
                  command="DELAY"
                  class="font-bold text-slate-700 flex items-center gap-2"
                  ><el-icon class="text-slate-500"><Timer /></el-icon> Trễ thời
                  gian</el-dropdown-item
                >
                <el-dropdown-item
                  command="CONDITION"
                  class="font-bold text-slate-700 flex items-center gap-2"
                  ><el-icon class="text-purple-500"><Switch /></el-icon> Rẽ
                  nhánh</el-dropdown-item
                >
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <Handle
            type="source"
            :position="Position.Bottom"
            class="opacity-0 pointer-events-none"
          />
        </template>

        <template #node-triggerNode="nodeProps">
          <div
            class="bg-amber-50 border-2 border-amber-200 p-3 rounded-xl shadow-md cursor-pointer hover:border-amber-400 hover:shadow-lg transition-all flex items-center gap-3 w-64"
            @click="handleEditNode(nodeProps.data.rawNode)"
          >
            <div
              class="w-10 h-10 rounded-xl bg-amber-100 text-amber-600 flex items-center justify-center shrink-0"
            >
              <el-icon :size="20"><Lightning /></el-icon>
            </div>
            <div class="flex flex-col">
              <span class="text-xs font-black text-amber-800 uppercase"
                >Bắt đầu Kịch bản</span
              >
              <span
                class="text-[11px] text-amber-600 mt-0.5 font-medium line-clamp-1"
                :title="
                  nodeProps.data.rawNode.configJson.segmentId ||
                  store.campaignInfo.triggerCondition ||
                  'Chưa chọn'
                "
              >
                Phân khúc ID:
                {{
                  nodeProps.data.rawNode.configJson.segmentId ||
                  store.campaignInfo.triggerCondition ||
                  "Chưa chọn"
                }}
              </span>
            </div>
          </div>
          <Handle
            type="source"
            :position="Position.Bottom"
            class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white"
          />
        </template>

        <template #node-emailNode="nodeProps">
          <Handle
            type="target"
            :position="Position.Top"
            class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white"
          />
          <div class="flex w-fit relative group">
            <div
              class="w-64 bg-white rounded-xl border-2 border-transparent shadow-md hover:border-blue-400 hover:shadow-lg transition-all cursor-pointer relative"
              @click="handleEditNode(nodeProps.data.rawNode)"
            >
              <div class="p-3 flex items-center gap-3">
                <div
                  class="w-10 h-10 rounded-xl bg-blue-100 text-blue-600 flex items-center justify-center shrink-0"
                >
                  <el-icon :size="20"><Message /></el-icon>
                </div>
                <div class="flex flex-col overflow-hidden w-full">
                  <span
                    class="text-xs font-bold text-slate-800 uppercase tracking-wide"
                    >Gửi Email</span
                  >
                  <div class="text-[11px] text-slate-500 mt-0.5 flex flex-col overflow-hidden w-full">
                    <span>Mẫu đã chọn:</span>
                    <b
                      class="text-blue-600 font-mono text-[10px] leading-tight truncate mt-0.5 block w-full"
                      :title="
                        getTemplateDisplayInfo(
                          nodeProps.data.rawNode.configJson.templateId,
                        )
                      "
                    >
                      {{
                        getTemplateDisplayInfo(
                          nodeProps.data.rawNode.configJson.templateId,
                        )
                      }}
                    </b>
                  </div>
                </div>
              </div>
            </div>
            <div
              class="absolute -top-3 -right-3 opacity-0 group-hover:opacity-100 transition-all z-[100] cursor-pointer bg-white w-7 h-7 rounded-full flex items-center justify-center border border-rose-200 shadow-md text-rose-500 hover:bg-rose-50 pointer-events-auto"
              @click.stop="
                handleDeleteNode(
                  nodeProps.data.parentNode,
                  nodeProps.data.isFalseBranch,
                  nodeProps.data.rawNode,
                )
              "
              title="Xóa Node"
            >
              <el-icon :size="14"><CloseBold /></el-icon>
            </div>
          </div>
          <Handle
            type="source"
            :position="Position.Bottom"
            class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white"
          />
        </template>

        <template #node-zaloNode="nodeProps">
          <Handle
            type="target"
            :position="Position.Top"
            class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white"
          />
          <div class="flex w-fit relative group">
            <div
              class="w-64 bg-white rounded-xl border-2 border-transparent shadow-md hover:border-indigo-400 hover:shadow-lg transition-all cursor-pointer relative"
              @click="handleEditNode(nodeProps.data.rawNode)"
            >
              <div class="p-3 flex items-center gap-3">
                <div
                  class="w-10 h-10 rounded-xl bg-indigo-100 text-indigo-600 flex items-center justify-center shrink-0"
                >
                  <el-icon :size="20"><ChatDotRound /></el-icon>
                </div>
                <div class="flex flex-col">
                  <span
                    class="text-xs font-bold text-slate-800 uppercase tracking-wide"
                    >Gửi Zalo ZNS</span
                  >
                  <span class="text-[11px] text-slate-500 line-clamp-1 mt-0.5"
                    >Template ID:
                    <b class="text-indigo-600 font-mono">{{
                      nodeProps.data.rawNode.configJson.templateId ||
                      "Chưa chọn"
                    }}</b></span
                  >
                </div>
              </div>
            </div>
            <div
              class="absolute -top-3 -right-3 opacity-0 group-hover:opacity-100 transition-all z-[100] cursor-pointer bg-white w-7 h-7 rounded-full flex items-center justify-center border border-rose-200 shadow-md text-rose-500 hover:bg-rose-50 pointer-events-auto"
              @click.stop="
                handleDeleteNode(
                  nodeProps.data.parentNode,
                  nodeProps.data.isFalseBranch,
                  nodeProps.data.rawNode,
                )
              "
            >
              <el-icon :size="14"><CloseBold /></el-icon>
            </div>
          </div>
          <Handle
            type="source"
            :position="Position.Bottom"
            class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white"
          />
        </template>

        <template #node-delayNode="nodeProps">
          <Handle
            type="target"
            :position="Position.Top"
            class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white"
          />
          <div class="flex w-fit relative group">
            <div
              class="bg-white border-2 border-transparent p-3 rounded-xl shadow-md cursor-pointer hover:border-slate-400 hover:shadow-lg transition-all flex items-center gap-3 w-64"
              @click="handleEditNode(nodeProps.data.rawNode)"
            >
              <div
                class="w-10 h-10 rounded-xl bg-slate-100 text-slate-600 flex items-center justify-center shrink-0"
              >
                <el-icon :size="20"><Timer /></el-icon>
              </div>
              <div class="flex flex-col">
                <span
                  class="text-xs font-bold text-slate-800 uppercase tracking-wide"
                  >Trễ thời gian</span
                >
                <span
                  class="text-[11px] text-slate-500 line-clamp-1 mt-0.5 flex items-center gap-1 font-medium"
                >
                  Đợi
                  <b class="text-slate-700"
                    >{{ nodeProps.data.rawNode.configJson.duration || 0 }}
                    {{
                      nodeProps.data.rawNode.configJson.unit === "HOURS"
                        ? "giờ"
                        : nodeProps.data.rawNode.configJson.unit === "MINUTES"
                          ? "phút"
                          : "ngày"
                    }}</b
                  >
                  <el-icon
                    v-if="nodeProps.data.rawNode.configJson.workingHoursOnly"
                    class="text-emerald-500"
                    title="Chỉ gửi trong giờ Hành chính"
                    ><Shield
                  /></el-icon>
                </span>
              </div>
            </div>
            <div
              class="absolute -top-3 -right-3 opacity-0 group-hover:opacity-100 transition-all z-[100] cursor-pointer bg-white w-7 h-7 rounded-full flex items-center justify-center border border-rose-200 shadow-md text-rose-500 hover:bg-rose-50 pointer-events-auto"
              @click.stop="
                handleDeleteNode(
                  nodeProps.data.parentNode,
                  nodeProps.data.isFalseBranch,
                  nodeProps.data.rawNode,
                )
              "
            >
              <el-icon :size="14"><CloseBold /></el-icon>
            </div>
          </div>
          <Handle
            type="source"
            :position="Position.Bottom"
            class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white"
          />
        </template>

        <template #node-conditionNode="nodeProps">
          <Handle
            type="target"
            :position="Position.Top"
            class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white"
          />
          <div class="flex w-fit relative group">
            <div
              class="bg-white border-2 border-transparent p-3 rounded-xl shadow-md cursor-pointer hover:border-purple-400 hover:shadow-lg transition-all flex items-center gap-3 w-64"
              @click="handleEditNode(nodeProps.data.rawNode)"
            >
              <div
                class="w-10 h-10 rounded-xl bg-purple-100 text-purple-600 flex items-center justify-center shrink-0"
              >
                <el-icon :size="20"><Switch /></el-icon>
              </div>
              <div class="flex flex-col">
                <span
                  class="text-xs font-bold text-slate-800 uppercase tracking-wide"
                  >Điều kiện rẽ nhánh</span
                >
                <span
                  class="text-[11px] text-slate-500 line-clamp-1 mt-0.5 font-medium"
                  >{{
                    nodeProps.data.rawNode.configJson.conditionType ||
                    "Chưa cấu hình tiêu chí"
                  }}</span
                >
              </div>
            </div>
            <div
              class="absolute -top-3 -right-3 opacity-0 group-hover:opacity-100 transition-all z-[100] cursor-pointer bg-white w-7 h-7 rounded-full flex items-center justify-center border border-rose-200 shadow-md text-rose-500 hover:bg-rose-50 pointer-events-auto"
              @click.stop="
                handleDeleteNode(
                  nodeProps.data.parentNode,
                  nodeProps.data.isFalseBranch,
                  nodeProps.data.rawNode,
                )
              "
            >
              <el-icon :size="14"><CloseBold /></el-icon>
            </div>
          </div>
          <Handle
            type="source"
            :position="Position.Bottom"
            class="!w-2 !h-2 !bg-indigo-400 !border-2 !border-white"
          />
        </template>
      </VueFlow>
    </div>

    <el-drawer
      v-model="isDrawerVisible"
      :title="`Cấu hình: ${drawerTitle}`"
      size="450px"
      class="!rounded-l-3xl"
    >
      <div v-if="selectedNode" class="flex flex-col gap-6">
        <div v-if="selectedNode.nodeType === 'ACTION_SEND_EMAIL'">
          <label
            class="font-bold text-slate-800 block mb-2 text-sm flex items-center gap-2"
            ><el-icon><Message /></el-icon> 1. Chọn Mẫu Email (Từ Brevo)</label
          >
          <div class="flex gap-2 mb-6">
            <el-select
              v-model="selectedNode.configJson.templateId"
              @change="handleTemplateSelect"
              class="flex-1"
              placeholder="Chọn mẫu Email..."
              filterable
            >
              <el-option
                v-for="tpl in store.masterData.emailTemplates"
                :key="tpl.id"
                :label="tpl.name"
                :value="tpl.id"
              />
            </el-select>
            <el-button
              plain
              type="info"
              :disabled="!selectedNode.configJson.templateId"
              class="!font-bold"
              ><el-icon class="mr-1"><View /></el-icon> Xem trước</el-button
            >
          </div>

          <div
            v-if="selectedNode.configJson.templateId"
            class="bg-slate-50 border border-slate-200 p-4 rounded-xl shadow-inner"
          >
            <div class="flex items-center gap-2 mb-1">
              <label class="font-bold text-slate-800 text-sm"
                >2. Ghép nối dữ liệu cá nhân hóa</label
              >
              <el-tooltip
                content="Hệ thống tự động phát hiện các biến cần thiết từ mẫu Brevo"
                placement="top"
                ><el-icon class="text-slate-400"><InfoFilled /></el-icon
              ></el-tooltip>
            </div>
            <p class="text-xs text-slate-500 mb-4">
              Vui lòng chọn trường dữ liệu CRM tương ứng với từng biến.
            </p>

            <div v-if="currentTemplateParams.length > 0">
              <div class="flex items-center gap-2 mb-2 px-1">
                <div
                  class="w-1/3 text-[10px] font-black text-slate-400 uppercase tracking-wider"
                >
                  Biến (Brevo)
                </div>
                <div
                  class="w-2/3 text-[10px] font-black text-slate-400 uppercase tracking-wider"
                >
                  Giá trị truyền vào
                </div>
              </div>

              <div
                v-for="param in currentTemplateParams"
                :key="param"
                class="flex items-start gap-2 mb-4"
              >
                <div
                  class="w-1/3 mt-1 bg-white border border-slate-200 px-3 py-1.5 rounded-lg text-xs font-mono text-indigo-600 truncate shadow-sm"
                  :title="param"
                >
                  {{ param }}
                </div>
                <div class="w-2/3 flex gap-2">
                  <el-input
                    v-model="selectedNode.configJson.paramMapping[param]"
                    type="textarea"
                    autosize
                    placeholder="VD: Nhập text hoặc chèn biến..."
                    class="flex-1"
                  />
                  <el-dropdown
                    trigger="click"
                    @command="(cmd: string) => insertVariable(param, cmd)"
                  >
                    <el-button
                      type="primary"
                      plain
                      size="small"
                      class="!px-2 h-8"
                      title="Chèn biến CRM"
                    >
                      <el-icon><Plus /></el-icon>
                    </el-button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <div
                          class="px-3 py-1 text-xs font-bold text-slate-400 bg-slate-50 uppercase tracking-wider"
                        >
                          Dữ liệu Khách hàng
                        </div>
                        <el-dropdown-item command="{{ lead.fullName }}"
                          >👤 Họ và Tên</el-dropdown-item
                        >
                        <el-dropdown-item command="{{ lead.phone }}"
                          >📞 Số điện thoại</el-dropdown-item
                        >
                        <el-dropdown-item command="{{ lead.expectedRevenue }}"
                          >💰 Doanh thu</el-dropdown-item
                        >
                        <div
                          class="px-3 py-1 mt-2 text-xs font-bold text-slate-400 bg-slate-50 uppercase tracking-wider"
                        >
                          Hệ thống
                        </div>
                        <el-dropdown-item command="{{ system.currentDate }}"
                          >📅 Ngày hiện tại</el-dropdown-item
                        >
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                </div>
              </div>
            </div>
            <div v-else class="text-center py-4 text-sm text-slate-400 italic">
              Mẫu Email này không yêu cầu biến cá nhân hóa nào.
            </div>
          </div>
        </div>

        <div v-if="selectedNode.nodeType === 'ACTION_SEND_ZALO'">
          <label
            class="font-bold text-slate-800 block mb-2 text-sm flex items-center gap-2"
            ><el-icon><ChatDotRound /></el-icon> Chọn Mẫu Zalo ZNS</label
          >
          <el-select
            v-model="selectedNode.configJson.templateId"
            class="w-full"
            placeholder="Chọn mẫu..."
            filterable
          >
            <el-option
              v-for="tpl in store.masterData.zaloTemplates"
              :key="tpl.id"
              :label="tpl.name"
              :value="tpl.id"
            />
          </el-select>
        </div>

        <div v-if="selectedNode.nodeType === 'DELAY'">
          <label
            class="font-bold text-slate-800 block mb-2 text-sm flex items-center gap-2"
            ><el-icon><Timer /></el-icon> Đợi trong bao lâu?</label
          >
          <div class="flex gap-2 mb-4">
            <el-input-number
              v-model="selectedNode.configJson.duration"
              :min="1"
              class="flex-1"
            />
            <el-select v-model="selectedNode.configJson.unit" class="w-32">
              <el-option label="Phút" value="MINUTES" />
              <el-option label="Giờ" value="HOURS" />
              <el-option label="Ngày" value="DAYS" />
            </el-select>
          </div>

          <div
            class="flex items-center justify-between bg-emerald-50/50 p-3 rounded-xl border border-emerald-100"
          >
            <div class="flex items-start gap-2">
              <el-icon class="text-emerald-600 mt-0.5"><Clock /></el-icon>
              <div>
                <span class="text-sm font-bold text-emerald-900 block mb-1"
                  >Khung giờ an toàn</span
                >
                <span class="text-[10px] text-emerald-600 leading-tight block"
                  >Chỉ gửi nội dung trong giờ hành chính.<br />Nếu quá giờ sẽ
                  dời sang <b>08:00 sáng hôm sau</b>.</span
                >
              </div>
            </div>
            <el-switch
              v-model="selectedNode.configJson.workingHoursOnly"
              style="--el-switch-on-color: #059669"
            />
          </div>
        </div>

        <div v-if="selectedNode.nodeType === 'CONDITION'">
          <label
            class="font-bold text-slate-800 block mb-2 text-sm flex items-center gap-2"
            ><el-icon><Switch /></el-icon> Tiêu chí Rẽ nhánh</label
          >
          <el-select
            v-model="selectedNode.configJson.conditionType"
            class="w-full mb-3"
            placeholder="Chọn tiêu chí kiểm tra..."
          >
            <el-option-group label="⚡ Tương tác (Hành vi)">
              <el-option label="Đã Mở Email trước đó" value="EMAIL_OPENED" />
              <el-option label="Đã Click Link Email" value="EMAIL_CLICKED" />
            </el-option-group>
            <el-option-group label="📊 Dữ liệu Khách hàng">
              <el-option label="Thuộc Phân khúc (Segment)" value="IN_SEGMENT" />
              <el-option label="Doanh thu dự kiến" value="EXPECTED_REVENUE" />
            </el-option-group>
          </el-select>

          <div
            v-if="selectedNode.configJson.conditionType === 'IN_SEGMENT'"
            class="bg-indigo-50/50 p-3 rounded-xl border border-indigo-100 mt-2"
          >
            <label class="text-xs font-bold text-indigo-900 block mb-2"
              >Chọn Phân khúc đối chiếu:</label
            >
            <el-select
              v-model="selectedNode.configJson.segmentId"
              class="w-full"
              placeholder="VD: Khách hàng VIP"
              filterable
            >
              <el-option
                v-for="seg in store.masterData.segments"
                :key="seg.id"
                :label="seg.name"
                :value="seg.id"
              />
            </el-select>
          </div>

          <div
            v-if="selectedNode.configJson.conditionType === 'EXPECTED_REVENUE'"
            class="bg-emerald-50/50 p-3 rounded-xl border border-emerald-100 mt-2"
          >
            <label class="text-xs font-bold text-emerald-900 block mb-2"
              >Điều kiện Doanh thu:</label
            >
            <div class="flex gap-2">
              <el-select
                v-model="selectedNode.configJson.operator"
                class="w-28"
                placeholder="Toán tử"
              >
                <el-option label=">= (Từ)" value="GTE" />
                <el-option label="< (Dưới)" value="LT" />
              </el-select>
              <el-input-number
                v-model="selectedNode.configJson.amount"
                :min="0"
                :step="1000000"
                class="flex-1 w-full"
                placeholder="VNĐ"
              />
            </div>
          </div>
        </div>
      </div>
      <template #footer
        ><el-button
          type="primary"
          class="w-full !rounded-xl !h-12 font-bold"
          @click="isDrawerVisible = false"
          >Xong</el-button
        ></template
      >
    </el-drawer>

    <el-drawer
      v-model="isCampaignSettingVisible"
      title="Cấu hình Kịch bản"
      size="450px"
      class="!rounded-l-3xl"
    >
      <template #header>
        <span class="text-lg font-black text-slate-800 flex items-center gap-2"
          ><el-icon><Setting /></el-icon> Cấu hình Kịch bản</span
        >
      </template>
      <div class="flex flex-col gap-6">
        <div>
          <label class="font-bold text-slate-800 block mb-1 text-sm"
            >Mô tả chiến dịch</label
          >
          <el-input
            type="textarea"
            v-model="store.campaignInfo.description"
            rows="3"
            placeholder="Ghi chú mục đích của chiến dịch này..."
            class="!rounded-xl"
          />
        </div>
        <div class="bg-indigo-50/50 p-4 rounded-xl border border-indigo-100">
          <label
            class="font-bold text-indigo-900 block mb-1 text-sm flex items-center gap-1.5"
            ><el-icon><VideoPlay /></el-icon> Phân khúc Bắt đầu (Trigger)</label
          >
          <p class="text-xs text-indigo-600 mb-3 font-medium">
            Khách hàng lọt vào phân khúc này sẽ tự động được chạy Kịch bản.
          </p>
          <el-select
            v-model="store.campaignInfo.triggerCondition"
            class="w-full"
            placeholder="Chọn Phân khúc để bắt đầu..."
            filterable
          >
            <el-option
              v-for="seg in store.masterData.segments"
              :key="seg.id"
              :label="seg.name"
              :value="String(seg.id)"
            />
          </el-select>
        </div>
        <div class="bg-rose-50/50 p-4 rounded-xl border border-rose-100">
          <label
            class="font-bold text-rose-900 block mb-1 text-sm flex items-center gap-1.5"
            ><el-icon><VideoPause /></el-icon> Điều kiện Dừng sớm (Exit
            Goal)</label
          >
          <p class="text-xs text-rose-600 mb-3 font-medium">
            Tự động <b>HỦY</b> kịch bản nếu khách lọt vào phân khúc này.
          </p>
          <el-select
            v-model="store.campaignInfo.exitSegmentId"
            class="w-full"
            placeholder="Chọn Phân khúc để dừng..."
            filterable
            clearable
          >
            <el-option
              v-for="seg in store.masterData.segments"
              :key="seg.id"
              :label="seg.name"
              :value="seg.id"
            />
          </el-select>
        </div>
      </div>
      <template #footer
        ><el-button
          type="primary"
          class="w-full !rounded-xl !h-12 font-bold"
          @click="isCampaignSettingVisible = false"
          >Đóng</el-button
        ></template
      >
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from "vue";
import { ElMessageBox, ElMessage } from "element-plus";
import { useRoute, useRouter } from "vue-router";
import {
  useCrmWorkflowStore,
  type TreeNode,
} from "../stores/crm-workflow.store";

// Import Vue Flow Core và Components
import {
  VueFlow,
  BaseEdge,
  EdgeLabelRenderer,
  Handle,
  Position,
} from "@vue-flow/core";
import { Background } from "@vue-flow/background";
import { Controls } from "@vue-flow/controls";
import { MiniMap } from "@vue-flow/minimap";
import "@vue-flow/core/dist/style.css";
import "@vue-flow/core/dist/theme-default.css";

// --- IMPORT ICONS TỪ ELEMENT PLUS ---
import {
  Back,
  VideoPlay,
  VideoPause,
  Setting,
  Files,
  UploadFilled,
  Plus,
  Message,
  ChatDotRound,
  Timer,
  Switch,
  Lightning,
  CloseBold,
  View,
  InfoFilled,
  Clock,
} from "@element-plus/icons-vue";

const route = useRoute();
const router = useRouter();
const store = useCrmWorkflowStore();
const elements = ref<any[]>([]);

// MAP TYPE SANG VUE FLOW
const getFlowNodeType = (type: string) => {
  if (type === "ACTION_SEND_EMAIL") return "emailNode";
  if (type === "ACTION_SEND_ZALO") return "zaloNode";
  if (type === "DELAY") return "delayNode";
  if (type === "CONDITION") return "conditionNode";
  if (type === "TRIGGER") return "triggerNode";
  return "defaultNode";
};


// Hàm dịch ID nội bộ sang Tên và ID Brevo để hiển thị cho đẹp
const getTemplateDisplayInfo = (internalId: number | string | undefined) => {
  if (!internalId) return "Chưa chọn";
  const tpl = store.masterData.emailTemplates.find(t => String(t.id) === String(internalId));
  if (tpl) {
    return `${tpl.name} (Mã Brevo: #${tpl.providerTemplateId})`;
  }
  return `ID Nội bộ: ${internalId}`;
};


// =====================================================================
// 🌟 ĐÃ FIX: THUẬT TOÁN TÍNH TỌA ĐỘ VÀ RẢI NODE CỦA VUE FLOW (KHÔNG TRÙNG ID NỮA)
// =====================================================================
const convertTreeToFlowElements = (
  rootNode: TreeNode | null | undefined,
  isActive: boolean,
) => {
  const newElements: any[] = [];
  const Y_STEP = 150;
  const X_STEP = 350;

  const traverse = (
    node: TreeNode | undefined | null,
    parentId: string | null = null,
    isFalseBranch: boolean = false,
    xPos: number = 250,
    yPos: number = 50,
    parentRawNode: TreeNode | null = null,
  ) => {
    if (!node) return;

    // 🌟 FIX LỖI TÀNG HÌNH NODE: Lấy ID chuẩn từ backend hoặc UI ID
    const nodeIdStr = node.id ? String(node.id) : node.uiId;
    const flowNodeId = `node_${nodeIdStr}`;
    let currentSourceId = parentId;

    // Xác định nhãn CÓ/KHÔNG cho nhánh vừa rẽ
    const edgeLabel = isFalseBranch
      ? "KHÔNG"
      : parentRawNode?.nodeType === "CONDITION"
        ? "CÓ"
        : "";

    // 1. Chèn Node Add ở giữa nếu có Cha
    if (parentId && parentRawNode) {
      const addNodeId = `add_mid_${parentId}_${flowNodeId}`;
      newElements.push({
        id: addNodeId,
        type: "addNode",
        position: { x: xPos + 108, y: yPos - Y_STEP / 2 },
        data: { rawNode: parentRawNode, isFalse: isFalseBranch },
      });

      // Đường từ Cha -> Nút Add (Đường này in nhãn CÓ/KHÔNG)
      newElements.push({
        id: `edge_${parentId}_${addNodeId}`,
        source: parentId,
        target: addNodeId,
        type: "custom",
        label: edgeLabel,
        animated: isActive,
        style: { stroke: isActive ? "#10b981" : "#cbd5e1", strokeWidth: 2 },
      });
      currentSourceId = addNodeId;
    }

    // 2. Node thực tế
    newElements.push({
      id: flowNodeId,
      type: getFlowNodeType(node.nodeType),
      position: { x: xPos, y: yPos },
      data: { rawNode: node, parentNode: parentRawNode, isFalseBranch },
    });

    // 3. Đường từ Nút Add (hoặc Cha gốc) -> Node thực tế
    if (currentSourceId) {
      newElements.push({
        id: `edge_${currentSourceId}_${flowNodeId}`,
        source: currentSourceId,
        target: flowNodeId,
        type: "smoothstep",
        animated: isActive,
        style: { stroke: isActive ? "#10b981" : "#cbd5e1", strokeWidth: 2 },
      });
    }

    const nextY = yPos + Y_STEP;

    // 4. Nhánh TRUE / NEXT
    if (node.next) {
      traverse(node.next, flowNodeId, false, xPos, nextY, node);
    } else {
      const addNodeId = `add_true_${flowNodeId}`;
      newElements.push({
        id: addNodeId,
        type: "addNode",
        position: { x: xPos + 108, y: nextY },
        data: { rawNode: node, isFalse: false },
      });
      newElements.push({
        id: `edge_${flowNodeId}_${addNodeId}`,
        source: flowNodeId,
        target: addNodeId,
        type: "custom",
        label: node.nodeType === "CONDITION" ? "CÓ" : "",
        style: { stroke: "#cbd5e1", strokeWidth: 2, strokeDasharray: "5 5" },
      });
    }

    // 5. Nhánh FALSE (chỉ dùng cho CONDITION)
    if (node.nodeType === "CONDITION") {
      const falseX = xPos + X_STEP;
      if (node.falseNext) {
        traverse(node.falseNext, flowNodeId, true, falseX, nextY, node);
      } else {
        const addNodeId = `add_false_${flowNodeId}`;
        newElements.push({
          id: addNodeId,
          type: "addNode",
          position: { x: falseX + 108, y: nextY },
          data: { rawNode: node, isFalse: true },
        });
        newElements.push({
          id: `edge_${flowNodeId}_${addNodeId}`,
          source: flowNodeId,
          target: addNodeId,
          type: "custom",
          label: "KHÔNG",
          style: { stroke: "#cbd5e1", strokeWidth: 2, strokeDasharray: "5 5" },
        });
      }
    }
  };

  traverse(rootNode);
  return newElements;
};

// =====================================================================

watch(
  () => store.rootNode,
  (newRoot: TreeNode | null | undefined) => {
    if (newRoot) {
      elements.value = convertTreeToFlowElements(
        newRoot,
        store.campaignInfo.isActive,
      );
    }
  },
  { deep: true },
);

const isDrawerVisible = ref(false);
const isCampaignSettingVisible = ref(false);
const selectedNode = ref<TreeNode | null>(null);

const currentTemplateParams = ref<string[]>([]);

const drawerTitle = computed(() => {
  if (!selectedNode.value) return "";
  const type = selectedNode.value.nodeType;
  if (type === "DELAY") return "Trễ thời gian";
  if (type === "CONDITION") return "Rẽ nhánh Hành vi";
  if (type === "ACTION_SEND_EMAIL") return "Gửi Email";
  return "Gửi Thông báo";
});

onMounted(() => {
  store.fetchMasterData();
  const id = String(route.params.id);
  store.fetchCampaignDetail(id);
});

const loadTemplateParams = (templateId?: number) => {
  if (!templateId) {
    currentTemplateParams.value = [];
    return;
  }
  const tpl = store.masterData.emailTemplates.find((t) => t.id === templateId);
  currentTemplateParams.value = tpl?.requiredVariables || [];

  if (!selectedNode.value) return;
  if (!selectedNode.value.configJson.paramMapping) {
    selectedNode.value.configJson.paramMapping = {};
  }
  currentTemplateParams.value.forEach((param) => {
    if (
      typeof selectedNode.value!.configJson.paramMapping[param] !== "string"
    ) {
      selectedNode.value!.configJson.paramMapping[param] = "";
    }
  });
};

const insertVariable = (param: string, variableTag: string) => {
  if (!selectedNode.value) return;
  const currentValue = selectedNode.value.configJson.paramMapping[param] || "";
  selectedNode.value.configJson.paramMapping[param] =
    currentValue + variableTag;
};

const handleTemplateSelect = (val: number) => {
  if (selectedNode.value) {
    selectedNode.value.configJson.paramMapping = {};
  }
  loadTemplateParams(val);
};

const handleAddNode = (
  parentNode: TreeNode,
  nodeType: string,
  isFalseBranch: boolean,
) => {
  const type = nodeType as TreeNode["nodeType"];
  const newNode = store.createEmptyNode(type);
  if (isFalseBranch) {
    newNode.falseNext = parentNode.falseNext;
    parentNode.falseNext = newNode;
  } else {
    newNode.next = parentNode.next;
    parentNode.next = newNode;
  }
  handleEditNode(newNode);
};

const handleEditNode = (node: TreeNode) => {
  if (node.nodeType === "TRIGGER") {
    isCampaignSettingVisible.value = true;
    return;
  }
  selectedNode.value = node;
  isDrawerVisible.value = true;

  if (node.nodeType === "ACTION_SEND_EMAIL" && node.configJson.templateId) {
    loadTemplateParams(node.configJson.templateId);
  }
};

// 🌟 ĐÃ FIX: CHẶN XÓA NHẦM NHÁNH DATA (VALIDATE AN TOÀN)
const handleDeleteNode = (
  parentNode: TreeNode | undefined,
  isFalseBranch: boolean | undefined,
  nodeToDelete: TreeNode,
) => {
  if (!parentNode) return;

  if (
    nodeToDelete &&
    nodeToDelete.nodeType === "CONDITION" &&
    nodeToDelete.falseNext
  ) {
    ElMessageBox.alert(
      "Không thể xóa Rẽ nhánh này vì nhánh KHÔNG (False) đang chứa các hành động. Hãy xóa các hành động ở nhánh KHÔNG trước!",
      "Cảnh báo an toàn",
      { type: "warning" },
    );
    return;
  }

  if (isFalseBranch && parentNode.falseNext) {
    parentNode.falseNext = parentNode.falseNext.next;
  } else if (!isFalseBranch && parentNode.next) {
    parentNode.next = parentNode.next.next;
  }
};

const handleSaveDraft = async () => {
  const id = String(route.params.id);

  // Gọi hàm lưu và hứng kết quả (result có thể là ID mới hoặc true/false)
  const result = await store.saveWorkflowAction(
    id === "new" ? "new" : parseInt(id),
    false,
  );

  if (result) {
    ElMessage.success("Đã lưu nháp Kịch bản thành công!");

    // 🌟 MA THUẬT Ở ĐÂY: Nếu là tạo mới, âm thầm đổi URL sang ID mới
    if (id === "new" && typeof result === "number") {
      router.replace({
        name: "CrmWorkflowBuilder",
        params: { id: result.toString() },
      });
    }
  }
};

// 🌟 ĐÃ FIX: VALIDATE CHẶN GỬI KHI THIẾU DATA
const validateTree = (node: TreeNode | null | undefined): boolean => {
  if (!node) return true;

  if (
    (node.nodeType === "ACTION_SEND_EMAIL" ||
      node.nodeType === "ACTION_SEND_ZALO") &&
    !node.configJson.templateId
  ) {
    return false;
  }
  if (node.nodeType === "CONDITION" && !node.configJson.conditionType) {
    return false;
  }

  let isValid = validateTree(node.next);
  if (node.nodeType === "CONDITION") {
    isValid = isValid && validateTree(node.falseNext);
  }
  return isValid;
};

const handleSaveAndPublish = async () => {
  if (!validateTree(store.rootNode)) {
    ElMessage.error(
      "Có bước Gửi Email/Zalo chưa chọn mẫu, hoặc Rẽ nhánh chưa cấu hình. Vui lòng kiểm tra lại!",
    );
    return;
  }

  ElMessageBox.confirm(
    "Khi kích hoạt, khách hàng thỏa mãn điều kiện sẽ bắt đầu nhận tin nhắn/email ngay lập tức. Bạn có chắc chắn sơ đồ đã hoàn chỉnh và an toàn không?",
    "⚠️ Chú ý Kích hoạt",
    {
      confirmButtonText: "Kích hoạt ngay",
      cancelButtonText: "Hủy bỏ",
      type: "warning",
      confirmButtonClass: "!bg-emerald-600 !border-none",
    },
  )
    .then(async () => {
      const id = String(route.params.id);
      await store.saveWorkflowAction(id === "new" ? "new" : parseInt(id), true);
      // 🌟 THÊM LOGIC REDIRECT SAU KHI LƯU THÀNH CÔNG
      ElMessage.success("Đã lưu và kích hoạt Kịch bản thành công!");
      router.push({ name: "CrmCampaignManager" }); // Chuyển về trang danh sách
    })
    .catch(() => {});
};
</script>

<style scoped>
/* Ẩn bớt viền của Element Plus Input */
:deep(.el-textarea__inner) {
  border-radius: 0.75rem;
}
:deep(.el-input-number .el-input__wrapper),
:deep(.el-select .el-input__wrapper) {
  border-radius: 0.75rem;
}
</style>

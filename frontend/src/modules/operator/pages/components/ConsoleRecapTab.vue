<template>
  <div class="h-full flex flex-col bg-slate-50/30">
    <div class="flex-1 overflow-y-auto p-4 md:p-6 custom-scrollbar">
      <div class="max-w-4xl mx-auto space-y-6 pb-6">
        <section
          class="bg-white p-6 rounded-2xl border border-slate-100 shadow-[0_4px_20px_-4px_rgba(0,0,0,0.05)] relative overflow-hidden"
        >
          <div
            class="absolute left-0 top-0 bottom-0 w-1.5 bg-gradient-to-b from-indigo-400 to-indigo-600"
          ></div>

          <div
            v-if="!(store.currentSchedule as any)?.is_custom_meeting_link"
            class="flex items-center gap-4 pl-2"
          >
            <div
              class="bg-emerald-100 p-4 rounded-2xl text-emerald-600 border border-emerald-200"
            >
              <el-icon :size="28"><VideoCameraFilled /></el-icon>
            </div>
            <div>
              <h3 class="font-extrabold text-slate-800 text-lg">
                Hệ thống đang ghi hình tự động
              </h3>
              <p class="text-sm text-slate-500 mt-1">
                Bạn đang sử dụng Link Meet của hệ thống. Bot sẽ tự động lưu
                video sau 24h.
                <span
                  class="text-emerald-600 font-bold bg-emerald-50 px-2 py-0.5 rounded-md"
                  >Bạn không cần làm gì cả.</span
                >
              </p>
            </div>
          </div>

          <div v-else class="pl-2">
            <div class="flex justify-between items-center mb-4">
              <h3
                class="font-extrabold text-slate-800 text-lg flex items-center gap-2"
              >
                <div
                  class="w-8 h-8 rounded-lg bg-indigo-100 text-indigo-600 flex items-center justify-center"
                >
                  <el-icon><VideoPlay /></el-icon>
                </div>
                1. Lưu trữ Video Record (Nội bộ)
              </h3>
              <el-tag
                v-if="!currentRecordingUrl"
                type="danger"
                effect="light"
                class="!border-none font-bold !rounded-md"
                >Chưa lưu</el-tag
              >
              <el-tag
                v-else
                type="success"
                effect="dark"
                class="!border-none font-bold !rounded-md shadow-sm"
                >Đã lưu hệ thống</el-tag
              >
            </div>

            <el-alert
              title="Bạn đã thay đổi Link Meet!"
              description="Hệ thống không thể tự động lấy video từ link cá nhân. Vui lòng dán thủ công link Drive/Youtube vào đây."
              type="warning"
              show-icon
              :closable="false"
              class="mb-4 !rounded-xl"
            />

            <div class="flex flex-col md:flex-row gap-3">
              <el-input
                v-model="inputRecordUrl"
                placeholder="Dán link Drive/Youtube record vào đây..."
                clearable
                size="large"
                class="custom-input flex-1 !rounded-xl"
              >
                <template #prefix
                  ><el-icon class="text-slate-400"><Link /></el-icon
                ></template>
              </el-input>

              <div class="flex gap-2">
                <el-button
                  v-if="inputRecordUrl"
                  tag="a"
                  :href="inputRecordUrl"
                  target="_blank"
                  plain
                  type="info"
                  class="!rounded-xl !h-10"
                >
                  <el-icon><VideoPlay /></el-icon>
                </el-button>

                <el-button
                  v-permission="'OPERATING_ACTION_EXECUTE'"
                  type="primary"
                  class="!rounded-xl !h-10 font-bold shadow-sm"
                  :loading="store.processing"
                  @click="saveRecord"
                >
                  Lưu Link
                </el-button>
              </div>
            </div>
          </div>
        </section>

        <section
          class="bg-white p-6 rounded-2xl border border-slate-100 shadow-[0_4px_20px_-4px_rgba(0,0,0,0.05)]"
        >
          <div
            class="flex flex-col md:flex-row justify-between items-start md:items-center mb-6 gap-4 border-b border-slate-100 pb-4"
          >
            <div>
              <h3
                class="font-extrabold text-slate-800 text-lg flex items-center gap-2"
              >
                <div
                  class="w-8 h-8 rounded-lg bg-blue-100 text-blue-600 flex items-center justify-center"
                >
                  <el-icon><Message /></el-icon>
                </div>
                2. Email Tổng kết buổi học
              </h3>
              <p class="text-sm text-slate-500 mt-1">
                Soạn nội dung bài học, nhận xét và BTVN để gửi cho học viên.
              </p>
            </div>
            <el-button
              v-permission="'OPERATING_ACTION_EXECUTE'"
              type="primary"
              plain
              class="!rounded-xl font-bold bg-blue-50"
              :loading="store.processing"
              @click="saveDraft"
            >
              <el-icon class="mr-2"><EditPen /></el-icon> LƯU NHÁP NỘI DUNG
            </el-button>
          </div>

          <el-form label-position="top" size="large">
            <el-form-item
              label="Tiêu đề Email"
              class="font-bold text-slate-700"
            >
              <el-input
                v-model="recapForm.title"
                placeholder="Vd: Tổng kết buổi học Java Core - Buổi 5"
                class="custom-input !rounded-xl"
              />
            </el-form-item>

            <el-form-item
              label="Nội dung Email"
              class="font-bold text-slate-700 mt-4"
            >
              <el-input
                v-model="recapForm.content_html"
                type="textarea"
                :rows="6"
                placeholder="Nhập nội dung tổng kết bài học, nhận xét học viên, bài tập về nhà..."
                class="custom-textarea !rounded-xl"
              />
            </el-form-item>

            <el-form-item
              label="Tài liệu đính kèm"
              class="font-bold text-slate-700 mt-4"
            >
              <div
                class="w-full bg-slate-50 p-4 rounded-xl border border-slate-200/60 flex flex-col"
              >
                <div class="space-y-3 custom-scrollbar">
                  <div
                    v-for="(file, index) in recapForm.attachments"
                    :key="index"
                    class="flex flex-col md:flex-row gap-3 items-start md:items-center bg-white p-3 rounded-xl border border-slate-200 shadow-sm shrink-0"
                  >
                    <el-input
                      v-model="file.name"
                      placeholder="Tên file (Vd: Slide bài 1)"
                      class="w-full md:w-1/3 custom-input"
                    >
                      <template #prefix
                        ><el-icon class="text-slate-400"><Document /></el-icon
                      ></template>
                    </el-input>

                    <div class="flex items-center gap-2 w-full md:w-2/3">
                      <el-input
                        v-model="file.url"
                        placeholder="Dán link Drive hoặc Tải file lên..."
                        class="flex-1 custom-input"
                      >
                        <template #prefix
                          ><el-icon class="text-slate-400"><Link /></el-icon
                        ></template>
                      </el-input>

                      <el-upload
                        action=""
                        :http-request="(opts) => handleUploadFile(opts, index)"
                        :show-file-list="false"
                        accept=".jpg,.jpeg,.png,.webp,.pdf"
                      >
                        <el-button
                          type="primary"
                          plain
                          class="!rounded-lg font-bold"
                          :loading="uploadingIndex === index"
                        >
                          <el-icon class="mr-1"><Upload /></el-icon> Tải lên
                        </el-button>
                      </el-upload>
                    </div>

                    <el-button
                      type="danger"
                      plain
                      class="!rounded-lg !p-3"
                      @click="removeAttachment(index)"
                    >
                      <el-icon><Minus /></el-icon>
                    </el-button>
                  </div>
                </div>

                <div
                  class="pt-3 mt-2 border-t border-slate-200/60 flex items-center"
                >
                  <el-button
                    type="primary"
                    link
                    class="font-bold hover:bg-blue-50 px-3 py-2 rounded-lg transition-colors"
                    @click="addAttachment"
                  >
                    <el-icon class="mr-1 text-lg"><Plus /></el-icon> Thêm tài
                    liệu khác
                  </el-button>
                  <span class="text-xs text-slate-400 ml-2 font-medium"
                    >* Tối đa 10MB/file.</span
                  >
                </div>
              </div>
            </el-form-item>
          </el-form>
        </section>
      </div>
    </div>

    <div
      class="shrink-0 bg-white/95 backdrop-blur-md border-t border-slate-200 px-4 py-4 md:px-8 shadow-[0_-8px_30px_-5px_rgba(0,0,0,0.08)] z-30"
    >
      <div
        class="max-w-4xl mx-auto flex flex-col md:flex-row justify-between items-end gap-6"
      >
        <div class="w-full md:w-3/5">
          <label
            class="text-sm font-extrabold text-slate-700 mb-2 block flex items-center gap-2"
          >
            <el-icon class="text-blue-500"><Message /></el-icon> CC Emails (Gửi
            kèm tới)
          </label>

          <el-select
            v-model="ccEmails"
            multiple
            filterable
            allow-create
            default-first-option
            size="large"
            placeholder="Nhập email, hoặc Paste danh sách từ Excel..."
            class="w-full custom-select !rounded-xl shadow-sm"
            @paste="handlePaste"
          >
            <el-option-group
              label="Đã dùng gần đây"
              v-if="historyEmails.length > 0"
            >
              <el-option
                v-for="email in historyEmails"
                :key="email"
                :label="email"
                :value="email"
              />
            </el-option-group>
          </el-select>
          <p class="text-xs text-slate-500 mt-2 font-medium">
            <span class="text-xl mr-1">💡</span> Mẹo: Có thể copy nguyên 1 cột
            Email từ Excel và Ctrl+V vào đây.
          </p>
        </div>

        <div class="w-full md:w-2/5 flex flex-col items-end">
          <div
            v-if="store.currentRecap?.status === 'SENT'"
            class="bg-emerald-50 border border-emerald-200 px-4 py-2 rounded-xl mb-3 w-full text-center shadow-sm"
          >
            <p
              class="text-emerald-600 font-extrabold text-sm flex justify-center items-center gap-1.5"
            >
              <el-icon class="text-lg"><CircleCheckFilled /></el-icon> Đã gửi
              lúc {{ formatDate(store.currentRecap.last_updated_at) }}
            </p>
          </div>

          <el-button
            v-permission="'OPERATING_ACTION_EXECUTE'"
            type="success"
            size="large"
            class="w-full !rounded-xl !h-14 font-extrabold tracking-wide text-base shadow-[0_8px_20px_-6px_rgba(16,185,129,0.4)] hover:shadow-[0_12px_24px_-6px_rgba(16,185,129,0.5)] transition-all hover:-translate-y-0.5"
            :disabled="store.currentRecap?.status === 'SENT'"
            :loading="store.processing"
            @click="handlePublish"
          >
            <el-icon class="mr-2 text-xl"><Promotion /></el-icon> GỬI EMAIL &
            KẾT THÚC
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from "vue";
import { useOperatingStore } from "../../stores/operating.store";
import { ElMessageBox, ElMessage } from "element-plus";
import {
  Promotion,
  Check,
  Link,
  EditPen,
  VideoCameraFilled,
  VideoPlay,
  Plus,
  Minus,
  Document,
  Upload,
  Message,
  CircleCheckFilled,
} from "@element-plus/icons-vue";
import type {
  ScheduleType,
  SaveRecapRequest,
  RecapAttachment,
} from "../../services/operating.service";
import dayjs from "dayjs";
import request from "@/shared/services/request";

const props = defineProps<{
  scheduleId: number;
  type: ScheduleType;
}>();

const store = useOperatingStore();

// Form Data
const inputRecordUrl = ref("");
const recapForm = ref<SaveRecapRequest>({
  title: "",
  content_html: "",
  attachments: [],
});
const ccEmails = ref<string[]>([]);
const historyEmails = ref<string[]>([]);

// Computed
const currentRecordingUrl = computed(
  () => store.currentSchedule?.recording_url,
);
const uploadingIndex = ref<number | null>(null);

// Upload
const handleUploadFile = async (options: any, index: number) => {
  const file = options.file;
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error("File quá lớn, vui lòng chọn file dưới 10MB!");
    return;
  }
  const formData = new FormData();
  formData.append("file", file);
  formData.append("folder", "goalin_recap");

  uploadingIndex.value = index;
  try {
    const res: any = await request.post("/files/upload", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });

    let fileUrl = "";
    if (res.result && res.result.startsWith("http")) fileUrl = res.result;
    else if (res.message && res.message.startsWith("http"))
      fileUrl = res.message;
    else if (res.data?.result && res.data.result.startsWith("http"))
      fileUrl = res.data.result;
    else if (res.data?.message && res.data.message.startsWith("http"))
      fileUrl = res.data.message;

    if (fileUrl) {
      const targetAttachment = recapForm.value.attachments[index];
      if (targetAttachment) {
        targetAttachment.url = fileUrl;
        if (!targetAttachment.name) targetAttachment.name = file.name;
      }
      ElMessage.success("Tải file lên thành công!");
    } else {
      ElMessage.warning("Không lấy được link từ server. Vui lòng thử lại!");
    }
  } catch (error: any) {
    ElMessage.error(
      error.response?.data?.message ||
        "Có lỗi xảy ra khi tải file lên hệ thống.",
    );
  } finally {
    uploadingIndex.value = null;
  }
};

// INIT
onMounted(async () => {
  await store.fetchRecap(props.scheduleId, props.type);
  if (store.currentRecap) {
    recapForm.value.title = store.currentRecap.title || "";
    recapForm.value.content_html = store.currentRecap.content_html || "";
    if (
      store.currentRecap.attachments &&
      store.currentRecap.attachments.length > 0
    ) {
      recapForm.value.attachments = JSON.parse(
        JSON.stringify(store.currentRecap.attachments),
      );
    } else {
      recapForm.value.attachments = [{ name: "", url: "" }];
    }
  } else {
    recapForm.value.attachments = [{ name: "", url: "" }];
  }

  const history = localStorage.getItem("cc_email_history");
  if (history) historyEmails.value = JSON.parse(history);
});

const addAttachment = () =>
  recapForm.value.attachments.push({ name: "", url: "" });
const removeAttachment = (index: number) =>
  recapForm.value.attachments.splice(index, 1);
const getCleanAttachments = () =>
  recapForm.value.attachments.filter(
    (item) => item.url && item.url.trim() !== "",
  );

watch(
  () => store.currentSchedule,
  (newSchedule) => {
    if (newSchedule?.recording_url && !inputRecordUrl.value)
      inputRecordUrl.value = newSchedule.recording_url;
  },
  { immediate: true, deep: true },
);

const handlePaste = (event: ClipboardEvent) => {
  const clipboardData = event.clipboardData;
  if (!clipboardData) return;
  const pastedText = clipboardData.getData("text");
  if (!pastedText) return;
  event.preventDefault();

  const items = pastedText
    .split(/[\n,;]+/)
    .map((item) => item.trim())
    .filter((item) => item.length > 0);
  if (items.length > 0) {
    ccEmails.value = Array.from(new Set([...ccEmails.value, ...items]));
    ElMessage.success(`Đã thêm ${items.length} dòng từ Excel.`);
  } else {
    ElMessage.warning("Không tìm thấy dữ liệu hợp lệ.");
  }
};

const saveRecord = async () => {
  if (!inputRecordUrl.value) return;
  await store.saveRecordingLink(
    props.scheduleId,
    props.type,
    inputRecordUrl.value,
  );
  if (store.currentSchedule)
    store.currentSchedule.recording_url = inputRecordUrl.value;
};

const saveDraft = async () => {
  const cleanData = { ...recapForm.value, attachments: getCleanAttachments() };
  await store.saveDraftRecap(props.scheduleId, props.type, cleanData);
};

const handlePublish = async () => {
  const isCustomLink = (store.currentSchedule as any)?.is_custom_meeting_link;
  const hasRecord = !!store.currentSchedule?.recording_url;

  if (isCustomLink && !hasRecord) {
    try {
      await ElMessageBox.confirm(
        "Chưa có Link Record (Link ngoài). Gửi luôn?",
        "Cảnh báo",
        { confirmButtonText: "Vẫn gửi", type: "warning" },
      );
    } catch {
      return;
    }
  } else if (!hasRecord) {
    try {
      await ElMessageBox.confirm(
        "Chưa có Link Record (Bot). Gửi luôn?",
        "Xác nhận",
        { confirmButtonText: "Gửi" },
      );
    } catch {
      return;
    }
  } else {
    try {
      await ElMessageBox.confirm("Xác nhận gửi email?", "Xác nhận", {
        confirmButtonText: "Gửi ngay",
        type: "info",
      });
    } catch {
      return;
    }
  }

  const newHistory = [
    ...new Set([...historyEmails.value, ...ccEmails.value]),
  ].slice(0, 5);
  localStorage.setItem("cc_email_history", JSON.stringify(newHistory));

  const payload = {
    title: recapForm.value.title,
    content_html: recapForm.value.content_html,
    cc_emails: ccEmails.value,
    attachments: getCleanAttachments(),
  };

  await store.publishRecap(props.scheduleId, props.type, payload);
};

const formatDate = (date: string) => dayjs(date).format("HH:mm DD/MM/YYYY");
</script>

<style scoped>
:deep(.custom-input .el-input__wrapper),
:deep(.custom-select .el-input__wrapper) {
  background-color: #f8fafc;
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  transition: all 0.2s;
}
:deep(.custom-input .el-input__wrapper.is-focus),
:deep(.custom-select .el-input__wrapper.is-focus) {
  background-color: #ffffff;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.3) inset !important;
}

:deep(.custom-textarea .el-textarea__inner) {
  background-color: #f8fafc;
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  transition: all 0.2s;
  padding: 12px;
}
:deep(.custom-textarea .el-textarea__inner:focus) {
  background-color: #ffffff;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.3) inset !important;
}

/* Custom Scrollbar nhỏ gọn */
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background-color: #94a3b8;
}
</style>

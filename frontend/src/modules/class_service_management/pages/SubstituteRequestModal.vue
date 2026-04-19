<template>
  <el-dialog
    v-model="visible"
    title="🆘 TÌM GIẢNG VIÊN DẠY THAY (SOS)"
    width="550px"
    @close="handleClose"
    destroy-on-close
    class="premium-dialog custom-inherit-font"
  >
    <div class="px-2 custom-inherit-font">
      <div
        class="bg-rose-50 border border-rose-200 text-rose-700 px-4 py-3 rounded-2xl mb-5 flex gap-3 items-start shadow-sm"
      >
        <el-icon class="text-xl mt-0.5"><WarningFilled /></el-icon>
        <span class="text-sm font-medium leading-relaxed"
          >Tính năng này sẽ gửi thông báo khẩn cấp đến hệ thống giảng viên để
          tìm người dạy thay.</span
        >
      </div>

      <el-form :model="form" label-position="top" :rules="rules" ref="formRef">
        <div
          class="bg-slate-50 border border-slate-100 p-4 rounded-2xl mb-6 text-sm shadow-inner"
        >
          <div class="flex items-start gap-2 mb-2">
            <span class="text-slate-500 font-medium w-24 flex-shrink-0"
              >Lớp học:</span
            >
            <span class="font-bold text-slate-800">{{ classData?.title }}</span>
          </div>
          <div v-if="scheduleData" class="flex items-start gap-2 mb-2">
            <span class="text-slate-500 font-medium w-24 flex-shrink-0"
              >Buổi học:</span
            >
            <span
              class="font-bold text-indigo-600 bg-indigo-50 px-2 py-0.5 rounded-md border border-indigo-100"
              >{{ formatDateTime(scheduleData.startTime) }}</span
            >
          </div>
          <div class="flex items-center gap-2">
            <span class="text-slate-500 font-medium w-24 flex-shrink-0"
              >GV hiện tại:</span
            >
            <span
              class="font-extrabold text-slate-800 flex items-center gap-1.5"
            >
              <el-avatar
                :size="20"
                icon="UserFilled"
                class="bg-slate-200 text-slate-500"
              />
              {{
                scheduleData?.originalInstructorName ||
                classData?.instructor?.fullName ||
                "---"
              }}
            </span>
          </div>
        </div>

        <el-form-item
          label="Lý do tìm người thay (*)"
          prop="reason"
          class="font-bold text-slate-700"
        >
          <el-input
            v-model="form.reason"
            maxlength="500" show-word-limit
            type="textarea"
            placeholder="VD: Giảng viên bị ốm đột xuất, xe hỏng..."
            :rows="3"
            class="premium-input"
          />
        </el-form-item>

        <el-form-item
          label="Phương thức tìm kiếm"
          class="font-bold text-slate-700 mt-4"
        >
          <el-radio-group v-model="assignMode" class="w-full flex gap-4">
            <el-radio
              value="BROADCAST"
              class="!mr-0 flex-1 border border-slate-200 rounded-xl p-3 shadow-sm transition-all"
              :class="{
                'bg-indigo-50 border-indigo-500': assignMode === 'BROADCAST',
              }"
            >
              📢 Gửi diện rộng
            </el-radio>
            <el-radio
              value="DIRECT"
              class="!mr-0 flex-1 border border-slate-200 rounded-xl p-3 shadow-sm transition-all"
              :class="{
                'bg-indigo-50 border-indigo-500': assignMode === 'DIRECT',
              }"
            >
              🎯 Chỉ định đích danh
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <transition name="fade-slide">
          <el-form-item
            v-if="assignMode === 'DIRECT'"
            label="Chọn giảng viên thay thế (*)"
            prop="targetInstructorId"
            class="font-bold text-slate-700"
          >
            <el-select
              v-model="form.targetInstructorId"
              filterable
              placeholder="Gõ tên hoặc email để tìm..."
              class="w-full premium-input"
              size="large"
              no-data-text="Không tìm thấy giảng viên"
            >
              <el-option
                v-for="gv in instructorList"
                :key="gv.id"
                :label="`${gv.fullName} - ${gv.email}`"
                :value="gv.id"
              />
            </el-select>
          </el-form-item>
        </transition>

        <el-row :gutter="20">
          <el-col :span="12" v-if="assignMode === 'BROADCAST'">
            <el-form-item
              label="Uy tín tối thiểu"
              prop="minScore"
              class="font-bold text-slate-700"
            >
              <el-input-number
                v-model="form.minScore"
                :min="0"
                :max="100"
                class="w-full premium-input"
                size="large"
              />
            </el-form-item>
          </el-col>
          <el-col :span="assignMode === 'BROADCAST' ? 12 : 24">
            <el-form-item
              label="Hạn chót nhận kèo (*)"
              prop="expiresAt"
              class="font-bold text-slate-700"
            >
              <el-date-picker
                v-model="form.expiresAt"
                type="datetime"
                placeholder="Chọn thời gian"
                class="w-full premium-input"
                format="DD/MM/YYYY HH:mm"
                :default-time="defaultTime"
                size="large"
                :disabled-date="disabledDate" 
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item
          label="Ghi chú cho Admin (Ẩn)"
          prop="adminNote"
          class="font-bold text-slate-700"
        >
          <el-input
            v-model="form.adminNote"
            maxlength="500" show-word-limit
            placeholder="Ghi chú nội bộ..."
            class="premium-input"
            size="large"
          />
        </el-form-item>
      </el-form>
    </div>

    <template #footer>
      <div
        class="flex justify-end gap-3 pt-4 border-t border-slate-100 custom-inherit-font"
      >
        <el-button
          size="large"
          class="!rounded-xl !font-semibold hover:bg-slate-50"
          @click="handleClose"
          >Hủy</el-button
        >
        <el-button
          type="danger"
          size="large"
          :loading="loading"
          @click="handleSubmit"
          class="!rounded-xl !px-6 !font-bold shadow-rose-glow border-none"
          style="background: linear-gradient(135deg, #f43f5e 0%, #e11d48 100%)"
        >
          <span v-if="assignMode === 'BROADCAST'">🚀 Gửi Yêu Cầu SOS</span>
          <span v-else>🎯 Gửi Lời Mời</span>
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from "vue";
import { ElMessage } from "element-plus";
import dayjs from "dayjs";
import request from "@/shared/services/request";
import { WarningFilled, UserFilled } from "@element-plus/icons-vue";

const props = defineProps({
  visible: Boolean,
  classData: Object,
  scheduleData: Object,
});
const emit = defineEmits(["update:visible", "success"]);

const formRef = ref();
const loading = ref(false);
const defaultTime = new Date(2000, 1, 1, 12, 0, 0);
const assignMode = ref("BROADCAST");
const instructorList = ref<any[]>([]);

const checkValidText = (rule: any, value: any, callback: any) => {
  if (!value || value.trim() === "") return callback();

  const hasLetterOrNumber = /[a-zA-Z0-9À-ỹ\u0100-\u017F\u1EA0-\u1EF9]/.test(
    value,
  );

  if (!hasLetterOrNumber) {
    return callback(
      new Error(
        "Không được chỉ nhập mỗi ký tự đặc biệt (Phải chứa chữ cái hoặc số)",
      ),
    );
  }
  callback();
};

const disabledDate = (time: Date) => {
  return dayjs(time).isBefore(dayjs(), 'day') || dayjs(time).isAfter(dayjs().add(1, 'month'), 'day');
};

const form = reactive({
  reason: "",
  minScore: 80,
  expiresAt: "",
  adminNote: "",
  targetInstructorId: null,
});

const rules = reactive({
  reason: [
    { required: true, message: "Vui lòng nhập lý do", trigger: "blur" },
    {
      min: 3,
      max: 500,
      message: "Lý do phải có độ dài từ 3 đến 500 ký tự",
      trigger: "blur",
    },
    { validator: checkValidText, trigger: "blur" },
  ],

  adminNote: [
    {
      min: 3,
      max: 200,
      message: "Ghi chú phải có độ dài từ 3 đến 200 ký tự",
      trigger: "blur",
    },
    { validator: checkValidText, trigger: "blur" },
  ],

  expiresAt: [
    { required: true, message: "Vui lòng chọn hạn chót", trigger: "change" },
    {
      validator: (rule: any, value: any, callback: any) => {
        if (!value) return callback();

        const now = dayjs();
        const expireTime = dayjs(value);

        // 1. Không chọn thời gian quá khứ (Cách hiện tại tối thiểu 15p)
        if (expireTime.isBefore(now.add(15, "minute"))) {
          return callback(
            new Error("Hạn chót phải cách thời điểm hiện tại ít nhất 15 phút"),
          );
        }

        // 2. Không chọn thời gian quá xa (Vượt quá 1 tháng)
        if (expireTime.isAfter(now.add(1, "month"))) {
          return callback(
            new Error("Hạn chót không được vượt quá 1 tháng kể từ hiện tại"),
          );
        }

        // 3. Phải trước giờ học tối thiểu 30 phút
        if (props.scheduleData?.startTime) {
          const startTime = dayjs(props.scheduleData.startTime);
          if (expireTime.isAfter(startTime.subtract(30, "minute"))) {
            return callback(
              new Error("Hạn chót phải trước giờ bắt đầu học ít nhất 30 phút"),
            );
          }
        }

        callback();
      },
      trigger: "change",
    },
  ],

  targetInstructorId: [
    {
      validator: (rule: any, value: any, callback: any) => {
        if (assignMode.value === "DIRECT" && (!value || value === "")) {
          callback(new Error("Vui lòng chỉ định một giảng viên đích danh"));
        } else {
          callback();
        }
      },
      trigger: "change",
    },
  ],

  minScore: [
    {
      validator: (rule: any, value: any, callback: any) => {
        if (assignMode.value === "BROADCAST") {
          if (
            value === null ||
            value === undefined ||
            value < 0 ||
            value > 100
          ) {
            callback(new Error("Uy tín tối thiểu bắt buộc từ 0 đến 100"));
          } else {
            callback();
          }
        } else {
          callback();
        }
      },
      trigger: "change",
    },
  ],
});

const fetchInstructors = async () => {
  if (instructorList.value.length > 0) return;
  try {
    const res: any = await request.get("/admin/classes/instructors-list");
    instructorList.value = res.result || [];
  } catch (e) {
    console.error("Lỗi lấy ds giảng viên", e);
  }
};

watch(
  () => props.visible,
  (val) => {
    if (val) {
      fetchInstructors();
      assignMode.value = "BROADCAST";
      form.reason = "";
      form.minScore = 80;
      form.targetInstructorId = null;
      form.adminNote = "";
      if (props.scheduleData)
        form.expiresAt = dayjs(props.scheduleData.startTime)
          .subtract(30, "minute")
          .format("YYYY-MM-DD HH:mm:ss");
      else
        form.expiresAt = dayjs().add(2, "hour").format("YYYY-MM-DD HH:mm:ss");
    }
  },
);

const visible = computed({
  get: () => props.visible,
  set: (val) => emit("update:visible", val),
});
const handleClose = () => {
  visible.value = false;
};
const formatDateTime = (d: any) => dayjs(d).format("HH:mm DD/MM/YYYY");

const handleSubmit = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true;
      try {
        const payload = {
          classId: props.classData?.id,
          scheduleId: props.scheduleData?.id || null,
          originalInstructorId:
            props.scheduleData?.originalInstructorId ||
            props.classData?.instructor?.id ||
            props.classData?.instructorId,
          reason: form.reason,
          minScore: form.minScore,
          adminNote: form.adminNote,
          expiresAt: dayjs(form.expiresAt).format("YYYY-MM-DDTHH:mm:ss"),
          targetInstructorId:
            assignMode.value === "DIRECT" ? form.targetInstructorId : null,
        };
        const res: any = await request.post("/substitute/request", payload);
        if (res.code === 1000 || res.code === 200) {
          ElMessage.success("Đã gửi lời mời thành công!");
          emit("success");
          handleClose();
        }
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi khi gửi yêu cầu");
      } finally {
        loading.value = false;
      }
    }
  });
};
</script>

<style scoped>
.custom-inherit-font {
  font-family: inherit !important;
}
.shadow-rose-glow {
  box-shadow: 0 4px 14px rgba(244, 63, 94, 0.4);
}
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}
.fade-slide-enter-from,
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

:deep(.premium-input .el-input__wrapper),
:deep(.premium-input .el-textarea__inner) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background-color: #f8fafc;
  transition: all 0.3s;
}
:deep(.premium-input .el-input__wrapper.is-focus),
:deep(.premium-input .el-textarea__inner:focus) {
  box-shadow: 0 0 0 2px #6366f1 inset;
  background-color: #fff;
}
:deep(.premium-dialog) {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}
:deep(.premium-dialog .el-dialog__header) {
  padding: 24px 24px 10px;
  font-weight: 800;
  font-family: inherit !important;
}
:deep(.premium-dialog .el-dialog__title) {
  font-weight: 800;
  font-size: 1.2rem;
  color: #1e293b;
  font-family: inherit !important;
}
/* Chỉnh style cho radio buttons */
:deep(.el-radio.is-bordered.is-checked) {
  border-color: #6366f1;
  background-color: #eef2ff;
}
</style>

<template>
  <el-dialog
    v-model="visible"
    title="🆘 TÌM GIẢNG VIÊN DẠY THAY (SOS)"
    width="500px"
    @close="handleClose"
    destroy-on-close
  >
    <div class="p-2">
      <el-alert
        title="Tính năng này sẽ gửi thông báo đến giảng viên để tìm người dạy thay."
        type="warning"
        show-icon
        :closable="false"
        class="mb-4"
      />

      <el-form :model="form" label-position="top" :rules="rules" ref="formRef">
        <div class="bg-gray-50 p-3 rounded mb-4 text-sm">
          <p><strong>Lớp:</strong> {{ classData?.title }}</p>
          <p v-if="scheduleData">
            <strong>Buổi học:</strong>
            {{ formatDateTime(scheduleData.startTime) }}
          </p>
          <p>
            <strong>Giảng viên cũ:</strong>
            <span class="font-bold text-blue-600">
              {{
                scheduleData?.originalInstructorName ||
                classData?.instructor?.fullName ||
                "---"
              }}
            </span>
          </p>
        </div>

        <el-form-item label="Lý do tìm người thay" prop="reason">
          <el-input
            v-model="form.reason"
            type="textarea"
            placeholder="VD: Giảng viên bị ốm đột xuất, xe hỏng..."
            :rows="2"
          />
        </el-form-item>

        <el-form-item label="Phương thức tìm người thay thế">
          <el-radio-group v-model="assignMode" class="mb-2">
            <el-radio value="BROADCAST"
              >📢 Gửi diện rộng (Tìm GV phù hợp)</el-radio
            >
            <el-radio value="DIRECT">🎯 Chỉ định đích danh</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item
          v-if="assignMode === 'DIRECT'"
          label="Chọn giảng viên thay thế"
          prop="targetInstructorId"
        >
          <el-select
            v-model="form.targetInstructorId"
            filterable
            placeholder="Gõ tên hoặc email để tìm..."
            class="w-full"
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

        <el-row :gutter="15">
          <el-col :span="24">
            <el-form-item
              label="Điểm uy tín tối thiểu"
              prop="minScore"
              v-if="assignMode === 'BROADCAST'"
            >
              <el-input-number
                v-model="form.minScore"
                :min="0"
                :max="100"
                class="w-full"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="Hạn chót nhận kèo" prop="expiresAt">
          <el-date-picker
            v-model="form.expiresAt"
            type="datetime"
            placeholder="Chọn thời gian"
            class="w-full"
            format="DD/MM/YYYY HH:mm"
            :default-time="defaultTime"
          />
        </el-form-item>

        <el-form-item label="Ghi chú cho Admin (Ẩn)" prop="adminNote">
          <el-input v-model="form.adminNote" placeholder="Note nội bộ..." />
        </el-form-item>
      </el-form>
    </div>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">Hủy</el-button>
        <el-button type="danger" :loading="loading" @click="handleSubmit">
          <span v-if="assignMode === 'BROADCAST'"
            >🚀 Gửi Yêu Cầu (Diện Rộng)</span
          >
          <span v-else>🎯 Gửi Lời Mời (Đích Danh)</span>
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from "vue";
import { ElMessage } from "element-plus";
import dayjs from "dayjs";
import request from "@/shared/services/request";

const props = defineProps({
  visible: Boolean,
  classData: Object, // Object lớp học
  scheduleData: Object, // Object buổi học (nếu thay 1 buổi)
});

const emit = defineEmits(["update:visible", "success"]);

const formRef = ref();
const loading = ref(false);
const defaultTime = new Date(2000, 1, 1, 12, 0, 0);

// State cho phần chọn GV
const assignMode = ref("BROADCAST");
const instructorList = ref<any[]>([]);

const form = reactive({
  reason: "",
  minScore: 80,
  expiresAt: "",
  adminNote: "",
  targetInstructorId: null, // Thêm trường này
});

const rules = reactive({
  reason: [{ required: true, message: "Vui lòng nhập lý do", trigger: "blur" }],
  expiresAt: [
    { required: true, message: "Vui lòng chọn hạn chót", trigger: "change" },
  ],
  // Bắt buộc chọn GV nếu đang ở chế độ DIRECT
  targetInstructorId: [
    {
      required: true,
      validator: (rule: any, value: any, callback: any) => {
        if (assignMode.value === "DIRECT" && !value) {
          callback(new Error("Vui lòng chọn giảng viên thay thế"));
        } else {
          callback();
        }
      },
      trigger: "change",
    },
  ],
});

// Hàm lấy danh sách GV
const fetchInstructors = async () => {
  if (instructorList.value.length > 0) return;
  try {
    const res: any = await request.get("/admin/classes/instructors-list");
    instructorList.value = res.result || [];
  } catch (e) {
    console.error("Lỗi lấy ds giảng viên", e);
  }
};

// Reset form khi mở modal
watch(
  () => props.visible,
  (val) => {
    if (val) {
      fetchInstructors(); // Lấy ds GV ngay khi mở modal
      assignMode.value = "BROADCAST";
      form.reason = "";
      form.minScore = 80;
      form.targetInstructorId = null;
      form.adminNote = "";
      // Mặc định hết hạn sau 2 tiếng hoặc trước giờ học 30p
      if (props.scheduleData) {
        form.expiresAt = dayjs(props.scheduleData.startTime)
          .subtract(30, "minute")
          .toDate();
      } else {
        form.expiresAt = dayjs().add(2, "hour").toDate();
      }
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
          expiresAt: dayjs(form.expiresAt).format("YYYY-MM-DDTHH:mm:ss"), // Format chuẩn Java
          // Gửi ID nếu chọn đích danh
          targetInstructorId:
            assignMode.value === "DIRECT" ? form.targetInstructorId : null,
        };

        // Gọi API Controller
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

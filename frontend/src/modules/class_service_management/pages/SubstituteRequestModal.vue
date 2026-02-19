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
        title="Tính năng này sẽ gửi thông báo đến toàn bộ giảng viên phù hợp."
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
            {{ classData?.instructor?.fullName || "---" }}
          </p>
        </div>

        <el-form-item label="Lý do tìm người thay" prop="reason">
          <el-input
            v-model="form.reason"
            type="textarea"
            placeholder="VD: Giảng viên bị ốm đột xuất, xe hỏng..."
            rows="2"
          />
        </el-form-item>

        <el-row :gutter="15">
          <el-col :span="12">
            <el-form-item label="Hệ số lương (Bonus)" prop="bonusRate">
              <el-input-number
                v-model="form.bonusRate"
                :min="1.0"
                :max="3.0"
                :step="0.1"
                class="w-full"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Điểm uy tín tối thiểu" prop="minScore">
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
          🚀 Gửi Yêu Cầu (Broadcast)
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

const form = reactive({
  reason: "",
  bonusRate: 1.5,
  minScore: 80,
  expiresAt: "",
  adminNote: "",
});

const rules = reactive({
  reason: [{ required: true, message: "Vui lòng nhập lý do", trigger: "blur" }],
  expiresAt: [
    { required: true, message: "Vui lòng chọn hạn chót", trigger: "change" },
  ],
});

// Reset form khi mở modal
watch(
  () => props.visible,
  (val) => {
    if (val) {
      form.reason = "";
      form.bonusRate = 1.5;
      form.minScore = 80;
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
            props.classData?.instructor?.id || props.classData?.instructorId,
          reason: form.reason,
          bonusRate: form.bonusRate,
          minScore: form.minScore,
          adminNote: form.adminNote,
          expiresAt: dayjs(form.expiresAt).format("YYYY-MM-DDTHH:mm:ss"), // Format chuẩn Java
        };

        // Gọi API Controller bạn vừa tạo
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

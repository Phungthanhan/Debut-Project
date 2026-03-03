<template>
  <div class="waitlist-tab bg-white p-4 rounded shadow border border-gray-200">
    <div class="flex justify-between items-center mb-4">
      <div>
        <h3 class="font-bold text-lg text-gray-800">
          Danh sách chờ (Waitlist)
        </h3>
        <p class="text-sm text-gray-500">Học viên đang đợi xếp lớp</p>
      </div>

      <el-button
        type="primary"
        icon="Position"
        :disabled="selectedStudents.length === 0"
        @click="openInviteDialog"
      >
        Gửi lời mời ({{ selectedStudents.length }})
      </el-button>
    </div>

    <el-table
      :data="waitlists"
      style="width: 100%"
      v-loading="isLoading"
      @selection-change="handleSelectionChange"
      border
      stripe
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column
        prop="studentName"
        label="Họ và Tên"
        min-width="150"
        font-weight="bold"
      />
      <el-table-column prop="studentEmail" label="Email" min-width="180" />
      <el-table-column label="Ngày đăng ký" width="160">
        <template #default="scope">
          <span class="text-sm text-gray-600">
            <el-icon class="mr-1"><Clock /></el-icon>
            {{ formatDateTime(scope.row.createdAt) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="Trạng thái" width="120" align="center">
        <template #default="scope">
          <el-tag type="warning" effect="dark" size="small">ĐANG CHỜ</el-tag>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="inviteDialog.visible"
      title="Gửi lời mời vào lớp"
      width="500px"
      append-to-body
    >
      <div class="mb-4">
        <el-alert
          :title="`Bạn đang chuẩn bị gửi lời mời cho ${selectedStudents.length} học viên.`"
          type="info"
          show-icon
          :closable="false"
          class="mb-4"
        />

        <el-form label-position="top">
          <el-form-item
            label="Chọn lớp để phân bổ (Có thể chuyển sang lớp khác)"
            required
          >
            <el-select
              v-model="inviteDialog.invitedClassId"
              placeholder="Chọn lớp học"
              class="w-full"
              filterable
            >
              <el-option
                v-for="c in classOptions"
                :key="c.id"
                :label="`${c.title} (Sĩ số: ${c.currentStudents || 0}/${c.targetStudentCount})`"
                :value="c.id"
              />
            </el-select>
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="inviteDialog.visible = false">Hủy</el-button>
          <el-button
            type="primary"
            :loading="inviteDialog.loading"
            @click="submitInvite"
          >
            Xác nhận Mời
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import request from "@/shared/services/request";
import { ElMessage } from "element-plus";
import { Clock, Position } from "@element-plus/icons-vue";
import moment from "moment";

const props = defineProps<{
  classId: number | string;
}>();

const isLoading = ref(false);
const waitlists = ref<any[]>([]);
const selectedStudents = ref<any[]>([]);

// Data cho Dialog
const inviteDialog = reactive({
  visible: false,
  loading: false,
  invitedClassId: null as number | null,
});

const classOptions = ref<any[]>([]); // Chứa danh sách lớp để chọn

// Hàm format thời gian
const formatDateTime = (date: any) => {
  return date ? moment(date).format("DD/MM/YYYY HH:mm") : "";
};

// 1. Lấy danh sách Waitlist của lớp này
const fetchWaitlists = async () => {
  isLoading.value = true;
  try {
    // 💡 Chú ý đường dẫn API khớp với Controller bạn cấu hình
    const res: any = await request.get(
      `/api/classes/${props.classId}/waitlist`,
    );
    waitlists.value = res || []; // (Tùy cấu trúc bọc response của bạn: res.data hoặc res.result)
  } catch (error) {
    ElMessage.error("Lỗi khi tải danh sách chờ");
  } finally {
    isLoading.value = false;
  }
};

// 2. Xử lý khi chọn checkbox
const handleSelectionChange = (val: any[]) => {
  selectedStudents.value = val;
};

// 3. Mở Dialog & Load danh sách lớp (để bẻ lái)
const openInviteDialog = async () => {
  inviteDialog.invitedClassId = Number(props.classId); // Mặc định chọn chính lớp hiện tại
  inviteDialog.visible = true;

  // Lấy danh sách các lớp đang OPEN để cho vào Dropdown chọn
  try {
    // Giả sử API get danh sách lớp của bạn là /admin/classes
    const res: any = await request.get(`/admin/classes`, {
      params: { size: 100, status: "OPEN" },
    });
    classOptions.value = res.result?.content || res.result || [];
  } catch (error) {
    console.warn("Không tải được danh sách lớp", error);
  }
};

// 4. Submit Gửi lời mời
const submitInvite = async () => {
  if (!inviteDialog.invitedClassId) {
    return ElMessage.warning("Vui lòng chọn lớp học để mời!");
  }

  inviteDialog.loading = true;
  try {
    const payload = {
      waitlistIds: selectedStudents.value.map((s) => s.id),
      invitedClassId: inviteDialog.invitedClassId,
    };

    await request.post(`/api/classes/waitlist/invite`, payload);

    ElMessage.success("Đã gửi lời mời thành công!");
    inviteDialog.visible = false;
    selectedStudents.value = [];
    fetchWaitlists(); // Load lại danh sách, những người đã mời sẽ biến mất (do BE chỉ trả PENDING/WAITING)
  } catch (error) {
    ElMessage.error("Có lỗi xảy ra khi gửi lời mời");
  } finally {
    inviteDialog.loading = false;
  }
};

onMounted(() => {
  if (props.classId) fetchWaitlists();
});
</script>

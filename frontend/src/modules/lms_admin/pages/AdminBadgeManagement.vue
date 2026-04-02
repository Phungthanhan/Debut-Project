<template>
  <div class="p-4 md:p-8 bg-slate-50/50 min-h-screen">
    <div
      class="bg-white rounded-[2rem] p-6 md:p-8 shadow-sm border border-slate-100 mb-8 flex flex-col md:flex-row justify-between items-center gap-6 relative overflow-hidden"
    >
      <div
        class="absolute top-0 right-0 w-72 h-72 bg-amber-100 rounded-full blur-[80px] -translate-y-1/2 translate-x-1/4 z-0 pointer-events-none"
      ></div>

      <div class="relative z-10 flex items-center gap-5 w-full md:w-auto">
        <div
          class="w-16 h-16 shrink-0 bg-gradient-to-br from-amber-400 to-orange-500 rounded-2xl flex items-center justify-center text-3xl shadow-lg shadow-amber-500/30 text-white"
        >
          🏅
        </div>
        <div>
          <h1 class="text-2xl md:text-3xl font-black text-slate-800">
            Quản lý Huy hiệu
          </h1>
          <p class="text-slate-500 mt-1 text-sm md:text-base font-medium">
            Tạo danh hiệu và vinh danh những cá nhân xuất sắc nhất
          </p>
        </div>
      </div>

      <div class="relative z-10 flex gap-3 w-full md:w-auto">
        <el-button
          @click="openAwardModal"
          class="flex-1 md:flex-none !rounded-xl !h-12 !px-6 !border-none !bg-amber-50 hover:!bg-amber-100 !text-amber-700 !font-bold transition-colors"
        >
          <span class="mr-2">🎁</span> Trao Thủ Công
        </el-button>
        <el-button
          type="primary"
          @click="openCreateModal"
          class="flex-1 md:flex-none !rounded-xl !h-12 !px-6 !border-none !bg-gradient-to-r from-indigo-600 to-blue-600 hover:from-indigo-700 hover:to-blue-700 !font-bold shadow-lg shadow-indigo-500/30 hover:-translate-y-0.5 transition-all"
        >
          <span class="mr-2">✨</span> Thêm Mới
        </el-button>
      </div>
    </div>

    <div
      class="bg-white rounded-[2rem] shadow-sm border border-slate-100 overflow-hidden p-2 md:p-4"
    >
      <el-table
        :data="store.badges"
        v-loading="store.isLoading"
        class="w-full custom-table"
        :header-cell-style="{
          background: '#f8fafc',
          color: '#64748b',
          fontWeight: '800',
          textTransform: 'uppercase',
          fontSize: '12px',
          letterSpacing: '0.05em',
          padding: '16px 0',
          borderBottom: '2px solid #f1f5f9',
        }"
        :row-style="{ transition: 'all 0.3s' }"
      >
        <el-table-column prop="badgeId" label="ID" width="80" align="center">
          <template #default="{ row }">
            <span class="font-bold text-slate-400">#{{ row.badgeId }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Icon" width="120" align="center">
          <template #default="{ row }">
            <div class="relative w-14 h-14 mx-auto group">
              <div
                class="absolute inset-0 bg-amber-200 rounded-full blur-xl opacity-0 group-hover:opacity-70 transition-opacity duration-300"
              ></div>

              <img
                v-if="row.iconUrl"
                :src="row.iconUrl"
                class="w-full h-full object-contain relative z-10 drop-shadow-md group-hover:scale-110 transition-transform duration-300"
              />
              <div
                v-else
                class="w-full h-full flex items-center justify-center text-4xl relative z-10 drop-shadow-md group-hover:scale-110 transition-transform duration-300"
              >
                🎖️
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="name" label="Tên Danh Hiệu" min-width="180">
          <template #default="{ row }">
            <span class="font-black text-slate-700 text-base">{{
              row.name
            }}</span>
          </template>
        </el-table-column>

        <el-table-column
          prop="description"
          label="Điều kiện đạt được"
          min-width="280"
        >
          <template #default="{ row }">
            <p
              class="text-slate-500 text-sm leading-relaxed line-clamp-2"
              :title="row.description"
            >
              {{ row.description }}
            </p>
          </template>
        </el-table-column>

        <el-table-column
          label="Thao tác"
          width="140"
          align="center"
          fixed="right"
        >
          <template #default="{ row }">
            <div class="flex items-center justify-center gap-2">
              <el-tooltip content="Chỉnh sửa" placement="top">
                <el-button
                  circle
                  @click="openEditModal(row)"
                  class="!bg-blue-50 hover:!bg-blue-100 !border-none !text-blue-600 transition-colors"
                >
                  ✏️
                </el-button>
              </el-tooltip>

              <el-popconfirm
                title="Xóa huy hiệu vĩnh viễn?"
                confirm-button-text="Xóa ngay"
                cancel-button-text="Hủy"
                confirm-button-type="danger"
                @confirm="handleDelete(row.badgeId)"
              >
                <template #reference>
                  <div>
                    <el-tooltip content="Xóa" placement="top">
                      <el-button
                        circle
                        class="!bg-red-50 hover:!bg-red-100 !border-none !text-red-600 transition-colors"
                      >
                        🗑️
                      </el-button>
                    </el-tooltip>
                  </div>
                </template>
              </el-popconfirm>
            </div>
          </template>
        </el-table-column>

        <template #empty>
          <div class="py-16 flex flex-col items-center justify-center">
            <div
              class="text-7xl opacity-30 mb-4 grayscale hover:grayscale-0 hover:scale-110 transition-all duration-300 cursor-pointer"
            >
              🏆
            </div>
            <h3 class="text-slate-600 font-bold text-lg">
              Chưa có huy hiệu nào
            </h3>
            <p class="text-slate-400 mt-1 text-sm">
              Hãy thêm huy hiệu đầu tiên để làm phong phú kho phần thưởng nhé!
            </p>
          </div>
        </template>
      </el-table>
    </div>

    <el-dialog
      v-model="showModal"
      :show-close="false"
      width="500px"
      class="custom-dialog"
    >
      <template #header>
        <div
          class="flex justify-between items-center pb-4 border-b border-slate-100"
        >
          <h2 class="text-xl font-black text-slate-800 flex items-center gap-2">
            <span class="text-2xl">{{ isEdit ? "✏️" : "✨" }}</span>
            {{ isEdit ? "Cập nhật Huy Hiệu" : "Thêm Huy Hiệu Mới" }}
          </h2>
          <el-button
            circle
            @click="showModal = false"
            class="!bg-slate-100 hover:!bg-slate-200 !border-none text-slate-500"
            >✕</el-button
          >
        </div>
      </template>

      <div class="py-2">
        <el-form :model="formData" label-position="top" class="space-y-4">
          <el-form-item
            label="Tên danh hiệu"
            required
            class="font-bold text-slate-700"
          >
            <el-input
              v-model="formData.name"
              placeholder="VD: Chiến Thần Chốt Sale..."
              class="!rounded-xl"
              size="large"
            />
          </el-form-item>

          <el-form-item
            label="Mô tả điều kiện đạt được"
            class="font-bold text-slate-700"
          >
            <el-input
              v-model="formData.description"
              type="textarea"
              :rows="3"
              placeholder="Mô tả cho CTV biết làm sao để nhận được huy hiệu này..."
              class="!rounded-xl"
            />
          </el-form-item>

          <el-form-item
            label="Link Ảnh Icon (URL)"
            class="font-bold text-slate-700"
          >
            <el-input
              v-model="formData.iconUrl"
              placeholder="https://..."
              size="large"
            />
            <div
              v-if="formData.iconUrl"
              class="mt-4 p-6 bg-slate-50/80 rounded-2xl flex flex-col items-center justify-center border border-dashed border-slate-200"
            >
              <span
                class="text-xs font-bold text-slate-400 mb-3 uppercase tracking-wider"
                >Xem trước</span
              >
              <img
                :src="formData.iconUrl"
                class="w-20 h-20 object-contain drop-shadow-md hover:scale-110 transition-transform duration-300"
              />
            </div>
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <div class="pt-4 border-t border-slate-100 flex gap-3 justify-end">
          <el-button
            @click="showModal = false"
            size="large"
            class="!rounded-xl !font-bold !px-6 border-slate-200 text-slate-600 hover:bg-slate-50"
            >Hủy bỏ</el-button
          >
          <el-button
            type="primary"
            @click="handleSubmit"
            :loading="store.isSaving"
            size="large"
            class="!rounded-xl !font-bold !px-8 !bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-lg shadow-indigo-500/30"
          >
            {{ isEdit ? "Lưu thay đổi" : "Tạo mới ngay" }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showAwardModal"
      :show-close="false"
      width="450px"
      class="custom-dialog"
    >
      <template #header>
        <div
          class="flex justify-between items-center pb-4 border-b border-slate-100"
        >
          <h2 class="text-xl font-black text-slate-800 flex items-center gap-2">
            <span class="text-2xl">🎁</span> Trao Huy Hiệu Thủ Công
          </h2>
          <el-button
            circle
            @click="showAwardModal = false"
            class="!bg-slate-100 hover:!bg-slate-200 !border-none text-slate-500"
            >✕</el-button
          >
        </div>
      </template>

      <div class="py-2">
        <el-form label-position="top" class="space-y-5">
          <el-form-item
            label="ID Cộng Tác Viên"
            required
            class="font-bold text-slate-700"
          >
            <el-input
              v-model="awardData.userId"
              type="number"
              placeholder="Nhập User ID (VD: 1, 2, 3...)"
              size="large"
              class="!rounded-xl"
            />
          </el-form-item>

          <el-form-item
            label="Chọn Huy Hiệu Vinh Danh"
            required
            class="font-bold text-slate-700"
          >
            <el-select
              v-model="awardData.badgeId"
              placeholder="Bấm để chọn huy hiệu..."
              size="large"
              class="w-full !rounded-xl"
            >
              <el-option
                v-for="b in store.badges"
                :key="b.badgeId"
                :label="b.name"
                :value="b.badgeId"
                class="!h-14 flex items-center"
              >
                <div class="flex items-center gap-3 w-full py-1">
                  <img
                    v-if="b.iconUrl"
                    :src="b.iconUrl"
                    class="w-8 h-8 object-contain drop-shadow-sm"
                  />
                  <span v-else class="text-2xl">🏅</span>
                  <span class="font-bold text-slate-700">{{ b.name }}</span>
                </div>
              </el-option>
            </el-select>
          </el-form-item>
        </el-form>

        <div
          class="mt-6 p-4 bg-amber-50 rounded-xl border border-amber-100 flex gap-3 text-amber-800 text-sm"
        >
          <span class="text-xl">💡</span>
          <p>
            Hệ thống sẽ tự động chặn nếu CTV này đã sở hữu huy hiệu được chọn.
          </p>
        </div>
      </div>

      <template #footer>
        <div class="pt-4 border-t border-slate-100 flex gap-3 justify-end">
          <el-button
            @click="showAwardModal = false"
            size="large"
            class="!rounded-xl !font-bold !px-6 border-slate-200 text-slate-600"
            >Hủy</el-button
          >
          <el-button
            type="success"
            @click="handleAward"
            :loading="store.isAwarding"
            size="large"
            class="!rounded-xl !font-bold !px-8 !bg-emerald-500 hover:!bg-emerald-600 !border-none shadow-lg shadow-emerald-500/30"
          >
            Trao Thưởng Ngay
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { useAdminGamificationStore } from "@/modules/lms_admin/stores/admin_gamification.store"; // Check lại path cho chuẩn dự án nhé

const store = useAdminGamificationStore();

// --- STATE QUẢN LÝ MODAL CRUD ---
const showModal = ref(false);
const isEdit = ref(false);
const currentId = ref<number | null>(null);
const formData = ref({ name: "", description: "", iconUrl: "" });

// --- STATE QUẢN LÝ MODAL TRAO TAY ---
const showAwardModal = ref(false);
const awardData = ref({
  userId: null as number | null,
  badgeId: null as number | null,
});

// --- CÁC HÀM XỬ LÝ SỰ KIỆN GIAO DIỆN ---
const openCreateModal = () => {
  isEdit.value = false;
  currentId.value = null;
  formData.value = { name: "", description: "", iconUrl: "" };
  showModal.value = true;
};

const openEditModal = (row: any) => {
  isEdit.value = true;
  currentId.value = row.badgeId;
  formData.value = {
    name: row.name,
    description: row.description,
    iconUrl: row.iconUrl,
  };
  showModal.value = true;
};

const handleSubmit = async () => {
  if (!formData.value.name)
    return ElMessage.warning("Vui lòng nhập tên huy hiệu");

  let success = false;
  if (isEdit.value && currentId.value) {
    success = await store.updateBadge(currentId.value, formData.value);
  } else {
    success = await store.createBadge(formData.value);
  }

  if (success) showModal.value = false;
};

const handleDelete = async (id: number) => {
  await store.deleteBadge(id);
};

const openAwardModal = () => {
  awardData.value = { userId: null, badgeId: null };
  showAwardModal.value = true;
};

const handleAward = async () => {
  if (!awardData.value.userId || !awardData.value.badgeId) {
    return ElMessage.warning(
      "Vui lòng nhập ID Cộng tác viên và chọn Huy hiệu!",
    );
  }

  const success = await store.awardBadge(
    Number(awardData.value.userId),
    Number(awardData.value.badgeId),
  );
  if (success) {
    showAwardModal.value = false;
  }
};

// --- GỌI DATA KHI VÀO TRANG ---
onMounted(() => {
  store.fetchBadges();
});
</script>

<style>
/* Override lại một chút CSS của Element Plus để bo góc thật mượt */
.custom-table .el-table__inner-wrapper::before {
  display: none; /* Bỏ đường kẻ ngang xấu xí ở đáy table */
}

.custom-dialog .el-dialog {
  border-radius: 1.5rem !important;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25) !important;
}

.custom-dialog .el-dialog__header {
  margin-right: 0 !important;
  padding-bottom: 0 !important;
}

/* Ẩn bớt border mặc định của Form Input Element Plus */
.el-input__wrapper,
.el-textarea__inner {
  border-radius: 0.75rem !important;
  box-shadow: 0 0 0 1px #e2e8f0 inset !important;
}
.el-input__wrapper:hover,
.el-textarea__inner:hover {
  box-shadow: 0 0 0 1px #cbd5e1 inset !important;
}
.el-input__wrapper.is-focus,
.el-textarea__inner:focus {
  box-shadow: 0 0 0 2px #4f46e5 inset !important;
}
</style>

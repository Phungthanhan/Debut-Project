<template>
  <div class="lms-admin-page min-h-screen bg-gradient-to-br from-slate-50 via-amber-50/25 to-indigo-50/40 px-4 py-6 sm:px-6 lg:px-8"><div class="mx-auto max-w-[1500px]">
    <div class="mb-7 flex flex-col gap-6 overflow-hidden rounded-[28px] border border-white/70 bg-white/90 p-6 shadow-xl shadow-amber-100/70 backdrop-blur md:flex-row md:items-center md:justify-between lg:p-8">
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
            Quản lý Huy hiệu Nhân viên
          </h1>
          <p class="text-slate-500 mt-1 text-sm md:text-base font-medium">
            Thiết lập danh hiệu và ghi nhận thành tích cho nhân viên nội bộ
          </p>
        </div>
      </div>

      <div class="relative z-10 flex gap-3 w-full md:w-auto">
        <el-button
          @click="openAwardModal"
          class="flex-1 md:flex-none !rounded-xl !h-12 !px-6 !border-none !bg-amber-50 hover:!bg-amber-100 !text-amber-700 !font-bold transition-colors"
        >
          Trao thủ công
        </el-button>
        <el-button
          type="primary"
          @click="openCreateModal"
          class="flex-1 md:flex-none !rounded-xl !h-12 !px-6 !border-none !bg-gradient-to-r from-indigo-600 to-blue-600 hover:from-indigo-700 hover:to-blue-700 !font-bold shadow-lg shadow-indigo-500/30 hover:-translate-y-0.5 transition-all"
        >
          Thêm huy hiệu
        </el-button>
      </div>
    </div>
<div class="mb-7 flex flex-col gap-4 rounded-[24px] border border-white/80 bg-white/95 p-5 shadow-lg shadow-slate-200/60 backdrop-blur lg:flex-row lg:items-center lg:justify-between">
        <div class="flex w-full flex-col gap-3 sm:flex-row sm:items-center lg:max-w-2xl">
          <el-input
            v-model="searchQuery"
            placeholder="Tìm kiếm tên huy hiệu..."
            clearable
            class="w-full sm:flex-1 !rounded-lg"
          >
            <template #prefix>
              <span class="text-slate-400"><svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg></span>
            </template>
          </el-input>

          <el-select v-model="sortBy" placeholder="Sắp xếp" class="w-full sm:w-48 !rounded-lg">
            <el-option label="Mới nhất" value="newest" />
            <el-option label="Cũ nhất" value="oldest" />
            <el-option label="Tên A-Z" value="az" />
          </el-select>
        </div>

        <div class="self-start rounded-2xl border border-slate-100 bg-slate-50 px-5 py-3 text-sm font-bold text-slate-500 shadow-sm lg:self-center">
          Hiển thị: <span class="text-indigo-600">{{ filteredBadges.length }}</span> huy hiệu
        </div>
      </div>
    <div
      class="overflow-hidden rounded-[28px] border border-white/80 bg-white/90 p-3 shadow-xl shadow-slate-200/60 md:p-5"
    >
      <el-table
        :data="paginatedBadges"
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

              <el-image
                v-if="row.iconUrl"
                :src="row.iconUrl"
                class="w-full h-full object-contain relative z-10 drop-shadow-md group-hover:scale-110 transition-transform duration-300"
              >
                <template #error>
                  <div class="flex h-full w-full items-center justify-center rounded-2xl bg-gradient-to-br from-amber-400 to-orange-500 text-white shadow-lg shadow-amber-500/25">
                    <svg class="h-6 w-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M8 2h8l-2 6h-4L8 2z" />
            <circle cx="12" cy="15" r="5" />
            <path d="M12 12.5v5" />
            <path d="M9.8 15h4.4" />
          </svg>
                  </div>
                </template>
              </el-image>
                          <div v-else class="relative z-10 flex h-full w-full items-center justify-center rounded-2xl bg-gradient-to-br from-amber-400 to-orange-500 text-white shadow-lg shadow-amber-500/25">
                <svg class="h-6 w-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M8 2h8l-2 6h-4L8 2z" />
            <circle cx="12" cy="15" r="5" />
            <path d="M12 12.5v5" />
            <path d="M9.8 15h4.4" />
          </svg>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="name" label="Tên huy hiệu" min-width="180">
          <template #default="{ row }">
            <span class="font-black text-slate-700 text-base">{{
              row.name
            }}</span>
          </template>
        </el-table-column>

        <el-table-column
          prop="description"
          label="Điều kiện ghi nhận"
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
                  <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <path d="M12 20h9" />
                <path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4 12.5-12.5z" />
              </svg>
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
                        <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <path d="M3 6h18" />
                <path d="M8 6V4h8v2" />
                <path d="M19 6l-1 14H6L5 6" />
                <path d="M10 11v5" />
                <path d="M14 11v5" />
              </svg>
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
      <div v-if="filteredBadges.length > 0" class="flex justify-end p-4 border-t border-slate-50 mt-2">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredBadges.length"
        />
      </div>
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
            <span class="text-2xl"><svg class="h-8 w-8" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M8 2h8l-2 6h-4L8 2z" />
            <circle cx="12" cy="15" r="5" />
            <path d="M12 12.5v5" />
            <path d="M9.8 15h4.4" />
          </svg></span>
            {{ isEdit ? "Cập nhật Huy Hiệu" : "Thêm Huy Hiệu Mới" }}
          </h2>
          <el-button
            circle
            @click="showModal = false"
            class="!bg-slate-100 hover:!bg-slate-200 !border-none text-slate-500"
            ></el-button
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
              placeholder="Mô tả cho nhân viên biết làm sao để nhận được huy hiệu này..."
              class="!rounded-xl"
            />
          </el-form-item>

          <el-form-item
            label="Link Ảnh Icon (URL)"
            required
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
              <el-image
                :src="formData.iconUrl"
                class="w-20 h-20 object-contain drop-shadow-md hover:scale-110 transition-transform duration-300"
              >
                <template #error>
                  <div class="text-sm text-red-400 font-bold">Link ảnh lỗi!</div>
                </template>
              </el-image>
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
            <span class="text-2xl"></span> Trao huy hiệu cho nhân viên
          </h2>
          <el-button
            circle
            @click="showAwardModal = false"
            class="!bg-slate-100 hover:!bg-slate-200 !border-none text-slate-500"
            ></el-button
          >
        </div>
      </template>

      <div class="py-2">
        <el-form label-position="top" class="space-y-5">
          <el-form-item
            label="Nhân viên nội bộ (Email)"
            required
            class="font-bold text-slate-700"
          >
            <el-select
              v-model="awardData.userId"
              filterable
              placeholder="Gõ email để tìm kiếm..."
              size="large"
              class="w-full !rounded-xl"
            >
              <el-option
                v-for="user in affiliateList"
                :key="user.userId"
                :label="`${user.email} (ID: ${user.userId})`"
                :value="user.userId"
              >
                <div class="flex justify-between items-center w-full">
                  <span class="font-bold text-slate-700">{{ user.email }}</span>
                  <span class="text-slate-400 text-xs ml-2">ID: {{ user.userId }}</span>
                </div>
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item
            label="Chọn huy hiệu ghi nhận"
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
                  <el-image
                    v-if="b.iconUrl"
                    :src="b.iconUrl"
                    class="w-8 h-8 object-contain drop-shadow-sm"
                  >
                    <template #error>
                      <div class="w-full h-full flex items-center justify-center text-xl"></div>
                    </template>
                  </el-image>
                  
                  <span v-else class="text-2xl"></span>
                  <span class="font-bold text-slate-700">{{ b.name }}</span>
                </div>
              </el-option>
            </el-select>
          </el-form-item>
        </el-form>

        <div
          class="mt-6 p-4 bg-amber-50 rounded-xl border border-amber-100 flex gap-3 text-amber-800 text-sm"
        >
          <span class="text-xl"></span>
          <p>
            Hệ thống sẽ tự động chặn nếu nhân viên này đã sở hữu huy hiệu được chọn.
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
            Trao huy hiệu
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from "vue";
import { ElMessage } from "element-plus";
import { useAdminGamificationStore } from "@/modules/lms_admin/stores/admin_gamification.store"; // Check lại path cho chuẩn dự án nhé
import request from "@/shared/services/request";
const store = useAdminGamificationStore();

// --- STATE QUẢN LÝ MODAL CRUD ---
const affiliateList = ref<any[]>([]);
const showModal = ref(false);
const isEdit = ref(false);
const currentId = ref<number | null>(null);
const formData = ref({ name: "", description: "", iconUrl: "" });
const searchQuery = ref("");
const sortBy = ref("newest");
const currentPage = ref(1);
const pageSize = ref(10);
// Tìm keiems và phân trang
const filteredBadges = computed(() => {
  let result = [...(store.badges || [])];
  if (searchQuery.value) {
    const keyword = searchQuery.value.toLowerCase();
    result = result.filter((b: any) => 
      b.name.toLowerCase().includes(keyword) || 
      (b.description && b.description.toLowerCase().includes(keyword))
    );
  }

  // Sắp xếp
  if (sortBy.value === "newest") {
    // ID lớn hơn thường là mới tạo hơn
    result.sort((a: any, b: any) => b.badgeId - a.badgeId);
  } else if (sortBy.value === "oldest") {
    result.sort((a: any, b: any) => a.badgeId - b.badgeId);
  } else if (sortBy.value === "az") {
    result.sort((a: any, b: any) => a.name.localeCompare(b.name));
  }

  return result;
});

const paginatedBadges = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredBadges.value.slice(start, end);
});

watch([searchQuery, sortBy], () => {
  currentPage.value = 1;
});

// --- STATE QUẢN LÝ MODAL TRAO TAY ---
const showAwardModal = ref(false);
const awardData = ref({
  userId: null as number | null,
  badgeId: null as number | null,
});

const fetchAffiliatesForDropdown = async () => {
  try {
    // Gọi đúng API bạn vừa tạo ở Backend
    const res: any = await request.get('/admin/gamification/affiliates-dropdown');
    if (res.code === 1000) {
      affiliateList.value = res.result;
    }
  } catch (error) {
    console.error("Lỗi khi tải danh sách nhân viên", error);
  }
};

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
  // 1. Cắt khoảng trắng dư thừa
  const name = formData.value.name.trim();
  const desc = formData.value.description ? formData.value.description.trim() : "";
  const icon = formData.value.iconUrl ? formData.value.iconUrl.trim() : "";

  if (!name || name.length < 2 || name.length > 50) {
    return ElMessage.warning("Tên huy hiệu phải từ 2 đến 50 ký tự!");
  }

  if (/\d/.test(name)) {
    return ElMessage.warning("Tên huy hiệu KHÔNG được chứa chữ số!");
  }

  const specialChars = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?`~]/;
  if (specialChars.test(name)) {
    return ElMessage.warning("Tên huy hiệu KHÔNG được chứa ký tự đặc biệt!");
  }

  const isDuplicate = store.badges.some((b: any) => 
    b.name.trim().toLowerCase() === name.toLowerCase() && 
    b.badgeId !== currentId.value 
  );
  if (isDuplicate) {
    return ElMessage.warning("Tên huy hiệu này đã tồn tại! Vui lòng chọn tên khác.");
  }

  if (!desc || desc.length < 5 || desc.length > 200) {
    return ElMessage.warning("Mô tả điều kiện đạt được phải từ 5 đến 200 ký tự!");
  }

  if (!icon) {
    return ElMessage.warning("Vui lòng nhập Link Ảnh Icon!");
  }
  if (!icon.startsWith("http")) {
    return ElMessage.warning("Link ảnh không hợp lệ! Phải bắt đầu bằng http:// hoặc https://");
  }

  formData.value.name = name;
  formData.value.description = desc;
  formData.value.iconUrl = icon;

  let success = false;
  if (isEdit.value && currentId.value) {
    success = await store.updateBadge(currentId.value, formData.value);
    if(success) ElMessage.success("Cập nhật huy hiệu thành công!");
  } else {
    success = await store.createBadge(formData.value);
    if(success) ElMessage.success("Tạo huy hiệu thành công!");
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
  const uid = Number(awardData.value.userId);
  const bid = Number(awardData.value.badgeId);

  // Validate ID Nhân viên nội bộ (Bắt buộc là số nguyên dương lớn hơn 0)
  if (!uid || isNaN(uid) || uid <= 0 || !Number.isInteger(uid)) {
    return ElMessage.warning("ID Nhân viên nội bộ không hợp lệ (Phải là số nguyên dương)!");
  }
  
  if (!bid) {
    return ElMessage.warning("Vui lòng chọn Huy hiệu để trao!");
  }

  const success = await store.awardBadge(uid, bid);
  
  if (success) {
    ElMessage.success("Đã trao huy hiệu thành công!");
    showAwardModal.value = false;
    // Reset lại form để mở lên lần sau không bị dính số cũ
    awardData.value = { userId: null, badgeId: null }; 
  }
};
// --- GỌI DATA KHI VÀO TRANG ---
onMounted(() => {
  store.fetchBadges();
  fetchAffiliatesForDropdown();
});
</script>
<style scoped>
.lms-admin-page {
  color: #0f172a;
}
.lms-field-label {
  margin-bottom: 8px;
  display: block;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: #64748b;
}
.lms-admin-page :deep(.el-input__wrapper),
.lms-admin-page :deep(.el-select__wrapper),
.lms-admin-page :deep(.el-input-number .el-input__wrapper),
.lms-admin-page :deep(.el-textarea__inner),
.custom-dialog :deep(.el-input__wrapper),
.custom-dialog :deep(.el-select__wrapper),
.custom-quiz-dialog :deep(.el-input__wrapper),
.custom-quiz-dialog :deep(.el-select__wrapper) {
  min-height: 44px;
  border-radius: 14px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
}
.lms-admin-page :deep(.el-input__wrapper:hover),
.lms-admin-page :deep(.el-select__wrapper:hover),
.lms-admin-page :deep(.el-textarea__inner:hover) {
  box-shadow: 0 0 0 1px #a5b4fc inset;
}
.lms-admin-page :deep(.el-table__inner-wrapper::before) {
  display: none;
}
.lms-admin-page :deep(.el-table__header th) {
  background: #f8fafc !important;
  color: #64748b;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}
.lms-admin-page :deep(.el-table__row:hover > td) {
  background: #f8fafc !important;
}
.custom-dialog :deep(.el-dialog),
.custom-quiz-dialog :deep(.el-dialog) {
  overflow: hidden;
  border-radius: 28px;
}
.custom-dialog :deep(.el-dialog__header),
.custom-quiz-dialog :deep(.el-dialog__header) {
  margin-right: 0;
  padding: 22px 28px;
  border-bottom: 1px solid #e2e8f0;
  background: linear-gradient(135deg, #ffffff 0%, #eef2ff 100%);
}
.custom-dialog :deep(.el-dialog__title),
.custom-quiz-dialog :deep(.el-dialog__title) {
  font-weight: 900;
  color: #0f172a;
}
.lesson-drawer :deep(.el-drawer__header),
.path-drawer :deep(.el-drawer__header) {
  margin-bottom: 0;
  padding: 22px 24px;
  border-bottom: 1px solid #e2e8f0;
  font-weight: 900;
  color: #0f172a;
}
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  border-radius: 999px;
  background: #cbd5e1;
}
</style>

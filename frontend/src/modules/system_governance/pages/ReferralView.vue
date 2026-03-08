<!-- frontend/src/modules/system_governance/pages/ReferralView.vue -->
<template>
  <div class="admin-view">
    <div class="page-header">
      <div>
        <h1 class="page-title">Quản lý Giới Thiệu (Referral)</h1>
        <p class="page-subtitle">
          Quản lý chiến dịch, mã giới thiệu và xem báo cáo hiệu quả.
        </p>
      </div>
      <button
        v-if="activeTab === 'campaigns'"
        class="btn btn-primary"
        @click="openCreateModal"
      >
        <span>+ Tạo Chiến Dịch</span>
      </button>
    </div>

    <el-tabs
      v-model="activeTab"
      class="referral-tabs"
      @tab-change="handleTabChange"
    >
      <el-tab-pane label="Chiến dịch" name="campaigns">
        <div class="campaign-grid">
          <div v-if="store.isLoading" class="loading-box">
            Đang tải dữ liệu...
          </div>

          <div
            v-for="camp in store.campaigns"
            :key="camp.id"
            class="campaign-card"
          >
            <div
              class="card-status"
              :class="camp.isActive ? 'active' : 'ended'"
            >
              {{ camp.isActive ? "ĐANG CHẠY" : "DỪNG" }}
            </div>
            <div class="card-body">
              <h3 class="camp-title">{{ camp.name }}</h3>
              <div class="camp-dates">
                <div>📅 {{ formatDate(camp.startAt) }}</div>
                <div>➝ {{ formatDate(camp.endAt) }}</div>
              </div>
              <div class="camp-stats">
                <div class="stat">
                  <strong>--</strong> <small>Tham gia</small>
                </div>
              </div>
            </div>
            <div class="card-actions">
              <button
                class="btn btn-secondary btn-sm"
                @click="openEditModal(camp)"
              >
                ✏️ Sửa
              </button>
              <button class="btn btn-danger btn-sm" @click="handleDelete(camp)">
                🗑️ Xóa
              </button>
            </div>
          </div>

          <div
            v-if="
              !store.isLoading &&
              (!store.campaigns || store.campaigns.length === 0)
            "
            class="empty-card"
          >
            <p>Chưa có chiến dịch nào.</p>
            <button class="btn btn-secondary" @click="openCreateModal">
              Tạo ngay
            </button>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="Mã Giới Thiệu" name="codes">
        <el-card shadow="never">
          <div class="filter-bar">
            <el-input
              v-model="codeSearch"
              placeholder="Tìm theo mã code hoặc email..."
              style="width: 300px"
              clearable
              @clear="fetchCodes"
              @keyup.enter="fetchCodes"
            >
              <template #append
                ><el-button @click="fetchCodes">Tìm</el-button></template
              >
            </el-input>
          </div>

          <el-table
            :data="store.referralCodes"
            style="width: 100%"
            v-loading="store.isLoading"
            stripe
          >
            <el-table-column prop="code" label="Mã Code" width="150">
              <template #default="{ row }">
                <el-tag effect="dark" type="success">{{ row.code }}</el-tag>
              </template>
            </el-table-column>

            <el-table-column prop="ownerEmail" label="Chủ sở hữu" />

            <el-table-column
              prop="usageCount"
              label="Lượt dùng"
              width="120"
              align="center"
            >
              <template #default="{ row }">
                <el-badge
                  :value="row.usageCount"
                  :max="99"
                  class="item"
                  type="primary"
                />
              </template>
            </el-table-column>

            <el-table-column label="Trạng thái" width="150" align="center">
              <template #default="{ row }">
                <el-switch
                  v-model="row.isActive"
                  active-text="Bật"
                  inactive-text="Tắt"
                  inline-prompt
                  style="
                    --el-switch-on-color: #13ce66;
                    --el-switch-off-color: #ff4949;
                  "
                  @change="handleToggleCode(row)"
                />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="Báo cáo & Thống kê" name="reports">
        <div class="report-dashboard">
          <div class="stats-row">
            <el-card shadow="hover" class="stat-card">
              <div class="stat-title">Tổng Doanh Thu</div>
              <div class="stat-value text-green">
                {{ formatCurrency(store.revenueStats?.totalRevenue) }}
              </div>
              <div class="stat-desc">Từ nguồn giới thiệu</div>
            </el-card>
            <el-card shadow="hover" class="stat-card">
              <div class="stat-title">Tỷ lệ chuyển đổi</div>
              <div class="stat-value text-blue">
                {{ store.revenueStats?.conversionRate }}%
              </div>
              <div class="stat-desc">Click thành đơn hàng</div>
            </el-card>
            <el-card shadow="hover" class="stat-card">
              <div class="stat-title">Hoa hồng ước tính</div>
              <div class="stat-value text-orange">
                {{ formatCurrency(store.revenueStats?.totalCommission) }}
              </div>
              <div class="stat-desc">Chi trả cho Partners</div>
            </el-card>
          </div>

          <el-card shadow="never" class="mt-4">
            <template #header>
              <div class="card-header">🏆 Top 10 Người Giới Thiệu Xuất Sắc</div>
            </template>
            <el-table :data="store.topReferrers" stripe border>
              <el-table-column
                type="index"
                label="#"
                width="60"
                align="center"
              />
              <el-table-column prop="fullName" label="Họ tên Partner" />
              <el-table-column
                prop="totalReferred"
                label="Khách giới thiệu"
                align="center"
                width="150"
              />
              <el-table-column
                prop="totalCommission"
                label="Hoa hồng kiếm được"
                align="right"
                width="200"
              >
                <template #default="{ row }">
                  <span style="color: #16a34a; font-weight: 600">
                    {{ formatCurrency(row.totalCommission) }}
                  </span>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog
      v-model="showModal"
      :title="isEditMode ? 'Cập nhật Chiến dịch' : 'Tạo Chiến dịch mới'"
      width="500px"
      align-center
    >
      <el-form label-position="top">
        <el-form-item label="Tên chiến dịch" required>
          <el-input v-model="form.name" placeholder="Ví dụ: Mùa Hè Rực Lửa" />
        </el-form-item>

        <el-form-item label="Thời gian áp dụng" required>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="Đến"
            start-placeholder="Bắt đầu"
            end-placeholder="Kết thúc"
            style="width: 100%"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>

        <el-form-item label="Mô tả">
          <el-input type="textarea" v-model="form.description" :rows="3" />
        </el-form-item>

        <el-form-item label="Trạng thái">
          <el-switch
            v-model="form.isActive"
            active-text="Kích hoạt"
            inactive-text="Tạm dừng"
            style="
              --el-switch-on-color: #13ce66;

              --el-switch-off-color: #ff4949;
            "
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showModal = false">Hủy</el-button>

          <el-button
            type="primary"
            @click="handleSubmit"
            :loading="isSubmitting"
          >
            {{ isEditMode ? "Lưu thay đổi" : "Tạo mới" }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, reactive } from "vue";
import { useSuperAdminStore } from "@/modules/system_governance/stores/super-admin.store";
import { ElMessage, ElMessageBox } from "element-plus";

const store = useSuperAdminStore();
const activeTab = ref("campaigns");

// 2. THÊM ĐỊNH NGHĨA KIỂU DỮ LIỆU (INTERFACE)
interface Campaign {
  id: number;
  name: string;
  description?: string;
  isActive: boolean;
  startAt: string | Date;
  endAt: string | Date;
}

// --- STATE: Campaign ---
const showModal = ref(false);
const isEditMode = ref(false);
const isSubmitting = ref(false);
const dateRange = ref<any>([]);
const form = reactive({ id: 0, name: "", description: "", isActive: true });

// --- STATE: Code ---
const codeSearch = ref("");

onMounted(() => {
  store.fetchCampaigns();
});

// Xử lý chuyển Tab
const handleTabChange = (tabName: string) => {
  if (tabName === "codes") fetchCodes();
  else if (tabName === "reports") {
    store.fetchTopReferrers();
    store.fetchRevenueSummary();
  }
};

// --- LOGIC REFERRAL CODES ---
const fetchCodes = () => store.fetchReferralCodes(codeSearch.value);

const handleToggleCode = async (row: any) => {
  try {
    await store.toggleReferralCode(row.id);
    ElMessage.success(`Đã cập nhật trạng thái mã ${row.code}`);
  } catch (e) {
    row.isActive = !row.isActive; // Revert switch nếu lỗi
    ElMessage.error("Lỗi cập nhật");
  }
};

// --- LOGIC CAMPAIGNS ---
const openCreateModal = () => {
  isEditMode.value = false;
  form.name = "";
  form.description = "";
  form.isActive = true;
  dateRange.value = [];
  showModal.value = true;
};

const openEditModal = (camp: Campaign) => {
  isEditMode.value = true;
  form.id = camp.id;
  form.name = camp.name;
  form.description = camp.description || "";
  form.isActive = camp.isActive;
  dateRange.value = [camp.startAt, camp.endAt];
  showModal.value = true;
};

const handleDelete = async (camp: Campaign) => {
  try {
    await ElMessageBox.confirm(`Xóa chiến dịch "${camp.name}"?`, "Cảnh báo", {
      confirmButtonText: "Xóa",
      type: "warning",
    });
    await store.deleteCampaign(camp.id);
    ElMessage.success("Đã xóa");
    store.fetchCampaigns();
  } catch (e) {
    if (e !== "cancel") ElMessage.error("Lỗi xóa");
  }
};

const handleSubmit = async () => {
  if (!form.name || !dateRange.value || dateRange.value.length < 2) {
    ElMessage.warning("Vui lòng nhập đủ thông tin");
    return;
  }
  isSubmitting.value = true;
  const payload = {
    name: form.name,
    description: form.description || "",
    startAt: dateRange.value[0],
    endAt: dateRange.value[1],
    isActive: form.isActive,
  };

  try {
    if (isEditMode.value) {
      await store.updateCampaign(form.id, payload);
      ElMessage.success("Cập nhật thành công");
    } else {
      await store.createCampaign(payload);
      ElMessage.success("Tạo mới thành công");
    }
    showModal.value = false;
    store.fetchCampaigns();
  } catch (e: any) {
    ElMessage.error("Có lỗi xảy ra");
  } finally {
    isSubmitting.value = false;
  }
};

// --- UTILS ---
const formatDate = (d: string) =>
  d ? new Date(d).toLocaleDateString("vi-VN") : "---";
const formatCurrency = (val: number | undefined) => {
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(val || 0);
};
</script>

<style scoped>
.admin-view {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}
.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}
.page-subtitle {
  color: #64748b;
  font-size: 14px;
  margin: 5px 0 0;
}

/* --- GRID SYSTEM --- */
.campaign-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
  padding-bottom: 40px;
}

/* --- CARD DESIGN --- */
.campaign-card {
  background: white;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.02);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  height: 100%; /* Để các card bằng nhau */
}

.campaign-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 20px -5px rgba(0, 0, 0, 0.1);
  border-color: #3b82f6;
}

/* BADGE TRẠNG THÁI */
.card-status {
  position: absolute;
  top: 12px;
  right: 12px;
  font-size: 10px;
  font-weight: 800;
  padding: 4px 10px;
  border-radius: 20px;
  letter-spacing: 0.5px;
  text-transform: uppercase;
  z-index: 2;
}
.card-status.active {
  background: #dcfce7;
  color: #166534;
}
.card-status.ended {
  background: #f1f5f9;
  color: #94a3b8;
}

/* BODY */
.card-body {
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.camp-title {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 12px 0;
  padding-right: 70px; /* Tránh đè badge */
  line-height: 1.4;
}

/* NGÀY THÁNG (Nằm ngang, đẹp) */
.camp-dates {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #64748b;
  background: #f8fafc;
  padding: 6px 10px;
  border-radius: 6px;
  margin-bottom: 12px;
  width: fit-content;
}

/* THỐNG KÊ (Gọn gàng) */
.camp-stats {
  margin-top: auto; /* Đẩy xuống dưới cùng body */
  display: flex;
  gap: 15px;
  border-top: 1px dashed #e2e8f0;
  padding-top: 12px;
}
.stat {
  display: flex;
  flex-direction: column;
}
.stat strong {
  font-size: 14px;
  color: #334155;
  font-weight: 700;
}
.stat small {
  font-size: 10px;
  color: #94a3b8;
  text-transform: uppercase;
}

/* ACTIONS FOOTER */
.card-actions {
  padding: 12px 16px;
  background: #f8fafc;
  border-top: 1px solid #e2e8f0;
  display: flex;
  gap: 8px;
}

/* BUTTONS */
.btn {
  padding: 8px 16px;
  border-radius: 6px;
  font-weight: 600;
  cursor: pointer;
  border: none;
  font-size: 13px;
  transition: 0.2s;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.btn-primary {
  background: #3b82f6;
  color: white;
}
.btn-secondary {
  background: #fff;
  border: 1px solid #e2e8f0;
  color: #475569;
}
.btn-secondary:hover {
  background: #f1f5f9;
  color: #3b82f6;
  border-color: #3b82f6;
}
.btn-danger {
  background: #fee2e2;
  color: #dc2626;
  border: 1px solid #fecaca;
}
.btn-danger:hover {
  background: #fecaca;
}
.btn-sm {
  padding: 6px 12px;
  font-size: 12px;
  flex: 1;
}

/* TAB & DASHBOARD STYLES */
.referral-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: #e2e8f0;
}
.filter-bar {
  margin-bottom: 20px;
  display: flex;
  justify-content: flex-end;
}
.mt-4 {
  margin-top: 24px;
}
.stats-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  margin-bottom: 24px;
}
.stat-card {
  text-align: center;
  padding: 10px 0;
}
.stat-title {
  color: #64748b;
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
}
.stat-value {
  font-size: 24px;
  font-weight: 800;
  margin: 8px 0;
}
.text-green {
  color: #10b981;
}
.text-blue {
  color: #3b82f6;
}
.text-orange {
  color: #f59e0b;
}
.stat-desc {
  font-size: 12px;
  color: #94a3b8;
}
.loading-box,
.empty-card {
  grid-column: 1 / -1;
  padding: 40px;
  text-align: center;
  color: #64748b;
  border: 1px dashed #e2e8f0;
  border-radius: 12px;
}
</style>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { useReferralStore } from "@/modules/referral/stores/referral.service";
import { storeToRefs } from "pinia";
import { useRouter, useRoute } from "vue-router"; // Thêm useRoute ở đây
import {
  User as UserIcon,
  SwitchButton,
  Monitor,
  Setting,
  CaretBottom,
  CopyDocument,
  Select,
  Medal,
  Present,
  Wallet,
  Trophy,
  Grid, // Thêm icon Grid cho nút chuyển trang
} from "@element-plus/icons-vue";

const authStore = useAuthStore();
const router = useRouter();
const route = useRoute(); // Khởi tạo useRoute

// --- STATE QUẢN LÝ USER ---
const userAvatar = computed(() => authStore.user?.profile?.avatar || "");
const userName = computed(() => authStore.user?.fullName || "Người dùng");
const userRoles = computed(() => authStore.user?.roles || []);
// --- LOGIC ĐIỀU HƯỚNG BÁO CÁO KPI (REFERRAL) ---
// Danh sách các role thuộc khối Office/Portal cần xem referral
const portalReferralRoles = [
  "OFFICE_ADMIN",
  "OFFICE_STAFF",
  "ADMIN",
  "NHAN_VIEN_1",
];
const hasPortalReferral = computed(() =>
  userRoles.value.some((r) => portalReferralRoles.includes(r)),
);

// Có hiển thị nút Xem báo cáo KPI hay không? (Chỉ Giảng viên hoặc Khối Office, loại trừ Super Admin thuần)
const showReferralAction = computed(
  () => isInstructor.value || hasPortalReferral.value,
);

// Lấy link động dựa vào role
const referralReportRoute = computed(() => {
  if (isInstructor.value) return "/instructor/my-referral";
  if (hasPortalReferral.value) return "/portal/my-referral";
  return "";
});

const isInstructor = computed(() => userRoles.value.includes("INSTRUCTOR"));
const isStudent = computed(() => userRoles.value.includes("STUDENT"));

const profileRoute = computed(() => {
  if (isInstructor.value) return "/instructor/profile";
  if (isStudent.value) return "/enrollment/profile";
  return "/admin/profile";
});

// --- LOGIC XỬ LÝ ĐIỀU HƯỚNG ---
const showLearningBtn = computed(() => isInstructor.value || isStudent.value);
const learningRoute = computed(() => {
  if (isInstructor.value) return "/instructor/schedule"; // Giảng viên -> Lịch dạy
  return "/enrollment/my-learning"; // Học viên -> My Learning
});

// 🔥 Bổ sung điều kiện hiển thị nút Ví Tín Dụng
const showWalletBtn = computed(() => isStudent.value);

// --- LOGIC CHUYỂN ĐỔI PORTAL & ADMIN ---
const targetRoles = ["OFFICE_ADMIN", "OFFICE_STAFF", "NHAN_VIEN_1"];
const hasPortalAccess = computed(() =>
  userRoles.value.some((r) => targetRoles.includes(r)),
);
const isInPortal = computed(() => route.path.startsWith("/portal"));

// Tự động đổi tên và link dựa trên vị trí hiện hành
const portalSwitchLabel = computed(() =>
  isInPortal.value ? "Về Trang Quản trị" : "Vào LMS Portal",
);
const portalSwitchRoute = computed(() =>
  isInPortal.value ? "/admin/dashboard" : "/portal/dashboard",
);

// --- STATE REFERRAL WIDGET ---
const referralStore = useReferralStore();
const { dashboardData } = storeToRefs(referralStore);
const isCopied = ref(false);

onMounted(() => {
  referralStore.fetchDashboard();
});

const copyCode = () => {
  if (dashboardData.value?.myCode) {
    navigator.clipboard.writeText(dashboardData.value.myCode);
    isCopied.value = true;
    setTimeout(() => (isCopied.value = false), 2000);
  }
};

const formatReward = (val: number) => {
  if (isInstructor.value) return `+${val || 0} pt`;
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(val || 0);
};

const handleCommand = async (command: string) => {
  if (command === "logout") {
    await authStore.logout();
    router.push("/auth/login");
  } else {
    router.push(command);
  }
};
</script>

<template>
  <el-dropdown trigger="click" @command="handleCommand" placement="bottom-end">
    <div class="user-trigger">
      <el-avatar
        :size="38"
        :src="userAvatar"
        class="avatar-border bg-gradient-to-tr from-blue-500 to-indigo-500 text-white font-bold transition-transform hover:scale-105"
      >
        {{ !userAvatar ? userName.charAt(0).toUpperCase() : "" }}
      </el-avatar>
    </div>

    <template #dropdown>
      <el-dropdown-menu class="custom-dropdown">
        <div class="dropdown-user-header">
          <p class="header-name">{{ userName }}</p>
          <p class="header-email">{{ authStore.user?.email }}</p>
        </div>

        <div class="referral-widget" v-if="dashboardData">
          <div class="rw-header">
            <span class="rw-title">
              <el-icon
                class="rw-icon"
                :class="isInstructor ? 'text-indigo-600' : 'text-orange-500'"
              >
                <Medal v-if="isInstructor" /> <Present v-else />
              </el-icon>
              {{ isInstructor ? "Mã Giảng viên" : "Giới thiệu & Nhận quà" }}
            </span>
          </div>

          <div
            class="rw-body"
            @click="copyCode"
            :class="isCopied ? 'copied' : ''"
          >
            <span class="rw-code">{{ dashboardData.myCode }}</span>
            <el-icon class="rw-copy"
              ><Select v-if="isCopied" /><CopyDocument v-else
            /></el-icon>
          </div>

          <div class="rw-footer">
            <span class="rw-label">{{
              isInstructor ? "Điểm uy tín:" : "Tổng thưởng:"
            }}</span>
            <span
              class="rw-value"
              :class="isInstructor ? 'text-indigo-700' : 'text-green-600'"
            >
              {{ formatReward(dashboardData.totalEarned) }}
            </span>
          </div>

          <div
            class="rw-action"
            v-if="showReferralAction"
            @click="handleCommand(referralReportRoute)"
          >
            Xem báo cáo KPI chi tiết &rarr;
          </div>
        </div>

        <div class="dropdown-actions">
          <el-dropdown-item :command="profileRoute" :icon="UserIcon"
            >Hồ sơ cá nhân</el-dropdown-item
          >

          <el-dropdown-item
            v-if="showLearningBtn"
            :command="learningRoute"
            :icon="Monitor"
            >Lớp học của tôi</el-dropdown-item
          >

          <el-dropdown-item
            v-if="isStudent"
            command="/disc/my-results"
            :icon="Trophy"
            >Kết quả của tôi</el-dropdown-item
          >

          <el-dropdown-item
            v-if="showWalletBtn"
            command="/wallet"
            :icon="Wallet"
            >Ví tín dụng</el-dropdown-item
          >

          <!-- NÚT CHUYỂN ĐỔI PORTAL ĐƯỢC THÊM VÀO ĐÂY -->
          <el-dropdown-item
            v-if="hasPortalAccess"
            divided
            :command="portalSwitchRoute"
            :icon="Grid"
          >
            {{ portalSwitchLabel }}
          </el-dropdown-item>
          <el-dropdown-item
            divided
            command="logout"
            class="logout-btn"
            :icon="SwitchButton"
          >
            Đăng xuất
          </el-dropdown-item>
        </div>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<style scoped>
/* Code style giữ nguyên như cũ, không thay đổi */
.user-trigger {
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 50%;
  transition: all 0.3s;
  outline: none;
}
.user-trigger:hover {
  opacity: 0.85;
}
.avatar-border {
  border: 2px solid #fff;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.custom-dropdown {
  min-width: 260px;
  padding: 0;
  border-radius: 12px;
  overflow: hidden;
}

.dropdown-user-header {
  padding: 16px 20px 12px;
  background: var(--el-bg-color);
}
.header-name {
  font-weight: 800;
  margin-bottom: 2px;
  font-size: 15px;
  color: var(--el-text-color-primary);
}
.header-email {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

/* --- STYLE DÀNH RIÊNG CHO REFERRAL WIDGET --- */
.referral-widget {
  margin: 0 12px 12px;
  background: linear-gradient(145deg, #f8fafc, #f1f5f9);
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  overflow: hidden;
}
.rw-header {
  padding: 10px 12px 6px;
}
.rw-title {
  font-size: 11px;
  font-weight: 800;
  text-transform: uppercase;
  color: #64748b;
  display: flex;
  align-items: center;
  gap: 6px;
  letter-spacing: 0.5px;
}
.rw-icon {
  font-size: 14px;
}
.rw-body {
  margin: 0 12px;
  background: white;
  border: 1px dashed #cbd5e1;
  border-radius: 6px;
  padding: 8px 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  transition: all 0.2s;
}
.rw-body:hover {
  border-color: #3b82f6;
  background: #eff6ff;
}
.rw-body.copied {
  background: #dcfce7;
  border-color: #22c55e;
  color: #166534;
}
.rw-code {
  font-family: monospace;
  font-weight: 800;
  font-size: 16px;
  letter-spacing: 1px;
  color: #1e293b;
}
.rw-copy {
  color: #94a3b8;
}
.rw-body.copied .rw-code,
.rw-body.copied .rw-copy {
  color: #166534;
}

.rw-footer {
  padding: 8px 12px 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.rw-label {
  font-size: 12px;
  color: #64748b;
  font-weight: 500;
}
.rw-value {
  font-size: 14px;
  font-weight: 800;
}

.rw-action {
  text-align: center;
  font-size: 11px;
  font-weight: 700;
  color: #3b82f6;
  padding: 8px;
  background: #eff6ff;
  border-top: 1px solid #e0e7ff;
  cursor: pointer;
}
.rw-action:hover {
  background: #dbeafe;
}

/* --- MENU CHUNG --- */
.dropdown-actions {
  padding: 4px;
}
:deep(.el-dropdown-menu__item) {
  border-radius: 6px;
  margin: 2px 4px;
  padding: 8px 16px;
  font-weight: 500;
}
.logout-btn {
  color: var(--el-color-danger) !important;
  font-weight: 600;
}
.logout-btn:hover {
  background-color: var(--el-color-danger-light-9) !important;
}

/* Bỏ outline khi click vào dropdown trigger */
:deep(.el-tooltip__trigger:focus-visible) {
  outline: none;
}
</style>

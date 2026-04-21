<template>
  <div class="min-h-screen bg-gradient-to-br from-[#eefbff] via-white to-[#fff7ed] px-4 py-8 sm:px-6 lg:px-8">
    <div class="mx-auto max-w-6xl">
      <section class="overflow-hidden rounded-[36px] border border-slate-100 bg-white shadow-xl shadow-blue-100/50">
        <div class="px-6 py-8 sm:px-10 lg:px-12">
          <div class="flex flex-col gap-8 lg:flex-row lg:items-center lg:justify-between">
            <div class="flex flex-col items-center gap-6 text-center sm:flex-row sm:text-left">
              <button
                type="button"
                class="group relative h-32 w-32 shrink-0 overflow-hidden rounded-full border-4 border-white bg-white shadow-xl"
                @click="triggerFileInput"
              >
                <el-avatar
                  :size="128"
                  :src="previewAvatar || user?.avatar || user?.profile?.avatar || displayAvatarUrl"
                  class="!h-full !w-full"
                />
                <span class="absolute inset-0 flex items-center justify-center bg-slate-950/45 text-white opacity-0 transition group-hover:opacity-100">
                  <el-icon class="text-3xl"><Camera /></el-icon>
                </span>
                <span
                  v-if="!previewAvatar"
                  class="absolute bottom-3 right-3 h-4 w-4 rounded-full border-2 border-white bg-emerald-500"
                ></span>
              </button>

              <input
                type="file"
                ref="fileInput"
                class="hidden"
                accept="image/*"
                @change="handleFileChange"
              />

              <div>
                <p class="mb-3 text-xs font-black uppercase tracking-[0.35em] text-blue-500">Hồ sơ quản trị</p>
                <h1 class="text-4xl font-black leading-tight tracking-tight text-slate-900 sm:text-5xl">
                  {{ user?.fullName || "Quản trị viên" }}
                </h1>
                <p class="mt-3 break-all text-sm font-semibold text-slate-500 sm:text-base">{{ user?.email }}</p>

                <div class="mt-5 flex flex-wrap items-center justify-center gap-2 sm:justify-start">
                  <span
                    v-for="role in user?.roles"
                    :key="role"
                    :class="[
                      'rounded-full px-4 py-1.5 text-xs font-black uppercase tracking-wide',
                      getRoleStyle(role)
                    ]"
                  >
                    {{ getRoleName(role) }}
                  </span>

                  <span
                    class="rounded-full px-4 py-1.5 text-xs font-black uppercase tracking-wide"
                    :class="
                      user?.status === 'ACTIVE' || user?.status === 'active'
                        ? 'bg-emerald-50 text-emerald-600'
                        : 'bg-slate-100 text-slate-500'
                    "
                  >
                    {{ user?.status || "ACTIVE" }}
                  </span>
                </div>
              </div>
            </div>

            <div class="grid gap-3 sm:grid-cols-2 lg:min-w-[430px]">
              <BaseButton
                v-if="!isSocialUser"
                variant="outline"
                class="!h-auto min-w-[190px] justify-center whitespace-nowrap !rounded-2xl border-orange-200 px-5 py-3 font-bold text-orange-600 hover:bg-orange-50"
                @click="goToChangePassword"
              >
                <el-icon class="mr-2"><Lock /></el-icon>
                Đổi mật khẩu
              </BaseButton>

              <div
                v-else
                class="flex min-w-[190px] cursor-help select-none items-center justify-center gap-2 rounded-2xl border border-blue-100 bg-blue-50 px-5 py-3 text-sm font-bold text-blue-600"
                title="Tài khoản liên kết Google không cần mật khẩu. Hãy quản lý bảo mật tại tài khoản Google của bạn."
              >
                <svg class="h-4 w-4 shrink-0" viewBox="0 0 24 24">
                  <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z" />
                  <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z" />
                  <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.26.81-.58z" />
                  <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z" />
                </svg>
                <span class="whitespace-nowrap">Đã liên kết Google</span>
              </div>

              <BaseButton
                variant="outline"
                class="!h-auto min-w-[190px] justify-center whitespace-nowrap !rounded-2xl border-orange-200 px-5 py-3 font-bold text-orange-600 hover:bg-orange-50"
                @click="handleLogoutOtherDevices"
              >
                <el-icon class="mr-2"><Monitor /></el-icon>
                Đăng xuất thiết bị khác
              </BaseButton>

              <BaseButton
                variant="outline"
                class="!h-auto min-w-[190px] justify-center whitespace-nowrap !rounded-2xl border-blue-200 px-5 py-3 font-bold text-blue-600 hover:bg-blue-50"
                @click="handleUpdateInfo"
              >
                <el-icon class="mr-2"><Edit /></el-icon>
                Cập nhật thông tin
              </BaseButton>
            </div>
          </div>
        </div>
      </section>

      <section class="mt-6 grid gap-6 lg:grid-cols-[1fr_380px]">
        <div class="rounded-[32px] border border-slate-100 bg-white p-6 shadow-lg shadow-blue-100/40 sm:p-7">
          <div class="mb-6 flex items-center justify-between gap-4">
            <div>
              <p class="text-xs font-black uppercase tracking-[0.24em] text-blue-500">Tài khoản</p>
              <h2 class="mt-2 whitespace-nowrap text-2xl font-black text-slate-900">Thông tin cá nhân</h2>
            </div>
            <div class="flex h-12 w-12 items-center justify-center rounded-2xl bg-blue-50 text-blue-600">
              <el-icon class="text-2xl"><User /></el-icon>
            </div>
          </div>

          <div class="grid gap-4 sm:grid-cols-2">
            <div class="rounded-2xl bg-slate-50 p-4">
              <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Số điện thoại</p>
              <p class="mt-1 font-black text-slate-800">{{ user?.profile?.phone || "Chưa cập nhật" }}</p>
            </div>

            <div v-if="authStore.isStudent" class="rounded-2xl bg-slate-50 p-4">
              <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Mã sinh viên</p>
              <p class="mt-1 font-black text-slate-800">{{ user?.profile?.studentCode || "N/A" }}</p>
            </div>

            <div v-if="authStore.isInstructor" class="rounded-2xl bg-slate-50 p-4">
              <p class="text-xs font-bold uppercase tracking-wider text-slate-400">CV/Portfolio</p>
              <a
                v-if="user?.profile?.cvUrl"
                :href="user?.profile?.cvUrl"
                target="_blank"
                class="mt-1 block truncate font-black text-blue-600 hover:underline"
              >
                Xem liên kết
              </a>
              <p v-else class="mt-1 font-black text-slate-400">Chưa cập nhật</p>
            </div>

            <div class="rounded-2xl bg-slate-50 p-4">
              <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Loại tài khoản</p>
              <p class="mt-1 font-black text-slate-800">{{ isSocialUser ? "Google" : "Mật khẩu hệ thống" }}</p>
            </div>
          </div>
        </div>

        <div class="rounded-[32px] border border-slate-100 bg-white p-6 shadow-lg shadow-cyan-100/40 sm:p-7">
          <div v-if="authStore.isInstructor" class="h-full rounded-[26px] p-5" :class="statusStyles.bg">
            <div class="flex items-start gap-4">
              <el-icon :class="['mt-1 text-3xl', statusStyles.text]">
                <component :is="statusStyles.icon" />
              </el-icon>
              <div>
                <p class="text-xs font-black uppercase tracking-[0.22em] text-slate-400">Trạng thái hồ sơ</p>
                <h3 :class="['mt-2 text-xl font-black', statusStyles.text]">Hồ sơ: {{ user?.applicationStatus }}</h3>
                <p class="mt-2 text-sm font-medium leading-6 text-slate-600">{{ statusStyles.desc }}</p>
              </div>
            </div>
          </div>

          <div v-else-if="authStore.isStudent" class="flex h-full min-h-[170px] items-center justify-center rounded-[26px] border border-dashed border-blue-100 bg-blue-50/50 p-6 text-center">
            <div>
              <el-icon class="mb-3 text-4xl text-blue-500"><Trophy /></el-icon>
              <p class="font-bold text-slate-600">Thống kê khóa học sẽ hiển thị ở đây</p>
            </div>
          </div>

          <div v-else class="h-full rounded-[26px] bg-slate-50 p-5">
            <p class="text-xs font-black uppercase tracking-[0.22em] text-blue-500">Quyền quản trị</p>
            <h3 class="mt-3 text-xl font-black text-slate-900">Sẵn sàng quản lý hệ thống</h3>
            <p class="mt-3 text-sm font-medium leading-6 text-slate-600">
              Tài khoản của bạn đang có quyền truy cập khu vực quản trị. Hãy giữ thông tin bảo mật luôn được cập nhật.
            </p>
          </div>
        </div>
      </section>

      <section class="mt-6 rounded-[32px] border border-slate-100 bg-white p-6 shadow-lg shadow-orange-100/40 sm:p-7">
        <div class="mb-6 flex items-center justify-between gap-4">
          <div>
            <p class="text-xs font-black uppercase tracking-[0.24em] text-orange-500">Bảo mật</p>
            <h2 class="mt-2 text-2xl font-black text-slate-900">Thông tin hệ thống</h2>
          </div>
          <div class="flex h-12 w-12 items-center justify-center rounded-2xl bg-orange-50 text-orange-600">
            <el-icon class="text-2xl"><Key /></el-icon>
          </div>
        </div>

        <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <div class="rounded-2xl bg-slate-50 p-4">
            <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Lần đăng nhập cuối</p>
            <p class="mt-2 font-black leading-6 text-slate-800">{{ formatDate(user?.lastLoginAt) }}</p>
          </div>
          <div class="rounded-2xl bg-slate-50 p-4">
            <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Đổi mật khẩu gần nhất</p>
            <p class="mt-2 font-black leading-6 text-slate-800">{{ formatDate(user?.passwordSetAt) }}</p>
          </div>
          <div class="rounded-2xl bg-slate-50 p-4">
            <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Ngày tạo tài khoản</p>
            <p class="mt-2 font-black leading-6 text-slate-800">{{ formatDate(user?.createdAt) }}</p>
          </div>
          <div class="rounded-2xl bg-slate-50 p-4">
            <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Yêu cầu đổi mật khẩu</p>
            <p
              class="mt-2 font-black"
              :class="user?.mustChangePassword ? 'text-red-600' : 'text-emerald-600'"
            >
              {{ user?.mustChangePassword ? "Có, cần đổi ngay" : "Không" }}
            </p>
          </div>
        </div>
      </section>

      <el-dialog v-model="showEditModal" width="560px" destroy-on-close class="profile-admin-dialog">
        <template #header>
          <div>
            <p class="text-xs font-black uppercase tracking-[0.24em] text-blue-500">Cập nhật hồ sơ</p>
            <h3 class="mt-2 text-2xl font-black text-slate-900">Thông tin cá nhân</h3>
          </div>
        </template>

        <div class="space-y-5 pt-2">
          <div class="flex flex-col items-center rounded-[26px] bg-slate-50 p-6">
            <button
              type="button"
              class="group relative h-28 w-28 overflow-hidden rounded-full border-4 border-white bg-white shadow-xl"
              @click="triggerFileInput"
            >
              <img
                :src="previewAvatar || user?.avatar || user?.profile?.avatar || displayAvatarUrl"
                class="h-full w-full object-cover"
              />
              <span class="absolute inset-0 flex items-center justify-center bg-slate-950/45 text-white opacity-0 transition group-hover:opacity-100">
                <el-icon class="text-2xl"><Camera /></el-icon>
              </span>
            </button>
            <p v-if="errors.avatar" class="mt-2 text-xs font-medium text-red-500">{{ errors.avatar }}</p>
            <p v-else class="mt-2 text-xs font-bold uppercase tracking-wider text-slate-400">Click vào ảnh để thay đổi</p>
          </div>

          <div>
            <label class="mb-2 block text-sm font-black text-slate-700">
              Họ và tên <span class="text-red-500">*</span>
            </label>
            <el-input
              v-model="editForm.fullName"
              @input="validateField('fullName')"
              placeholder="Nhập họ và tên của bạn"
              size="large"
              :class="{ '!border-red-500': errors.fullName }"
            />
            <p v-if="errors.fullName" class="mt-1 text-xs font-medium text-red-500">{{ errors.fullName }}</p>
          </div>

          <div>
            <label class="mb-2 block text-sm font-black text-slate-700">Số điện thoại</label>
            <el-input
              v-model="editForm.phone"
              @input="validateField('phone')"
              placeholder="VD: 0912345678"
              size="large"
              :class="{ '!border-red-500': errors.phone }"
            />
            <p v-if="errors.phone" class="mt-1 text-xs font-medium text-red-500">{{ errors.phone }}</p>
          </div>
        </div>

        <template #footer>
          <div class="flex justify-end gap-3">
            <el-button @click="showEditModal = false" class="!rounded-2xl px-5">Hủy</el-button>
            <el-button type="primary" :loading="isSubmittingInfo" @click="submitUpdateInfo" class="!rounded-2xl px-6">
              Lưu thay đổi
            </el-button>
          </div>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import {
Lock, User, CircleCheck ,Warning, Clock, Trophy, Monitor, Key, Camera, Check, Close, Edit
} from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
import request from "@/shared/services/request"; // Thêm request để gọi API logout thiết bị khác
import { uploadService } from "@/modules/Profiles_roles/services/upload.service";
import { UserService } from "@/modules/Profiles_roles/services/user.service";

const router = useRouter();
const authStore = useAuthStore();
const user = computed<any>(() => authStore.user);
const fileInput = ref<HTMLInputElement | null>(null);
const previewAvatar = ref<string | null>(null);
const selectedFile = ref<File | null>(null);
const isSavingAvatar = ref(false);
const showEditModal = ref(false);
const errors = reactive({ fullName: "", phone: "", avatar: "" });
const isSubmittingInfo = ref(false);
const editForm = reactive({
  fullName: "",
  phone: "",
});

const triggerFileInput = () => {
  fileInput.value?.click();
};
const displayAvatarUrl = computed(() => {
  return `https://ui-avatars.com/api/?name=${encodeURIComponent(user.value?.fullName || "User")}&background=random&color=fff`;
});

// Thêm hàm này để tự động chuyển hướng dựa trên Role
const goToChangePassword = () => {
  router.push({ name: "admin-change-password" });
};

// Format ngày tháng từ GenericProfile
const formatDate = (dateStr: string | undefined) => {
  if (!dateStr) return "Chưa có thông tin";
  return new Date(dateStr).toLocaleString("vi-VN");
};

const handleFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement;
  if (target.files && target.files[0]) {
    const file = target.files[0];
    const isImage = file.type.startsWith("image/");
    const isLt5M = file.size / 1024 / 1024 < 5;

    if (!isImage) {
      errors.avatar = "Vui lòng chọn file định dạng ảnh!";
      return;
    }
    if (!isLt5M) {
      errors.avatar = "Kích thước ảnh tối đa là 5MB!";
      return;
    }

    errors.avatar = ""; // Xóa lỗi nếu có
    selectedFile.value = file;
    previewAvatar.value = URL.createObjectURL(file); 
  }
};

const validateField = (field: string) => {
  if (field === 'fullName') {
    const nameRegex = /^[a-zA-ZÀ-ỹ\s]+$/;
    if (!editForm.fullName.trim()) errors.fullName = "Họ và tên không được để trống";
    else if (editForm.fullName.trim().length < 2) errors.fullName = "Họ tên phải từ 2 ký tự trở lên";
    else if (editForm.fullName.trim().length > 50) errors.fullName = "Họ tên không được quá 50 ký tự";
    else if (!nameRegex.test(editForm.fullName)) errors.fullName = "Họ tên không được chứa số hay ký tự đặc biệt";
    else errors.fullName = "";
  }
  
  if (field === 'phone') {
    const phoneRegex = /^(0|84)(3|5|7|8|9)([0-9]{8})$/;
    // Cho phép để trống, nhưng nếu đã nhập thì phải đúng định dạng VN
    if (editForm.phone && !phoneRegex.test(editForm.phone)) {
      errors.phone = "SĐT không hợp lệ (Ví dụ: 0912345678)";
    } else {
      errors.phone = "";
    }
  }
};

// Dịch Role Code sang tên tiếng Việt
const getRoleName = (roleCode: string) => {
  const roleMap: Record<string, string> = {
    SUPER_ADMIN: "QUẢN TRỊ VIÊN",
    OFFICE_ADMIN: "NHÂN VIÊN VP",
    STAFF: "NHÂN VIÊN",
    INSTRUCTOR: "GIẢNG VIÊN",
    STUDENT: "HỌC VIÊN"
  };
  return roleMap[roleCode] || roleCode;
};

const getRoleStyle = (roleCode: string) => {
  if (['SUPER_ADMIN', 'OFFICE_ADMIN', 'STAFF'].includes(roleCode)) {
    return 'bg-red-50 text-red-600 border border-red-100'; 
  }
  if (roleCode === 'INSTRUCTOR') {
    return 'bg-[var(--color-royal-bg)] text-[var(--color-royal)]';
  }
  return 'bg-[var(--color-primary-bg)] text-[var(--color-primary)]';
};

const isSocialUser = computed(() => {
  return user.value?.authProvider === "GOOGLE";
});

const statusStyles = computed(() => {
  const status = user.value?.applicationStatus;

  if (status === "APPROVED") {
    return {
      bg: "bg-green-50 border border-green-100",
      text: "text-green-600",
      icon: CircleCheck,
      desc: "Hồ sơ đã được duyệt. Bạn có thể tạo khóa học.",
    };
  }
  if (status === "REJECTED") {
    return {
      bg: "bg-red-50 border border-red-100",
      text: "text-red-600",
      icon: Warning,
      desc: "Hồ sơ chưa đạt yêu cầu.",
    };
  }
  return {
    bg: "bg-yellow-50 border border-yellow-100",
    text: "text-yellow-600",
    icon: Clock,
    desc: "Đang chờ Admin xét duyệt.",
  };
});

onMounted(async () => {
  await authStore.fetchUserProfile();
});

// Hàm mở Modal và reset dữ liệu cũ
const handleUpdateInfo = () => {
  editForm.fullName = user.value?.fullName || "";
  editForm.phone = user.value?.profile?.phone || user.value?.phone || ""; 
  previewAvatar.value = null;
  selectedFile.value = null;
  // Reset lỗi
  errors.fullName = "";
  errors.phone = "";
  errors.avatar = "";
  showEditModal.value = true;
};

const submitUpdateInfo = async () => {
  // Chạy lại validate trước khi gửi
  validateField('fullName');
  validateField('phone');

  // Chặn không cho gửi nếu đang có lỗi
  if (errors.fullName || errors.phone || errors.avatar) {
    ElMessage.warning("Vui lòng kiểm tra lại thông tin bị lỗi!");
    return;
  }

  isSubmittingInfo.value = true;
  try {
    let finalAvatarUrl = undefined;

    // 1. Nếu người dùng CÓ CHỌN ẢNH MỚI -> Gọi Upload trước
    if (selectedFile.value) {
      const formData = new FormData();
      formData.append("file", selectedFile.value);
      const uploadRes: any = await uploadService.uploadFile(formData);
      finalAvatarUrl = uploadRes.result || uploadRes.url || uploadRes.data?.result || uploadRes.data?.url || uploadRes.message;
    }

    // 2. Tạo gói dữ liệu chuẩn bị gửi (Payload)
    const payload: any = {
      fullName: editForm.fullName,
      phone: editForm.phone,
    };
    if (finalAvatarUrl) {
      payload.avatar = finalAvatarUrl;
    }

    await UserService.updateMyInfo(payload);
    
    ElMessage.success("Cập nhật thông tin và ảnh đại diện thành công!");
    await authStore.fetchUserProfile(); 
    showEditModal.value = false;

  } catch (error: any) {
    console.error("Lỗi cập nhật:", error);
    ElMessage.error(error.response?.data?.message || "Có lỗi xảy ra khi cập nhật!");
  } finally {
    isSubmittingInfo.value = false;
  }
};

const handleLogoutOtherDevices = async () => {
  try {
    await ElMessageBox.confirm(
      "Hành động này sẽ đăng xuất tài khoản của bạn khỏi tất cả các trình duyệt và thiết bị khác. Bạn có chắc chắn muốn tiếp tục?",
      "Đăng xuất thiết bị khác",
      { confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "warning" },
    );

    // Gọi API (Bạn cần thay endpoint này bằng đường dẫn thực tế trên BE của bạn nếu có)
    const res: any = await request.post("/auth/logout-other-devices");

    if (res.code === 1000 || res.code === 200) {
      ElMessage.success("Đã đăng xuất thành công khỏi các thiết bị khác.");
    } else {
      ElMessage.warning(res.message || "Có lỗi xảy ra, vui lòng thử lại.");
    }
  } catch (e) {
    if (e !== "cancel") {
      ElMessage.error("Không thể kết nối đến máy chủ.");
    }
  }
};
</script>

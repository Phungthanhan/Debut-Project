<script setup>
import { ref, onMounted, reactive, computed } from "vue";
import { storeToRefs } from "pinia";
import { useRouter } from "vue-router";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { useLecturerStore } from "@/modules/Profiles_roles/store/Instructor.store";
import { optimizeCloudinaryAvatar } from "@/shared/utils/cloudinaryHelper";
import { uploadService } from "@/modules/Profiles_roles/services/upload.service";
import { ElMessage } from "element-plus";
import Avatar from "@/shared/components/base/BaseAvatar.vue";
import Badge from "@/shared/components/base/BaseBadge.vue";
import Button from "@/shared/components/base/BaseButton.vue";
import Skeleton from "@/shared/components/base/BaseSkeleton.vue";

// --- KẾT NỐI STORE ---
const authStore = useAuthStore();
const router = useRouter();
const store = useLecturerStore();
const { profile, loading, error, badgeVariant, statusText } =
  storeToRefs(store);

// --- 1. FETCH DATA ---
onMounted(() => {
  store.fetchProfile();
  console.log("Dữ liệu User hiện tại:", authStore.user); // Thêm dòng này để kiểm tra
});

// --- 2. LOGIC LOCAL FORM (UI STATE) ---
// Những cái này là trạng thái của UI (Form nhập liệu), không cần thiết bỏ vào Store global
const showEditModal = ref(false);
const submitting = ref(false);
const isUploading = ref(false);

const editForm = reactive({
  fullName: "",
  phone: "",
  address: "",
  cvUrl: "",
  avatar: "",
  certificates: [],
});

const errors = reactive({
  fullName: "",
  phone: "",
  address: "",
  cvUrl: "",
});

const openEditModal = () => {
  if (profile.value) {
    editForm.fullName = profile.value.fullName || "";
    editForm.phone = profile.value.phone || "";
    editForm.address = profile.value.address || "";
    editForm.cvUrl = profile.value.cvUrl || "";
    editForm.avatar = profile.value.avatar || "";
    editForm.certificates = JSON.parse(
      JSON.stringify(profile.value.certificates || []),
    );
    Object.keys(errors).forEach((key) => (errors[key] = ""));
    showEditModal.value = true;
  }
};

const validateFullName = () => {
  errors.fullName = "";
  const nameRegex = /^[a-zA-ZÀ-ỹ\s]+$/;
  if (!editForm.fullName || editForm.fullName.trim().length < 6) {
    errors.fullName = "Họ tên phải từ 6 ký tự trở lên";
  } else if (!nameRegex.test(editForm.fullName)) {
    errors.fullName = "Họ tên không được chứa số hoặc ký tự đặc biệt";
  }
};

const validatePhone = () => {
  errors.phone = "";
  const phoneRegex = /^(84|0[3|5|7|8|9])[0-9]{8}$/;
  if (!editForm.phone || !phoneRegex.test(editForm.phone)) {
    errors.phone = "SĐT không hợp lệ (Phải là 10 số chuẩn VN)";
  }
};

const validateAddress = () => {
  errors.address = "";
  const addressRegex = /^[a-zA-ZÀ-ỹ\s.,]+$/;
  if (!editForm.address || editForm.address.trim() === "") {
    errors.address = "Tỉnh/Thành phố không được để trống";
  } else if (!addressRegex.test(editForm.address)) {
    errors.address = "Tỉnh/Thành phố không được chứa số và ký tự lạ";
  }
};

const validateForm = () => {
  validateFullName();
  validatePhone();
  validateAddress();

  let isValid = !errors.fullName && !errors.phone && !errors.address;

  if (editForm.certificates && editForm.certificates.length > 0) {
    for (let i = 0; i < editForm.certificates.length; i++) {
      const cert = editForm.certificates[i];
      if (
        !cert.name ||
        cert.name.trim() === "" ||
        !cert.issuer ||
        cert.issuer.trim() === "" ||
        !cert.year
      ) {
        ElMessage.error(
          `Lỗi: Bạn phải nhập ĐẦY ĐỦ thông tin Bằng cấp ở dòng thứ ${i + 1}!`,
        );
        isValid = false;
        break;
      }
    }
  }
  return isValid;
};

const availableYears = computed(() => {
  const currentYear = new Date().getFullYear();
  const years = [];
  for (let i = currentYear; i >= 1950; i--) years.push(i);
  return years;
});

// Logic Upload (Gọi action từ Store)
const handleUpload = async (event, type) => {
  const file = event.target.files[0];
  if (!file) return;

  const fileName = file.name.toLowerCase();
  if (fileName.endsWith(".json") || file.type === "application/json") {
    alert("Không được phép upload file JSON!");
    return;
  }

  // VALIDATE RIÊNG CHO AVATAR (Max 5MB)
  if (type === "avatar") {
    if (!file.type.match("image.*")) {
      alert("Vui lòng chọn file ảnh!");
      return;
    }
    if (file.size > 5 * 1024 * 1024) {
      alert("Ảnh đại diện quá lớn! Tối đa là 5MB.");
      return;
    }
  }

  // VALIDATE RIÊNG CHO CV (Max 15MB, đúng định dạng)
  if (type === "cv") {
    const allowedExtensions = ["pdf", "doc", "docx"];
    const fileExt = fileName.split(".").pop();
    if (!allowedExtensions.includes(fileExt)) {
      alert("CV chỉ chấp nhận file .pdf, .doc, .docx!");
      return;
    }
    if (file.size > 15 * 1024 * 1024) {
      alert("File CV quá lớn! Dung lượng tối đa là 15MB.");
      return;
    }
  }

  isUploading.value = true;
  try {
    const uploadedUrl = await store.uploadFile(file);
    if (!uploadedUrl) return alert("Lỗi: Server không trả về đường dẫn file.");

    if (type === "avatar") editForm.avatar = uploadedUrl;
    else editForm.cvUrl = uploadedUrl;
  } catch (e) {
    alert("Lỗi upload file. Vui lòng thử lại.");
  } finally {
    isUploading.value = false;
    event.target.value = null; // Reset input
  }
};

const addCertificate = () => {
  editForm.certificates.push({ name: "", issuer: "", year: "" });
};

const removeCertificate = (index) => {
  editForm.certificates.splice(index, 1);
};
const removeAvatar = () => {
  editForm.avatar = "";
};
const removeCV = () => {
  editForm.cvUrl = "";
};

const handleUpdate = async () => {
  if (!validateForm()) return;

  try {
    submitting.value = true;
    const cleanCertificates = editForm.certificates.filter(
      (c) => c.name && c.name.trim() !== "",
    );
    const payload = {
      fullName: editForm.fullName,
      phone: editForm.phone,
      address: editForm.address,
      cvUrl: editForm.cvUrl,
      avatar: editForm.avatar,
      certificates: cleanCertificates,
    };

    await uploadService.updateProfile(payload);
    await store.fetchProfile();

    showEditModal.value = false; // Tự động tắt Form
    ElMessage.success("Cập nhật hồ sơ thành công!"); // Thông báo xịn
  } catch (err) {
    console.error(err);
    ElMessage.error("Lỗi cập nhật. Vui lòng kiểm tra lại thông tin.");
  } finally {
    submitting.value = false;
  }
};

const displayAvatarUrl = computed(() => {
  // Nếu có ảnh thật -> Gọi hàm Cloudinary nén & cắt tròn
  if (profile.value?.avatar) {
    return optimizeCloudinaryAvatar(profile.value.avatar, 150);
  }
  return `https://ui-avatars.com/api/?name=${encodeURIComponent(profile.value?.fullName || "U")}&background=random&color=fff`;
});
</script>

  <template>
  <div class="min-h-screen bg-gradient-to-br from-[#eefbff] via-white to-[#fff7ed] px-4 py-8 sm:px-6 lg:px-8">

      <div class="relative mx-auto max-w-6xl">
        <div v-if="loading" class="rounded-[32px] border border-white/70 bg-white/80 p-8 shadow-xl shadow-blue-100/50 backdrop-blur">
          <div class="flex flex-col items-center gap-4 md:flex-row md:items-start">
            <Skeleton class="h-28 w-28 rounded-full" />
            <div class="w-full flex-1 space-y-3">
              <Skeleton class="h-8 w-2/3 rounded-full" />
              <Skeleton class="h-4 w-1/2 rounded-full" />
              <Skeleton class="h-24 w-full rounded-3xl" />
            </div>
          </div>
        </div>

        <div v-else-if="error" class="rounded-[32px] border border-red-100 bg-white/90 p-8 text-center shadow-xl shadow-red-100/40 backdrop-blur">
          <p class="mb-4 font-bold text-red-500">{{ error }}</p>
          <Button @click="store.fetchProfile" class="!rounded-2xl bg-blue-600 px-6 font-bold text-white hover:bg-blue-700">Thử lại</Button>
        </div>

      <div v-else-if="profile" class="overflow-hidden rounded-[36px] border border-slate-100 bg-white shadow-xl shadow-blue-100/50">
          <div class="relative isolate px-6 pb-10 pt-8 sm:px-10 lg:px-12 lg:pb-12">
            <div class="flex flex-col gap-8 lg:flex-row lg:items-center lg:justify-between">
              <div class="max-w-3xl">
                <p class="mb-3 text-xs font-black uppercase tracking-[0.45em] text-cyan-700">Mentor Profile</p>
                <h1 class="text-4xl font-black leading-tight tracking-tight text-slate-900 sm:text-5xl lg:text-6xl">
                  Hồ sơ của bạn
                </h1>
                <p class="mt-5 max-w-2xl text-base font-medium leading-8 text-slate-600 sm:text-lg">
                  Quản lý thông tin chuyên môn, bằng cấp và CV để học viên có thêm niềm tin trước khi đặt lịch tư vấn định hướng.
                </p>
              </div>

              <div class="flex flex-col gap-3 sm:flex-row lg:flex-col xl:flex-row">
                <button
                  v-if="authStore.user?.authProvider !== 'GOOGLE'"
                  @click="router.push({ name: 'instructor-change-password' })"
                  class="min-w-[170px] whitespace-nowrap rounded-2xl border border-orange-200 bg-white/85 px-6 py-3 text-center text-sm font-bold text-orange-600 shadow-sm transition hover:bg-orange-50"
                >
                  Đổi mật khẩu
                </button>
                <button
                  v-else
                  disabled
                  title="Tài khoản liên kết Google không sử dụng tính năng này"
                  class="min-w-[220px] cursor-not-allowed whitespace-nowrap rounded-2xl border border-slate-200 bg-white/70 px-6 py-3 text-center text-sm font-bold text-slate-400 shadow-sm"
                >
                  Đổi mật khẩu Google
                </button>
                <button
                  @click="openEditModal"
                  class="min-w-[190px] whitespace-nowrap rounded-2xl border border-blue-200 bg-blue-600 px-6 py-3 text-center text-sm font-bold text-white shadow-lg shadow-blue-200 transition hover:bg-blue-700"
                >
                  Chỉnh sửa hồ sơ
                </button>
              </div>
            </div>

            <div class="mt-10 grid gap-6 lg:grid-cols-[360px_1fr]">
              <div class="rounded-[32px] border border-white bg-white/90 p-6 shadow-xl shadow-blue-100/60">
                <div class="flex flex-col items-center text-center">
                  <div class="relative">
                    <Avatar
                      :src="displayAvatarUrl"
                      :alt="profile.fullName"
                      size="xl"
                      class="relative h-32 w-32 border-4 border-white bg-white object-cover shadow-xl"
                    />
                  </div>

                  <h2 class="mt-6 text-2xl font-black text-slate-900">{{ profile.fullName }}</h2>
                  <p class="mt-2 break-all text-sm font-semibold text-slate-500">{{ profile.email }}</p>

                  <div class="mt-5 flex flex-wrap items-center justify-center gap-2">
                    <Badge :variant="badgeVariant" class="rounded-full px-4 py-1.5 text-xs font-black uppercase tracking-wide">
                      {{ statusText }}
                    </Badge>
                    <div class="rounded-full border border-amber-200 bg-amber-50 px-4 py-1.5 text-xs font-black uppercase tracking-wide text-amber-700">
                      Rating {{ Number(profile.internalRatingScore || profile.rating || 0).toFixed(1) }}
                    </div>
                  </div>
                </div>

                <div class="mt-7 rounded-[26px] border border-slate-100 bg-slate-50 p-5">
                  <p class="text-xs font-black uppercase tracking-[0.28em] text-blue-500">Mentor</p>
                  <h3 class="mt-3 text-xl font-black text-slate-900">Sẵn sàng đồng hành cùng học viên</h3>
                  <p class="mt-3 text-sm leading-6 text-slate-600">Hồ sơ rõ ràng giúp học viên hiểu kinh nghiệm, chuyên môn và lựa chọn buổi tư vấn phù hợp hơn.</p>
                </div>
              </div>

              <div class="grid gap-5 xl:grid-cols-2">
                <div class="rounded-[30px] border border-blue-100 bg-white/90 p-6 shadow-lg shadow-blue-100/40 transition hover:-translate-y-1 hover:shadow-xl">
                  <div class="mb-5 flex items-center justify-between gap-4">
                    <div class="min-w-0">
                      <p class="text-xs font-black uppercase tracking-[0.24em] text-blue-500">Thông tin</p>
                      <h3 class="mt-2 whitespace-nowrap text-xl font-black text-slate-900">Liên hệ đến GV</h3>
                    </div>
                    <div class="flex h-12 w-12 items-center justify-center rounded-2xl bg-blue-50 text-blue-600">
                      <svg class="h-6 w-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 12a4 4 0 10-8 0 4 4 0 008 0zm0 0v1.5a2.5 2.5 0 005 0V12a9 9 0 10-9 9m4.5-1.206A8.959 8.959 0 0112 21" /></svg>
                    </div>
                  </div>
                  <div class="space-y-4">
                    <div class="rounded-2xl bg-slate-50 p-4">
                      <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Số điện thoại</p>
                      <p class="mt-1 font-bold text-slate-800">{{ profile.phone || 'Chưa cập nhật' }}</p>
                    </div>
                    <div class="rounded-2xl bg-slate-50 p-4">
                      <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Tỉnh/Thành phố</p>
                      <p class="mt-1 font-bold text-slate-800">{{ profile.address || 'Chưa cập nhật' }}</p>
                    </div>
                  </div>
                </div>

                <div class="rounded-[30px] border border-cyan-100 bg-white/90 p-6 shadow-lg shadow-cyan-100/40 transition hover:-translate-y-1 hover:shadow-xl">
                  <div class="mb-5 flex items-center justify-between gap-4">
                    <div class="min-w-0">
                      <p class="text-xs font-black uppercase tracking-[0.24em] text-cyan-600">Chuyên môn</p>
                      <h3 class="mt-2 whitespace-nowrap text-xl font-black text-slate-900">Bằng cấp & CV</h3>
                    </div>
                    <div class="flex h-12 w-12 items-center justify-center rounded-2xl bg-cyan-50 text-cyan-600">
                      <svg class="h-6 w-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 14l9-5-9-5-9 5 9 5zm0 0l6.16-3.422A12.083 12.083 0 0118.5 15c0 2.21-2.91 4-6.5 4s-6.5-1.79-6.5-4c0-1.416.585-2.739 1.59-3.922L12 14z" /></svg>
                    </div>
                  </div>

                  <div v-if="profile.certificates && profile.certificates.length > 0" class="space-y-3">
                    <div
                      v-for="(cert, idx) in profile.certificates"
                      :key="idx"
                      class="rounded-2xl bg-slate-50 p-4"
                    >
                      <p class="font-black text-slate-900">{{ cert.name }}</p>
                      <p class="mt-1 text-sm font-semibold text-slate-500">
                        <span v-if="cert.issuer">{{ cert.issuer }}</span>
                        <span v-if="cert.year"> • {{ cert.year }}</span>
                      </p>
                    </div>
                  </div>
                  <div v-else class="rounded-2xl bg-slate-50 p-4 text-sm font-semibold text-slate-400">
                    Chưa có thông tin bằng cấp.
                  </div>

                  <div class="mt-4 rounded-2xl bg-slate-50 p-4">
                    <p class="text-xs font-bold uppercase tracking-wider text-indigo-600">CV Online</p>
                    <a
                      v-if="profile.cvUrl"
                      :href="profile.cvUrl"
                      target="_blank"
                      class="mt-1 block break-all font-bold text-blue-600 hover:underline"
                    >
                      Mở xem file hiện tại
                    </a>
                    <span v-else class="mt-1 block text-sm font-semibold text-slate-400">Chưa cập nhật link CV</span>
                  </div>
                </div>

                <div class="rounded-[30px] border border-slate-100 bg-slate-50 p-6 xl:col-span-2">
                  <div class="flex flex-col gap-5 lg:flex-row lg:items-center lg:justify-between">
                    <div class="max-w-2xl">
                      <p class="text-xs font-black uppercase tracking-[0.24em] text-blue-500">Hiển thị với học viên</p>
                      <h3 class="mt-2 text-2xl font-black text-slate-900">Hồ sơ càng đầy đủ, học viên càng dễ chọn lịch tư vấn</h3>
                      <p class="mt-3 text-sm font-medium leading-7 text-slate-600">
                        Phần này giúp giảng viên nhanh chóng kiểm tra các thông tin quan trọng trước khi hồ sơ được học viên xem trong quá trình đặt lịch.
                      </p>
                    </div>
                    <button
                      @click="openEditModal"
                      class="min-w-[190px] whitespace-nowrap rounded-2xl bg-blue-600 px-6 py-3 text-sm font-black text-white shadow-lg shadow-blue-200 transition hover:bg-blue-700"
                    >
                      Hoàn thiện hồ sơ
                    </button>
                  </div>

                  <div class="mt-5 grid gap-3 md:grid-cols-3">
                    <div class="rounded-2xl bg-white p-4">
                      <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Liên hệ</p>
                      <p class="mt-1 font-black" :class="profile.phone && profile.address ? 'text-emerald-600' : 'text-orange-600'">
                        {{ profile.phone && profile.address ? 'Đã hoàn thiện' : 'Cần cập nhật' }}
                      </p>
                    </div>
                    <div class="rounded-2xl bg-white p-4">
                      <p class="text-xs font-bold uppercase tracking-wider text-slate-400">CV</p>
                      <p class="mt-1 font-black" :class="profile.cvUrl ? 'text-emerald-600' : 'text-orange-600'">
                        {{ profile.cvUrl ? 'Đã tải lên' : 'Chưa có CV' }}
                      </p>
                    </div>
                    <div class="rounded-2xl bg-white p-4">
                      <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Bằng cấp</p>
                      <p class="mt-1 font-black" :class="profile.certificates && profile.certificates.length > 0 ? 'text-emerald-600' : 'text-orange-600'">
                        {{ profile.certificates && profile.certificates.length > 0 ? profile.certificates.length + ' mục' : 'Chưa có dữ liệu' }}
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-if="showEditModal" class="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/55 p-4 backdrop-blur-md">
          <div class="flex max-h-[92vh] w-full max-w-3xl flex-col overflow-hidden rounded-[32px] border border-white/70 bg-white shadow-2xl shadow-slate-900/20">
            <div class="relative overflow-hidden border-b border-blue-100 px-6 py-5 sm:px-8">
              <div class="relative flex items-start justify-between gap-4">
                <div>
                  <p class="text-xs font-black uppercase tracking-[0.28em] text-blue-500">Mentor Update</p>
                  <h3 class="mt-2 text-2xl font-black text-slate-900">Cập nhật hồ sơ giảng viên</h3>
                  <p class="mt-1 text-sm font-medium text-slate-500">Hoàn thiện chuyên môn để học viên hiểu rõ hơn trước khi đặt lịch.</p>
                </div>
                <button @click="showEditModal = false" class="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-white text-slate-400 shadow-sm transition hover:bg-red-50 hover:text-red-500">×</button>
              </div>
            </div>

            <div class="space-y-6 overflow-y-auto p-6 sm:p-8">
              <div class="flex flex-col items-center rounded-[28px] border border-slate-100 bg-slate-50 p-6">
                <div class="relative h-28 w-28 overflow-hidden rounded-full border-4 border-white bg-white shadow-xl">
                  <img
                    :src="editForm.avatar ? optimizeCloudinaryAvatar(editForm.avatar, 150) : 'https://placehold.co/150x150?text=No+Image'"
                    class="h-full w-full object-cover"
                  />
                </div>
                <div class="mt-4 flex flex-wrap justify-center gap-2">
                  <button type="button" class="relative overflow-hidden rounded-2xl bg-blue-600 px-4 py-2 text-sm font-bold text-white shadow-lg shadow-blue-200 transition hover:bg-blue-700">
                    {{ isUploading ? 'Đang tải...' : 'Đổi ảnh đại diện' }}
                    <input type="file" @change="(e) => handleUpload(e, 'avatar')" class="absolute inset-0 cursor-pointer opacity-0" accept="image/*" />
                  </button>
                  <button
                    type="button"
                    v-if="editForm.avatar"
                    @click="removeAvatar"
                    class="rounded-2xl border border-red-100 bg-white px-4 py-2 text-sm font-bold text-red-600 transition hover:bg-red-50"
                  >
                    Xóa ảnh
                  </button>
                </div>
              </div>

              <div class="grid gap-4 sm:grid-cols-2">
                <div class="sm:col-span-2">
                  <label class="mb-2 block text-sm font-black text-slate-700">Họ và tên <span class="text-red-500">*</span></label>
                  <input
                    v-model="editForm.fullName"
                    type="text"
                    class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 font-semibold text-slate-800 outline-none transition focus:border-blue-500 focus:ring-4 focus:ring-blue-50"
                    :class="{ 'border-red-500 focus:border-red-500 focus:ring-red-50': errors.fullName }"
                    @blur="validateFullName"
                    @input="errors.fullName = ''"
                  />
                  <p v-if="errors.fullName" class="mt-1 text-xs font-semibold text-red-500">{{ errors.fullName }}</p>
                </div>

                <div>
                  <label class="mb-2 block text-sm font-black text-slate-700">Số điện thoại <span class="text-red-500">*</span></label>
                  <input
                    v-model="editForm.phone"
                    type="text"
                    class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 font-semibold text-slate-800 outline-none transition focus:border-blue-500 focus:ring-4 focus:ring-blue-50"
                    :class="{ 'border-red-500 focus:border-red-500 focus:ring-red-50': errors.phone }"
                    @blur="validatePhone"
                    @input="errors.phone = ''"
                  />
                  <p v-if="errors.phone" class="mt-1 text-xs font-semibold text-red-500">{{ errors.phone }}</p>
                </div>

                <div>
                  <label class="mb-2 block text-sm font-black text-slate-700">Tỉnh/Thành phố <span class="text-red-500">*</span></label>
                  <input
                    v-model="editForm.address"
                    type="text"
                    class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 font-semibold text-slate-800 outline-none transition focus:border-blue-500 focus:ring-4 focus:ring-blue-50"
                    :class="{ 'border-red-500 focus:border-red-500 focus:ring-red-50': errors.address }"
                    @blur="validateAddress"
                    @input="errors.address = ''"
                  />
                  <p v-if="errors.address" class="mt-1 text-xs font-semibold text-red-500">{{ errors.address }}</p>
                </div>
              </div>

              <div class="rounded-[24px] border border-slate-100 bg-slate-50 p-5">
                <label class="mb-2 block text-sm font-black text-slate-700">CV (PDF/Word)</label>
                <div class="flex flex-col gap-3 sm:flex-row sm:items-center">
                  <div class="min-w-0 flex-1 truncate rounded-2xl border border-white bg-white/80 px-4 py-3 text-sm font-semibold text-slate-600 shadow-sm">
                    {{ editForm.cvUrl ? editForm.cvUrl.split('/').pop() : 'Chưa có file CV' }}
                  </div>
                  <div class="relative shrink-0">
                    <button type="button" class="rounded-2xl bg-blue-600 px-5 py-3 text-sm font-black text-white shadow-lg shadow-blue-200 transition hover:bg-blue-700">
                      {{ isUploading ? 'Đang tải...' : 'Upload CV' }}
                    </button>
                    <input type="file" @change="(e) => handleUpload(e, 'cv')" class="absolute inset-0 cursor-pointer opacity-0" accept=".pdf,.doc,.docx" />
                  </div>
                </div>
                <div class="mt-3 flex flex-wrap items-center gap-3">
                  <a v-if="editForm.cvUrl" :href="editForm.cvUrl" target="_blank" class="text-xs font-bold text-blue-600 hover:underline">Mở xem file hiện tại</a>
                  <button type="button" v-if="editForm.cvUrl" @click="removeCV" class="text-xs font-black text-red-500 hover:underline">Xóa file CV</button>
                </div>
              </div>

              <div class="space-y-3 rounded-[24px] border border-cyan-100 bg-white p-5 shadow-sm">
                <div class="flex items-center justify-between gap-3">
                  <div>
                    <p class="text-xs font-black uppercase tracking-[0.24em] text-cyan-600">Bằng cấp</p>
                    <h4 class="mt-1 text-lg font-black text-slate-900">Hồ sơ chuyên môn</h4>
                  </div>
                  <button @click="addCertificate" class="rounded-2xl bg-blue-50 px-4 py-2 text-sm font-black text-blue-700 transition hover:bg-blue-100">
                    Thêm bằng cấp
                  </button>
                </div>

                <div
                  v-for="(cert, idx) in editForm.certificates"
                  :key="idx"
                  class="rounded-2xl border border-slate-100 bg-slate-50 p-4"
                >
                  <div class="flex items-start gap-3">
                    <div class="flex-1 space-y-3">
                      <input
                        v-model="cert.name"
                        placeholder="Tên bằng cấp"
                        class="w-full rounded-xl border border-slate-200 bg-white px-3 py-2.5 text-sm font-semibold outline-none transition focus:border-blue-500 focus:ring-4 focus:ring-blue-50"
                      />
                      <div class="grid gap-3 sm:grid-cols-[1fr_130px]">
                        <input
                          v-model="cert.issuer"
                          placeholder="Nơi cấp"
                          class="rounded-xl border border-slate-200 bg-white px-3 py-2.5 text-sm font-semibold outline-none transition focus:border-blue-500 focus:ring-4 focus:ring-blue-50"
                        />
                        <select
                          v-model="cert.year"
                          class="rounded-xl border border-slate-200 bg-white px-3 py-2.5 text-sm font-semibold outline-none transition focus:border-blue-500 focus:ring-4 focus:ring-blue-50"
                        >
                          <option value="" disabled selected>Năm</option>
                          <option v-for="year in availableYears" :key="year" :value="year">
                            {{ year }}
                          </option>
                        </select>
                      </div>
                    </div>
                    <button @click="removeCertificate(idx)" class="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-white text-slate-400 shadow-sm transition hover:bg-red-50 hover:text-red-500">
                      ×
                    </button>
                  </div>
                </div>

                <div v-if="!editForm.certificates || editForm.certificates.length === 0" class="rounded-2xl bg-slate-50 p-4 text-sm font-semibold text-slate-400">
                  Chưa có bằng cấp nào. Bạn có thể thêm để học viên hiểu rõ chuyên môn hơn.
                </div>
              </div>
            </div>

            <div class="flex justify-end gap-3 border-t border-slate-100 bg-slate-50 px-6 py-5 sm:px-8">
              <Button variant="ghost" @click="showEditModal = false" class="!rounded-2xl px-5 font-bold">Hủy bỏ</Button>
              <Button @click="handleUpdate" :disabled="submitting || isUploading" class="!rounded-2xl bg-blue-600 px-6 font-black text-white shadow-lg shadow-blue-200 hover:bg-blue-700">
                {{ submitting ? 'Đang lưu...' : 'Lưu thay đổi' }}
              </Button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </template>
  
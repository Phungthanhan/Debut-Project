<template>
  <div
    class="relative min-h-screen p-6 lg:p-10 overflow-hidden bg-slate-50 z-0 transition-all duration-300"
  >
    <div
      class="absolute top-[-15%] left-[-10%] w-[50%] h-[50%] rounded-full bg-gradient-to-br from-indigo-500/15 to-purple-500/5 blur-[140px] -z-10 pointer-events-none animate-pulse"
    ></div>
    <div
      class="absolute bottom-[-15%] right-[-10%] w-[40%] h-[50%] rounded-full bg-gradient-to-tr from-rose-500/10 to-orange-500/5 blur-[140px] -z-10 pointer-events-none animate-pulse duration-5000"
    ></div>

    <div class="max-w-[1600px] mx-auto space-y-10 relative z-10">
      <div
        class="flex flex-col md:flex-row md:items-center justify-between gap-6 p-8 rounded-3xl shadow-sm border border-white/40 bg-white/80 backdrop-blur-xl backdrop-saturate-150 transition-all hover:shadow-md"
      >
        <div class="flex items-start gap-6">
          <div
            class="flex-shrink-0 w-20 h-20 rounded-2xl bg-gradient-to-br from-indigo-500/10 to-indigo-500/5 border border-indigo-500/10 flex items-center justify-center shadow-inner relative overflow-hidden group"
          >
            <div
              class="absolute inset-0 bg-indigo-500/10 opacity-0 group-hover:opacity-100 transition-opacity duration-300"
            ></div>
            <span
              class="text-5xl drop-shadow-lg scale-100 group-hover:scale-110 transition-transform duration-300"
              >👥</span
            >
          </div>
          <div>
            <h1 class="text-4xl font-extrabold text-slate-900 tracking-tight">
              Quản lý
              <span
                class="text-transparent bg-clip-text bg-gradient-to-r from-indigo-600 to-purple-600"
              >
                Đội ngũ Sale
              </span>
            </h1>
            <p
              class="text-slate-500 mt-2 text-[16px] max-w-2xl leading-relaxed font-medium"
            >
              Trung tâm điều phối nhân sự CRM. Theo dõi hiệu suất và bật/tắt
              luồng chia khách hàng tự động (Auto-Assign) cho từng nhân viên.
            </p>
          </div>
        </div>
        <div class="flex items-center gap-4 shrink-0">
          <el-button
            @click="store.fetchSalesStaff()"
            :loading="store.isLoading"
            class="!rounded-2xl !h-14 !px-6 !border-slate-200 !text-slate-700 hover:!bg-slate-100 !font-semibold transition-all hover:border-slate-300 hover:-translate-y-0.5"
          >
            <span class="text-xl mr-2.5">🔄</span> Làm mới danh sách
          </el-button>
        </div>
      </div>

      <div
        class="bg-white rounded-[28px] p-3 shadow-lg border border-slate-200 transition-all duration-300 hover:border-indigo-100 hover:shadow-indigo-500/5"
      >
        <div class="overflow-x-auto rounded-[24px]">
          <table class="min-w-full divide-y divide-slate-100">
            <thead class="bg-slate-50/70 backdrop-blur-sm sticky top-0 z-20">
              <tr>
                <th
                  scope="col"
                  class="px-8 py-6 text-left text-xs font-bold text-slate-500 uppercase tracking-wider"
                >
                  Thông tin Nhân viên
                </th>
                <th
                  scope="col"
                  class="px-8 py-6 text-center text-xs font-bold text-slate-500 uppercase tracking-wider"
                >
                  Trạng thái Nhận khách
                </th>
              </tr>
            </thead>
            <tbody
              class="bg-white divide-y divide-slate-50"
              v-loading="store.isLoading"
            >
              <tr v-if="store.salesList.length === 0 && !store.isLoading">
                <td
                  colspan="2"
                  class="px-8 py-20 text-center text-slate-500 font-medium bg-slate-50/30"
                >
                  <span class="text-5xl block mb-6">🤷‍♂️</span>
                  Chưa có nhân viên nào được cấp quyền Sale.
                </td>
                }
              </tr>

              <tr
                v-for="sale in store.salesList"
                :key="sale.id"
                class="hover:bg-slate-50/50 transition-colors duration-200 group"
              >
                <td class="px-8 py-6 whitespace-nowrap">
                  <div class="flex items-center gap-5">
                    <div
                      class="w-14 h-14 rounded-2xl bg-gradient-to-br from-indigo-100 to-indigo-50 border border-indigo-200 flex items-center justify-center text-indigo-700 font-bold text-xl shadow-inner group-hover:shadow-md group-hover:scale-105 transition-all duration-300"
                    >
                      {{ sale.fullName.charAt(0).toUpperCase() }}
                    </div>
                    <div>
                      <div
                        class="font-bold text-slate-950 text-[17px] tracking-tight"
                      >
                        {{ sale.fullName }}
                      </div>
                      <div class="text-sm text-slate-500 font-medium">
                        {{ sale.email }}
                      </div>
                    </div>
                  </div>
                </td>

                <td class="px-8 py-6 whitespace-nowrap text-center">
                  <div class="flex items-center justify-center gap-6">
                    <span
                      class="px-4 py-1.5 text-xs font-extrabold rounded-full border transition-all duration-300"
                      :class="
                        sale.isAutoReceive
                          ? 'bg-emerald-50 text-emerald-700 border-emerald-200'
                          : 'bg-rose-50 text-rose-700 border-rose-200'
                      "
                    >
                      {{
                        sale.isAutoReceive
                          ? "Sẵn sàng nhận khách"
                          : "Đang tạm ngưng"
                      }}
                    </span>

                    <el-switch
                      v-model="sale.isAutoReceive"
                      :before-change="() => handleBeforeChange(sale)"
                      inline-prompt
                      active-text="BẬT"
                      inactive-text="TẮT"
                      style="
                        --el-switch-on-color: #10b981;
                        --el-switch-off-color: #f43f5e;
                      "
                      class="custom-premium-switch"
                    />
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { useCrmSaleStore } from "../stores/crm-sale.store"; // ⚠️ Nhớ import store chuẩn nhé
import { ElMessageBox } from "element-plus"; // 🌟 Import thêm cái này

// Khởi tạo store
const store = useCrmSaleStore();

onMounted(() => {
  store.fetchSalesStaff();
});

// 🌟 HÀM XỬ LÝ CONFIRM TRƯỚC KHI GẠT NÚT
const handleBeforeChange = (sale: any) => {
  return new Promise<boolean>((resolve, reject) => {
    // Xác định trạng thái sắp trượt tới là Bật hay Tắt
    const isTurningOn = !sale.isAutoReceive;
    const actionText = isTurningOn
      ? '<span class="text-emerald-600 font-bold">BẬT</span> chế độ nhận khách'
      : '<span class="text-rose-600 font-bold">TẮT</span> chế độ nhận khách';

    ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${actionText} cho nhân viên <b>${sale.fullName}</b>?`,
      "⚠️ Xác nhận thay đổi",
      {
        confirmButtonText: "Đồng ý",
        cancelButtonText: "Hủy bỏ",
        type: "warning",
        dangerouslyUseHTMLString: true, // Cho phép render thẻ <b> và <span>
        center: true,
      },
    )
      .then(async () => {
        try {
          // Bấm Đồng ý -> Gọi API qua store
          await store.toggleSaleAutoReceive(sale, isTurningOn);
          resolve(true); // API thành công -> Cho phép nút trượt sang
        } catch (error) {
          reject(false); // API lỗi -> Nút giật về chỗ cũ
        }
      })
      .catch(() => {
        // Bấm Hủy bỏ -> Nút giật về chỗ cũ
        reject(false);
      });
  });
};
</script>

<style scoped>
/* 🌟 CUSTOM STYLE CHO NÚT SWITCH TO, ĐẸP, CÓ CHỮ BÊN TRONG */
:deep(.custom-premium-switch.el-switch) {
  height: 38px;
}
:deep(.custom-premium-switch .el-switch__core) {
  border-radius: 19px;
  min-width: 80px; /* Chiều ngang to ra */
  height: 38px; /* Chiều dọc to ra */
  font-weight: 800;
  font-size: 13px; /* Cỡ chữ BẬT/TẮT */
}
/* Cục tròn bên trong trượt qua lại */
:deep(.custom-premium-switch .el-switch__core .el-switch__action) {
  width: 30px;
  height: 30px;
  top: 3px;
  left: 3px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2); /* Đổ bóng cho cục tròn */
}
/* Vị trí cục tròn khi ở trạng thái BẬT */
:deep(.custom-premium-switch.is-checked .el-switch__core .el-switch__action) {
  margin-left: calc(100% - 33px);
}

/* Các Animation cũ giữ nguyên */
@keyframes pulse {
  0%,
  100% {
    opacity: 1;
  }
  50% {
    opacity: 0.6;
  }
}
.animate-pulse {
  animation: pulse 4s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}
.duration-5000 {
  animation-duration: 5s;
}
</style>

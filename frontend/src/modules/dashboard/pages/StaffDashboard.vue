<script setup lang="ts">
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { Users, Ticket, Bell } from 'lucide-vue-next';

const authStore = useAuthStore();
</script>

<template>
  <div>
    <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100 mb-6 flex justify-between items-center">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">Xin chào, {{ authStore.user?.fullName }}! 👋</h1>
        <p class="text-gray-500 mt-1">Chúc bạn một ngày làm việc hiệu quả.</p>
      </div>
      <div class="hidden md:block">
        <p class="text-xs text-gray-400 font-medium uppercase tracking-wider text-right">Vai trò hiện tại</p>
        <div class="flex gap-2 mt-1 justify-end">
          <span v-for="role in authStore.user?.roles" :key="role" class="px-3 py-1 bg-blue-50 text-blue-700 rounded-full text-xs font-bold border border-blue-100">
            {{ role }}
          </span>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
      <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100">
        <div class="flex items-center gap-4">
          <div class="p-3 bg-purple-50 text-purple-600 rounded-lg"><Users class="w-6 h-6" /></div>
          <div>
            <p class="text-gray-500 text-sm">Học viên mới</p>
            <p class="text-2xl font-bold text-gray-800">24 (mock)</p>
          </div>
        </div>
      </div>
      
      <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100">
        <div class="flex items-center gap-4">
          <div class="p-3 bg-blue-50 text-blue-600 rounded-lg"><Ticket class="w-6 h-6" /></div>
          <div>
            <p class="text-gray-500 text-sm">Yêu cầu hỗ trợ</p>
            <p class="text-2xl font-bold text-gray-800">5 (mock)</p>
          </div>
        </div>
      </div>

      <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100">
        <div class="flex items-center gap-4">
          <div class="p-3 bg-orange-50 text-orange-600 rounded-lg"><Bell class="w-6 h-6" /></div>
          <div>
            <p class="text-gray-500 text-sm">Thông báo</p>
            <p class="text-2xl font-bold text-gray-800">12 (mock)</p>
          </div>
        </div>
      </div>
    </div>

    <h3 class="font-bold text-gray-700 mb-4">Truy cập nhanh</h3>
    <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
      <router-link to="/portal/my-referral" class="p-4 bg-white border hover:border-blue-300 hover:shadow-md transition rounded-xl text-center group">
        <span class="block font-medium text-gray-600 group-hover:text-blue-600">KPI Giới thiệu</span>
      </router-link>
      <router-link to="/portal/manage-referrals" class="p-4 bg-white border hover:border-blue-300 hover:shadow-md transition rounded-xl text-center group">
        <span class="block font-medium text-gray-600 group-hover:text-blue-600">Quản lý Mã</span>
      </router-link>
    </div>
  </div>
</template>
<script setup lang="ts">
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { BookOpen, History, GraduationCap, MonitorPlay } from "lucide-vue-next"; 
import { ArrowDown, Position, Wallet, Compass } from "@element-plus/icons-vue";
import AppFooter from "@/layouts/AppFooter.vue";
// 🔥 IMPORT UserDropdown
import UserDropdown from "@/shared/components/UserDropdown.vue";

const authStore = useAuthStore();
</script>

<template>
  <div class="min-h-screen bg-background flex flex-col font-sans text-foreground">
    <header class="bg-white/90 backdrop-blur-md border-b border-gray-100 sticky top-0 z-40 transition-all duration-300 shadow-sm">
      <div class="container mx-auto px-4 h-20 flex items-center justify-between">
        
        <router-link to="/" class="flex items-center gap-3 group">
          <div class="w-10 h-10 rounded-xl bg-primary text-white flex items-center justify-center font-bold text-xl shadow-lg shadow-primary/20 group-hover:scale-105 transition-transform">G</div>
          <div class="flex flex-col">
            <span class="font-bold text-lg leading-none tracking-tight text-slate-800">GoalIn</span>
            <span class="text-[10px] uppercase font-bold text-primary tracking-widest">Career Path</span>
          </div>
        </router-link>

        <nav class="hidden md:flex items-center gap-8 text-sm font-medium">
          <router-link to="/" exact-active-class="text-primary font-bold" class="text-slate-600 hover:text-primary transition">
            Trang chủ
          </router-link>
          
          <router-link to="/enrollment/packages" active-class="text-primary font-bold" class="text-slate-600 hover:text-primary transition flex items-center gap-1.5">
            <BookOpen class="w-4 h-4" /> Gói định hướng
          </router-link>

          <template v-if="authStore.user">
            <router-link to="/enrollment/my-learning" active-class="text-primary font-bold" class="text-slate-600 hover:text-primary transition flex items-center gap-1.5">
              <GraduationCap class="w-4 h-4" /> Lớp học của tôi
            </router-link>

            <el-dropdown trigger="click" popper-class="custom-dropdown">
              <div class="text-slate-600 hover:text-primary transition flex items-center gap-1.5 cursor-pointer outline-none">
                <MonitorPlay class="w-4 h-4" /> Coaching Group
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item>
                    <router-link to="/enrollment/coaching-group/orientation" class="flex items-center gap-2 w-full text-slate-700 hover:text-primary">
                      <el-icon><Compass /></el-icon> Khảo sát định hướng
                    </router-link>
                  </el-dropdown-item>
                  <el-dropdown-item>
                    <router-link to="/enrollment/coaching-group/waiting-pool" class="flex items-center gap-2 w-full text-slate-700 hover:text-primary">
                      <el-icon><Position /></el-icon> Trạng thái Bể chờ ghép lớp
                    </router-link>
                  </el-dropdown-item>
                  <el-dropdown-item divided>
                    <router-link to="/enrollment/coaching-group/wallet" class="flex items-center gap-2 w-full text-slate-700 hover:text-primary font-bold">
                      <el-icon><Wallet /></el-icon> Ví tín dụng (Hoàn tiền)
                    </router-link>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>

            <router-link to="/enrollment/payment-history" active-class="text-primary font-bold" class="text-slate-600 hover:text-primary transition flex items-center gap-1.5">
              <History class="w-4 h-4" /> Lịch sử giao dịch
            </router-link>
          </template>
        </nav>

        <div class="flex items-center gap-4">
          <UserDropdown v-if="authStore.user" />
          
          <div v-else class="flex items-center gap-3">
            <router-link to="/auth/login" class="text-sm font-semibold text-slate-600 hover:text-primary px-3 py-2 transition">
              Đăng nhập
            </router-link>
            <router-link to="/auth/register" class="text-sm font-bold bg-primary text-white px-5 py-2.5 rounded-full hover:bg-primary-600 shadow-lg shadow-primary/30 transition transform hover:-translate-y-0.5">
              Đăng ký
            </router-link>
          </div>
        </div>
      </div>
    </header>

    <main class="flex-1 bg-gray-50/50">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <AppFooter />
  </div>
</template>

<style scoped>
/* Hiệu ứng chuyển trang mượt mà */
.fade-enter-active, .fade-leave-active { transition: opacity 0.25s ease-in-out; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

/* Custom css cho router link bên trong dropdown để bỏ viền focus */
.custom-dropdown a {
  text-decoration: none;
  outline: none;
}
.custom-dropdown a:hover {
  text-decoration: none;
}
</style>
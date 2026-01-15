<script setup lang="ts">
import { ref } from "vue";
import NavBreadcrumbDefault from "./components/base/Nav/Breadcrumb/Default.vue";
import NavPaginationDefault from "./components/base/Nav/Pagination/Default.vue";
import NavTabsLine from "./components/base/Nav/Tabs/Line.vue";
import DropdownMenuDefault from "./components/base/Nav/DropdownMenu/Default.vue";
import NavMenubarDesktop from "./components/base/Nav/Menubar/Desktop.vue";
import NavStepperHorizontal from "./components/base/Nav/Stepper/Horizontal.vue";

const menu = [
  { key: "dash", label: "Dashboard", icon: "🏠" },
  {
    key: "course",
    label: "Quản lý khóa học",
    icon: "📚",
    children: [
      { key: "list", label: "Danh sách" },
      { key: "create", label: "Tạo mới" },
    ],
  },
  { key: "calendar", label: "Lịch", icon: "📅" },
  { key: "stat", label: "Thống kê", icon: "📊", badge: "3" },
  { key: "setting", label: "Cấu hình", icon: "⚙️" },
];

const crumbs = [
  { label: "Trang chủ", href: "/" },
  { label: "Khóa học", href: "/khoa-hoc" },
  { label: "Java nâng cao", href: "/khoa-hoc/java" },
];

const tabs = [
  { key: "t1", label: "Tổng quan" },
  { key: "t2", label: "Bài học" },
  { key: "t3", label: "Học viên" },
];

const dropdownItems = [
  { type: "item", label: "Hồ sơ" },
  { type: "item", label: "Cài đặt" },
  { type: "separator" },
  { type: "item", label: "Đăng xuất" },
];

const steps = [
  { label: "Chọn khóa học", state: "completed" },
  { label: "Chọn lịch", state: "active" },
  { label: "Thanh toán", state: "upcoming" },
];

// reactive state
const tabIndex = ref(0);
const page = ref(1);
const drawerOpen = ref(false);

function onSelect(m: any) {
  console.log("select", m);
}
function onNavigate(h: string) {
  console.log("navigate", h);
}
function onSelectItem(i: any) {
  console.log("menu", i);
}
</script>

<template>
  <div class="page">
    <header class="header">
      <div
        class="container"
        style="height: 64px; display: flex; align-items: center; gap: 16px"
      >
        <NavMenubarDesktop
          :menu="menu"
          @toggle-drawer="drawerOpen = true"
          class="flex-1"
        />
        <div
          style="
            margin-left: auto;
            display: flex;
            gap: 8px;
            align-items: center;
          "
        >
          <DropdownMenuDefault :items="dropdownItems" @select="onSelectItem">
            <template>Xin chào, Tuong ▾</template>
          </DropdownMenuDefault>
        </div>
      </div>
    </header>

    <main class="container" style="padding-top: 20px">
      <div class="ui-card mb-4">
        <NavBreadcrumbDefault :items="crumbs" @navigate="onNavigate" />
      </div>

      <div class="ui-card mb-4">
        <NavTabsLine :tabs="tabs" v-model="tabIndex" />
        <div class="mt-4">
          <div v-if="tabIndex === 0">📊 Nội dung: Tổng quan</div>
          <div v-if="tabIndex === 1">📚 Nội dung: Bài học</div>
          <div v-if="tabIndex === 2">👨‍🎓 Nội dung: Học viên</div>
        </div>
      </div>

      <div class="ui-card mb-4 flex-between">
        <div></div>
        <NavPaginationDefault :total="20" v-model="page" />
      </div>

      <div class="ui-card">
        <NavStepperHorizontal :steps="steps" />
      </div>
    </main>
  </div>
</template>

<style>
/* CSS Reset cơ bản để đảm bảo App full màn hình */
html,
body,
#app {
  height: 100%;
  width: 100%;
  margin: 0;
  padding: 0;
  font-family: "Inter", -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto,
    sans-serif;
}
</style>

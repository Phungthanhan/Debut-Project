// src/modules/teaching_management/router.ts
import type { RouteRecordRaw } from "vue-router";

const routes: RouteRecordRaw[] = [
  // 1. Xem lịch dạy & Xác nhận nhận lớp
  {
    path: "/instructor/calendar",
    name: "instructor-calendar",
    component: () => import("./pages/InstructorSchedule.vue"), // Đường dẫn đến file View 1
    meta: { 
      title: "Lịch dạy của tôi",
      role: "INSTRUCTOR" // Chỉ giảng viên mới vào được (nếu cần check)
    },
  },
  
  // 2. Đăng ký lịch rảnh
  {
    path: "/instructor/availability",
    name: "instructor-availability",
    component: () => import("./pages/InstructorAvailability.vue"), // Đường dẫn đến file View 2
    meta: { 
      title: "Đăng ký lịch rảnh",
      role: "INSTRUCTOR" 
    },
  },

  // 3. Thông báo lớp học
  {
    path: "/instructor/notifications",
    name: "instructor-notifications",
    component: () => import("./pages/InstructorNotifications.vue"), // Đường dẫn đến file View 3
    meta: { 
      title: "Thông báo lớp học",
      role: "INSTRUCTOR" 
    },
  }
];

export default routes;
import type { RouteRecordRaw } from "vue-router";

// 2. Define Routes
const lecturerRoutes: RouteRecordRaw[] = [
  {
    path: "/lecturer",
    redirect: "/lecturer/profile",
    meta: { requiresAuth: true },
    children: [
      {
        // Đường dẫn cuối cùng: /lecturer/profile
        path: "profile",
        name: "LecturerProfile",
        component: () => import("@/modules/lecturer/pages/LecturerProfiles.vue"),
        meta: {
          title: "Hồ sơ giảng viên",
          role: 'INSTRUCTOR'
        },
      },
    ],
  },
];

export default lecturerRoutes;

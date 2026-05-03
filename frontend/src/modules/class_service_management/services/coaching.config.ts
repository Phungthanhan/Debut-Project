import { h } from "vue";
import { ElTag, ElTooltip, ElButton, ElSwitch } from "element-plus";
import { ElMessage } from 'element-plus';
import {
  Calendar as CalendarIcon,
  CheckCircle,
  XCircle,
  Trash2,
  Edit,
  CheckSquare,
  Eye,
  User,
  GraduationCap,
  Banknote,
  Headset,
} from "lucide-vue-next";
import type { UserShortInfo } from "@/modules/profiles_roles/services/user.service";

// Import Type & Enum từ Store
import {
  type CoachingSession,
  CoachingStatus,
} from "@/modules/class_service_management/stores/coaching.store";

// 1. Cập nhật StatusMap: Thêm màu cho IN_PROGRESS và ACTIVE
export const statusMap: Record<string, any> = {
  [CoachingStatus.DRAFT]: { type: "info", label: "Bản nháp", effect: "light" },
  [CoachingStatus.SCHEDULED]: {
    type: "warning",
    label: "Chờ duyệt",
    effect: "light",
  },
  [CoachingStatus.CONFIRMED]: {
    type: "primary",
    label: "Đã duyệt",
    color: "#6366f1",
    effect: "dark",
  },
  [CoachingStatus.COMPLETED]: {
    type: "success",
    label: "Hoàn thành",
    effect: "dark",
  },
  [CoachingStatus.CANCELED]: {
    type: "danger",
    label: "Đã hủy",
    effect: "plain",
  },
  [CoachingStatus.IN_PROGRESS]: {
    type: "warning",
    label: "Đang diễn ra",
    effect: "plain",
    color: "#e6a23c",
  },
  [CoachingStatus.ACTIVE]: {
    type: "success",
    label: "Đang hoạt động",
    effect: "light",
  },
  [CoachingStatus.RATED]: { type: "info", label: "RATED", effect: "plain" },
};

const getUserDisplay = (id: number, list: UserShortInfo[]) => {
  const u = list.find((x) => x.id === id);
  return u ? u.fullName || u.email : `ID: ${id}`;
};

// Helper tạo nút Icon
const createIconBtn = (
  tooltip: string,
  iconComponent: any,
  type: "primary" | "success" | "warning" | "danger" | "info" | "default",
  onClick: () => void,
  className: string = "",
) => {
  return h(
    ElTooltip,
    { content: tooltip, placement: "top", effect: "dark" },
    {
      default: () =>
        h(
          ElButton,
          {
            type: type,
            circle: true,
            plain: true,
            size: "small",
            class: `!border-0 hover:!bg-opacity-20 ${className}`,
            onClick: onClick,
          },
          {
            default: () => h(iconComponent, { size: 16 }),
          },
        ),
    },
  );
};

// 🌟 THÊM SỰ KIỆN onToggleCohost VÀO INTERFACE
interface ColumnActions {
  onEdit: (row: CoachingSession) => void;
  onDelete: (id: number) => void;
  onSchedule: (row: CoachingSession) => void;
  onChangeStatus: (
    row: CoachingSession,
    action: "confirm" | "cancel" | "complete",
  ) => void;
  onViewDetail: (row: CoachingSession) => void;
}

export const useCoachingColumns = (
  students: UserShortInfo[],
  instructors: UserShortInfo[],
  operators: UserShortInfo[],
  actions: ColumnActions,
  isAdmin: boolean,
  hasPermission: (perm: string) => boolean,
) => {
  const columns: any[] = [
    // 🌟 Khai báo mảng columns là any[] để tránh lỗi Type của Vue Table
    {
      key: "title",
      label: "Chủ đề Session",
      minWidth: "220px",
      render: (_: any, row: CoachingSession) =>
        h("div", { class: "flex flex-col" }, [
          h(
            "span",
            {
              class:
                "font-bold text-gray-800 text-[15px] hover:text-blue-600 transition-colors cursor-pointer",
            },
            row.title,
          ),
          h(
            "span",
            { class: "text-xs text-gray-400 mt-0.5 truncate max-w-[200px]" },
            row.description || "Không có mô tả",
          ),
        ]),
    },
    {
      key: "info",
      label: "Người tham gia",
      minWidth: "240px",
      render: (_: any, row: any) => {
        const participants = [
          h("div", { class: "flex items-center gap-2 text-xs" }, [
            h(
              "div",
              { class: "bg-blue-100 p-1 rounded-full text-blue-600 shrink-0" },
              h(User, { size: 12 }),
            ),
            h("span", { class: "text-gray-500 w-6 shrink-0" }, "HV:"),
            h(
              "span",
              { class: "font-medium text-gray-700 truncate max-w-[150px]" },
              getUserDisplay(row.studentId, students),
            ),
          ]),
          h("div", { class: "flex items-center gap-2 text-xs" }, [
            h(
              "div",
              {
                class:
                  "bg-indigo-100 p-1 rounded-full text-indigo-600 shrink-0",
              },
              h(GraduationCap, { size: 12 }),
            ),
            h("span", { class: "text-gray-500 w-6 shrink-0" }, "GV:"),
            h(
              "span",
              { class: "font-medium text-gray-700 truncate max-w-[150px]" },
              getUserDisplay(row.instructorId, instructors),
            ),
          ]),
        ];

        if (row.operatorId) {
          let statusColor = "text-orange-500 bg-orange-50 border-orange-200";
          let statusText = "Đang chờ";

          if (row.operatorStatus === "ACCEPTED") {
            statusColor = "text-emerald-600 bg-emerald-50 border-emerald-200";
            statusText = "Đã nhận";
          } else if (row.operatorStatus === "REJECTED") {
            statusColor = "text-red-600 bg-red-50 border-red-200";
            statusText = "Từ chối";
          }

          participants.push(
            h("div", { class: "flex items-center gap-2 text-xs mt-1" }, [
              h(
                "div",
                {
                  class:
                    "bg-orange-100 p-1 rounded-full text-orange-600 shrink-0",
                },
                h(Headset, { size: 12 }),
              ),
              h(
                "span",
                { class: "text-gray-500 w-6 shrink-0 font-semibold" },
                "TG:",
              ),
              h(
                "span",
                { class: "font-medium text-orange-700 truncate max-w-[120px]" },
                getUserDisplay(row.operatorId, operators),
              ),
              h(
                "span",
                {
                  class: `text-[10px] px-1.5 py-0.5 rounded border font-bold ${statusColor}`,
                },
                statusText,
              ),
            ]),
          );
        }

        return h("div", { class: "flex flex-col gap-1.5" }, participants);
      },
    },

    {
      key: "payment",
      label: "Chi phí",
      width: "140px",
      render: (_: any, row: CoachingSession) =>
        h("div", { class: "flex flex-col items-start" }, [
          h(
            "div",
            { class: "flex items-center gap-1 font-bold text-emerald-600" },
            [
              h(Banknote, { size: 14 }),
              new Intl.NumberFormat("vi-VN", {
                style: "currency",
                currency: "VND",
              }).format(row.cost || 0),
            ],
          ),
          row.isPaid
            ? h(
                ElTag,
                {
                  type: "success",
                  size: "small",
                  effect: "light",
                  class: "mt-1 border-0 bg-green-50 text-green-700",
                },
                () => "✔ Đã thanh toán",
              )
            : h(
                ElTag,
                {
                  type: "danger",
                  size: "small",
                  effect: "plain",
                  class: "mt-1 border-0 bg-red-50 text-red-600",
                },
                () => "Chưa thanh toán",
              ),
        ]),
    },
    {
      key: "time",
      label: "Lịch trình",
      width: "180px",
      class: "whitespace-nowrap",
      render: (_: any, row: CoachingSession) =>
        row.startTime
          ? h("div", { class: "text-sm" }, [
              h(
                "div",
                {
                  class:
                    "font-semibold text-gray-700 flex items-center gap-1.5",
                },
                [
                  h(CalendarIcon, { size: 13, class: "text-gray-400" }),
                  new Date(row.startTime).toLocaleDateString("vi-VN"),
                ],
              ),
              h(
                "div",
                { class: "text-xs text-gray-500 mt-1 pl-5" },
                `${new Date(row.startTime).toLocaleTimeString("vi-VN").slice(0, 5)} - ${new Date(row.endTime!).toLocaleTimeString("vi-VN").slice(0, 5)}`,
              ),
            ])
          : h(
              "span",
              {
                class:
                  "text-gray-400 italic text-xs bg-gray-100 px-2 py-1 rounded",
              },
              "Chưa xếp lịch",
            ),
    },
    {
      key: "status",
      label: "Trạng thái",
      width: "130px",
      align: "center",
      render: (val: string) => {
        const c = statusMap[val] || { type: "info", label: val };
        return h(
          ElTag,
          {
            type: c.type,
            effect: c.effect || "light",
            color: c.color,
            style: c.color ? { color: "white", borderColor: c.color } : {},
            class: "font-semibold !border-opacity-50 px-3",
          },
          () => c.label,
        );
      },
    },

    // 🌟 3. CỘT CO-HOST MỚI (Nằm ngay trước Thao tác)

    {
      key: "actions",
      label: "Thao tác",
      width: "180px",
      align: "center",
      class: "text-center whitespace-nowrap sticky right-0 bg-white z-20 shadow-[-4px_0_12px_rgba(0,0,0,0.05)]",
      render: (_: any, row: CoachingSession) => {
        const btns = [];
        const status = row.status!;

        if (
          [
            CoachingStatus.CONFIRMED,
            CoachingStatus.COMPLETED,
            CoachingStatus.IN_PROGRESS,
            CoachingStatus.ACTIVE,
            CoachingStatus.CANCELED,
            CoachingStatus.RATED,
          ].includes(status)
        ) {
          btns.push(
            createIconBtn(
              "Xem chi tiết",
              Eye,
              "primary",
              () => actions.onViewDetail(row),
              "!bg-blue-50 !text-blue-600 hover:!bg-blue-100",
            ),
          );
        }

        if (
          hasPermission("COACHING_UPDATE") &&
          ![
            CoachingStatus.COMPLETED,
            CoachingStatus.CANCELED,
            CoachingStatus.RATED,
          ].includes(status)
        ) {
          btns.push(
            createIconBtn(
              "Chỉnh sửa",
              Edit,
              "info",
              () => actions.onEdit(row),
              "!text-gray-500 hover:!text-blue-500",
            ),
          );
        }

        if (
          hasPermission("COACHING_MANAGE_SCHEDULE") &&
          [CoachingStatus.DRAFT, CoachingStatus.SCHEDULED].includes(status)
        ) {
          btns.push(
            createIconBtn(
              "Xếp lịch",
              CalendarIcon,
              "warning",
              () => actions.onSchedule(row),
              "!text-orange-500 hover:!bg-orange-50",
            ),
          );
        }

        if (
          hasPermission("COACHING_MANAGE_SCHEDULE") &&
          status === CoachingStatus.SCHEDULED
        ) {
          const isOperatorReady = !row.operatorId || row.operatorStatus === "ACCEPTED";
          const isPaid = !!row.isPaid; 
          
          if (isOperatorReady && isPaid) {
              btns.push(
                createIconBtn(
                  "Duyệt & Mở lớp",
                  CheckCircle,
                  "success",
                  () => actions.onChangeStatus(row, "confirm"),
                  "!text-teal-600 hover:!bg-teal-50",
                ),
              );
          } else {
              let warningMsg = "Chưa thể duyệt: ";
              if (!isPaid && !isOperatorReady) {
                  warningMsg += "Học viên chưa thanh toán & Chờ Trợ giảng xác nhận.";
              } else if (!isPaid) {
                  warningMsg += "Học viên chưa thanh toán học phí.";
              } else if (!isOperatorReady) {
                  warningMsg += "Chờ Trợ giảng xác nhận lịch trực.";
              }

              btns.push(
                createIconBtn(
                  warningMsg,
                  CheckCircle,
                  "info",
                  () => {
                    ElMessage.warning(warningMsg);
                  },
                  "!text-gray-300 !cursor-not-allowed", 
                ),
              );
          }
        }

        if (
          hasPermission("COACHING_MANAGE_SCHEDULE") &&
          [
            CoachingStatus.CONFIRMED,
            CoachingStatus.IN_PROGRESS,
            CoachingStatus.ACTIVE,
          ].includes(status)
        ) {
          const now = new Date();
          const endTime = row.endTime ? new Date(row.endTime) : null;
          const isPastEndTime = endTime && now > endTime;
          if (isPastEndTime) {
              btns.push(
                createIconBtn(
                  "Xác nhận hoàn thành",
                  CheckSquare,
                  "success",
                  () => actions.onChangeStatus(row, "complete"),
                  "!text-emerald-600 hover:!bg-emerald-50",
                ),
              );
          } else {

               btns.push(
                createIconBtn(
                  "Chưa thể hoàn thành (Chưa hết giờ học)",
                  CheckSquare,
                  "info",
                  () => {
                     ElMessage.warning("Khóa học chưa kết thúc!");
                  },
                  "!text-gray-300 !cursor-not-allowed", // CSS làm mờ và đổi con trỏ
                ),
              );
          }
        }

        if (
          hasPermission("COACHING_DELETE") &&
          status === CoachingStatus.DRAFT
        ) {
          btns.push(
            createIconBtn(
              "Xóa bản nháp",
              Trash2,
              "danger",
              () => row.id && actions.onDelete(row.id),
              "!text-red-400 hover:!bg-red-50 hover:!text-red-600",
            ),
          );
        }

        if (
          hasPermission("COACHING_MANAGE_SCHEDULE") &&
          [CoachingStatus.SCHEDULED, CoachingStatus.CONFIRMED].includes(status)
        ) {
          btns.push(
            createIconBtn(
              "Hủy bỏ lớp học",
              XCircle,
              "danger",
              () => actions.onChangeStatus(row, "cancel"),
              "!text-gray-400 hover:!text-red-500",
            ),
          );
        }

        return h(
          "div",
          { class: "flex items-center justify-center gap-1" },
          btns,
        );
      },
    },
  ];

  if (isAdmin) {
    columns.splice(2, 0, {
      key: "createdBy",
      label: "Người tạo",
      width: "140px",
      render: (_: any, row: CoachingSession) => {
        const creatorIdOrEmail = (row as any).createdBy;
        let displayName = "System";

        if (creatorIdOrEmail) {
          const id = Number(creatorIdOrEmail);
          if (!isNaN(id)) {
            const allUsers = [...students, ...instructors, ...operators];
            const foundUser = allUsers.find((u) => u.id === id);

            if (foundUser) {
              const name =
                foundUser.fullName ||
                (foundUser.email ? foundUser.email.split("@")[0] : "");
              displayName = name ? String(name) : `ID: ${id}`;
            } else {
              displayName = `ID: ${id}`;
            }
          } else if (typeof creatorIdOrEmail === "string") {
            const allUsers = [...students, ...instructors, ...operators];
            const foundUser = allUsers.find(
              (u) => u.email === creatorIdOrEmail,
            );

            if (foundUser && foundUser.fullName) {
              displayName = foundUser.fullName;
            } else {
              displayName = creatorIdOrEmail.split("@")[0] || "Unknown";
            }
          }
        }

        return h(
          "div",
          {
            class:
              "text-[11.5px] font-medium text-slate-600 text-center bg-slate-100 border border-slate-200 rounded-md py-1 px-2 truncate cursor-help",
            title: `Tài khoản: ${creatorIdOrEmail}`,
          },
          displayName,
        );
      },
    });
  }
  return columns;
};

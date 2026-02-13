import { h } from "vue";
import { ElTag, ElTooltip, ElButton } from "element-plus";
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
} from "lucide-vue-next";
import type { UserShortInfo } from "@/modules/user/services/user.service";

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
    label: "Chờ duyệt", // Đổi tên cho hợp ngữ cảnh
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
    type: "warning", // Màu cam
    label: "Đang diễn ra",
    effect: "plain",
    color: "#e6a23c",
  },
  [CoachingStatus.ACTIVE]: {
    type: "success",
    label: "Đang hoạt động",
    effect: "light",
  },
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
  actions: ColumnActions,
  isAdmin: boolean,
) => {
  const columns = [
    // ... (Giữ nguyên các cột Title, Info, Payment, Time như cũ) ...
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
      render: (_: any, row: any) =>
        h("div", { class: "flex flex-col gap-1.5" }, [
          h("div", { class: "flex items-center gap-2 text-xs" }, [
            h(
              "div",
              { class: "bg-blue-100 p-1 rounded-full text-blue-600" },
              h(User, { size: 12 }),
            ),
            h("span", { class: "text-gray-500 w-6" }, "HV:"),
            h(
              "span",
              { class: "font-medium text-gray-700 truncate max-w-[150px]" },
              getUserDisplay(row.studentId, students),
            ),
          ]),
          h("div", { class: "flex items-center gap-2 text-xs" }, [
            h(
              "div",
              { class: "bg-indigo-100 p-1 rounded-full text-indigo-600" },
              h(GraduationCap, { size: 12 }),
            ),
            h("span", { class: "text-gray-500 w-6" }, "GV:"),
            h(
              "span",
              { class: "font-medium text-gray-700 truncate max-w-[150px]" },
              getUserDisplay(row.instructorId, instructors),
            ),
          ]),
        ]),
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

    // 👇 6. LOGIC NÚT BẤM (QUAN TRỌNG NHẤT)
    {
      key: "actions",
      label: "Thao tác",
      width: "180px", // Tăng width để chứa đủ nút
      align: "center",
      fixed: "right",
      render: (_: any, row: CoachingSession) => {
        const btns = [];
        const status = row.status!;

        // --- NHÓM 1: XEM CHI TIẾT ---
        // Luôn hiện cho Admin, hoặc hiện khi đã chốt lịch/hoàn thành
        if (
          [
            CoachingStatus.CONFIRMED,
            CoachingStatus.COMPLETED,
            CoachingStatus.IN_PROGRESS,
            CoachingStatus.ACTIVE,
            CoachingStatus.CANCELED,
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

        // --- NHÓM 2: CHỈNH SỬA & XẾP LỊCH ---
        // Chỉ hiện khi chưa hoàn thành/hủy
        // DRAFT, SCHEDULED, ACTIVE, IN_PROGRESS, CONFIRMED đều được sửa (Admin quyền năng)
        if (
          ![CoachingStatus.COMPLETED, CoachingStatus.CANCELED].includes(status)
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

        // Nút Xếp lịch: Chỉ hiện khi DRAFT hoặc SCHEDULED (chưa duyệt)
        // Hoặc nếu muốn Admin đổi lịch khi đang chạy thì thêm ACTIVE vào đây
        if (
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

        // --- NHÓM 3: DUYỆT (CONFIRM) ---
        // QUAN TRỌNG: Chỉ hiện khi trạng thái là SCHEDULED (Đã xếp lịch xong chờ duyệt)
        if (status === CoachingStatus.SCHEDULED) {
          btns.push(
            createIconBtn(
              "Duyệt & Mở lớp",
              CheckCircle,
              "success",
              () => actions.onChangeStatus(row, "confirm"),
              "!text-teal-600 hover:!bg-teal-50",
            ),
          );
        }

        // --- NHÓM 4: HOÀN THÀNH (COMPLETE) ---
        // Chỉ hiện khi lớp Đang chạy (Confirmed/Active/InProgress)
        if (
          [
            CoachingStatus.CONFIRMED,
            CoachingStatus.IN_PROGRESS,
            CoachingStatus.ACTIVE,
          ].includes(status)
        ) {
          btns.push(
            createIconBtn(
              "Xác nhận hoàn thành",
              CheckSquare,
              "success",
              () => actions.onChangeStatus(row, "complete"),
              "!text-emerald-600 hover:!bg-emerald-50",
            ),
          );
        }

        // --- NHÓM 5: XÓA (DELETE) ---
        // Logic chuẩn: Chỉ xóa bản ghi khỏi DB khi nó là NHÁP (DRAFT).
        // Các trạng thái khác phải dùng HỦY (CANCEL).
        if (status === CoachingStatus.DRAFT) {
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

        // --- NHÓM 6: HỦY (CANCEL) ---
        // Hủy lớp khi đã lên lịch hoặc đang chạy
        if (
          [
            CoachingStatus.SCHEDULED,
            CoachingStatus.CONFIRMED,
            CoachingStatus.ACTIVE,
            CoachingStatus.IN_PROGRESS,
          ].includes(status)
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

  // Nếu là Admin, hiện thêm cột "Người tạo" để biết lớp của ai
  if (isAdmin) {
    columns.splice(2, 0, {
      key: "createdBy",
      label: "Người tạo",
      width: "120px",
      render: (_: any, row: CoachingSession) =>
        h(
          "div",
          {
            class:
              "text-[11px] text-gray-400 text-center bg-gray-50 rounded py-1",
          },
          (row as any).createdBy?.split("@")[0] || "System",
        ),
    } as any);
  }
  return columns;
};
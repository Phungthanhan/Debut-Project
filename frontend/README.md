📂 Hướng dẫn Cấu trúc Dự án Frontend (Goalin Project)
Tài liệu này quy định cách tổ chức thư mục và đặt tên file cho dự án Frontend (Vue 3 + TypeScript). Mục tiêu: Giúp 5 thành viên code song song các module (User, Class, Voucher...) mà không bị xung đột (conflict) code.

1. Cây thư mục tổng quan (src/)
Plaintext

src/
├── assets/              # Chứa tài nguyên tĩnh (Ảnh, Logo, CSS global)
├── components/          # CHỈ chứa các component dùng chung cho TOÀN BỘ dự án
│   └── common/          # Ví dụ: ButtonCustom.vue, DatePickerCustom.vue
├── layouts/             # Các khung bố cục trang web
│   ├── AuthLayout.vue   # Layout trắng (Dùng cho Login/Register)
│   └── AdminLayout.vue  # Layout chính (Có Sidebar, Header, Footer)
├── router/              # Cấu hình đường dẫn (URL)
│   └── index.ts
├── stores/              # Quản lý State (Pinia) - Chia file theo nghiệp vụ
│   ├── auth.store.ts    # Lưu Token, User Info
│   ├── class.store.ts   # Logic gọi API Lớp học
│   └── user.store.ts    # Logic gọi API User
├── utils/               # Các hàm tiện ích (Helper functions)
│   ├── request.ts       # Cấu hình Axios (Tự động gắn Token - KHÔNG SỬA FILE NÀY)
│   └── format.ts        # Hàm format ngày tháng, tiền tệ...
├── views/               # GIAO DIỆN CHÍNH (QUAN TRỌNG NHẤT)
│   ├── auth/            # Module Xác thực
│   ├── dashboard/       # Module Trang chủ
│   ├── class-management/# Module Quản lý Lớp học (Của team Class)
│   ├── user-management/ # Module Quản lý User (Của team User)
│   └── voucher/         # Module Voucher (Của team Voucher)
├── App.vue              # Component gốc
└── main.ts              # File khởi chạy (Cấu hình Element Plus, Pinia...)
2. Chi tiết trách nhiệm từng thư mục
🟢 views/ (Khu vực làm việc chính)
Đây là nơi chứa các màn hình (Page). Chúng ta áp dụng cấu trúc Module-based.

Quy tắc: Team nào làm module nào thì chỉ được tạo/sửa file trong thư mục module đó.

Ví dụ:

Bạn làm chức năng Lớp học, bạn sẽ làm việc trong views/class-management/.

Nếu màn hình "Tạo lớp" quá phức tạp, hãy tạo thư mục con components bên trong thư mục module đó.

Plaintext

views/class-management/
├── ClassListView.vue       # Màn hình danh sách
├── ClassCreateView.vue     # Màn hình tạo mới
└── components/             # Component chỉ dùng riêng cho module Class
    └── ClassForm.vue       
❌ KHÔNG để component riêng của Class ra ngoài src/components chung.

🟢 stores/ (Quản lý dữ liệu & API)
Mỗi module nghiệp vụ sẽ có 1 file store riêng tương ứng.

class.store.ts: Chứa các hàm fetchClasses, createClass...

user.store.ts: Chứa các hàm fetchUsers, banUser...

Quy tắc:

Luôn import request từ @/utils/request để gọi API.

Không viết logic gọi API trực tiếp trong file .vue. Hãy viết trong store rồi gọi ra.

🟢 utils/ (Công cụ hỗ trợ)
request.ts: Đã được Leader cấu hình sẵn Interceptor (tự động gắn Token vào header, tự động đá về Login khi hết hạn). Các thành viên vui lòng không sửa file này trừ khi có yêu cầu.

format.ts: Dùng để hiển thị dữ liệu đẹp (Ngày tháng, Tiền tệ).

Ví dụ: Muốn hiển thị giá tiền, import hàm formatCurrency từ đây, đừng tự ngồi toLocaleString thủ công.

🟢 layouts/
Nếu tạo trang mới nằm trong phần quản trị (có menu bên trái), hãy bọc nó bởi AdminLayout.

Nếu tạo trang public (landing page) hoặc login, dùng AuthLayout.

3. Quy trình thêm một chức năng mới (Workflow)
Giả sử bạn được giao task: "Làm màn hình danh sách học viên". Bạn cần làm 3 bước:

Bước 1: Tạo Store (Logic)

Vào stores/, tạo file student.store.ts.

Viết hàm getAllStudents() gọi API Backend.

Bước 2: Tạo View (Giao diện)

Vào views/, tạo thư mục student-management/.

Tạo file StudentListView.vue.

Dùng Element Plus (el-table, el-button) để vẽ giao diện.

Gọi store ở Bước 1 ra để lấy dữ liệu đổ vào bảng.

Bước 3: Khai báo Router (Đường dẫn)

Vào router/index.ts.

Thêm object đường dẫn:

TypeScript

{
  path: '/students',
  component: () => import('@/views/student-management/StudentListView.vue'),
  meta: { layout: 'admin' } // Đánh dấu dùng layout Admin
}
4. Một số quy tắc Code (Convention)
Tên File Vue: Dùng PascalCase (Viết hoa chữ cái đầu mỗi từ).

✅ ClassListView.vue

❌ class_list.vue, classList.vue

Tên thư mục: Dùng kebab-case (chữ thường nối gạch ngang).

✅ class-management

❌ ClassManagement

Tuyệt đối không Hardcode:

Không gõ cứng http://localhost:8080 trong file Vue. Hãy dùng biến môi trường hoặc file request.ts.

🗺️ SƠ ĐỒ KIẾN TRÚC ROUTER - MODULE COACHING GROUP
(Student Flow)
[Bắt đầu] 
 ├── 📝 Khảo sát định hướng (/coaching-group/orientation)
 │    └── Bấm "Tiếp tục" 
 │         ↓
 ├── 🎯 Lộ trình Đề xuất (/coaching-group/suggested-pathway)
 │    ├── Bấm "Làm lại khảo sát" ↺ Quay lại bước trên
 │    └── Bấm "Đăng ký" 
 │         ↓
 ├── 💳 Đặt cọc & Chọn giờ (/coaching-group/booking/:id)
 │    ├── Trả qua VNPay ──> Cổng VNPay ──> 🧾 Kết quả (/coaching-group/payment-result)
 │    └── Trả bằng Ví ──> Thanh toán ngay
 │         ↓
 ├── ⏳ Bể chờ Ghép Lớp (/coaching-group/waiting-pool)
 │    ├── (AI đang quét...)
 │    ├── Bấm "Yêu cầu hoàn tiền" ──> 💸 Form Hoàn tiền (/coaching-group/refund-request/:id)
 │    │                                    └── Xác nhận Hủy ──> 👛 Tới trang Ví Tín Dụng
 │    └── (AI quét xong -> Trạng thái MATCHED)
 │         ↓
 ├── ✅ Thanh toán Nốt 70% (/coaching-group/matched/:id)
 │    └── Bấm "Thanh toán & Vào lớp" 
 │         ↓
[Kết thúc] ──> 🚀 Chuyển hướng về Dashboard Hệ thống (/enrollment/dashboard)

[Tiện ích riêng]
 └── 👛 Ví Tín Dụng (/coaching-group/wallet) - Xem số dư, lịch sử, rút tiền.
2. 👑 Cấu trúc Quản trị (Admin & Manager Tree)
Hệ thống trang Admin đa phần là các trang quản lý độc lập (quản lý qua Sidebar).

Plaintext
/admin
 └── /coaching-group
      ├── /surveys                  # 📊 Quản lý Khảo sát
      │    └── /builder/:id?        #    ↳ 🛠️ Tạo / Sửa bài Khảo sát
      │
      ├── /tags                     # 🏷️ Quản lý Thẻ (Tags) hệ thống
      ├── /blueprints               # 📚 Quản lý Giáo trình (Blueprint)
      ├── /pathways                 # 📦 Quản lý Gói Lộ Trình (Pathway)
      │
      ├── /pool-heatmap             # 🗺️ Biểu đồ Nhiệt & Giám sát Bể chờ (Pool)
      ├── /class-manager            # 🏫 Quản lý Lớp học (Active/Draft/Closed)
      │
      ├── /refund-rules             # ⚖️ Cấu hình Luật Rút/Hoàn tiền
      └── /withdrawals              # 💰 Kế toán: Duyệt lệnh rút tiền
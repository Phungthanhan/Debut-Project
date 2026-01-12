import axios from 'axios';

// 1. Tạo instance (Bản sao) của axios với cấu hình chung
const request = axios.create({
    baseURL: 'http://localhost:8080/api/v1', // Trỏ về Java Backend
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    }
});

// 2. Request Interceptor (Chặn trước khi gửi đi)
// Tác dụng: Tự động móc Token trong túi (localStorage) ra gắn vào Header
request.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('accessToken');
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

// 3. Response Interceptor (Chặn sau khi nhận về)
// Tác dụng: Nếu Backend báo lỗi 401 (Token hết hạn/Fake), tự động đá về trang Login
request.interceptors.response.use(
    (response) => {
        return response.data; // Lấy luôn data, bỏ qua wrapper của axios
    },
    (error) => {
        if (error.response && error.response.status === 401) {
            // Token hết hạn hoặc không hợp lệ -> Xóa token -> Đá về login
            localStorage.removeItem('accessToken');
            window.location.href = '/login';
        }
        return Promise.reject(error);
    }
);

export default request;
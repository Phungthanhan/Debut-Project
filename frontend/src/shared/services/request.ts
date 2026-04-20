//frontend/src/shared/services/request.ts
import axios, { type AxiosInstance, type AxiosError, type InternalAxiosRequestConfig } from 'axios';

// 1. Cấu hình chung
const baseURL = 'http://localhost:8080/api/v1';

const request: AxiosInstance = axios.create({
    baseURL,
    timeout: 60000, 
    headers: {
        'Content-Type': 'application/json'
    }
});

// --- BIẾN QUẢN LÝ REFRESH TOKEN ---
let isRefreshing = false; 
let failedQueue: any[] = []; 

// Hàm xử lý hàng đợi: Duyệt qua các request đang chờ và quyết định Retry hoặc Reject
const processQueue = (error: any, token: string | null = null) => {
    failedQueue.forEach((prom) => {
        if (error) {
            prom.reject(error); // Nếu refresh thất bại, từ chối tất cả request đang chờ
        } else {
            prom.resolve(token); // Nếu thành công, trả về token mới cho request tiếp tục
        }
    });
    failedQueue = [];
};

// 2. Request Interceptor: Gắn Token vào Header
request.interceptors.request.use(
    (config: InternalAxiosRequestConfig) => {
        const token = localStorage.getItem('accessToken');
        if (token && config.headers) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

request.interceptors.response.use(
    (response) => {
        return response.data; 
    },
    async (error: AxiosError) => {
        const originalRequest: any = error.config;

        // --- GLOBAL ERROR HANDLING CHO CÁC LỖI NGHIỆP VỤ (400, 403, 404, 409) ---
        // Bắt các lỗi có message từ Backend (như "Bạn đã đăng ký lớp học này rồi")
        if (error.response && error.response.status !== 401) {
            const data = error.response.data as any;
            
            // Backend của bạn trả về cấu trúc có trường "message"
            const errorMessage = data?.message || 'Có lỗi xảy ra, vui lòng thử lại sau.';
            
            // 🔥 GỌI TOAST TẠI ĐÂY ĐỂ BÁO CHO NGƯỜI DÙNG
            // toast.error(errorMessage); 
            console.error('[API Error]:', errorMessage); // Tạm log ra nếu chưa gắn Toast
            
            // Vẫn reject để component nào cần xử lý loading state (như tắt spinner) thì vẫn bắt được
            return Promise.reject(error);
        }

        // --- LOGIC REFRESH TOKEN (401) (GIỮ NGUYÊN HOÀN TOÀN CỦA BẠN) ---
        if (error.response?.status !== 401 || originalRequest._retry) {
            return Promise.reject(error);
        }

        // 🌟 BƯỚC QUAN TRỌNG: KIỂM TRA CỜ "SKIP-AUTH"
        // Nếu API này được thiết kế là có thể public (vd: lấy danh sách test), 
        // ta không cần cố gắng Refresh Token hay Redirect làm gì, cứ trả về lỗi rỗng để trang không sập.
        if (originalRequest.headers && originalRequest.headers['Skip-Auth-Redirect'] === 'true') {
            return Promise.reject(error); // Bỏ qua toàn bộ logic bên dưới
        }

        if (isRefreshing) {
            // Trả về một Promise "treo" để đưa request này vào hàng đợi
            return new Promise(function(resolve, reject) {
                failedQueue.push({ resolve, reject });
            })
            .then((token) => {
                // Khi Promise này được resolve (tức là đã có token mới)
                // Gắn token mới vào header và gọi lại request cũ
                originalRequest.headers['Authorization'] = 'Bearer ' + token;
                return request(originalRequest);
            })
            .catch((err) => {
                return Promise.reject(err);
            });
        }

        // TRƯỜNG HỢP 2: Đây là request đầu tiên phát hiện lỗi 401 -> Tiến hành Refresh
        originalRequest._retry = true; // Đánh dấu đã thử lại
        isRefreshing = true;

        try {
            const refreshToken = localStorage.getItem('refreshToken');
            
            // Nếu không có refreshToken (VD: user chưa từng login) -> Logout luôn
            if (!refreshToken) {
                throw new Error('No refresh token available');
            }

            // Gọi API Refresh (Dùng axios trần để tránh loop interceptor của instance 'request')
            // Lưu ý: Đường dẫn phải chuẩn theo API của bạn: /auth/refresh
            const { data } = await axios.post(`${baseURL}/auth/refresh`, {
                refreshToken: refreshToken
            });

            // Giả sử API trả về: { code: 1000, result: { accessToken: "...", refreshToken: "..." } }
            if (data && data.code === 1000) {
                // 1. Lưu token mới vào Storage
                const newAccessToken = data.result.accessToken;
                const newRefreshToken = data.result.refreshToken; // Nếu backend có trả về refresh token mới
                
                localStorage.setItem('accessToken', newAccessToken);
                if (newRefreshToken) {
                    localStorage.setItem('refreshToken', newRefreshToken);
                }

                // 2. Cập nhật header mặc định cho các request sau này
                request.defaults.headers.common['Authorization'] = `Bearer ${newAccessToken}`;
                
                // 3. Xử lý hàng đợi: Báo cho các request đang chờ biết là "Có token rồi, chạy đi"
                processQueue(null, newAccessToken);

                // 4. Gọi lại request ban đầu (cái vừa bị lỗi 401)
                originalRequest.headers['Authorization'] = `Bearer ${newAccessToken}`;
                return request(originalRequest);
            } else {
                // API Refresh trả về lỗi (VD: Refresh token cũng hết hạn hoặc bị thu hồi)
                throw new Error('Refresh token invalid');
            }

        } catch (refreshError) {
            // Refresh thất bại hoàn toàn -> Logout sạch sẽ
            processQueue(refreshError, null);
            
            // Xóa sạch dữ liệu Client
            localStorage.removeItem('accessToken');
            localStorage.removeItem('refreshToken');
            localStorage.removeItem('userRole');
            
            // Điều hướng về trang login
            // Dùng window.location để reload lại app cho sạch state
            window.location.href = '/auth/login';
            
            return Promise.reject(refreshError);
        } finally {
            // Dù thành công hay thất bại, cũng tắt cờ busy
            isRefreshing = false;
        }
    }
);

export default request;
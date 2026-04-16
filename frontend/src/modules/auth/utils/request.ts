import axios, { type AxiosInstance, type AxiosError, type InternalAxiosRequestConfig } from 'axios';

// 1. Cấu hình chung
const baseURL = 'http://localhost:8080/api/v1';

const request: AxiosInstance = axios.create({
    baseURL,
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    }
});

// --- BIẾN QUẢN LÝ REFRESH TOKEN ---
let isRefreshing = false; 
let failedQueue: any[] = []; 

const processQueue = (error: any, token: string | null = null) => {
    failedQueue.forEach((prom) => {
        if (error) {
            prom.reject(error); 
        } else {
            prom.resolve(token); 
        }
    });
    failedQueue = [];
};

// 2. Request Interceptor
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

// 3. Response Interceptor (ĐÃ SỬA LỖI RELOAD TẠI ĐÂY)
request.interceptors.response.use(
    (response) => {
        return response.data; 
    },
    async (error: AxiosError) => {
        const originalRequest: any = error.config;

        // ⚠️ QUAN TRỌNG: Nếu lỗi xảy ra ngay tại API Login -> Trả lỗi về luôn để hiển thị thông báo "Sai mật khẩu"
        // Không cố refresh token trong trường hợp này.
        if (originalRequest.url && (originalRequest.url.includes('/auth/login') || originalRequest.url.includes('/login'))) {
             return Promise.reject(error);
        }

        // Nếu lỗi không phải 401 hoặc request này đã từng retry rồi -> Bỏ qua
        if (error.response?.status !== 401 || originalRequest._retry) {
            return Promise.reject(error);
        }

        // --- BẮT ĐẦU LOGIC REFRESH TOKEN ---
        if (isRefreshing) {
            return new Promise(function(resolve, reject) {
                failedQueue.push({ resolve, reject });
            })
            .then((token) => {
                originalRequest.headers['Authorization'] = 'Bearer ' + token;
                return request(originalRequest);
            })
            .catch((err) => {
                return Promise.reject(err);
            });
        }

        originalRequest._retry = true; 
        isRefreshing = true;

        try {
            const refreshToken = localStorage.getItem('refreshToken');
            
            if (!refreshToken) {
                throw new Error('No refresh token available');
            }

            const { data } = await axios.post(`${baseURL}/auth/refresh`, {
                refreshToken: refreshToken
            });

            if (data && data.code === 1000) {
                const newAccessToken = data.result.accessToken;
                const newRefreshToken = data.result.refreshToken; 
                
                localStorage.setItem('accessToken', newAccessToken);
                if (newRefreshToken) {
                    localStorage.setItem('refreshToken', newRefreshToken);
                }

                request.defaults.headers.common['Authorization'] = `Bearer ${newAccessToken}`;
                processQueue(null, newAccessToken);

                originalRequest.headers['Authorization'] = `Bearer ${newAccessToken}`;
                return request(originalRequest);
            } else {
                throw new Error('Refresh token invalid');
            }

        } catch (refreshError) {
            processQueue(refreshError, null);
            localStorage.removeItem('accessToken');
            localStorage.removeItem('refreshToken');
            localStorage.removeItem('userRole'); // Xóa cả role nếu có
            
            window.location.href = '/auth/login';
            
            return Promise.reject(refreshError);
        } finally {
            isRefreshing = false;
        }
    }
);

export default request;
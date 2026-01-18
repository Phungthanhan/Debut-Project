import dayjs from 'dayjs';

// Định dạng ngày giờ: 12/01/2026 14:30
export const formatDate = (date: string | Date | undefined, format: string = 'DD/MM/YYYY HH:mm') => {
    if (!date) return '';
    return dayjs(date).format(format);
};

// Định dạng chỉ ngày: 12/01/2026
export const formatOnlyDate = (date: string | Date | undefined) => {
    if (!date) return '';
    return dayjs(date).format('DD/MM/YYYY');
};

// Định dạng tiền tệ Việt Nam: 500.000 đ
export const formatCurrency = (amount: number | undefined) => {
    if (amount === undefined || amount === null) return '0 đ';
    
    return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency: 'VND',
    }).format(amount);
};

// Định dạng trạng thái lớp học (Ví dụ dùng cho thẻ Tag của Element Plus)
// Trả về màu sắc (type) và chữ hiển thị (label)
export const formatClassStatus = (status: string) => {
    switch (status) {
        case 'open':
            return { type: 'success', label: 'Đang mở' }; // Màu xanh lá
        case 'confirmed':
            return { type: 'primary', label: 'Đã chốt' }; // Màu xanh dương
        case 'completed':
            return { type: 'info', label: 'Hoàn thành' }; // Màu xám
        case 'cancelled':
            return { type: 'danger', label: 'Đã hủy' };   // Màu đỏ
        default:
            return { type: '', label: 'Nháp' };
    }
};
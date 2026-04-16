import request from '@/shared/services/request';

export const getNotificationTemplates = () => {
    return request.get('/admin/notification-templates');
};

export const updateTemplateBrevoId = (id: number, brevoTemplateId: number) => {
    return request.patch(`/admin/notification-templates/${id}/brevo-id`, { brevoTemplateId });
};

// 🔥 2 HÀM MỚI CHO GIAI ĐOẠN 2
export const getBrevoTemplatesList = () => {
    return request.get('/admin/notification-templates/brevo-list');
};

export const createTemplateOnBrevo = (id: number) => {
    return request.post(`/admin/notification-templates/${id}/create-on-brevo`);
};
export const createEmptyTemplateOnBrevo = (id: number) => {
    return request.post(`/admin/notification-templates/${id}/create-empty-on-brevo`);
};
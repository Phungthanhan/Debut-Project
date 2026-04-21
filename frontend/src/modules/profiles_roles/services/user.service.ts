import request from "@/shared/services/request"; 

export interface UserShortInfo {
    id: number;
    email: string;
    fullName?: string; // Nếu có
    roles?: { name: string }[];
}

export const UserService = {
    // Lấy danh sách user theo role
    getByRole(role: string) {
        return request.get(`/admin/users/by-role?role=${role}`);
    },
    getMyInfo() {
        return request.get('/users/me');
    },
    getAvailableOperators() {
    return request.get("/admin/users/operators");
  },
    updateMyInfo(payload: any) {
        return request.put('/users/me', payload); 
    },
  searchStudents: async (keyword: string) => {
    return request.get('/admin/users/search', { params: { q: keyword } });
  },
};
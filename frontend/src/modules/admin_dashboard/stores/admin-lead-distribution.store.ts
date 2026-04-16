import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import AdminLeadDistributionService, { type LeadDistributionData, type SaleStaff } from '../services/admin-lead-distribution.service';

export const useLeadDistributionStore = defineStore('adminLeadDistributionStore', () => {
  const leads = ref<LeadDistributionData[]>([]);
  const salesStaff = ref<SaleStaff[]>([]);
  const loading = ref(false);
  const assigning = ref(false);

  const fetchData = async () => {
    loading.value = true;
    try {
      const [leadsRes, staffRes] = await Promise.all([
        AdminLeadDistributionService.getAllLeads(),
        AdminLeadDistributionService.getSalesStaffList()
      ]);
      
      if (leadsRes.code === 1000) leads.value = leadsRes.result || [];
      if (staffRes.code === 1000) salesStaff.value = staffRes.result || [];
    } catch (e: any) {
      ElMessage.error('Lỗi khi tải dữ liệu điều phối');
    } finally {
      loading.value = false;
    }
  };

  const assignLead = async (leadId: number, newAssigneeId: number) => {
    assigning.value = true;
    try {
      const res = await AdminLeadDistributionService.assignLead(leadId, { assignee_id: newAssigneeId });
      if (res.code === 1000) {
        ElMessage.success('Đã điều chuyển khách hàng thành công!');
        
        // Optimistic UI Update: Cập nhật người phụ trách ngay trên bảng mà không cần tải lại API
        const targetLead = leads.value.find(l => l.id === leadId);
        if (targetLead) targetLead.assigned_to = newAssigneeId;
        
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi điều chuyển khách hàng');
    } finally {
      assigning.value = false;
    }
    return false;
  };

  return { leads, salesStaff, loading, assigning, fetchData, assignLead };
});
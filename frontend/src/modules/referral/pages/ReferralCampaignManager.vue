<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6 flex justify-between items-center">
      <h1 class="text-2xl font-bold text-gray-800">Cấu hình Chiến dịch Referral</h1>
      <button @click="openCampaignModal" class="bg-blue-600 text-white px-4 py-2 rounded shadow hover:bg-blue-700">
        + Tạo Chiến dịch Mới
      </button>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <div class="bg-white p-4 rounded-lg shadow border border-gray-200 col-span-1">
        <h2 class="text-lg font-semibold border-b pb-2 mb-4">Danh sách Chiến dịch</h2>
        <ul class="space-y-3">
          <li 
            v-for="camp in campaigns" 
            :key="camp.id"
            @click="selectCampaign(camp)"
            class="p-3 border rounded cursor-pointer transition"
            :class="selectedCampaign?.id === camp.id ? 'bg-blue-50 border-blue-400' : 'hover:bg-gray-50'"
          >
            <div class="flex justify-between items-center">
              <span class="font-medium">{{ camp.name }}</span>
              <span :class="camp.isActive ? 'text-green-500' : 'text-gray-400'" class="text-sm">
                ● {{ camp.isActive ? 'Đang chạy' : 'Tạm dừng' }}
              </span>
            </div>
            <div class="text-xs text-gray-500 mt-1">
              {{ formatDate(camp.startAt) }} - {{ formatDate(camp.endAt) }}
            </div>
          </li>
          <li v-if="campaigns.length === 0" class="text-center text-sm text-gray-400 py-4">
            Chưa có chiến dịch nào
          </li>
        </ul>
      </div>

      <div class="bg-white p-4 rounded-lg shadow border border-gray-200 col-span-2">
        <div v-if="!selectedCampaign" class="text-center text-gray-500 py-20">
          Hãy chọn một chiến dịch bên trái để cấu hình quy tắc thưởng.
        </div>
        
        <div v-else>
          <div class="flex justify-between items-center border-b pb-2 mb-4">
            <h2 class="text-lg font-semibold">
              Quy tắc thưởng: <span class="text-blue-600">{{ selectedCampaign.name }}</span>
            </h2>
            <button @click="openRuleModal(null)" class="bg-green-600 text-white px-3 py-1.5 text-sm rounded hover:bg-green-700">
              + Thêm Quy tắc
            </button>
          </div>

          <div v-if="rules.length === 0" class="text-center text-gray-400 py-10">
            Chưa có quy tắc nào. Hệ thống sẽ không phát thưởng.
          </div>

          <div v-for="rule in rules" :key="rule.id!" class="border rounded p-4 mb-4 relative bg-gray-50">
            <div class="absolute top-4 right-4 space-x-2">
              <button @click="openRuleModal(rule)" class="text-blue-500 hover:text-blue-700 text-sm">Sửa</button>
              <button @click="deleteRule(rule.id)" class="text-red-500 hover:text-red-700 text-sm">Xóa</button>
            </div>

            <div class="flex items-center space-x-4 mb-2">
              <span class="px-2 py-1 bg-purple-100 text-purple-700 text-xs font-bold rounded">
                Đối tượng: {{ rule.beneficiaryType === 'REFERRER' ? 'Người giới thiệu' : 'Khách hàng mới' }}
              </span>
              <span class="px-2 py-1 bg-yellow-100 text-yellow-700 text-xs font-bold rounded">
                Loại: {{ rule.rewardType }}
              </span>
              <span :class="rule.isActive ? 'text-green-600' : 'text-gray-400'" class="text-sm font-semibold">
                {{ rule.isActive ? 'Đang bật' : 'Đang tắt' }}
              </span>
            </div>
            
            <p class="text-lg font-bold text-gray-800">
              Trị giá: {{ formatCurrency(rule.rewardValue) }}
            </p>
            <p class="text-sm text-gray-600 mt-2">
              <span class="font-semibold">Điều kiện (JSON):</span> {{ rule.conditionJson || 'Áp dụng cho mọi trường hợp' }}
            </p>
          </div>
        </div>
      </div>
    </div>

    <div v-if="showRuleModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div class="bg-white p-6 rounded-lg w-full max-w-lg">
        <h3 class="text-xl font-bold mb-4">{{ ruleForm.id ? 'Sửa' : 'Thêm' }} Quy tắc</h3>
        
        <form @submit.prevent="saveRule" class="space-y-4">
          <div>
            <label class="block text-sm font-medium mb-1">Đối tượng nhận thưởng</label>
            <select v-model="ruleForm.beneficiaryType" class="w-full border rounded p-2" required>
              <option value="REFERRER">Người giới thiệu (Khách cũ)</option>
              <option value="REFEREE">Người được giới thiệu (Khách mới)</option>
            </select>
          </div>

          <div>
            <label class="block text-sm font-medium mb-1">Loại phần thưởng</label>
            <select v-model="ruleForm.rewardType" class="w-full border rounded p-2" required>
              <option value="CASH">Tiền mặt (CASH)</option>
              <option value="VOUCHER">Mã giảm giá (VOUCHER)</option>
              <option value="POINT">Điểm uy tín (POINT)</option>
            </select>
          </div>

          <div>
            <label class="block text-sm font-medium mb-1">Trị giá (VNĐ / Điểm)</label>
            <input type="number" v-model="ruleForm.rewardValue" class="w-full border rounded p-2" required>
          </div>

          <div class="p-3 bg-gray-100 rounded border">
            <label class="block text-sm font-bold mb-2">Điều kiện nâng cao</label>
            <div class="flex space-x-2 mb-2">
              <select v-model="tempCondition.key" class="w-1/2 border rounded p-1 text-sm">
                <option value="">-- Chọn điều kiện --</option>
                <option value="course_type">Mã/Loại Khóa học</option>
                <option value="min_order_value">Giá trị đơn tối thiểu</option>
              </select>
              <input type="text" v-model="tempCondition.value" placeholder="Giá trị..." class="w-1/2 border rounded p-1 text-sm">
            </div>
          </div>

          <div>
            <label class="flex items-center space-x-2 cursor-pointer">
              <input type="checkbox" v-model="ruleForm.isActive" class="form-checkbox h-4 w-4 text-blue-600">
              <span class="text-sm font-medium text-gray-700">Kích hoạt Quy tắc này</span>
            </label>
          </div>

          <div class="flex justify-end space-x-3 mt-6">
            <button type="button" @click="showRuleModal = false" class="px-4 py-2 text-gray-600 border rounded hover:bg-gray-100">Hủy</button>
            <button type="submit" class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">Lưu Quy tắc</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import request from '@/modules/auth/utils/request'; // DÙNG AXIOS CHUẨN CỦA DỰ ÁN

// --- INTERFACES ---
interface Campaign {
  id: number;
  name: string;
  isActive: boolean;
  startAt: string;
  endAt: string;
}

interface RewardRule {
  id: number | null;
  campaignId: number | null;
  beneficiaryType: string;
  rewardType: string;
  rewardValue: number;
  conditionJson: string | null;
  isActive: boolean;
}

// --- STATE ---
const campaigns = ref<Campaign[]>([]);
const selectedCampaign = ref<Campaign | null>(null);
const rules = ref<RewardRule[]>([]);
const showRuleModal = ref(false);

const ruleForm = reactive<RewardRule>({
  id: null,
  campaignId: null,
  beneficiaryType: 'REFERRER',
  rewardType: 'CASH',
  rewardValue: 0,
  conditionJson: '',
  isActive: true
});

const tempCondition = reactive({ key: '', value: '' });

// --- LIFECYCLE ---
onMounted(async () => {
  await fetchCampaigns();
});

// --- METHODS ---
const fetchCampaigns = async () => {
  try {
    const res: any = await request.get('/admin/referral-campaigns');
    campaigns.value = res.result || res.data?.result || res || [];
  } catch (error) {
    console.error("Lỗi lấy danh sách Campaign:", error);
  }
};

const selectCampaign = async (camp: Campaign) => {
  selectedCampaign.value = camp;
  try {
    const res: any = await request.get(`/admin/referral-rules?campaignId=${camp.id}`);
    rules.value = res.result || res.data?.result || res || [];
  } catch (error) {
    console.error("Lỗi lấy danh sách Rules:", error);
  }
};

const openCampaignModal = () => {
  alert("Tính năng tạo Campaign Mới đang hoàn thiện. Vui lòng tạo trước trong Database!");
};

const openRuleModal = (rule: RewardRule | null) => {
  if (rule) {
    Object.assign(ruleForm, rule);
  } else {
    Object.assign(ruleForm, {
      id: null,
      campaignId: selectedCampaign.value?.id || null,
      beneficiaryType: 'REFERRER',
      rewardType: 'CASH',
      rewardValue: 0,
      conditionJson: null,
      isActive: true
    });
    tempCondition.key = '';
    tempCondition.value = '';
  }
  showRuleModal.value = true;
};

const saveRule = async () => {
  if (tempCondition.key && tempCondition.value) {
    ruleForm.conditionJson = JSON.stringify({ [tempCondition.key]: tempCondition.value });
  } else {
    ruleForm.conditionJson = null;
  }

  try {
    if (ruleForm.id) {
      await request.put(`/admin/referral-rules/${ruleForm.id}`, ruleForm);
    } else {
      await request.post('/admin/referral-rules', ruleForm);
    }
    
    showRuleModal.value = false;
    alert("Lưu thành công!");
    if (selectedCampaign.value) await selectCampaign(selectedCampaign.value);
  } catch (error) {
    console.error(error);
    alert("Lưu thất bại!");
  }
};

const deleteRule = async (id: number | null) => {
  if (!id) return;
  if (confirm('Bạn có chắc muốn vô hiệu hóa quy tắc này?')) {
    try {
      await request.delete(`/admin/referral-rules/${id}`);
      alert('Đã vô hiệu hóa thành công');
      if (selectedCampaign.value) await selectCampaign(selectedCampaign.value);
    } catch (error) {
      console.error(error);
      alert('Lỗi khi vô hiệu hóa!');
    }
  }
};

// --- UTILS ---
const formatCurrency = (value: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};

const formatDate = (dateStr: string) => {
  if (!dateStr) return '';
  return new Date(dateStr).toLocaleDateString('vi-VN');
};
</script>
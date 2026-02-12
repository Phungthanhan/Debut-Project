<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6 flex justify-between items-end">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Quản trị Giới thiệu</h1>
        <p class="text-gray-500 text-sm mt-1">Điều hành chiến dịch, cấu hình thưởng và giám sát hiệu quả.</p>
      </div>
      <div>
        <el-button type="primary" size="large" icon="Plus" @click="openCreateModal">Tạo Chiến dịch</el-button>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
      <div class="bg-white p-5 rounded-lg shadow-sm border-l-4 border-blue-500">
        <div class="text-gray-500 text-xs font-bold uppercase">Doanh thu Referral</div>
        <div class="text-2xl font-bold text-gray-800 mt-2">{{ formatMoney(store.revenueStats.totalRevenue) }}</div>
      </div>
      <div class="bg-white p-5 rounded-lg shadow-sm border-l-4 border-orange-500">
        <div class="text-gray-500 text-xs font-bold uppercase">Hoa hồng đã chi</div>
        <div class="text-2xl font-bold text-gray-800 mt-2">{{ formatMoney(store.revenueStats.totalCommission) }}</div>
      </div>
      <div class="bg-white p-5 rounded-lg shadow-sm border-l-4 border-green-500">
        <div class="text-gray-500 text-xs font-bold uppercase">Tỷ lệ chuyển đổi</div>
        <div class="text-2xl font-bold text-gray-800 mt-2">{{ store.revenueStats.conversionRate }}%</div>
      </div>
    </div>

    <el-tabs v-model="activeTab" type="border-card" class="rounded-lg shadow-sm">
      
      <el-tab-pane label="Chiến dịch & Luật thưởng" name="campaigns">
        <div v-loading="store.isLoading" class="grid grid-cols-1 lg:grid-cols-2 xl:grid-cols-3 gap-6 p-4">
          <div 
            v-for="camp in store.campaigns" 
            :key="camp.id" 
            class="border rounded-xl bg-white hover:shadow-md transition-all relative overflow-hidden flex flex-col h-full"
          >
            <div class="absolute top-3 right-3">
              <el-tag :type="camp.isActive ? 'success' : 'info'" effect="dark" size="small" class="font-bold">
                {{ camp.isActive ? 'ĐANG CHẠY' : 'ĐÃ DỪNG' }}
              </el-tag>
            </div>

            <div class="p-5 flex-1">
              <h3 class="font-bold text-lg text-gray-800 mb-1 pr-20">{{ camp.name }}</h3>
              <p class="text-xs text-gray-400 mb-3 font-mono">ID: {{ camp.id }}</p>
              <p class="text-sm text-gray-600 line-clamp-2 mb-4 h-10">{{ camp.description || 'Chưa có mô tả' }}</p>
              
              <div class="bg-gray-50 rounded p-3 text-xs space-y-2 border border-gray-100">
                <div class="flex justify-between">
                  <span class="text-gray-500">Bắt đầu:</span> 
                  <span class="font-medium">{{ formatDate(camp.startAt) }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-500">Kết thúc:</span> 
                  <span class="font-medium">{{ formatDate(camp.endAt) }}</span>
                </div>
              </div>
            </div>

            <div class="bg-gray-50 p-3 border-t flex gap-2">
              <el-button class="flex-1" size="small" icon="Edit" @click="openEditModal(camp)">Sửa</el-button>
              
              <el-button class="flex-1" type="warning" plain size="small" icon="Setting" @click="openRewardConfig(camp)">
                Luật thưởng
              </el-button>
              
              <el-button type="danger" plain size="small" icon="Delete" circle @click="deleteCamp(camp.id)" />
            </div>
          </div>
          
          <div v-if="!store.campaigns.length" class="col-span-full text-center py-10">
            <el-empty description="Chưa có chiến dịch nào" />
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="Quản lý Mã (Codes)" name="codes">
        <div class="p-4">
          <div class="flex justify-end mb-4">
            <el-input v-model="searchCode" placeholder="Tìm mã code hoặc email..." prefix-icon="Search" style="width: 300px" @keyup.enter="fetchCodes" clearable @clear="fetchCodes" />
            <el-button class="ml-2" type="primary" @click="fetchCodes">Tìm</el-button>
          </div>
          <el-table :data="store.referralCodes" stripe border>
            <el-table-column prop="code" label="Mã Code" width="180">
              <template #default="{ row }">
                <span class="font-mono font-bold text-blue-600 bg-blue-50 px-2 py-1 rounded">{{ row.code }}</span>
              </template>
            </el-table-column>
            <el-table-column label="Chủ sở hữu">
              <template #default="{ row }">
                <div class="font-medium">{{ row.ownerName || 'Unknown' }}</div>
                <div class="text-xs text-gray-500">{{ row.ownerEmail }}</div>
              </template>
            </el-table-column>
            <el-table-column label="Vai trò" width="120" align="center">
              <template #default="{ row }">
                <el-tag size="small" :type="row.ownerRole === 'INSTRUCTOR' ? 'warning' : 'info'">{{ row.ownerRole }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="usageCount" label="Lượt dùng" width="120" align="center">
              <template #default="{ row }">
                <el-badge :value="row.usageCount" :max="99" type="primary" />
              </template>
            </el-table-column>
            <el-table-column label="Trạng thái" width="120" align="center">
              <template #default="{ row }">
                <el-switch v-model="row.isActive" @change="store.toggleCode(row.id)" />
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <el-tab-pane label="Top Đối tác Xuất sắc" name="top">
        <div class="p-4">
          <el-table :data="store.topReferrers" stripe border>
            <el-table-column type="index" label="Hạng" width="80" align="center">
              <template #default="{ $index }">
                <span v-if="$index < 3" class="text-xl">{{ ['🥇','🥈','🥉'][$index] }}</span>
                <span v-else class="font-bold text-gray-500">#{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="fullName" label="Đối tác" />
            <el-table-column prop="totalReferred" label="Khách giới thiệu" align="center" sortable />
            <el-table-column prop="totalCommission" label="Tổng hoa hồng" align="right" sortable>
              <template #default="{ row }">
                <span class="font-bold text-green-600">{{ formatMoney(row.totalCommission) }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="showModal" :title="isEdit ? 'Cập nhật Chiến dịch' : 'Tạo Chiến dịch mới'" width="550px">
      <el-form label-position="top">
        <el-form-item label="Tên chiến dịch" required>
          <el-input v-model="form.name" placeholder="VD: Mùa Hè Rực Lửa" size="large" />
        </el-form-item>
        <el-form-item label="Thời gian áp dụng" required>
          <el-date-picker 
            v-model="dateRange" 
            type="daterange" 
            range-separator="đến" 
            start-placeholder="Ngày bắt đầu" 
            end-placeholder="Ngày kết thúc"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
            size="large"
          />
        </el-form-item>
        <el-form-item label="Mô tả">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="Kích hoạt ngay?">
          <el-switch v-model="form.isActive" active-text="Có" inactive-text="Không" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showModal = false">Hủy</el-button>
        <el-button type="primary" @click="saveCampaign" :loading="isSubmitting">Lưu thông tin</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showRewardModal" title="Cấu hình Luật Thưởng" width="700px" destroy-on-close>
      <div v-if="selectedCamp" class="mb-4 p-3 bg-blue-50 text-blue-800 rounded text-sm border border-blue-100">
        Đang cấu hình cho: <strong>{{ selectedCamp.name }}</strong>
      </div>

      <el-table :data="store.currentRewardRules" border stripe v-loading="rewardLoading">
        <el-table-column label="Đối tượng" width="120">
          <template #default="{ row }">
            <el-tag :type="row.beneficiaryRole === 'REFERRER' ? 'warning' : 'success'">
              {{ row.beneficiaryRole === 'REFERRER' ? 'Người giới thiệu' : 'Người được giới thiệu' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="Loại thưởng" width="100">
          <template #default="{ row }">
            <span class="font-bold text-xs">{{ row.rewardType }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Giá trị" width="150">
          <template #default="{ row }">
            <el-input-number v-model="row.rewardValue" :min="0" size="small" :step="1000" style="width: 100%" />
          </template>
        </el-table-column>

        <el-table-column label="Điều kiện (JSON)">
          <template #default="{ row }">
            <el-input v-model="row.conditionJson" size="small" placeholder="{}" />
          </template>
        </el-table-column>

        <el-table-column width="80" align="center">
          <template #default="{ row }">
            <el-button type="primary" link icon="Check" @click="saveRewardRule(row)">Lưu</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="mt-4 text-xs text-gray-400 italic">
        * Lưu ý: Thay đổi sẽ áp dụng ngay lập tức cho các giao dịch mới.
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useReferralStore } from '@/modules/system_governance/stores/referral.store';
import type { ReferralCampaign, RewardRule } from '@/modules/system_governance/models/referral.model';
import { ElMessage, ElMessageBox } from 'element-plus';

const store = useReferralStore();
const activeTab = ref("campaigns");
const searchCode = ref("");

// State Modal Campaign
const showModal = ref(false);
const isEdit = ref(false);
const isSubmitting = ref(false);
const form = reactive({ id: 0, name: "", description: "", isActive: true });
const dateRange = ref<any>([]);

// State Modal Reward
const showRewardModal = ref(false);
const selectedCamp = ref<ReferralCampaign | null>(null);
const rewardLoading = ref(false);

// INIT
onMounted(() => {
  store.fetchDashboardStats();
  store.fetchCampaigns();
  store.fetchCodes(); // Load sẵn code
});

// --- CAMPAIGN LOGIC ---
const openCreateModal = () => {
  isEdit.value = false;
  Object.assign(form, { id: 0, name: "", description: "", isActive: true });
  dateRange.value = [];
  showModal.value = true;
};

const openEditModal = (camp: ReferralCampaign) => {
  isEdit.value = true;
  Object.assign(form, camp);
  dateRange.value = [camp.startAt, camp.endAt];
  showModal.value = true;
};

const saveCampaign = async () => {
  if (!form.name || !dateRange.value || dateRange.value.length < 2) {
    return ElMessage.warning("Vui lòng nhập đủ tên và thời gian");
  }
  isSubmitting.value = true;
  
  const payload = {
    name: form.name,
    description: form.description || '',
    isActive: form.isActive,
    startAt: dateRange.value[0],
    endAt: dateRange.value[1]
  };

  try {
    if (isEdit.value) await store.updateCampaign(form.id, payload);
    else await store.createCampaign(payload);
    
    ElMessage.success("Thao tác thành công");
    showModal.value = false;
    store.fetchCampaigns();
  } catch (e) {
    ElMessage.error("Lỗi hệ thống");
  } finally {
    isSubmitting.value = false;
  }
};

const deleteCamp = async (id: number) => {
  try {
    await ElMessageBox.confirm("Bạn có chắc muốn xóa chiến dịch này? Dữ liệu liên quan có thể bị ảnh hưởng.", "Cảnh báo nguy hiểm", { confirmButtonText: "Xóa", type: "error" });
    await store.deleteCampaign(id);
    store.fetchCampaigns();
    ElMessage.success("Đã xóa");
  } catch {}
};

// --- REWARD RULE LOGIC ---
const openRewardConfig = async (camp: ReferralCampaign) => {
  selectedCamp.value = camp;
  showRewardModal.value = true;
  rewardLoading.value = true;
  await store.fetchRewardRules(camp.id);
  rewardLoading.value = false;
};

const saveRewardRule = async (rule: RewardRule) => {
  try {
    await store.updateRewardRule(rule.id, {
      rewardValue: rule.rewardValue,
      conditionJson: rule.conditionJson,
      isActive: rule.isActive
    });
    ElMessage.success("Đã cập nhật luật thưởng");
  } catch (e) {
    ElMessage.error("Lỗi cập nhật");
  }
};

// --- CODES LOGIC ---
const fetchCodes = () => store.fetchCodes(searchCode.value);

// --- UTILS ---
const formatMoney = (val: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
const formatDate = (val: string) => val ? new Date(val).toLocaleDateString('vi-VN') : '--';
</script>
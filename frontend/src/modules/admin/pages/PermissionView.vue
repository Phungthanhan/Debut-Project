<template>
  <div class="permission-page">
    <div class="card">
      <h2 class="title">🎉 Kết quả API Permissions (Admin)</h2>
      
      <p class="desc">
        Dữ liệu dưới đây được lấy từ endpoint: <code class="highlight">/admin/users/roles</code>
      </p>

      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <span>Đang tải dữ liệu từ server...</span>
      </div>

      <div v-else-if="error" class="error-box">
        <i class="el-icon-warning-outline"></i> {{ error }}
      </div>

      <div v-else class="result-wrapper">
        <div class="result-header">
          <span class="badge">JSON Response</span>
        </div>
        <pre class="json-content">{{ JSON.stringify(permissions, null, 2) }}</pre>
      </div>

      <div class="actions">
        <el-button class="btn-logout" type="danger" @click="handleLogout">
          Đăng xuất
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useAuthStore, authApi } from '@/modules/auth/stores/auth.store'; // Sửa path nếu cần

const permissions = ref<any>(null);
const loading = ref(true);
const error = ref('');
const authStore = useAuthStore();
const router = useRouter();

onMounted(async () => {
  try {
    const res: any = await authApi.getAllRolesAndPermissions();
    
    if (res.code === 1000) {
      permissions.value = res.result;
      ElMessage.success('Lấy dữ liệu thành công!');
    }
  } catch (err: any) {
    console.error(err);
    if (err.response && err.response.status === 403) {
      error.value = '⛔ Bạn không có quyền truy cập (Yêu cầu ADMIN)';
    } else {
      error.value = err.message || 'Không thể lấy dữ liệu permissions';
    }

    if(err.response && err.response.status === 401) {
        await authStore.logout();
        router.push('/login');
    }
  } finally {
    loading.value = false;
  }
});

const handleLogout = async () => {
  await authStore.logout();
  router.push('/login');
};
</script>

<style scoped>
/* Container chính: Sử dụng màu nền body */
.permission-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: var(--bg-body); /* #f4f4f4 */
  padding: var(--spacing-4);
}

/* Card: Nền trắng, bo góc, đổ bóng chuẩn */
.card {
  background-color: var(--bg-surface); /* #ffffff */
  padding: var(--spacing-10);          /* 40px */
  border-radius: var(--radius-md);     /* 8px */
  box-shadow: var(--shadow-lg);        /* Bóng lớn */
  width: 900px;
  max-width: 100%;
  border: 1px solid var(--border-color); /* Viền nhẹ */
}

/* Typography */
.title {
  color: var(--color-primary); /* Xanh Royal Blue */
  font-size: var(--text-2xl);
  font-weight: var(--fw-bold);
  margin-bottom: var(--spacing-2);
  margin-top: 0;
}

.desc {
  color: var(--text-secondary); /* Chữ màu xám vừa */
  font-size: var(--text-base);
  margin-bottom: var(--spacing-6);
}

/* Code highlight inline */
.highlight {
  background-color: var(--color-primary-bg); /* Nền xanh nhạt */
  color: var(--color-primary);               /* Chữ xanh đậm */
  padding: var(--spacing-1) var(--spacing-2);
  border-radius: var(--radius-sm);
  font-family: monospace;
  font-weight: var(--fw-medium);
}

/* Loading State */
.loading-state {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  color: var(--text-secondary);
  font-style: italic;
  padding: var(--spacing-4) 0;
}

/* Error Box: Sử dụng palette ĐỎ (Danger) */
.error-box {
  background-color: var(--color-disc-d-bg); /* Nền đỏ nhạt */
  color: var(--color-disc-d);               /* Chữ đỏ đậm */
  border: 1px solid var(--color-disc-d);
  padding: var(--spacing-4);
  border-radius: var(--radius-md);
  font-weight: var(--fw-medium);
  margin-bottom: var(--spacing-4);
}

/* Result Container: Giả lập Terminal */
.result-wrapper {
  margin: var(--spacing-5) 0;
  border-radius: var(--radius-md);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
}

.result-header {
  background-color: var(--bg-hover); /* Xám rất nhạt */
  padding: var(--spacing-2) var(--spacing-4);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
}

.badge {
  background-color: var(--color-royal-bg);
  color: var(--color-royal);
  font-size: var(--text-xs);
  font-weight: var(--fw-bold);
  padding: 2px 8px;
  border-radius: var(--radius-full);
  text-transform: uppercase;
}

.json-content {
  background-color: #1e1e1e; /* Giữ màu tối hẳn cho code dễ nhìn */
  color: #a5d6ff;            /* Màu code sáng */
  padding: var(--spacing-4);
  margin: 0;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: var(--text-sm);
  max-height: 500px;
  overflow: auto;
  line-height: 1.6;
}

/* Button & Actions */
.actions {
  display: flex;
  justify-content: flex-end;
  margin-top: var(--spacing-6);
  border-top: 1px solid var(--border-color);
  padding-top: var(--spacing-4);
}

/* Custom scrollbar cho khung JSON */
.json-content::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}
.json-content::-webkit-scrollbar-thumb {
  background: var(--text-secondary);
  border-radius: var(--radius-full);
}
.json-content::-webkit-scrollbar-track {
  background: #2d2d2d;
}
</style>
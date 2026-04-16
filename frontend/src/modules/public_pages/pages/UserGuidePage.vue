<script setup lang="ts">
import { ref } from 'vue';
import PageHeader from '../components/PageHeader.vue';
import { ElTabs, ElTabPane, ElSteps, ElStep } from 'element-plus';

const activeTab = ref('student');
</script>

<template>
  <div class="guide-page pb-16">
    <PageHeader title="Hướng dẫn sử dụng" description="Quy trình đơn giản để bắt đầu hành trình của bạn." />

    <div class="container mx-auto px-4 max-w-4xl">
      <div class="bg-white p-6 md:p-10 rounded-[var(--radius-lg)] shadow-sm border border-[var(--border-color)]">
        <el-tabs v-model="activeTab" class="demo-tabs">
          
          <el-tab-pane label="Dành cho Học sinh" name="student">
            <div class="py-8 px-2 md:px-8">
              <el-steps direction="vertical" :active="1" finish-status="success">
                <el-step title="Đăng ký tài khoản">
                  <template #description>
                    <p class="mt-2 mb-6 text-[var(--text-secondary)] text-sm">
                      Truy cập trang đăng ký, sử dụng Email hoặc đăng nhập nhanh bằng Google/Facebook.
                    </p>
                  </template>
                </el-step>
                <el-step title="Làm bài Test DISC">
                  <template #description>
                    <p class="mt-2 mb-6 text-[var(--text-secondary)] text-sm">
                      Trả lời bộ câu hỏi trắc nghiệm. Hệ thống cho phép lưu nháp để bạn có thể quay lại sau.
                    </p>
                  </template>
                </el-step>
                <el-step title="Xem kết quả & Đặt lịch">
                  <template #description>
                    <p class="mt-2 mb-6 text-[var(--text-secondary)] text-sm">
                      Xem kết quả sơ bộ miễn phí. Chọn lịch học định hướng phù hợp với thời gian biểu của bạn.
                    </p>
                  </template>
                </el-step>
                <el-step title="Thanh toán giữ chỗ">
                  <template #description>
                    <p class="mt-2 text-[var(--text-secondary)] text-sm">
                      Thanh toán an toàn qua VnPAY. <br/>
                      <span class="text-[var(--color-disc-d)] font-medium bg-[var(--color-disc-d-bg)] px-2 py-1 rounded inline-block mt-2">
                        Lưu ý: Hệ thống chỉ giữ chỗ trong 5 phút khi bắt đầu thanh toán.
                      </span>
                    </p>
                  </template>
                </el-step>
              </el-steps>
            </div>
          </el-tab-pane>

          <el-tab-pane label="Dành cho Giảng viên" name="lecturer">
            <div class="py-8 px-2 md:px-8">
              <el-steps direction="vertical" :active="0">
                <el-step title="Gửi hồ sơ đăng ký">
                  <template #description>
                     <p class="mt-2 mb-6 text-[var(--text-secondary)] text-sm">Truy cập trang tuyển dụng, điền thông tin và upload CV/Chứng chỉ.</p>
                  </template>
                </el-step>
                <el-step title="Chờ phê duyệt">
                  <template #description>
                     <p class="mt-2 mb-6 text-[var(--text-secondary)] text-sm">Admin sẽ xem xét hồ sơ và phản hồi qua email trong 24-48h.</p>
                  </template>
                </el-step>
                <el-step title="Đào tạo & Kích hoạt">
                  <template #description>
                     <p class="mt-2 mb-6 text-[var(--text-secondary)] text-sm">Tham gia khóa training nội bộ để hiểu về quy chuẩn của Goalin.</p>
                  </template>
                </el-step>
                <el-step title="Nhận lớp">
                  <template #description>
                     <p class="mt-2 text-[var(--text-secondary)] text-sm">Cập nhật lịch rảnh trên hệ thống và chờ lớp được gán tự động.</p>
                  </template>
                </el-step>
              </el-steps>
            </div>
          </el-tab-pane>

        </el-tabs>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Cho phép thanh tab cuộn ngang trên mobile */
:deep(.el-tabs__nav-scroll) {
  overflow-x: auto;
  padding-bottom: 2px; /* Tránh mất box-shadow */
}
:deep(.el-tabs__nav) {
  white-space: nowrap;
}
/* Tùy chỉnh Element Plus Tabs để khớp màu Primary */
:deep(.el-tabs__item.is-active) {
  color: var(--color-primary);
  font-weight: 700;
}
:deep(.el-tabs__active-bar) {
  background-color: var(--color-primary);
}
:deep(.el-step__title) {
  font-weight: 600;
}
</style>
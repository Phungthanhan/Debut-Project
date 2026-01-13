<script setup lang="ts">
// Layout này đóng vai trò là khung chứa (Parent Route)
// Nó giữ nguyên Banner bên trái và thay đổi nội dung Form bên phải
</script>

<template>
  <div class="auth-layout">
    <div class="auth-banner">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>

      <div class="banner-content">
        <div class="logo-wrapper">
          <div class="logo-icon">
            <span class="icon-text">G</span>
          </div>
          <span class="logo-text">GOALIN</span>
        </div>

        <h1 class="banner-title">
          Học tập chủ động <br />
          <span class="highlight-text">Phát triển bản thân</span>
        </h1>
        
        <p class="banner-desc">
          Nền tảng kết nối giáo dục và đặt lịch Coaching số 1 theo mô hình DISC. 
          Quản lý lộ trình học tập và kết nối Mentor chưa bao giờ dễ dàng hơn.
        </p>

        <div class="testimonial-card">
          <div class="stars">
            ★★★★★
          </div>
          <p class="quote">
            "Goalin giúp tôi tìm được mentor phù hợp và quản lý thời gian học tập cực kỳ khoa học. Giao diện rất đẹp và dễ sử dụng!"
          </p>
          <div class="user-profile">
            <div class="avatar-placeholder">M</div>
            <div class="user-info">
              <span class="name">Minh Hoàng</span>
              <span class="role">Senior Developer</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="auth-form-wrapper">
      <div class="form-box">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>

      <div class="auth-footer">
        © 2026 Goalin EdTech Platform. All rights reserved.
      </div>
    </div>
  </div>
</template>

<style scoped>
/* =========================================
   1. CẤU TRÚC CHUNG
   ========================================= */
.auth-layout {
  display: flex;
  min-height: 100vh;
  width: 100%;
  /* Fallback color nếu chưa có biến css */
  background-color: var(--bg-surface, #ffffff);
  font-family: var(--font-family, sans-serif);
  overflow: hidden;
}

/* =========================================
   2. CỘT TRÁI (BANNER - BRANDING)
   ========================================= */
.auth-banner {
  flex: 1;
  position: relative;
  /* Fallback background nếu biến lỗi */
  background: linear-gradient(135deg, var(--color-primary, #0052cc) 0%, var(--color-royal, #5243aa) 100%);
  color: var(--text-white, #ffffff);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-12, 48px);
}

.banner-content {
  position: relative;
  z-index: 10;
  max-width: 520px;
}

/* --- Logo --- */
.logo-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 40px;
}

.logo-icon {
  width: 48px;
  height: 48px;
  background-color: var(--color-accent, #ffab00);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
}

.icon-text {
  font-weight: 900;
  font-size: 28px;
  color: white;
}

.logo-text {
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -0.5px;
}

/* --- Typography --- */
.banner-title {
  font-size: 42px;
  font-weight: 700;
  line-height: 1.2;
  margin-bottom: 20px;
}

.highlight-text {
  color: var(--color-accent, #ffab00);
}

.banner-desc {
  font-size: 16px;
  line-height: 1.6;
  opacity: 0.9;
  margin-bottom: 48px;
}

/* --- Testimonial Card --- */
.testimonial-card {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 8px 32px 0 rgba(0, 0, 0, 0.1);
}

.stars {
  color: #ffd700;
  letter-spacing: 4px;
  margin-bottom: 12px;
  font-size: 18px;
}

.quote {
  font-style: italic;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 20px;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar-placeholder {
  width: 40px;
  height: 40px;
  background-color: #0052cc;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 16px;
  border: 2px solid rgba(255,255,255,0.2);
}

.user-info {
  display: flex;
  flex-direction: column;
}

.name { font-weight: 700; font-size: 14px; }
.role { font-size: 12px; opacity: 0.8; }

/* --- Decor Shapes --- */
.shape {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(45deg, rgba(255,255,255,0.1), rgba(255,255,255,0));
}
.shape-1 { width: 400px; height: 400px; top: -100px; right: -50px; }
.shape-2 { width: 300px; height: 300px; bottom: -50px; left: -100px; }

/* =========================================
   3. CỘT PHẢI (FORM CONTAINER)
   ========================================= */
.auth-form-wrapper {
  width: 50%;
  max-width: 600px;
  background-color: var(--bg-surface, #ffffff);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  position: relative;
  padding: 24px;
}

.form-box {
  width: 100%;
  max-width: 420px;
}

.auth-footer {
  position: absolute;
  bottom: 24px;
  font-size: 12px;
  color: #999;
  text-align: center;
  width: 100%;
}

/* =========================================
   4. ANIMATION (Transition Effect)
   ========================================= */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* =========================================
   5. RESPONSIVE
   ========================================= */
@media (max-width: 992px) {
  .auth-banner {
    display: none;
  }

  .auth-form-wrapper {
    width: 100%;
    max-width: 100%;
  }
}
</style>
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
        <slot />
      </div>

      <div class="auth-footer">
        © 2026 Goalin EdTech Platform. All rights reserved.
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
// Layout này chủ yếu là UI tĩnh, không cần logic phức tạp
</script>

<style scoped>
/* =========================================
   1. CẤU TRÚC CHUNG
   ========================================= */
.auth-layout {
  display: flex;
  min-height: 100vh;
  width: 100%;
  background-color: var(--bg-surface);
  font-family: var(--font-family);
  overflow: hidden; /* Tránh thanh cuộn thừa do hình trang trí */
}

/* =========================================
   2. CỘT TRÁI (BANNER - BRANDING)
   ========================================= */
.auth-banner {
  flex: 1; /* Chiếm 50% hoặc phần còn lại */
  position: relative;
  /* Gradient từ Xanh (Primary) sang Tím (Royal) theo đường chéo */
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-royal) 100%);
  color: var(--text-white);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-12);
}

/* Nội dung bên trong banner */
.banner-content {
  position: relative;
  z-index: 10; /* Nổi lên trên hình nền */
  max-width: 520px;
}

/* --- Logo --- */
.logo-wrapper {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  margin-bottom: var(--spacing-10);
}

.logo-icon {
  width: 48px;
  height: 48px;
  background-color: var(--color-accent); /* Màu Vàng cam nổi bật */
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-md);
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
  font-weight: var(--fw-bold);
  line-height: 1.2;
  margin-bottom: var(--spacing-5);
}

.highlight-text {
  color: var(--color-accent); /* Chữ màu vàng nhấn mạnh */
}

.banner-desc {
  font-size: var(--text-base);
  line-height: 1.6;
  opacity: 0.9; /* Làm mờ nhẹ cho dịu mắt */
  margin-bottom: var(--spacing-12);
}

/* --- Testimonial Card (Glassmorphism) --- */
.testimonial-card {
  background: rgba(255, 255, 255, 0.1); /* Màu trắng trong suốt 10% */
  backdrop-filter: blur(12px); /* Hiệu ứng mờ kính */
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.2); /* Viền mờ */
  padding: var(--spacing-6);
  border-radius: var(--radius-lg);
  box-shadow: 0 8px 32px 0 rgba(0, 0, 0, 0.1);
}

.stars {
  color: var(--color-disc-i); /* Màu vàng rating */
  letter-spacing: 4px;
  margin-bottom: var(--spacing-3);
  font-size: var(--text-lg);
}

.quote {
  font-style: italic;
  font-size: var(--text-sm);
  line-height: 1.6;
  margin-bottom: var(--spacing-5);
}

.user-profile {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
}

.avatar-placeholder {
  width: 40px;
  height: 40px;
  background-color: var(--color-disc-c); /* Xanh dương */
  border-radius: var(--radius-full);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: var(--text-base);
  border: 2px solid rgba(255,255,255,0.2);
}

.user-info {
  display: flex;
  flex-direction: column;
}

.name { font-weight: var(--fw-bold); font-size: var(--text-sm); }
.role { font-size: var(--text-xs); opacity: 0.8; }

/* --- Hình trang trí nền (Decor Shapes) --- */
.shape {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(45deg, rgba(255,255,255,0.1), rgba(255,255,255,0));
}

.shape-1 {
  width: 400px; height: 400px;
  top: -100px; right: -50px;
}

.shape-2 {
  width: 300px; height: 300px;
  bottom: -50px; left: -100px;
}

/* =========================================
   3. CỘT PHẢI (FORM CONTAINER)
   ========================================= */
.auth-form-wrapper {
  width: 50%; /* Nếu màn hình to thì chiếm 50% */
  max-width: 600px; /* Không cho to quá mức */
  background-color: var(--bg-surface);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  position: relative;
  padding: var(--spacing-6);
}

.form-box {
  width: 100%;
  max-width: 420px; /* Độ rộng chuẩn của form login */
  /* Animation nhẹ khi load trang */
  animation: fadeIn 0.5s ease-out;
}

.auth-footer {
  position: absolute;
  bottom: var(--spacing-6);
  font-size: var(--text-xs);
  color: var(--text-disabled);
  text-align: center;
  width: 100%;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* =========================================
   4. RESPONSIVE (MOBILE / TABLET)
   ========================================= */
@media (max-width: 992px) {
  .auth-banner {
    display: none; /* Ẩn cột trái khi màn hình nhỏ */
  }

  .auth-form-wrapper {
    width: 100%; /* Cột phải chiếm hết màn hình */
    max-width: 100%;
  }
  
  /* Thêm nền nhẹ cho mobile đỡ trống */
  .auth-layout {
    background-color: var(--bg-body); 
  }
}
</style>
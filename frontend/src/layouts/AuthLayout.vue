<script setup lang="ts">
// Auth layout — khung cha cho tất cả trang auth
// Cột trái: Banner branding; Cột phải: router-view chứa form
</script>

<template>
    <div class="auth-layout">
        <!-- ── CỘT TRÁI: BANNER ── -->
        <div class="auth-banner">
            <!-- Blob decorations -->
            <div class="blob blob-1" />
            <div class="blob blob-2" />
            <!-- Dot grid pattern -->
            <div class="dot-grid" />

            <div class="banner-content">
                <!-- Logo -->
                <div class="flex items-center gap-3 mb-10">
                    <div class="w-11 h-11 rounded-xl bg-amber-400 flex items-center justify-center shadow-lg shrink-0">
                        <svg class="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5"
                                d="M13 10V3L4 14h7v7l9-11h-7z" />
                        </svg>
                    </div>
                    <span class="text-2xl font-black tracking-tight text-white">GOALIN</span>
                </div>

                <!-- Headline -->
                <h1 class="text-4xl font-bold leading-snug text-white mb-4">
                    Học tập chủ động<br />
                    <span class="text-amber-300">Phát triển bản thân</span>
                </h1>

                <p class="text-sm text-indigo-100 leading-relaxed mb-10 max-w-sm">
                    Nền tảng kết nối giáo dục và đặt lịch Coaching số 1 theo mô hình DISC.
                    Quản lý lộ trình học tập và kết nối Mentor chưa bao giờ dễ dàng hơn.
                </p>

                <!-- Stats -->
                <div class="flex gap-7 mb-10">
                    <div v-for="stat in stats" :key="stat.label">
                        <p class="text-xl font-black text-amber-300">{{ stat.value }}</p>
                        <p class="text-xs text-indigo-200">{{ stat.label }}</p>
                    </div>
                </div>

                <!-- Testimonial card -->
                <div class="testimonial-card">
                    <div class="flex gap-0.5 mb-3">
                        <svg v-for="i in 5" :key="i" class="w-4 h-4 text-amber-300 fill-current" viewBox="0 0 20 20">
                            <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z" />
                        </svg>
                    </div>
                    <p class="text-sm italic text-indigo-100 leading-relaxed mb-4">
                        "Goalin giúp tôi tìm được mentor phù hợp và quản lý thời gian học tập cực kỳ khoa học. Giao diện rất đẹp và dễ sử dụng!"
                    </p>
                    <div class="flex items-center gap-3">
                        <div class="w-9 h-9 rounded-full bg-indigo-500 border-2 border-white/30 flex items-center justify-center font-bold text-sm text-white shrink-0">
                            M
                        </div>
                        <div>
                            <p class="text-sm font-bold text-white leading-tight">Minh Hoàng</p>
                            <p class="text-xs text-indigo-300">Senior Developer</p>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- ── CỘT PHẢI: FORM ── -->
        <div class="auth-form-wrapper">
            <div class="form-box">
                <router-view v-slot="{ Component }">
                    <transition name="fade" mode="out-in">
                        <component :is="Component" :key="$route.fullPath" />
                    </transition>
                </router-view>
            </div>

            <p class="auth-footer">© 2026 Goalin EdTech Platform. All rights reserved.</p>
        </div>
    </div>
</template>

<script lang="ts">
// Data dùng trong Options API để tránh lỗi khi dùng cùng <script setup>
export default {
    data() {
        return {
            stats: [
                { value: '500+', label: 'Học viên' },
                { value: '50+',  label: 'Giảng viên' },
                { value: '4.9★', label: 'Đánh giá' },
            ]
        };
    }
};
</script>

<style scoped>
/* ── 1. Layout ── */
.auth-layout {
    display: flex;
    min-height: 100vh;
    width: 100%;
    background-color: #ffffff;
    font-family: var(--font-family, sans-serif);
    overflow: hidden;
}

/* ── 2. Banner ── */
.auth-banner {
    flex: 1;
    position: relative;
    background: linear-gradient(135deg, #4338ca 0%, #3b82f6 100%);
    color: #ffffff;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 48px;
    overflow: hidden;
}

.banner-content {
    position: relative;
    z-index: 10;
    max-width: 460px;
}

/* Blob decorations */
.blob {
    position: absolute;
    border-radius: 50%;
    filter: blur(48px);
    pointer-events: none;
}
.blob-1 {
    width: 380px;
    height: 380px;
    background: rgba(255, 255, 255, 0.06);
    top: -80px;
    right: -80px;
}
.blob-2 {
    width: 280px;
    height: 280px;
    background: rgba(96, 165, 250, 0.25);
    bottom: -60px;
    left: -60px;
}

/* Dot grid */
.dot-grid {
    position: absolute;
    inset: 0;
    opacity: 0.04;
    background-image: radial-gradient(circle, white 1px, transparent 1px);
    background-size: 28px 28px;
    pointer-events: none;
}

/* Testimonial card */
.testimonial-card {
    background: rgba(255, 255, 255, 0.1);
    backdrop-filter: blur(12px);
    -webkit-backdrop-filter: blur(12px);
    border: 1px solid rgba(255, 255, 255, 0.2);
    padding: 20px 24px;
    border-radius: 16px;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

/* ── 3. Form wrapper ── */
.auth-form-wrapper {
    width: 50%;
    max-width: 600px;
    background-color: #ffffff;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    position: relative;
    padding: 32px 24px;
}

.form-box {
    width: 100%;
    max-width: 420px;
}

.auth-footer {
    position: absolute;
    bottom: 20px;
    font-size: 11px;
    color: #d1d5db;
    text-align: center;
    width: 100%;
}

/* ── 4. Transition ── */
.fade-enter-active,
.fade-leave-active { transition: opacity 0.25s ease; }
.fade-enter-from,
.fade-leave-to { opacity: 0; }

/* ── 5. Responsive ── */
@media (max-width: 992px) {
    .auth-banner { display: none; }
    .auth-form-wrapper { width: 100%; max-width: 100%; }
}
</style>

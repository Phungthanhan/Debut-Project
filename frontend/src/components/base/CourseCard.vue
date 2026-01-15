<template>
  <article
    :class="cardClass"
    @mouseover="hovered = true"
    @mouseleave="hovered = false"
  >
    <div
      class="cover"
      :style="{ backgroundImage: `url(${cover})` }"
      role="img"
      :aria-label="title"
    >
      <span v-if="soldOut" class="overlay">Khóa đóng</span>
      <span v-if="badgeText" class="price-badge">{{ badgeText }}</span>
    </div>
    <div class="content">
      <h3 class="title">{{ title }}</h3>
      <div class="meta">
        <img class="avatar" :src="teacherAvatar" alt="Giảng viên" />
        <div class="meta-text">
          <div class="teacher">{{ teacher }}</div>
          <div class="tags">
            <span v-for="t in tags" :key="t" class="tag">#{{ t }}</span>
          </div>
        </div>
        <div class="rating">
          <StarRating :modelValue="rating" readonly :size="16" />
          <div class="count">({{ enrollCountDisplay }})</div>
        </div>
      </div>
      <div class="footer">
        <div class="price">{{ priceDisplay }}</div>
        <div class="actions">
          <button
            class="btn-primary"
            @click="$emit('register')"
            :disabled="soldOut"
          >
            Đăng ký
          </button>
          <button class="btn-ghost" @click="$emit('details')">
            Xem chi tiết
          </button>
        </div>
      </div>
    </div>
  </article>
</template>
<script setup>
import { computed, ref } from "vue";
import StarRating from "./StarRating.vue";

const props = defineProps({
  title: { type: String, default: "Lập trình Java nâng cao" },
  teacher: { type: String, default: "Nguyễn Văn A" },
  teacherAvatar: { type: String, default: "/images/avatar-default.jpg" },
  price: { type: Number, default: 1200000 },
  priceLabel: { type: String, default: "₫" },
  rating: { type: Number, default: 4.8 },
  enrollCount: { type: Number, default: 1200 },
  tags: { type: Array, default: () => ["Java", "OOP"] },
  cover: { type: String, default: "/images/course-java.jpg" },
  variant: { type: String, default: "large" },
  soldOut: { type: Boolean, default: false },

  badgeText: {
    type: String,
    default: "",
  },
});

const emit = defineEmits(["register", "details"]);

const hovered = ref(false);

const priceDisplay = computed(
  () =>
    new Intl.NumberFormat("vi-VN").format(props.price) + " " + props.priceLabel
);
const enrollCountDisplay = computed(() =>
  props.enrollCount >= 1000
    ? (props.enrollCount / 1000).toFixed(1) + "k"
    : props.enrollCount
);

const cardClass = computed(() => [
  "course-card",
  `course-card--${props.variant}`,
  { "is-hovered": hovered.value, "is-soldout": props.soldOut },
]);
</script>

<style scoped>
.course-card {
  display: flex;
  gap: 12px;
  background: var(--color-surface);
  border-radius: var(--radius-md);
  padding: 12px;
  align-items: flex-start;
  box-shadow: var(--card-shadow);
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}
.course-card--medium .cover {
  width: 140px;
  height: 80px;
  background-size: cover;
  border-radius: 8px;
}
.course-card .content {
  flex: 1;
  min-width: 0;
}
.title {
  font-size: var(--fs-lg);
  margin: 0 0 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.meta {
  display: flex;
  gap: 8px;
  align-items: center;
  color: var(--color-neutral-600);
  font-size: 13px;
}
.footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}
.btn-primary {
  padding: 8px 10px;
  border-radius: 8px;
}
.course-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--card-elev);
}
</style>

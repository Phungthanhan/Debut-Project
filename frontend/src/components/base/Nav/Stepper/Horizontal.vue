<template>
  <div class="stepper" role="list">
    <div v-for="(s, i) in steps" :key="i" class="step-item">
      <div class="bullet-wrap">
        <div
          :class="[
            'bullet',
            s.state === 'completed'
              ? 'completed'
              : s.state === 'active'
              ? 'active'
              : 'upcoming',
          ]"
        >
          <span v-if="s.state === 'completed'">✓</span>
          <span v-else>{{ i + 1 }}</span>
        </div>
        <div class="label">{{ s.label }}</div>
      </div>

      <div v-if="i < steps.length - 1" class="connector">
        <div
          class="connector-fill"
          :style="{ width: s.state === 'completed' ? '100%' : '0%' }"
        ></div>
      </div>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({ steps: { type: Array, required: true } });
</script>

<style scoped>
.stepper {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}
.step-item {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}
.bullet-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 96px;
}
.bullet {
  width: 44px;
  height: 44px;
  border-radius: 999px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid var(--border-color);
  background: var(--bg-surface);
  font-weight: 600;
  transition: all 0.22s;
}
.bullet.completed {
  background: var(--color-disc-s);
  color: white;
  border-color: var(--color-disc-s);
}
.bullet.active {
  border-color: var(--color-primary);
  color: var(--color-primary);
  box-shadow: 0 8px 20px rgba(10, 110, 209, 0.08);
}
.label {
  margin-top: 8px;
  font-size: 13px;
  color: var(--text-secondary);
  text-align: center;
  max-width: 120px;
}
.connector {
  flex: 1;
  height: 8px;
  background: var(--bg-hover);
  border-radius: 999px;
  overflow: hidden;
}
.connector-fill {
  height: 100%;
  background: linear-gradient(
    90deg,
    var(--color-primary),
    var(--color-primary-600)
  );
  transition: width 0.45s cubic-bezier(0.2, 0.9, 0.2, 1);
}
</style>

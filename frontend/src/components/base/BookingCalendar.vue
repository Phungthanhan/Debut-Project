<template>
  <div class="booking-calendar">
    <div class="controls">
      <button @click="prevMonth" aria-label="Tháng trước">‹</button>
      <div class="month" aria-live="polite">{{ monthLabel }}</div>
      <button @click="nextMonth" aria-label="Tháng sau">›</button>
    </div>

    <div class="grid">
      <div
        class="day"
        v-for="d in days"
        :key="d.iso"
        :class="{
          'is-today': d.isToday,
          'is-disabled': d.isPast,
          'is-selected': selectedDate === d.iso,
        }"
        tabindex="0"
        @click="selectDate(d.iso)"
        @keydown.enter.prevent="selectDate(d.iso)"
      >
        <div class="date-num">{{ d.label }}</div>
      </div>
    </div>

    <div class="slots-area">
      <div class="slot-controls">
        <label for="duration">Thời lượng:</label>
        <select id="duration" v-model.number="slotDuration">
          <option :value="30">30 phút</option>
          <option :value="60">60 phút</option>
        </select>
      </div>

      <div class="slots-list">
        <!-- Lưu ý: component <Slot> phải được import / đăng ký hoặc là global component -->
        <Slot
          v-for="s in visibleSlots"
          :key="s.start"
          :slot="s"
          :label="formatTime(s.start)"
          :state="slotState(s)"
          :metaText="metaFor(s)"
          @toggle="toggleSlot"
          @hover="slotHover"
        />
      </div>

      <div class="confirm">
        <button
          class="btn-primary"
          @click="confirmSelection"
          :disabled="selectedSlots.length === 0"
        >
          Xác nhận ({{ selectedSlots.length }})
        </button>
      </div>
    </div>

    <!-- aria-live region -->
    <div role="status" aria-live="polite" class="sr-only">
      {{ liveMessage }}
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from "vue";
import Slot from "./Slot.vue"; // <-- đảm bảo file này tồn tại hoặc thay bằng component phù hợp

// props / emits
const props = defineProps({
  teacher: { type: String, default: "Giảng viên" },
});
const emit = defineEmits(["confirm"]);

/* ---------- local state ---------- */
const today = new Date();
today.setHours(0, 0, 0, 0);

const currentMonth = ref(new Date()); // dùng để điều hướng tháng
currentMonth.value.setDate(1); // đảm bảo start of month

const selectedDate = ref(new Date().toISOString().slice(0, 10));

const slotDuration = ref(30); // minutes
const selectedSlots = ref([]);
const liveMessage = ref("");

/* ---------- month label & navigation ---------- */
const monthLabel = computed(() =>
  currentMonth.value.toLocaleString("vi-VN", { month: "long", year: "numeric" })
);

function prevMonth() {
  const d = new Date(currentMonth.value);
  d.setMonth(d.getMonth() - 1);
  currentMonth.value = d;
}
function nextMonth() {
  const d = new Date(currentMonth.value);
  d.setMonth(d.getMonth() + 1);
  currentMonth.value = d;
}

/* ---------- generate days of month ---------- */
const days = computed(() => {
  const year = currentMonth.value.getFullYear();
  const month = currentMonth.value.getMonth();
  const daysInMonth = new Date(year, month + 1, 0).getDate();

  const arr = [];
  // (optionally) you can pad leading blanks to align weekday grid — here we only show days
  for (let d = 1; d <= daysInMonth; d++) {
    const dayDate = new Date(year, month, d);
    const iso = dayDate.toISOString().slice(0, 10);
    const isToday = iso === new Date().toISOString().slice(0, 10);
    const isPast = dayDate.getTime() < today.getTime();
    arr.push({ iso, label: d, isToday, isPast });
  }
  return arr;
});

/* ---------- visible slots generation (demo 08:00 -> 18:00) ---------- */
const visibleSlots = computed(() => {
  if (!selectedDate.value) return [];
  // Create a date at local midnight of selectedDate
  const [y, m, d] = selectedDate.value.split("-").map(Number);
  const date = new Date(y, m - 1, d, 0, 0, 0, 0);

  const startHour = 8;
  const endHour = 18;
  const out = [];
  for (let h = startHour; h < endHour; h++) {
    for (let mm = 0; mm < 60; mm += slotDuration.value) {
      const s = new Date(date);
      s.setHours(h, mm, 0, 0);
      const e = new Date(s);
      e.setMinutes(s.getMinutes() + slotDuration.value);
      out.push({
        start: s.toISOString(),
        end: e.toISOString(),
        remaining: Math.floor(Math.random() * 5), // demo random remaining
      });
    }
  }
  return out;
});

/* ---------- helpers ---------- */
function formatTime(iso) {
  const d = new Date(iso);
  return d.toLocaleTimeString("vi-VN", { hour: "2-digit", minute: "2-digit" });
}

function slotState(s) {
  const now = new Date();
  if (new Date(s.start) < now) return "past";
  if (selectedSlots.value.find((x) => x.start === s.start)) return "selected";
  if (s.remaining === 0) return "reserved";
  return "available";
}

/* ---------- interactions ---------- */
function selectDate(iso) {
  selectedDate.value = iso;
  selectedSlots.value = []; // reset selection when date changes
  liveMessage.value = `Bạn chọn ngày ${iso}`;
}

function toggleSlot(s) {
  const idx = selectedSlots.value.findIndex((x) => x.start === s.start);
  if (idx >= 0) {
    // remove immutably to ensure reactivity
    selectedSlots.value = selectedSlots.value.filter(
      (x) => x.start !== s.start
    );
    liveMessage.value = `Bạn đã bỏ chọn slot ${formatTime(s.start)}`;
  } else {
    selectedSlots.value = [...selectedSlots.value, s];
    liveMessage.value = `Bạn đã chọn slot ${formatTime(s.start)}`;
  }
}

function slotHover(s) {
  // placeholder: real implementation can show tooltip
  // liveMessage.value = `Slot hover ${formatTime(s.start)}`;
}

function metaFor(s) {
  return `Giảng viên: ${props.teacher} · Còn ${s.remaining} chỗ`;
}

function confirmSelection() {
  const summary = selectedSlots.value.map((s) => ({
    start: s.start,
    end: s.end,
    teacher: props.teacher,
  }));
  liveMessage.value = `Đã chọn ${selectedSlots.value.length} slot. Xác nhận.`;
  emit("confirm", summary);
}
</script>

<style scoped>
.booking-calendar {
  display: grid;
  grid-template-columns: 1fr 1.4fr;
  gap: var(--space-lg, 16px);
  padding: var(--space-md, 12px);
}
.controls {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 8px;
}
.grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
  margin-bottom: 12px;
}
.day {
  padding: 8px;
  background: var(--color-neutral-100, #f6f7fb);
  border-radius: 8px;
  text-align: center;
  cursor: pointer;
}
.day.is-today {
  border: 2px solid var(--color-primary, #0b69ff);
}
.day.is-disabled {
  opacity: 0.5;
  pointer-events: none;
}
.day.is-selected {
  background: var(--color-primary, #0b69ff);
  color: white;
}
.slots-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  max-height: 360px;
  overflow: auto;
  padding-right: 8px;
}

/* custom scrollbar (Webkit) */
.slots-list::-webkit-scrollbar {
  width: 10px;
}
.slots-list::-webkit-scrollbar-thumb {
  background: linear-gradient(180deg, #d1d7e0, #bfcbd9);
  border-radius: 999px;
}
.slots-list::-webkit-scrollbar-track {
  background: transparent;
}

.confirm {
  margin-top: 12px;
}
.sr-only {
  position: absolute;
  left: -10000px;
  top: auto;
  width: 1px;
  height: 1px;
  overflow: hidden;
}
</style>

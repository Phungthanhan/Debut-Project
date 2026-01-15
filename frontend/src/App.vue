<template>
  <div class="dashboard container">
    <!-- HEADER -->
    <header class="dash-header">
      <h1>Dashboard Goalin</h1>
    </header>

    <!-- MAIN -->
    <main class="dash-main">
      <!-- LEFT COLUMN -->
      <section class="left-col">
        <!-- COURSE LIST -->
        <div class="cards-wrap">
          <CourseCard
            v-for="(c, idx) in courses"
            :key="idx"
            v-bind="c"
            variant="medium"
            @register="onRegister(c)"
            @details="onDetails(c)"
          />
        </div>

        <!-- BOOKING PANEL -->
        <div class="card booking-panel">
          <div class="booking-header">
            <h3>Đặt lịch học</h3>
            <span class="booking-meta">
              Giảng viên: <strong>{{ teacher }}</strong>
            </span>
          </div>

          <div class="booking-body">
            <!-- CALENDAR -->
            <div class="calendar-wrap">
              <BookingCalendar
                :teacher="teacher"
                @select="onDateSelect"
              />
            </div>

            <!-- SLOTS -->
            <div class="slots-wrap">
              <div class="slots-controls">
                <label>Thời lượng:</label>
                <select v-model="slotDuration">
                  <option :value="30">30 phút</option>
                  <option :value="60">60 phút</option>
                </select>
              </div>

              <div
                class="slots-grid"
                :class="{ disabled: !selectedDate }"
              >
                <Slot
                  v-for="s in visibleSlots"
                  :key="s.start"
                  :slot="s"
                  :label="formatTime(s.start)"
                  :state="slotState(s)"
                  :metaText="`Còn ${s.remaining} chỗ`"
                  :disabled="!selectedDate"
                  @toggle="toggleSlot"
                />
              </div>

              <div class="slots-footer">
                <button
                  class="btn-primary"
                  :disabled="selectedSlots.length === 0"
                  @click="confirmSelection"
                >
                  Xác nhận ({{ selectedSlots.length }})
                </button>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- RIGHT COLUMN -->
      <aside class="right-col">
        <!-- MINI CALENDAR -->
        <div class="card mini-calendar">
          <h4>Lịch nhanh</h4>
          <BookingCalendar :teacher="teacher" />
        </div>

        <!-- STATS -->
        <div class="card stats">
          <h4>Doanh thu theo tháng</h4>
          <LineChart :data="chartData" />
        </div>
      </aside>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import CourseCard from '@/components/CourseCard.vue'
import BookingCalendar from '@/components/BookingCalendar.vue'
import Slot from '@/components/Slot.vue'
import LineChart from '@/components/LineChart.vue'

/* ===== DATA ===== */
const teacher = 'Nguyễn Văn A'

const courses = ref([
  {
    title: 'Lập trình Java nâng cao',
    teacher: 'Nguyễn Văn A',
    teacherAvatar: '/images/avatar-default.jpg',
    price: 1200000,
    rating: 4.8,
    enrollCount: 1200,
    tags: ['Java', 'OOP'],
    cover: '/images/java-16-9.jpg'
  },
  {
    title: 'React chuyên sâu',
    teacher: 'Trần B',
    teacherAvatar: '/images/avatar-default.jpg',
    price: 900000,
    rating: 4.7,
    enrollCount: 800,
    tags: ['React', 'Frontend'],
    cover: '/images/react-16-9.jpg'
  }
])

/* ===== BOOKING ===== */
const slotDuration = ref(30)
const selectedDate = ref<Date | null>(null)
const selectedSlots = ref<any[]>([])

function onDateSelect(date: Date) {
  selectedDate.value = date
  selectedSlots.value = []
}

const visibleSlots = computed(() => {
  if (!selectedDate.value) return []

  const base = new Date(selectedDate.value)
  base.setHours(8, 0, 0, 0)

  const arr: any[] = []
  for (let i = 0; i < 8; i++) {
    const start = new Date(base.getTime() + i * slotDuration.value * 60000)
    const end = new Date(start.getTime() + slotDuration.value * 60000)

    arr.push({
      start: start.toISOString(),
      end: end.toISOString(),
      remaining: Math.floor(Math.random() * 5)
    })
  }
  return arr
})

function formatTime(iso: string) {
  return new Date(iso).toLocaleTimeString('vi-VN', {
    hour: '2-digit',
    minute: '2-digit'
  })
}

function slotState(s: any) {
  if (s.remaining === 0) return 'reserved'
  if (selectedSlots.value.find(x => x.start === s.start)) return 'selected'
  return 'available'
}

function toggleSlot(s: any) {
  const idx = selectedSlots.value.findIndex(x => x.start === s.start)
  if (idx >= 0) {
    selectedSlots.value.splice(idx, 1)
  } else {
    selectedSlots.value.push(s)
  }
}

function confirmSelection() {
  alert(`Xác nhận ${selectedSlots.value.length} slot`)
}

/* ===== ACTIONS ===== */
function onRegister(c: any) {
  alert('Đăng ký: ' + c.title)
}

function onDetails(c: any) {
  alert('Xem chi tiết: ' + c.title)
}

/* ===== CHART ===== */
const chartData = {
  labels: ['Tháng 1', 'Tháng 2', 'Tháng 3', 'Tháng 4'],
  datasets: [
    {
      label: 'Doanh thu (₫)',
      data: [1200000, 1450000, 800000, 2100000],
      borderColor: 'var(--color-primary)',
      backgroundColor: 'rgba(11,105,255,0.08)',
      tension: 0.35,
      pointRadius: 4
    }
  ]
}
</script>

<style scoped>
.container {
  max-width: 1200px;
  margin: 24px auto;
  padding: 0 16px;
}

.dash-header h1 {
  margin-bottom: 16px;
  font-size: 22px;
  font-weight: 700;
}

.dash-main {
  display: grid;
  grid-template-columns: 760px 1fr;
  gap: 24px;
  align-items: start;
}

/* LEFT */
.left-col {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.cards-wrap {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 16px;
}

/* CARD */
.card {
  background: var(--color-surface);
  border-radius: var(--radius-md);
  padding: 16px;
  box-shadow: var(--card-shadow);
}

/* BOOKING */
.booking-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.booking-body {
  display: flex;
  gap: 16px;
}

.calendar-wrap {
  width: 320px;
}

.slots-wrap {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.slots-controls {
  display: flex;
  gap: 12px;
  align-items: center;
}

.slots-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  max-height: 320px;
  overflow-y: auto;
}

.slots-grid.disabled {
  opacity: 0.5;
  pointer-events: none;
}

.btn-primary {
  background: var(--color-primary);
  color: #fff;
  border: none;
  padding: 10px 14px;
  border-radius: 10px;
  cursor: pointer;
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* RIGHT */
.right-col {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* RESPONSIVE */
@media (max-width: 1100px) {
  .dash-main {
    grid-template-columns: 1fr;
  }

  .calendar-wrap {
    width: 100%;
  }
}
</style>

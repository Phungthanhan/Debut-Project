<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router'; 
import { useEnrollmentStore } from '../store';
import { Clock, User, PlayCircle, BookOpen, AlertCircle, Loader2 } from 'lucide-vue-next';

const store = useEnrollmentStore();
const router = useRouter(); 

onMounted(() => {
  store.fetchMyClasses();
});

// Format ngày giờ
const formatDateTime = (isoStr: string) => {
  if (!isoStr) return 'Đang cập nhật lịch'; 
  const d = new Date(isoStr);
  return `${d.getHours()}:${d.getMinutes().toString().padStart(2, '0')} - ${d.getDate()}/${d.getMonth() + 1}`;
};

// State loading cục bộ để hiện icon xoay xoay khi đang gọi API join
const joiningClassId = ref<number | null>(null);

// 🔥 HÀM XỬ LÝ VÀO LỚP (GỌI API ĐIỂM DANH & MỞ TAB)
const handleJoinClass = async (classId: number) => {
  if (joiningClassId.value) return; // Chặn double click
  joiningClassId.value = classId;

  try {
    // Gọi action joinClass trong store (Action này sẽ gọi API POST /join)
    const success = await store.joinClass(classId);
    
    // Nếu thành công (đã mở tab), ta có thể reload lại list để cập nhật trạng thái nếu cần
    // if (success) store.fetchMyClasses();

  } catch (error) {
    console.error("Lỗi join class:", error);
  } finally {
    joiningClassId.value = null;
  }
};
</script>

<template>
  <div class="min-h-screen bg-background pb-20">
    <div class="bg-card border-b border-border">
      <div class="container mx-auto px-4 py-8">
        <h1 class="text-3xl font-bold text-foreground">Lớp học của tôi</h1>
        <p class="text-muted-foreground mt-1">Theo dõi tiến độ và tham gia các buổi học trực tuyến.</p>
      </div>
    </div>

    <div class="container mx-auto px-4 py-8">
      
      <div v-if="store.isFetchingClasses" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div v-for="i in 3" :key="i" class="h-64 bg-muted/40 rounded-xl animate-pulse border border-border"></div>
      </div>

      <div v-else-if="store.myClasses.length === 0" class="text-center py-20 bg-card rounded-xl border border-dashed border-border">
        <div class="w-16 h-16 bg-muted rounded-full flex items-center justify-center mx-auto mb-4">
          <BookOpen class="w-8 h-8 text-muted-foreground" />
        </div>
        <h3 class="font-bold text-lg text-foreground">Bạn chưa đăng ký khóa học nào</h3>
        <p class="text-muted-foreground mt-2 mb-6">Hãy khám phá các gói định hướng để bắt đầu hành trình.</p>
        <router-link to="/enrollment/packages" class="inline-flex items-center justify-center px-6 py-2.5 bg-primary text-primary-foreground font-bold rounded-lg hover:bg-primary/90 transition shadow-lg shadow-primary/20">
          Khám phá ngay
        </router-link>
      </div>

      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div 
          v-for="item in store.myClasses" 
          :key="item.classId"
          class="group bg-card border border-border rounded-xl overflow-hidden shadow-sm hover:shadow-md transition-all duration-300 flex flex-col"
        >
          <div class="h-40 bg-muted relative">
            <img v-if="item.thumbnail" :src="item.thumbnail" class="w-full h-full object-cover" />
            <div v-else class="w-full h-full flex items-center justify-center bg-primary/5 text-primary font-bold">GOALIN</div>
            
            <div class="absolute top-3 right-3 px-2 py-1 rounded text-[10px] font-bold uppercase shadow-sm"
              :class="{
                'bg-green-100 text-green-700': item.participationStatus === 'STUDYING',
                'bg-blue-100 text-blue-700': item.participationStatus === 'REGISTERED',
                'bg-gray-100 text-gray-600': item.participationStatus === 'COMPLETED'
              }"
            >
              {{ item.participationStatus === 'STUDYING' ? 'Đang học' : (item.participationStatus === 'REGISTERED' ? 'Sắp khai giảng' : 'Đã xong') }}
            </div>
          </div>

          <div class="p-5 flex-1 flex flex-col">
            <h3 class="font-bold text-lg text-foreground mb-1 line-clamp-1 group-hover:text-primary transition-colors">
              {{ item.title }}
            </h3>
            <p class="text-xs text-muted-foreground flex items-center gap-1 mb-4">
              <User class="w-3 h-3" /> GV: {{ item.instructorName }}
            </p>

            <div class="bg-accent/50 rounded-lg p-3 mb-4 border border-border/50">
              <p class="text-[10px] text-muted-foreground uppercase font-bold mb-1">Buổi học tiếp theo</p>
              <div v-if="item.nextSession" class="flex items-center gap-2 text-sm font-medium text-foreground">
                <Clock class="w-4 h-4 text-primary" />
                {{ formatDateTime(item.nextSession) }}
              </div>
              <div v-else class="text-sm text-muted-foreground italic flex items-center gap-2">
                <AlertCircle class="w-4 h-4" /> Đang cập nhật lịch
              </div>
            </div>

            <div class="mt-auto">
              <div class="flex justify-between text-xs mb-1.5">
                <span class="text-muted-foreground">Tiến độ</span>
                <span class="font-bold text-foreground">{{ item.progressPercent }}%</span>
              </div>
              <div class="h-2 w-full bg-muted rounded-full overflow-hidden">
                <div class="h-full bg-primary transition-all duration-500" :style="{ width: item.progressPercent + '%' }"></div>
              </div>
            </div>
          </div>

          <div class="p-4 border-t border-border bg-muted/10">
            <button 
              @click="handleJoinClass(item.classId)"
              :disabled="item.participationStatus === 'COMPLETED' || joiningClassId === item.classId"
              class="w-full py-2.5 rounded-lg font-bold text-sm flex items-center justify-center gap-2 transition-all"
              :class="item.participationStatus === 'COMPLETED' 
                ? 'bg-muted text-muted-foreground cursor-not-allowed' 
                : 'bg-primary text-primary-foreground hover:bg-primary/90 shadow-lg shadow-primary/20'"
            >
              <Loader2 v-if="joiningClassId === item.classId" class="w-4 h-4 animate-spin" />
              <PlayCircle v-else class="w-4 h-4" />
              {{ joiningClassId === item.classId ? 'Đang vào lớp...' : (item.participationStatus === 'COMPLETED' ? 'Đã kết thúc' : 'Vào lớp học') }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
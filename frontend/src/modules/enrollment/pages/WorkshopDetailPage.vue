// frontend/src/modules/enrollment/pages/WorkshopDetailPage.vue
<script setup lang="ts">
import { ref, onMounted, computed, defineAsyncComponent } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useEnrollmentStore } from '../store';
import { ElMessageBox, ElMessage } from 'element-plus';
import { 
  Calendar, Clock, MapPin, CheckCircle2, 
  ArrowRight, Mic2, PlayCircle, Share2, AlertCircle, User, Check 
} from 'lucide-vue-next';

import { TermService } from '@/modules/terms/service/term.service';
import WorkshopSidebar from '../components/WorkshopSidebar.vue';

const BookingWizard = defineAsyncComponent(() => import('../components/BookingWizard.vue'));

const route = useRoute();
const router = useRouter();
const store = useEnrollmentStore();

const packageId = Number(route.params.id);
const showBookingWizard = ref(false);
const classTerm = ref<any>(null);
const isAgreed = ref(false);
const showTermDialog = ref(false);
const submittingTerm = ref(false);

const fetchClassTerm = async (id: number) => {
  try {
    const res: any = await TermService.getActiveTerm('WORKSHOP');
    if (res?.result) {
      classTerm.value = res.result;
    } else if (res?.data?.result) {
      classTerm.value = res.data.result;
    } else if (res && !res.error) {
      classTerm.value = res; 
    }
  } catch (error) {
    console.error("Lỗi khi tải điều khoản workshop:", error);
  }
};

const workshopInfo = computed(() => {
  const pkg = store.currentPackage;
  if (!pkg || !pkg.availableClasses || pkg.availableClasses.length === 0) return null;
  
  const cls = pkg.availableClasses[0];
  if (!cls) return null;
  
  return {
    id: pkg.id,
    classId: cls.id,
    title: pkg.name,
    description: pkg.description,
    price: pkg.price,
    contentDetail: pkg.contentDetail,
    
    thumbnail: cls.thumbnail,
    startDate: cls.startDate,
    endDate: cls.endDate,
    platform: cls.platform,
    maxParticipants: cls.capacity,
    enrolledCount: cls.enrolledCount,
    remainingSlots: cls.remainingSlots,
    status: cls.status,
    
    instructorName: cls.instructorName,
    instructorAvatar: cls.instructorAvatar,
    instructorBio: cls.instructorBio
  };
});

// 🔥 KHAI BÁO CÁC COMPUTED CHO PAGE
const isValidWorkshop = computed(() => workshopInfo.value !== null);

const isAlreadyRegistered = computed(() => {
  if (!workshopInfo.value) return false;
  const myClass = store.myClasses.find(c => c.classId === workshopInfo.value?.classId);
  return myClass && !['CANCELLED', 'CANCELED'].includes(myClass.participationStatus?.toUpperCase());
});

const classStatus = computed(() => {
  if (!workshopInfo.value) return 'closed';
  if ((workshopInfo.value?.remainingSlots ?? 0) <= 0) return 'full';
  return workshopInfo.value?.status?.toLowerCase() || 'open';
});

const isTimeToLearn = computed(() => {
  if (!workshopInfo.value?.startDate) return false;
  return new Date(workshopInfo.value.startDate).getTime() <= Date.now();
});

const calculatedAgenda = computed(() => {
  const info = workshopInfo.value;
  if (!info || !info.startDate) return [];

  const startTime = new Date(info.startDate);
  const endTime = info.endDate ? new Date(info.endDate) : new Date(startTime.getTime() + 2 * 60 * 60 * 1000);
  const totalMinutes = Math.max(0, (endTime.getTime() - startTime.getTime()) / 60000);

  let parts = [];
  if (info.contentDetail && info.contentDetail.trim() !== '') {
     parts = info.contentDetail.replace(/\\n/g, '\n').split('\n').map((i: string) => i.trim()).filter((i: string) => i !== '');
  } else {
     parts = [
       "Check-in & Networking: Đón khách, ổn định chỗ ngồi trực tuyến.",
       "Chia sẻ chuyên đề cốt lõi: Diễn giả trình bày các case study thực tế.",
       "Hỏi đáp trực tiếp cùng Diễn giả: Giải quyết bài toán của học viên."
     ];
  }

  const minutesPerPart = Math.floor(totalMinutes / parts.length) || 30; 
  const agenda = [];
  let currentStartTime = new Date(startTime);

  const formatTimeStr = (d: Date) => `${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}`;

  for (let i = 0; i < parts.length; i++) {
    const addMinutes = (i === parts.length - 1) ? (totalMinutes - (minutesPerPart * i)) : minutesPerPart;
    const currentEndTime = new Date(currentStartTime.getTime() + addMinutes * 60000);

    const part = parts[i];
    const splitIndex = typeof part === 'string'
      ? (part.indexOf(':') !== -1 ? part.indexOf(':') : (part.indexOf('-') !== -1 ? part.indexOf('-') : -1))
      : -1;
    let title = part;
    let desc = '';
    
    if (splitIndex !== -1 && typeof part === 'string') {
       title = part.substring(0, splitIndex).trim();
       desc = part.substring(splitIndex + 1).trim();
    }

    agenda.push({
       timeRange: `${formatTimeStr(currentStartTime)} - ${formatTimeStr(currentEndTime)}`,
       title: title,
       description: desc
    });

    currentStartTime = currentEndTime;
  }

  return agenda;
});

onMounted(async () => {
  await store.fetchWorkshopDetail(packageId);
  if (store.myClasses.length === 0) {
    await store.fetchMyClasses();
  }
  
  if (workshopInfo.value && workshopInfo.value.classId) {
    await fetchClassTerm(workshopInfo.value.classId);
  }
});

const handleRegister = async () => {
  if (!workshopInfo.value || !workshopInfo.value?.classId) {
    ElMessage.warning("Sự kiện này hiện chưa có lớp chính thức để đăng ký.");
    return;
  }
  
  if (classTerm.value && !isAgreed.value) {
    ElMessage.warning('Vui lòng tích chọn đồng ý với Điều khoản & Nội quy trước khi đăng ký!');
    return;
  }
  
  if (classTerm.value && isAgreed.value) {
    const targetTermId = classTerm.value.id || classTerm.value.termId || classTerm.value.term_id;
    if (targetTermId) {
      try {
        await TermService.acceptTerm(targetTermId); 
      } catch (error) {
        console.warn("Lưu lịch sử điều khoản thất bại nhưng vẫn tiếp tục đăng ký.", error);
      }
    }
  }
  
  // 3. Xử lý đăng ký Workshop miễn phí hoặc có phí
  if (workshopInfo.value?.price === 0) {
    try {
      await ElMessageBox.confirm('Xác nhận đăng ký tham gia Workshop này? (Miễn phí)', 'Đăng ký', { confirmButtonText: 'Đăng ký ngay', cancelButtonText: 'Hủy' });
      const result = await store.registerClass(workshopInfo.value.classId);
      if (result) {
         await ElMessageBox.alert('Bạn đã đăng ký thành công! Chi tiết sự kiện đã được cập nhật trong Không gian học tập.', 'Thành công', { type: 'success' });
         router.push('/enrollment/my-learning');
      }
    } catch (e: any) {
       if (e !== 'cancel') {
         const errorMessage = e.response?.data?.message || e.message || 'Đăng ký thất bại!';
         ElMessage.error(errorMessage);
       }
    }
    return;
  }
  
  showBookingWizard.value = true;
};

const joiningClassId = ref<number | null>(null);
const handleJoinClass = async () => {
  if (!workshopInfo.value?.classId) return;
  joiningClassId.value = workshopInfo.value.classId;
  try {
    await store.joinClass(workshopInfo.value.classId);
    ElMessage.success("Đang chuyển hướng đến phòng Meet...");
  } catch (error) {
    ElMessage.error("Chưa tới giờ hoặc không thể lấy link Meet lúc này.");
  } finally {
    joiningClassId.value = null;
  }
};

const handleAcceptTerm = async () => {
  try {
    submittingTerm.value = true;
    await TermService.acceptTerm(classTerm.value.id); 
    
    isAgreed.value = true;
    showTermDialog.value = false;
    
    handleRegister(); 
  } catch (error: any) {
     const errorMessage = error.response?.data?.message || error.message || "Có lỗi xảy ra khi xác nhận điều khoản.";
     ElMessage.error(errorMessage);
  } finally {
     submittingTerm.value = false;
  }
};

const handleBookingSuccess = async () => {
  showBookingWizard.value = false;
  await ElMessageBox.alert('Chúc mừng! Bạn đã đăng ký giữ chỗ thành công.', 'Thành công');
  router.push('/enrollment/my-learning');
};

const handleShare = () => {
  navigator.clipboard.writeText(window.location.href);
  ElMessage.success("Đã copy đường dẫn sự kiện!");
};

const formatPrice = (val: number | undefined) => (!val || val === 0) ? 'Miễn phí' : new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
const formatDate = (dateStr: string | null | undefined) => {
  if (!dateStr) return 'Đang cập nhật';
  const d = new Date(dateStr);
  return isNaN(d.getTime()) ? 'Đang cập nhật' : `${d.getDate()} tháng ${d.getMonth() + 1}, ${d.getFullYear()}`;
};
const formatTime = (dateStr: string | null | undefined) => {
  if (!dateStr) return 'Đang cập nhật';
  const d = new Date(dateStr);
  return isNaN(d.getTime()) ? 'Đang cập nhật' : `${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}`;
};

const wizardPkg = computed(() => {
  const info = workshopInfo.value;
  if (!info) return null;
  return {
    id: info.id,
    name: info.title,
    description: info.description,
    price: info.price,
    targetStudentCount: info.maxParticipants,
    classTypeName: "WORKSHOP",
    availableClasses: [{
       id: info.classId,
       title: info.title,
       price: info.price,
       capacity: info.maxParticipants,
       status: info.status,
       instructorName: info.instructorName,
       instructorAvatar: info.instructorAvatar,
       startDate: info.startDate || new Date().toISOString(),
       scheduleTime: formatTime(info.startDate),
       remainingSlots: info.remainingSlots
    }]
  };
});
</script>

<template>
  <div class="min-h-screen bg-white font-sans pb-20">
    <div v-if="store.isLoading" class="h-screen flex items-center justify-center">
      <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-orange-500"></div>
    </div>

    <div v-else-if="isValidWorkshop">
      <div class="relative bg-[#0f172a] text-white overflow-hidden">
        <div class="absolute top-0 right-0 w-[600px] h-[600px] bg-blue-600/20 rounded-full blur-3xl -mr-32 -mt-32"></div>
        <div class="absolute bottom-0 left-0 w-[500px] h-[500px] bg-orange-500/10 rounded-full blur-3xl -ml-20 -mb-20"></div>

        <div class="container mx-auto px-4 py-16 relative z-10">
          <div class="flex flex-col lg:flex-row gap-12 items-center">
            
            <div class="flex-1 space-y-6">
              <div class="flex items-center gap-3">
                <span class="bg-orange-500 text-white text-xs font-bold px-3 py-1 rounded-full uppercase tracking-wider animate-pulse">Live Workshop</span>
                
                <span v-if="classStatus === 'open'" class="bg-green-500/20 text-green-400 border border-green-500/30 text-xs font-bold px-3 py-1 rounded-full flex items-center gap-1">
                  <span class="w-2 h-2 rounded-full bg-green-500"></span> Đang mở đăng ký
                </span>
                <span v-else-if="classStatus === 'expired'" class="bg-gray-500/20 text-gray-400 border border-gray-500/30 text-xs font-bold px-3 py-1 rounded-full">
                  Sự kiện đã kết thúc
                </span>
                <span v-else class="bg-red-500/20 text-red-400 border border-red-500/30 text-xs font-bold px-3 py-1 rounded-full">
                  Đã hết chỗ / Đóng đăng ký
                </span>
              </div>

              <h1 class="text-4xl lg:text-5xl font-extrabold leading-tight text-transparent bg-clip-text bg-gradient-to-r from-white to-blue-200">
                {{ workshopInfo?.title }}
              </h1>

              <div class="text-lg text-gray-300 max-w-2xl leading-relaxed">
                {{ workshopInfo?.description }}
              </div>

              <div class="grid grid-cols-2 md:grid-cols-4 gap-6 pt-4 border-t border-white/10">
                <div><div class="text-xs text-gray-400 uppercase font-bold mb-1">Ngày diễn ra</div><div class="font-bold text-lg flex items-center gap-2"><Calendar class="w-5 h-5 text-orange-400" /> {{ formatDate(workshopInfo?.startDate) }}</div></div>
                <div><div class="text-xs text-gray-400 uppercase font-bold mb-1">Giờ bắt đầu</div><div class="font-bold text-lg flex items-center gap-2"><Clock class="w-5 h-5 text-blue-400" /> {{ formatTime(workshopInfo?.startDate) }}</div></div>
                <div><div class="text-xs text-gray-400 uppercase font-bold mb-1">Hình thức</div><div class="font-bold text-lg flex items-center gap-2"><MapPin class="w-5 h-5 text-green-400" /> {{ workshopInfo?.platform || 'Online' }}</div></div>
                <div><div class="text-xs text-gray-400 uppercase font-bold mb-1">Chi phí</div><div class="font-bold text-lg text-orange-400">{{ formatPrice(workshopInfo?.price) }}</div></div>
              </div>

              <div v-if="classTerm && !isAlreadyRegistered && classStatus === 'open'" class="pt-6 flex items-start gap-3">
                 <input 
                   type="checkbox" 
                   v-model="isAgreed" 
                   class="w-5 h-5 mt-0.5 rounded border-gray-400 bg-white/10 accent-blue-500 cursor-pointer" 
                 />
                 <span class="text-sm text-gray-300 transition-colors" :class="{'text-red-400 font-medium': !isAgreed}">
                    Tôi đã đọc, hiểu rõ và đồng ý với 
                    <button @click.prevent="showTermDialog = true" class="text-blue-400 font-bold hover:underline">
                      Điều khoản & Nội quy Workshop
                    </button>
                 </span>
              </div>

              <div class="flex items-center gap-4 pt-4">
                <button 
                  @click="isAlreadyRegistered ? handleJoinClass() : handleRegister()"
                  :disabled="(!isAlreadyRegistered && classStatus !== 'open') || !workshopInfo?.classId || (isAlreadyRegistered && !isTimeToLearn)"
                  class="bg-gradient-to-r from-blue-600 to-blue-700 hover:from-blue-700 hover:to-blue-800 text-white font-bold py-4 px-8 rounded-xl shadow-lg transition-all flex items-center justify-center gap-2 group mb-3 disabled:opacity-70 disabled:cursor-not-allowed"
                >
                  {{ 
                    isAlreadyRegistered 
                      ? (isTimeToLearn ? 'Vào phòng Meet ngay' : 'Chưa đến giờ (Chưa có link)') 
                      : (!workshopInfo?.classId ? 'Sắp mở cổng đăng ký' : (classStatus === 'expired' ? 'Sự kiện đã kết thúc' : (classStatus === 'full' ? 'Đã hết chỗ' : 'Đăng ký tham gia ngay'))) 
                  }}
                  <ArrowRight v-if="classStatus === 'open' && !isAlreadyRegistered && workshopInfo?.classId" class="w-5 h-5 group-hover:translate-x-1 transition-transform" />
                </button>
                <button @click="handleShare" class="bg-white/10 hover:bg-white/20 text-white font-bold py-4 px-6 rounded-xl backdrop-blur-md transition flex items-center gap-2 mb-3">
                  <Share2 class="w-5 h-5" /> Chia sẻ
                </button>
              </div>
            </div>

            <div class="w-full lg:w-[450px] relative group">
              <div class="absolute -inset-1 bg-gradient-to-r from-blue-600 to-orange-600 rounded-2xl blur opacity-30 group-hover:opacity-50 transition duration-1000"></div>
              <div class="relative bg-gray-900 rounded-2xl overflow-hidden aspect-video shadow-2xl border border-white/10">
                <img :src="workshopInfo?.thumbnail || 'https://images.unsplash.com/photo-1544531586-fde5298cdd40?q=80&w=800'" class="w-full h-full object-cover opacity-90 group-hover:scale-105 transition-transform duration-700" />
                <div class="absolute inset-0 flex items-center justify-center">
                  <div class="w-16 h-16 bg-white/20 backdrop-blur-md rounded-full flex items-center justify-center border border-white/30 text-white group-hover:scale-110 transition-transform"><PlayCircle class="w-8 h-8 fill-current" /></div>
                </div>
              </div>
            </div>

          </div>
        </div>
      </div>

      <div class="container mx-auto px-4 py-16">
        <div class="grid grid-cols-1 lg:grid-cols-12 gap-12">
          
          <div class="lg:col-span-8 space-y-12">
            <section>
              <h3 class="text-2xl font-bold text-gray-900 mb-6 flex items-center gap-2">
                <div class="w-1 h-8 bg-orange-500 rounded-full"></div> Nội dung chương trình
              </h3>
              
              <div class="bg-gray-50 border border-gray-100 rounded-2xl p-8 mb-8">
                <h4 class="text-lg font-bold text-gray-900 mb-6 flex items-center gap-2">
                  <Clock class="w-5 h-5 text-blue-600" /> Lịch trình dự kiến (Agenda)
                </h4>
                
                <div v-if="calculatedAgenda.length > 0" class="relative border-l-2 border-orange-200 ml-3 space-y-8 mt-4">
                  <div v-for="(item, idx) in calculatedAgenda" :key="idx" class="relative pl-6">
                    <div class="absolute -left-[9px] top-1 w-4 h-4 rounded-full bg-white border-4 border-orange-500" :class="idx % 2 === 0 ? 'border-orange-500' : 'border-blue-500'"></div>
                    <div class="font-bold text-sm mb-1" :class="idx % 2 === 0 ? 'text-orange-600' : 'text-blue-600'">{{ item.timeRange }}</div>
                    <h5 class="text-gray-900 font-bold mb-1">{{ item.title }}</h5>
                    <p v-if="item.description" class="text-sm text-gray-500">{{ item.description }}</p>
                  </div>
                </div>
              </div>
              
              <div class="mt-6 grid gap-4 md:grid-cols-2">
                <div class="flex items-start gap-3 p-4 bg-blue-50/50 rounded-xl border border-blue-100">
                  <CheckCircle2 class="w-6 h-6 text-blue-600 shrink-0 mt-0.5" />
                  <div><h4 class="font-bold text-gray-900">Kiến thức thực tiễn</h4><p class="text-sm text-gray-500">Áp dụng được ngay vào công việc.</p></div>
                </div>
                <div class="flex items-start gap-3 p-4 bg-orange-50/50 rounded-xl border border-orange-100">
                  <CheckCircle2 class="w-6 h-6 text-orange-600 shrink-0 mt-0.5" />
                  <div><h4 class="font-bold text-gray-900">Q&A trực tiếp</h4><p class="text-sm text-gray-500">Giải đáp thắc mắc 1:1 cùng chuyên gia.</p></div>
                </div>
              </div>
            </section>

            <section>
              <h3 class="text-2xl font-bold text-gray-900 mb-6 flex items-center gap-2">
                <div class="w-1 h-8 bg-blue-600 rounded-full"></div> Diễn giả đồng hành
              </h3>
              <div class="flex items-center gap-6 p-6 bg-white border border-gray-200 rounded-2xl shadow-sm hover:shadow-md transition">
                <div class="w-24 h-24 rounded-full bg-gray-100 overflow-hidden shrink-0 border-4 border-blue-50 flex items-center justify-center">
                  <img v-if="workshopInfo?.instructorAvatar" :src="workshopInfo.instructorAvatar" class="w-full h-full object-cover" />
                  <User v-else class="w-10 h-10 text-gray-300" />
                </div>
                
                <div>
                  <div class="flex items-center gap-2 mb-1">
                    <h4 class="text-xl font-bold text-gray-900">{{ workshopInfo?.instructorName || 'Chuyên gia khách mời' }}</h4>
                    <span class="bg-blue-100 text-blue-700 text-[10px] font-bold px-2 py-0.5 rounded uppercase">Speaker</span>
                  </div>
                  <p class="text-gray-500 mb-3 text-sm">{{ workshopInfo?.instructorBio || 'Chuyên gia đào tạo & Tư vấn chiến lược' }}</p>
                  <div class="flex gap-2">
                    <div class="flex items-center gap-1 text-xs font-bold text-gray-600 bg-gray-100 px-2 py-1 rounded"><Mic2 class="w-3 h-3" /> Chuyên gia hệ thống GoalIn</div>
                  </div>
                </div>
              </div>
            </section>

          </div>

          <div class="lg:col-span-4">
             <WorkshopSidebar 
                :workshopInfo="workshopInfo" 
                :classStatus="classStatus" 
                :isAlreadyRegistered="isAlreadyRegistered ?? false" 
                :classTerm="classTerm"
                :isAgreed="isAgreed"
                @update:isAgreed="isAgreed = $event"
                @open-terms="showTermDialog = true"
                @register="handleRegister" 
                @share="handleShare" 
                @join="handleJoinClass"  />
          </div>

        </div>
      </div>

    </div>

    <div v-else class="h-screen flex flex-col items-center justify-center">
      <AlertCircle class="w-16 h-16 text-gray-300 mb-4" />
      <h3 class="text-xl font-bold text-gray-700">Sự kiện không tồn tại hoặc đã bị gỡ</h3>
      <button @click="router.push('/enrollment/packages')" class="mt-4 px-6 py-2 bg-blue-50 text-blue-600 rounded-xl font-bold hover:bg-blue-100 transition">Quay lại danh sách</button>
    </div>
    <el-dialog 
      v-model="showTermDialog" 
      :title="classTerm?.title || 'Nội quy & Điều khoản Workshop'" 
      width="750px" 
      top="8vh"
      class="premium-dialog"
      append-to-body
    >
      <div class="mb-4 text-sm text-slate-600 bg-orange-50 p-3 rounded-lg border border-orange-100">
        Vui lòng đọc kỹ và xác nhận đồng ý với các nội quy dưới đây để hoàn tất đăng ký sự kiện.
      </div>
      
      <div class="ql-editor !p-0 max-h-[60vh] overflow-y-auto custom-scrollbar" v-html="classTerm?.content"></div>
      
      <template #footer>
        <div class="flex justify-end gap-3 pt-4 border-t border-slate-100">
          <el-button size="large" class="!rounded-xl" @click="showTermDialog = false">Đóng lại</el-button>
        </div>
      </template>
    </el-dialog>

    <BookingWizard v-if="showBookingWizard" :isOpen="showBookingWizard" :pkg="(wizardPkg as any)" :preSelectedClassId="workshopInfo?.classId" @close="showBookingWizard = false" @success="handleBookingSuccess" />
  </div>
</template>
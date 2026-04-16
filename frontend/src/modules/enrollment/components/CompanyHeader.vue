<script setup lang="ts">
import { Star, ShieldCheck, Users, MapPin, CheckCircle2 } from 'lucide-vue-next';

defineProps({
  title: { type: String, default: "Trung Tâm Đào Tạo GoalIn" },
  slogan: { type: String, default: "Định hướng tương lai - Vững bước sự nghiệp" },
  rating: { type: Number, default: 4.9 },
  reviewCount: { type: Number, default: 120 },
  studentCount: { type: String, default: "5.000+" }
});
</script>

<template>
  <div class="bg-white border-b border-gray-200 shadow-sm relative z-30">
    
    <div class="h-48 md:h-64 w-full bg-gradient-to-r from-blue-900 via-blue-700 to-blue-500 relative overflow-hidden">
        <div class="absolute top-0 right-0 -mr-20 -mt-20 w-96 h-96 bg-white/5 rounded-full blur-3xl"></div>
        <div class="absolute bottom-0 left-0 -ml-20 -mb-20 w-72 h-72 bg-orange-500/20 rounded-full blur-3xl"></div>
        
        <div class="absolute inset-0 opacity-10 bg-[url('https://www.transparenttextures.com/patterns/cubes.png')]"></div>
    </div>

    <div class="container mx-auto px-4 pb-6">
      <div class="relative -mt-16 md:-mt-20 flex flex-col md:flex-row items-end md:items-start gap-6">
        
        <div class="relative group">
          <div class="w-32 h-32 md:w-40 md:h-40 rounded-2xl bg-white p-1.5 shadow-xl rotate-3 group-hover:rotate-0 transition-transform duration-300">
            <div class="w-full h-full bg-gradient-to-br from-blue-600 to-blue-800 rounded-xl flex items-center justify-center text-white overflow-hidden relative">
               <span class="text-5xl font-extrabold tracking-tighter">G</span>
               
               <div class="absolute top-0 -left-[100%] w-full h-full bg-gradient-to-r from-transparent via-white/20 to-transparent transform skew-x-12 group-hover:animate-shine"></div>
            </div>
          </div>
          <div class="absolute -bottom-2 -right-2 bg-orange-500 text-white p-1.5 rounded-full border-4 border-white shadow-sm" title="Đối tác tin cậy">
            <ShieldCheck class="w-5 h-5" />
          </div>
        </div>

        <div class="flex-1 pt-4 md:pt-20 text-center md:text-left w-full">
          <div class="flex flex-col md:flex-row md:justify-between md:items-end gap-4">
            
            <div>
              <h1 class="text-3xl md:text-4xl font-bold text-gray-900 leading-tight mb-2">
                {{ title }}
              </h1>
              
              <div class="flex flex-wrap items-center justify-center md:justify-start gap-3 text-sm text-gray-600">
                <span class="flex items-center gap-1.5 bg-blue-50 text-blue-700 px-3 py-1 rounded-full font-medium border border-blue-100">
                  <CheckCircle2 class="w-4 h-4" /> Đối tác chiến lược
                </span>
                <span class="hidden md:inline text-gray-300">|</span>
                <span class="flex items-center gap-1">
                  <MapPin class="w-4 h-4 text-gray-400" /> Hà Nội & Online
                </span>
              </div>
              
              <p class="text-gray-500 mt-3 italic">"{{ slogan }}"</p>
            </div>

            <div class="flex items-center gap-6 bg-gray-50 px-6 py-3 rounded-xl border border-gray-100 shadow-sm mx-auto md:mx-0">
              <div class="text-center">
                <div class="flex items-center gap-1 justify-center text-orange-500 font-bold text-xl">
                  {{ rating }} <Star class="w-5 h-5 fill-current" />
                </div>
                <div class="text-xs text-gray-400 font-medium uppercase tracking-wide">{{ reviewCount }} đánh giá</div>
              </div>
              
              <div class="w-px h-8 bg-gray-200"></div>

              <div class="text-center">
                <div class="flex items-center gap-1 justify-center text-blue-600 font-bold text-xl">
                  {{ studentCount }} <Users class="w-5 h-5" />
                </div>
                <div class="text-xs text-gray-400 font-medium uppercase tracking-wide">Học viên</div>
              </div>
            </div>

          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
@keyframes shine {
  100% {
    left: 200%;
  }
}
.group-hover\:animate-shine:hover {
  animation: shine 1s;
}
</style>
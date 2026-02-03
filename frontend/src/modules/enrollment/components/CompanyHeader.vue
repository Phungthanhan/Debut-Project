<script setup lang="ts">
import { Star, ShieldCheck, Users } from 'lucide-vue-next';

defineProps({
  title: { type: String, default: "Trung Tâm Đào Tạo GoalIn" },
  slogan: { type: String, default: "Định hướng tương lai - Vững bước sự nghiệp" },
  rating: { type: Number, default: 4.9 },
  reviewCount: { type: Number, default: 120 },
  studentCount: { type: String, default: "5.000+" }
});
</script>

<template>
  <div class="bg-background border-b border-border">
    <div class="h-32 w-full bg-gradient-to-r from-primary/10 via-primary/5 to-background relative overflow-hidden">
        <div class="absolute inset-0 bg-[url('https://www.transparenttextures.com/patterns/cubes.png')] opacity-10"></div>
    </div>

    <div class="container mx-auto px-4">
      <div class="relative -mt-12 mb-8 flex flex-col md:flex-row items-end md:items-center gap-6">
        
        <div class="w-28 h-28 rounded-2xl bg-white border-2 border-white shadow-xl flex items-center justify-center shrink-0 overflow-hidden relative z-10">
          <div class="w-full h-full bg-primary flex items-center justify-center text-white font-bold text-4xl">G</div>
        </div>

        <div class="flex-1 pb-2">
          <div class="flex flex-col md:flex-row md:items-center justify-between gap-4">
            
            <div>
              <h1 class="text-3xl font-bold text-foreground">{{ title }}</h1>
              <p class="text-muted-foreground text-sm mt-1 flex items-center gap-2">
                {{ slogan }}
                <span class="hidden md:inline-block w-1 h-1 rounded-full bg-muted-foreground"></span>
                <span class="hidden md:inline-flex items-center gap-1 text-green-600 bg-green-50 px-2 py-0.5 rounded-full text-xs font-medium border border-green-100">
                  <ShieldCheck class="w-3 h-3" /> Đối tác tin cậy
                </span>
              </p>
            </div>

            <div class="flex items-center gap-6">
              <div class="text-center md:text-right">
                <div class="flex items-center justify-center md:justify-end gap-1 text-yellow-500">
                  <span class="font-bold text-foreground text-lg">{{ rating }}</span>
                  <Star class="w-4 h-4 fill-current" />
                </div>
                <p class="text-xs text-muted-foreground">{{ reviewCount }} đánh giá</p>
              </div>

              <div class="w-px h-8 bg-border hidden md:block"></div>

              <div class="text-center md:text-right hidden md:block">
                <div class="flex items-center justify-end gap-1 text-primary">
                  <span class="font-bold text-foreground text-lg">{{ studentCount }}</span>
                  <Users class="w-4 h-4" />
                </div>
                <p class="text-xs text-muted-foreground">Học viên</p>
              </div>
            </div>

          </div>
        </div>
      </div>
    </div>
  </div>
</template>
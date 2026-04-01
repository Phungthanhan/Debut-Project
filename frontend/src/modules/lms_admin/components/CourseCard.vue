<template>
  <div class="bg-white border border-slate-100 rounded-[calc(var(--radius)+8px)] overflow-hidden shadow-sm hover:shadow-2xl transition-all duration-300 group flex flex-col hover-lift relative">
    
    <div class="absolute top-4 right-4 flex flex-col items-end gap-2 z-10">
      <div v-if="course.is_mandatory" class="bg-orange-100 text-orange-600 text-[10px] font-bold px-3 py-1.5 rounded-full uppercase border border-orange-200 shadow-sm">
        Bắt buộc
      </div>
      <div :class="course.status === 'DRAFT' ? 'bg-slate-100 text-slate-500 border-slate-200' : 'bg-emerald-100 text-emerald-600 border-emerald-200'" class="text-[10px] font-bold px-3 py-1.5 rounded-full uppercase border shadow-sm">
        {{ course.status === 'DRAFT' ? 'Bản Nháp' : 'Đang chạy' }}
      </div>
    </div>

    <div class="absolute top-4 left-4 z-10 opacity-0 group-hover:opacity-100 transition-opacity">
      <el-button circle size="small" class="!bg-white/80 !backdrop-blur-sm" @click="$emit('edit', course)">⚙️</el-button>
    </div>

    <div class="h-44 bg-gradient-to-br from-indigo-50 to-indigo-100 relative flex items-center justify-center border-b border-slate-50 overflow-hidden">
      <el-image 
        v-if="course.thumbnail_url" 
        :src="course.thumbnail_url" 
        class="absolute inset-0 w-full h-full group-hover:scale-110 transition-transform duration-500"
        fit="cover"
      >
        <template #error>
          <div class="flex items-center justify-center w-full h-full bg-slate-100">
             <span class="text-5xl opacity-50">🎓</span>
          </div>
        </template>
      </el-image>
      <span v-else class="text-5xl group-hover:scale-125 transition-transform duration-500 z-10">🎓</span>
    </div>

   <div class="p-6 flex-1 flex flex-col">
      <div class="mb-2">
         <span class="text-[10px] bg-purple-100 text-purple-600 font-bold px-2 py-1 rounded uppercase tracking-wider">
            📂 {{ course.category_name }}
         </span>
      </div>
      
      <h3 class="text-xl font-extrabold text-slate-800 mb-3 line-clamp-2 leading-tight" :title="course.title">{{ course.title }}</h3>
      <div class="flex-1 space-y-2 mb-5">
        <p class="text-sm text-slate-500 line-clamp-2">{{ course.description || "Chưa có mô tả khóa học" }}</p>
      </div>

      <div class="flex flex-col gap-2 mt-auto pt-5 border-t border-slate-100">
        
        <div class="flex gap-2 w-full">
          <el-button class="flex-1 w-1/2 !rounded-xl !h-12 !font-bold" size="large" @click="$emit('manage-lessons', course)">
            📝 Bài giảng
          </el-button>
          <el-button type="primary" plain class="flex-1 w-1/2 !rounded-xl !h-12 !font-bold" size="large" @click="$emit('manage-quiz', course)">
            🎯 Quiz
          </el-button>
        </div>
        
        <el-button v-if="course.status === 'DRAFT'" type="success" class="w-full !rounded-xl !h-10 !font-bold !bg-emerald-500 hover:!bg-emerald-600 !border-none mt-2" @click="$emit('publish', course.id)">
          🚀 Xác nhận chạy khóa học
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{ course: any }>();
defineEmits(['edit', 'manage-lessons', 'manage-quiz', 'publish']);
</script>
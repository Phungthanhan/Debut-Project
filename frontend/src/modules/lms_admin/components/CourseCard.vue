<template>
  <div 
    class="bg-white border rounded-[calc(var(--radius)+8px)] overflow-hidden shadow-sm hover:shadow-2xl transition-all duration-300 group flex flex-col hover-lift relative"
    :class="course.status === 'HIDDEN' ? 'border-rose-100 bg-slate-50' : 'border-slate-100'"
  >
    
    <div class="absolute top-4 right-4 flex flex-col items-end gap-2 z-10">
      <div v-if="course.is_mandatory" class="bg-orange-100 text-orange-600 text-[10px] font-bold px-3 py-1.5 rounded-full uppercase border border-orange-200 shadow-sm">
        Bắt buộc
      </div>
      <div 
        :class="{
          'bg-slate-100 text-slate-500 border-slate-200': course.status === 'DRAFT',
          'bg-rose-100 text-rose-600 border-rose-200': course.status === 'HIDDEN',
          'bg-emerald-100 text-emerald-600 border-emerald-200': course.status !== 'DRAFT' && course.status !== 'HIDDEN'
        }" 
        class="text-[10px] font-bold px-3 py-1.5 rounded-full uppercase border shadow-sm"
      >
        {{ course.status === 'DRAFT' ? 'Bản Nháp' : (course.status === 'HIDDEN' ? 'Đã Ẩn' : 'Đang chạy') }}
      </div>
    </div>

    <div class="absolute top-4 left-4 z-10 opacity-0 group-hover:opacity-100 transition-opacity">
      <el-tooltip 
        v-if="course.status === 'PUBLISHED'" 
        content="Khóa học đang chạy. Vui lòng Ẩn khóa học để chỉnh sửa!" 
        placement="top"
      >
        <el-button circle size="small" class="!bg-slate-200 !text-slate-400 !backdrop-blur-sm cursor-not-allowed">
          ⚙️
        </el-button>
      </el-tooltip>
      <el-button 
        v-else 
        circle 
        size="small" 
        class="!bg-white/80 !backdrop-blur-sm hover:!bg-white hover:shadow-md" 
        @click="$emit('edit', course)"
      >
        ⚙️
      </el-button>
    </div>

    <div class="h-44 bg-gradient-to-br from-indigo-50 to-indigo-100 relative flex items-center justify-center border-b border-slate-50 overflow-hidden">
      <el-image 
        v-if="course.thumbnail_url" 
        :src="course.thumbnail_url" 
        class="absolute inset-0 w-full h-full group-hover:scale-110 transition-transform duration-500"
        :class="{'grayscale opacity-80': course.status === 'HIDDEN'}"
        fit="cover"
      >
        <template #error>
          <div class="flex items-center justify-center w-full h-full bg-slate-100">
             <span class="text-5xl opacity-50">🎓</span>
          </div>
        </template>
      </el-image>
      <span v-else class="text-5xl group-hover:scale-125 transition-transform duration-500 z-10" :class="{'grayscale opacity-50': course.status === 'HIDDEN'}">🎓</span>
    </div>

    <div class="p-6 flex-1 flex flex-col">
      <div class="mb-3 flex flex-wrap gap-2 items-center">
        <span class="text-[10px] bg-blue-50 text-blue-600 border border-blue-100 font-bold px-2.5 py-1 rounded-md uppercase tracking-wider flex items-center gap-1 shadow-sm" :class="{'opacity-60': course.status === 'HIDDEN'}">
            ⏱️ Điều kiện hoàn thành: {{ course.completionCondition || course.completion_condition || 90 }}%
         </span>

         <span class="text-[10px] bg-purple-100 text-purple-600 font-bold px-2.5 py-1 rounded-md uppercase tracking-wider shadow-sm" :class="{'opacity-60': course.status === 'HIDDEN'}">
            📂 {{ course.category_name }}
         </span>
      </div>
      
      <h3 class="text-xl font-extrabold mb-3 line-clamp-2 leading-tight" :class="course.status === 'HIDDEN' ? 'text-slate-500' : 'text-slate-800'" :title="course.title">{{ course.title }}</h3>
      <div class="flex-1 space-y-2 mb-5">
        <p class="text-sm text-slate-500 line-clamp-2">{{ course.description || "Chưa có mô tả khóa học" }}</p>
      </div>

      <div class="flex flex-col gap-2 mt-auto pt-5 border-t border-slate-100">
        
       <div class="mt-4 flex gap-2 shrink-0">
        <el-tooltip 
          v-if="course.status === 'PUBLISHED'" 
          content="Vui lòng Ẩn khóa học để sửa Bài giảng" 
          placement="top"
        >
          <el-button 
            disabled 
            type="primary" 
            plain 
            class="flex-1 !rounded-xl !h-10 !font-bold !px-0 opacity-60 cursor-not-allowed"
          >
            📚 Bài
          </el-button>
        </el-tooltip>
        <el-button 
          v-else 
          type="primary" 
          plain 
          class="flex-1 !rounded-xl !h-10 !font-bold !px-0" 
          @click="$emit('manage-lessons', course)"
        >
          📚 Bài
        </el-button>

        <el-tooltip 
          v-if="course.status === 'PUBLISHED'" 
          content="Vui lòng Ẩn khóa học để sửa Bài thi" 
          placement="top"
        >
          <el-button 
            disabled 
            type="info" 
            plain 
            class="flex-1 !rounded-xl !h-10 !font-bold !px-0 opacity-60 cursor-not-allowed"
          >
            📝 Quiz
          </el-button>
        </el-tooltip>
        <el-button 
          v-else 
          type="info" 
          plain 
          class="flex-1 !rounded-xl !h-10 !font-bold !px-0" 
          @click="$emit('manage-quiz', course)"
        >
          📝 Quiz
        </el-button>

        <el-tooltip 
          v-if="course.status === 'PUBLISHED'" 
          content="Vui lòng Ẩn khóa học để sửa Bằng" 
          placement="top"
        >
          <el-button 
            disabled 
            type="warning" 
            plain 
            class="flex-1 !rounded-xl !h-10 !font-bold !px-0 opacity-60 cursor-not-allowed"
          >
            🎓 Bằng
          </el-button>
        </el-tooltip>
        <el-button 
          v-else 
          type="warning" 
          plain 
          class="flex-1 !rounded-xl !h-10 !font-bold !px-0" 
          @click="$emit('manage-certificate', course)"
        >
          🎓 Bằng
        </el-button>
      </div>
        
        <el-button v-if="course.status === 'DRAFT'" type="success" class="w-full !rounded-xl !h-10 !font-bold !bg-emerald-500 hover:!bg-emerald-600 !border-none mt-2" @click="$emit('publish', course.id)">
          🚀 Xác nhận chạy khóa học
        </el-button>

        <el-button v-else-if="course.status === 'HIDDEN'" type="success" class="w-full !rounded-xl !h-10 !font-bold !bg-emerald-500 hover:!bg-emerald-600 !border-none mt-2" @click="$emit('publish', course.id)">
          🚀 Mở chạy lại khóa học
        </el-button>

        <el-button v-else type="info" class="w-full !rounded-xl !h-10 !font-bold !bg-slate-100 !text-slate-600 hover:!bg-slate-200 !border-none mt-2 shadow-none" @click="$emit('hide', course.id)">
          👁️‍🗨️ Ẩn khóa học này
        </el-button>
        <el-button v-if="course.status === 'DRAFT'" type="danger" plain class="w-full !rounded-xl !h-10 !font-bold mt-2 !ml-0" @click="$emit('delete', course.id)">
          🗑️ Xóa
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{ course: any }>();
// 🛠️ ĐÃ THÊM: Sự kiện 'hide'
defineEmits(['edit', 'manage-lessons', 'manage-quiz','manage-certificate', 'publish', 'hide', 'delete']);
</script>
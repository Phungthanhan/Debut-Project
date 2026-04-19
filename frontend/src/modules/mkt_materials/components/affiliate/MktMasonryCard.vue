<template>
  <div 
    class="break-inside-avoid mb-4 rounded-2xl overflow-hidden bg-white shadow-sm border border-gray-100 group cursor-pointer hover:shadow-xl transition-all duration-300"
    @click="$emit('click', material)"
  >
    <div class="relative w-full bg-gray-50">
      <img 
        v-if="material.type === 'BANNER' || material.type === 'VIDEO'"
        :src="material.fileUrl || 'https://placehold.co/400x500/e2e8f0/64748b?text=No+Image'" 
        alt="Thumbnail"
        class="w-full h-auto object-cover"
      />
      <div 
        v-else
        class="w-full h-48 bg-gradient-to-br from-indigo-50 to-purple-50 flex items-center justify-center"
      >
        <svg v-if="material.type === 'DOCUMENT'" class="w-12 h-12 text-indigo-300" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 21h10a2 2 0 002-2V9.414a1 1 0 00-.293-.707l-5.414-5.414A1 1 0 0012.586 3H7a2 2 0 00-2 2v14a2 2 0 002 2z"></path></svg>
        <svg v-else class="w-12 h-12 text-purple-300" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"></path></svg>
      </div>

      <div class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-center justify-center backdrop-blur-[2px]">
        <div class="bg-white text-gray-900 px-4 py-2 rounded-full font-semibold text-sm shadow-lg flex items-center gap-2 transform translate-y-4 group-hover:translate-y-0 transition-transform duration-300">
          <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"></path></svg>
          Xem chi tiết
        </div>
      </div>
    </div>

    <div class="p-4">
      <h3 class="font-bold text-gray-900 leading-snug line-clamp-2">{{ material.title }}</h3>
      <p v-if="material.description" class="text-sm text-gray-500 mt-1 line-clamp-1">{{ material.description }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { MktMaterial } from '../../types/mkt_material.type';

defineProps<{
  material: MktMaterial;
}>();
defineEmits(['click']);
</script>
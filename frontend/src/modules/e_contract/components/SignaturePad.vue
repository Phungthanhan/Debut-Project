<template>
  <div class="signature-container bg-white border-2 border-dashed border-gray-300 rounded-xl overflow-hidden relative flex justify-center items-center shadow-inner group">
    
    <div v-if="isEmpty" class="absolute inset-0 flex items-center justify-center pointer-events-none text-gray-400 select-none z-0">
      <span class="text-sm font-medium">Vẽ chữ ký của bạn vào đây (chuột hoặc ngón tay)</span>
    </div>

    <canvas 
      ref="canvasRef" 
      width="400" 
      height="200" 
      class="signature-pad cursor-crosshair bg-white z-10"
      @mousedown="startDrawing"
      @touchstart="startDrawing"
    ></canvas>

    <div class="absolute bottom-2 right-2 flex gap-2 z-20">
      <el-button size="small" type="danger" plain @click="clear">Ký Lại</el-button>
    </div>
  </div>
</template>
<script setup lang="ts">
// BƯỚC 1: Xóa defineExpose và defineEmits khỏi dòng import
import { ref, onMounted, onUnmounted } from 'vue'; 
import SignaturePad from 'signature_pad';

const canvasRef = ref<HTMLCanvasElement | null>(null);
let padInstance: SignaturePad | null = null;
const isEmpty = ref(true);

// Vẫn xài bình thường không cần import
const emit = defineEmits(['endStroke']);

const startDrawing = () => {
  isEmpty.value = false;
};

onMounted(() => {
  if (canvasRef.value) {
    padInstance = new SignaturePad(canvasRef.value, {
      penColor: '#0f172a', 
      minWidth: 1.5,
      maxWidth: 3
    });

    padInstance.addEventListener("endStroke", () => {
      // BƯỚC 2: Thêm dấu ? để Typescript yên tâm padInstance không bị null
      if (padInstance && !padInstance.isEmpty()) {
        const dataUrl = padInstance?.toDataURL('image/png'); 
        emit('endStroke', dataUrl);
      }
    });
  }
});

onUnmounted(() => { if (padInstance) padInstance.off(); });

const clear = () => {
  if (padInstance) {
    padInstance.clear();
    isEmpty.value = true; 
    emit('endStroke', null);
  }
};

const getSignatureData = (): string | null => {
  if (!padInstance || padInstance.isEmpty()) return null;
  // Thêm dấu ?
  return padInstance?.toDataURL('image/png') || null; 
};

// Vẫn xài bình thường không cần import
defineExpose({ getSignatureData, clear });
</script>
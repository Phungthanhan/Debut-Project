<script setup lang="ts">
import { ref, computed } from "vue";

/**
 * PROPS
 */
const props = withDefaults(
  defineProps<{
    modelValue?: File | null;
    accept?: string;
    disabled?: boolean;
    multiple?: boolean;
    imageOnly?: boolean;
    maxSizeMB?: number;
    customClass?: string;
  }>(),
  {
    disabled: false,
    multiple: false,
    imageOnly: false,
    maxSizeMB: 5,
  }
);

/**
 * EMITS
 */
const emit = defineEmits<{
  (e: "update:modelValue", value: File | null): void;
  (e: "error", message: string): void;
}>();

/**
 * STATE
 */
const isDragging = ref(false);
const inputRef = ref<HTMLInputElement | null>(null);
const previewUrl = ref<string | null>(null);

/**
 * COMPUTED
 */
const acceptType = computed(() => {
  if (props.imageOnly) return "image/*";
  return props.accept;
});

const wrapperClass = computed(() => [
  "relative flex flex-col items-center justify-center gap-2 cursor-pointer border border-dashed rounded-[var(--radius-md)] p-[var(--spacing-6)] text-center transition",
  isDragging.value
    ? "border-[var(--color-primary)] bg-[var(--color-primary-bg)]"
    : "border-[var(--border-color)] bg-[var(--bg-surface)]",
  props.disabled ? "opacity-50 cursor-not-allowed" : "",
  props.customClass ?? "",
]);

/**
 * METHODS
 */
function openFilePicker() {
  if (!props.disabled && inputRef.value) {
    inputRef.value.click();
  }
}

function handleFiles(files: FileList | null | undefined) {
  if (!files || files.length === 0) return;

  const file = files.item(0);
  if (!file) return;

  // Validate size
  if (file.size > props.maxSizeMB * 1024 * 1024) {
    emit("error", `File vượt quá ${props.maxSizeMB}MB`);
    return;
  }

  // Validate image
  if (props.imageOnly && !file.type.startsWith("image/")) {
    emit("error", "Chỉ cho phép upload hình ảnh");
    return;
  }

  emit("update:modelValue", file);

  if (props.imageOnly) {
    previewUrl.value = URL.createObjectURL(file);
  }
}

function onInputChange(event: Event) {
  const target = event.target;
  if (!(target instanceof HTMLInputElement)) return;
  handleFiles(target.files);
}

function onDrop(event: DragEvent) {
  event.preventDefault();
  isDragging.value = false;
  handleFiles(event.dataTransfer?.files);
}
</script>

<template>
  <div
    :class="wrapperClass"
    @click="openFilePicker"
    @dragover.prevent="isDragging = true"
    @dragleave.prevent="isDragging = false"
    @drop="onDrop"
  >
    <!-- INPUT HIDDEN -->
    <input
      ref="inputRef"
      type="file"
      class="hidden"
      :accept="acceptType"
      :multiple="multiple"
      :disabled="disabled"
      @change="onInputChange"
    />

    <!-- IMAGE PREVIEW -->
    <template v-if="imageOnly && previewUrl">
      <img
        :src="previewUrl"
        alt="Preview"
        class="max-h-40 rounded-[var(--radius-md)] object-cover"
      />
      <span class="text-[var(--text-xs)] text-[var(--text-secondary)]">
        Nhấn để thay đổi ảnh
      </span>
    </template>

    <!-- DEFAULT CONTENT -->
    <template v-else>
      <div class="text-[var(--text-sm)] font-[var(--fw-medium)]">
        Kéo & thả file vào đây
      </div>
      <div class="text-[var(--text-xs)] text-[var(--text-secondary)]">
        hoặc nhấn để chọn file
      </div>
    </template>
  </div>
</template>

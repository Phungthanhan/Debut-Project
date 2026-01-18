<script setup lang="ts">
import { ref, computed, onMounted } from "vue";

/**
 * PROPS
 */
const props = withDefaults(
  defineProps<{
    modelValue?: string;
    placeholder?: string;
    disabled?: boolean;
    minHeight?: number;
    customClass?: string;
  }>(),
  {
    modelValue: "",
    disabled: false,
    minHeight: 200,
  }
);

/**
 * EMITS
 */
const emit = defineEmits<{
  (e: "update:modelValue", value: string): void;
}>();

/**
 * STATE
 */
const editorRef = ref<HTMLDivElement | null>(null);

/**
 * COMPUTED
 */
const wrapperClass = computed(() => [
  "border rounded-[var(--radius-md)] bg-[var(--bg-surface)] transition",
  props.disabled
    ? "opacity-50 cursor-not-allowed"
    : "focus-within:border-[var(--color-primary)]",
  props.customClass ?? "",
]);

const editorClass = computed(() => [
  "outline-none p-[var(--spacing-4)] text-[var(--text-sm)] leading-relaxed",
  "text-[var(--text-primary)]",
]);

/**
 * METHODS
 */
function exec(command: string, value?: string) {
  if (props.disabled) return;
  document.execCommand(command, false, value);
  syncValue();
}

function syncValue() {
  if (!editorRef.value) return;
  emit("update:modelValue", editorRef.value.innerHTML);
}

function onInput() {
  syncValue();
}

/**
 * INIT
 */
onMounted(() => {
  if (editorRef.value && props.modelValue) {
    editorRef.value.innerHTML = props.modelValue;
  }
});
</script>

<template>
  <div :class="wrapperClass">
    <!-- TOOLBAR -->
    <div
      class="flex flex-wrap gap-1 border-b p-[var(--spacing-2)] bg-[var(--bg-hover)]"
    >
      <button type="button" @click="exec('bold')" class="editor-btn">
        <b>B</b>
      </button>
      <button type="button" @click="exec('italic')" class="editor-btn">
        <i>I</i>
      </button>
      <button type="button" @click="exec('underline')" class="editor-btn">
        <u>U</u>
      </button>
      <button type="button" @click="exec('insertUnorderedList')" class="editor-btn">
        • List
      </button>
      <button type="button" @click="exec('insertOrderedList')" class="editor-btn">
        1. List
      </button>
      <button type="button" @click="exec('removeFormat')" class="editor-btn">
        Clear
      </button>
    </div>

    <!-- EDITOR -->
    <div
      ref="editorRef"
      contenteditable="true"
      :class="editorClass"
      :style="{ minHeight: minHeight + 'px' }"
      :data-placeholder="placeholder"
      @input="onInput"
    />
  </div>
</template>

<style scoped>
/* Toolbar button */
.editor-btn {
  padding: 4px 8px;
  border-radius: var(--radius-sm);
  font-size: var(--text-xs);
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  cursor: pointer;
}

.editor-btn:hover {
  background: var(--bg-hover);
}

/* Placeholder cho contenteditable */
[contenteditable]:empty:before {
  content: attr(data-placeholder);
  color: var(--text-disabled);
  pointer-events: none;
}
</style>

<template>
<div role="tablist" class="segmented">
<button v-for="(t,i) in tabs" :key="t.key" role="tab" :aria-selected="selected===i" @click="select(i)" class="seg-btn" :class="{'active': selected===i}">
<slot :name="t.key"></slot>
<span v-if="t.label">{{t.label}}</span>
</button>
</div>
</template>

<script setup>
import { ref } from 'vue'
const props = defineProps({ tabs:{type:Array, required:true}, modelValue:{type:Number, default:0}})
const emit = defineEmits(['update:modelValue'])
const selected = ref(props.modelValue)
function select(i){ selected.value=i; emit('update:modelValue', i) }
</script>


<style scoped>
.segmented{display:flex;border:1px solid var(--neutral-300);border-radius:var(--radius-md);overflow:hidden}
.seg-btn{flex:1;padding:8px 12px;background:white;border:0;font-size:var(--fs-base);cursor:pointer}
.seg-btn.active{background:var(--primary);color:white}
</style>
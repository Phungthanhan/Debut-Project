<script setup>
import { h, ref, computed, reactive, defineComponent } from 'vue';
import {
    Search, ChevronUp, ChevronDown,
    ChevronLeft, ChevronRight
} from 'lucide-vue-next';
import Button from './BaseButton.vue'; // Import Button cùng cấp
import { cn } from '@/shared/utils/cn'; // Hàm merge class (quan trọng)

// --- 1. ĐỊNH NGHĨA INTERNAL COMPONENTS (Thay thế cho file Table.vue) ---
// Định nghĩa nhanh các thành phần con của bảng ngay tại đây
const TableContainer = defineComponent({
    setup(_, { slots }) {
        return () => h('div', { class: 'relative w-full overflow-x-auto' }, slots.default?.());
    }
});

const Table = defineComponent({
    props: ['class'],
    setup(props, { slots }) {
        return () => h('table', { class: cn('w-full caption-bottom text-[var(--text-sm)]', props.class) }, slots.default?.());
    }
});

const TableHeader = defineComponent({
    props: ['class'],
    setup(props, { slots }) {
        return () => h('thead', { class: cn('[&_tr]:border-b-[var(--border-color)]', props.class) }, slots.default?.());
    }
});

const TableBody = defineComponent({
    props: ['class'],
    setup(props, { slots }) {
        return () => h('tbody', { class: cn('[&_tr:last-child]:border-0', props.class) }, slots.default?.());
    }
});

const TableRow = defineComponent({
    props: ['class'],
    setup(props, { slots }) {
        return () => h('tr', {
            class: cn(
                'border-b border-b-[var(--border-color)] transition-colors hover:bg-[var(--bg-hover)] data-[state=selected]:bg-[var(--bg-hover)]',
                props.class
            )
        }, slots.default?.());
    }
});

const TableHead = defineComponent({
    props: ['class'],
    setup(props, { slots }) {
        return () => h('th', {
            class: cn(
                'h-10 px-4 text-left align-middle font-[var(--fw-medium)] text-[var(--text-secondary)] [&:has([role=checkbox])]:pr-0',
                props.class
            )
        }, slots.default?.());
    }
});

const TableCell = defineComponent({
    props: ['class'],
    setup(props, { slots }) {
        return () => h('td', {
            class: cn(
                'p-4 align-middle [&:has([role=checkbox])]:pr-0 text-[var(--text-primary)]',
                props.class
            )
        }, slots.default?.());
    }
});

// --- 2. LOGIC COMPONENT CHÍNH ---
const props = defineProps({
    data: { type: Array, required: true },
    columns: { type: Array, required: true }, // [{ key, label, sortable, filterable, render }]
    pageSize: { type: Number, default: 10 },
    class: { type: String, default: '' }
});

const currentPage = ref(1);
const sortKey = ref(null);
const sortOrder = ref('asc');
const filters = reactive({});

// Lấy danh sách cột có thể lọc
const filterableColumns = computed(() => props.columns.filter(col => col.filterable));

// Logic Lọc & Sắp xếp
const filteredAndSortedData = computed(() => {
    // Filter
    let result = props.data.filter(row => {
        return Object.entries(filters).every(([key, value]) => {
            if (!value) return true;
            const cellValue = String(row[key] || '').toLowerCase();
            return cellValue.includes(value.toLowerCase());
        });
    });

    // Sort
    if (sortKey.value) {
        result = [...result].sort((a, b) => {
            const aValue = a[sortKey.value];
            const bValue = b[sortKey.value];
            if (aValue === bValue) return 0;
            const modifier = sortOrder.value === 'asc' ? 1 : -1;
            return aValue < bValue ? -1 * modifier : 1 * modifier;
        });
    }
    return result;
});

// Phân trang
const paginatedData = computed(() => {
    const start = (currentPage.value - 1) * props.pageSize;
    return filteredAndSortedData.value.slice(start, start + props.pageSize);
});

const totalPages = computed(() => Math.ceil(filteredAndSortedData.value.length / props.pageSize));

// Tính toán số trang hiển thị (Logic rút gọn thông minh)
const visiblePageNumbers = computed(() => {
    const total = totalPages.value;
    const current = currentPage.value;

    if (total <= 5) return Array.from({ length: total }, (_, i) => i + 1);

    if (current <= 3) return [1, 2, 3, 4, 5];
    if (current >= total - 2) return [total - 4, total - 3, total - 2, total - 1, total];

    return [current - 2, current - 1, current, current + 1, current + 2];
});

const handleSort = (key) => {
    if (sortKey.value === key) {
        sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc';
    } else {
        sortKey.value = key;
        sortOrder.value = 'asc';
    }
};
</script>

<template>
    <div :class="['space-y-4', props.class]">
        <div v-if="filterableColumns.length > 0" class="flex gap-2 flex-wrap">
            <template v-for="col in filterableColumns" :key="col.key">
                <div class="relative">
                    <Search class="absolute left-2.5 top-2.5 h-4 w-4 text-[var(--text-disabled)]" />
                    <input type="text" :placeholder="`Tìm ${col.label}...`" v-model="filters[col.key]"
                        @input="currentPage = 1"
                        class="h-9 w-48 rounded-[var(--radius-md)] border border-[var(--border-color)] bg-[var(--bg-surface)] pl-9 pr-3 text-[var(--text-sm)] text-[var(--text-primary)] placeholder:text-[var(--text-disabled)] focus:outline-none focus:ring-1 focus:ring-[var(--color-primary)] transition-all" />
                </div>
            </template>
        </div>

        <div
            class="rounded-[var(--radius-md)] border border-[var(--border-color)] overflow-hidden bg-[var(--bg-surface)]">
            <TableContainer>
                <Table>
                    <TableHeader>
                        <TableRow class="bg-[var(--bg-hover)] hover:bg-[var(--bg-hover)]">
                            <TableHead v-for="col in columns" :key="col.key"
                                :class="[
                                    col.sortable ? 'cursor-pointer hover:text-[var(--text-primary)] transition-colors' : '', 
                                    col.thClass || col.class
                                ]"
                                :style="{ width: col.width, minWidth: col.minWidth }"
                                @click="col.sortable && handleSort(col.key)"
                            >
                                <div class="flex items-center gap-2">
                                    {{ col.label }}
                                    <div v-if="col.sortable" class="flex flex-col">
                                        <ChevronUp
                                            :class="['w-3 h-3', sortKey === col.key && sortOrder === 'asc' ? 'text-[var(--color-primary)]' : 'text-[var(--text-disabled)]']" />
                                        <ChevronDown
                                            :class="['w-3 h-3 -mt-1', sortKey === col.key && sortOrder === 'desc' ? 'text-[var(--color-primary)]' : 'text-[var(--text-disabled)]']" />
                                    </div>
                                </div>
                            </TableHead>
                        </TableRow>
                    </TableHeader>

                    <TableBody>
                        <template v-if="paginatedData.length > 0">
                            <TableRow v-for="(row, idx) in paginatedData" :key="idx">
                                <TableCell v-for="col in columns" :key="col.key" :class="col.tdClass || col.class">
                                    <component v-if="col.render" :is="col.render(row[col.key], row)" />
                                    <template v-else>{{ row[col.key] }}</template>
                                </TableCell>
                            </TableRow>
                        </template>
                        <TableRow v-else>
                            <TableCell :colSpan="columns.length" class="h-24 text-center text-[var(--text-secondary)]">
                                Không có dữ liệu
                            </TableCell>
                        </TableRow>
                    </TableBody>
                </Table>
            </TableContainer>
        </div>

        <div v-if="totalPages > 1" class="flex items-center justify-between py-2">
            <div class="text-[var(--text-sm)] text-[var(--text-secondary)]">
                Hiển thị <strong>{{ (currentPage - 1) * pageSize + 1 }}-{{ Math.min(currentPage * pageSize,
                    filteredAndSortedData.length) }}</strong>
                trong <strong>{{ filteredAndSortedData.length }}</strong> kết quả
            </div>

            <div class="flex items-center gap-1">
                <Button variant="outline" size="sm" class="h-8 w-8 p-0"
                    @click="currentPage = Math.max(1, currentPage - 1)" :disabled="currentPage === 1">
                    <ChevronLeft class="w-4 h-4" />
                </Button>

                <div class="flex gap-1 mx-2">
                    <Button v-for="pageNum in visiblePageNumbers" :key="pageNum" size="sm"
                        @click="currentPage = pageNum" :variant="currentPage === pageNum ? 'default' : 'ghost'"
                        :class="['h-8 w-8 p-0 font-normal', currentPage === pageNum ? '' : 'text-[var(--text-secondary)]']">
                        {{ pageNum }}
                    </Button>
                </div>

                <Button variant="outline" size="sm" class="h-8 w-8 p-0"
                    @click="currentPage = Math.min(totalPages, currentPage + 1)" :disabled="currentPage === totalPages">
                    <ChevronRight class="w-4 h-4" />
                </Button>
            </div>
        </div>
    </div>
</template>
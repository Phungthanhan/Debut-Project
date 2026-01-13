<template>
    <div :class="['space-y-4', props.class]">
        <div class="flex gap-2 flex-wrap">
            <template v-for="col in filterableColumns" :key="col.key">
                <div class="relative">
                    <Search class="absolute left-2 top-2.5 h-4 w-4 text-slate-400" />
                    <Input :placeholder="`Tìm ${col.label}...`" v-model="filters[col.key]" @input="currentPage = 1"
                        class="pl-8 w-48" />
                </div>
            </template>
        </div>

        <div class="rounded-lg border border-slate-200 overflow-hidden">
            <Table>
                <TableHeader>
                    <TableRow class="bg-slate-50">
                        <TableHead v-for="col in columns" :key="col.key"
                            :class="[col.sortable ? 'cursor-pointer hover:bg-slate-100' : '']"
                            @click="col.sortable && handleSort(col.key)">
                            <div class="flex items-center gap-2">
                                {{ col.label }}
                                <div v-if="col.sortable" class="flex flex-col">
                                    <ChevronUp :class="[
                                        'w-3 h-3',
                                        sortKey === col.key && sortOrder === 'asc' ? 'text-blue-600' : 'text-slate-400'
                                    ]" />
                                    <ChevronDown :class="[
                                        'w-3 h-3 -mt-1',
                                        sortKey === col.key && sortOrder === 'desc' ? 'text-blue-600' : 'text-slate-400'
                                    ]" />
                                </div>
                            </div>
                        </TableHead>
                    </TableRow>
                </TableHeader>

                <TableBody>
                    <template v-if="paginatedData.length > 0">
                        <TableRow v-for="(row, idx) in paginatedData" :key="idx" class="hover:bg-slate-50">
                            <TableCell v-for="col in columns" :key="col.key">
                                <component v-if="col.render" :is="col.render(row[col.key], row)" />
                                <template v-else>{{ row[col.key] }}</template>
                            </TableCell>
                        </TableRow>
                    </template>
                    <TableRow v-else>
                        <TableCell :colSpan="columns.length" class="text-center text-slate-500 py-8">
                            Không có dữ liệu
                        </TableCell>
                    </TableRow>
                </TableBody>
            </Table>
        </div>

        <div v-if="totalPages > 1" class="flex items-center justify-between">
            <div class="text-sm text-slate-600">
                Hiển thị {{ Math.min((currentPage - 1) * pageSize + 1, filteredAndSortedData.length) }} -
                {{ Math.min(currentPage * pageSize, filteredAndSortedData.length) }}
                trong tổng số {{ filteredAndSortedData.length }}
            </div>

            <div class="flex items-center gap-2">
                <Button variant="outline" size="sm" @click="currentPage = Math.max(1, currentPage - 1)"
                    :disabled="currentPage === 1">
                    <ChevronLeft class="w-4 h-4" />
                </Button>

                <div class="flex gap-1">
                    <Button v-for="pageNum in visiblePageNumbers" :key="pageNum"
                        :variant="currentPage === pageNum ? 'default' : 'outline'" size="sm"
                        @click="currentPage = pageNum"
                        :class="[currentPage === pageNum ? 'bg-blue-600 hover:bg-blue-700' : '']">
                        {{ pageNum }}
                    </Button>
                </div>

                <Button variant="outline" size="sm" @click="currentPage = Math.min(totalPages, currentPage + 1)"
                    :disabled="currentPage === totalPages">
                    <ChevronRight class="w-4 h-4" />
                </Button>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, reactive } from 'vue';
import {
    Search, ChevronUp, ChevronDown,
    ChevronLeft, ChevronRight
} from 'lucide-vue-next';

// Import UI components (Đường dẫn tùy chỉnh theo project của bạn)
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '../table/Table.vue';

const props = defineProps({
    data: { type: Array, required: true },
    columns: { type: Array, required: true },
    pageSize: { type: Number, default: 10 },
    class: { type: String, default: '' }
});

// State
const currentPage = ref(1);
const sortKey = ref(null);
const sortOrder = ref('asc');
const filters = reactive({});

// Computed: Lấy danh sách cột có thể lọc
const filterableColumns = computed(() =>
    props.columns.filter(col => col.filterable)
);

// Logic Lọc và Sắp xếp (Thay thế cho useMemo)
const filteredAndSortedData = computed(() => {
    // 1. Filter
    let result = props.data.filter(row => {
        return Object.entries(filters).every(([key, value]) => {
            if (!value) return true;
            const cellValue = String(row[key]).toLowerCase();
            return cellValue.includes(value.toLowerCase());
        });
    });

    // 2. Sort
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

const totalPages = computed(() =>
    Math.ceil(filteredAndSortedData.value.length / props.pageSize)
);

// Xử lý logic số trang hiển thị
const visiblePageNumbers = computed(() => {
    const pages = [];
    const total = totalPages.value;
    const current = currentPage.value;
    const maxVisible = 5;

    let startPage;
    if (total <= maxVisible) {
        startPage = 1;
    } else if (current <= 3) {
        startPage = 1;
    } else if (current >= total - 2) {
        startPage = total - 4;
    } else {
        startPage = current - 2;
    }

    for (let i = 0; i < Math.min(total, maxVisible); i++) {
        pages.push(startPage + i);
    }
    return pages;
});

// Actions
const handleSort = (key) => {
    if (sortKey.value === key) {
        sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc';
    } else {
        sortKey.value = key;
        sortOrder.value = 'asc';
    }
};
</script>
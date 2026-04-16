<template>
  <div class="page-container bg-slate-50 min-h-screen p-8">
    <div class="page-header flex justify-between items-center mb-6">
      <div>
        <h1 class="text-2xl font-bold text-slate-800">Nhật ký Hệ thống</h1>
        <p class="text-slate-500 text-sm">
          Theo dõi chi tiết các thay đổi dữ liệu từ quản trị viên
        </p>
      </div>
      <BaseButton
        @click="refreshData"
        variant="outline"
        size="sm"
        :loading="store.isLoading"
      >
        <RefreshCw class="w-4 h-4 mr-2" /> Làm mới
      </BaseButton>
    </div>

    <BaseCard class="mb-6 border-none shadow-sm p-6">
      <div class="grid grid-cols-1 md:grid-cols-12 gap-6 items-end">
        <div class="md:col-span-5">
          <label
            class="text-[11px] font-bold text-slate-400 uppercase mb-2 block ml-1"
          >
            Tìm kiếm
          </label>
          <BaseInput
            v-model="filters.keyword"
            placeholder="Tìm kiếm theo email..."
            @input="onInputSearch"
            clearable
          >
            <template #prefix
              ><Search class="w-4 h-4 text-slate-400"
            /></template>
          </BaseInput>
        </div>

        <div class="md:col-span-4">
          <label
            class="text-[11px] font-bold text-slate-400 uppercase mb-2 block ml-1"
          >
            Khoảng thời gian (Tối đa 100 ngày)
          </label>
          <el-date-picker
            v-model="filters.dateRange"
            type="daterange"
            range-separator="→"
            start-placeholder="Từ ngày"
            end-placeholder="Đến ngày"
            style="width: 100%"
            value-format="YYYY-MM-DD"
            :clearable="true"
            @change="onFilterChange"
          />
        </div>

        <div class="md:col-span-3">
          <label
            class="text-[11px] font-bold text-slate-400 uppercase mb-2 block ml-1"
          >
            Lọc hành động
          </label>
          <BaseSelect v-model="filters.actionType" @change="onFilterChange">
            <option value="">Tất cả hành động</option>
            <option
              v-for="act in dynamicActionOptions"
              :key="act.value"
              :value="act.value"
            >
              {{ act.label }}
            </option>
          </BaseSelect>
        </div>
      </div>
    </BaseCard>

    <BaseCard class="p-0 border-none shadow-sm overflow-hidden bg-white">
      <div v-if="filteredAuditLogs && filteredAuditLogs.length > 0">
        <div class="w-full overflow-x-auto">
          <div class="min-w-[1200px]">
            <BaseTable
              :data="paginatedAuditLogs"
              :columns="auditColumns"
              :loading="store.isLoading"
              :page-size="1000"
            />
          </div>
        </div>

        <div class="p-4 flex justify-between items-center border-t bg-white">
          <span class="text-xs text-slate-400 ml-4 font-medium">
            Hiển thị trang {{ currentPage }} /
            {{ Math.ceil(filteredAuditLogs.length / pageSize) }} (Tổng:
            {{ filteredAuditLogs.length }} bản ghi)
          </span>
          <el-pagination
            background
            layout="prev, pager, next"
            :total="filteredAuditLogs.length"
            :page-size="pageSize"
            :current-page="currentPage"
            @current-change="handlePageChange"
          />
        </div>
      </div>

      <div
        v-else-if="!store.isLoading"
        class="py-12 flex flex-col justify-center items-center"
      >
        <span class="text-sm text-slate-400"
          >Không tìm thấy dữ liệu nhật ký phù hợp.</span
        >
      </div>
    </BaseCard>

    <el-dialog
      v-model="showModal"
      title="Chi tiết Thay đổi"
      width="650px"
      append-to-body
    >
      <div
        class="bg-[#0f172a] rounded-xl p-6 max-h-[500px] overflow-auto border border-slate-700 shadow-2xl"
      >
        <pre class="text-[#38bdf8] font-mono text-[13px] leading-relaxed">{{
          selectedLogDetails
        }}</pre>
      </div>
      <template #footer>
        <div class="flex justify-end p-2">
          <BaseButton variant="primary" @click="showModal = false">
            Đóng cửa sổ
          </BaseButton>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, h, computed, watch } from "vue";
import { useAuditLogStore } from "@/modules/system_governance/stores/audit-log.store";
import { Search, RefreshCw, Eye, Clock, FileText } from "lucide-vue-next";
import { debounce } from "lodash-es";
import { ElMessage } from "element-plus";

// Base Components
import BaseCard from "@/shared/components/base/BaseCard.vue";
import BaseTable from "@/shared/components/base/BaseTable.vue";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseBadge from "@/shared/components/base/BaseBadge.vue";
import BaseAvatar from "@/shared/components/base/BaseAvatar.vue";
import BaseInput from "@/shared/components/base/BaseInput.vue";
import BaseSelect from "@/shared/components/base/BaseSelect.vue";

const store = useAuditLogStore();
const showModal = ref(false);
const selectedLogDetails = ref("");

const currentPage = ref(1);
const pageSize = ref(50); // Cắt 50 dòng / trang trên trình duyệt

const filters = reactive({
  keyword: "",
  dateRange: null as any,
  actionType: "",
});

const auditDataList = computed(() => {
  const data = store.auditLogs as any;
  return data?.content || data || [];
});

const filteredAuditLogs = computed(() => {
  let list = auditDataList.value;

  if (filters.actionType) {
    list = list.filter((log: any) => log.action === filters.actionType);
  }

  if (filters.keyword.trim()) {
    const kw = filters.keyword.trim().toLowerCase();
    list = list.filter(
      (log: any) =>
        (log.actorEmail && log.actorEmail.toLowerCase().includes(kw)) ||
        (log.targetEntity && log.targetEntity.toLowerCase().includes(kw)) ||
        (log.action && log.action.toLowerCase().includes(kw)),
    );
  }

  return list;
});

const paginatedAuditLogs = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredAuditLogs.value.slice(start, end);
});

const knownActions = ref<Set<string>>(
  new Set(["CREATE", "UPDATE", "DELETE", "UPDATE_RULE", "TOGGLE_FEATURE"]),
);

watch(
  auditDataList,
  (newList) => {
    if (newList && newList.length > 0) {
      newList.forEach((item: any) => {
        if (item.action) knownActions.value.add(item.action);
      });
    }
  },
  { immediate: true },
);

const dynamicActionOptions = computed(() => {
  return Array.from(knownActions.value).map((action: string) => ({
    label: action.length > 45 ? action.substring(0, 45) + "..." : action,
    value: action,
  }));
});

const safeParse = (data: any) => {
  if (typeof data !== "string") return data || "TRỐNG";
  try {
    return JSON.parse(data);
  } catch (e) {
    return data;
  }
};

const viewDetail = (row: any) => {
  const before = safeParse(row.beforeData);
  const after = safeParse(row.afterData);
  selectedLogDetails.value = JSON.stringify(
    { CŨ: before, MỚI: after },
    null,
    2,
  );
  showModal.value = true;
};

const formatDate = (isoStr: string) => {
  if (!isoStr) return { date: "--", time: "--" };
  const d = new Date(isoStr);
  return {
    date: d.toLocaleDateString("vi-VN"),
    time: d.toLocaleTimeString("vi-VN", { hour: "2-digit", minute: "2-digit" }),
  };
};

const auditColumns = [
  {
    key: "stt",
    label: "STT",
    render: (_: any, row: any) => {
      const indexInArray = filteredAuditLogs.value.findIndex(
        (item: any) => item.id === row.id,
      );
      const validIndex = indexInArray !== -1 ? indexInArray : 0;

      return h(
        "span",
        { class: "px-4 py-4 text-slate-400 text-[12px] font-mono" },
        validIndex + 1,
      );
    },
  },
  {
    key: "createdAt",
    label: "Thời gian",
    render: (val: string) =>
      h("div", { class: "px-4 py-4 flex items-center gap-2" }, [
        h(Clock, { class: "w-3.5 h-3.5 text-slate-400 shrink-0" }),
        h("div", null, [
          h(
            "p",
            { class: "text-[13px] font-bold text-slate-700 whitespace-nowrap" },
            formatDate(val).date,
          ),
          h("p", { class: "text-[11px] text-slate-400" }, formatDate(val).time),
        ]),
      ]),
  },
  {
    key: "actorEmail",
    label: "Người thực hiện",
    render: (val: string, row: any) =>
      h("div", { class: "px-4 py-4 flex items-center gap-3" }, [
        h(BaseAvatar, { name: val, size: "sm", class: "shrink-0 shadow-sm" }),
        h("div", { class: "min-w-0" }, [
          h(
            "p",
            { class: "text-sm font-semibold text-slate-700 truncate" },
            val,
          ),
          h(
            "p",
            {
              class:
                "text-[10px] text-slate-400 uppercase font-medium truncate",
            },
            row.actorRole || "SYSTEM",
          ),
        ]),
      ]),
  },
  {
    key: "action",
    label: "Hành động / Nội dung",
    render: (val: string) => {
      const isLong = val && val.includes(" ");
      return h("div", { class: "px-4 py-4" }, [
        isLong
          ? h("div", { class: "flex items-start gap-2" }, [
              h(FileText, { class: "w-4 h-4 mt-0.5 text-blue-500 shrink-0" }),
              h(
                "span",
                { class: "text-sm text-slate-600 leading-snug break-words" },
                val,
              ),
            ])
          : h(
              BaseBadge,
              {
                variant: val?.includes("CREATE")
                  ? "success"
                  : val?.includes("DELETE")
                    ? "destructive"
                    : val?.includes("UPDATE")
                      ? "warning"
                      : "primary",
                class: "font-bold px-3 py-1 rounded-md text-[10px]",
              },
              () => val,
            ),
      ]);
    },
  },
  {
    key: "targetEntity",
    label: "Đối tượng",
    render: (val: string) =>
      h("div", { class: "px-4 py-4" }, [
        h(
          "span",
          {
            class:
              "px-2.5 py-1.5 bg-slate-100 border border-slate-200 rounded text-slate-600 font-mono text-[11px] inline-block max-w-[150px] truncate text-center",
            title: val,
          },
          val || "N/A",
        ),
      ]),
  },
  {
    key: "details",
    label: "Chi tiết",
    render: (_: any, row: any) =>
      h("div", { class: "px-4 py-4 flex justify-start" }, [
        h(
          BaseButton,
          {
            variant: "ghost",
            size: "sm",
            class:
              "text-slate-400 hover:text-primary-600 transition-all rounded-full p-2",
            onClick: () => viewDetail(row),
          },
          () => h(Eye, { class: "w-5 h-5" }),
        ),
      ]),
  },
];

onMounted(() => {
  handleSearch();
});

const onInputSearch = debounce(() => {
  currentPage.value = 1;
}, 300);

onUnmounted(() => {
  onInputSearch.cancel();
});

const onFilterChange = () => {
  currentPage.value = 1;
  handleSearch();
};

const handlePageChange = (page: number) => {
  currentPage.value = page;
};

const handleSearch = () => {
  const params: any = {
    page: 1,
    limit: 500, // Đặt Limit đúng 500 dòng/request theo yêu cầu để tránh nặng server
  };

  if (filters.dateRange && filters.dateRange.length === 2) {
    const fromStr = filters.dateRange[0];
    const toStr = filters.dateRange[1];

    // FIX: TÍNH TOÁN RÀNG BUỘC 100 NGÀY TỐI ĐA
    const fromDateObj = new Date(fromStr);
    const toDateObj = new Date(toStr);
    const diffTime = Math.abs(toDateObj.getTime() - fromDateObj.getTime());
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));

    if (diffDays > 100) {
      ElMessage.warning(
        "Khoảng cách lọc thời gian không được vượt quá 100 ngày!",
      );
      return; // Dừng lại, không gọi API làm nặng Server
    }

    // FIX: BỎ TIME T00:00:00 ĐỂ KHÔNG BỊ LỖI 400 LocalDate
    params.fromDate = fromStr;
    params.toDate = toStr;
    params.from_date = fromStr;
    params.to_date = toStr;
  }

  store.fetchAuditLogs(params);
};

const refreshData = () => {
  filters.keyword = "";
  filters.dateRange = null;
  filters.actionType = "";
  currentPage.value = 1;
  handleSearch();
};
</script>

<style scoped>
:deep(.base-table) {
  width: 100%;
  table-layout: auto;
}
:deep(.base-table th) {
  padding: 16px !important;
  background-color: #f8fafc !important;
  color: #64748b !important;
  font-size: 11px !important;
  font-weight: 800 !important;
  text-transform: uppercase;
  border-bottom: 2px solid #f1f5f9;
  text-align: left !important;
}
:deep(.base-table td) {
  padding: 0 !important;
}
</style>

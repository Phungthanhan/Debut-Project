<script>
import { h } from 'vue'

// Hàm trợ giúp để xử lý class (thay thế cho cn trong React)
const renderComponent = (tag, dataSlot, defaultClass, props, slots) => {
  return h(
    tag,
    {
      ...props,
      'data-slot': dataSlot,
      class: [defaultClass, props.class]
    },
    slots.default ? slots.default() : null
  )
}

// 1. Table Container & Table
export const Table = {
  props: ['class'],
  setup(props, { slots }) {
    return () => h(
      'div',
      { 'data-slot': 'table-container', class: 'relative w-full overflow-x-auto' },
      h('table', { 
        'data-slot': 'table', 
        class: ['w-full caption-bottom text-sm', props.class] 
      }, slots.default ? slots.default() : null)
    )
  }
}

// 2. TableHeader
export const TableHeader = {
  props: ['class'],
  setup: (props, { slots }) => () => renderComponent('thead', 'table-header', '[&_tr]:border-b', props, slots)
}

// 3. TableBody
export const TableBody = {
  props: ['class'],
  setup: (props, { slots }) => () => renderComponent('tbody', 'table-body', '[&_tr:last-child]:border-0', props, slots)
}

// 4. TableFooter
export const TableFooter = {
  props: ['class'],
  setup: (props, { slots }) => () => renderComponent('tfoot', 'table-footer', 'bg-muted/50 border-t font-medium [&>tr]:last:border-b-0', props, slots)
}

// 5. TableRow
export const TableRow = {
  props: ['class'],
  setup: (props, { slots }) => () => renderComponent('tr', 'table-row', 'hover:bg-muted/50 data-[state=selected]:bg-muted border-b transition-colors', props, slots)
}

// 6. TableHead
export const TableHead = {
  props: ['class'],
  setup: (props, { slots }) => () => renderComponent('th', 'table-head', 'text-foreground h-10 px-2 text-left align-middle font-medium whitespace-nowrap [&:has([role=checkbox])]:pr-0 [&>[role=checkbox]]:translate-y-[2px]', props, slots)
}

// 7. TableCell
export const TableCell = {
  props: ['class'],
  setup: (props, { slots }) => () => renderComponent('td', 'table-cell', 'p-2 align-middle whitespace-nowrap [&:has([role=checkbox])]:pr-0 [&>[role=checkbox]]:translate-y-[2px]', props, slots)
}

// 8. TableCaption
export const TableCaption = {
  props: ['class'],
  setup: (props, { slots }) => () => renderComponent('caption', 'table-caption', 'text-muted-foreground mt-4 text-sm', props, slots)
}

// Export mặc định component chính
export default Table
</script>
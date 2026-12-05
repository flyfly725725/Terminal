<template>
    <div class="publish-calendar-scroll">
        <HeatCalendar :weeks="calendarWeeks" :end-date="calendarEndDate" :values="calendarValues"
                      :max-count="maxDailyCount" unit="篇" color="var(--beui-accent)" :labels="calendarLabels">
            <HeatCalendarGrid>
                <HeatCalendarTooltip />
            </HeatCalendarGrid>
            <HeatCalendarLegend />
        </HeatCalendar>
    </div>
</template>

<script setup>
import { computed } from 'vue'
import { addDays, differenceInCalendarWeeks, format, startOfWeek, subMonths, subWeeks } from 'date-fns'
import { HeatCalendar, HeatCalendarGrid, HeatCalendarLegend, HeatCalendarTooltip } from 'beui-vue'

const props = defineProps({
    value: {
        type: Object,
        default: () => ({})
    },
    months: {
        type: Number,
        default: 6
    }
})

const calendarLabels = {
    unit: '篇',
    cell: '{date} · 发布 {count} {unit}',
    cellUndated: '发布 {count} {unit}',
    range: '{start} – {end} · 共 {total} {unit}',
    days: '{count} 天',
    less: '少',
    more: '多',
    level: '第 {level} 级'
}

const today = new Date()
const calendarEndDate = new Date(Date.UTC(today.getFullYear(), today.getMonth(), today.getDate()))

const calendarGridMeta = computed(() => {
    const start = subMonths(today, Math.max(1, props.months))
    const weekOptions = { weekStartsOn: 1 }
    const weeks = differenceInCalendarWeeks(today, start, weekOptions) + 1
    const firstMonday = subWeeks(startOfWeek(today, weekOptions), weeks - 1)
    const keys = Array.from({ length: weeks }, (_, week) => Array.from({ length: 7 }, (_, day) =>
        format(addDays(firstMonday, week * 7 + day), 'yyyy-MM-dd')))
    return { weeks, keys }
})

const calendarWeeks = computed(() => calendarGridMeta.value.weeks)

const maxDailyCount = computed(() => {
    const counts = Object.values(props.value || {}).map(Number).filter(value => value > 0)
    return Math.max(1, ...counts)
})

const calendarValues = computed(() => {
    const counts = props.value || {}
    const max = maxDailyCount.value
    return calendarGridMeta.value.keys.map(week => week.map(key => {
        const count = Number(counts[key] || 0)
        return count > 0 ? Math.min(1, count / max) : 0
    }))
})
</script>

<style scoped>
.publish-calendar-scroll {
    width: 100%;
    max-width: 100%;
    overflow-x: auto;
    padding-top: 4px;
}
</style>

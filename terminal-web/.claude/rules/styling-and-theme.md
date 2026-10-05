# 样式与主题

## 样式体系

项目使用 **三重样式体系**：

1. **Tailwind CSS** — 工具类优先，用于布局、间距、颜色、响应式
2. **Element Plus** — UI 组件自带样式
3. **自定义 CSS** — `main.css`、`base.css`、`<style scoped>`

### 样式入口

```
main.js
  ├── import '@/assets/main.css'        # Tailwind 指令 + 全局样式
  ├── import 'animate.css'              # CSS 动画库
  ├── import 'nprogress/nprogress.css'   # 进度条样式
  ├── import 'element-plus/theme-chalk/dark/css-vars.css'  # Element Plus 暗色主题
  └── import 'viewerjs/dist/viewer.css'  # 图片查看器样式
```

### main.css

```css
@tailwind base;
@tailwind components;
@tailwind utilities;

body {
  font-family: -apple-system-font, BlinkMacSystemFont, "Helvetica Neue",
               "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei UI",
               "Microsoft YaHei", Arial, sans-serif;
  color: #4c4e4d;
  font-size: 16px;
  background: #f4f4f4;
  line-height: 1.6;
}
```

### base.css

定义了 CSS 自定义属性（变量），支持亮色/暗色模式：

- 背景色: `--color-background`, `--color-background-soft`, `--color-background-mute`
- 边框色: `--color-border`, `--color-border-hover`
- 文字色: `--color-heading`, `--color-text`
- 暗色模式通过 `@media (prefers-color-scheme: dark)` 自动切换

## 暗色模式

### 实现方式

使用 `@vueuse/core` 的 `useDark` + `useToggle`：

```javascript
import { useDark, useToggle } from '@vueuse/core'

const isDark = useDark({
  onChanged(dark) {
    if (dark) {
      document.documentElement.classList.add('dark')
    } else {
      document.documentElement.classList.remove('dark')
    }
  },
})
const toggleDark = useToggle(isDark)
```

在 Vue 点击事件中调用 `useToggle` 返回的方法时，使用 `@click="toggleDark()"`，避免将点击事件作为目标值传入。

### Tailwind 暗色模式

使用 `class` 策略（`dark:` 前缀）：

```html
<div class="bg-white dark:bg-gray-800 text-gray-900 dark:text-white">
```

### Element Plus 暗色模式

通过引入 `element-plus/theme-chalk/dark/css-vars.css` 实现暗色主题变量的自动切换。

## Tailwind 自定义配置

### 灰色调色板覆盖

```javascript
colors: {
  gray: {
    900: '#141414',  // 原来 #111827
    800: '#1e1e1e',  // 原来 #1f2937
    700: '#282828',  // 原来 #374151
    600: '#4b5563',  // 保持原样
    // 500-50 保持默认
  }
}
```

### Flowbite 插件

```javascript
plugins: [
  require('flowbite/plugin')
]
```

### 内容扫描路径

```javascript
content: [
  "./index.html",
  "./src/**/*.{vue,js,ts,jsx,tsx}",
  "./node_modules/flowbite/**/*.js",
]
```

## 常用 Tailwind 类组合模式

### 卡片

```html
<div class="bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700 p-5">
```

### 按钮

```html
<button class="text-white bg-red-600 hover:bg-red-800 focus:ring-4 focus:outline-none focus:ring-red-300 font-medium rounded-lg text-sm px-5 py-2.5">
```

### 页面容器

```html
<main class="container max-w-screen-xl mx-auto p-4">
```

### 网格布局

```html
<div class="grid grid-cols-4 gap-7">
  <div class="col-span-4 md:col-span-1">...</div>
  <div class="col-span-4 md:col-span-2">...</div>
</div>
```

## scoped 样式

组件特有样式使用 `<style scoped>`：

```vue
<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
}
</style>
```

## 响应式设计

- 使用 Tailwind 响应式前缀：`md:`, `lg:`, `xl:`
- 常见断点模式：`col-span-4 md:col-span-1`（移动端全宽，md 以上占 1 列）
- 前台导航栏在 `lg`（1024px）起显示完整链接；更窄的视口使用可滚动的触控菜单。
- `main.css` 中写在 `@tailwind utilities` 后面的 `display` 规则可能覆盖 `hidden` 等工具类；切换显隐时检查实际计算样式。
- 固定底部操作栏与展开菜单需考虑动态视口高度、安全区及层级，并在窄屏验证没有横向溢出和触控遮挡。
- 后台二级菜单沿用 Element Plus 的高度动画和溢出处理；调整动画时同步箭头时长，并稳定菜单滚动区域的宽度，避免展开时跳动。
- 管理后台采用简洁的专业工作台风格：页面使用克制的中性色和紧凑间距，导航、工具按钮、筛选区、表格及暗色模式统一由后台布局样式约束；仪表盘指标在中等宽度保持两列，避免内容挤压。

## App.vue 全局样式

```css
/* 进度条颜色 */
#nprogress .bar {
  background: #409eff!important;
}

/* 暗色模式 body 背景 */
.dark body {
  --tw-bg-opacity: 1;
  background-color: rgb(20 20 20 / var(--tw-bg-opacity));
}
```

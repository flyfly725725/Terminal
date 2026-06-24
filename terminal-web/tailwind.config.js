/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
    "./node_modules/flowbite/**/*.js",
  ],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        accent: '#10b981',
        gray: {
          // 覆盖默认的灰色调色板，将深色部分改为基于 #141414
          900: '#141414', // 原来的是 #111827
          800: '#1e1e1e', // 原来的是 #1f2937
          700: '#282828', // 原来的是 #374151
          600: '#4b5563', // 保持不变
          500: '#6b7280', // 保持不变
          400: '#9ca3af', // 保持不变
          300: '#d1d5db', // 保持不变
          200: '#e5e7eb', // 保持不变
          100: '#f3f4f6', // 保持不变
          50: '#f9fafb',  // 保持不变
        }
      }
    },
  },
  plugins: [
    require('flowbite/plugin')
  ]
}


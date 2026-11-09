/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{vue,js,ts,jsx,tsx}'],
  // 主题色与 assets/styles/index.css 中覆盖的 Element Plus 变量保持一致
  theme: {
    extend: {
      colors: {
        brand: {
          DEFAULT: '#ec4141',
          50: '#fdecec',
          100: '#fbd9d9',
          200: '#f9c6c6',
          300: '#f6a0a0',
          400: '#f27a7a',
          500: '#ec4141',
          600: '#d63a3a',
          700: '#bd3434',
          800: '#8f2727',
          900: '#611a1a',
        },
      },
      fontFamily: {
        sans: ['PingFang SC', 'Microsoft YaHei', 'Helvetica Neue', 'Arial', 'sans-serif'],
      },
      spacing: {
        // 与 index.css 的 --app-player-height 保持一致
        player: '72px',
        // 与 index.css 的 --app-sidebar-width 保持一致
        sidebar: '210px',
      },
      zIndex: {
        player: '1000',
        header: '1100',
        sidebar: '1200',
      },
    },
  },
  plugins: [],
}

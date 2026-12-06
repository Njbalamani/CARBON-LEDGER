/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  darkMode: 'class',
  theme: {
    extend: {
      fontFamily: { sans: ['Manrope', 'ui-sans-serif', 'system-ui'] },
      colors: {
        brand: { 50:'#eef8f3',100:'#d8efe4',200:'#b2dfca',300:'#7ec7a8',400:'#4ea885',500:'#2f8a68',600:'#226e54',700:'#1d5845',800:'#194739',900:'#153b30' },
        ink: '#10231d',
        mist: '#f6faf8'
      },
      boxShadow: { panel: '0 8px 30px rgba(16,35,29,0.06)' }
    },
  },
  plugins: [],
}

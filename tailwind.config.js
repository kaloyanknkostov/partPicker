/** @type {import('tailwindcss').Config} */
module.exports = {
  darkMode: 'class',
  content: [
    './src/main/resources/templates/**/*.html',
    './src/main/java/**/*.java'
  ],
  theme: {
    extend: {
      colors: {
        ink: '#172026',
        mint: '#0f766e',
        signal: '#dc2626',
        gold: '#b7791f'
      }
    }
  },
  plugins: []
};

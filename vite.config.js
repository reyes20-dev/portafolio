import { defineConfig } from "vite";
import tailwindcss from "@tailwindcss/vite";

export default defineConfig({
  // Rutas relativas: funciona en GitHub Pages (/portafolio/) y en cualquier otro hosting
  base: "./",
  plugins: [tailwindcss()],
});

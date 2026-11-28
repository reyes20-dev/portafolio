# Portafolio · David Reyes

Portafolio personal con estilo iOS: aurora animada, navegación tipo isla de vidrio y tarjeta de iPhone en pantalla de bloqueo.

**En vivo:** https://reyes20-dev.github.io/portafolio/

## Stack

- [Vite](https://vite.dev/)
- [Tailwind CSS v4](https://tailwindcss.com/) con `@tailwindcss/vite`
- JavaScript sin dependencias

## Desarrollo

```bash
npm install
npm run dev
```

## Estructura

```
├── index.html        # Estructura de la página
├── public/           # foto.jpg y cv.pdf (se copian tal cual al build)
└── src/
    ├── style.css     # Tailwind + componentes (vidrio, aurora, iPhone…)
    └── main.js       # Interacciones (reloj, isla, filtros, contacto…)
```

## Despliegue

Cada push a `main` construye el sitio y lo publica en GitHub Pages con el workflow `.github/workflows/deploy.yml`.

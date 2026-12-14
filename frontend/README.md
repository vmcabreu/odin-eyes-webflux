# FluxOps UI

SPA Vue 3 — consola NOC para el demo WebFlux.

## Features

- Operador identificable (localStorage)
- Stats en vivo
- Cola de alertas con filtros + ACK/Resolve
- Canal **WebSocket** / **SSE**
- Simulador de webhook externo (API key)
- Panel BFF de queries paralelas

```bash
npm install
npm run dev
```

Requiere backend en `:8080`. Vite proxifica `/api` y `/ws`.

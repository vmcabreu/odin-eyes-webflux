# RealmOps

Demo **Spring WebFlux + Vue 3** con temática **Gaming / Live Ops RPG**.

Simula la telemetría de un MMO: level-ups, nivel máximo, mazmorras, raids, drops,
economía… y una consola LiveOps que reacciona en tiempo real.

```text
Game servers ──webhook──► RealmOps (WebFlux)
                              │ enrich (catálogo)
                              │ store + bus reactivo
              ┌───────────────┼───────────────┐
              ▼               ▼               ▼
         WebSocket          SSE           ACK / Close
              └──────────► LiveOps SPA ◄──────┘

BFF: player + character + loot en paralelo
```

## Arranque

```powershell
# Backend
cd g:\Videos\Proyectos\webflux-demo
$env:JAVA_HOME = 'C:\Program Files\Microsoft\jdk-21.0.12.101-hotspot'
.\mvnw.cmd spring-boot:run

# Front
cd frontend
npm run dev
```

Abre **http://localhost:5173**

El simulador arranca solo y emite eventos RPG cada ~3s.

## UI LiveOps

- Filtro por **estado** y por **sistema** (progression, raids, economy…)
- Click en un evento → **drawer** de detalle + ACK/Resolve
- Toasts automáticos en **CRITICAL/HIGH** (tras el replay inicial)
- Click en un toast → abre el detalle
- **Party**: operadores online por WebSocket (`HELLO` + presencia)
- **Rankings** live por sistema y aventurero

## Eventos de ejemplo

- Subida de nivel / nivel máximo
- Mazmorra completada
- Jefe derrotado / wipe en raid
- Drop legendario
- Logros, misiones, craft, gremios
- Anomalía económica

## BFF

`GET /api/bff/characters/c1` · `c2`

Agrega jugador + personaje + loot con `WebClient` + `Mono.zip`.

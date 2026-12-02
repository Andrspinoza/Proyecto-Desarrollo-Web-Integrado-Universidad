# Seguimiento — moments (André)

Solo André edita este archivo, en el último commit de cada PR.

| Bloque | Estado | PR | Notas |
|---|---|---|---|
| Banderas de función (D-29) | 🔨 PR abierto | #72 | `FeatureFlags` en `shared`, `GET /api/v1/features`, `FEATURE_MOMENTS` apagada por defecto |
| Dominio y tests | 🔨 PR abierto | #72 | `Moment` (24 h, texto de hasta 280, foto opcional), `MomentView` (cuenta cada 10 minutos), `MomentPhoto` |
| Persistencia y tests H2 | 🔨 PR abierto | #72 | Tablas `moments`, `moment_photos`, `moment_views`; borrado de vencidos |
| Capa de aplicación | 🔨 PR abierto | #72 | Publicar, borrar, registrar vista, feed (míos, conexiones, resto), quién la vio, foto, limpieza horaria |
| Resources y endpoints | 🔨 PR abierto | #72 | `/moments` con pruebas HTTP |

**Siguiente paso:** frontend de Momentos con eventos PostHog; después juegos en el chat

**Última actualización:** 2026-12-01 · André

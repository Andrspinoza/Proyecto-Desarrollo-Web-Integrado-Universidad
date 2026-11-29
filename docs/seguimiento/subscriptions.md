# Seguimiento — subscriptions (André)

Solo André edita este archivo, en el último commit de cada PR.

| Bloque | Estado | PR | Notas |
|---|---|---|---|
| Dominio y tests | ✅ | #62 | `Plan` (FREE, CAMPUS, CAMPUS_PRO con precio, límites y `seesWhoLikesYou`) y `Subscription` de 30 días con `cancel()` |
| Persistencia y test H2 | ✅ | #62 | Tabla `subscriptions` con FK a `students`; el adapter devuelve la suscripción más reciente |
| Capa de aplicación | ✅ | #62 | Suscribirse, cancelar y consultar mi plan; sin suscripción activa el plan es FREE. Fachada con los tres límites y `seesWhoLikesYou` |
| Resources y endpoints | ✅ | #62 | `GET /plans`, `GET /subscriptions/me`, `POST /subscriptions` (simulado, sin pagos) y `PATCH /subscriptions/me/cancel` |

**Siguiente paso:** que `connections` y `meetups` apliquen los límites diarios del plan, y el cobro real con una pasarela en modo de pruebas

**Última actualización:** 2026-11-29 · André

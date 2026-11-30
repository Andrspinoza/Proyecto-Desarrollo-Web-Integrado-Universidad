# Seguimiento — subscriptions (André)

Solo André edita este archivo, en el último commit de cada PR.

| Bloque | Estado | PR | Notas |
|---|---|---|---|
| Dominio y tests | ✅ | #62 | `Plan` (FREE, CAMPUS, CAMPUS_PRO con precio, límites y `seesWhoLikesYou`) y `Subscription` de 30 días con `cancel()` |
| Persistencia y test H2 | ✅ | #62 | Tabla `subscriptions` con FK a `students`; el adapter devuelve la suscripción más reciente |
| Capa de aplicación | ✅ | #62 | Suscribirse, cancelar y consultar mi plan; sin suscripción activa el plan es FREE. Fachada con los tres límites y `seesWhoLikesYou` |
| Resources y endpoints | ✅ | #62 | `GET /plans`, `GET /subscriptions/me`, `POST /subscriptions` (simulado, sin pagos) y `PATCH /subscriptions/me/cancel` |
| Pago con Culqi (D-28) | ✅ | #69 | `POST /subscriptions/payments` cobra el plan con el token de tarjeta o Yape y suma 30 días; `GET /subscriptions/payments/config` da la llave pública; tabla `premium_payments`; Campus a S/ 5 y Campus Pro aún no disponible. Variables `CULQI_SECRET_KEY` y `CULQI_PUBLIC_KEY`; sin ellas el plan se activa sin cobrar (solo pruebas locales) |

**Siguiente paso:** que `connections` y `meetups` apliquen los límites diarios del plan, suscripción mensual automática (plan y webhooks de Culqi) y los beneficios de Campus anunciados (visitas al perfil, límite de mensajes en Gratis)

**Última actualización:** 2026-11-30 · André

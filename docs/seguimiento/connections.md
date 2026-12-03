# Seguimiento — connections (Ubes)

Solo Ubes edita este archivo, en el último commit de cada PR.

| Bloque | Estado | PR | Notas |
|---|---|---|---|
| Dominio y tests | ✅ | #18 | `Connection`, estados, eventos, excepciones y pruebas fusionados |
| Contratos | ✅ | #18 | Repositorio de dominio y fachada del contexto fusionados |
| Persistencia y test H2 | ✅ | #28 | Adapter JPA con FK a estudiantes y pruebas H2 |
| Capa de aplicación | ✅ | #28 | Handlers CQRS, DTOs y fachada `ConnectionsContextFacade` |
| Resources, assemblers, controllers, pruebas HTTP y Postman | ✅ | #28 | Crear, listar, aceptar, rechazar y cancelar; incluye solicitudes recibidas y enviadas |
| Colección `00-setup` | 🔨 | #37 | UTP y UPC, tres estudiantes UTP y uno UPC, intereses y habilidades; las 12 peticiones respondieron 201 en la API local. También se probaron en Swagger los POST de universidades, estudiantes, intereses y habilidades; todos respondieron 201. Sin Account |
| Admiradores y match mutuo (D-25) | ✅ | #63 | `GET /connections/admirers` (número, miniaturas y, con plan de pago, quiénes) y `/admirers/{i}/teaser` de 10 × 10 px. En FREE `/received` responde 403 y `GET /connections` oculta las pendientes recibidas; pedir a quien ya te pidió acepta su solicitud. Descubrir ya no esconde a quien te envió solicitud |

| Cupo del plan gratis (D-36) | 🔨 PR abierto | PR_NUM | Entre universidades permitido; 5 a la misma y 2 a otras cada 48 h en FREE; `RequestQuota` |
**Siguiente paso:** esperar la revisión y fusión del PR #37. La colección se ejecutó de arriba abajo contra la API y sus tests guardan los IDs; los intereses y habilidades usan `X-Student-Id` de Camila. Account queda fuera de esta entrega.

**Última actualización:** 2026-11-29 · André

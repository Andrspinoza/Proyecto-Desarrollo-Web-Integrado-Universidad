# Seguimiento — marketplace (André)

Solo André edita este archivo, en el último commit de cada PR.

| Bloque | Estado | PR | Notas |
|---|---|---|---|
| Dominio y tests | 🔨 PR abierto | #74 | `Listing`, `ListingReport` y filtro de contenido prohibido |
| Persistencia y test H2 | 🔨 PR abierto | #74 | Tablas `listings` y `listing_reports` con FKs a `students` y `universities` |
| Capa de aplicación | 🔨 PR abierto | #74 | Publicar, buscar por universidad, marcar vendida, retirar, reportar y ocultar con tres reportes |
| Resources y endpoints | ✅ Fusionado | #74 | `/listings` con pruebas HTTP |
| Hashtags en la publicación | 🔨 PR abierto | #88 | `tags` tomados del título y la descripción, buscables con `q` |
| Fotos de la publicación | 🔨 PR abierto | #101 | Hasta cuatro fotos, gestionadas por el vendedor |

**Siguiente paso:** validar el despliegue de fotos y el rol de administrador para revisar lo oculto

**Última actualización:** 2026-12-03 · André

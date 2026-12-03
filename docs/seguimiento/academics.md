# Seguimiento — academics (André)

Solo André edita este archivo, en el último commit de cada PR.

| Bloque | Estado | PR | Notas |
|---|---|---|---|
| Dominio y tests | 🔨 PR abierto | #78 | Cursos y profesores (`CatalogEntry`), `StudyMaterial`, `ProfessorReview`, reportes y filtro de texto |
| Persistencia y test H2 | 🔨 PR abierto | #78 | Tablas `academic_courses`, `academic_professors`, `academic_materials`, `professor_reviews` y `academic_reports` |
| Capa de aplicación | 🔨 PR abierto | #78 | Agregar sin duplicar, compartir y retirar material, reseñar una vez, promedios y ocultado por reportes |
| Resources y endpoints | ✅ Fusionado | #78 | `/academics` con pruebas HTTP; sin autor en material ni reseñas |
| Ranking de profesores | 🔨 PR abierto | #90 | `GET /academics/professors/ranking`: estrellas con ajuste para pocas reseñas, menor dificultad, por curso y recomendados |

**Siguiente paso:** muro de profesores en el frontend; rol de administrador para revisar lo oculto

**Última actualización:** 2026-12-03 · André
# Seguimiento — profiles (Fernando)

Solo Fernando edita este archivo, en el último commit de cada PR.

| Bloque | Estado | PR | Notas |
|---|---|---|---|
| Dominio base de Student y tests | ✅ En main | #5 | Student y value objects iniciales |
| Dominio de perfil y catálogos con tests | ✅ En main | #10 | Career, Visibility, Profile, integración en Student, Interest y Skill |
| Contrato de repositorio de Student | ✅ En main | #9 | StudentRepository |
| Entidad JPA de Student (B2) | ✅ En main | #5 | StudentJpaEntity con FK a universities |
| Persistencia de Student y test H2 | ✅ En main | #9 | StudentJpaRepository, mapper, adapter y seis pruebas H2 |
| Persistencia de catálogos y tests H2 | ✅ En main | #13 | Interest y Skill: contratos, entidades JPA, repositorios JPA, mappers, adapters y ocho pruebas H2 |
| Persistencia de perfil y tests H2 | ✅ En main | #14 | ProfileJpaEntity, relación con Student, mapper y adapter para el perfil completo; seis pruebas H2 adicionales |
| Contrato de fachada de profiles (B3) | ✅ En main | #19 | ProfilesContextFacade en interfaces/acl, con las tres firmas de la guía 6.3 |
| Implementación provisional de fachada | ✅ En main | PR #21 | Bean ProfilesContextFacadeImpl y cinco pruebas; consulta estudiantes y universidades. studentIdOfAccount devuelve vacío hasta que existan Account y su vínculo con Student |
| Afinidad y recomendaciones | ✅ | #53 | `AffinityCalculator` (8 puntos por interés en común hasta 5, 2 por habilidad, 25 misma carrera, hasta 15 por ciclo cercano, 10 misma sede) y `GET /students/recommendations`; la afinidad ordena, no es un match |
| Capa de aplicación de catálogos | ✅ En main | PR #24 | Commands de creación, queries de listado, DTOs, assembler y handlers de Interest y Skill; catorce pruebas unitarias de aplicación |
| Creación y consulta de Student | ✅ En main | PR #33 | Commands, queries, DTOs y assembler; creación con fachada de iam y consulta por ID con visibilidad mediante connections. Diecisiete pruebas unitarias nuevas |
| Resources y endpoints de Student | ✅ En main | PR #33 | POST /api/v1/students y GET /api/v1/students/{id}; ocho pruebas HTTP con MockMvc. Sin Account ni JWT; GET usa X-Student-Id |
| Guardar y consultar mi perfil | ✅ | #51 | `GET /students/me` y `PUT /students/me/profile`: carrera, ciclo, sede, género, fecha de nacimiento (se publica solo la edad), visibilidad, intereses y habilidades |
| Afinidad entre universidades | ✅ | #68 | Carreras del mismo área suman 15 (`CareerArea`: salud, tecnología, ingeniería, negocios, derecho y sociales, diseño y comunicación); sedes por cercanía: misma sede 10, misma zona 7, misma ciudad 3 (`CampusLocation`); cada sugerencia trae `relatedCareerArea` y `campusProximity` |
| Descubrir abierto (D-27) | ✅ | #66 | Sugerencias y búsqueda de todas las universidades; `interestedIn` ordena (`Profile.preferenceRankFor`) en vez de excluir; cada sugerencia trae `universityId` y `sameUniversity` |
| Nombre real al registrarse | ✅ | #65 | Al menos un nombre y un apellido, solo letras y apóstrofo, cada palabra con mayúscula inicial (`FullName.forNewStudent`); los estudiantes ya guardados no se revalidan |
| Preferencia de género (D-24) | ✅ | #61 | `interestedIn` en `PUT /students/me/profile` (por defecto EVERYONE) y filtro mutuo en `GET /students/recommendations`; columna `interested_in` |
| Sembrado de catálogos | ✅ | #51 | 25 intereses y 10 habilidades con `SEED_UNIVERSITIES=true` |
| Foto de perfil | ✅ | #52 | `PUT /students/me/photo` (JPEG, PNG o WebP de hasta 1 MB, tipo verificado por los bytes), `DELETE` y `GET /photos/{clave}` pública con clave aleatoria; se guarda en la base (tabla `student_photos`) y sale en `photoUrl` |
| Endpoints de catálogos | En PR de catálogos | PR #36 | Resources, assemblers y controllers POST/GET de intereses y habilidades; diez pruebas HTTP. Creación con X-Student-Id como administrador provisional, sin validación de rol hasta Account y JWT |
| Fecha de nacimiento y modo menor (D-38) | 🔨 | #82 | `students.birth_date` obligatoria al registrarse (16+) y fija; `GET /students/me/age` y `PUT /students/me/birth-date` para cuentas antiguas; de 16 a 17 años, Descubrir, perfil, conexiones y salidas sociales solo con su grupo de edad |
| Pistas de visitas en el plan gratis | ✅ Fusionado | #98 | `GET /students/me/views` devuelve `hints` (inicial, género, misma universidad y fecha) cuando no se ve quién fue |
| Galería de fotos | 🔨 PR abierto | #99 | Hasta 5 fotos además de la de perfil (`POST` y `DELETE /students/me/gallery`), tabla `student_gallery_photos`; `galleryUrls` en el perfil con la misma visibilidad que la foto; se borran al eliminar la cuenta |

**Siguiente paso:** paginar el listado de estudiantes (hoy se filtra en memoria) y validar el cálculo con datos reales

**Última actualización:** 2026-12-03 · André

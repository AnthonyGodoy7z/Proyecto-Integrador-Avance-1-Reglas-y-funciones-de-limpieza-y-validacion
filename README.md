# Proyecto Integrador Avance 1: Reglas y funciones de limpieza y validación
# PFR-01 – Parte 1: Reglas de limpieza y validación
## 1. Problemas de calidad (BD-03, Tabla 7)

### 1.1 Problemas identificados por el equipo

Las cifras son aproximadas y se contrastaron con el CSV. Se calcularon sobre las 3,497 filas (por eso los porcentajes usan 3,497 como base). En el problema 5, las filas con `adult` distinto de True/False son 10: las 10 líneas sueltas de los registros partidos. Donde el resultado cambia según se incluyan o no las 17 líneas partidas, se indica también el valor en las 3,480 filas completas:

| Dato | Todas las filas (3,497) | Solo filas completas (3,480) |
|---|---|---|
| `belongs_to_collection` vacío | 3,085 | 3,075 |
| `homepage` vacío | 2,941 | 2,929 |
| `tagline` vacío | 1,885 | 1,868 |
| `cast` vacío o ausente | 189 | 172 |

| N.º | Atributo | Tipo de problema | Ejemplo | N.º aprox. de registros | Tratamiento propuesto | Función |
|---|---|---|---|---|---|---|
| 1 | belongs_to_collection | Alta proporción de valores vacíos/nulos | `[]`, `""`, `None` | 3,085 (88.2%) | Validar con `Option`; `[]` o `""` se mapean a `None` | `textoOpcional` |
| 2 | ratings | Violación de la 1FN | `[{"userId":68664,"rating":2.5,"timestamp":...}, ...]` | 3,480 (99.5% de filas con datos) | `flatMap`: 1 fila del CSV se transforma en N filas de calificaciones | `aplanarRatings`, `aplanarTodas` |
| 3 | cast / crew | Nulos anidados dentro del JSON | `"profile_path": None`, `"gender": 0` | `cast`: ~189 registros son `[]`/`None` o no existen (172 en filas completas); `crew`: 42 vacíos en filas completas; muchos objetos con campos faltantes | Filtrar objetos sin `id` válido y usar `"desconocido"` si falta el nombre | `extraerPersonas` |
| 4 | homepage / tagline | Datos faltantes masivos | `""` | homepage: 2,941 (84.1%); tagline: 1,885 (53.9%) | No es un error: `None` y no fallar | `textoOpcional` |
| 5 | adult (y otras) | Desplazamiento de columnas | `True`, `False`, `A mansion perched on a Cycladic rock.` | 10 registros | Si `adult` no es `True` o `False`, fila corrupta (`Either`) | `validarAdult`, `validarFila` |

### 1.2 Problemas adicionales encontrados al revisar el dataset

Ids de ejemplo verificados contra el CSV.

| Columna | Problema | Ejemplo real (id) | Tratamiento propuesto | Función |
|---|---|---|---|---|
| Todas | Espacios de relleno (el `id` ocupa un campo de 100 caracteres) | 100 | `trim` en cada campo | `limpiarEspacios` |
| id | Ids no numéricos: 7 registros partidos en 2 o 3 líneas (17 líneas en total); en la columna `id` de la segunda línea aparece una fecha | `1963-07-31`, `2012-06-12`, `1986-04-27` (registros 108869, 109516, 117680) | Rechazar con `Left` | `validarId`, `validarFila` |
| id | Ids repetidos: 78 filas duplicadas (62 ids distintos) | 102051, 103851, 104041 | Conservar la primera aparición | `eliminarDuplicados` |
| budget / revenue | 0 o vacío = dato faltante (budget 2638 filas, revenue 2685); valores menores a 1000 sospechosos (11 en budget y 12 en revenue) | 100010, 100017; budget 250 (114922); revenue 15 (106417) | `None` si es menor a 1000 | `limpiarMonto` |
| runtime | 0 (104 filas), vacío (9 filas completas; 16 contando las 7 líneas cortadas) y más de 300 min (10 filas) | 100287, 101352; 100490 (360), 138394 (464) | `Left` si está fuera de 1 a 300 | `validarRuntime` |
| vote_average | 0 en 257 filas: 246 sin votos y 11 con un solo voto | 100287, 101281, 101289 (sin votos); 111570 (1 voto) | `None` si `vote_count` = 0 (las 11 filas con un voto conservan el 0.0) | `limpiarPromedioVotos` |
| release_date | Vacía: 6 filas completas (13 contando las 7 líneas cortadas); no hay fechas con formato incorrecto | 118013, 126140, 139909 | `Try` de `LocalDate.parse` | `parsearFecha` |
| imdb_id | Vacío (1 fila) | 118013 | Regex `tt` + 7 u 8 dígitos | `validarImdbId` |

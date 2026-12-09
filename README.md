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

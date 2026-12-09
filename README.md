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
| original_language | Vacío (1 fila) | 144410 | `None` si no cumple `[a-z]{2}` | `limpiarIdioma` |
| status | Texto cortado: "Post Pro" (5), "In Produ" (1); vacíos (5 filas completas; 12 contando las 7 líneas cortadas) | 106136, 138122; vacío: 103751 | Reparar al valor completo o `None` | `normalizarStatus` |
| overview | Vacío (75 filas) y cortado: 138 filas miden exactamente 747 caracteres (156 con 740 o más) | 101352, 103301; 100272, 100830 | `Left` si está vacío o truncado | `validarOverview` |
| genres, production_*, spoken_languages, belongs_to_collection, cast, crew, keywords | JSON cortado a mitad de objeto (29, 1, 35, 43, 73, 37, 3 y 1 filas respectivamente) y comillas simples estilo Python | 100089 (genres), 101006 (production_countries), 105833 (spoken_languages), 105077 (belongs_to_collection), 100042 (cast) | Verificar estructura completa antes de leer | `estructuraCompleta`, `extraerNombres` |
| ratings | Una lista o un solo objeto suelto (503 filas); ausentes en las 7 líneas cortadas (0 vacíos en filas completas) | 100183, 100257, 100490 | Unificar y validar rango 0.5 a 5.0 | `normalizarRatings` |

## 2. Funciones de limpieza y validación

19 funciones (más `aplanarTodas`, auxiliar), cada una para un problema distinto, todas puras: sin `println`, sin `var` y sin estado externo. Las expresiones regulares y constantes se definen dentro de cada función.

| Tipo usado | Funciones |
|---|---|
| `Option` | `limpiarMonto`, `limpiarPromedioVotos`, `limpiarIdioma`, `normalizarStatus`, `textoOpcional` |
| `Either` | `validarId`, `validarRuntime`, `validarImdbId`, `validarOverview`, `normalizarRatings`, `validarFila`, `validarAdult`, `aplanarRatings` |
| `Try` | `parsearFecha`, `extraerNombres`, `extraerPersonas` |
| Columnas JSON | `estructuraCompleta`, `extraerNombres`, `normalizarRatings`, `aplanarRatings`, `extraerPersonas` |

### Reglas de limpieza
```scala
import java.time.LocalDate
import scala.util.{Failure, Success, Try}

// =============================================================================
// FUNCIONES DE LIMPIEZA Y VALIDACIÓN
// =============================================================================

// ---------------------------------------------------------------------------
// R1. Todas las columnas: espacios de relleno
// ---------------------------------------------------------------------------
def limpiarEspacios(texto: String): String =
  Option(texto).map(_.trim).getOrElse("")

// ---------------------------------------------------------------------------
// R2. id: debe ser numérico (Either)
// ---------------------------------------------------------------------------
def validarId(id: String): Either[String, Long] = {
  val limpio = limpiarEspacios(id)
  if (limpio.isEmpty) Left("id vacío")
  else if (!limpio.forall(_.isDigit)) Left(s"id no numérico: '${limpio.take(30)}'")
  else limpio.toLongOption.toRight("id demasiado grande")
}

// ---------------------------------------------------------------------------
// R3. id repetidos: conserva solo la primera aparición de cada id
// ---------------------------------------------------------------------------
def eliminarDuplicados[A](filas: List[A])(idDe: A => String): List[A] =
  filas
    .foldLeft((List.empty[A], Set.empty[String])) { case ((acumuladas, vistos), fila) =>
      val id = limpiarEspacios(idDe(fila))
      if (vistos.contains(id)) (acumuladas, vistos)
      else (fila :: acumuladas, vistos + id)
    }
    ._1
    .reverse

// ---------------------------------------------------------------------------
// R4. budget / revenue: 0, vacío o menor a 1000 significa dato faltante (Option)
// ---------------------------------------------------------------------------
def limpiarMonto(texto: String): Option[Long] =
  limpiarEspacios(texto).toLongOption.filter(_ >= 1000L)

// ---------------------------------------------------------------------------
// R5. runtime: 0 = faltante, y rango válido de 1 a 300 minutos (Either)
// ---------------------------------------------------------------------------
def validarRuntime(texto: String): Either[String, Int] =
  limpiarEspacios(texto).toIntOption match {
    case None                  => Left(s"runtime vacío o no numérico: '${limpiarEspacios(texto)}'")
    case Some(0)               => Left("runtime 0 (dato faltante)")
    case Some(m) if m < 0      => Left(s"runtime negativo: $m")
    case Some(m) if m > 300    => Left(s"runtime fuera de rango (máx. 300): $m")
    case Some(m)               => Right(m)
  }

// ---------------------------------------------------------------------------
// R6. vote_average: si no hay votos, el 0 no es una calificación real (Option)
// ---------------------------------------------------------------------------
def limpiarPromedioVotos(promedio: String, cantidadVotos: String): Option[Double] =
  for {
    n <- limpiarEspacios(cantidadVotos).toIntOption if n > 0
    p <- limpiarEspacios(promedio).toDoubleOption if p >= 0.0 && p <= 10.0
  } yield p

```

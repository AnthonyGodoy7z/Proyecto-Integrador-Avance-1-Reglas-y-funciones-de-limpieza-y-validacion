# Proyecto Integrador Avance 1: Reglas y funciones de limpieza y validación
# PFR-01 – Parte 1: Reglas de limpieza y validación
## 1. Problemas de calidad (BD-03, Tabla 7)

### 1.1 Problemas identificados por el equipo

Las cifras se contrastaron con el CSV y coinciden (en el problema 5, las filas con adult distinto de True/False son 10).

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
| id | Ids no numéricos (el registro quedó partido en dos líneas) | 108869, 109516, 117680 | Rechazar con `Left` | `validarId`, `validarFila` |
| id | Ids repetidos: 78 filas duplicadas (62 ids distintos) | 102051, 103851, 104041 | Conservar la primera aparición | `eliminarDuplicados` |
| budget / revenue | 0 o vacío = dato faltante (budget 2638 filas, revenue 2685); valores menores a 1000 sospechosos | 100010, 100017; budget 250 (114922); revenue 15 (106417) | `None` si es menor a 1000 | `limpiarMonto` |
| runtime | 0 (104 filas), vacío (16) y más de 300 min (10 filas) | 100287, 101352; 100490 (360), 138394 (464) | `Left` si está fuera de 1 a 300 | `validarRuntime` |
| vote_average | 0 cuando no hay votos (257 filas) | 100287, 101281, 101289 | `None` si `vote_count` = 0 | `limpiarPromedioVotos` |
| release_date | Vacía o con formato incorrecto (13 casos) | 118013, 124504, 139909 | `Either` con mensaje de error (usa `Try` por dentro) | `validarFecha` |
| title | Espacios de relleno y posible valor nulo | 100 (título con relleno) | `Try`: quita el relleno y falla si es nulo | `normalizarTitulo` |
| imdb_id | Vacío o con formato inválido | 118013 | Regex `tt` + 7 u 8 dígitos | `validarImdbId` |
| original_language | Vacío o sin código de 2 letras | 144410 | `None` si no cumple `[a-z]{2}` | `limpiarIdioma` |
| status | Texto cortado: "Post Pro" (5), "In Produ" (1); vacíos (12) | 106136, 138122; vacío: 103751 | Reparar al valor completo o `None` | `normalizarStatus` |
| overview | Vacío (75 filas) y cortado: 138 filas miden exactamente 747 caracteres (156 con 740 o más) | 101352, 103301; 100272, 100830 | `Left` si está vacío o truncado | `validarOverview` |
| genres, production_*, spoken_languages, belongs_to_collection, cast, crew, keywords | JSON cortado a mitad de objeto (29, 1, 35, 43, 73, 37, 3 y 1 filas respectivamente) y comillas simples estilo Python | 100089, 101006, 105833, 105077, 100042 | Verificar estructura completa antes de leer | `estructuraCompleta`, `extraerNombres` |
| ratings | Una lista o un solo objeto suelto (503 filas); ratings vacíos (7) | 100183, 100257, 100490 | Unificar y validar rango 0.5 a 5.0 | `normalizarRatings` |

## 2. Funciones de limpieza y validación

20 funciones (más `aplanarTodas`, auxiliar), cada una para un problema distinto, todas puras: sin `println`, sin `var` y sin estado externo. El estilo sigue el ejemplo del profesor: un comentario con el tipo usado (`Option`, `Either` o `Try`), la función corta y, justo debajo, ejemplos con su resultado.

| Tipo usado | Funciones |
|---|---|
| `Option` | `limpiarEspacios`, `limpiarMonto`, `limpiarPromedioVotos`, `limpiarIdioma`, `normalizarStatus`, `textoOpcional` |
| `Either` | `validarId`, `validarRuntime`, `validarFecha`, `validarImdbId`, `validarOverview`, `normalizarRatings`, `validarFila`, `validarAdult`, `aplanarRatings` |
| `Try` | `normalizarTitulo`, `extraerNombres`, `extraerPersonas` |
| Columnas JSON | `estructuraCompleta`, `extraerNombres`, `normalizarRatings`, `aplanarRatings`, `extraerPersonas` |
| `flatMap` | `aplanarTodas` |
| Colecciones | `eliminarDuplicados` (`distinctBy`) |

## 3. Pruebas

Cada función tiene una entrada válida y una inválida, justo debajo de su definición. Las entradas son celdas copiadas de `pi_movies_complete.csv` (el id de la película va en el nombre de cada valor), sin valores inventados. El único `null` viene del ejemplo del profesor, porque el CSV no tiene celdas nulas. El resultado de cada llamada está en el comentario de la misma línea y se obtuvo ejecutando el código.

### `PruebasReglas.sc`

```scala
import java.time.LocalDate
import scala.util.{Failure, Success, Try}

// =============================================================================
// DATOS REALES DEL CSV (entradas de los ejemplos)
// =============================================================================
// Celdas copiadas tal cual del CSV (el id de la película va en el nombre).
val tituloRelleno100 = """Lock, Stock and Two Smoking Barrels                                     """
val celdaVacia100 = """                                                                                                                                                               """
val homepage100 = """http://www.universalstudiosentertainment.com/lock-stock"""
val idPartido108869 = """1963-07-31"""
val adultPartido108869 = """It turns out that Julian pulled off a real estate scam and took off with the money. Carrie is obsessed with her brother. Her jealousy of Lily pushes her to discover the shady land deal for herself and she does everything she can to wreck their marriage."""
val overview100 = """A card sharp and his unwillingly-enlisted friends need to make a lot of cash quick after losing a sketchy poker match. To do this they decide to pull a heist on a small-time gang who happen to be operating out of the flat next door."""
val overviewCortado100272 = """Lonely pensioner, Harold Gimble, has become the first man to suffer from a new neurological disease that is slowly turning him into a zombie-like state. Harold’s hermit-like existence is shaken up when a vivacious nurse, Penny Rudge, is sent along to alleviate his stiffness. Her ‘special’ massage techniques work a treat on Harold and they become close friends.  Harold agrees to trial a possible cure for the disease at a private institute, and the initial results are excellent. But the following day he’s in an even worse state than before, and after Penny accidentally overhears the doctor’s dire prognosis for Harold she decides to sneak him away the next morning.  Word soon gets out, and before long a small group of bloodthirsty thugs are"""
val generos100 = """[{'id': 35, 'name': 'Comedy'}, {'id': 80, 'name': 'Crime'}]"""
val generosCortado100089 = """[{'id': 12, 'name': 'Adventure'}, {'id': 27, 'name': 'Horror'}, {'id': 28, 'name': 'Action'}, {'id': 53, 'name': 'Thriller'}, {'id': 878, 'name': 'Science Fiction'}"""
val idiomasCortado105833 = """[{'iso_639_1': 'pt', 'name': 'Português'}, {'iso_639_1': 'en', 'name': 'English'}, {'iso_639_1': 'ja', 'name': '日本語'}, {'iso_639_1': 'es', 'name': 'Español'}, {'"""
val ratings110447 = """[{"userId":741,"rating":4.0,"timestamp":1397236262},{"userId":45811,"rating":3.5,"timestamp":1455251735}]"""
val ratingsObjeto100183 = """{"userId":47253,"rating":3.0,"timestamp":1377982568}"""
val cast173433 = """[{'cast_id': 1, 'character': '', 'credit_id': '52fe4d32c3a36847f82540a1', 'gender': 0, 'id': 1156681, 'name': 'Jack Beers', 'order': 0, 'profile_path': None}]"""
val filaValida173341 = List(
  """False""",
  """""",
  """0""",
  """[]""",
  """""",
  """173341""",
  """tt0079763""",
  """en""",
  """Punk in London""",
  """A contemporary documentary covering the Great British punk rock explosion of 1977.""",
  """0.118539""",
  """/qPsfqJfBemO7W2f2sX91TuqRob6.jpg""",
  """[]""",
  """[]""",
  """1977-12-02""",
  """0""",
  """111""",
  """[]""",
  """Released""",
  """""",
  """Punk in London""",
  """False""",
  """7.5""",
  """2""",
  """[]""",
  """[]""",
  """[]""",
  """[{"userId":248894,"rating":3.5,"timestamp":1498503193},{"userId":48706,"rating":2.0,"timestamp":1495995491}]"""
)
val filaPartida108869 = List(
  """It turns out that Julian pulled off a real estate scam and took off with the money. Carrie is obsessed with her brother. Her jealousy of Lily pushes her to discover the shady land deal for herself and she does everything she can to wreck their marriage.""",
  """0.925414""",
  """/tZHAOsHoE8GymqT7FF1yA29NYiS.jpg""",
  """[{'name': 'The Mirisch Corporation', 'id': 219}, {'name': 'Meadway-Claude Productions Company', 'id': 13993}]""",
  """[{'iso_3166_1': 'US', 'name': 'United States of America'}]""",
  """1963-07-31""",
  """0""",
  """90""",
  """[{'iso_639_1': 'en', 'name': 'English'}]""",
  """Released""",
  """Toys in the Attic Plays With Fire!""",
  """Toys in the Attic""",
  """False""",
  """7.5""",
  """2""",
  """[]""",
  """[{'cast_id': 4, 'character': 'Julian Berniers', 'credit_id': '52fe4aa5c3a36847f81da2df', 'gender': 2, 'id': 4299, 'name': 'Dean Martin', 'order': 0, 'profile_path': '/jSKT0dtqCaCFccga7bweuwYXQI8.jpg'}, {'cast_id': 5, 'character': 'Carrie Berniers', 'credit_id': '52fe4aa5c3a36847f81da2e3', 'gender': 1, 'id': 41283, 'name': 'Geraldine Page', 'order': 1, 'profile_path': '/zyGpaCsHZUJRUyFUJNlTQ6dBs6F.jpg'}, {'cast_id': 6, 'character': 'Lily Prine Berniers', 'credit_id': '52fe4aa5c3a36847f81da2e7', 'gender': 1, 'id': 21876, 'name': 'Yvette Mimieux', 'order': 2, 'profile_path': '/si2xHsf2wwHsT7OQXXm6AGrdDJ9.jpg'}, {'cast_id': 7, 'character': 'Anna Berniers', 'credit_id': '52fe4aa5c3a36847f81da2eb', 'gender': 1, 'id': 13325, 'name': 'Wendy Hiller', 'order': 3, 'profile_path': '/tJoIGdsqvjx01Cz3akTr7kaETa5.jpg'}, {'cast_id': 8, 'character': 'Albertine Prine', 'credit_id': '52fe4aa5c3a36847f81da2ef', 'gender': 1, 'id': 20124, 'name': 'Gene Tierney', 'order': 4, 'profile_path': '/vaIZ0zvgf9yru5etvxlDwkcpUdf.jpg'}, {'cast_id': 9, 'character': 'Charlotte Warkins', 'credit_id': '52fe4aa5c3a36847f81da2f3', 'gender': 1, 'id': 87039, 'name': 'Nan Martin', 'order': 5, 'profile_path': '/cN7wHsog96Vv3vihOplo4xYRxnH.jpg'}, {'cast_id': 10, 'character': 'Cyrus Warkins', 'credit_id': '52fe4aa5c3a36847f81da2f7', 'gender': 2, 'id': 3640, 'name': 'Larry Gates', 'order': 6, 'profile_path': '/ldSjOmthzI5gl1cgSXzUMSTsVEN.jpg'}, {'cast_id': 11, 'character': 'Henry Simpson', 'credit_id': '52fe4aa5c3a36847f81da2fb', 'gender': 2, 'id': 19217, 'name': 'Frank Silvera', 'order': 7, 'profile_path': '/d44sP5M05M1NGsLrtha0X1xs6LU.jpg'}, {'cast_id': 12, 'character': 'Gus, Handyman', 'credit_id': '52fe4aa5c3a36847f81da2ff', 'gender': 2, 'id': 140584, 'name': 'Charles Lampkin', 'order': 8, 'profile_path': None}]""",
  """[{'credit_id': '55c76b9b92514105d200240b', 'department': 'Production', 'gender': 2, 'id': 1263, 'job': 'Casting', 'name': 'Lynn Stalmaster', 'profile_path': '/rhyzo2qgsGAXIpGTN5OabbZU95U.jpg'}, {'credit_id': '52fe4aa5c3a36847f81da2db', 'department': 'Writing', 'gender': 2, 'id': 3638, 'job': 'Writer', 'name': 'James Poe', 'profile_path': None}, {'credit_id': '52fe4aa5c3a36847f81da2cf', 'department': 'Directing', 'gender': 2, 'id': 9577, 'job': 'Director', 'name': 'George Roy Hill', 'profile_path': '/p2CQkWZo3AXFPQ9gussyEC3BEPh.jpg'}, {'credit_id': '55c76b7792514105cc0023a8', 'department': 'Camera', 'gender': 2, 'id': 14431, 'job': 'Director of Photography', 'name': 'Joseph F. Biroc', 'profile_path': None}, {'credit_id': '55c76b5492514105c60024ba', 'department': 'Production', 'gender': 2, 'id': 14523, 'job': 'Producer', 'name': 'Walter Mirisch', 'profile_path': '/vo1wXRoFhrD9qtarvvchZkcOKyX.jpg'}, {'credit_id': '55c76b66c3a3682496002509', 'department': 'Sound', 'gender': 2, 'id': 16748, 'job': 'Music', 'name': 'George Duning', 'profile_path': None}, {'credit_id': '55c76b89c3a368249600250d', 'department': 'Editing', 'gender': 2, 'id': 30259, 'job': 'Editor', 'name': 'Stuart Gilmore', 'profile_path': None}, {'credit_id': '52fe4aa5c3a36847f81da2d5', 'department': 'Writing', 'gender': 1, 'id': 85692, 'job': 'Theatre Play', 'name': 'Lillian Hellman', 'profile_path': None}]""",
  """[{"userId":251197,"rating":1.0,"timestamp":1391675766},{"userId":128539,"rating":4.5,"timestamp":1452359571},{"userId":65876,"rating":1.0,"timestamp":1393122005}]"""
)

// =============================================================================
// FUNCIONES DE LIMPIEZA Y VALIDACIÓN, CON SUS EJEMPLOS
// =============================================================================

// Option: quita los espacios de relleno; si el texto es null devuelve ""
def limpiarEspacios(texto: String): String =
  Option(texto).map(_.trim).getOrElse("")

limpiarEspacios(tituloRelleno100)  // "Lock, Stock and Two Smoking Barrels"
limpiarEspacios(celdaVacia100)     // ""

// Either: el id debe ser un entero positivo; si no, conserva el motivo del error
def validarId(texto: String): Either[String, Long] =
  limpiarEspacios(texto).toLongOption.filter(_ > 0)
    .toRight(s"id inválido: '${limpiarEspacios(texto).take(30)}'")

validarId("100")            // Right(100)
validarId(idPartido108869)  // Left("id inválido: '1963-07-31'")

// Colecciones: conserva solo la primera fila de cada id repetido
def eliminarDuplicados[A](filas: List[A])(idDe: A => String): List[A] =
  filas.distinctBy(fila => limpiarEspacios(idDe(fila)))

eliminarDuplicados(List(("102051", "Unicorn City"), ("100", "Lock, Stock and Two Smoking Barrels")))(_._1)  // List(("102051", "Unicorn City"), ("100", "Lock, Stock and Two Smoking Barrels"))
eliminarDuplicados(List(("102051", "Unicorn City"), ("102051", "Unicorn City")))(_._1)                      // List(("102051", "Unicorn City"))

// Option: budget y revenue; 0, vacío o menor a 1000 significa dato faltante
def limpiarMonto(texto: String): Option[Long] =
  limpiarEspacios(texto).toLongOption.filter(_ >= 1000)

limpiarMonto(" 1350000 ")  // Some(1350000)
limpiarMonto("0")          // None
limpiarMonto("250")        // None

// Either: runtime debe estar entre 1 y 300 minutos (0 significa dato faltante)
def validarRuntime(texto: String): Either[String, Int] =
  limpiarEspacios(texto).toIntOption
    .toRight(s"runtime inválido: '${limpiarEspacios(texto)}'")
    .filterOrElse(minutos => minutos >= 1 && minutos <= 300,
      s"runtime fuera de rango (1 a 300): '${limpiarEspacios(texto)}'")

validarRuntime("105")  // Right(105)
validarRuntime("360")  // Left("runtime fuera de rango (1 a 300): '360'")
validarRuntime("0")    // Left("runtime fuera de rango (1 a 300): '0'")

// Option: vote_average solo vale si hay votos; sin votos el 0 es dato faltante
def limpiarPromedioVotos(promedio: String, votos: String): Option[Double] =
  limpiarEspacios(votos).toIntOption.filter(_ > 0)
    .flatMap(_ => limpiarEspacios(promedio).toDoubleOption)
    .filter(p => p >= 0.0 && p <= 10.0)

limpiarPromedioVotos("7.5", "1671")  // Some(7.5)
limpiarPromedioVotos("0", "0")       // None

// Either: valida release_date (yyyy-MM-dd) y conserva el mensaje de error.
// Usa Try por dentro para atrapar la excepción de LocalDate.parse.
def validarFecha(texto: String): Either[String, LocalDate] =
  Try(LocalDate.parse(limpiarEspacios(texto))).toEither.left
    .map(_ => s"Fecha inválida: '${limpiarEspacios(texto)}'")
    .filterOrElse(_.getYear >= 1888, s"Fecha inválida (año anterior a 1888): '${limpiarEspacios(texto)}'")

validarFecha("1998-03-05")  // Right(1998-03-05)
validarFecha("05/03/1998")  // Left("Fecha inválida: '05/03/1998'")
validarFecha("")            // Left("Fecha inválida: ''")

// Either: imdb_id debe tener el formato tt + 7 u 8 dígitos
def validarImdbId(texto: String): Either[String, String] = {
  val id = limpiarEspacios(texto)
  Either.cond(id.matches("tt\\d{7,8}"), id, s"imdb_id inválido: '$id'")
}

validarImdbId("tt0120735")  // Right("tt0120735")
validarImdbId("")           // Left("imdb_id inválido: ''")

// Option: original_language debe ser un código de 2 letras minúsculas
def limpiarIdioma(texto: String): Option[String] =
  Some(limpiarEspacios(texto)).filter(_.matches("[a-z]{2}"))

limpiarIdioma("en")  // Some("en")
limpiarIdioma("")    // None

// Option: status; repara los valores cortados ("Post Pro", "In Produ") y descarta los vacíos
def normalizarStatus(texto: String): Option[String] =
  limpiarEspacios(texto) match {
    case "Released"                     => Some("Released")
    case "Rumored"                      => Some("Rumored")
    case "Planned"                      => Some("Planned")
    case "Canceled"                     => Some("Canceled")
    case "Post Pro" | "Post Production" => Some("Post Production")
    case "In Produ" | "In Production"   => Some("In Production")
    case _                              => None
  }

normalizarStatus("Released")  // Some("Released")
normalizarStatus("Post Pro")  // Some("Post Production")
normalizarStatus("")          // None

// Either: overview no puede estar vacío ni cortado (747 caracteres sin cierre de frase)
def validarOverview(texto: String): Either[String, String] = {
  val overview = limpiarEspacios(texto)
  val terminaBien = overview.lastOption.exists(c => ".!?\"')…”’".contains(c))
  if (overview.isEmpty) Left("overview vacío")
  else if (overview.length >= 747 && !terminaBien) Left("overview truncado")
  else Right(overview)
}

validarOverview(overview100)            // Right("A card sharp and his unwillingly-enlisted friends need to make a...)
validarOverview("")                     // Left("overview vacío")
validarOverview(overviewCortado100272)  // Left("overview truncado")

// Columnas JSON: la estructura está completa si [ ] y { } están balanceados.
// Un JSON cortado a mitad de objeto deja un corchete o llave sin cerrar.
def estructuraCompleta(texto: String): Boolean = {
  val json = limpiarEspacios(texto)
  json.nonEmpty &&
    json.count(_ == '[') == json.count(_ == ']') &&
    json.count(_ == '{') == json.count(_ == '}')
}

estructuraCompleta(generos100)            // true
estructuraCompleta(generosCortado100089)  // false

// Try: extrae los "name" de una columna JSON (genres, spoken_languages, ...).
// Falla si el JSON está vacío o cortado.
def extraerNombres(json: String): Try[List[String]] =
  Try {
    require(estructuraCompleta(json), "JSON vacío o cortado")
    val nombre = """['"]name['"]\s*:\s*(?:'([^']*)'|"([^"]*)")""".r
    nombre.findAllMatchIn(json).map(m => Option(m.group(1)).getOrElse(m.group(2))).toList
  }

extraerNombres(generos100)            // Success(List("Comedy", "Crime"))
extraerNombres("[]")                 // Success(List())
extraerNombres(idiomasCortado105833)  // Failure(IllegalArgumentException: requirement failed: JSON vacío o cortado)

// Either: ratings puede venir como lista o como un solo objeto; devuelve las
// calificaciones y exige que estén entre 0.5 y 5.0
def normalizarRatings(json: String): Either[String, List[Double]] =
  if (!estructuraCompleta(json)) Left("ratings vacío o cortado")
  else {
    val notas = "\"rating\"\\s*:\\s*([0-9.]+)".r.findAllMatchIn(json).map(_.group(1).toDouble).toList
    Either.cond(notas.nonEmpty && notas.forall(n => n >= 0.5 && n <= 5.0), notas,
      "ratings sin datos o fuera de rango (0.5 a 5.0)")
  }

normalizarRatings(ratings110447)        // Right(List(4.0, 3.5))
normalizarRatings(ratingsObjeto100183)  // Right(List(3.0))
normalizarRatings("")                   // Left("ratings vacío o cortado")

// Either: una fila válida tiene todas las columnas y un id numérico (columna 6).
// Detecta los registros partidos en dos líneas (desplazamiento de columnas).
def validarFila(campos: List[String], columnas: Int): Either[String, List[String]] =
  for {
    _ <- Either.cond(campos.length == columnas, (),
           s"fila con ${campos.length} columnas, se esperaban $columnas")
    _ <- validarId(campos.lift(5).getOrElse(""))
  } yield campos.map(limpiarEspacios)

validarFila(filaValida173341, 28).map(_.length)  // Right(28)
validarFila(filaPartida108869, 28)               // Left("fila con 19 columnas, se esperaban 28")

// Option: belongs_to_collection, homepage y tagline; "", "[]" o "None" significa sin dato
def textoOpcional(texto: String): Option[String] =
  Some(limpiarEspacios(texto)).filterNot(valor => Set("", "[]", "None").contains(valor))

textoOpcional(homepage100)    // Some("http://www.universalstudiosentertainment.com/lock-stock")
textoOpcional(celdaVacia100)   // None

// Either: adult solo puede ser "True" o "False"; otro texto indica una fila desplazada
def validarAdult(texto: String): Either[String, Boolean] =
  limpiarEspacios(texto) match {
    case "True"  => Right(true)
    case "False" => Right(false)
    case otro    => Left(s"adult inválido (columnas desplazadas): '${otro.take(30)}'")
  }

validarAdult("False")             // Right(false)
validarAdult("True")              // Right(true)
validarAdult(adultPartido108869)  // Left("adult inválido (columnas desplazadas): 'It turns out that Julian pulle'")

// Either: ratings viola la 1FN; convierte 1 fila con N calificaciones en N filas
case class Calificacion(idPelicula: Long, userId: Long, rating: Double, timestamp: Long)

def aplanarRatings(idPelicula: String, json: String): Either[String, List[Calificacion]] =
  for {
    id <- validarId(idPelicula)
    _  <- Either.cond(estructuraCompleta(json), (), "ratings vacío o cortado")
  } yield {
    val calificacion = "\"userId\":(\\d+),\"rating\":([0-9.]+),\"timestamp\":(\\d+)".r
    calificacion.findAllMatchIn(json)
      .map(m => Calificacion(id, m.group(1).toLong, m.group(2).toDouble, m.group(3).toLong))
      .toList
  }

// flatMap: junta las calificaciones de todas las películas en una sola lista
def aplanarTodas(filas: List[(String, String)]): List[Calificacion] =
  filas.flatMap { case (id, json) => aplanarRatings(id, json).getOrElse(Nil) }

aplanarRatings("110447", ratings110447)                        // Right(List(Calificacion(110447, 741, 4.0, 1397236262), Calificacion(110447, 45811, 3.5, 1455251735)))
aplanarRatings("108869", "")                                   // Left("ratings vacío o cortado")
aplanarTodas(List(("110447", ratings110447), ("108869", "")))  // List(Calificacion(110447, 741, 4.0, 1397236262), Calificacion(110447, 45811, 3.5, 1455251735))

// Try: cast y crew tienen campos nulos (profile_path None, gender 0, ...).
// Descarta los objetos sin id y usa "desconocido" si falta el nombre.
case class Persona(id: Long, nombre: String)

def extraerPersonas(json: String): Try[List[Persona]] =
  Try {
    require(estructuraCompleta(json), "JSON vacío o cortado")
    val idRx     = """'id':\s*(\d+)""".r
    val nombreRx = """'name':\s*(?:'([^']*)'|"([^"]*)")""".r
    """\{[^{}]*\}""".r.findAllIn(json).toList.flatMap { objeto =>
      idRx.findFirstMatchIn(objeto).map { m =>
        val nombre = nombreRx.findFirstMatchIn(objeto)
          .flatMap(n => Option(n.group(1)).orElse(Option(n.group(2))))
          .filter(_.nonEmpty).getOrElse("desconocido")
        Persona(m.group(1).toLong, nombre)
      }
    }
  }

extraerPersonas(cast173433)  // Success(List(Persona(1156681, "Jack Beers")))
extraerPersonas("")          // Failure(IllegalArgumentException: requirement failed: JSON vacío o cortado)

// Try: quita los espacios de relleno de title; falla si el texto viene nulo
def normalizarTitulo(texto: String): Try[String] =
  Try(texto.trim)

normalizarTitulo(tituloRelleno100)  // Success("Lock, Stock and Two Smoking Barrels")
normalizarTitulo(null)              // Failure(NullPointerException: ...)
```

## 4. Cómo ejecutarlo

En IntelliJ IDEA:

1. Crear un proyecto Scala con sbt y configurar `scalaVersion := "3.3.8"` y `sbt.version=1.12.15`.
2. Crear el archivo `PruebasReglas.sc` dentro del proyecto.
3. Pegar las funciones y los datos reales definidos en la sección anterior.
4. Ejecutar el worksheet con el botón de IntelliJ.

Los resultados aparecen a la derecha de cada línea. Las entradas válidas e inválidas deben mostrar los valores `Right`, `Left`, `Some`, `None`, `Success` o `Failure` descritos en los comentarios.

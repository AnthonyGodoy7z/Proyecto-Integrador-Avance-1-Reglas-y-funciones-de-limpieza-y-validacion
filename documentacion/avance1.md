# Avance 1 – Reglas y funciones de limpieza y validación (PFR-01 y PFR-02)

Dataset: `pi_movies_complete.csv` (separador `;`, 28 columnas, 3497 registros). Lenguaje: Scala 3.3.x. Los enlaces a código usan el formato `.../blob/<COMMIT>/...#L18-L32`.

## 1. Problemas de calidad del dataset

### 1.1 Problemas identificados por el equipo

Las cifras se contrastaron con el CSV y coinciden (en el problema 5, las filas con `adult` distinto de True/False son 10).

| N.º | Atributo | Tipo de problema | Ejemplo | N.º aprox. de registros | Tratamiento propuesto | Función |
|---|---|---|---|---|---|---|
|  1 | belongs_to_collection | Alta proporción de valores vacíos/nulos | `[]`, `""`, `None` | 3,085 (88.2%) | Validar con `Option`; `[]` o `""` se mapean a `None` | `textoOpcional` |
|  2 | ratings | Violación de la 1FN | `[{"userId":68664,"rating":2.5,"timestamp":...}, ...]` | 3,480 (99.5% de filas con datos) | `flatMap`: 1 fila del CSV se transforma en N filas de calificaciones | `aplanarRatings` |
|  3 | cast / crew | Nulos anidados dentro del JSON | `"profile_path": None`, `"gender": 0` | ~189 registros son `[]`/`None`; muchos objetos con campos faltantes | Filtrar objetos sin `id` válido y usar `"desconocido"` si falta el nombre | `extraerPersonas` |
|  4 | homepage / tagline | Datos faltantes masivos | `""` | homepage: 2,941 (84.1%); tagline: 1,885 (53.9%) | No es un error: `None` y no fallar | `textoOpcional` |
|  5 | adult (y otras) | Desplazamiento de columnas | `True`, `False`, `A mansion perched on a Cycladic rock.` | 10 registros | Si `adult` no es `True` o `False`, fila corrupta (`Either`) | `validarAdult` |

### 1.2 Problemas adicionales encontrados al revisar el dataset

Ids de ejemplo verificados contra el CSV. Los problemas con "—" están identificados y documentados, pero no tienen una función programada (la Parte 1 pide un mínimo de 10 funciones y se eligieron las que cubren el ejemplo del profesor y los cinco problemas de BD-03).

| Columna | Problema | Ejemplo real (id) | Tratamiento propuesto | Función |
|---|---|---|---|---|
|  Todas | Espacios de relleno (el `id` ocupa un campo de 100 caracteres) | 100 | `trim` en cada campo | — |
|  id | Ids no numéricos (el registro quedó partido en dos líneas) | 108869, 109516, 117680 | Rechazar con `Left` | — |
|  id | Ids repetidos: 78 filas duplicadas (62 ids distintos) | 102051, 103851, 104041 | Conservar la primera aparición | `eliminarDuplicados` |
|  budget / revenue | 0 o vacío = dato faltante (budget 2638 filas, revenue 2685); valores menores a 1000 sospechosos | 100010, 100017; budget 250 (114922); revenue 15 (106417) | `None` si es menor a 1000 | `limpiarMonto` |
|  runtime | 0 (104 filas), vacío (16) y más de 300 min (10 filas) | 100287, 101352; 100490 (360), 138394 (464) | `Left` si está fuera de 1 a 300 | — |
|  vote_average | 0 cuando no hay votos (257 filas) | 100287, 101281, 101289 | `None` si `vote_count` = 0 | — |
|  release_date | Vacía o con formato incorrecto (13 casos) | 118013, 124504, 139909 | `Either` con mensaje de error (usa `Try` por dentro) | `validarFecha` |
|  title | Espacios de relleno y posible valor nulo | 100 (título con relleno) | `Try`: quita el relleno y falla si es nulo | `normalizarTitulo` |
|  imdb_id | Vacío o con formato inválido | 118013 | Regex `tt` + 7 u 8 dígitos | — |
|  original_language | Vacío o sin código de 2 letras | 144410 | `None` si no cumple `[a-z]{2}` | — |
|  status | Texto cortado: "Post Pro" (5), "In Produ" (1); vacíos (12) | 106136, 138122; vacío: 103751 | Reparar al valor completo o `None` | `normalizarStatus` |
|  overview | Vacío (75 filas) y cortado: 138 filas miden exactamente 747 caracteres (156 con 740 o más) | 101352, 103301; 100272, 100830 | `Left` si está vacío o truncado | — |
|  genres, production_*, spoken_languages, belongs_to_collection, cast, crew, keywords | JSON cortado a mitad de objeto (29, 1, 35, 43, 73, 37, 3 y 1 filas respectivamente) y comillas simples estilo Python | 100089, 101006, 105833, 105077, 100042 | Verificar estructura completa antes de leer | `estructuraCompleta` |
|  ratings | Una lista o un solo objeto suelto (503 filas); ratings vacíos (7) | 100183, 100257, 100490 | Unificar y validar rango 0.5 a 5.0 | — |

## 2. Reglas de limpieza y validación

10 funciones, cada una para un problema distinto, todas puras (sin `println`, sin `var` y sin estado externo). Usan `Option` (3 funciones), `Either` (3) y `Try` (2); tres trabajan sobre columnas JSON (`estructuraCompleta`, `aplanarRatings`, `extraerPersonas`). Los modelos (`Calificacion`, `Persona`, `Fila`, `ResultadoRegla`) están en `models/Modelos.scala`.

#### `validarFecha`

| Columna | Regla | Tipo de error | Tipo usado y por qué | Función | Tratamiento |
|---|---|---|---|---|---|
| release_date | Formato yyyy-MM-dd y fecha real | Formato incorrecto o vacío (13 casos) | **Either**: conserva el mensaje del error para saber por qué se descarta la fila (Left) | [`Validaciones.scala` L12–L14](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/utils/Validaciones.scala#L12-L14) | Left: la fecha queda como NULL y se registra el motivo |

#### `limpiarMonto`

| Columna | Regla | Tipo de error | Tipo usado y por qué | Función | Tratamiento |
|---|---|---|---|---|---|
| budget, revenue | Entero mayor o igual a 1000; 0, vacío o menor a 1000 significa dato faltante | Dato faltante (0 en 2,638 filas de budget y 2,685 de revenue) y valores absurdos | **Option**: el 0 no es un error sino un dato que falta: solo hay valor (Some) o no lo hay (None) | [`Validaciones.scala` L16–L18](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/utils/Validaciones.scala#L16-L18) | None: se guarda como NULL (el 0 no se trata como valor válido) |

#### `normalizarTitulo`

| Columna | Regla | Tipo de error | Tipo usado y por qué | Función | Tratamiento |
|---|---|---|---|---|---|
| title | Sin espacios de relleno y no nulo | Espacios de relleno (todas las filas) y texto nulo | **Try**: trim lanza una excepción si el texto es null; Try la atrapa y devuelve Failure sin que el programa se caiga | [`Validaciones.scala` L20–L22](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/utils/Validaciones.scala#L20-L22) | Success: título limpio; Failure: descartar o registrar la fila |

#### `textoOpcional`

| Columna | Regla | Tipo de error | Tipo usado y por qué | Función | Tratamiento |
|---|---|---|---|---|---|
| belongs_to_collection, homepage, tagline | "", "[]" y "None" significan sin dato | Vacíos masivos: 3,085 (88.2%), 2,941 (84.1%) y 1,885 (53.9%) | **Option**: el vacío no es un error: el dato es opcional y solo importa si hay valor o no | [`Validaciones.scala` L24–L26](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/utils/Validaciones.scala#L24-L26) | None: se guarda como NULL y la fila no se descarta |

#### `normalizarStatus`

| Columna | Regla | Tipo de error | Tipo usado y por qué | Función | Tratamiento |
|---|---|---|---|---|---|
| status | Released, Rumored, Planned, Canceled, Post Production o In Production | Texto cortado ("Post Pro", "In Produ") y vacíos (12) | **Option**: si el valor no se puede reparar no hay valor; no hace falta un mensaje de error | [`Validaciones.scala` L28–L38](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/utils/Validaciones.scala#L28-L38) | Corregir al valor completo; vacío: NULL |

#### `validarAdult`

| Columna | Regla | Tipo de error | Tipo usado y por qué | Función | Tratamiento |
|---|---|---|---|---|---|
| adult | Solo "True" o "False" | Desplazamiento de columnas: texto de otra columna dentro de adult (10 filas) | **Either**: se necesita el motivo para registrar la fila corrupta en un log | [`Validaciones.scala` L40–L46](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/utils/Validaciones.scala#L40-L46) | Left: descartar la fila y registrarla |

#### `eliminarDuplicados`

| Columna | Regla | Tipo de error | Tipo usado y por qué | Función | Tratamiento |
|---|---|---|---|---|---|
| id | Cada id aparece una sola vez | Ids repetidos (78 filas duplicadas, 62 ids distintos) | **Ninguno (List con distinctBy)**: no hay error posible: solo se descartan las repetidas | [`Validaciones.scala` L48–L50](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/utils/Validaciones.scala#L48-L50) | Conservar la primera aparición |

#### `estructuraCompleta`

| Columna | Regla | Tipo de error | Tipo usado y por qué | Función | Tratamiento |
|---|---|---|---|---|---|
| genres, production_*, spoken_languages, belongs_to_collection, cast, crew, ratings (JSON) | Cantidad de [ igual a ] y de { igual a } | JSON cortado a mitad de objeto (por ejemplo 29 filas en genres, 43 en spoken_languages, 37 en cast) | **Boolean (columnas JSON)**: solo responde sí o no; las reglas de JSON la usan para decidir si leen la columna | [`Validaciones.scala` L52–L59](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/utils/Validaciones.scala#L52-L59) | Si es false no se lee el JSON |

#### `aplanarRatings`

| Columna | Regla | Tipo de error | Tipo usado y por qué | Función | Tratamiento |
|---|---|---|---|---|---|
| ratings (JSON) | Cada objeto del JSON se convierte en una fila (Calificacion) | Viola la 1FN: 3,480 filas con N calificaciones anidadas; JSON vacío o cortado | **Either**: puede fallar (id inválido o JSON cortado) y se quiere conservar el motivo | [`Validaciones.scala` L61–L70](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/utils/Validaciones.scala#L61-L70) | Right: N filas de calificaciones; Left: registrar |

#### `extraerPersonas`

| Columna | Regla | Tipo de error | Tipo usado y por qué | Función | Tratamiento |
|---|---|---|---|---|---|
| cast, crew (JSON) | Cada objeto debe tener id válido; si falta el nombre se usa "desconocido" | Campos nulos anidados (profile_path None, gender 0) y JSON vacío o cortado | **Try**: un JSON vacío o cortado lanza una excepción (require); Try la convierte en Failure | [`Validaciones.scala` L72–L88](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/utils/Validaciones.scala#L72-L88) | Descartar objetos sin id; "desconocido" si falta el nombre |

## 3. Pruebas de las reglas

Cada función se probó con una entrada válida y una inválida tomadas del CSV, en el worksheet [`pruebas/PruebasReglas.sc` L28–L71](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/pruebas/PruebasReglas.sc#L28-L71). Los resultados de abajo se copiaron de la ejecución.

| Función | Entrada | Tipo | Resultado |
|---|---|---|---|
| `validarFecha` | `validarFecha("1998-03-05")` | válida | `Right(1998-03-05)` |
| `validarFecha` | `validarFecha("05/03/1998")` | inválida | `Left("Fecha inválida: '05/03/1998'")` |
| `validarFecha` | `validarFecha("")` | inválida | `Left("Fecha inválida: ''")` |
| `limpiarMonto` | `limpiarMonto(" 1350000 ")` | válida | `Some(1350000)` |
| `limpiarMonto` | `limpiarMonto("0")` | inválida | `None` |
| `limpiarMonto` | `limpiarMonto("250")` | inválida | `None` |
| `normalizarTitulo` | `normalizarTitulo(tituloRelleno100)` | válida | `Success("Lock, Stock and Two Smoking Barrels")` |
| `normalizarTitulo` | `normalizarTitulo(null)` | inválida | `Failure(NullPointerException: ...)` |
| `textoOpcional` | `textoOpcional(homepage100)` | válida | `Some("http://www.universalstudiosentertainment.com/lock-stock")` |
| `textoOpcional` | `textoOpcional(celdaVacia100)` | inválida | `None` |
| `normalizarStatus` | `normalizarStatus("Released")` | válida | `Some("Released")` |
| `normalizarStatus` | `normalizarStatus("Post Pro")` | válida | `Some("Post Production")` |
| `normalizarStatus` | `normalizarStatus("")` | inválida | `None` |
| `validarAdult` | `validarAdult("False")` | válida | `Right(false)` |
| `validarAdult` | `validarAdult("True")` | válida | `Right(true)` |
| `validarAdult` | `validarAdult(adultPartido108869)` | inválida | `Left("adult inválido (columnas desplazadas): 'It turns out that Julian pulle'")` |
| `eliminarDuplicados` | `eliminarDuplicados(List(("102051", "Unicorn City"), ("100", "Lock, Stock and Two Smoking Barrels")))(_._1)` | válida | `List(("102051", "Unicorn City"), ("100", "Lock, Stock and Two Smoking Barrels"))` |
| `eliminarDuplicados` | `eliminarDuplicados(List(("102051", "Unicorn City"), ("102051", "Unicorn City")))(_._1)` | inválida | `List(("102051", "Unicorn City"))` |
| `estructuraCompleta` | `estructuraCompleta(generos100)` | válida | `true` |
| `estructuraCompleta` | `estructuraCompleta(generosCortado100089)` | inválida | `false` |
| `aplanarRatings` | `aplanarRatings("110447", ratings110447)` | válida | `Right(List(Calificacion(110447, 741, 4.0, 1397236262), Calificacion(110447, 45811, 3.5, 1455251735)))` |
| `aplanarRatings` | `aplanarRatings("108869", "")` | inválida | `Left("ratings vacío o cortado")` |
| `extraerPersonas` | `extraerPersonas(cast173433)` | válida | `Success(List(Persona(1156681, "Jack Beers")))` |
| `extraerPersonas` | `extraerPersonas("")` | inválida | `Failure(IllegalArgumentException: requirement failed: JSON vacío o cortado)` |

Significado de los valores del worksheet: `tituloRelleno100` = título del id 100 con relleno; `celdaVacia100` = belongs_to_collection vacío (id 100); `homepage100` = homepage del id 100; `adultPartido108869` = texto del overview dentro de adult (registro partido 108869); `generos100` = genres del id 100; `generosCortado100089` = genres cortado (id 100089); `ratings110447` = ratings del id 110447; `cast173433` = cast del id 173433 (con profile_path None).

## 4. Colección de prueba

16 registros copiados de `pi_movies_complete.csv`: 5 correctos o casi correctos y 11 con los problemas de calidad encontrados. Están en el código ([`ColeccionPrueba.scala` L1–L219](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/pruebas/ColeccionPrueba.scala#L1-L219)) y también en `data/muestra_pi_movies.csv` (la muestra, sin el CSV completo). El título se copia con su relleno de espacios original.

| Id | Título | Qué incluye |
|---|---|---|
| 173865 | Esa ja Vesa – auringonlaskun ratsastajat | Fila correcta (homepage vacío, es opcional) |
| 163042 | Orange Love | Fila correcta |
| 131822 | Kuningas Litmanen | Fila correcta |
| 117618 | The Guest House | Fila correcta |
| 164753 | Pumping Iron II: The Women | belongs_to_collection con dato; budget en 0 |
| 114922 | Scrambled Beer | budget en 250 (valor absurdo) |
| 173433 | Holes in My Shoes | release_date vacío, budget en 0, cast con profile_path None y gender 0 |
| 118013 | Endeavour | release_date vacío, budget en 0, cast vacío "[]" |
| 106136 | From Above | status cortado ("Post Pro"), budget en 0 |
| 103751 | Täällä Pohjantähden alla II | status vacío, budget en 0, belongs_to_collection con dato |
| 176037 (2 filas) | Supermarket | id repetido (aparece 2 veces), budget en 0 |
| 25843 | Karas: The Prophecy | genres cortado a mitad de objeto, budget en 0 |
| 169158 | Standoff | adult en "True" (válido), budget en 0 |
| 108869 | (sin título) | registro partido: línea principal casi vacía (sin título, fecha, status, cast ni ratings) |
| 1963-07-31 | (sin título) | línea suelta del mismo registro partido: columnas desplazadas (el overview quedó en adult y los ratings en status) |

## 5. Aplicación con funciones de orden superior

La aplicación está en `pruebas/Aplicacion.scala` (se ejecuta con `sbt run`) y las funciones de apoyo en `utils/Resumen.scala`.

| Función de orden superior | Tipo de función | Para qué sirve | Código |
|---|---|---|---|
| `partition` dentro de `evaluar` | nombrada (`evaluar`) | separa la colección en filas válidas e inválidas según una regla y cuenta cada grupo | [`Resumen.scala` L10–L15](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/utils/Resumen.scala#L10-L15) |
| `filterNot` + `map` dentro de `idsInvalidos` | nombrada (`idsInvalidos`) | obtiene los ids de las filas que no cumplen una regla | [`Resumen.scala` L17–L19](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/utils/Resumen.scala#L17-L19) |
| `foldLeft` dentro de `totales` | nombrada (`totales`) | suma los válidos y los inválidos de todas las reglas en un solo resultado | [`Resumen.scala` L21–L26](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/utils/Resumen.scala#L21-L26) |
| `map` sobre `reglas` | anónima (`{ case (nombre, regla) => ... }`) | aplica `evaluar` a cada regla y obtiene un `ResultadoRegla` por regla | [`Aplicacion.scala` L38–L39](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/pruebas/Aplicacion.scala#L38-L39) |
| funciones `f => ...` de la lista `reglas` | anónimas | cada una es una regla `Fila => Boolean` que llama a una función de `Validaciones` | [`Aplicacion.scala` L24–L35](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/pruebas/Aplicacion.scala#L24-L35) |
| `fechaValida` y `statusValido` | nombradas | las mismas reglas escritas como funciones con nombre, para comparar con las anónimas | [`Aplicacion.scala` L13–L14](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/pruebas/Aplicacion.scala#L13-L14) |
| `formatear` + `map` + `foreach` | nombrada + `foreach` | da formato a cada línea de la tabla y la imprime | [`Aplicacion.scala` L17–L18](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/pruebas/Aplicacion.scala#L17-L18) |
| `filter` + `map` + `foreach` | anónimas | muestra solo las reglas que tienen ids inválidos | [`Aplicacion.scala` L57–L61](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/pruebas/Aplicacion.scala#L57-L61) |
| `flatMap` | anónima | convierte 1 fila con N calificaciones o personas en N elementos (1FN) | [`Aplicacion.scala` L64–L65](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/pruebas/Aplicacion.scala#L64-L65) |
| `filter` + `map` | nombrada (`fechaValida`) + anónima | títulos limpios de las filas con fecha válida | [`Aplicacion.scala` L70](https://github.com/<ORGANIZACION>/<REPOSITORIO>/blob/<COMMIT>/src/main/scala/pruebas/Aplicacion.scala#L70-L70) |

No se usa ningún `for` ni `while`. Los `println` están solo en `pruebas/Aplicacion.scala`, nunca dentro de las reglas.

## 6. Resultados por regla

| Regla | Válidos | Inválidos | Total |
|---|---|---|---|
| `validarFecha(releaseDate)` | 12 | 4 | 16 |
| `limpiarMonto(budget)` | 4 | 12 | 16 |
| `normalizarTitulo(title)` | 14 | 2 | 16 |
| `textoOpcional(belongsToCollection)` | 4 | 12 | 16 |
| `textoOpcional(homepage)` | 6 | 10 | 16 |
| `normalizarStatus(status)` | 13 | 3 | 16 |
| `validarAdult(adult)` | 15 | 1 | 16 |
| `estructuraCompleta(genres)` | 15 | 1 | 16 |
| `aplanarRatings(ratings)` | 14 | 2 | 16 |
| `extraerPersonas(cast)` | 14 | 2 | 16 |
| `eliminarDuplicados(id)` | 15 | 1 | 16 |

Criterio de "válido": `validarFecha` y `validarAdult` devuelven `Right`; `limpiarMonto`, `textoOpcional` y `normalizarStatus` devuelven `Some` (con dato); `normalizarTitulo` devuelve `Success` con texto no vacío; `estructuraCompleta` devuelve `true`; `aplanarRatings` devuelve `Right`; `extraerPersonas` devuelve `Success`; en `eliminarDuplicados`, válidos son las filas únicas e inválidos las repetidas.

Salida completa del programa (`sbt run`):

```text
Colección de prueba: 16 registros

Regla                               Válidos  Inválidos   Total
validarFecha(releaseDate)                12          4      16
limpiarMonto(budget)                      4         12      16
normalizarTitulo(title)                  14          2      16
textoOpcional(belongsToCollection)        4         12      16
textoOpcional(homepage)                   6         10      16
normalizarStatus(status)                 13          3      16
validarAdult(adult)                      15          1      16
estructuraCompleta(genres)               15          1      16
aplanarRatings(ratings)                  14          2      16
extraerPersonas(cast)                    14          2      16
eliminarDuplicados(id)                   15          1      16

Suma de verificaciones: 126 válidas, 50 inválidas

Ids que no cumplen cada regla:
  validarFecha(releaseDate) -> 173433, 118013, 108869, 1963-07-31
  limpiarMonto(budget) -> 164753, 114922, 173433, 118013, 106136, 103751, 176037, 176037, 25843, 169158, 108869, 1963-07-31
  normalizarTitulo(title) -> 108869, 1963-07-31
  textoOpcional(belongsToCollection) -> 173865, 163042, 131822, 117618, 114922, 173433, 118013, 106136, 176037, 176037, 169158, 108869
  textoOpcional(homepage) -> 173865, 131822, 164753, 114922, 173433, 118013, 103751, 176037, 176037, 108869
  normalizarStatus(status) -> 103751, 108869, 1963-07-31
  validarAdult(adult) -> 1963-07-31
  estructuraCompleta(genres) -> 25843
  aplanarRatings(ratings) -> 108869, 1963-07-31
  extraerPersonas(cast) -> 108869, 1963-07-31

Calificaciones aplanadas (1FN): 39
Personas extraídas de cast: 38

Títulos de filas con fecha válida: Esa ja Vesa – auringonlaskun ratsastajat | Orange Love | Kuningas Litmanen ...
```


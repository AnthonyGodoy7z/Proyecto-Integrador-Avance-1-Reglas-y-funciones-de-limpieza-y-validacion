import utils.Validaciones.*
import models.*

// =============================================================================
// DATOS REALES DEL CSV (entradas de los ejemplos)
// =============================================================================
// Celdas copiadas tal cual del CSV (el id de la película va en el nombre).
val tituloRelleno100 = """Lock, Stock and Two Smoking Barrels                                     """
val celdaVacia100 = """                                                                                                                                                               """
val homepage100 = """http://www.universalstudiosentertainment.com/lock-stock"""
val adultPartido108869 = """It turns out that Julian pulled off a real estate scam and took off with the money. Carrie is obsessed with her brother. Her jealousy of Lily pushes her to discover the shady land deal for herself and she does everything she can to wreck their marriage."""
val generos100 = """[{'id': 35, 'name': 'Comedy'}, {'id': 80, 'name': 'Crime'}]"""
val generosCortado100089 = """[{'id': 12, 'name': 'Adventure'}, {'id': 27, 'name': 'Horror'}, {'id': 28, 'name': 'Action'}, {'id': 53, 'name': 'Thriller'}, {'id': 878, 'name': 'Science Fiction'}"""
val ratings110447 = """[{"userId":741,"rating":4.0,"timestamp":1397236262},{"userId":45811,"rating":3.5,"timestamp":1455251735}]"""
val cast173433 = """[{'cast_id': 1, 'character': '', 'credit_id': '52fe4d32c3a36847f82540a1', 'gender': 0, 'id': 1156681, 'name': 'Jack Beers', 'order': 0, 'profile_path': None}]"""

// =============================================================================
// EJEMPLOS POR FUNCIÓN
// =============================================================================

// Either: valida release_date (yyyy-MM-dd) y conserva el mensaje de error
validarFecha("1998-03-05")  // Right(1998-03-05)
validarFecha("05/03/1998")  // Left("Fecha inválida: '05/03/1998'")
validarFecha("")            // Left("Fecha inválida: ''")

// Option: budget y revenue; 0, vacío o menor a 1000 significa dato faltante
limpiarMonto(" 1350000 ")  // Some(1350000)
limpiarMonto("0")          // None
limpiarMonto("250")        // None

// Try: quita los espacios de relleno de title; falla si el texto viene nulo
normalizarTitulo(tituloRelleno100)  // Success("Lock, Stock and Two Smoking Barrels")
normalizarTitulo(null)              // Failure(NullPointerException: ...)

// Option: belongs_to_collection, homepage y tagline; "", "[]" o "None" significa sin dato
textoOpcional(homepage100)    // Some("http://www.universalstudiosentertainment.com/lock-stock")
textoOpcional(celdaVacia100)  // None

// Option: status; repara los valores cortados ("Post Pro", "In Produ") y descarta los vacíos
normalizarStatus("Released")  // Some("Released")
normalizarStatus("Post Pro")  // Some("Post Production")
normalizarStatus("")          // None

// Either: adult solo puede ser "True" o "False"; otro texto indica una fila desplazada
validarAdult("False")             // Right(false)
validarAdult("True")              // Right(true)
validarAdult(adultPartido108869)  // Left("adult inválido (columnas desplazadas): 'It turns out that Julian pulle'")

// Colecciones: conserva solo la primera fila de cada id repetido
eliminarDuplicados(List(("102051", "Unicorn City"), ("100", "Lock, Stock and Two Smoking Barrels")))(_._1)  // List(("102051", "Unicorn City"), ("100", "Lock, Stock and Two Smoking Barrels"))
eliminarDuplicados(List(("102051", "Unicorn City"), ("102051", "Unicorn City")))(_._1)                      // List(("102051", "Unicorn City"))

// Columnas JSON: la estructura está completa si [ ] y { } están balanceados.
// Un JSON cortado a mitad de objeto deja un corchete o llave sin cerrar.
estructuraCompleta(generos100)            // true
estructuraCompleta(generosCortado100089)  // false

// Either: ratings viola la 1FN; convierte 1 fila con N calificaciones en N filas
aplanarRatings("110447", ratings110447)  // Right(List(Calificacion(110447, 741, 4.0, 1397236262), Calificacion(110447, 45811, 3.5, 1455251735)))
aplanarRatings("108869", "")             // Left("ratings vacío o cortado")

// Try: cast y crew tienen campos nulos (profile_path None, gender 0, ...).
// Descarta los objetos sin id y usa "desconocido" si falta el nombre.
extraerPersonas(cast173433)  // Success(List(Persona(1156681, "Jack Beers")))
extraerPersonas("")          // Failure(IllegalArgumentException: requirement failed: JSON vacío o cortado)

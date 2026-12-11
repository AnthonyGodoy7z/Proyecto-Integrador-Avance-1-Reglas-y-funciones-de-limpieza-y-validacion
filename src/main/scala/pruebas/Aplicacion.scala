import models.*
import utils.Resumen.*
import utils.Validaciones.*

// ---------------------------------------------------------------------------
// PFR-02: aplica las reglas de la Parte 1 a la colección de prueba usando
// funciones de orden superior (map, filter, partition, flatMap, foldLeft),
// sin bucles for ni while.
// Aquí sí se permite println: este archivo no es una regla de limpieza.
// ---------------------------------------------------------------------------

// Funciones NOMBRADAS: cada una es una regla Fila => Boolean (true = la fila cumple)
def fechaValida(f: Fila): Boolean = validarFecha(f.releaseDate).isRight
def statusValido(f: Fila): Boolean = normalizarStatus(f.status).isDefined

// Función nombrada: da formato a una línea de la tabla de resultados
def formatear(r: ResultadoRegla): String =
  f"${r.regla}%-34s ${r.validos}%8d ${r.invalidos}%10d ${r.total}%7d"

@main def ejecutarColeccion(): Unit = {
  val coleccion: List[Fila] = ColeccionPrueba.filas

  // Cada regla es un par (nombre, función). Las que usan "f => ..." son funciones ANÓNIMAS.
  val reglas: List[(String, Fila => Boolean)] = List(
    ("validarFecha(releaseDate)",          fechaValida),                                           // nombrada
    ("limpiarMonto(budget)",               f => limpiarMonto(f.budget).isDefined),                 // anónima
    ("normalizarTitulo(title)",            f => normalizarTitulo(f.title).toOption.exists(_.nonEmpty)),
    ("textoOpcional(belongsToCollection)", f => textoOpcional(f.belongsToCollection).isDefined),
    ("textoOpcional(homepage)",            f => textoOpcional(f.homepage).isDefined),
    ("normalizarStatus(status)",           statusValido),                                          // nombrada
    ("validarAdult(adult)",                f => validarAdult(f.adult).isRight),
    ("estructuraCompleta(genres)",         f => estructuraCompleta(f.genres)),
    ("aplanarRatings(ratings)",            f => aplanarRatings(f.id, f.ratings).isRight),
    ("extraerPersonas(cast)",              f => extraerPersonas(f.cast).isSuccess)
  )

  // map: aplica evaluar a cada regla y obtiene un ResultadoRegla por regla
  val porRegla: List[ResultadoRegla] =
    reglas.map { case (nombre, regla) => evaluar(nombre, coleccion)(regla) }

  // eliminarDuplicados no es un predicado por fila: válidos = filas únicas
  val sinDuplicados = eliminarDuplicados(coleccion)(_.id)
  val duplicados = ResultadoRegla("eliminarDuplicados(id)", sinDuplicados.length,
    coleccion.length - sinDuplicados.length)

  val resultados = porRegla :+ duplicados

  println(s"Colección de prueba: ${coleccion.length} registros\n")
  println(f"${"Regla"}%-34s ${"Válidos"}%8s ${"Inválidos"}%10s ${"Total"}%7s")
  resultados.map(formatear).foreach(println)

  // foldLeft: suma de válidos e inválidos de todas las reglas
  val (sumaValidos, sumaInvalidos) = totales(resultados)
  println(s"\nSuma de verificaciones: $sumaValidos válidas, $sumaInvalidos inválidas")

  // filterNot + map: qué ids fallan en cada regla
  println("\nIds que no cumplen cada regla:")
  reglas
    .map { case (nombre, regla) => (nombre, idsInvalidos(coleccion)(regla)) }
    .filter { case (_, ids) => ids.nonEmpty }
    .foreach { case (nombre, ids) => println(s"  $nombre -> ${ids.mkString(", ")}") }

  // flatMap: una fila con N calificaciones o personas se convierte en N elementos
  val calificaciones = coleccion.flatMap(f => aplanarRatings(f.id, f.ratings).getOrElse(Nil))
  val personas       = coleccion.flatMap(f => extraerPersonas(f.cast).getOrElse(Nil))
  println(s"\nCalificaciones aplanadas (1FN): ${calificaciones.length}")
  println(s"Personas extraídas de cast: ${personas.length}")

  // map + filter: títulos limpios (sin relleno) de las filas con fecha válida
  val titulos = coleccion.filter(fechaValida).map(f => normalizarTitulo(f.title).getOrElse(""))
  println(s"\nTítulos de filas con fecha válida: ${titulos.take(3).mkString(" | ")} ...")
}

package utils

import models.*

/** Funciones de orden superior para aplicar las reglas a una colección (PFR-02).
  * Son puras: no imprimen; el programa principal (pruebas/Aplicacion.scala) muestra los resultados.
  */
object Resumen {

  // Función nombrada: separa la colección en válidas e inválidas con partition
  // y cuenta cuántas hay de cada tipo. La regla llega como parámetro (Fila => Boolean).
  def evaluar(nombre: String, filas: List[Fila])(esValida: Fila => Boolean): ResultadoRegla = {
    val (validas, invalidas) = filas.partition(esValida)
    ResultadoRegla(nombre, validas.length, invalidas.length)
  }

  // Función nombrada: ids de las filas que NO cumplen la regla (filterNot + map)
  def idsInvalidos(filas: List[Fila])(esValida: Fila => Boolean): List[String] =
    filas.filterNot(esValida).map(_.id.trim)

  // Función nombrada: suma los válidos y los inválidos de todas las reglas con foldLeft
  def totales(resultados: List[ResultadoRegla]): (Int, Int) =
    resultados.foldLeft((0, 0)) { case ((validos, invalidos), r) =>
      (validos + r.validos, invalidos + r.invalidos)
    }
}

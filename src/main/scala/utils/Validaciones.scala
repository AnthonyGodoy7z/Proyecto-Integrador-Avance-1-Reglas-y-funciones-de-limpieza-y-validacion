package utils

import java.time.LocalDate
import models.*
import scala.util.{Failure, Success, Try}

/** Reglas de limpieza y validación para pi_movies_complete.csv (PFR-01).
  * Todas las funciones son puras: no imprimen y no usan variables externas.
  */
object Validaciones {

  // Either: valida release_date (yyyy-MM-dd) y conserva el mensaje de error
  def validarFecha(s: String): Either[String, LocalDate] =
    Try(LocalDate.parse(s.trim)).toEither.left.map(_ => s"Fecha inválida: '$s'")

  // Option: budget y revenue; 0, vacío o menor a 1000 significa dato faltante
  def limpiarMonto(s: String): Option[Long] =
    s.trim.toLongOption.filter(_ >= 1000)

  // Try: quita los espacios de relleno de title; falla si el texto viene nulo
  def normalizarTitulo(s: String): Try[String] =
    Try(s.trim)

  // Option: belongs_to_collection, homepage y tagline; "", "[]" o "None" significa sin dato
  def textoOpcional(s: String): Option[String] =
    Option(s).map(_.trim).filterNot(valor => Set("", "[]", "None").contains(valor))

  // Option: status; repara los valores cortados ("Post Pro", "In Produ") y descarta los vacíos
  def normalizarStatus(s: String): Option[String] =
    s.trim match {
      case "Released"                     => Some("Released")
      case "Rumored"                      => Some("Rumored")
      case "Planned"                      => Some("Planned")
      case "Canceled"                     => Some("Canceled")
      case "Post Pro" | "Post Production" => Some("Post Production")
      case "In Produ" | "In Production"   => Some("In Production")
      case _                              => None
    }

  // Either: adult solo puede ser "True" o "False"; otro texto indica una fila desplazada
  def validarAdult(s: String): Either[String, Boolean] =
    s.trim match {
      case "True"  => Right(true)
      case "False" => Right(false)
      case otro    => Left(s"adult inválido (columnas desplazadas): '${otro.take(30)}'")
    }

  // Colecciones: conserva solo la primera fila de cada id repetido
  def eliminarDuplicados[A](filas: List[A])(idDe: A => String): List[A] =
    filas.distinctBy(fila => idDe(fila).trim)

  // Columnas JSON: la estructura está completa si [ ] y { } están balanceados.
  // Un JSON cortado a mitad de objeto deja un corchete o llave sin cerrar.
  def estructuraCompleta(s: String): Boolean = {
    val json = s.trim
    json.nonEmpty &&
      json.count(_ == '[') == json.count(_ == ']') &&
      json.count(_ == '{') == json.count(_ == '}')
  }

  // Either: ratings viola la 1FN; convierte 1 fila con N calificaciones en N filas
  def aplanarRatings(idPelicula: String, json: String): Either[String, List[Calificacion]] =
    idPelicula.trim.toLongOption.toRight(s"id inválido: '$idPelicula'").flatMap { id =>
      Either.cond(estructuraCompleta(json), (), "ratings vacío o cortado").map { _ =>
        val calificacion = "\"userId\":(\\d+),\"rating\":([0-9.]+),\"timestamp\":(\\d+)".r
        calificacion.findAllMatchIn(json)
          .map(m => Calificacion(id, m.group(1).toLong, m.group(2).toDouble, m.group(3).toLong))
          .toList
      }
    }

  // Try: cast y crew tienen campos nulos (profile_path None, gender 0, ...).
  // Descarta los objetos sin id y usa "desconocido" si falta el nombre.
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
}

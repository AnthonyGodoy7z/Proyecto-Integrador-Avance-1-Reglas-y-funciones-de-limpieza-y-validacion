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


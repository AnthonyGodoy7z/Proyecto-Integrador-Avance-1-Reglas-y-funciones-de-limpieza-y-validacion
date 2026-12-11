package models

// Una calificación de un usuario a una película (una fila de la tabla de calificaciones)
case class Calificacion(idPelicula: Long, userId: Long, rating: Double, timestamp: Long)

// Una persona del reparto (cast) o del equipo (crew)
case class Persona(id: Long, nombre: String)

// Un registro de la colección de prueba (solo las columnas que usan las reglas)
case class Fila(
    id: String,
    title: String,
    releaseDate: String,
    budget: String,
    status: String,
    adult: String,
    belongsToCollection: String,
    homepage: String,
    genres: String,
    cast: String,
    ratings: String
)

// Resultado de aplicar una regla a la colección
case class ResultadoRegla(regla: String, validos: Int, invalidos: Int) {
  def total: Int = validos + invalidos
}

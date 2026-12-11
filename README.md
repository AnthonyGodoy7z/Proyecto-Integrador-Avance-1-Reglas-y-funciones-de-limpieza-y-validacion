# Proyecto Integrador: Reglas de limpieza y validación de películas

## 1. Proyecto

Proyecto integrador de Programación Funcional y Reactiva, trabaja con el dataset `pi_movies_complete.csv` (28 columnas y 3,497 registros de películas; separador `;`). El programa define reglas de limpieza y validación como funciones puras en Scala, con manejo de errores (`Option`, `Either` y `Try`), y las aplica sobre una colección de prueba con funciones de orden superior (`map`, `filter`, `partition`, `flatMap`, `foldLeft`), mostrando cuántos registros son válidos e inválidos por regla.

## 2. Integrantes

| Nombre | Usuario de GitHub | Rol |
|---|---|---|
| Anthony Godoy | AnthonyGodoy7z | Armador de parte del codigo y estructura del github |
| Luis Castillo | luiscasti132 | Lider del grupo supervisando que todo funcione |
| Bryan Tacuri | BryanSandia | Armador de parte del codigo y estructura del github |

## 3. Estructura del repositorio

```text
proyecto-integrador/
├── data/
│   └── muestra_pi_movies.csv      (16 filas reales usadas en la colección de prueba)
├── documentacion/
│   └── avance1.md                 (documentación del Avance 1)
├── src/main/scala/
│   ├── models/Modelos.scala       (case class: Calificacion, Persona, Fila, ResultadoRegla)
│   ├── utils/
│   │   ├── Validaciones.scala     (las 10 reglas de limpieza y validación, puras)
│   │   └── Resumen.scala          (funciones de orden superior para aplicar las reglas)
│   └── pruebas/
│       ├── PruebasReglas.sc       (El worksheet cada regla con una entrada válida y una inválida)
│       ├── ColeccionPrueba.scala  (colección de prueba con registros reales)
│       └── Aplicacion.scala       (programa principal de la Parte 2)
├── build.sbt
└── README.md
```

El archivo de `pi_movies_complete.csv` no se puede subir por el tamaño que tiene

## 4. Cómo ejecutar

Requisitos: JDK Temurin, sbt 1.12.15 y Scala 3.3.8 (se descarga con sbt).

- **Programa (aplicación de las reglas a la colección de prueba):** desde la raíz del proyecto, `sbt run`.
- **Pruebas de las reglas:** abrir `src/main/scala/pruebas/PruebasReglas.sc` en IntelliJ IDEA, seleccionar el módulo del proyecto en la barra del worksheet y ejecutarlo. El resultado de cada llamada aparece a la derecha y debe coincidir con el comentario de la misma línea.
- 
## 5. Documentación por avance

- [Avance 1 (PFR-01 y PFR-02)](documentacion/avance1.md)

## 6. Uso de IA generativa

Se uso claude para ayudarnos y guiarnos en ciertas partes del proyecto que no entendiamos y para resolver ciertas dudas ademas de para organizarnos mejor

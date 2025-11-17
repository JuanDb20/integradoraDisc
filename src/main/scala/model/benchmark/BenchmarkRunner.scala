package model.benchmark

/*
import model.structures.{BTree, Record}
import logic.btree.dataset.{DatasetLoader, KeyGenerator, NumericKeyGenerator, TextKeyTransformer}

/**
* BenchmarkRunner
* ---------------
* Orquestador general de los experimentos del B-Tree.
* Ejecuta:
*   - Pruebas de inserción
*   - Pruebas de búsqueda
* Para distintos valores de t y tipos de clave.
*
* Autor: Juan Diego Balanta
*/

object BenchmarkRunner {

def main(args: Array[String]): Unit = {

  println("========== B-Tree Benchmark Runner ==========")

  // Parámetros configurables:
  val degrees = List(2, 3)              // valores típicos de t para pruebas
  val sampleSizes = List(100, 500)      // puedes agregar más luego
  val datasetPath = "data/netflix_titles.csv"

  // Generadores de clave
  val numericGen = new NumericKeyGenerator()
  val textGen = new TextKeyTransformer()

  // Cargar dataset
  val fullDataset: Vector[Record] = DatasetLoader.loadCSV(datasetPath)
  println(s"Dataset cargado: ${fullDataset.size} registros.")

  // Ejecutar todos los benchmarks
  val results =
    for {
      t <- degrees
      n <- sampleSizes
      subset = fullDataset.take(n)
      (gen, keyType) <- List(
        (numericGen.asInstanceOf[KeyGenerator[Any]], "release_year"),
        (textGen.asInstanceOf[KeyGenerator[Any]], "title")
      )
    } yield {
      println(s"\n>>> Ejecutando benchmark: t=$t, n=$n, keyType=$keyType")

      val benchmark = new DatasetBenchmark(
        t = t,
        keyType = keyType,
        keyGenerator = gen,
        dataset = subset
      )

      val insertResult = benchmark.runInsertionTest()
      val searchResult = benchmark.runSearchTest()

      println(insertResult.summary())
      println(searchResult.summary())

      (insertResult, searchResult)
    }

  // Resumen general
  val flat = results.flatMap { case (a, b) => List(a, b) }

  val avgInsert = flat.map(_.avgInsertTime).sum / flat.size
  val avgSearch = flat.map(_.avgSearchTime).sum / flat.size

  println("\n=========== RESUMEN GLOBAL ===========")
  println(f"Tiempo promedio de inserción: $avgInsert%.4f ms")
  println(f"Tiempo promedio de búsqueda: $avgSearch%.4f ms")
  println("======================================")
}
}

*/
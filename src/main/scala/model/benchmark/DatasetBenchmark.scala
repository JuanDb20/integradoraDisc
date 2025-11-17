package model.benchmark

/*
import model.structures.{BTree, Record}
import logic.btree.dataset.{KeyGenerator}
import model.benchmark.BenchmarkResult

/**
* DatasetBenchmark
* ----------------
* Ejecuta pruebas de inserción y búsqueda para un árbol B configurado
* con cierto grado mínimo (t), tipo de clave y subset del dataset.
*/

class DatasetBenchmark(
                      val t: Int,
                      val keyType: String,
                      val keyGenerator: KeyGenerator[Any],
                      val dataset: Vector[Record]
                    ) {

/** Inserción de n elementos con medición de tiempos. */
def runInsertionTest(): BenchmarkResult = {
  var tree = BTree.empty(t)

  val start = System.nanoTime()

  dataset.foreach { record =>
    val key = keyGenerator.generateKey(record.payload(keyType).asInstanceOf[Any])
    tree = tree.insert(key, record)
  }

  val end = System.nanoTime()
  val elapsedMs = (end - start) / 1e6

  BenchmarkResult(
    testName = "InsertionTest",
    keyType = keyType,
    minDegree = t,
    avgInsertTime = elapsedMs / dataset.size,
    avgSearchTime = 0.0,
    recordsProcessed = dataset.size
  )
}

/** Búsqueda secuencial de cada clave generada. */
def runSearchTest(): BenchmarkResult = {
  var tree = BTree.empty(t)
  val keys = dataset.map(r => keyGenerator.generateKey(r.payload(keyType).asInstanceOf[Any]))

  // Primero insertamos todo (árbol completo)
  dataset.zip(keys).foreach { case (record, key) =>
    tree = tree.insert(key, record)
  }

  val start = System.nanoTime()

  keys.foreach { key =>
    tree.search(key)
  }

  val end = System.nanoTime()
  val elapsedMs = (end - start) / 1e6

  BenchmarkResult(
    testName = "SearchTest",
    keyType = keyType,
    minDegree = t,
    avgInsertTime = 0.0,
    avgSearchTime = elapsedMs / keys.size,
    recordsProcessed = keys.size
  )
}
}

*/
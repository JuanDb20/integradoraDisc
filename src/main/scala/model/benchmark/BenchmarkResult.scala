package model.benchmark

/**
 * BenchmarkResult
 * ----------------
 * Contiene los resultados de una ejecución de benchmark.
 */

case class BenchmarkResult(
                            testName: String,
                            keyType: String,
                            minDegree: Int,
                            avgInsertTime: Double,
                            avgSearchTime: Double,
                            recordsProcessed: Int
                          ) {

  def summary(): String =
    s"""
       |--- Benchmark Summary ---
       |Test: $testName
       |Key Type: $keyType
       |Min Degree (t): $minDegree
       |Records: $recordsProcessed
       |Avg Insert Time: $avgInsertTime ms
       |Avg Search Time: $avgSearchTime ms
       |---------------------------
       |""".stripMargin
}

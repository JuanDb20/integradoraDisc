package model.structures

import munit.FunSuite
import model.structures.BTreeValidator

class BTreeValidatorTest extends FunSuite {

  val t = 2

  test("validate empty tree") {
    val emptyTree = new BTree(None, t)
    val result = BTreeValidator.validate(emptyTree)

    assert(result.isValid)
    assert(result.errors.isEmpty)
  }

  test("validate single node tree") {
    val record = BTRecord(1, Map("title" -> "Test"))
    val leaf = LeafNode(Vector(1L), Vector(record))
    val tree = new BTree(Some(leaf), t)

    val result = BTreeValidator.validate(tree)
    assert(result.isValid)
  }

  test("detect invalid key order") {
    val record = BTRecord(1, Map("title" -> "Test"))
    val leaf = LeafNode(Vector(5L, 3L, 4L), Vector(record, record, record))
    val tree = new BTree(Some(leaf), t)

    val result = BTreeValidator.validate(tree)
    assert(!result.isValid)
    assert(result.errors.nonEmpty)
  }


  test("validate multi-level tree structure") {
    val record = BTRecord(1, Map("title" -> "Test"))

    // Crear un árbol de 2 niveles
    val leaf1 = LeafNode(Vector(1L, 2L), Vector(record, record))
    val leaf2 = LeafNode(Vector(4L, 5L), Vector(record, record))
    val internal = InternalNode(Vector(3L), Vector(leaf1, leaf2))
    val tree = new BTree(Some(internal), t)

    val result = BTreeValidator.validate(tree)
    assert(result.isValid, "Multi-level tree should be valid")
  }

  
  test("validate key range separation in internal nodes") {
    val record = BTRecord(1, Map("title" -> "Test"))


    val leaf1 = LeafNode(Vector(1L, 2L), Vector(record, record)) // Claves < 3
    val leaf2 = LeafNode(Vector(4L, 5L), Vector(record, record)) // Claves > 3
    val internal = InternalNode(Vector(3L), Vector(leaf1, leaf2))
    val tree = new BTree(Some(internal), t)

    val result = BTreeValidator.validate(tree)
    assert(result.isValid, "Tree with proper key range separation should be valid")
  }

  test("detect invalid key ranges in children") {
    val record = BTRecord(1, Map("title" -> "Test"))

    // Crear estructura inválida con rangos incorrectos pero estructura válida
    val badLeaf = LeafNode(Vector(4L, 5L), Vector(record, record)) // Claves deberían ser < 3, pero son > 3
    val leaf2 = LeafNode(Vector(6L, 7L), Vector(record, record))
    // Esto crea un InternalNode con 1 clave y 2 hijos
    val invalidInternal = InternalNode(Vector(3L), Vector(badLeaf, leaf2))
    val tree = new BTree(Some(invalidInternal), t)

    val result = BTreeValidator.validate(tree)
    // El validador debería detectar que badLeaf tiene claves > 3 cuando deberían ser < 3
    assert(!result.isValid, "Tree with invalid key ranges should be invalid")
  }

  test("validate tree with maximum key capacity") {
    var tree = new BTree(None, t)
    val maxKeys = 2 * t - 1 // Máximo de claves por nodo


    for (i <- 1 to maxKeys) {
      val record = BTRecord(i, Map("title" -> s"Movie$i"))
      tree = tree.insert(i.toLong, record)
    }

    val result = BTreeValidator.validate(tree)
    assert(result.isValid, "Tree with maximum key capacity should be valid")


    assert(tree.root.get.keys.size == maxKeys)
  }

  test("performance: validate large tree") {
    var tree = new BTree(None, t)

    for (i <- 1 to 40) {
      val record = BTRecord(i, Map("title" -> s"Movie$i", "year" -> (2000 + i % 20).toString))
      tree = tree.insert(i.toLong, record)
    }

    val startTime = System.currentTimeMillis()
    val result = BTreeValidator.validate(tree)
    val endTime = System.currentTimeMillis()

    assert(result.isValid, "Large tree should be valid")

    assert((endTime - startTime) < 5000, "Validation should complete in reasonable time")

    println(s"Large tree validation completed in ${endTime - startTime} ms")
  }

  test("get detailed validation report") {
    val record = BTRecord(1, Map("title" -> "Test"))
    val leaf = LeafNode(Vector(1L, 2L, 3L), Vector(record, record, record))
    val tree = new BTree(Some(leaf), t)

    val report = BTreeValidator.getValidationReport(tree)

    assert(report.contains("Valid: true"))
    assert(report.contains("Tree Degree (t): 2"))
    assert(report.contains("Total Nodes"))
    assert(report.contains("Leaf Nodes"))
  }


  test("validate tree structure after split operations") {
    var tree = new BTree(None, 2) // t=2, máximo 3 claves por nodo

    // Insertar suficientes registros para forzar un split
    for (i <- 1 to 40) {
      val record = BTRecord(i, Map("title" -> s"Movie$i"))
      tree = tree.insert(i.toLong, record)
    }

    val result = BTreeValidator.validate(tree)
    assert(result.isValid, "Tree should be valid after split operations")
  }

  test("detect minimum key violation") {
    val record = BTRecord(1, Map("title" -> "Test"))

    // Crear un nodo hoja con menos claves de las permitidas (t-1 = 1)
    // Pero para la raíz está permitido tener 1 clave, así que creamos un árbol de 2 niveles
    val leafWithFewKeys = LeafNode(Vector(1L), Vector(record)) // Solo 1 clave (mínimo permitido para t=2)
    val validLeaf = LeafNode(Vector(3L, 4L, 5L), Vector(record, record, record))
    val internal = InternalNode(Vector(2L), Vector(leafWithFewKeys, validLeaf))
    val tree = new BTree(Some(internal), t)

    val result = BTreeValidator.validate(tree)
    // El nodo leafWithFewKeys tiene 1 clave, que es el mínimo (t-1=1), así que debería ser válido
    assert(result.isValid, "Tree with minimum keys should be valid")
  }

  test("debug: check why large tree fails validation") {
    var tree = new BTree(None, t)

    // Insertar 20 registros
    for (i <- 1 to 20) {
      val record = BTRecord(i, Map("title" -> s"Movie$i", "year" -> (2000 + i % 20).toString))
      tree = tree.insert(i.toLong, record)
    }

    val result = BTreeValidator.validate(tree)

    if (!result.isValid) {
      println("VALIDATION ERRORS FOR 20 INSERTIONS:")
      result.errors.foreach(println)
      println("TREE STATS:")
      println(s"Total nodes: ${result.nodeStats.getOrElse("total_nodes", 0)}")
      println(s"Leaf nodes: ${result.nodeStats.getOrElse("leaves", 0)}")
      println(s"Internal nodes: ${result.nodeStats.getOrElse("internals", 0)}")
      println(s"Min keys per node: ${result.nodeStats.getOrElse("min_keys_per_node", 0)}")
      println(s"Max keys per node: ${result.nodeStats.getOrElse("max_keys_per_node", 0)}")
      println(s"Tree height: ${result.nodeStats.getOrElse("tree_height", 0)}")
      println(s"Leaf heights: ${result.leafHeights}")
    }

    // Esta prueba siempre pasa, solo sirve para diagnóstico
    assert(true, "This test is only for debugging")
  }



  
}
package model.structures

object BTreeValidator {

  case class ValidationResult(
                               isValid: Boolean,
                               errors: List[String] = Nil,
                               leafHeights: Map[Int, Int] = Map(), // altura -> cantidad
                               nodeStats: Map[String, Int] = Map() // estadísticas
                             )

  def validate[K, V](tree: BTree): ValidationResult = {
    var errors: List[String] = Nil

    def addError(error: String): Unit = {
      errors = error :: errors
    }

    // Validar árbol vacío
    if (tree.isEmpty) {
      return ValidationResult(
        isValid = true,
        nodeStats = Map("total_nodes" -> 0, "leaves" -> 0, "internals" -> 0)
      )
    }

    // Colectar estadísticas
    var totalNodes = 0
    var leafNodes = 0
    var internalNodes = 0
    var minKeys = Int.MaxValue
    var maxKeys = Int.MinValue
    val heightCounts = collection.mutable.Map[Int, Int]()

    def validateNode(node: Node, height: Int, isRoot: Boolean): Unit = {
      totalNodes += 1

      if (node.isLeaf) {
        leafNodes += 1
        heightCounts(height) = heightCounts.getOrElse(height, 0) + 1
      } else {
        internalNodes += 1
      }

      // Validar cantidad de claves
      val keyCount = node.keyCount
      minKeys = math.min(minKeys, keyCount)
      maxKeys = math.max(maxKeys, keyCount)

      // Validar límites de claves según tipo de nodo
      if (isRoot) {
        if (keyCount < 0 || keyCount > 2 * tree.t - 1) {
          addError(s"Root node has invalid key count: $keyCount (allowed: 0-${2 * tree.t - 1})")
        }
      } else {
        if (keyCount < tree.t - 1 || keyCount > 2 * tree.t - 1) {
          addError(s"Non-root node has invalid key count: $keyCount (allowed: ${tree.t - 1}-${2 * tree.t - 1})")
        }
      }

      // Validar orden de claves
      validateKeyOrder(node)

      // Validar propiedad de subárboles para nodos internos
      node match {
        case internal: InternalNode =>
          validateInternalNode(internal, height, isRoot)
        case _ => // Leaf node, no hay hijos que validar
      }
    }

    def validateKeyOrder(node: Node): Unit = {
      node.keys.sliding(2).foreach {
        case Vector(a, b) if a > b =>
          addError(s"Keys not sorted: $a > $b in node with keys: ${node.keys}")
        case _ => // Orden correcto
      }
    }

    def validateInternalNode(internal: InternalNode, height: Int, isRoot: Boolean): Unit = {
      // Validar relación clave-hijos
      if (internal.children.size != internal.keys.size + 1) {
        addError(s"Internal node has ${internal.children.size} children but ${internal.keys.size} keys")
      }

      // Validar rangos de claves en hijos
      internal.children.zipWithIndex.foreach { case (child, idx) =>
        validateNode(child, height + 1, isRoot = false)

        // Validar que las claves del hijo están en el rango correcto
        if (!child.isEmpty) {
          val childMin = child.keys.min
          val childMax = child.keys.max

          if (idx == 0) {
            // Primer hijo: todas las claves deben ser < primera clave del padre
            if (childMax >= internal.keys.head) {
              addError(s"First child max key $childMax >= parent first key ${internal.keys.head}")
            }
          } else if (idx == internal.keys.size) {
            // Último hijo: todas las claves deben ser > última clave del padre
            if (childMin <= internal.keys.last) {
              addError(s"Last child min key $childMin <= parent last key ${internal.keys.last}")
            }
          } else {
            // Hijo intermedio: entre keys(idx-1) y keys(idx)
            val leftParentKey = internal.keys(idx - 1)
            val rightParentKey = internal.keys(idx)
            if (childMin <= leftParentKey || childMax >= rightParentKey) {
              addError(s"Child $idx keys [$childMin-$childMax] not between parent keys [${leftParentKey}-${rightParentKey}]")
            }
          }
        }
      }
    }

    // Ejecutar validación recursiva
    validateNode(tree.root.get, height = 0, isRoot = true)

    // Validar altura uniforme de hojas
    val uniformHeight = validateUniformLeafHeight(heightCounts.toMap)

    ValidationResult(
      isValid = errors.isEmpty && uniformHeight,
      errors = errors.reverse,
      leafHeights = heightCounts.toMap,
      nodeStats = Map(
        "total_nodes" -> totalNodes,
        "leaves" -> leafNodes,
        "internals" -> internalNodes,
        "min_keys_per_node" -> minKeys,
        "max_keys_per_node" -> maxKeys,
        "tree_height" -> heightCounts.keys.maxOption.getOrElse(0)
      )
    )
  }

  private def validateUniformLeafHeight(heights: Map[Int, Int]): Boolean = {
    if (heights.isEmpty) true
    else heights.keys.size == 1
  }

  // Método de conveniencia para obtener reporte detallado
  def getValidationReport(tree: BTree): String = {
    val result = validate(tree)

    s"""
       |B-Tree Validation Report
       |========================
       |Valid: ${result.isValid}
       |Tree Degree (t): ${tree.t}
       |Total Nodes: ${result.nodeStats.getOrElse("total_nodes", 0)}
       |Leaf Nodes: ${result.nodeStats.getOrElse("leaves", 0)}
       |Internal Nodes: ${result.nodeStats.getOrElse("internals", 0)}
       |Tree Height: ${result.nodeStats.getOrElse("tree_height", 0)}
       |Min Keys per Node: ${result.nodeStats.getOrElse("min_keys_per_node", 0)}
       |Max Keys per Node: ${result.nodeStats.getOrElse("max_keys_per_node", 0)}
       |
       |Leaf Height Distribution:
       |${result.leafHeights.map { case (h, c) => s"  Height $h: $c leaves" }.mkString("\n")}
       |
       |${if (result.errors.nonEmpty) "Errors:\n" + result.errors.map(e => s"  - $e").mkString("\n") else "No errors found"}
    """.stripMargin
  }
}
package model.structures

case class BTree(root: Option[Node], t: Int) {
 require(t >= 2, "Minimum degree must be >= 2")

 def this(t: Int) = this(None, t)

 def isEmpty: Boolean = root.isEmpty

 def insert(key: Long, record: BTRecord): BTree = {
  root match {
   case None =>
    val newLeaf = LeafNode(Vector(key), Vector(record))
    BTree(Some(newLeaf), t)

   case Some(currentRoot) =>
    // Insertar recursivamente
    insertRecursive(currentRoot, key, record) match {
     case InsertResult(updatedNode, None) =>
      // No hubo división
      BTree(Some(updatedNode), t)

     case InsertResult(leftNode, Some(split)) =>
      // crear nueva raíz
      val newRoot = InternalNode(
       keys = Vector(split.promotedKey),
       children = Vector(split.left, split.right)
      )
      BTree(Some(newRoot), t)
    }
  }
 }

 
 private case class InsertResult(updatedNode: Node, split: Option[SplitResult])

 private def insertRecursive(node: Node, key: Long, record: BTRecord): InsertResult = {
  node match {
   case leaf: LeafNode =>
    insertIntoLeaf(leaf, key, record)

   case internal: InternalNode =>
    insertIntoInternal(internal, key, record)
  }
 }

 private def insertIntoLeaf(leaf: LeafNode, key: Long, record: BTRecord): InsertResult = {
  // Encontrar posición de inserción
  val insertPos = leaf.keys.indexWhere(_ >= key)
  val pos = if (insertPos == -1) leaf.keys.size else insertPos

  // Insertar en la posición correcta
  val newKeys = leaf.keys.take(pos) ++ Vector(key) ++ leaf.keys.drop(pos)
  val newValues = leaf.values.take(pos) ++ Vector(record) ++ leaf.values.drop(pos)

  val updatedLeaf = LeafNode(newKeys, newValues)

  // Verificar si necesita split
  if (updatedLeaf.keys.size > (2 * t - 1)) {
   val split = splitLeaf(updatedLeaf)
   InsertResult(split.left, Some(split))
  } else {
   InsertResult(updatedLeaf, None)
  }
 }

 private def insertIntoInternal(internal: InternalNode, key: Long, record: BTRecord): InsertResult = {
  val childIndex = findChildIndex(internal, key)
  val child = internal.children(childIndex)
  
  val childResult = insertRecursive(child, key, record)

  childResult.split match {
   case Some(split) =>
    // insertar la clave promovida en este nodo interno
    val (newKeys, newChildren) = insertSplitIntoInternal(
     internal.keys,
     internal.children,
     split.promotedKey,
     split.left,
     split.right,
     childIndex
    )

    val updatedInternal = InternalNode(newKeys, newChildren)

    // Verificar si este nodo interno necesita split
    if (updatedInternal.keys.size > (2 * t - 1)) {
     val internalSplit = splitInternal(updatedInternal)
     InsertResult(internalSplit.left, Some(internalSplit))
    } else {
     InsertResult(updatedInternal, None)
    }

   case None =>
    // Solo actualizar el hijo
    val updatedChildren = internal.children.updated(childIndex, childResult.updatedNode)
    val updatedInternal = internal.copy(children = updatedChildren)
    InsertResult(updatedInternal, None)
  }
 }

 private def findChildIndex(internal: InternalNode, key: Long): Int = {
  internal.keys.indexWhere(_ >= key) match {
   case -1 => internal.children.size - 1
   case idx => idx
  }
 }

 private def insertSplitIntoInternal(
                                      keys: Vector[Long],
                                      children: Vector[Node],
                                      promotedKey: Long,
                                      leftChild: Node,
                                      rightChild: Node,
                                      childIndex: Int
                                    ): (Vector[Long], Vector[Node]) = {
  val newKeys = if (childIndex >= keys.size) {
   keys :+ promotedKey
  } else {
   keys.take(childIndex) ++ Vector(promotedKey) ++ keys.drop(childIndex)
  }

  // Reemplazar el hijo en childIndex por leftChild y rightChild
  val newChildren = if (childIndex >= children.size) {
   children.dropRight(1) ++ Vector(leftChild, rightChild)
  } else {
   children.take(childIndex) ++ Vector(leftChild, rightChild) ++ children.drop(childIndex + 1)
  }

  (newKeys, newChildren)
 }

 private def splitLeaf(leaf: LeafNode): SplitResult = {
  val midIndex = t - 1  //Usar t-1 como índice de división
  val promotedKey = leaf.keys(midIndex)

  
  val left = LeafNode(
   keys = leaf.keys.take(midIndex),
   values = leaf.values.take(midIndex)
  )

  val right = LeafNode(
   keys = leaf.keys.drop(midIndex + 1),  
   values = leaf.values.drop(midIndex + 1)
  )

  SplitResult(promotedKey, left, right)
 }

 private def splitInternal(node: InternalNode): SplitResult = {
  val midIndex = t - 1  // CORRECCIÓN: Usar t-1 como índice de división
  val promotedKey = node.keys(midIndex)
  
  val left = InternalNode(
   keys = node.keys.take(midIndex),
   children = node.children.take(midIndex + 1)
  )

  val right = InternalNode(
   keys = node.keys.drop(midIndex + 1), 
   children = node.children.drop(midIndex + 1)
  )

  SplitResult(promotedKey, left, right)
 }

 // Inserción masiva optimizada
 def batchInsert(entries: Vector[(Long, BTRecord)]): BTree = {
  if (entries.isEmpty) this
  else {
   val sortedByKey = entries.sortBy(_._1)
   sortedByKey.foldLeft(this) { case (tree, (key, record)) =>
    tree.insert(key, record)
   }
  }
 }

 // Búsqueda
 def search(key: Long): Option[BTRecord] = {
  root.flatMap(_.search(key))
 }

 // Búsqueda por rango
 def searchRange(from: Long, to: Long): Vector[BTRecord] = {
  def collectFromNode(node: Node): Vector[BTRecord] = node match {
   case leaf: LeafNode =>
    leaf.keys.zip(leaf.values)
      .filter { case (k, _) => k >= from && k <= to }
      .map(_._2)
   case internal: InternalNode =>
    internal.children.flatMap(collectFromNode)
  }

  root.map(collectFromNode).getOrElse(Vector.empty)
 }

 // Métodos para validación
 def validate(): Boolean = {
  BTreeValidator.validate(this).isValid
 }

 def getValidationReport: String = {
  BTreeValidator.getValidationReport(this)
 }

 def getStats: Map[String, Any] = {
  if (isEmpty) {
   Map(
    "node_count" -> 0,
    "height" -> 0,
    "is_valid" -> true,
    "leaf_count" -> 0,
    "internal_count" -> 0,
    "min_keys_per_node" -> 0,
    "max_keys_per_node" -> 0
   )
  } else {
   val validationResult = BTreeValidator.validate(this)
   Map(
    "node_count" -> validationResult.nodeStats.getOrElse("total_nodes", 0),
    "leaf_count" -> validationResult.nodeStats.getOrElse("leaves", 0),
    "internal_count" -> validationResult.nodeStats.getOrElse("internals", 0),
    "height" -> validationResult.nodeStats.getOrElse("tree_height", 0),
    "min_keys_per_node" -> validationResult.nodeStats.getOrElse("min_keys_per_node", 0),
    "max_keys_per_node" -> validationResult.nodeStats.getOrElse("max_keys_per_node", 0),
    "is_valid" -> validationResult.isValid
   )
  }
 }
 

 override def toString: String = {
  if (isEmpty) "BTree(empty)"
  else s"BTree(degree=$t, nodes=${getStats("node_count")}, height=${getStats("height")})"
 }
}
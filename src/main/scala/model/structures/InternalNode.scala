package model.structures

case class InternalNode(
                         keys: Vector[Long],
                         children: Vector[Node]
                       ) extends Node {

  override val isLeaf: Boolean = false

  require(children.size == keys.size + 1,
    s"InternalNode: children=${children.size} must be keys+1=${keys.size + 1}"
  )

  override def search(key: Long): Option[BTRecord] = {
    // Find the index of the first key greater than or equal to the searched key
    val idx = keys.indexWhere(_ >= key)

    if (idx == -1) {
      // key is greater than all, search in the last child
      children.last.search(key)
    } else if (keys(idx) == key) {
      // Key found in internal node, search in the right child
      children(idx + 1).search(key)
    } else {
      // Key is between keys(idx-1) and keys(idx), search in child idx
      children(idx).search(key)
    }
  }

  override def isEmpty: Boolean = keys.isEmpty && children.forall(_.isEmpty)

  override def split(t: Int): SplitResult = {
    val midIndex = t - 1
    val medianKey = keys(midIndex)

    val leftKeys = keys.take(midIndex)
    val rightKeys = keys.drop(midIndex + 1)

    val leftChildren = children.take(t)
    val rightChildren = children.drop(t)

    SplitResult(
      promotedKey = medianKey,
      left = InternalNode(leftKeys, leftChildren),
      right = InternalNode(rightKeys, rightChildren)
    )
  }

  override def insert(key: Long, record: BTRecord, t: Int): (Option[Long], Node) = {
    // Find the correct child to descend into
    val childIndex = keys.indexWhere(_ >= key)
    val idx = if (childIndex == -1) children.size - 1 else childIndex

    // Get the child and check if it's full (split-on-the-way-down)
    val child = children(idx)

    if (child.isFull(t)) {
      // The child is full, we need to split it before descending
      val split = child.split(t)

      // Create new vectors of keys and children with the split
      val newKeys = if (idx == 0) {
        Vector(split.promotedKey) ++ keys
      } else if (idx == keys.size) {
        keys ++ Vector(split.promotedKey)
      } else {
        keys.take(idx) ++ Vector(split.promotedKey) ++ keys.drop(idx)
      }

      val newChildren = children.take(idx) ++ Vector(split.left, split.right) ++ children.drop(idx + 1)

      val newInternal = InternalNode(newKeys, newChildren)

      // Now descend into the correct child (could be split.left or split.right)
      val newChildIndex = if (key < split.promotedKey) idx else idx + 1
      val (promoted, newChild) = newInternal.children(newChildIndex).insert(key, record, t)

      if (promoted.isDefined) {
        // We need to promote a key from the child
        val newPromotedKeys = if (newChildIndex == 0) {
          Vector(promoted.get) ++ newInternal.keys
        } else if (newChildIndex == newInternal.keys.size) {
          newInternal.keys ++ Vector(promoted.get)
        } else {
          newInternal.keys.take(newChildIndex) ++ Vector(promoted.get) ++ newInternal.keys.drop(newChildIndex)
        }

        val newPromotedChildren = newInternal.children.take(newChildIndex) ++
          Vector(newChild) ++
          newInternal.children.drop(newChildIndex + 1)

        val newNode = InternalNode(newPromotedKeys, newPromotedChildren)

        if (newNode.keys.size <= 2 * t - 1) {
          (None, newNode)
        } else {
          // This node is also full, we need to split
          val splitResult = newNode.split(t)
          (Some(splitResult.promotedKey), splitResult.left)
        }
      } else {
        // No promotion, return updated version of the node
        val updatedChildren = newInternal.children.updated(newChildIndex, newChild)
        (None, InternalNode(newInternal.keys, updatedChildren))
      }
    } else {
      // The child is not full, we can descend directly
      val (promoted, newChild) = child.insert(key, record, t)

      if (promoted.isDefined) {
        // We need to promote a key from the child
        val newKeys = if (idx == 0) {
          Vector(promoted.get) ++ keys
        } else if (idx == keys.size) {
          keys ++ Vector(promoted.get)
        } else {
          keys.take(idx) ++ Vector(promoted.get) ++ keys.drop(idx)
        }

        val newChildren = children.take(idx) ++ Vector(newChild) ++ children.drop(idx + 1)
        val newNode = InternalNode(newKeys, newChildren)

        if (newNode.keys.size <= 2 * t - 1) {
          (None, newNode)
        } else {
          // This node is also full, we need to split
          val splitResult = newNode.split(t)
          (Some(splitResult.promotedKey), splitResult.left)
        }
      } else {
        // No promotion, return updated version of the node
        val updatedChildren = children.updated(idx, newChild)
        (None, InternalNode(keys, updatedChildren))
      }
    }
  }
  
  
}
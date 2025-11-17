package model.structures

case class LeafNode(
                     keys: Vector[Long],
                     values: Vector[BTRecord]
                   ) extends Node {

  override val isLeaf: Boolean = true

  require(keys.size == values.size,
    s"LeafNode: keys(${keys.size}) and values(${values.size}) must match sizes"
  )

  override def search(key: Long): Option[BTRecord] = {
    // Búsqueda binaria para mejor performance
    val idx = binarySearch(key, 0, keys.size - 1)
    if (idx >= 0) Some(values(idx)) else None
  }

  private def binarySearch(key: Long, low: Int, high: Int): Int = {
    if (low > high) return -1

    val mid = (low + high) / 2
    keys(mid) match {
      case k if k == key => mid
      case k if k > key => binarySearch(key, low, mid - 1)
      case _ => binarySearch(key, mid + 1, high)
    }
  }

  override def isEmpty: Boolean = keys.isEmpty

  override def split(t: Int): SplitResult = {
    val midIndex = t - 1
    val medianKey = keys(midIndex)

    val leftKeys = keys.take(midIndex)
    val leftValues = values.take(midIndex)

    val rightKeys = keys.drop(midIndex + 1)
    val rightValues = values.drop(midIndex + 1)

    SplitResult(
      promotedKey = medianKey,
      left = LeafNode(leftKeys, leftValues),
      right = LeafNode(rightKeys, rightValues)
    )

  }

  override def insert(key: Long, record: BTRecord, t: Int): (Option[Long], Node) = {

    val insertPos = keys.indexWhere(_ >= key)
    val pos = if (insertPos == -1) keys.size else insertPos

 
    val newKeys = keys.take(pos) ++ Vector(key) ++ keys.drop(pos)
    val newValues = values.take(pos) ++ Vector(record) ++ values.drop(pos)

    if (newKeys.size <= 2 * t - 1) {
      // Node full, return version
      (None, LeafNode(newKeys, newValues))
    } else {
     
      val split = LeafNode(newKeys, newValues).split(t)
      (Some(split.promotedKey), split.left)
    }
  }
}
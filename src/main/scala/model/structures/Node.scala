
package model.structures

 abstract class Node {
  def keys: Vector[Long]
  def isLeaf: Boolean
  def isEmpty: Boolean = keys.isEmpty
  def isFull(t: Int): Boolean = keys.size >= 2 * t - 1
  def search(key: Long): Option[BTRecord]

  // Nuevo método para validación
  def keyCount: Int = keys.size

   def split(t: Int): SplitResult
   def insert(key: Long, record: BTRecord, t: Int): (Option[Long], Node)
}
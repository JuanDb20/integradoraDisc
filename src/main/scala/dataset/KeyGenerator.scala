package dataset

trait KeyGenerator[A, B] {
  def generateKey(a: A, b: B): Long
}


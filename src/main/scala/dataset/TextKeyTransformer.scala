package dataset

class TextKeyTransformer extends KeyGenerator[Int, String] {

  private val PRIME_BASE = 31L
  private val LARGE_PRIME = 1000000009L
  private val MULTIPLIER = 37L

  def generateKey(releaseYear: Int, text: String): Long =
    if (text.isEmpty) {
      0L
    } else{
      val textHash = computePolynomialHash(text)
      val combinedValue = (releaseYear.toLong * MULTIPLIER + textHash) % LARGE_PRIME
      if (combinedValue < 0) combinedValue + LARGE_PRIME else combinedValue
    }


  private def computePolynomialHash(text: String): Long =
    if (text.isEmpty) 0L
    else
      text.foldLeft(0L): (hash, char) =>
        val charValue = char.toLong
        val newHash = (hash * PRIME_BASE + charValue) % LARGE_PRIME

        if newHash < 0 then newHash + LARGE_PRIME else newHash
}

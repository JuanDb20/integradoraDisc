package dataset

import munit.FunSuite

class TextKeyTransformerTest extends FunSuite:

  val transformer = new TextKeyTransformer

  test("TC-01: Deterministic Hash for Title"):
    val title = "Dick Johnson Is Dead"
    val h1 = transformer.generateKey(2020, title)
    val h2 = transformer.generateKey(2020, title)

    assertEquals(h1, h2, "Hash must be deterministic for the same title and year")

  test("TC-02: Collision Resistance for Similar Titles"):
    val hash1 = transformer.generateKey(2021, "Blood & Water")
    val hash2 = transformer.generateKey(2021, "Blood and Water")

    assert(hash1 != hash2, "Similar titles should generate different hashes")

  test("TC-03: Long Description Hashing (Real Dataset)"):
    val description = "After crossing paths at a party, a Cape Town teen sets out to prove whether a private-school swimming star is her sister who was abducted at birth."
    val result = transformer.generateKey(2021, description)

    assert(result >= 0, "Hash must be positive")
    assert(result < 1000000009L, "Hash must be within the modulo range")

  test("TC-04: Punctuation Sensitivity"):
    val hash1 = transformer.generateKey(2021, "Vendetta: Truth, Lies and The Mafia")
    val hash2 = transformer.generateKey(2021, "Vendetta Truth Lies and The Mafia")

    assert(hash1 != hash2, "Punctuation should affect the hash value")

  test("TC-05: Empty String Handling"):
    val result = transformer.generateKey(2021, "")

    assertEquals(result, 0L, "Empty string should return 0")

  test("TC-06: Case Sensitivity"):
    val hashUpper = transformer.generateKey(2021, "Midnight Mass")
    val hashLower = transformer.generateKey(2021, "midnight mass")

    assert(hashUpper != hashLower, "It must be case-sensitive")

  test("TC-07: Large String Stress Test (Real Dataset)"):
    val description = "The arrival of a charismatic young priest brings glorious miracles, ominous mysteries and renewed religious fervor to a dying town desperate to believe."
    val result = transformer.generateKey(2021, description)

    assert(result >= 0, "It must handle long strings without overflow")
    assert(result < 1000000009L, "Hash must be within the modulo range")

  test("TC-08: Title vs Description of Same Item"):
    val title = "Dick Johnson Is Dead"
    val description = "As her father nears the end of his life, filmmaker Kirsten Johnson stages his death in inventive and comical ways to help them both face the inevitable."

    val hashTitle = transformer.generateKey(2020, title)
    val hashDesc = transformer.generateKey(2020, description)

    assert(hashTitle != hashDesc, "Title and description of the same item should have different hashes")

  test("TC-09: Punctuation vs No Punctuation (Dataset Inspired)"):
    val hash1 = transformer.generateKey(2021, "Ganglands")
    val hash2 = transformer.generateKey(2021, "Gang lands")

    assert(hash1 != hash2, "Spaces/changes should affect the hash")

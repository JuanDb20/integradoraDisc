package dataset

import munit.FunSuite
import dataset.NumericKeyGenerator

class NumericKeyGeneratorTest extends FunSuite:
  
  val generator = new NumericKeyGenerator

  test("TC-01: Correct hashing for valid year and showId"):
    val result = generator.generateKey(2021, "s20")

    assertEquals(result, 62671L, "Hash must be deterministic for (2021, s20)")
    assert(result > 0, "Hash must be positive")

  test("TC-02: Correct numeric extraction from showId"):
    val result = generator.extractNumericId("m8042")

    assertEquals(result, 8042L, "It must correctly extract the numeric digits")

  test("TC-03: showId with no digits returns numericId = 0"):
    val result = generator.extractNumericId("JailbirdsNewOrleans")

    assertEquals(result, 0L, "A showId with no digits must return 0")

  test("TC-04: Determinism - same inputs produce same output"):
    val result1 = generator.generateKey(2021, "s3")
    val result2 = generator.generateKey(2021, "s3")

    assertEquals(result1, result2, "Same inputs must produce the same hash")

  test("TC-05: Uniqueness - same year, different show_id"):
    val key1 = generator.generateKey(2021, "s1")
    val key2 = generator.generateKey(2021, "s2")

    assert(key1 != key2, "Different showId with same year must generate different keys")

  test("TC-06: Uniqueness - different years, same show_id"):
    val key1 = generator.generateKey(2021, "s1")
    val key2 = generator.generateKey(2020, "s1")

    assert(key1 != key2, "Same showId with different years must generate different keys")

  test("TC-07: Valid hashing for minimum dataset year"):
    val result = generator.generateKey(1993, "s8")

    assert(result > 0, "Hash for minimum year must be positive")
    assert(result < 1000000007L, "Hash must be within modulo range")

  test("TC-08: Valid hashing for long show_id values"):
    val result = generator.generateKey(2021, "s123456")

    assert(result > 0, "Hash for long showId must be positive")
    assert(result < 1000000007L, "Hash must be within modulo range")

  test("TC-09: Mixed-character show_id extracts only digits"):
    val result = generator.extractNumericId("s1x2y3")

    assertEquals(result, 123L, "Must extract only digits: 's1x2y3' → 123")

  test("TC-10: Hashing when numericId = 0 (edge case)"):
    val result = generator.generateKey(2021, "NoDigitsHere")

    assert(result > 0, "Hash with no digits in showId must still be positive")

  test("TC-11: Large release_year beyond dataset range"):
    val result = generator.generateKey(3000, "s1")

    assert(result > 0, "Hash for future year must be positive")

  test("TC-12: release_year = 0 (boundary invalid)"):
    val result = generator.generateKey(0, "s1")

    assert(result >= 0, "Hash for year=0 must be non-negative")
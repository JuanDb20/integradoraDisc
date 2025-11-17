# Test Design – Numeric Key Generation Module
**Dataset:** Netflix Movies and TV Shows (8,807 records)  
**Technique Used:**  
Black Box Testing – Equivalence Partitioning (EP), Boundary Value Analysis (BVA), Hash-Behavior Testing.

**Purpose:**  
Validate that numeric keys generated from `(release_year, show_id)` are:
- deterministic
- collision-resistant
- stable for use as B-Tree numeric keys
- correct with respect to dataset structure

All examples are taken from real Netflix dataset entries.

---

# 1. Identification of Input Variables

| Variable             | Description                                             | Type   |
|----------------------|---------------------------------------------------------|--------|
| **V1 – releaseYear** | Year a title was released (range in dataset: 1925–2021) | Int    |
| **V2 – showId**      | Netflix ID in format `"s#"` or `"m#"`                   | String |
| **V3 – numericId**   | Digits extracted from `showId`                          | Long   |
| **V4 – hashResult**  | Final generated numeric key                             | Long   |

---

# 2. Equivalence Classes

## V1 – releaseYear
| EC      | Description                        | Validity | Representative from Dataset |
|---------|------------------------------------|----------|-----------------------------|
| **EC1** | Valid dataset year (1925–2021)     | Valid    | `2021`                      |
| **EC2** | Very old valid year (lowest)       | Edge     | `1925` (dataset minimum)    |
| **EC3** | Out-of-range year (<1925 or >2021) | Invalid  | `1800`, `3000`              |

## V2 – showId
| EC      | Description                    | Validity | Example                      |
|---------|--------------------------------|----------|------------------------------|
| **EC4** | Standard pattern letter+digits | Valid    | `"s1"`, `"m8042"`            |
| **EC5** | No digits                      | Edge     | `"title"`                    |
| **EC6** | Mixed alphanumeric             | Valid    | `"s12x3"` (not from dataset) |

## V3 – numericId extraction
| EC      | Description              | Representative Example |
|---------|--------------------------|------------------------|
| **EC7** | Extracts digits normally | `"s20" → 20`           |
| **EC8** | No digits → result = 0   | `"abc" → 0`            |

## V4 – hashOutput
| EC       | Description                               |
|----------|-------------------------------------------|
| **EC9**  | Deterministic output for same inputs      |
| **EC10** | Different inputs → different outputs      |
| **EC11** | Output is positive and within modulo      |

---

# 3. Boundary Value Analysis (BVA)

| Variable    | Boundary Type  | Boundary Value | Example Title                                 |
|-------------|----------------|----------------|-----------------------------------------------|
| releaseYear | Minimum valid  | `1925`         | No titles in subset but documented in dataset |
| releaseYear | Typical value  | `2021`         | s1, s2, s3…                                   |
| releaseYear | Maximum valid  | `2021`         | Most entries                                  |
| releaseYear | Below valid    | `1924`         | Synthetic edge case                           |
| releaseYear | Above valid    | `2022+`        | Synthetic edge case                           |
| numericId   | Minimum        | `"s0"` → 0     | Synthetic                                     |
| numericId   | Missing digits | `"abc"` → 0    | Edge case                                     |

---

# 4. Business Rules

| Rule ID | Description                                                                 |
|---------|-----------------------------------------------------------------------------|
| **R1**  | Extract digits from `showId` to form `numericId`.                           |
| **R2**  | The hash must be deterministic.                                             |
| **R3**  | Different `(year, showId)` pairs must generate different keys.              |
| **R4**  | Hash result must be a positive integer.                                     |
| **R5**  | Hash uses modular arithmetic with a large prime (e.g., 1,000,000,007).      |

---

# 5. Valid Equivalence Class Combinations

| ID      | V1  | V2  | V3  | Expected Behavior                           | Example from Dataset  |
|---------|-----|-----|-----|---------------------------------------------|-----------------------|
| **CV1** | EC1 | EC4 | EC7 | Standard key generation                     | `(2021, "s1")`        |
| **CV2** | EC1 | EC5 | EC8 | No digits but valid year → hash still valid | `"title"` (synthetic) |
| **CV3** | EC1 | EC4 | EC7 | Deterministic hashing                       | `"s1"` repeated       |
| **CV4** | EC1 | EC4 | EC7 | Different IDs produce different keys        | `"s1"` vs `"s2"`      |
| **CV5** | EC2 | EC4 | EC7 | Extreme low year boundary                   | `1925` synthetic      |

---

# 6. Invalid Equivalence Class Combinations

| ID      | V1  | Reason                                |
|---------|-----|---------------------------------------|
| **CN1** | EC3 | releaseYear outside dataset range     |
| **CN2** | EC5 | showId without digits → numericId = 0 |

Note: The module still returns a hash; semantic validation is outside its scope.

---
# 7. Test Case Specification (Numeric Key Generator)

### Test Case TC-01: Correct hashing for valid (release_year, show_id)

* **Identifier:** TC-01
* **Description:** Validate that the hashing algorithm produces the expected deterministic output for a real dataset record.
* **Step-by-Step:**
    1. Use the dataset record: `s20` with `release_year = 2021`.
    2. Call `generateKey(2021, "s20")`.
* **Expected Results:**
    1. The returned value must be `62671L`.
    2. The returned key must be positive.

---

### Test Case TC-02: Correct numeric extraction from show_id

* **Identifier:** TC-02
* **Description:** Validate correct digit extraction from a show_id containing digits.
* **Step-by-Step:**
    1. Use show_id `"m8042"` (structure commonly present in dataset).
    2. Call `extractNumericId("m8042")`.
* **Expected Results:**
    1. The returned numeric ID must be `8042L`.

---

### Test Case TC-03: show_id with no digits returns numericId = 0

* **Identifier:** TC-03
* **Description:** Validate behavior when show_id contains no digits.
* **Step-by-Step:**
    1. Use `"JailbirdsNewOrleans"` as a representative string with no digits.
    2. Call `extractNumericId("JailbirdsNewOrleans")`.
* **Expected Results:**
    1. The returned numeric ID must be `0L`.

---

### Test Case TC-04: Determinism for repeated inputs

* **Identifier:** TC-04
* **Description:** Ensure that hashing the same inputs twice generates identical keys.
* **Step-by-Step:**
    1. Call `generateKey(2021, "s3")` → value A.
    2. Call `generateKey(2021, "s3")` → value B.
* **Expected Results:**
    1. A == B (deterministic hashing).

---

### Test Case TC-05: Uniqueness between different records (same year, different show_id)

* **Identifier:** TC-05
* **Description:** Validate uniqueness using two different real dataset records with the same release_year.
* **Step-by-Step:**
    1. Call `generateKey(2021, "s1")`.
    2. Call `generateKey(2021, "s2")`.
* **Expected Results:**
    1. The two keys must be different.

---

### Test Case TC-06: Uniqueness between different records (different years, same show_id)

* **Identifier:** TC-06
* **Description:** Validate uniqueness when the year changes but show_id is the same.
* **Step-by-Step:**
    1. Call `generateKey(2021, "s1")`.
    2. Call `generateKey(2020, "s1")`.
* **Expected Results:**
    1. The two keys must be different.

---

### Test Case TC-07: Valid hashing for minimum dataset year

* **Identifier:** TC-07
* **Description:** Validate behavior at known dataset lower bound.
* **Step-by-Step:**
    1. Select the earliest release_year present in dataset (≥ 1925).
    2. Use representative record such as `generateKey(1993, "s8")`.
* **Expected Results:**
    1. Function returns a positive Long.
    2. Output is < 1,000,000,007.

---

### Test Case TC-08: Valid hashing for long show_id values

* **Identifier:** TC-08
* **Description:** Validate hashing where show_id contains many digits (rare case but possible).
* **Step-by-Step:**
    1. Construct a show_id similar to dataset pattern: `"s123456"`.
    2. Call `generateKey(2021, "s123456")`.
* **Expected Results:**
    1. Returned key is positive.
    2. Returned key is within modulo range.

---

### Test Case TC-09: Mixed-character show_id should still extract digits

* **Identifier:** TC-09
* **Description:** Validate correct extraction when show_id contains letters mixed with digits.
* **Step-by-Step:**
    1. Use `"s1x2y3"` as a show_id (digit pattern appears in some Netflix IDs in extended datasets).
    2. Call `extractNumericId("s1x2y3")`.
* **Expected Results:**
    1. Returned numeric ID must be `123L`.

---

### Test Case TC-10: Hashing when numericId = 0 (edge case)

* **Identifier:** TC-10
* **Description:** Validate full hash computation for show_id lacking digits.
* **Step-by-Step:**
    1. Call `generateKey(2021, "NoDigitsHere")`.
* **Expected Results:**
    1. Returned key is positive.
    2. Returned key differs from keys generated for records with digits.

---

### Test Case TC-11: Large release_year beyond dataset range

* **Identifier:** TC-11
* **Description:** Validate behavior for release_year values greater than those in the dataset.
* **Step-by-Step:**
    1. Call `generateKey(3000, "s1")`.
* **Expected Results:**
    1. Returned key is computed normally (algorithm does not restrict year range).
    2. Returned key is positive.

---

### Test Case TC-12: release_year = 0 (boundary invalid)

* **Identifier:** TC-12
* **Description:** Validate behavior when release_year is below dataset range.
* **Step-by-Step:**
    1. Call `generateKey(0, "s1")`.
* **Expected Results:**
    1. Returned key is computed (module mathematically valid).
    2. Returned key is positive.

---

# End of Document
# Test Design – Textual Key Generator (Checksum Modular Hashing)

**Technique Used:**  
Black Box – Equivalence Partitioning (EP) & Boundary Value Analysis (BVA).

**Purpose:**  
Validate the correctness, determinism, collision resistance, and robustness of the textual hashing function used to generate numeric keys for B-Tree indexing. The text inputs correspond to fields such as **title** and **description**, taken directly from the Netflix dataset.

---

# 1. Identification of Input Variables

| Variable                  | Description                                | Type        |
|---------------------------|--------------------------------------------|-------------|
| **V1 – Input String**     | Title or description from dataset          | String      |
| **V2 – String Length**    | Number of characters                       | Numeric     |
| **V3 – Character Domain** | ASCII + punctuation                        | Categorical |
| **V4 – Case Sensitivity** | Whether case differences affect the key    | Logical     |
| **V5 – Hash Modulus**     | Prime modulus (1,000,000,009)              | Numeric     |

---

# 2. Equivalence Classes (EC)

### V1 – Input String
| EC      | Description            | Validity | Representative from dataset |
|---------|------------------------|----------|-----------------------------|
| **EC1** | ASCII title            | Valid    | `"Dick Johnson Is Dead"`    |
| **EC2** | Title with punctuation | Valid    | `"Blood & Water"`           |
| **EC3** | Long description       | Valid    | description of `s2`         |
| **EC4** | Empty string           | Special  | `""`                        |
| **EC5** | Null                   | Invalid  | `null`                      |

### V2 – String Length
| EC      | Description         | Validity | Representative                   |
|---------|---------------------|----------|----------------------------------|
| **EC6** | Minimum (1 char)    | Valid    | `"A"`                            |
| **EC7** | Typical title       | Valid    | `"Midnight Mass"`                |
| **EC8** | Long description    | Valid    | description of `s2` (~300 chars) |

### V3 – Character Domain
| EC       | Description                       | Representative                          |
|----------|-----------------------------------|-----------------------------------------|
| **EC9**  | Letters + digits                  | `"Kota Factory"`                        |
| **EC10** | Punctuation ( , ; ’ “ ! ? & etc.) | `"Vendetta: Truth, Lies and The Mafia"` |
| **EC11** | Mixed whitespace                  | descriptions from dataset               |

---

# 3. Boundary Value Analysis

### String Length
| Boundary | Value                       |
|----------|-----------------------------|
| Empty    | `""`                        |
| 1 char   | `"A"`                       |
| Long     | description of `s2` or `s6` |

### Hash Output Range
- Must satisfy: `0 <= hash < 1_000_000_009`

---

# 4. Business Rules

| Rule ID | Description                                            |
|---------|--------------------------------------------------------|
| **R1**  | Hash must be deterministic (same input → same output). |
| **R2**  | Different strings should produce different keys.       |
| **R3**  | Empty input returns **0**.                             |
| **R4**  | ASCII punctuation must be handled safely.              |
| **R5**  | Use polynomial rolling hash (P=31, M=1_000_000_009).   |
| **R6**  | Hashing is case-sensitive.                             |

---

# 5. Valid EC Combinations

| ID  | V1 example                     | V2  | V3   | Expected Behavior    |
|-----|--------------------------------|-----|------|----------------------|
| CV1 | title `"Dick Johnson Is Dead"` | EC7 | EC9  | Standard hashing     |
| CV2 | `"Blood & Water"`              | EC7 | EC10 | Punctuation included |
| CV3 | long description (s2)          | EC8 | EC11 | Handles large inputs |
| CV4 | `"Midnight Mass"`              | EC7 | EC9  | Case matters         |

---

# 6. Invalid / Edge EC

| ID  | V1     | Reason                                |
|-----|--------|---------------------------------------|
| CN1 | `""`   | Empty → returns 0                     |
| CN2 | `null` | Reject or throw error (design choice) |

---

# 7. Test Case Specifications
*(Now strictly using dataset-based examples and following your structure)*

---

## Test Case TC-01: Deterministic Hash for Title

* **Identifier:** TC-01
* **Description:** Validate that hashing the same title always produces the same numeric key.
* **Step-by-Step:**
    1. Define `input = "Dick Johnson Is Dead"` (title of **s1**).
    2. Compute `h1 = hash(input)`.
    3. Compute `h2 = hash(input)`.
* **Expected Results:**
    1. `h1 == h2`.

---

## Test Case TC-02: Collision Resistance for Similar Titles

* **Identifier:** TC-02
* **Description:** Ensure small textual differences produce distinct keys.
* **Step-by-Step:**
    1. Hash title `"Blood & Water"` (s2).
    2. Hash modified title `"Blood and Water"` (synthetic).
* **Expected Results:**
    1. Both hashes differ.

---

## Test Case TC-03: Long Description Hashing (Real Dataset)

* **Identifier:** TC-03
* **Description:** Validate hashing of long descriptions.
* **Step-by-Step:**
    1. Use the full description of **s2**:  
       `"After crossing paths at a party, a Cape Town teen sets out..."`
    2. Compute hash.
* **Expected Results:**
    1. Hash is positive and less than the modulus.

---

## Test Case TC-04: Punctuation Sensitivity

* **Identifier:** TC-04
* **Description:** Validate that punctuation affects the hash result.
* **Step-by-Step:**
    1. Hash `"Vendetta: Truth, Lies and The Mafia"` (s11).
    2. Hash `"Vendetta Truth Lies and The Mafia"` (synthetic).
* **Expected Results:**
    1. Hash values differ.

---

## Test Case TC-05: Empty String Handling

* **Identifier:** TC-05
* **Description:** Validate hashing of empty input.
* **Step-by-Step:**
    1. Define `input = ""`.
    2. Call `hash(input)`.
* **Expected Results:**
    1. Returned value is `0`.

---

## Test Case TC-06: Case Sensitivity

* **Identifier:** TC-06
* **Description:** Verify hash changes when casing changes.
* **Step-by-Step:**
    1. Hash `"Midnight Mass"` (s6 title).
    2. Hash `"midnight mass"`.
* **Expected Results:**
    1. The two hash values differ.

---

## Test Case TC-07: Large String Stress Test (Real Dataset)

* **Identifier:** TC-07
* **Description:** Validate performance and numeric stability with long text.
* **Step-by-Step:**
    1. Use the description of **s6**:  
       `"The arrival of a charismatic young priest brings glorious miracles..."`
    2. Call hashing.
* **Expected Results:**
    1. Function returns normally.
    2. Hash is within `[0, 1_000_000_009)`.

---

## Test Case TC-08: Title vs Description of Same Item

* **Identifier:** TC-08
* **Description:** Validate that two different text fields from the same record map to different keys.
* **Step-by-Step:**
    1. Hash title `"Dick Johnson Is Dead"` (s1).
    2. Hash its description.
* **Expected Results:**
    1. Keys differ.

---

## Test Case TC-09: Punctuation vs No Punctuation (Dataset Inspired)

* **Identifier:** TC-09
* **Description:** Check polynomial position sensitivity using real dataset patterns.
* **Step-by-Step:**
    1. Hash `"Ganglands"` (s3 title).
    2. Hash `"Gang lands"` (synthetic).
* **Expected Results:**
    1. Keys must differ.

---

# End of Document

# Test Design – Data Transformation & Dataset Loading Module

**Technique Used:**  
Black Box – Equivalence Partitioning (EP) & Boundary Value Analysis (BVA)

**Purpose:**  
To design a robust testing strategy for validating the dataset loading, parsing, cleaning, and transformation functionality before records are inserted into the B-Tree.

---

# 1. Identification of Input Variables

| Variable                         | Description                             | Type      |
|----------------------------------|-----------------------------------------|-----------|
| **V1 – Input Line Format**       | A raw line from the CSV file            | String    |
| **V2 – Column Count**            | Expected number of fields (12)          | Numeric   |
| **V3 – release_year Field Type** | Must be integer or empty                | Numeric   |
| **V4 – Textual Fields**          | May contain commas, quotes, or be empty | String    |
| **V5 – Missing Value Semantics** | `"NA"` / `"null"` → `""`                | Logical   |
| **V6 – File-Level Input**        | Multi-line file processing              | IO/String |

---

# 2. Equivalence Classes

## V1 – Input Line Format
| EC      | Description                  | Validity | Representative   |
|---------|------------------------------|----------|------------------|
| **EC1** | Well-formed CSV line         | Valid    | `"s1,Movie,..."` |
| **EC2** | Empty line                   | Invalid  | `""`             |
| **EC3** | Corrupted/illegal characters | Invalid  | `"@@@###"`       |

## V2 – Column Count
| EC      | Description        | Validity | Representative    |
|---------|--------------------|----------|-------------------|
| **EC4** | Exactly 12 columns | Valid    | `"c1,c2,...,c12"` |
| **EC5** | Fewer than 12      | Invalid  | `"c1,c2,c3"`      |
| **EC6** | More than 12       | Invalid  | `"c1,c2,...,c20"` |

## V3 – release_year Type
| EC      | Description | Validity                    | Representative |
|---------|-------------|-----------------------------|----------------|
| **EC7** | Integer     | Valid                       | `"2019"`       |
| **EC8** | Non-integer | Invalid                     | `"NotAYear"`   |
| **EC9** | Empty       | Valid (interpreted as "")   | `""`           |

## V4 – Textual Fields
| EC       | Description                  | Validity | Representative       |
|----------|------------------------------|----------|----------------------|
| **EC10** | Normal text                  | Valid    | `"Stranger Things"`  |
| **EC11** | Contains comma inside quotes | Valid    | `"\"Hello, World\""` |
| **EC12** | Empty text                   | Valid    | `""`                 |

## V5 – Missing Values
| EC       | Description           | Validity | Representative |
|----------|-----------------------|----------|----------------|
| **EC13** | `"NA"` becomes ""     | Valid    | `"NA"`         |
| **EC14** | `"null"` becomes ""   | Valid    | `"null"`       |

## V6 – File Input
| EC       | Description                | Validity | Representative |
|----------|----------------------------|----------|----------------|
| **EC15** | Mixed valid + invalid rows | Valid    | Test file      |
| **EC16** | Empty file                 | Invalid  | ""             |

---

# 3. Boundary Value Analysis

## V2 – Column Count
| Boundary              | Value      |
|-----------------------|------------|
| Minimum invalid       | 11 columns |
| Valid boundary        | 12 columns |
| Minimum invalid above | 13 columns |

## V3 – release_year
| Boundary            | Value     |
|---------------------|-----------|
| Valid minimum       | `"0"`     |
| Invalid (negative)  | `"-1"`    |
| Invalid (too large) | `"10000"` |

---

# 4. Business Rules

| Rule ID | Description                                       |
|---------|---------------------------------------------------|
| **R1**  | A row must contain exactly 12 fields.             |
| **R2**  | `release_year` must be int or empty.              |
| **R3**  | Quoted strings may include commas.                |
| **R4**  | `"NA"` and `"null"` must be converted to `""`.    |
| **R5**  | Invalid rows must be skipped during file load.    |

---

# 5. Valid Equivalence Class Combinations

| ID      | V1  | V2  | V3  | V4   | V5   |
|---------|-----|-----|-----|------|------|
| **CV1** | EC1 | EC4 | EC7 | EC10 | EC13 |
| **CV2** | EC1 | EC4 | EC9 | EC12 | EC13 |
| **CV3** | EC1 | EC4 | EC7 | EC11 | EC14 |
| **CV4** | EC1 | EC4 | EC7 | EC10 | EC12 |
| **CV5** | EC1 | EC4 | EC9 | EC11 | EC14 |

---

# 6. Invalid Equivalence Class Combinations

| ID      | V1  | V2  | V3  | Reason                 |
|---------|-----|-----|-----|------------------------|
| **CN1** | EC2 | —   | —   | Empty line             |
| **CN2** | EC3 | —   | —   | Invalid characters     |
| **CN3** | EC1 | EC5 | —   | Too few columns        |
| **CN4** | EC1 | EC6 | —   | Too many columns       |
| **CN5** | EC1 | EC4 | EC8 | Non-integer year       |
| **CN6** | EC1 | EC4 | EC7 | Malformed quoted field |
| **CN7** | EC1 | EC4 | EC7 | Out-of-range year      |

---

# 7. Test Case Specification

Below are the formal test cases:

---

### Test Case TC-01: Successful Parsing of a Standard CSV Line (Valid)

* **Identifier:** TC-01
* **Description:** Verify correct parsing of a valid CSV line into a cleaned `Vector[String]` with 12 fields.
* **Preconditions:**
    1. DataLoader module is available.
    2. Valid CSV line exists in memory.
* **Step-by-Step:**
    1. Define `toRead` as:  
       `s1,Movie,Dick Johnson Is Dead,Kirsten Johnson,,United States,"September 25, 2021",2020,PG-13,90 min,Documentaries,Description text`
    2. Invoke `DataLoader.parseLine(toRead)`.
    3. Capture the result.
* **Expected Results:**
    1. A `Vector[String]` of size 12 is returned.
    2. Element 0 equals `"s1"`.
    3. Element 2 equals `"Dick Johnson Is Dead"`.
    4. Element 7 equals `"2020"`.

---

### Test Case TC-02: Handling of Empty Line

* **Identifier:** TC-02
* **Description:** Validate system behavior for empty input string.
* **Preconditions:** System running.
* **Step-by-Step:**
    1. Define `toRead = ""`.
    2. Call `DataLoader.parseLine(toRead)`.
* **Expected Results:**
    1. The method returns `None`.

---

### Test Case TC-03: Missing Columns (<12 fields)

* **Identifier:** TC-03
* **Description:** Validate behavior for lines with insufficient fields.
* **Step-by-Step:**
    1. Define `"s2,Movie,Example Title"`.
    2. Call parser.
* **Expected Results:**
    1. Return `None`.

---

### Test Case TC-04: Excess Columns (>12 fields)

* **Identifier:** TC-04
* **Description:** Validate behavior for lines with too many columns.
* **Step-by-Step:**
    1. Define a line with 13+ columns.
    2. Parse line.
* **Expected Results:**
    1. Return `None`.

---

### Test Case TC-05: Non-numeric release_year

* **Identifier:** TC-05
* **Description:** Validate behavior when release_year is not numeric.
* **Step-by-Step:**
    1. Define line where field 7 = `"NotAYear"`.
* **Expected Results:**
    1. Return `None`.

---

### Test Case TC-06: Empty release_year (Valid)

* **Identifier:** TC-06
* **Description:** Validate handling of an empty release_year.
* **Step-by-Step:**
    1. Define a line where field 7 = `""`.
    2. Parse line.
* **Expected Results:**
    1. The returned vector has element 7 equal to `""`.
    2. Vector has exactly 12 columns.

---

### Test Case TC-07: Quoted Text Containing Commas

* **Identifier:** TC-07
* **Description:** Ensure quoted text containing commas is handled correctly.
* **Step-by-Step:**
    1. Define:  
       `s5,Movie,"Hello, World",2021,USA,Drama,Director,Cast,2021,PG-13,90 min,Description`
* **Expected Results:**
    1. Element 2 equals `"Hello, World"`.
    2. Vector length is 12.

---

### Test Case TC-08: Handling of NA/null Values

* **Identifier:** TC-08
* **Description:** Validate normalization of missing-value tokens.
* **Step-by-Step:**
    1. Define line containing `"NA"` or `"null"` in some fields.
* **Expected Results:**
    1. Those fields become `""`.
    2. Vector length remains 12.

---

### Test Case TC-09: Mixed Valid and Invalid Lines

* **Identifier:** TC-09
* **Description:** Validate loadFile skips invalid rows.
* **Step-by-Step:**
    1. Call `DataLoader.loadFile("tempfile.csv")` with mixed lines.
* **Expected Results:**
    1. Only valid lines are returned.
    2. No exceptions thrown.

---

### Test Case TC-10: Empty File Handling

* **Identifier:** TC-10
* **Description:** Validate behavior when file contains no data.
* **Step-by-Step:**
    1. Call `loadFile` on empty file.
* **Expected Results:**
    1. Return empty vector.
    2. No errors thrown.

---

# End of Document

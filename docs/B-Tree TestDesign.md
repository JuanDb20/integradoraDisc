# Test Design – Functional and Immutable B-Tree

## 1. Introduction

### 1.1 Objective
This document defines the test plan for the **immutable B-Tree** implementation developed in Scala.  
The goal is to verify that:
- The B-Tree structure behaves correctly under insertion and search operations.
- The implementation respects immutability principles.
- The dataset transformation (numeric and textual keys) works as expected.
- The experimental analysis (performance comparison) produces valid results.

### 1.2 Scope
The test suite covers:
- Core functionality (insert, search, split)
- Data integrity and B-Tree properties
- Key generation and dataset loading
- Performance and experimental setup
- Edge cases and error handling

---

## 2. Test Framework and Organization

- **Language:** Scala 3  
- **Testing Framework:** ScalaTest  
- **Structure:**

src/

├── core/ 

│ ├── BTree.scala

│ ├── Node.scala

│ ├── LeafNode.scala

│ └── InternalNode.scala

├── dataset/

│ ├── DatasetLoader.scala

│ ├── NumericKeyGenerator.scala

│ └── TextKeyTransformer.scala

└── benchmark/

└── BenchmarkRunner.scala

test/

├── BTreeCoreTest.scala

├── KeyGenerationTest.scala

├── DatasetTest.scala

├── ImmutabilityTest.scala

└── IntegrationTest.scala


---

## 3. Core Tests (Functional Correctness)

### 3.1 BTree Construction
| ID | Test | Description | Expected Result |
|----|------|--------------|-----------------|
| TC-01 | Empty Tree | Create empty tree with t=2 | Root is `LeafNode`, size=0 |
| TC-02 | Single Insert | Insert one element | Tree contains key, height=1 |
| TC-03 | Sequential Inserts | Insert multiple sorted keys | Tree grows balanced, order maintained |
| TC-04 | Random Inserts | Insert random keys | All keys searchable, height ≤ log_t(n) |

### 3.2 Search Operation
| ID | Test | Description | Expected Result |
|----|------|--------------|-----------------|
| TC-05 | Search Existing Key | Search for inserted key | Returns correct record |
| TC-06 | Search Missing Key | Search for non-existing key | Returns `None` |
| TC-07 | Search After Split | Search in newly split tree | Key found in correct subtree |

### 3.3 Split Logic
| ID | Test | Description | Expected Result |
|----|------|--------------|-----------------|
| TC-08 | Leaf Split | Insert until leaf full, trigger split | New root created, correct median promoted |
| TC-09 | Internal Split | Insert enough keys to split internal node | Structure preserved, subtrees connected |
| TC-10 | Split-on-the-Way-Down | Insert into full root | New root created with two children |

---

## 4. Property Validation Tests

| ID | Test | Description | Expected Result |
|----|------|--------------|-----------------|
| TC-11 | Order Property | Keys in each node sorted ascending | Pass |
| TC-12 | Balance Property | All leaves at same depth | Pass |
| TC-13 | Capacity Property | Each node has [t−1, 2t−1] keys | Pass |
| TC-14 | Invariant Validation | Call `validateProperties()` | Returns true |

---

## 5. Immutability and Structural Sharing

| ID | Test | Description | Expected Result |
|----|------|--------------|-----------------|
| TC-15 | Immutability on Insert | Insert into tree, compare reference | Original tree unchanged |
| TC-16 | Structural Sharing | Compare common subtrees before/after insert | Shared unchanged substructures |
| TC-17 | Multiple Versions | Insert twice, search old version | Old version still returns old data |

---

## 6. Key Generation and Dataset Tests

### 6.1 Key Generation
| ID | Test | Description | Expected Result |
|----|------|--------------|-----------------|
| TC-18 | Numeric Key Generation | Generate key from year | Deterministic integer value |
| TC-19 | Textual Key Transformation | Convert title → numeric key | Same input → same key |
| TC-20 | Collision Handling | Generate keys for similar titles | Low collision rate (<5%) |

### 6.2 Dataset Loading
| ID | Test | Description | Expected Result |
|----|------|--------------|-----------------|
| TC-21 | Load CSV | Load Netflix dataset (subset) | Vector[Record] size > 0 |
| TC-22 | Missing Columns | Validate missing `title` or `year` | Throws error or filters out |
| TC-23 | Sample Data | Random subset selection | Distinct records, correct size |

---

## 7. Performance and Experimental Tests

| ID | Test | Description | Expected Result |
|----|------|--------------|-----------------|
| TC-24 | Insertion Benchmark | Measure average insertion time for each `t` | Time increases slightly with t |
| TC-25 | Search Benchmark | Measure average search time | Numeric keys faster than textual |
| TC-26 | Tree Height Analysis | Record tree height per dataset size | Height grows logarithmically |
| TC-27 | Result Export | Save benchmark data to CSV | File generated successfully |

---

## 8. Integration and Comparative Tests

| ID | Test | Description | Expected Result |
|----|------|--------------|-----------------|
| TC-28 | Numeric Tree Integration | Build tree using numeric keys | Insert/Search OK |
| TC-29 | Textual Tree Integration | Build tree using textual keys | Insert/Search OK |
| TC-30 | Comparative Analysis | Compare performance results | Numeric ~10–20% faster |

---

## 9. Edge Cases and Error Handling

| ID | Test | Description | Expected Result |
|----|------|--------------|-----------------|
| TC-31 | Duplicate Keys | Insert duplicate key | Reject or replace depending on spec |
| TC-32 | Minimum Degree = 2 | Build minimal tree | Works correctly, splits valid |
| TC-33 | Empty Dataset | Create tree from empty set | No crash, height=0 |
| TC-34 | Large Dataset | Insert 8,807 records (Netflix) | Completes successfully, height reasonable |

---

## 10. Summary

| Area | Tests | Goal |
|-------|--------|------|
| Core B-Tree | TC-01 – TC-10 | Validate insert/search/split |
| Properties | TC-11 – TC-14 | Ensure invariants hold |
| Immutability | TC-15 – TC-17 | Guarantee functional paradigm |
| Key & Data | TC-18 – TC-23 | Verify transformation and loading |
| Performance | TC-24 – TC-27 | Gather timing data |
| Integration | TC-28 – TC-30 | Compare configurations |
| Edge Cases | TC-31 – TC-34 | Handle corner conditions |

---

## 11. Conclusion

This test plan ensures:
- Correctness of all B-Tree operations.  
- Preservation of immutability across versions.  
- Reliable performance comparison between numeric and textual key trees.  
- Robustness under normal and boundary conditions.  


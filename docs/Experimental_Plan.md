# Experimental Plan - Functional and Immutable B-Tree

## 1. Introduction

### 1.1 Purpose
The purpose of this experimental plan is to evaluate the performance of the immutable B-Tree implementation developed in this project.  
The experiments aim to measure how the **minimum degree (t)** and the **key generation strategy** (numeric vs textual) affect the efficiency of insertion and search operations.

### 1.2 Research Questions
- **RQ1:** How does the minimum degree `t` affect insertion and search time in the B-Tree?
- **RQ2:** Is there a significant performance difference between numeric and textual key generation?

### 1.3 Hypotheses
- **H1:** Increasing the minimum degree `t` will reduce the tree height but slightly increase the average insertion and search time.  
- **H2:** B-Trees with numeric keys will perform faster than those using textual keys, since numeric hashing is simpler.

### 1.4 Scope
- **In scope:** Insertion and search operations, numeric and textual key types, multiple `t` values.  
- **Out of scope:** Deletion operations, concurrency, persistence to disk.

---

## 2. Experimental Design

### 2.1 Independent Variables

| Variable | Values | Description |
|-----------|---------|-------------|
| **Minimum Degree (t)** | 2, 3, 4, 5 | Defines the branching factor of the B-Tree |
| **Dataset Size (n)** | 100, 500, 1000, 2000, 5000, 8807 | Number of records loaded from the dataset |
| **Key Type** | Numeric (from `release_year`), Textual (from `title`) | Determines key generation strategy |
| **Operation Type** | Insertion, Search | Core operations to be evaluated |

---

### 2.2 Dependent Variables (Metrics)

| Metric | Description |
|---------|-------------|
| **Average Time (ms)** | Mean time per operation type |
| **Total Time (ms)** | Sum of all operation times for a dataset |
| **Tree Height** | Number of levels from root to leaves |
| **Records Processed** | Total number of inserted or searched records |

---

### 2.3 Control Variables
- Same computer and JVM configuration for all tests.  
- Each experiment is executed **3 times**; average values are reported.  
- Random order of test execution to avoid systematic bias.  
- Each dataset is freshly loaded for every run.

---

## 3. Methodology

### 3.1 Dataset
- **Source:** Netflix Movies and TV Shows dataset ([Kaggle link](https://www.kaggle.com/datasets/shivamb/netflix-shows))
- **Total Records:** 8,807
- **Format:** CSV with fields such as `show_id`, `title`, `release_year`, `director`, etc.

The experiment uses subsets of different sizes to analyze scalability:
```scala
val samples = Map(
  100 -> fullDataset.take(100),
  500 -> fullDataset.take(500),
  1000 -> fullDataset.take(1000),
  2000 -> fullDataset.take(2000),
  5000 -> fullDataset.take(5000),
  8807 -> fullDataset
)
### 3.2 Procedure
1. Load dataset and generate keys (numeric and textual) using the respective transformers.  
2. For each value of `t` and each dataset size:
   - Create an empty immutable B-Tree instance.
   - Insert all records, measuring total and average insertion time.
   - Perform search operations on a subset of keys (50% of dataset), measuring total and average search time.
   - Record the final tree height.
3. Store results as CSV for visualization.

---

## 4. Analysis and Visualization

- The collected results will be visualized using the Python scripts:
  - `generate_charts.py`: Plots comparative graphs.
  - `generate_mock_data.py`: Generates synthetic CSV results if needed for testing.

### Graphs to Generate
1. **Average Insertion Time vs Dataset Size (per t value)**
2. **Average Search Time vs Dataset Size (numeric vs textual keys)**
3. **Tree Height vs Dataset Size**

---

## 5. Expected Results

- B-Trees with larger `t` values will show **smaller height** but **slightly higher per-operation times**.
- Numeric key B-Trees will show **10–20% faster** performance compared to textual keys.
- The growth of insertion and search time will be approximately logarithmic relative to dataset size.

---

## 6. Conclusion

This experimental plan ensures a fair, replicable, and focused evaluation of the immutable B-Tree implementation.  
It directly addresses the requirements of the project: comparing the impact of the **minimum degree** and **key generation type** on the **performance** of core B-Tree operations.

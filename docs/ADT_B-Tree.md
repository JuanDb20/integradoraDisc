# Abstract Data Type: B-Tree

## 1. General Description

The **B-Tree** is an ordered, balanced tree structure that stores key–value pairs and maintains logarithmic performance for search and insertion.  
Each node can contain multiple keys, and all leaves appear at the same depth.

This implementation follows the definition from *Introduction to Algorithms* (Cormen et al., 2009), adapted for a **functional and immutable** style in Scala.

---

## 2. Parameters and Types

| Parameter | Description |
|------------|-------------|
| **T** | Generic type of elements stored in the tree. |
| **Int** | Type of keys (unique integer identifiers). |
| **Record** | Data record associated with each key. |
| **t** | Minimum degree (t ≥ 2). Controls branching factor and node capacity. |

### Derived Constants
| Constant | Formula | Meaning |
|-----------|----------|---------|
| **MIN_KEYS** | t − 1 | Minimum number of keys in a non-root node. |
| **MAX_KEYS** | 2t − 1 | Maximum number of keys in a node. |

---

## 3. Structure Definition

### 3.1 `BTree[T]`
Represents the entire tree.

**Attributes**
- `root: Node[T]`
- `t: Int`

**Invariants**
- The tree is balanced.
- All leaves appear at the same level.
- Every node satisfies the B-Tree key and child limits.

---

### 3.2 `Node[T]` (trait)
Base trait for both leaf and internal nodes.

**Attributes**
- `keys: Vector[Int]`

**Operations**
- `isLeaf(): Boolean`
- `isFull(t: Int): Boolean`
- `searchKey(key: Int): Option[Record]`
- `insert(key: Int, value: Record, t: Int): Node[T]`

---

### 3.3 `LeafNode[T]`
Represents terminal nodes that contain actual key–value pairs.

**Attributes**
- `keys: Vector[Int]`
- `values: Vector[Record]`

**Invariants**
- `keys.size == values.size`
- Keys are sorted in ascending order.

---

### 3.4 `InternalNode[T]`
Represents branching nodes with children.

**Attributes**
- `keys: Vector[Int]`
- `children: Vector[Node[T]]`

**Invariants**
- `children.size == keys.size + 1`
- Keys in each child are strictly ordered relative to parent keys.

---

### 3.5 `Record`
Encapsulates a stored data item.

**Attributes**
- `id: Int`
- `payload: Map[String, String]`

---

## 4. Operations

### 4.1 `empty(t: Int): BTree[T]`
Creates an empty B-Tree with a leaf root.

**Precondition:** `t ≥ 2`  
**Postcondition:** Root is a `LeafNode` with no keys.  
**Complexity:** O(1)

---

### 4.2 `search(key: Int): Option[Record]`
Finds the record associated with the given key.

**Algorithm**
1. Start at the root.
2. At each node:
   - If key found in current node → return value.
   - If not and node is internal → descend to the proper child.
   - If leaf reached → return `None`.

**Complexity:** O(t · logₜ(n))

---

### 4.3 `insert(key: Int, value: Record): BTree[T]`
Inserts a new (key, value) pair while maintaining B-Tree properties.

**Preconditions**
- `key == value.id`
- `key` does not already exist.

**Postconditions**
- Returns a **new** tree (immutability).
- Original tree remains unchanged.
- Tree height increases by one if root splits.

**Algorithm (split-on-the-way-down)**
1. If root is full → `splitRootIfFull()`.
2. Traverse down the tree, splitting full children before descending.
3. Insert in the appropriate leaf node.

**Complexity:** O(t · logₜ(n))

---

### 4.4 `splitRootIfFull(): BTree[T]`
Splits a full root into two subnodes and creates a new root.

**Precondition:** Root is full.  
**Postcondition:** Height increases by 1.  
**Complexity:** O(t)

---

### 4.5 `validateProperties(): Boolean`
Verifies that all structural and ordering invariants hold.

**Checks**
1. Keys sorted in ascending order.
2. All leaves at same depth.
3. Node key and child count within limits.
4. Key–child separation property holds.

**Complexity:** O(n)

---

### 4.6 `getHeight(): Int`
Returns the height of the tree (levels from root to leaves).

**Complexity:** O(logₜ(n))

---

## 5. B-Tree Invariants

| ID | Invariant | Description |
|----|------------|-------------|
| **INV1** | Key Ordering | Keys in each node are strictly increasing. |
| **INV2** | Key–Children Separation | For every internal node: all keys in child(i) < key(i) < all keys in child(i+1). |
| **INV3** | Balance | All leaves appear at the same level. |
| **INV4** | Size Constraints | Each node contains between *t−1* and *2t−1* keys (except root). |
| **INV5** | Key–Value Consistency | For all leaf nodes: `keys(i) == values(i).id`. |

---

## 6. Example Usage

```scala
// Create empty BTree with degree t = 2
val tree0 = BTree.empty 

// Insert records
val r1 = Record(10, Map("title" -> "Inception"))
val r2 = Record(20, Map("title" -> "Interstellar"))
val r3 = Record(30, Map("title" -> "Tenet"))

val tree1 = tree0.insert(10, r1).insert(20, r2).insert(30, r3)

// Search operations
tree1.search(20) // Some(Record(20, ...))
tree1.search(25) // None

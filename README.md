# ⚡ NAILit — Maize Leaf Disease Analyser

> **v2.0 | Graph-Based Disease Detection System**  
> A JavaFX desktop application for maize leaf disease classification, similarity analysis, and leaf health reporting.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [System Architecture](#system-architecture)
- [Disease Classification](#disease-classification)
- [Tabs & Panels](#tabs--panels)
- [How It Works](#how-it-works)
- [Project Structure](#project-structure)
- [Requirements](#requirements)
- [Running the Application](#running-the-application)
- [Team](#team)

---

## Overview

**NAILit** is a desktop tool built for agricultural researchers and farmers to detect and analyse diseases in maize (*Zea mays*) leaf images. It uses graph-based image segmentation, BFS cluster analysis, and seasonal colour-aware classification to deliver:

- Automated disease classification per uploaded image
- Per-disease confidence intervals on RGB colour channels
- Pairwise image similarity scoring
- Season-aware detection across Summer, Autumn, Spring, and Winter

---

## Features

| Feature | Description |
|---|---|
| 🔬 **Disease Classification** | Classifies images as Healthy, Northern Leaf Blight, Common Rust, or Gray Leaf Spot |
| 📊 **Similarity Matrix** | Pairwise vertex-to-vertex comparison across all uploaded images |
| 📈 **Leaf Analyser** | BFS cluster analysis with 95% confidence intervals per disease class |
| 🌱 **Season-Aware Detection** | Adjustable seasonal mode (Summer / Autumn / Spring / Winter) |
| 🖼️ **Image Preview Strip** | Scrollable thumbnail bar with per-image status labels |
| ⚡ **Multithreaded Analysis** | Image loading and similarity computation run off the UI thread |

---

## System Architecture

```
Main.java  (UI Package — entry point)
 │
 ├── UI Package
 │   ├── ClassifyPanel       — Disease Classification tab
 │   ├── SimilarityPanel     — Similarity Matrix tab
 │   ├── AnalyserPanel       — Analyser tab (CI table + recommendations)
 │   ├── UIHelper            — Shared static UI utilities
 │   └── TutorialHelper      — Anime-style interactive tutorial
 │
 ├── Graphs Package
 │   ├── ImageLoader         — File → PixelNode[][] → AdjacencyMapGraph
 │   ├── ImageSegmenter      — Pixel grid → 4×4 block region graph
 │   ├── AdjacencyMapGraph   — Core graph ADT (implements IGraph)
 │   ├── Vertex / Edge       — Graph node and connection primitives
 │   ├── RegionData          — Per-block RGB + centroid data
 │   ├── PixelNode           — Per-pixel RGB + coordinate data
 │   ├── GraphAnalyzer       — BFS traversal + cluster detection
 │   ├── Classifier          — RGB colour rules + seasonal awareness
 │   ├── DiseaseClassifier   — Contamination % + dominant disease
 │   ├── LeafAnalyser        — Full analysis report with 95% CI
 │   ├── SimilarityDetector  — Pairwise graph vertex comparison
 │   ├── Recommendations     — Treatment advice per disease
 │   └── Config              — Global thresholds and constants
 │
 ├── DataTypes Package       (used internally by Graphs)
 │   ├── MyArrayList         — Dynamic array
 │   ├── MyHashMap           — Hash table (separate chaining)
 │   ├── MyQueue             — Circular array queue (used by BFS)
 │   ├── MyList              — List ADT interface
 │   └── MyMap               — Map ADT interface
 │

```

### Graph Model

Images are segmented into **4×4 pixel blocks** (regions). Each block becomes a vertex in an `AdjacencyMapGraph<RegionData, Double>`, where edge weights represent colour distance between adjacent blocks. Background regions are excluded from all disease statistics.

---

## Disease Classification

### Supported Diseases

| Code | Display Name | Colour |
|---|---|---|
| `HEALTHY` | Healthy | Green |
| `NORTHERN_BLIGHT` | Northern Leaf Blight | — |
| `COMMON_RUST` | Common Rust | — |
| `GRAY_LEAF_SPOT` | Gray Leaf Spot | — |

### Healthy Threshold

Images where contamination is **≤ 5%** are classified as **Healthy**, regardless of what disease colour signatures are detected. This prevents noise-level infections from triggering a false positive. The raw contamination percentage is always displayed so users can see the actual measured value.

### Season Modes

The classifier supports four seasonal modes that adjust colour reference ranges:

| Mode | Constant |
|---|---|
| Summer (Green) | `SEASON_SUMMER` |
| Autumn (Yellow-Green) | `SEASON_AUTUMN` |
| Spring (Light Green) | `SEASON_SPRING` |
| Winter (Dormant) | `SEASON_WINTER` |

Season is set via the toolbar combo box and takes effect immediately for subsequent classifications.

---

## Tabs & Panels

### 🔬 Classification Tab (`ClassifyPanel`)

Displays one card per image showing:
- Disease classification and contamination percentage
- Severity label (e.g., Low / Moderate / High / Critical)
- Colour signatures detected per disease class (average RGB + block count)
- Treatment recommendations

### 📊 Similarity Matrix Tab (`SimilarityPanel`)

Renders an **N × N grid** comparing every uploaded image against every other image:
- Diagonal cells = 100% (same image)
- Colour coding:
  - 🟢 **Green** — 100% (self)
  - 🟡 **Yellow** — ≥ 80%
  - 🔵 **Blue** — ≥ 60%
  - 🟠 **Violet/Orange** — < 60%

Similarity computation runs on a background thread to keep the UI responsive.

### 📈 Disease Analyser Tab (`AnalyserPanel`)

Per-image analysis table including:
- Total leaf blocks, diseased blocks, overall mean RGB
- BFS cluster count
- **95% Confidence Intervals** per disease class:
  ```
  CI = mean ± 1.96 · σ / √n
  ```
  Computed independently on R, G, and B channels, using only non-background leaf blocks.
- Treatment recommendations

---

## How It Works

### Image Processing Pipeline

```
Image File
   ↓
ImageLoader.load(file)
   — reads BufferedImage
   — builds PixelNode[h][w] with RGB + coordinates
   — calls ImageSegmenter.buildGraph(pixels)
   ↓
AdjacencyMapGraph<RegionData, Double>
   ↓
LeafAnalyser(graph, clusterThreshold)
   — BFS on 4×4 block graph
   — separates background from leaf blocks
   — classifies each block via DiseaseClassifier
   — computes per-disease RGB means + CI margins
   ↓
AnalysisReport
   — contaminationPercent
   — dominantDisease
   — severityLabel
   — blocksByDisease[]
   — meanRGBByDisease[][]
   — ciMarginByDisease[][]
   — recommendations[]
```

### Similarity Detection

```
For each pair (i, j):
  SimilarityDetector.compare(graphi, graphj)
  — vertex-to-vertex RGB distance averaging
  — converts average distance → similarity %
  
Result: double[n][n] matrix (symmetric, diagonal = 100%)
```

---

## Project Structure

The project contains **26 classes** across **3 packages**, plus a Climate module.

```
src/
│
├── 📦 Graphs/                          (15 classes — core disease detection)
│   ├── AdjacencyMapGraph.java          — Directed graph with adjacency maps (insertVertex, insertEdge, removeVertex, getEdge, opposite)
│   ├── IGraph.java                     — Graph ADT interface (numVertices, vertices, insertVertex, removeEdge)
│   ├── Vertex.java                     — Graph vertex with incoming/outgoing edge maps (getElement, setElement)
│   ├── Edge.java                       — Directed edge between vertices (getElement, getEndpoints)
│   ├── RegionData.java                 — Data stored per vertex: avg RGB + centroid (getAvgR, getAvgG, getAvgB)
│   ├── PixelNode.java                  — Single pixel representation (getR, getG, getB, getX, getY)
│   ├── ImageSegmenter.java             — Converts pixel grid → 4×4 block graph (buildGraph, createSegmentedImage)
│   ├── ImageLoader.java                — Reads image file → PixelNode[][] → AdjacencyMapGraph (load)
│   ├── GraphAnalyzer.java              — BFS traversal and cluster detection (BFS, detectClusters)
│   ├── Classifier.java                 — RGB colour-based classification with seasonal awareness (classify, classifyRGB, setSeason, isBackground)
│   ├── DiseaseClassifier.java          — Whole-leaf contamination + dominant disease (contaminationPercent, dominantDisease, severityLabel)
│   ├── LeafAnalyser.java               — Full leaf analysis with 95% CI (buildReport, contaminationPercent, dominantDisease)
│   ├── SimilarityDetector.java         — Compares two leaf graphs (compare, colorDistance, isSimilar, globalMeanRGB)
│   ├── Recommendations.java            — Treatment advice per disease and severity (recommend)
│   └── Config.java                     — Global constants (BG_THRESHOLD_DARK, CLUSTER_THRESHOLD, BLOCK_SIZE, KNN_K)
│
├── 📦 DataTypes/                       (5 classes — custom data structures, no Java Collections)
│   ├── MyList.java                     — List ADT interface (add, get, size, contains, isEmpty)
│   ├── MyMap.java                      — Map ADT interface (put, get, containsKey, remove, size)
│   ├── MyArrayList.java                — Dynamic array, grows when full (add, get, remove, size, iterator)
│   ├── MyHashMap.java                  — Hash table with separate chaining (put, get, containsKey, remove, keys)
│   └── MyQueue.java                    — Circular array queue used by BFS (enqueue, dequeue, isEmpty, size)
│
├── 📦 UI/                              (6 classes — JavaFX interface)
│   ├── Main.java                       — Application entry point, toolbar, tabs, event wiring (start, handleUpload, runClassify, runSimilarity, runAnalyse, clearAll)
│   ├── ClassifyPanel.java              — Disease classification results tab (build, clear)
│   ├── SimilarityPanel.java            — Pairwise similarity matrix tab (build, clear)
│   ├── AnalyserPanel.java              — Detailed analysis with CI table (build, clear)
│   ├── UIHelper.java                   — Shared static helpers (gridCell, simColour, shorten, severityHex)
│   └── TutorialHelper.java             — Anime-style interactive tutorial (showTutorial, createMascot, animateTypewriter)
│

```

### Class Count

| Package | Classes |
|---|---|
| Graphs | 15 |
| DataTypes | 5 |
| UI | 6 |
| **Total** | **26** |

### Dependency Hierarchy

```
Level 1 — Foundation
  MyArrayList · MyHashMap · MyQueue · MyList · MyMap
  PixelNode · RegionData · Config · UIHelper

Level 2 — Graph Building
  Vertex · Edge · IGraph · AdjacencyMapGraph
  ImageSegmenter · ImageLoader

Level 3 — Analysis
  GraphAnalyzer · Classifier · DiseaseClassifier
  SimilarityDetector

Level 4 — Reporting
  LeafAnalyser · Recommendations

Level 5 — UI (depends on all above)
  ClassifyPanel · SimilarityPanel · AnalyserPanel
  TutorialHelper · Main
```

---

## Requirements

| Requirement | Version |
|---|---|
| Java | 11 or higher |
| JavaFX | 11 or higher |
| Build tool | Maven or manual classpath |

Supported image formats: `.jpg`, `.jpeg`, `.png`

---

## Running the Application

### With Maven
```bash
mvn clean javafx:run
```

### Manual Compilation
```bash
javac --module-path /path/to/javafx/lib \
      --add-modules javafx.controls,javafx.fxml,javafx.swing \
      -cp src src/*.java src/Graphs/*.java src/Climate/*.java

java --module-path /path/to/javafx/lib \
     --add-modules javafx.controls,javafx.fxml,javafx.swing \
     -cp src Main
```

### Usage

1. Click **📂 Upload Images** and select one or more `.jpg`/`.png` maize leaf photos
2. Wait for the analysis to complete (status bar updates per image)
3. Use the toolbar buttons to view results:
   - **🔬 Classify** — disease labels and treatment recommendations
   - **📊 Similarity** — pairwise image comparison matrix (requires ≥ 2 images)
   - **📈 Analyse** — detailed BFS stats and confidence intervals
4. Optionally change the **🌱 Season** selector to adjust the classifier's colour references

---

## Team

**⚡ NAILit ⚡**

> Built as part of a data structures and algorithms project focused on graph-based image processing and agricultural disease detection.

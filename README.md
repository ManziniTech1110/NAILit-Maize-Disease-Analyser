**NAILit - Maize Leaf Disease Analyser**

A JavaFX desktop application that helps farmers and agricultural researchers detect disease in maize leaves. Built as a data structures and algorithms project.

**The story**

Maize is one of South Africa's staple foods. Millions of people depend on it every day, and small-scale farmers grow most of it. When a maize leaf gets sick, the farmer usually does not find out until it is too late. By the time the discolouration is obvious, the disease has already spread through the field. The harvest is smaller. The price goes up. The people who can least afford it feel it first.

This is not a small problem. Maize is the backbone of the South African food system. It feeds families, it feeds livestock, and it feeds the country. A bad season does not just hurt the farmer who grew it. It reaches the shelves, the school feeding schemes, and the kitchens of people who had nothing to do with the farm. When a maize crop fails, the damage travels further than the field it came from.

Big commercial farms have agronomists, lab equipment, and satellite imagery. They have people whose full-time job is to walk the fields and spot problems before they spread. Small farmers have a phone and a pair of eyes. They walk the same fields, but they do not have the training to identify a disease early, and they do not have the money to send samples to a lab. The disease gets a head start. By the time the farmer recognises something is wrong, the leaf has already turned, and the damage is done.

That gap is where this project sits.

NAILit gives a farmer or a researcher a practical tool. Upload a photo of a maize leaf. The app segments the image into a graph, runs BFS to find clusters of discoloured pixels, and classifies the leaf as Healthy, Northern Leaf Blight, Common Rust, or Gray Leaf Spot. It shows the contamination percentage, per-disease confidence intervals on the RGB channels, a pairwise similarity matrix between all uploaded images, and treatment recommendations. It does all of this in a desktop window, with no internet connection, and with results that a farmer can actually understand.

It runs offline. No internet, no cloud, no subscription. A farmer with a laptop and a USB cable can use it in the field. That matters because the places where maize is grown are often the places where connectivity is weakest. A cloud-based tool looks impressive on a demo, but it does not help the person standing in a field with no signal. Offline changes who can actually use it.

The app does not replace an agronomist. It does not claim to. What it does is give a farmer a fast first look, a second opinion, and a record of what was found. A farmer who suspects a problem can check, get a classification, read the treatment advice, and decide whether the situation is serious enough to call for help. That is a much better starting point than guessing.

**What it actually measures**

The app does not guess. It measures.

For each leaf image, it reports:

- Contamination percentage (how much of the leaf is discoloured)
- Dominant disease class (which disease signature is strongest)
- Severity label (Low, Moderate, High, Critical)
- Mean RGB values per disease class across the leaf blocks
- 95% confidence intervals per disease class, computed on R, G, and B separately
- BFS cluster count (how many separate diseased patches exist)

The confidence interval is mean +/- 1.96 * sigma / sqrt(n), computed only on non-background blocks. That is the standard formula for a 95% CI on a sample mean. The app does not hide the math.

**Why it's built this way**

The core requirement for the project was to use graphs and custom data structures rather than libraries. So everything underneath the UI is hand-written:

- The graph ADT (AdjacencyMapGraph, Vertex, Edge) is implemented from scratch
- The BFS queue is a circular array queue, not java.util.Queue
- The list and map used internally are MyArrayList and MyHashMap, not java.util.ArrayList or HashMap
- Image segmentation, clustering, classification, and similarity detection all work on top of those

If you are reading this and wondering why the code does not just use the standard collections, that is the reason. It was a constraint of the assignment.

**Disease classes**

Healthy - contamination <= 5%
Northern Leaf Blight
Common Rust
Gray Leaf Spot

The 5% threshold is there so noise does not trigger a false positive. The raw contamination percentage is still shown, so you can see the actual measured value even when the leaf is classified as healthy.

Season mode (Summer, Autumn, Spring, Winter) adjusts the classifier's RGB reference ranges. It is set from the toolbar and applies to every classification after it is changed. The season affects what "green" looks like, which matters because a leaf in winter does not have the same green as a leaf in summer.

**How the pipeline works**

image file
  -> ImageLoader.load(file)
     reads BufferedImage, builds PixelNode[][]
  -> ImageSegmenter.buildGraph(pixels)
     groups pixels into 4x4 blocks, each block is a RegionData vertex
     edges connect adjacent blocks with weight = RGB colour distance
  -> AdjacencyMapGraph<RegionData, Double>
  -> LeafAnalyser
     BFS on the block graph
     separates background blocks from leaf blocks
     classifies each block via DiseaseClassifier
     computes per-disease RGB means and 95% confidence intervals
  -> AnalysisReport
     contamination %, dominant disease, severity label,
     per-disease block counts, mean RGB, CI margins, recommendations

**Similarity matrix**

For each pair of uploaded images, the app runs SimilarityDetector.compare(graphA, graphB) which averages vertex-to-vertex RGB distances and converts the result to a similarity percentage. Diagonal cells are 100% (an image compared to itself). The matrix is symmetric.

Cells are colour-coded: green for 100%, yellow above 80%, blue above 60%, and orange below that. Similarity computation runs off the UI thread so the window does not freeze on large uploads.

**Classes**

The project has 26 classes across 3 packages.

**Graphs package (15 classes)**

AdjacencyMapGraph.java - directed graph with adjacency maps. insertVertex, insertEdge, removeVertex, getEdge, opposite.
IGraph.java - graph ADT interface. numVertices, vertices, insertVertex, removeEdge.
Vertex.java - graph vertex with incoming and outgoing edge maps. getElement, setElement.
Edge.java - directed edge between vertices. getElement, getEndpoints.
RegionData.java - data stored per vertex, avg RGB plus centroid. getAvgR, getAvgG, getAvgB.
PixelNode.java - single pixel representation. getR, getG, getB, getX, getY.
ImageSegmenter.java - converts pixel grid to 4x4 block graph. buildGraph, createSegmentedImage.
ImageLoader.java - reads image file to PixelNode[][] to AdjacencyMapGraph. load.
GraphAnalyzer.java - BFS traversal and cluster detection. BFS, detectClusters.
Classifier.java - RGB colour classification with seasonal awareness. classify, classifyRGB, setSeason, isBackground.
DiseaseClassifier.java - whole leaf contamination and dominant disease. contaminationPercent, dominantDisease, severityLabel.
LeafAnalyser.java - full leaf analysis with 95% CI. buildReport, contaminationPercent, dominantDisease.
SimilarityDetector.java - compares two leaf graphs. compare, colorDistance, isSimilar, globalMeanRGB.
Recommendations.java - treatment advice per disease and severity. recommend.
Config.java - global constants. BG_THRESHOLD_DARK, CLUSTER_THRESHOLD, BLOCK_SIZE, KNN_K.

**DataTypes package (5 classes)**

MyList.java - list ADT interface. add, get, size, contains, isEmpty.
MyMap.java - map ADT interface. put, get, containsKey, remove, size.
MyArrayList.java - dynamic array, grows when full. add, get, remove, size, iterator.
MyHashMap.java - hash table with separate chaining. put, get, containsKey, remove, keys.
MyQueue.java - circular array queue used by BFS. enqueue, dequeue, isEmpty, size.

**UI package (6 classes)**

Main.java - application entry point, toolbar, tabs, event wiring. start, handleUpload, runClassify, runSimilarity, runAnalyse, clearAll.
ClassifyPanel.java - disease classification results tab. build, clear.
SimilarityPanel.java - pairwise similarity matrix tab. build, clear.
AnalyserPanel.java - detailed analysis with CI table. build, clear.
UIHelper.java - shared static helpers. gridCell, simColour, shorten, severityHex.
TutorialHelper.java - interactive tutorial. showTutorial, createMascot, animateTypewriter.

**Packages summary**

Graphs/        15 classes, core detection logic and graph structures
DataTypes/     5 classes, custom list, map, and queue (no java.util.Collections)
UI/            6 classes, JavaFX panels and the main window

The Graphs package is the bulk of the project. It has the graph ADT, image loader and segmenter, BFS analyzer, classifier, similarity detector, and the report builder. The UI package just renders what Graphs produces.

**Building and running**

You need Java 11 or higher and JavaFX 11 or higher.

With Maven:
mvn clean javafx:run

Without Maven, compile with the JavaFX module path on both the javac and java commands:
javac --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml,javafx.swing -cp src src/*.java src/Graphs/*.java src/DataTypes/*.java src/UI/*.java
java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml,javafx.swing -cp src Main

**Usage**

1. Upload one or more leaf photos (.jpg or .png)
2. Wait for the status bar to finish
3. Click Classify for disease labels and treatment advice
4. Click Similarity for the pairwise matrix (needs at least two images)
5. Click Analyse for the detailed BFS stats and confidence intervals
6. Optionally change the Season selector before re-running

**Who this is for**

Small-scale farmers who cannot afford an agronomist.
Agricultural extension officers who visit multiple farms.
Researchers who need a fast, offline first-pass classifier.
Students who want to see graph algorithms applied to something real.

**Project**

Built for a data structures and algorithms course. The graph code, the custom collections, and the BFS are the parts that matter academically. The JavaFX interface is there to make it usable.

If you are a company, NGO, or agricultural body interested in supporting this work or adapting it for field use, get in touch.

package com.example.codedeeply.dsa;

import android.animation.ValueAnimator;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import com.example.codedeeply.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.Slider;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VisualizerActivity extends AppCompatActivity {

    // UI Components
    private Spinner spinnerDataType, spinnerAlgorithm;
    private CustomCanvasView canvasView;
    private MaterialButton btnGenerate, btnPlay, btnStep, btnReset, btnStepBack;
    private MaterialButton btnAutoPlay, btnShowCode, btnSettings;
    private Slider sliderSpeed;
    private TextView tvStatus, tvComplexity, tvStepCount, tvSpeedValue;
    private TextView tvStepDescription, tvVisualizerTitle;
    private LinearLayout loadingOverlay, noDataView, stepDescriptionContainer;
    private View btnBack, btnInfo;

    // Data and State
    private String currentDataType = "Array";
    private String currentAlgorithm = "Bubble Sort";
    private int[] arrayData;
    private List<VisualizationStep> animationSteps = new ArrayList<>();
    private int currentStep = 0;
    private boolean isPlaying = false;
    private boolean autoPlayMode = false;
    private ValueAnimator animator;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    // Data structures for specific types
    private List<int[]> linkedListConnections = new ArrayList<>();
    private List<int[]> treeConnections = new ArrayList<>();
    private List<int[]> graphConnections = new ArrayList<>();
    private List<Integer> graphWeights = new ArrayList<>();

    // Color definitions
    private final int COLOR_DEFAULT = Color.parseColor("#667EEA");
    private final int COLOR_COMPARE = Color.parseColor("#F6AD55");
    private final int COLOR_SWAP = Color.parseColor("#FC8181");
    private final int COLOR_SORTED = Color.parseColor("#68D391");
    private final int COLOR_SELECTED = Color.parseColor("#B794F4");
    private final int COLOR_VISITED = Color.parseColor("#F6E05E");
    private final int COLOR_CURRENT = Color.parseColor("#ED64A6");
    private final int COLOR_PIVOT = Color.parseColor("#9F7AEA");
    private final int COLOR_HEAP_ROOT = Color.parseColor("#4299E1");

    // Visualization step class
    class VisualizationStep {
        int[] data;
        Map<Integer, Integer> highlights;
        Map<Integer, String> labels;
        List<int[]> connections;
        String description;

        VisualizationStep(int[] data, Map<Integer, Integer> highlights,
                          Map<Integer, String> labels, List<int[]> connections,
                          String description) {
            this.data = data.clone();
            this.highlights = new HashMap<>(highlights);
            this.labels = new HashMap<>(labels);
            this.connections = new ArrayList<>(connections);
            this.description = description;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visualizer);

        initializeViews();
        setupSpinners();
        setupListeners();
        setupSliders();

        // Initialize with default data
        generateRandomArray();
    }

    private void initializeViews() {
        // Navigation buttons
        btnBack = findViewById(R.id.btnBack);
        btnInfo = findViewById(R.id.btnInfo);

        // Spinners
        spinnerDataType = findViewById(R.id.spinnerDataType);
        spinnerAlgorithm = findViewById(R.id.spinnerAlgorithm);

        // Canvas View
        canvasView = findViewById(R.id.canvasView);

        // Buttons
        btnGenerate = findViewById(R.id.btnGenerate);
        btnPlay = findViewById(R.id.btnPlay);
        btnStep = findViewById(R.id.btnStep);
        btnStepBack = findViewById(R.id.btnStepBack);
        btnReset = findViewById(R.id.btnReset);
        btnAutoPlay = findViewById(R.id.btnAutoPlay);
        btnShowCode = findViewById(R.id.btnShowCode);
        btnSettings = findViewById(R.id.btnSettings);

        // Slider
        sliderSpeed = findViewById(R.id.sliderSpeed);

        // TextViews
        tvStatus = findViewById(R.id.tvStatus);
        tvComplexity = findViewById(R.id.tvComplexity);
        tvStepCount = findViewById(R.id.tvStepCount);
        tvSpeedValue = findViewById(R.id.tvSpeedValue);
        tvStepDescription = findViewById(R.id.tvStepDescription);
        tvVisualizerTitle = findViewById(R.id.tvVisualizerTitle);

        // Containers
        loadingOverlay = findViewById(R.id.loadingOverlay);
        noDataView = findViewById(R.id.noDataView);
        stepDescriptionContainer = findViewById(R.id.stepDescriptionContainer);

        // Setup canvas callback
        canvasView.setVisualizerCallback(new CustomCanvasView.VisualizerCallback() {
            @Override
            public void onElementClicked(int index) {
                showToast("Element " + index + ": " + arrayData[index]);
            }
        });
    }

    private String[] getAlgorithmsForDataType(String dataType) {
        switch (dataType) {
            case "Array":
                return new String[]{
                    "Bubble Sort", "Selection Sort", "Insertion Sort",
                    "Merge Sort", "Quick Sort", "Heap Sort",
                    "Linear Search", "Binary Search"
                };
            case "Linked List":
                return new String[]{
                    "Traversal", "Insert at Head", "Insert at Tail",
                    "Delete Node", "Reverse", "Find Middle",
                    "Detect Cycle"
                };
            case "Binary Tree":
                return new String[]{
                    "Inorder Traversal", "Preorder Traversal", "Postorder Traversal",
                    "Level Order", "Insert Node", "Delete Node",
                    "Search", "Find Height"
                };
            case "Graph":
                return new String[]{
                    "BFS", "DFS", "Dijkstra",
                    "Topological Sort", "Cycle Detection"
                };
            case "Stack":
                return new String[]{
                    "Push", "Pop", "Peek", "Is Empty",
                    "Reverse Stack"
                };
            case "Queue":
                return new String[]{
                    "Enqueue", "Dequeue", "Peek", "Is Empty",
                    "Reverse Queue"
                };
            default:
                return new String[]{"Select Algorithm"};
        }
    }

    private void setupListeners() {
        // Navigation buttons
        btnBack.setOnClickListener(v -> onBackPressed());
        btnInfo.setOnClickListener(v -> showAlgorithmInfo());

        // Action buttons
        btnGenerate.setOnClickListener(v -> generateRandomArray());
        btnPlay.setOnClickListener(v -> togglePlay());
        btnStep.setOnClickListener(v -> stepForward());
        btnStepBack.setOnClickListener(v -> stepBackward());
        btnReset.setOnClickListener(v -> resetVisualization());
        btnAutoPlay.setOnClickListener(v -> toggleAutoPlay());
        btnShowCode.setOnClickListener(v -> showCodeSnippet());
        btnSettings.setOnClickListener(v -> showSettings());

        // Data type selection
        spinnerDataType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentDataType = parent.getItemAtPosition(position).toString();
                updateAlgorithmList();
                generateDataStructure();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupSliders() {
        // Speed slider
        sliderSpeed.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                tvSpeedValue.setText(String.format("%.1fx", value));
                if (animator != null && animator.isRunning()) {
                    animator.setDuration((long) (1000 / value));
                }
            }
        });
    }

    private void updateVisualizerTitle() {
        tvVisualizerTitle.setText(currentDataType + " - " + currentAlgorithm);
    }

    // Data Generation Methods
    private void generateRandomArray() {
        showLoading(true);
        noDataView.setVisibility(View.GONE);

        Random random = new Random();
        int size = 8; // Optimal for visualization
        arrayData = new int[size];

        for (int i = 0; i < size; i++) {
            arrayData[i] = 10 + random.nextInt(91);
        }

        runOnUiThread(() -> {
            canvasView.setArrayData(arrayData);
            canvasView.setHighlights(new HashMap<>());
            canvasView.setElementLabels(new HashMap<>());
            canvasView.setConnections(new ArrayList<>());
            canvasView.setDataType("Array");
            canvasView.invalidate();

            resetState();
            prepareVisualization();
        });
    }

    private void generateDataStructure() {
        showLoading(true);

        runOnUiThread(() -> {
            switch (currentDataType) {
                case "Array":
                    generateRandomArray();
                    break;
                case "Linked List":
                    generateLinkedList();
                    break;
                case "Binary Tree":
                    generateBinaryTree();
                    break;
                case "Graph":
                    generateGraph();
                    break;
                case "Stack":
                    generateStack();
                    break;
                case "Queue":
                    generateQueue();
                    break;
            }
        });
    }

    private void generateLinkedList() {
        Random random = new Random();
        int size = 6;
        arrayData = new int[size];

        for (int i = 0; i < size; i++) {
            arrayData[i] = 10 + random.nextInt(91);
        }

        // Create connections
        linkedListConnections.clear();
        for (int i = 0; i < size - 1; i++) {
            linkedListConnections.add(new int[]{i, i + 1});
        }

        runOnUiThread(() -> {
            canvasView.setArrayData(arrayData);
            canvasView.setConnections(linkedListConnections);
            canvasView.setDataType("Linked List");
            canvasView.invalidate();

            resetState();
            prepareVisualization();
        });
    }

    private void generateBinaryTree() {
        Random random = new Random();
        int size = 7; // Complete binary tree
        arrayData = new int[size];

        for (int i = 0; i < size; i++) {
            arrayData[i] = 10 + random.nextInt(91);
        }

        // Create tree connections
        treeConnections.clear();
        for (int i = 0; i < size; i++) {
            int left = 2 * i + 1;
            int right = 2 * i + 2;
            if (left < size) treeConnections.add(new int[]{i, left});
            if (right < size) treeConnections.add(new int[]{i, right});
        }

        runOnUiThread(() -> {
            canvasView.setArrayData(arrayData);
            canvasView.setConnections(treeConnections);
            canvasView.setDataType("Binary Tree");
            canvasView.invalidate();

            resetState();
            prepareVisualization();
        });
    }

    private void generateGraph() {
        Random random = new Random();
        int vertices = 6;
        arrayData = new int[vertices];

        for (int i = 0; i < vertices; i++) {
            arrayData[i] = 10 + random.nextInt(91);
        }

        // Create random graph connections
        graphConnections.clear();
        graphWeights.clear();
        for (int i = 0; i < vertices; i++) {
            for (int j = i + 1; j < vertices; j++) {
                if (random.nextBoolean() && graphConnections.size() < 8) {
                    int weight = 1 + random.nextInt(10);
                    graphConnections.add(new int[]{i, j, weight});
                    graphWeights.add(weight);
                }
            }
        }

        runOnUiThread(() -> {
            canvasView.setArrayData(arrayData);
            canvasView.setConnections(graphConnections);
            canvasView.setDataType("Graph");
            canvasView.invalidate();

            resetState();
            prepareVisualization();
        });
    }

    private void generateStack() {
        Random random = new Random();
        int size = 5;
        arrayData = new int[size];

        for (int i = 0; i < size; i++) {
            arrayData[i] = 10 + random.nextInt(91);
        }

        runOnUiThread(() -> {
            canvasView.setArrayData(arrayData);
            canvasView.setDataType("Stack");
            canvasView.invalidate();

            resetState();
            prepareVisualization();
        });
    }

    private void generateQueue() {
        Random random = new Random();
        int size = 6;
        arrayData = new int[size];

        for (int i = 0; i < size; i++) {
            arrayData[i] = 10 + random.nextInt(91);
        }

        runOnUiThread(() -> {
            canvasView.setArrayData(arrayData);
            canvasView.setDataType("Queue");
            canvasView.invalidate();

            resetState();
            prepareVisualization();
        });
    }

    private void resetState() {
        currentStep = 0;
        animationSteps.clear();
        isPlaying = false;
        btnPlay.setIconResource(R.drawable.ic_play);
        tvStatus.setText("Ready to visualize");
        tvStepCount.setText("Step 0/0");
        stepDescriptionContainer.setVisibility(View.GONE);
        showLoading(false);
    }

    // Visualization Preparation
    private void prepareVisualization() {
        showLoading(true);
        tvStatus.setText("Preparing visualization...");

        executorService.execute(() -> {
            animationSteps.clear();
            currentStep = 0;

            // Generate steps based on data type and algorithm
            switch (currentDataType) {
                case "Array":
                    prepareArrayAlgorithm();
                    break;
                case "Linked List":
                    prepareLinkedListAlgorithm();
                    break;
                case "Binary Tree":
                    prepareBinaryTreeAlgorithm();
                    break;
                case "Graph":
                    prepareGraphAlgorithm();
                    break;
                case "Stack":
                    prepareStackAlgorithm();
                    break;
                case "Queue":
                    prepareQueueAlgorithm();
                    break;
            }

            runOnUiThread(() -> {
                showLoading(false);
                if (!animationSteps.isEmpty()) {
                    tvStatus.setText("Ready with " + animationSteps.size() + " steps");
                    tvStepCount.setText("Step 1/" + animationSteps.size());
                    updateVisualization();
                    stepDescriptionContainer.setVisibility(View.VISIBLE);
                } else {
                    tvStatus.setText("No visualization steps generated");
                    noDataView.setVisibility(View.VISIBLE);
                }
                updateComplexityInfo();
            });
        });
    }

    // Array Algorithms
    private void prepareArrayAlgorithm() {
        switch (currentAlgorithm) {
            case "Bubble Sort":
                generateBubbleSortSteps();
                break;
            case "Selection Sort":
                generateSelectionSortSteps();
                break;
            case "Insertion Sort":
                generateInsertionSortSteps();
                break;
            case "Merge Sort":
                generateMergeSortSteps();
                break;
            case "Quick Sort":
                generateQuickSortSteps();
                break;
            case "Heap Sort":
                generateHeapSortSteps();
                break;
            case "Linear Search":
                generateLinearSearchSteps();
                break;
            case "Binary Search":
                generateBinarySearchSteps();
                break;
        }
    }

    private void generateBubbleSortSteps() {
        int[] arr = arrayData.clone();
        int n = arr.length;

        // Initial state
        addStep(arr, new HashMap<>(), new HashMap<>(), new ArrayList<>(), "Initial array");

        for (int i = 0; i < n - 1; i++) {
            // Start of pass
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(i, COLOR_SELECTED);
            Map<Integer, String> labels = new HashMap<>();
            labels.put(i, "Starting pass " + (i + 1));
            addStep(arr, highlights, labels, new ArrayList<>(), "Starting pass " + (i + 1));

            for (int j = 0; j < n - i - 1; j++) {
                // Compare step
                highlights.clear();
                labels.clear();
                highlights.put(j, COLOR_COMPARE);
                highlights.put(j + 1, COLOR_COMPARE);
                labels.put(j, "Comparing");
                labels.put(j + 1, "Comparing");
                addStep(arr, highlights, labels, new ArrayList<>(),
                    "Comparing arr[" + j + "]=" + arr[j] + " and arr[" + (j+1) + "]=" + arr[j+1]);

                if (arr[j] > arr[j + 1]) {
                    // Swap step
                    int temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;

                    highlights.clear();
                    labels.clear();
                    highlights.put(j, COLOR_SWAP);
                    highlights.put(j + 1, COLOR_SWAP);
                    labels.put(j, "Swapping");
                    labels.put(j + 1, "Swapping");
                    addStep(arr, highlights, labels, new ArrayList<>(),
                        "Swapped " + arr[j+1] + " and " + arr[j]);
                }
            }

            // Mark sorted element
            highlights.clear();
            labels.clear();
            highlights.put(n - i - 1, COLOR_SORTED);
            labels.put(n - i - 1, "Sorted");
            addStep(arr, highlights, labels, new ArrayList<>(),
                "Element at position " + (n - i - 1) + " is now in correct position");
        }

        // Final sorted state
        Map<Integer, Integer> finalHighlight = new HashMap<>();
        Map<Integer, String> finalLabels = new HashMap<>();
        for (int i = 0; i < n; i++) {
            finalHighlight.put(i, COLOR_SORTED);
            finalLabels.put(i, "Sorted");
        }
        addStep(arr, finalHighlight, finalLabels, new ArrayList<>(),
            "Array is completely sorted!");
    }

    private void generateSelectionSortSteps() {
        int[] arr = arrayData.clone();
        int n = arr.length;

        addStep(arr, new HashMap<>(), new HashMap<>(), new ArrayList<>(), "Initial array");

        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;

            // Select current position
            Map<Integer, Integer> highlights = new HashMap<>();
            Map<Integer, String> labels = new HashMap<>();
            highlights.put(i, COLOR_SELECTED);
            labels.put(i, "Current position");
            addStep(arr, highlights, labels, new ArrayList<>(),
                "Looking for minimum from position " + i);

            // Find minimum
            for (int j = i + 1; j < n; j++) {
                highlights.clear();
                labels.clear();
                highlights.put(i, COLOR_SELECTED);
                highlights.put(j, COLOR_COMPARE);
                highlights.put(minIdx, COLOR_CURRENT);
                addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
                    "Comparing with element at index " + j);

                if (arr[j] < arr[minIdx]) {
                    minIdx = j;
                    highlights.clear();
                    highlights.put(i, COLOR_SELECTED);
                    highlights.put(minIdx, COLOR_SELECTED);
                    addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
                        "New minimum found at index " + minIdx);
                }
            }

            // Swap if needed
            if (minIdx != i) {
                int temp = arr[minIdx];
                arr[minIdx] = arr[i];
                arr[i] = temp;

                highlights.clear();
                labels.clear();
                highlights.put(i, COLOR_SWAP);
                highlights.put(minIdx, COLOR_SWAP);
                addStep(arr, highlights, labels, new ArrayList<>(),
                    "Swapped minimum to position " + i);
            }

            // Mark sorted
            highlights.clear();
            labels.clear();
            highlights.put(i, COLOR_SORTED);
            labels.put(i, "Sorted");
            addStep(arr, highlights, labels, new ArrayList<>(),
                "Position " + i + " now has correct element");
        }

        // Final state
        Map<Integer, Integer> finalHighlight = new HashMap<>();
        finalHighlight.put(n - 1, COLOR_SORTED);
        addStep(arr, finalHighlight, new HashMap<>(), new ArrayList<>(),
            "Array is completely sorted!");
    }

    private void generateInsertionSortSteps() {
        int[] arr = arrayData.clone();
        int n = arr.length;

        addStep(arr, new HashMap<>(), new HashMap<>(), new ArrayList<>(), "Initial array");

        for (int i = 1; i < n; i++) {
            int key = arr[i];
            int j = i - 1;

            // Select key
            Map<Integer, Integer> highlights = new HashMap<>();
            Map<Integer, String> labels = new HashMap<>();
            highlights.put(i, COLOR_SELECTED);
            labels.put(i, "Key = " + key);
            addStep(arr, highlights, labels, new ArrayList<>(),
                "Selecting element at index " + i + " as key");

            // Shift elements
            while (j >= 0 && arr[j] > key) {
                highlights.clear();
                labels.clear();
                highlights.put(j, COLOR_COMPARE);
                highlights.put(j + 1, COLOR_SELECTED);
                addStep(arr, highlights, labels, new ArrayList<>(),
                    "Comparing key with arr[" + j + "]=" + arr[j]);

                arr[j + 1] = arr[j];
                j--;

                highlights.clear();
                if (j >= 0) highlights.put(j, COLOR_COMPARE);
                highlights.put(j + 2, COLOR_SWAP);
                addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
                    "Shifting element to the right");
            }

            // Insert key
            arr[j + 1] = key;

            highlights.clear();
            labels.clear();
            highlights.put(j + 1, COLOR_SORTED);
            addStep(arr, highlights, labels, new ArrayList<>(),
                "Inserted key at position " + (j + 1));
        }

        // Final state
        Map<Integer, Integer> finalHighlight = new HashMap<>();
        for (int i = 0; i < n; i++) {
            finalHighlight.put(i, COLOR_SORTED);
        }
        addStep(arr, finalHighlight, new HashMap<>(), new ArrayList<>(),
            "Array is completely sorted!");
    }

    private void generateMergeSortSteps() {
        int[] arr = arrayData.clone();
        mergeSortHelper(arr, 0, arr.length - 1, new int[arr.length], 0, arr.length - 1);

        // Final sorted state
        Map<Integer, Integer> finalHighlight = new HashMap<>();
        for (int i = 0; i < arr.length; i++) {
            finalHighlight.put(i, COLOR_SORTED);
        }
        addStep(arr, finalHighlight, new HashMap<>(), new ArrayList<>(),
            "Array is completely sorted!");
    }

    private void mergeSortHelper(int[] arr, int left, int right, int[] temp, int depthLeft, int depthRight) {
        if (left < right) {
            int mid = left + (right - left) / 2;

            // Show division
            Map<Integer, Integer> highlights = new HashMap<>();
            for (int i = left; i <= right; i++) {
                highlights.put(i, COLOR_SELECTED);
            }
            addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
                "Dividing segment [" + left + ", " + right + "]");

            // Sort left half
            mergeSortHelper(arr, left, mid, temp, depthLeft, depthRight);

            // Sort right half
            mergeSortHelper(arr, mid + 1, right, temp, depthLeft, depthRight);

            // Merge step
            highlights.clear();
            for (int i = left; i <= mid; i++) {
                highlights.put(i, COLOR_COMPARE);
            }
            for (int i = mid + 1; i <= right; i++) {
                highlights.put(i, COLOR_SWAP);
            }
            addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
                "Merging sorted halves");

            // Perform merge
            merge(arr, left, mid, right, temp);

            // Show merged result
            highlights.clear();
            for (int i = left; i <= right; i++) {
                highlights.put(i, COLOR_SORTED);
            }
            addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
                "Successfully merged segment [" + left + ", " + right + "]");
        }
    }

    private void merge(int[] arr, int left, int mid, int right, int[] temp) {
        int i = left, j = mid + 1, k = left;

        while (i <= mid && j <= right) {
            if (arr[i] <= arr[j]) {
                temp[k++] = arr[i++];
            } else {
                temp[k++] = arr[j++];
            }
        }

        while (i <= mid) temp[k++] = arr[i++];
        while (j <= right) temp[k++] = arr[j++];

        for (i = left; i <= right; i++) {
            arr[i] = temp[i];
        }
    }

    private void generateQuickSortSteps() {
        int[] arr = arrayData.clone();
        quickSortHelper(arr, 0, arr.length - 1);

        // Final sorted state
        Map<Integer, Integer> finalHighlight = new HashMap<>();
        for (int i = 0; i < arr.length; i++) {
            finalHighlight.put(i, COLOR_SORTED);
        }
        addStep(arr, finalHighlight, new HashMap<>(), new ArrayList<>(),
            "Array is completely sorted!");
    }

    private void quickSortHelper(int[] arr, int low, int high) {
        if (low < high) {
            // Show current segment
            Map<Integer, Integer> highlights = new HashMap<>();
            for (int i = low; i <= high; i++) {
                highlights.put(i, COLOR_SELECTED);
            }
            addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
                "Processing segment [" + low + ", " + high + "]");

            int pivotIndex = partition(arr, low, high);

            // Show pivot position
            highlights.clear();
            highlights.put(pivotIndex, COLOR_PIVOT);
            addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
                "Pivot placed at position " + pivotIndex);

            // Recursively sort
            quickSortHelper(arr, low, pivotIndex - 1);
            quickSortHelper(arr, pivotIndex + 1, high);
        }
    }

    private int partition(int[] arr, int low, int high) {
        int pivot = arr[high];
        int i = low - 1;

        // Show pivot selection
        Map<Integer, Integer> highlights = new HashMap<>();
        highlights.put(high, COLOR_PIVOT);
        addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
            "Selecting pivot: " + pivot);

        for (int j = low; j < high; j++) {
            highlights.clear();
            highlights.put(j, COLOR_COMPARE);
            highlights.put(high, COLOR_PIVOT);
            addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
                "Comparing arr[" + j + "]=" + arr[j] + " with pivot");

            if (arr[j] <= pivot) {
                i++;

                if (i != j) {
                    // Swap
                    int temp = arr[i];
                    arr[i] = arr[j];
                    arr[j] = temp;

                    highlights.clear();
                    highlights.put(i, COLOR_SWAP);
                    highlights.put(j, COLOR_SWAP);
                    highlights.put(high, COLOR_PIVOT);
                    addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
                        "Swapping elements at positions " + i + " and " + j);
                }
            }
        }

        // Place pivot
        int temp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = temp;

        highlights.clear();
        highlights.put(i + 1, COLOR_SWAP);
        highlights.put(high, COLOR_SWAP);
        addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
            "Placing pivot at correct position " + (i + 1));

        return i + 1;
    }

    private void generateHeapSortSteps() {
        int[] arr = arrayData.clone();
        int n = arr.length;

        addStep(arr, new HashMap<>(), new HashMap<>(), new ArrayList<>(), "Initial array");

        // Build max heap
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(arr, n, i, "Building Heap");
        }

        Map<Integer, Integer> highlights = new HashMap<>();
        for (int i = 0; i < n; i++) {
            highlights.put(i, COLOR_SELECTED);
        }
        addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
            "Max Heap built");

        // Extract elements
        for (int i = n - 1; i > 0; i--) {
            // Move root to end
            int temp = arr[0];
            arr[0] = arr[i];
            arr[i] = temp;

            highlights.clear();
            highlights.put(0, COLOR_SWAP);
            highlights.put(i, COLOR_SWAP);
            addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
                "Moving root to position " + i);

            // Mark sorted
            highlights.clear();
            highlights.put(i, COLOR_SORTED);
            addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
                "Element at position " + i + " is now sorted");

            // Heapify reduced heap
            heapify(arr, i, 0, "Heapifying");
        }

        // Final state
        highlights.clear();
        for (int i = 0; i < n; i++) {
            highlights.put(i, COLOR_SORTED);
        }
        addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
            "Array is completely sorted!");
    }

    private void heapify(int[] arr, int n, int i, String operation) {
        int largest = i;
        int left = 2 * i + 1;
        int right = 2 * i + 2;

        Map<Integer, Integer> highlights = new HashMap<>();
        highlights.put(i, COLOR_HEAP_ROOT);
        if (left < n) highlights.put(left, COLOR_COMPARE);
        if (right < n) highlights.put(right, COLOR_COMPARE);

        addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
            operation + " at index " + i);

        if (left < n && arr[left] > arr[largest]) {
            largest = left;
        }

        if (right < n && arr[right] > arr[largest]) {
            largest = right;
        }

        if (largest != i) {
            int temp = arr[i];
            arr[i] = arr[largest];
            arr[largest] = temp;

            highlights.clear();
            highlights.put(i, COLOR_SWAP);
            highlights.put(largest, COLOR_SWAP);
            addStep(arr, highlights, new HashMap<>(), new ArrayList<>(),
                "Swapping with child at position " + largest);

            heapify(arr, n, largest, operation);
        }
    }

    private void generateLinearSearchSteps() {
        int[] arr = arrayData.clone();
        Random random = new Random();
        int target = arr[random.nextInt(arr.length)];

        addStep(arr, new HashMap<>(), createLabel("Target: " + target),
            new ArrayList<>(), "Searching for: " + target);

        for (int i = 0; i < arr.length; i++) {
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(i, COLOR_COMPARE);

            if (arr[i] == target) {
                highlights.put(i, COLOR_SORTED);
                addStep(arr, highlights, createLabel("Found!"), new ArrayList<>(),
                    "Found " + target + " at index " + i);
                break;
            } else {
                addStep(arr, highlights, createLabel("Checking..."), new ArrayList<>(),
                    "Index " + i + ": " + arr[i] + " ≠ " + target);
            }
        }
    }

    private void generateBinarySearchSteps() {
        int[] arr = arrayData.clone();
        Arrays.sort(arr);
        Random random = new Random();
        int target = arr[random.nextInt(arr.length)];

        addStep(arr, new HashMap<>(), createLabel("Target: " + target + " (Sorted)"),
            new ArrayList<>(), "Binary Search for: " + target);

        int left = 0, right = arr.length - 1;

        while (left <= right) {
            int mid = left + (right - left) / 2;

            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(left, COLOR_COMPARE);
            highlights.put(right, COLOR_COMPARE);
            highlights.put(mid, COLOR_SELECTED);

            addStep(arr, highlights, createLabel("Mid = " + mid), new ArrayList<>(),
                "Checking middle element at index " + mid);

            if (arr[mid] == target) {
                highlights.clear();
                highlights.put(mid, COLOR_SORTED);
                addStep(arr, highlights, createLabel("Found!"), new ArrayList<>(),
                    "Found " + target + " at index " + mid);
                break;
            }

            if (arr[mid] < target) {
                left = mid + 1;
                addStep(arr, highlights, createLabel("Go Right"), new ArrayList<>(),
                    target + " > " + arr[mid] + ", search right half");
            } else {
                right = mid - 1;
                addStep(arr, highlights, createLabel("Go Left"), new ArrayList<>(),
                    target + " < " + arr[mid] + ", search left half");
            }
        }
    }

    // Linked List Algorithms
    private void prepareLinkedListAlgorithm() {
        switch (currentAlgorithm) {
            case "Traversal":
                generateLinkedListTraversal();
                break;
            case "Insert at Head":
                generateInsertAtHead();
                break;
            case "Insert at Tail":
                generateInsertAtTail();
                break;
            case "Reverse":
                generateReverseLinkedList();
                break;
        }
    }

    private void generateLinkedListTraversal() {
        Map<Integer, Integer> highlights = new HashMap<>();
        Map<Integer, String> labels = new HashMap<>();

        addStep(arrayData, highlights, labels, linkedListConnections,
            "Starting linked list traversal");

        for (int i = 0; i < arrayData.length; i++) {
            highlights.clear();
            labels.clear();
            highlights.put(i, COLOR_CURRENT);
            labels.put(i, "Current");

            if (i > 0) {
                highlights.put(i - 1, COLOR_VISITED);
            }

            addStep(arrayData, highlights, labels, linkedListConnections,
                "Visiting node " + i + ": " + arrayData[i]);
        }

        highlights.clear();
        labels.clear();
        for (int i = 0; i < arrayData.length; i++) {
            highlights.put(i, COLOR_VISITED);
            labels.put(i, "Visited");
        }
        addStep(arrayData, highlights, labels, linkedListConnections,
            "Traversal complete! Visited all nodes");
    }

    private void generateInsertAtHead() {
        // Create a new array with +1 element
        int[] newArray = new int[arrayData.length + 1];
        System.arraycopy(arrayData, 0, newArray, 1, arrayData.length);
        newArray[0] = new Random().nextInt(100) + 1;

        // Create new connections
        List<int[]> newConnections = new ArrayList<>();
        newConnections.add(new int[]{0, 1});
        for (int i = 1; i < newArray.length - 1; i++) {
            newConnections.add(new int[]{i, i + 1});
        }

        // Step 1: Show original
        addStep(arrayData, new HashMap<>(), new HashMap<>(), linkedListConnections,
            "Original linked list");

        // Step 2: Create new node
        Map<Integer, Integer> highlights = new HashMap<>();
        Map<Integer, String> labels = new HashMap<>();
        highlights.put(0, COLOR_SELECTED);
        labels.put(0, "New Node");
        addStep(newArray, highlights, labels, newConnections,
            "Creating new node with value " + newArray[0]);

        // Step 3: Link to old head
        highlights.clear();
        labels.clear();
        highlights.put(0, COLOR_SWAP);
        highlights.put(1, COLOR_COMPARE);
        addStep(newArray, highlights, labels, newConnections,
            "Linking new node to old head");

        // Step 4: Complete
        highlights.clear();
        labels.clear();
        highlights.put(0, COLOR_SORTED);
        addStep(newArray, highlights, labels, newConnections,
            "New node successfully inserted at head!");
    }

    private void generateInsertAtTail() {
        int[] newArray = new int[arrayData.length + 1];
        System.arraycopy(arrayData, 0, newArray, 0, arrayData.length);
        newArray[arrayData.length] = new Random().nextInt(100) + 1;

        List<int[]> newConnections = new ArrayList<>();
        for (int i = 0; i < arrayData.length - 1; i++) {
            newConnections.add(new int[]{i, i + 1});
        }
        newConnections.add(new int[]{arrayData.length - 1, arrayData.length});

        addStep(arrayData, new HashMap<>(), new HashMap<>(), linkedListConnections,
            "Original linked list");

        Map<Integer, Integer> highlights = new HashMap<>();
        Map<Integer, String> labels = new HashMap<>();
        highlights.put(arrayData.length, COLOR_SELECTED);
        labels.put(arrayData.length, "New Node");
        addStep(newArray, highlights, labels, newConnections,
            "Creating new tail node");

        highlights.clear();
        labels.clear();
        highlights.put(arrayData.length - 1, COLOR_SWAP);
        highlights.put(arrayData.length, COLOR_SWAP);
        addStep(newArray, highlights, labels, newConnections,
            "Linking old tail to new node");

        highlights.clear();
        labels.clear();
        highlights.put(arrayData.length, COLOR_SORTED);
        addStep(newArray, highlights, labels, newConnections,
            "New node successfully inserted at tail!");
    }

    private void generateReverseLinkedList() {
        // Show original
        addStep(arrayData, new HashMap<>(), new HashMap<>(), linkedListConnections,
            "Original linked list");

        // Create reversed connections
        List<int[]> reversedConnections = new ArrayList<>();
        for (int i = arrayData.length - 1; i > 0; i--) {
            reversedConnections.add(new int[]{i, i - 1});
        }

        // Step through reversal
        for (int i = arrayData.length - 1; i >= 0; i--) {
            Map<Integer, Integer> highlights = new HashMap<>();
            Map<Integer, String> labels = new HashMap<>();

            for (int j = arrayData.length - 1; j >= i; j--) {
                highlights.put(j, COLOR_VISITED);
            }
            highlights.put(i, COLOR_CURRENT);
            labels.put(i, "Processing");

            addStep(arrayData, highlights, labels, reversedConnections,
                "Processing node " + i);
        }

        // Final reversed list
        Map<Integer, Integer> finalHighlight = new HashMap<>();
        for (int i = 0; i < arrayData.length; i++) {
            finalHighlight.put(i, COLOR_SORTED);
        }
        addStep(arrayData, finalHighlight, new HashMap<>(), reversedConnections,
            "Linked list successfully reversed!");
    }

    // Binary Tree Algorithms
    private void prepareBinaryTreeAlgorithm() {
        switch (currentAlgorithm) {
            case "Inorder Traversal":
                generateInorderTraversal();
                break;
            case "Preorder Traversal":
                generatePreorderTraversal();
                break;
            case "Postorder Traversal":
                generatePostorderTraversal();
                break;
        }
    }

    private void generateInorderTraversal() {
        addStep(arrayData, new HashMap<>(), new HashMap<>(), treeConnections,
            "Starting Inorder Traversal (Left-Root-Right)");

        // Simulate inorder traversal
        inorderTraversal(0);
    }

    private void inorderTraversal(int index) {
        if (index >= arrayData.length) return;

        // Visit left child
        int left = 2 * index + 1;
        if (left < arrayData.length) {
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(index, COLOR_SELECTED);
            highlights.put(left, COLOR_COMPARE);
            addStep(arrayData, highlights, new HashMap<>(), treeConnections,
                "Going to left child of node " + index);
            inorderTraversal(left);
        }

        // Visit current node
        Map<Integer, Integer> highlights = new HashMap<>();
        highlights.put(index, COLOR_CURRENT);
        addStep(arrayData, highlights, new HashMap<>(), treeConnections,
            "Visiting node " + index + ": " + arrayData[index]);

        // Visit right child
        int right = 2 * index + 2;
        if (right < arrayData.length) {
            highlights.clear();
            highlights.put(index, COLOR_SELECTED);
            highlights.put(right, COLOR_COMPARE);
            addStep(arrayData, highlights, new HashMap<>(), treeConnections,
                "Going to right child of node " + index);
            inorderTraversal(right);
        }
    }

    private void generatePreorderTraversal() {
        addStep(arrayData, new HashMap<>(), new HashMap<>(), treeConnections,
            "Starting Preorder Traversal (Root-Left-Right)");

        preorderTraversal(0);
    }

    private void preorderTraversal(int index) {
        if (index >= arrayData.length) return;

        // Visit current node
        Map<Integer, Integer> highlights = new HashMap<>();
        highlights.put(index, COLOR_CURRENT);
        addStep(arrayData, highlights, new HashMap<>(), treeConnections,
            "Visiting node " + index + ": " + arrayData[index]);

        // Visit left child
        int left = 2 * index + 1;
        if (left < arrayData.length) {
            highlights.clear();
            highlights.put(index, COLOR_SELECTED);
            highlights.put(left, COLOR_COMPARE);
            addStep(arrayData, highlights, new HashMap<>(), treeConnections,
                "Going to left child");
            preorderTraversal(left);
        }

        // Visit right child
        int right = 2 * index + 2;
        if (right < arrayData.length) {
            highlights.clear();
            highlights.put(index, COLOR_SELECTED);
            highlights.put(right, COLOR_COMPARE);
            addStep(arrayData, highlights, new HashMap<>(), treeConnections,
                "Going to right child");
            preorderTraversal(right);
        }
    }

    private void generatePostorderTraversal() {
        addStep(arrayData, new HashMap<>(), new HashMap<>(), treeConnections,
            "Starting Postorder Traversal (Left-Right-Root)");

        postorderTraversal(0);
    }

    private void postorderTraversal(int index) {
        if (index >= arrayData.length) return;

        // Visit left child
        int left = 2 * index + 1;
        if (left < arrayData.length) {
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(index, COLOR_SELECTED);
            highlights.put(left, COLOR_COMPARE);
            addStep(arrayData, highlights, new HashMap<>(), treeConnections,
                "Going to left child");
            postorderTraversal(left);
        }

        // Visit right child
        int right = 2 * index + 2;
        if (right < arrayData.length) {
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(index, COLOR_SELECTED);
            highlights.put(right, COLOR_COMPARE);
            addStep(arrayData, highlights, new HashMap<>(), treeConnections,
                "Going to right child");
            postorderTraversal(right);
        }

        // Visit current node
        Map<Integer, Integer> highlights = new HashMap<>();
        highlights.put(index, COLOR_CURRENT);
        addStep(arrayData, highlights, new HashMap<>(), treeConnections,
            "Visiting node " + index + ": " + arrayData[index]);
    }

    // Graph Algorithms
    private void prepareGraphAlgorithm() {
        switch (currentAlgorithm) {
            case "BFS":
                generateBFS();
                break;
            case "DFS":
                generateDFS();
                break;
        }
    }

    private void generateBFS() {
        addStep(arrayData, new HashMap<>(), new HashMap<>(), graphConnections,
            "Starting Breadth-First Search (BFS)");

        boolean[] visited = new boolean[arrayData.length];
        Queue<Integer> queue = new LinkedList<>();
        queue.add(0);
        visited[0] = true;

        Map<Integer, Integer> highlights = new HashMap<>();
        highlights.put(0, COLOR_CURRENT);
        addStep(arrayData, highlights, new HashMap<>(), graphConnections,
            "Starting BFS from vertex 0");

        while (!queue.isEmpty()) {
            int current = queue.poll();

            // Process current vertex
            highlights.clear();
            for (int i = 0; i < arrayData.length; i++) {
                if (visited[i]) {
                    if (i == current) {
                        highlights.put(i, COLOR_CURRENT);
                    } else {
                        highlights.put(i, COLOR_VISITED);
                    }
                }
            }
            addStep(arrayData, highlights, new HashMap<>(), graphConnections,
                "Processing vertex " + current);

            // Visit neighbors
            for (int[] edge : graphConnections) {
                if (edge[0] == current && !visited[edge[1]]) {
                    queue.add(edge[1]);
                    visited[edge[1]] = true;

                    highlights.clear();
                    for (int i = 0; i < arrayData.length; i++) {
                        if (visited[i]) {
                            if (i == edge[1]) {
                                highlights.put(i, COLOR_SELECTED);
                            } else if (i == current) {
                                highlights.put(i, COLOR_CURRENT);
                            } else {
                                highlights.put(i, COLOR_VISITED);
                            }
                        }
                    }
                    addStep(arrayData, highlights, new HashMap<>(), graphConnections,
                        "Visiting neighbor vertex " + edge[1]);
                } else if (edge[1] == current && !visited[edge[0]]) {
                    queue.add(edge[0]);
                    visited[edge[0]] = true;

                    highlights.clear();
                    for (int i = 0; i < arrayData.length; i++) {
                        if (visited[i]) {
                            if (i == edge[0]) {
                                highlights.put(i, COLOR_SELECTED);
                            } else if (i == current) {
                                highlights.put(i, COLOR_CURRENT);
                            } else {
                                highlights.put(i, COLOR_VISITED);
                            }
                        }
                    }
                    addStep(arrayData, highlights, new HashMap<>(), graphConnections,
                        "Visiting neighbor vertex " + edge[0]);
                }
            }
        }

        // Final state
        highlights.clear();
        for (int i = 0; i < arrayData.length; i++) {
            highlights.put(i, COLOR_VISITED);
        }
        addStep(arrayData, highlights, new HashMap<>(), graphConnections,
            "BFS complete! All reachable vertices visited");
    }

    private void generateDFS() {
        addStep(arrayData, new HashMap<>(), new HashMap<>(), graphConnections,
            "Starting Depth-First Search (DFS)");

        boolean[] visited = new boolean[arrayData.length];
        dfsHelper(0, visited, 0);

        // Final state
        Map<Integer, Integer> highlights = new HashMap<>();
        for (int i = 0; i < arrayData.length; i++) {
            if (visited[i]) {
                highlights.put(i, COLOR_VISITED);
            }
        }
        addStep(arrayData, highlights, new HashMap<>(), graphConnections,
            "DFS complete!");
    }

    private void dfsHelper(int vertex, boolean[] visited, int depth) {
        visited[vertex] = true;

        // Show current vertex
        Map<Integer, Integer> highlights = new HashMap<>();
        highlights.put(vertex, COLOR_CURRENT);
        for (int i = 0; i < arrayData.length; i++) {
            if (visited[i] && i != vertex) {
                highlights.put(i, COLOR_VISITED);
            }
        }
        addStep(arrayData, highlights, new HashMap<>(), graphConnections,
            "Visiting vertex " + vertex + " (depth: " + depth + ")");

        // Visit neighbors
        for (int[] edge : graphConnections) {
            int neighbor = -1;
            if (edge[0] == vertex && !visited[edge[1]]) {
                neighbor = edge[1];
            } else if (edge[1] == vertex && !visited[edge[0]]) {
                neighbor = edge[0];
            }

            if (neighbor != -1) {
                highlights.clear();
                highlights.put(vertex, COLOR_SELECTED);
                highlights.put(neighbor, COLOR_COMPARE);
                for (int i = 0; i < arrayData.length; i++) {
                    if (visited[i] && i != vertex && i != neighbor) {
                        highlights.put(i, COLOR_VISITED);
                    }
                }
                addStep(arrayData, highlights, new HashMap<>(), graphConnections,
                    "Exploring neighbor vertex " + neighbor);

                dfsHelper(neighbor, visited, depth + 1);

                // Backtrack
                highlights.clear();
                highlights.put(vertex, COLOR_CURRENT);
                highlights.put(neighbor, COLOR_VISITED);
                for (int i = 0; i < arrayData.length; i++) {
                    if (visited[i] && i != vertex && i != neighbor) {
                        highlights.put(i, COLOR_VISITED);
                    }
                }
                addStep(arrayData, highlights, new HashMap<>(), graphConnections,
                    "Backtracking to vertex " + vertex);
            }
        }
    }

    // Stack Algorithms
    private void prepareStackAlgorithm() {
        switch (currentAlgorithm) {
            case "Push":
                generateStackPush();
                break;
            case "Pop":
                generateStackPop();
                break;
        }
    }

    private void generateStackPush() {
        // Show original stack
        addStep(arrayData, new HashMap<>(), new HashMap<>(), new ArrayList<>(),
            "Original Stack (Top: " + arrayData[arrayData.length - 1] + ")");

        // Create new array with pushed element
        int[] newArray = new int[arrayData.length + 1];
        System.arraycopy(arrayData, 0, newArray, 0, arrayData.length);
        newArray[arrayData.length] = new Random().nextInt(100) + 1;

        // Highlight top element
        Map<Integer, Integer> highlights = new HashMap<>();
        Map<Integer, String> labels = new HashMap<>();
        highlights.put(arrayData.length, COLOR_SELECTED);
        labels.put(arrayData.length, "Pushing");
        addStep(newArray, highlights, labels, new ArrayList<>(),
            "Pushing new element: " + newArray[arrayData.length]);

        // Mark as new top
        highlights.clear();
        labels.clear();
        highlights.put(arrayData.length, COLOR_SORTED);
        labels.put(arrayData.length, "New Top");
        addStep(newArray, highlights, labels, new ArrayList<>(),
            "Push complete! New top: " + newArray[arrayData.length]);
    }

    private void generateStackPop() {
        // Show original stack
        addStep(arrayData, new HashMap<>(), new HashMap<>(), new ArrayList<>(),
            "Original Stack (Top: " + arrayData[arrayData.length - 1] + ")");

        // Highlight top element
        Map<Integer, Integer> highlights = new HashMap<>();
        Map<Integer, String> labels = new HashMap<>();
        highlights.put(arrayData.length - 1, COLOR_SELECTED);
        labels.put(arrayData.length - 1, "Popping");
        addStep(arrayData, highlights, labels, new ArrayList<>(),
            "Popping top element: " + arrayData[arrayData.length - 1]);

        // Create new array without top
        int[] newArray = new int[arrayData.length - 1];
        System.arraycopy(arrayData, 0, newArray, 0, arrayData.length - 1);

        // Show new top
        highlights.clear();
        labels.clear();
        if (newArray.length > 0) {
            highlights.put(newArray.length - 1, COLOR_SORTED);
            labels.put(newArray.length - 1, "New Top");
            addStep(newArray, highlights, labels, new ArrayList<>(),
                "Pop complete! New top: " + newArray[newArray.length - 1]);
        } else {
            addStep(newArray, highlights, labels, new ArrayList<>(),
                "Pop complete! Stack is now empty");
        }
    }

    // Queue Algorithms
    private void prepareQueueAlgorithm() {
        switch (currentAlgorithm) {
            case "Enqueue":
                generateQueueEnqueue();
                break;
            case "Dequeue":
                generateQueueDequeue();
                break;
        }
    }

    private void generateQueueEnqueue() {
        // Show original queue
        addStep(arrayData, new HashMap<>(), new HashMap<>(), new ArrayList<>(),
            "Original Queue (Front: " + arrayData[0] + ", Rear: " +
                arrayData[arrayData.length - 1] + ")");

        // Create new array with enqueued element
        int[] newArray = new int[arrayData.length + 1];
        System.arraycopy(arrayData, 0, newArray, 0, arrayData.length);
        newArray[arrayData.length] = new Random().nextInt(100) + 1;

        // Highlight new element
        Map<Integer, Integer> highlights = new HashMap<>();
        Map<Integer, String> labels = new HashMap<>();
        highlights.put(arrayData.length, COLOR_SELECTED);
        labels.put(arrayData.length, "Enqueuing");
        addStep(newArray, highlights, labels, new ArrayList<>(),
            "Enqueuing new element: " + newArray[arrayData.length]);

        // Mark as new rear
        highlights.clear();
        labels.clear();
        highlights.put(0, COLOR_COMPARE);
        highlights.put(arrayData.length, COLOR_SORTED);
        labels.put(0, "Front");
        labels.put(arrayData.length, "New Rear");
        addStep(newArray, highlights, labels, new ArrayList<>(),
            "Enqueue complete! New rear: " + newArray[arrayData.length]);
    }

    private void generateQueueDequeue() {
        // Show original queue
        addStep(arrayData, new HashMap<>(), new HashMap<>(), new ArrayList<>(),
            "Original Queue (Front: " + arrayData[0] + ", Rear: " +
                arrayData[arrayData.length - 1] + ")");

        // Highlight front element
        Map<Integer, Integer> highlights = new HashMap<>();
        Map<Integer, String> labels = new HashMap<>();
        highlights.put(0, COLOR_SELECTED);
        labels.put(0, "Dequeuing");
        addStep(arrayData, highlights, labels, new ArrayList<>(),
            "Dequeuing front element: " + arrayData[0]);

        // Create new array without front
        int[] newArray = new int[arrayData.length - 1];
        System.arraycopy(arrayData, 1, newArray, 0, arrayData.length - 1);

        // Show new front
        highlights.clear();
        labels.clear();
        if (newArray.length > 0) {
            highlights.put(0, COLOR_SORTED);
            labels.put(0, "New Front");
            addStep(newArray, highlights, labels, new ArrayList<>(),
                "Dequeue complete! New front: " + newArray[0]);
        } else {
            addStep(newArray, highlights, labels, new ArrayList<>(),
                "Dequeue complete! Queue is now empty");
        }
    }

    // Helper Methods
    private Map<Integer, String> createLabel(String text) {
        Map<Integer, String> labels = new HashMap<>();
        // For single element highlighting
        return labels;
    }

    private void addStep(int[] data, Map<Integer, Integer> highlights,
                         Map<Integer, String> labels, List<int[]> connections,
                         String description) {
        animationSteps.add(new VisualizationStep(data, highlights, labels, connections, description));
    }

    private void updateComplexityInfo() {
        String complexity = "";

        switch (currentAlgorithm) {
            case "Bubble Sort":
                complexity = "Time: O(n²) avg/worst, O(n) best | Space: O(1)";
                break;
            case "Selection Sort":
                complexity = "Time: O(n²) all cases | Space: O(1)";
                break;
            case "Insertion Sort":
                complexity = "Time: O(n²) avg/worst, O(n) best | Space: O(1)";
                break;
            case "Merge Sort":
                complexity = "Time: O(n log n) all cases | Space: O(n)";
                break;
            case "Quick Sort":
                complexity = "Time: O(n log n) avg, O(n²) worst | Space: O(log n)";
                break;
            case "Heap Sort":
                complexity = "Time: O(n log n) all cases | Space: O(1)";
                break;
            case "Linear Search":

                complexity = "Time: O(n) | Space: O(1)";
                break;
            case "Binary Search":
                complexity = "Time: O(log n) | Space: O(1)";
                break;
            case "BFS":
            case "DFS":
                complexity = "Time: O(V + E) | Space: O(V)";
                break;
            default:
                complexity = "Complexity varies based on operation";
        }

        tvComplexity.setText(complexity);
    }

    // Control Methods
    private void togglePlay() {
        if (animationSteps.isEmpty()) {
            showToast("No visualization data available");
            return;
        }

        if (currentStep >= animationSteps.size() - 1) {
            resetVisualization();
        }

        if (!isPlaying) {
            startAnimation();
            btnPlay.setIconResource(R.drawable.ic_pause);
            isPlaying = true;
        } else {
            stopAnimation();
            btnPlay.setIconResource(R.drawable.ic_play);
            isPlaying = false;
        }
    }
    private void setupSpinners() {
        // Data type spinner
        String[] dataTypes = {"Array", "Linked List", "Binary Tree", "Graph", "Stack", "Queue"};
        ArrayAdapter<String> dataTypeAdapter = new ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_item, dataTypes) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                if (view instanceof TextView) {
                    ((TextView) view).setTextColor(getColor(R.color.text_primary));
                }
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                if (view instanceof TextView) {
                    ((TextView) view).setTextColor(getColor(R.color.text_primary));
                    view.setBackgroundColor(getColor(R.color.surface_dark));
                }
                return view;
            }
        };
        dataTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDataType.setAdapter(dataTypeAdapter);

        // Data type selection listener
        spinnerDataType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentDataType = parent.getItemAtPosition(position).toString();
                updateAlgorithmList();
                generateDataStructure();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Initial algorithm list
        updateAlgorithmList();
    }

    private void updateAlgorithmList() {
        String[] algorithms = getAlgorithmsForDataType(currentDataType);

        ArrayAdapter<String> algorithmAdapter = new ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_item, algorithms) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                if (view instanceof TextView) {
                    ((TextView) view).setTextColor(getColor(R.color.text_primary));
                }
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                if (view instanceof TextView) {
                    ((TextView) view).setTextColor(getColor(R.color.text_primary));
                    view.setBackgroundColor(getColor(R.color.surface_dark));
                }
                return view;
            }
        };

        algorithmAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAlgorithm.setAdapter(algorithmAdapter);

        spinnerAlgorithm.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentAlgorithm = parent.getItemAtPosition(position).toString();
                updateComplexityInfo();
                updateVisualizerTitle();
                prepareVisualization();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    private void toggleAutoPlay() {
        autoPlayMode = !autoPlayMode;
        if (autoPlayMode) {
            btnAutoPlay.setBackgroundColor(getColor(R.color.primary));
            btnAutoPlay.setTextColor(getColor(R.color.white));
            showToast("Auto-play enabled");
        } else {
            btnAutoPlay.setBackgroundColor(getColor(R.color.surface_dark));
            btnAutoPlay.setTextColor(getColor(R.color.text_primary));
            showToast("Auto-play disabled");
        }
    }

    private void startAnimation() {
        if (animator != null && animator.isRunning()) {
            animator.cancel();
        }

        long duration = (long) (1000 / sliderSpeed.getValue());

        animator = ValueAnimator.ofInt(currentStep, animationSteps.size() - 1);
        animator.setDuration(duration * (animationSteps.size() - currentStep));
        animator.setInterpolator(new AccelerateDecelerateInterpolator());

        animator.addUpdateListener(animation -> {
            int step = (int) animation.getAnimatedValue();
            currentStep = step;
            updateVisualization();
            updateStepInfo();
        });

        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                isPlaying = false;
                btnPlay.setIconResource(R.drawable.ic_play);
                showToast("Animation complete");
            }
        });

        animator.start();
    }

    private void stopAnimation() {
        if (animator != null && animator.isRunning()) {
            animator.cancel();
        }
    }

    private void stepForward() {
        if (currentStep < animationSteps.size() - 1) {
            currentStep++;
            updateVisualization();
            updateStepInfo();
        } else {
            showToast("Reached the last step");
        }
    }

    private void stepBackward() {
        if (currentStep > 0) {
            currentStep--;
            updateVisualization();
            updateStepInfo();
        } else {
            showToast("Already at the first step");
        }
    }

    private void updateStepInfo() {
        tvStepCount.setText("Step " + (currentStep + 1) + "/" + animationSteps.size());
        if (!animationSteps.isEmpty() && currentStep < animationSteps.size()) {
            VisualizationStep step = animationSteps.get(currentStep);
            tvStepDescription.setText(step.description);
        }
    }

    private void updateVisualization() {
        if (!animationSteps.isEmpty() && currentStep < animationSteps.size()) {
            VisualizationStep step = animationSteps.get(currentStep);
            arrayData = step.data;
            canvasView.setArrayData(arrayData);
            canvasView.setHighlights(step.highlights);
            canvasView.setElementLabels(step.labels);
            canvasView.setConnections(step.connections);
            canvasView.invalidate();
            tvStepDescription.setText(step.description);
        }
    }

    private void resetVisualization() {
        currentStep = 0;
        isPlaying = false;
        btnPlay.setIconResource(R.drawable.ic_play);

        if (!animationSteps.isEmpty()) {
            VisualizationStep step = animationSteps.get(0);
            arrayData = step.data;
            canvasView.setArrayData(arrayData);
            canvasView.setHighlights(step.highlights);
            canvasView.setElementLabels(step.labels);
            canvasView.setConnections(step.connections);
            canvasView.invalidate();
            tvStatus.setText("Ready: " + animationSteps.size() + " steps");
            tvStepCount.setText("Step 1/" + animationSteps.size());
            tvStepDescription.setText(step.description);
            stepDescriptionContainer.setVisibility(View.VISIBLE);
        }
    }

    private void showLoading(boolean show) {
        loadingOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) {
            noDataView.setVisibility(View.GONE);
        }
    }

    private void showAlgorithmInfo() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(currentAlgorithm)
            .setMessage(getAlgorithmDescription(currentAlgorithm))
            .setPositiveButton("OK", null)
            .show();
    }

    private String getAlgorithmDescription(String algorithm) {
        switch (algorithm) {
            case "Bubble Sort":
                return "Repeatedly compares adjacent elements and swaps them if they are in the wrong order.";
            case "Selection Sort":
                return "Selects the smallest element from unsorted portion and swaps it with the first unsorted element.";
            case "Insertion Sort":
                return "Builds the final sorted array one item at a time by comparisons and insertions.";
            case "Merge Sort":
                return "Divides array into halves, sorts them recursively, then merges the sorted halves.";
            case "Quick Sort":
                return "Selects a pivot element, partitions array around pivot, recursively sorts partitions.";
            case "Heap Sort":
                return "Builds a max heap from array, repeatedly extracts maximum element to sort array.";
            case "Linear Search":
                return "Searches for element by checking each element sequentially.";
            case "Binary Search":
                return "Searches sorted array by repeatedly dividing search interval in half.";
            case "BFS":
                return "Explores graph level by level, uses queue data structure.";
            case "DFS":
                return "Explores graph depth-first, uses stack (recursion).";
            default:
                return "Step-by-step visualization of the algorithm.";
        }
    }

    private void showCodeSnippet() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Code Snippet: " + currentAlgorithm)
            .setMessage(getAlgorithmCode(currentAlgorithm))
            .setPositiveButton("Close", null)
            .show();
    }

    private String getAlgorithmCode(String algorithm) {
        switch (algorithm) {
            case "Bubble Sort":
                return "for (int i = 0; i < n-1; i++) {\n" +
                    "  for (int j = 0; j < n-i-1; j++) {\n" +
                    "    if (arr[j] > arr[j+1]) {\n" +
                    "      swap(arr[j], arr[j+1]);\n" +
                    "    }\n" +
                    "  }\n" +
                    "}";
            case "Selection Sort":
                return "for (int i = 0; i < n-1; i++) {\n" +
                    "  int minIdx = i;\n" +
                    "  for (int j = i+1; j < n; j++) {\n" +
                    "    if (arr[j] < arr[minIdx]) {\n" +
                    "      minIdx = j;\n" +
                    "    }\n" +
                    "  }\n" +
                    "  swap(arr[i], arr[minIdx]);\n" +
                    "}";
            // Add more code snippets as needed
            default:
                return "Code implementation for " + algorithm;
        }
    }

    private void showSettings() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Visualizer Settings")
            .setItems(new String[]{"Change Theme", "Adjust Speed", "Reset Defaults"},
                (dialog, which) -> {
                    switch (which) {
                        case 0:
                            showToast("Theme settings coming soon");
                            break;
                        case 1:
                            sliderSpeed.setValue(2.0f);
                            showToast("Speed reset to default");
                            break;
                        case 2:
                            resetVisualization();
                            showToast("Reset to default settings");
                            break;
                    }
                })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (animator != null && animator.isRunning()) {
            animator.cancel();
        }
        executorService.shutdown();
    }
}

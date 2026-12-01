package com.example.codedeeply.dsa;

import android.animation.ValueAnimator;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import com.example.codedeeply.R;
import com.example.codedeeply.navigation.AppNavigator;
import com.example.codedeeply.util.AccountPreferences;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.Slider;
import java.util.*;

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
    private int[] sourceData;
    private List<VisualizationStep> animationSteps = new ArrayList<>();
    private int currentStep = 0;
    private boolean isPlaying = false;
    private boolean autoPlayMode = false;
    private ValueAnimator animator;
    private boolean cancellingAnimation;
    private final Handler animationHandler = new Handler(Looper.getMainLooper());
    private final Runnable autoPlayRunnable = () -> {
        if (!autoPlayMode || isFinishing() || animationSteps.isEmpty()) return;
        currentStep = 0;
        updateVisualization();
        updateStepInfo();
        startAnimation();
        isPlaying = true;
        btnPlay.setIconResource(R.drawable.ic_pause);
    };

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

        String requestedType = getIntent().getStringExtra(AppNavigator.EXTRA_DATA_TYPE);
        if (requestedType != null) currentDataType = normalizeDataType(requestedType);

        initializeViews();
        setupSpinners();
        setupListeners();
        setupSliders();

        // Generate a matching sample for the selected data structure. This also
        // makes topic deep-links such as "Arrays" or "Trees" open useful data.
        generateDataStructure();
        updateVisualizerTitle();
        updateComplexityInfo();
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
                    "Delete Node", "Reverse", "Find Middle", "Detect Cycle"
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
        btnGenerate.setOnClickListener(v -> generateDataStructure());
        btnPlay.setOnClickListener(v -> togglePlay());
        btnStep.setOnClickListener(v -> stepForward());
        btnStepBack.setOnClickListener(v -> stepBackward());
        btnReset.setOnClickListener(v -> resetVisualization());
        btnAutoPlay.setOnClickListener(v -> toggleAutoPlay());
        btnShowCode.setOnClickListener(v -> showCodeSnippet());
        btnSettings.setOnClickListener(v -> showSettings());

    }

    private String normalizeDataType(String requested) {
        String value = requested.trim().toLowerCase(Locale.ROOT);
        if (value.contains("array")) return "Array";
        if (value.contains("linked")) return "Linked List";
        if (value.contains("tree")) return "Binary Tree";
        if (value.contains("graph")) return "Graph";
        if (value.contains("stack")) return "Stack";
        if (value.contains("queue")) return "Queue";
        return "Array";
    }

    private void setupSliders() {
        // Speed slider
        sliderSpeed.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                tvSpeedValue.setText(String.format("%.1fx", value));
                if (animator != null && animator.isRunning()) {
                    animator.setDuration((long) (1000 / value)
                            * Math.max(1, animationSteps.size() - currentStep));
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

        canvasView.setArrayData(arrayData);
        canvasView.setHighlights(new HashMap<>());
        canvasView.setElementLabels(new HashMap<>());
        canvasView.setNodeLabels(new HashMap<>());
        canvasView.setConnections(new ArrayList<>());
        canvasView.setDataType("Array");
        canvasView.invalidate();

        resetState();
        prepareVisualization();
    }

    private void generateDataStructure() {
        showLoading(true);
        switch (currentDataType) {
            case "Array": generateRandomArray(); break;
            case "Linked List": generateLinkedList(); break;
            case "Binary Tree": generateBinaryTree(); break;
            case "Graph": generateGraph(); break;
            case "Stack": generateStack(); break;
            case "Queue": generateQueue(); break;
            default:
                currentDataType = "Array";
                generateRandomArray();
                break;
        }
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

        canvasView.setArrayData(arrayData);
        canvasView.setConnections(linkedListConnections);
        canvasView.setElementLabels(new HashMap<>());
        canvasView.setNodeLabels(new HashMap<>());
        canvasView.setDataType("Linked List");
        canvasView.invalidate();
        resetState();
        prepareVisualization();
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

        canvasView.setArrayData(arrayData);
        canvasView.setConnections(treeConnections);
        canvasView.setElementLabels(new HashMap<>());
        canvasView.setNodeLabels(new HashMap<>());
        canvasView.setDataType("Binary Tree");
        canvasView.invalidate();
        resetState();
        prepareVisualization();
    }

    private void generateGraph() {
        arrayData = new int[]{0, 1, 2, 3, 4, 5};
        // A connected, weighted DAG keeps BFS/DFS, Dijkstra and topological
        // sort deterministic and guarantees that every vertex is reachable.
        graphConnections.clear();
        graphWeights.clear();
        int[][] edges = {
                {0, 1, 4}, {0, 2, 2}, {1, 3, 5}, {2, 3, 8},
                {2, 4, 10}, {3, 5, 6}, {4, 5, 3}
        };
        for (int[] edge : edges) {
            graphConnections.add(edge);
            graphWeights.add(edge[2]);
        }

        canvasView.setArrayData(arrayData);
        canvasView.setConnections(graphConnections);
        canvasView.setElementLabels(new HashMap<>());
        canvasView.setNodeLabels(new HashMap<>());
        canvasView.setDataType("Graph");
        canvasView.invalidate();
        resetState();
        prepareVisualization();
    }

    private void generateStack() {
        Random random = new Random();
        int size = 5;
        arrayData = new int[size];

        for (int i = 0; i < size; i++) {
            arrayData[i] = 10 + random.nextInt(91);
        }

        canvasView.setArrayData(arrayData);
        canvasView.setConnections(new ArrayList<>());
        canvasView.setElementLabels(new HashMap<>());
        canvasView.setNodeLabels(new HashMap<>());
        canvasView.setDataType("Stack");
        canvasView.invalidate();
        resetState();
        prepareVisualization();
    }

    private void generateQueue() {
        Random random = new Random();
        int size = 6;
        arrayData = new int[size];

        for (int i = 0; i < size; i++) {
            arrayData[i] = 10 + random.nextInt(91);
        }

        canvasView.setArrayData(arrayData);
        canvasView.setConnections(new ArrayList<>());
        canvasView.setElementLabels(new HashMap<>());
        canvasView.setNodeLabels(new HashMap<>());
        canvasView.setDataType("Queue");
        canvasView.invalidate();
        resetState();
        prepareVisualization();
    }

    private void resetState() {
        stopAnimation();
        animationHandler.removeCallbacks(autoPlayRunnable);
        autoPlayMode = false;
        btnAutoPlay.setBackgroundColor(getColor(R.color.surface_dark));
        btnAutoPlay.setTextColor(getColor(R.color.text_primary));
        sourceData = arrayData == null ? null : arrayData.clone();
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
        stopAnimation();
        animationHandler.removeCallbacks(autoPlayRunnable);
        isPlaying = false;
        autoPlayMode = false;
        btnPlay.setIconResource(R.drawable.ic_play);
        btnAutoPlay.setBackgroundColor(getColor(R.color.surface_dark));
        btnAutoPlay.setTextColor(getColor(R.color.text_primary));
        animationSteps.clear();
        currentStep = 0;
        tvStepCount.setText("Step 0/0");
        stepDescriptionContainer.setVisibility(View.GONE);

        if (sourceData != null) arrayData = sourceData.clone();
        if (arrayData == null || arrayData.length == 0) {
            showLoading(false);
            noDataView.setVisibility(View.VISIBLE);
            tvStatus.setText("Generate data to start this visualization");
            return;
        }
        showLoading(true);
        tvStatus.setText("Preparing visualization...");

        // The demo structures are deliberately small; generating their snapshots
        // synchronously prevents stale work when users switch algorithms quickly.
        switch (currentDataType) {
            case "Array": prepareArrayAlgorithm(); break;
            case "Linked List": prepareLinkedListAlgorithm(); break;
            case "Binary Tree": prepareBinaryTreeAlgorithm(); break;
            case "Graph": prepareGraphAlgorithm(); break;
            case "Stack": prepareStackAlgorithm(); break;
            case "Queue": prepareQueueAlgorithm(); break;
        }

        showLoading(false);
        if (!animationSteps.isEmpty()) {
            tvStatus.setText("Ready with " + animationSteps.size() + " steps");
            updateVisualization();
            updateStepInfo();
            stepDescriptionContainer.setVisibility(View.VISIBLE);
        } else {
            tvStatus.setText("No steps available for this selection");
            stepDescriptionContainer.setVisibility(View.GONE);
            noDataView.setVisibility(View.VISIBLE);
        }
        updateComplexityInfo();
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
        Map<Integer, String> targetLabel = new HashMap<>();
        targetLabel.put(0, "Target " + target);
        addStep(arr, new HashMap<>(), targetLabel,
            new ArrayList<>(), "Searching for value " + target);

        for (int i = 0; i < arr.length; i++) {
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(i, COLOR_COMPARE);

            if (arr[i] == target) {
                highlights.put(i, COLOR_SORTED);
                Map<Integer, String> foundLabel = new HashMap<>();
                foundLabel.put(i, "Found");
                addStep(arr, highlights, foundLabel, new ArrayList<>(),
                    "Found " + target + " at index " + i);
                break;
            } else {
                Map<Integer, String> checkingLabel = new HashMap<>();
                checkingLabel.put(i, "Checking");
                addStep(arr, highlights, checkingLabel, new ArrayList<>(),
                    "Index " + i + ": " + arr[i] + " ≠ " + target);
            }
        }
    }

    private void generateBinarySearchSteps() {
        int[] arr = arrayData.clone();
        Arrays.sort(arr);
        Random random = new Random();
        int target = arr[random.nextInt(arr.length)];
        int targetIndex = Arrays.binarySearch(arr, target);
        Map<Integer, String> targetLabel = new HashMap<>();
        targetLabel.put(targetIndex, "Target " + target);
        addStep(arr, new HashMap<>(), targetLabel,
            new ArrayList<>(), "The data is sorted for binary search; find " + target);

        int left = 0, right = arr.length - 1;

        while (left <= right) {
            int mid = left + (right - left) / 2;

            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(left, COLOR_COMPARE);
            highlights.put(right, COLOR_COMPARE);
            highlights.put(mid, COLOR_SELECTED);
            Map<Integer, String> midLabel = new HashMap<>();
            midLabel.put(mid, "Mid");
            addStep(arr, highlights, midLabel, new ArrayList<>(),
                "Checking middle element at index " + mid);

            if (arr[mid] == target) {
                highlights.clear();
                highlights.put(mid, COLOR_SORTED);
                Map<Integer, String> foundLabel = new HashMap<>();
                foundLabel.put(mid, "Found");
                addStep(arr, highlights, foundLabel, new ArrayList<>(),
                    "Found " + target + " at index " + mid);
                break;
            }

            if (arr[mid] < target) {
                left = mid + 1;
                Map<Integer, String> directionLabel = new HashMap<>();
                directionLabel.put(mid, "Go right");
                addStep(arr, highlights, directionLabel, new ArrayList<>(),
                    target + " > " + arr[mid] + ", search right half");
            } else {
                right = mid - 1;
                Map<Integer, String> directionLabel = new HashMap<>();
                directionLabel.put(mid, "Go left");
                addStep(arr, highlights, directionLabel, new ArrayList<>(),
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
            case "Delete Node":
                generateDeleteLinkedListNode();
                break;
            case "Reverse":
                generateReverseLinkedList();
                break;
            case "Find Middle":
                generateFindMiddleNode();
                break;
            case "Detect Cycle":
                generateLinkedListCycleDetection();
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

    private void generateDeleteLinkedListNode() {
        int index = arrayData.length / 2;
        addStep(arrayData, new HashMap<>(), new HashMap<>(), linkedListConnections,
                "Original list: " + arrayData.length + " nodes");
        Map<Integer, Integer> selected = new HashMap<>();
        selected.put(index, COLOR_SWAP);
        Map<Integer, String> selectedLabels = new HashMap<>();
        selectedLabels.put(index, "Delete");
        addStep(arrayData, selected, selectedLabels, linkedListConnections,
                "Remove node at index " + index + " with value " + arrayData[index]);

        int[] updated = removeAt(arrayData, index);
        List<int[]> updatedConnections = linearConnections(updated.length);
        Map<Integer, Integer> finalHighlights = new HashMap<>();
        if (updated.length > 0) finalHighlights.put(Math.min(index, updated.length - 1), COLOR_SORTED);
        addStep(updated, finalHighlights, new HashMap<>(), updatedConnections,
                "Node removed and neighboring links reconnected");
    }

    private void generateFindMiddleNode() {
        addStep(arrayData, new HashMap<>(), new HashMap<>(), linkedListConnections,
                "Slow and fast pointers start at the head");
        int slow = 0;
        int fast = 0;
        while (fast + 1 < arrayData.length) {
            slow++;
            fast = Math.min(arrayData.length - 1, fast + 2);
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(slow, COLOR_CURRENT);
            highlights.put(fast, COLOR_COMPARE);
            Map<Integer, String> labels = new HashMap<>();
            labels.put(slow, "Slow");
            labels.put(fast, "Fast");
            addStep(arrayData, highlights, labels, linkedListConnections,
                    "Slow moves one node; fast moves two nodes");
        }
        Map<Integer, Integer> found = new HashMap<>();
        found.put(slow, COLOR_SORTED);
        Map<Integer, String> label = new HashMap<>();
        label.put(slow, "Middle");
        addStep(arrayData, found, label, linkedListConnections,
                "Middle node is at index " + slow + " (value " + arrayData[slow] + ")");
    }

    private void generateLinkedListCycleDetection() {
        List<int[]> cycleLinks = linearConnections(arrayData.length);
        int cycleEntry = Math.min(2, arrayData.length - 1);
        cycleLinks.add(new int[]{arrayData.length - 1, cycleEntry});
        addStep(arrayData, new HashMap<>(), new HashMap<>(), cycleLinks,
                "Cycle example: tail points back to node " + cycleEntry);

        int slow = 0;
        int fast = 0;
        while (true) {
            slow = nextCycleIndex(slow, arrayData.length, cycleEntry);
            fast = nextCycleIndex(fast, arrayData.length, cycleEntry);
            fast = nextCycleIndex(fast, arrayData.length, cycleEntry);
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(slow, COLOR_CURRENT);
            highlights.put(fast, COLOR_COMPARE);
            Map<Integer, String> labels = new HashMap<>();
            labels.put(slow, "Slow");
            labels.put(fast, "Fast");
            addStep(arrayData, highlights, labels, cycleLinks,
                    "Slow pointer at " + slow + "; fast pointer at " + fast);
            if (slow == fast) {
                highlights.put(slow, COLOR_SWAP);
                labels.put(slow, "Meet");
                addStep(arrayData, highlights, labels, cycleLinks,
                        "Cycle detected: both pointers meet at node " + slow);
                break;
            }
        }
    }

    private int nextCycleIndex(int index, int size, int cycleEntry) {
        return index == size - 1 ? cycleEntry : index + 1;
    }

    private List<int[]> linearConnections(int size) {
        List<int[]> result = new ArrayList<>();
        for (int i = 0; i + 1 < size; i++) result.add(new int[]{i, i + 1});
        return result;
    }

    private int[] removeAt(int[] source, int index) {
        int[] result = new int[source.length - 1];
        System.arraycopy(source, 0, result, 0, index);
        System.arraycopy(source, index + 1, result, index, source.length - index - 1);
        return result;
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
            case "Level Order":
                generateLevelOrderTraversal();
                break;
            case "Insert Node":
                generateTreeInsert();
                break;
            case "Delete Node":
                generateTreeDelete();
                break;
            case "Search":
                generateTreeSearch();
                break;
            case "Find Height":
                generateTreeHeight();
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

    private void generateLevelOrderTraversal() {
        addStep(arrayData, new HashMap<>(), new HashMap<>(), treeConnections,
                "Visit each level from left to right");
        for (int i = 0; i < arrayData.length; i++) {
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(i, COLOR_CURRENT);
            Map<Integer, String> labels = new HashMap<>();
            labels.put(i, "Level " + treeLevel(i));
            addStep(arrayData, highlights, labels, treeConnections,
                    "Visit node " + arrayData[i] + " at level " + treeLevel(i));
        }
        addStep(arrayData, allHighlighted(arrayData.length, COLOR_SORTED),
                new HashMap<>(), treeConnections, "Level-order traversal complete");
    }

    private void generateTreeInsert() {
        int value = new Random().nextInt(91) + 10;
        addStep(arrayData, new HashMap<>(), new HashMap<>(), treeConnections,
                "Complete binary tree before insertion");
        int[] updated = Arrays.copyOf(arrayData, arrayData.length + 1);
        updated[updated.length - 1] = value;
        List<int[]> updatedEdges = treeConnectionsFor(updated.length);
        int index = updated.length - 1;
        int parent = (index - 1) / 2;
        Map<Integer, Integer> highlights = new HashMap<>();
        highlights.put(parent, COLOR_SELECTED);
        highlights.put(index, COLOR_CURRENT);
        Map<Integer, String> labels = new HashMap<>();
        labels.put(index, "New node");
        addStep(updated, highlights, labels, updatedEdges,
                "Insert " + value + " as the next leaf under node " + arrayData[parent]);
        addStep(updated, allHighlighted(updated.length, COLOR_SORTED), new HashMap<>(),
                updatedEdges, "Node inserted; tree remains complete");
    }

    private void generateTreeDelete() {
        int index = arrayData.length - 1;
        addStep(arrayData, new HashMap<>(), new HashMap<>(), treeConnections,
                "Delete the last leaf to preserve a complete tree");
        Map<Integer, Integer> selected = new HashMap<>();
        selected.put(index, COLOR_SWAP);
        Map<Integer, String> labels = new HashMap<>();
        labels.put(index, "Delete leaf");
        addStep(arrayData, selected, labels, treeConnections,
                "Remove leaf " + arrayData[index] + " at index " + index);
        int[] updated = removeAt(arrayData, index);
        addStep(updated, allHighlighted(updated.length, COLOR_SORTED), new HashMap<>(),
                treeConnectionsFor(updated.length), "Leaf removed; tree remains complete");
    }

    private void generateTreeSearch() {
        int targetIndex = new Random().nextInt(arrayData.length);
        int target = arrayData[targetIndex];
        addStep(arrayData, new HashMap<>(), new HashMap<>(), treeConnections,
                "Search the binary tree level by level for " + target);
        for (int i = 0; i < arrayData.length; i++) {
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(i, i == targetIndex ? COLOR_SORTED : COLOR_COMPARE);
            Map<Integer, String> labels = new HashMap<>();
            labels.put(i, i == targetIndex ? "Found" : "Check");
            addStep(arrayData, highlights, labels, treeConnections,
                    "Check node " + arrayData[i] + (i == targetIndex ? " — target found" : " — keep searching"));
            if (i == targetIndex) break;
        }
    }

    private void generateTreeHeight() {
        addStep(arrayData, new HashMap<>(), new HashMap<>(), treeConnections,
                "Group the nodes by depth, starting at the root");
        int height = 0;
        for (int level = 0; level <= treeLevel(arrayData.length - 1); level++) {
            Map<Integer, Integer> highlights = new HashMap<>();
            Map<Integer, String> labels = new HashMap<>();
            for (int i = 0; i < arrayData.length; i++) {
                if (treeLevel(i) == level) {
                    highlights.put(i, COLOR_SELECTED);
                    labels.put(i, "Level " + level);
                }
            }
            height = level + 1;
            addStep(arrayData, highlights, labels, treeConnections,
                    "Level " + level + " contains " + highlights.size() + " node(s)");
        }
        addStep(arrayData, allHighlighted(arrayData.length, COLOR_SORTED), new HashMap<>(),
                treeConnections, "Tree height is " + height + " levels");
    }

    private int treeLevel(int index) {
        return (int) (Math.log(index + 1) / Math.log(2));
    }

    private List<int[]> treeConnectionsFor(int size) {
        List<int[]> result = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            int left = 2 * i + 1;
            int right = left + 1;
            if (left < size) result.add(new int[]{i, left});
            if (right < size) result.add(new int[]{i, right});
        }
        return result;
    }

    private Map<Integer, Integer> allHighlighted(int size, int color) {
        Map<Integer, Integer> result = new HashMap<>();
        for (int i = 0; i < size; i++) result.put(i, color);
        return result;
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
            case "Dijkstra":
                generateDijkstra();
                break;
            case "Topological Sort":
                generateTopologicalSort();
                break;
            case "Cycle Detection":
                generateGraphCycleDetection();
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
            if (edge[0] == vertex && !visited[edge[1]]) neighbor = edge[1];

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

    private void generateDijkstra() {
        final int infinity = Integer.MAX_VALUE / 4;
        int[] distance = new int[arrayData.length];
        Arrays.fill(distance, infinity);
        distance[0] = 0;
        boolean[] finalized = new boolean[arrayData.length];
        addStep(arrayData, new HashMap<>(), distanceLabels(distance, infinity), graphConnections,
                "Start at V0 with distance 0; all other distances are infinity");

        for (int iteration = 0; iteration < arrayData.length; iteration++) {
            int current = -1;
            for (int i = 0; i < distance.length; i++) {
                if (!finalized[i] && (current == -1 || distance[i] < distance[current])) current = i;
            }
            if (current == -1 || distance[current] == infinity) break;
            finalized[current] = true;
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(current, COLOR_CURRENT);
            addStep(arrayData, highlights, distanceLabels(distance, infinity), graphConnections,
                    "Finalize V" + current + " at distance " + distance[current]);

            for (int[] edge : graphConnections) {
                if (edge[0] != current || finalized[edge[1]]) continue;
                int candidate = distance[current] + edge[2];
                if (candidate < distance[edge[1]]) {
                    distance[edge[1]] = candidate;
                    highlights = new HashMap<>();
                    highlights.put(current, COLOR_SELECTED);
                    highlights.put(edge[1], COLOR_COMPARE);
                    addStep(arrayData, highlights, distanceLabels(distance, infinity), graphConnections,
                            "Relax V" + current + " → V" + edge[1] + "; distance becomes " + candidate);
                }
            }
        }
        addStep(arrayData, allHighlighted(arrayData.length, COLOR_SORTED),
                distanceLabels(distance, infinity), graphConnections,
                "Shortest distances from V0: " + Arrays.toString(distance));
    }

    private Map<Integer, String> distanceLabels(int[] distance, int infinity) {
        Map<Integer, String> labels = new HashMap<>();
        for (int i = 0; i < distance.length; i++) {
            labels.put(i, distance[i] == infinity ? "∞" : "d=" + distance[i]);
        }
        return labels;
    }

    private void generateTopologicalSort() {
        int[] indegree = new int[arrayData.length];
        for (int[] edge : graphConnections) indegree[edge[1]]++;
        Queue<Integer> ready = new ArrayDeque<>();
        for (int i = 0; i < indegree.length; i++) if (indegree[i] == 0) ready.add(i);
        List<Integer> order = new ArrayList<>();
        addStep(arrayData, new HashMap<>(), indegreeLabels(indegree), graphConnections,
                "Start with vertices that have in-degree 0");

        while (!ready.isEmpty()) {
            int current = ready.remove();
            order.add(current);
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(current, COLOR_CURRENT);
            addStep(arrayData, highlights, indegreeLabels(indegree), graphConnections,
                    "Add V" + current + " to the topological order");
            for (int[] edge : graphConnections) {
                if (edge[0] == current) {
                    indegree[edge[1]]--;
                    if (indegree[edge[1]] == 0) ready.add(edge[1]);
                    Map<Integer, Integer> update = new HashMap<>();
                    update.put(edge[1], COLOR_COMPARE);
                    addStep(arrayData, update, indegreeLabels(indegree), graphConnections,
                            "Remove V" + current + " → V" + edge[1]
                                    + "; in-degree becomes " + indegree[edge[1]]);
                }
            }
        }
        boolean acyclic = order.size() == arrayData.length;
        addStep(arrayData, allHighlighted(arrayData.length, acyclic ? COLOR_SORTED : COLOR_SWAP),
                new HashMap<>(), graphConnections,
                acyclic ? "Topological order: " + order : "A cycle exists; no topological order is possible");
    }

    private Map<Integer, String> indegreeLabels(int[] indegree) {
        Map<Integer, String> labels = new HashMap<>();
        for (int i = 0; i < indegree.length; i++) labels.put(i, "in=" + indegree[i]);
        return labels;
    }

    private void generateGraphCycleDetection() {
        List<int[]> cycleEdges = new ArrayList<>(graphConnections);
        int tail = arrayData.length - 1;
        int entry = Math.min(2, tail);
        cycleEdges.add(new int[]{tail, entry, 1});
        addStep(arrayData, new HashMap<>(), new HashMap<>(), cycleEdges,
                "Cycle-check example adds a back-edge V" + tail + " → V" + entry);
        int[] state = new int[arrayData.length];
        boolean found = false;
        for (int vertex = 0; vertex < arrayData.length && !found; vertex++) {
            if (state[vertex] == 0) found = graphCycleDfs(vertex, state, cycleEdges);
        }
        addStep(arrayData, allHighlighted(arrayData.length, found ? COLOR_SWAP : COLOR_SORTED),
                new HashMap<>(), cycleEdges,
                found ? "Directed cycle detected in the graph" : "No directed cycle found");
    }

    private boolean graphCycleDfs(int vertex, int[] state, List<int[]> edges) {
        state[vertex] = 1;
        Map<Integer, Integer> highlights = new HashMap<>();
        highlights.put(vertex, COLOR_CURRENT);
        addStep(arrayData, highlights, new HashMap<>(), edges, "Enter V" + vertex + "; mark it active");
        for (int[] edge : edges) {
            if (edge[0] != vertex) continue;
            int next = edge[1];
            if (state[next] == 1) {
                highlights = new HashMap<>();
                highlights.put(vertex, COLOR_SWAP);
                highlights.put(next, COLOR_SWAP);
                addStep(arrayData, highlights, new HashMap<>(), edges,
                        "Back-edge to active V" + next + " confirms a cycle");
                return true;
            }
            if (state[next] == 0 && graphCycleDfs(next, state, edges)) return true;
        }
        state[vertex] = 2;
        return false;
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
            case "Peek":
                generateStackPeek();
                break;
            case "Is Empty":
                generateStackEmptyCheck();
                break;
            case "Reverse Stack":
                generateStackReverse();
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

    private void generateStackPeek() {
        int top = arrayData.length - 1;
        addStep(arrayData, new HashMap<>(), new HashMap<>(), new ArrayList<>(),
                "Top is the last item in this stack");
        Map<Integer, Integer> highlights = new HashMap<>();
        highlights.put(top, COLOR_SORTED);
        Map<Integer, String> labels = new HashMap<>();
        labels.put(top, "Top");
        addStep(arrayData, highlights, labels, new ArrayList<>(),
                "Peek returns " + arrayData[top] + " without removing it");
    }

    private void generateStackEmptyCheck() {
        addStep(arrayData, new HashMap<>(), new HashMap<>(), new ArrayList<>(),
                "Check whether the stack contains any items");
        addStep(arrayData, allHighlighted(arrayData.length, COLOR_SELECTED), new HashMap<>(),
                new ArrayList<>(), "Stack contains " + arrayData.length + " items: isEmpty() = false");
    }

    private void generateStackReverse() {
        int[] reversed = arrayData.clone();
        addStep(reversed, new HashMap<>(), new HashMap<>(), new ArrayList<>(),
                "Reverse the stack by moving items to an auxiliary stack");
        int left = 0;
        int right = reversed.length - 1;
        while (left < right) {
            int temp = reversed[left];
            reversed[left] = reversed[right];
            reversed[right] = temp;
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(left, COLOR_SWAP);
            highlights.put(right, COLOR_SWAP);
            addStep(reversed, highlights, new HashMap<>(), new ArrayList<>(),
                    "Move the top value to the opposite end");
            left++;
            right--;
        }
        addStep(reversed, allHighlighted(reversed.length, COLOR_SORTED), new HashMap<>(),
                new ArrayList<>(), "Stack reversed");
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
            case "Peek":
                generateQueuePeek();
                break;
            case "Is Empty":
                generateQueueEmptyCheck();
                break;
            case "Reverse Queue":
                generateQueueReverse();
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

    private void generateQueuePeek() {
        addStep(arrayData, new HashMap<>(), new HashMap<>(), new ArrayList<>(),
                "The front item is at index 0");
        Map<Integer, Integer> highlights = new HashMap<>();
        highlights.put(0, COLOR_SORTED);
        Map<Integer, String> labels = new HashMap<>();
        labels.put(0, "Front");
        if (arrayData.length > 1) labels.put(arrayData.length - 1, "Rear");
        addStep(arrayData, highlights, labels, new ArrayList<>(),
                "Peek returns " + arrayData[0] + " without removing it");
    }

    private void generateQueueEmptyCheck() {
        addStep(arrayData, new HashMap<>(), new HashMap<>(), new ArrayList<>(),
                "Check whether the queue contains any items");
        addStep(arrayData, allHighlighted(arrayData.length, COLOR_SELECTED), new HashMap<>(),
                new ArrayList<>(), "Queue contains " + arrayData.length + " items: isEmpty() = false");
    }

    private void generateQueueReverse() {
        int[] reversed = arrayData.clone();
        addStep(reversed, new HashMap<>(), new HashMap<>(), new ArrayList<>(),
                "Use a stack to reverse the queue order");
        int left = 0;
        int right = reversed.length - 1;
        while (left < right) {
            int temp = reversed[left];
            reversed[left] = reversed[right];
            reversed[right] = temp;
            Map<Integer, Integer> highlights = new HashMap<>();
            highlights.put(left, COLOR_SWAP);
            highlights.put(right, COLOR_SWAP);
            addStep(reversed, highlights, new HashMap<>(), new ArrayList<>(),
                    "Move the front value to the rear side");
            left++;
            right--;
        }
        addStep(reversed, allHighlighted(reversed.length, COLOR_SORTED), new HashMap<>(),
                new ArrayList<>(), "Queue reversed");
    }

    // Helper Methods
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
            case "Topological Sort":
            case "Cycle Detection":
                complexity = "Time: O(V + E) | Space: O(V)";
                break;
            case "Dijkstra":
                complexity = "Time: O(V² + E) | Space: O(V)";
                break;
            case "Inorder Traversal":
            case "Preorder Traversal":
            case "Postorder Traversal":
            case "Level Order":
            case "Traversal":
                complexity = "Time: O(n) | Space: O(n)";
                break;
            case "Find Middle":
            case "Detect Cycle":
                complexity = "Time: O(n) | Space: O(1)";
                break;
            case "Find Height":
            case "Search":
            case "Delete Node":
                complexity = "Time: O(n) | Space: O(h)";
                break;
            case "Insert Node":
                complexity = "Time: O(1) | Space: O(1)";
                break;
            case "Push":
            case "Pop":
            case "Peek":
            case "Is Empty":
                complexity = "Time: O(1) | Space: O(1)";
                break;
            case "Insert at Head":
            case "Insert at Tail":
            case "Enqueue":
            case "Dequeue":
                complexity = "Time: O(1) | Space: O(1)";
                break;
            case "Reverse Stack":
            case "Reverse Queue":
                complexity = "Time: O(n) | Space: O(n)";
                break;
            case "Reverse":
                complexity = "Time: O(n) | Space: O(1)";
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
            if (!isPlaying) return;
            btnPlay.setIconResource(R.drawable.ic_pause);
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
        int requestedIndex = Arrays.asList(dataTypes).indexOf(currentDataType);
        if (requestedIndex >= 0) spinnerDataType.setSelection(requestedIndex, false);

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
            showToast("Auto-play started");
            if (!isPlaying) togglePlay();
        } else {
            animationHandler.removeCallbacks(autoPlayRunnable);
            btnAutoPlay.setBackgroundColor(getColor(R.color.surface_dark));
            btnAutoPlay.setTextColor(getColor(R.color.text_primary));
            if (isPlaying) {
                stopAnimation();
                isPlaying = false;
                btnPlay.setIconResource(R.drawable.ic_play);
            }
            showToast("Auto-play stopped");
        }
    }

    private void startAnimation() {
        if (!AccountPreferences.get(this, "dsa_local_settings").getBoolean("enable_animations", true)) {
            currentStep = Math.max(0, animationSteps.size() - 1);
            updateVisualization();
            updateStepInfo();
            isPlaying = false;
            btnPlay.setIconResource(R.drawable.ic_play);
            autoPlayMode = false;
            animationHandler.removeCallbacks(autoPlayRunnable);
            btnAutoPlay.setBackgroundColor(getColor(R.color.surface_dark));
            btnAutoPlay.setTextColor(getColor(R.color.text_primary));
            showToast("Animations are disabled in settings");
            return;
        }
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
            public void onAnimationCancel(android.animation.Animator animation) {
                cancellingAnimation = true;
            }

            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                isPlaying = false;
                btnPlay.setIconResource(R.drawable.ic_play);
                if (cancellingAnimation) {
                    cancellingAnimation = false;
                    return;
                }
                if (autoPlayMode) {
                    animationHandler.postDelayed(autoPlayRunnable, 500);
                } else {
                    showToast("Animation complete");
                }
            }
        });

        isPlaying = true;
        animator.start();
    }

    private void stopAnimation() {
        if (animator != null && animator.isRunning()) {
            cancellingAnimation = true;
            animator.cancel();
        }
    }

    private void stepForward() {
        if (isPlaying) {
            stopAnimation();
            isPlaying = false;
            btnPlay.setIconResource(R.drawable.ic_play);
        }
        if (currentStep < animationSteps.size() - 1) {
            currentStep++;
            updateVisualization();
            updateStepInfo();
        } else {
            showToast("Reached the last step");
        }
    }

    private void stepBackward() {
        if (isPlaying) {
            stopAnimation();
            isPlaying = false;
            btnPlay.setIconResource(R.drawable.ic_play);
        }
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
            canvasView.setNodeLabels(step.labels);
            canvasView.setConnections(step.connections);
            canvasView.invalidate();
            tvStepDescription.setText(step.description);
        }
    }

    private void resetVisualization() {
        stopAnimation();
        currentStep = 0;
        isPlaying = false;
        btnPlay.setIconResource(R.drawable.ic_play);

        if (!animationSteps.isEmpty()) {
            VisualizationStep step = animationSteps.get(0);
            arrayData = step.data;
            canvasView.setArrayData(arrayData);
            canvasView.setHighlights(step.highlights);
            canvasView.setElementLabels(step.labels);
            canvasView.setNodeLabels(step.labels);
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
            case "Traversal":
                return "Visit each linked-list node from the head to the tail.";
            case "Insert at Head":
                return "Create a node and point it to the current head.";
            case "Insert at Tail":
                return "Create a node and link the current tail to it.";
            case "Delete Node":
                return currentDataType.equals("Binary Tree")
                        ? "Remove the last leaf so the complete-tree shape stays valid."
                        : "Remove a node and reconnect its previous and next nodes.";
            case "Reverse":
                return "Reverse the direction of each link in the list.";
            case "Find Middle":
                return "Move a slow pointer one step and a fast pointer two steps.";
            case "Detect Cycle":
                return "Use Floyd's slow and fast pointers to find a loop in the list.";
            case "Inorder Traversal":
                return "Visit the left subtree, node, then right subtree.";
            case "Preorder Traversal":
                return "Visit the node, left subtree, then right subtree.";
            case "Postorder Traversal":
                return "Visit the left subtree, right subtree, then node.";
            case "Level Order":
                return "Visit tree nodes level by level from left to right.";
            case "Insert Node":
                return "Add a node at the next open position to preserve a complete tree.";
            case "Search":
                return "Scan the binary tree until the target node is found.";
            case "Find Height":
                return "Count the tree's levels from the root to its deepest leaf.";
            case "Dijkstra":
                return "Relax non-negative weighted edges to find shortest distances from V0.";
            case "Topological Sort":
                return "Use Kahn's algorithm to order vertices in this directed acyclic graph.";
            case "Cycle Detection":
                return currentDataType.equals("Graph")
                        ? "Use DFS active states to detect a directed back-edge."
                        : "Use fast and slow pointers to detect a linked-list cycle.";
            case "Push":
                return "Add a new item to the top of the stack.";
            case "Pop":
                return "Remove the item currently at the top of the stack.";
            case "Peek":
                return currentDataType.equals("Stack")
                        ? "Read the top item without removing it."
                        : "Read the queue front without removing it.";
            case "Is Empty":
                return "Check whether the structure has any items.";
            case "Reverse Stack":
                return "Move stack items through an auxiliary stack to reverse their order.";
            case "Enqueue":
                return "Add a new item at the rear of the queue.";
            case "Dequeue":
                return "Remove the item at the front of the queue.";
            case "Reverse Queue":
                return "Use a stack to move the queue's front items to the rear in reverse order.";
            default:
                return "Step-by-step visualization of the algorithm.";
        }
    }

    private void showCodeSnippet() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pseudocode: " + currentAlgorithm)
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
            case "Insertion Sort":
                return "for (int i = 1; i < n; i++) {\n" +
                        "  int key = arr[i], j = i - 1;\n" +
                        "  while (j >= 0 && arr[j] > key) arr[j + 1] = arr[j--];\n" +
                        "  arr[j + 1] = key;\n}";
            case "Merge Sort":
                return "mergeSort(left, right):\n" +
                        "  split at mid\n  mergeSort(left, mid)\n" +
                        "  mergeSort(mid + 1, right)\n  merge both sorted halves";
            case "Quick Sort":
                return "quickSort(low, high):\n" +
                        "  pivot = partition(low, high)\n" +
                        "  quickSort(low, pivot - 1)\n  quickSort(pivot + 1, high)";
            case "Heap Sort":
                return "buildMaxHeap(arr)\n" +
                        "for end from n - 1 down to 1:\n" +
                        "  swap(arr[0], arr[end])\n  siftDown(0, end)";
            case "Linear Search":
                return "for (int i = 0; i < arr.length; i++) {\n" +
                        "  if (arr[i] == target) return i;\n}\nreturn -1;";
            case "Binary Search":
                return "left = 0; right = n - 1\n" +
                        "while (left <= right):\n  mid = left + (right - left) / 2\n" +
                        "  compare arr[mid] with target; discard one half";
            case "Traversal":
                return "node = head\nwhile node != null:\n  visit(node.value)\n  node = node.next";
            case "Insert at Head":
                return "newNode.next = head\nhead = newNode";
            case "Insert at Tail":
                return "tail.next = newNode\ntail = newNode";
            case "Delete Node":
                return currentDataType.equals("Binary Tree")
                        ? "remove the last leaf\nrebuild the complete-tree links"
                        : "previous.next = current.next\nremove current node";
            case "Reverse":
                return "previous = null; current = head\n" +
                        "while current != null:\n  next = current.next\n" +
                        "  current.next = previous\n  previous = current\n  current = next\nhead = previous";
            case "Find Middle":
                return "slow = head; fast = head\n" +
                        "while fast != null && fast.next != null:\n" +
                        "  slow = slow.next\n  fast = fast.next.next\nreturn slow";
            case "Detect Cycle":
                return "slow = head; fast = head\n" +
                        "while fast != null && fast.next != null:\n" +
                        "  slow = slow.next\n  fast = fast.next.next\n" +
                        "  if slow == fast: return true\nreturn false";
            case "Inorder Traversal":
                return "inorder(node):\nif node == null: return\ninorder(node.left)\n" +
                        "visit(node)\ninorder(node.right)";
            case "Preorder Traversal":
                return "preorder(node):\nif node == null: return\nvisit(node)\n" +
                        "preorder(node.left)\npreorder(node.right)";
            case "Postorder Traversal":
                return "postorder(node):\nif node == null: return\npostorder(node.left)\n" +
                        "postorder(node.right)\nvisit(node)";
            case "Level Order":
                return "queue.add(root)\nwhile queue not empty:\n" +
                        "  node = queue.remove(); visit(node)\n" +
                        "  add its left and right children";
            case "Insert Node":
                return "index = nextOpenPosition\nparent = (index - 1) / 2\n" +
                        "attach new node as parent's next open child";
            case "Search":
                return "queue.add(root)\nwhile queue not empty:\n" +
                        "  node = queue.remove()\n  if node.value == target: return node\n" +
                        "  add node's children to queue";
            case "Find Height":
                return "height(node):\nif node == null: return 0\n" +
                        "return 1 + max(height(node.left), height(node.right))";
            case "BFS":
                return "queue.add(start); visited.add(start)\n" +
                        "while queue not empty:\n  v = queue.remove()\n" +
                        "  for each unvisited neighbor: mark and enqueue";
            case "DFS":
                return "dfs(v):\nvisited.add(v)\n" +
                        "for each unvisited neighbor of v:\n  dfs(neighbor)";
            case "Dijkstra":
                return "dist[source] = 0; all others = infinity\n" +
                        "repeat: choose nearest unvisited vertex\n" +
                        "relax each outgoing edge using dist[u] + weight";
            case "Topological Sort":
                return "compute every vertex's in-degree\n" +
                        "queue all vertices with in-degree 0\n" +
                        "remove one, append to order, lower neighbors' in-degrees";
            case "Cycle Detection":
                return currentDataType.equals("Graph")
                        ? "DFS each vertex with states 0, 1, 2\n" +
                          "an edge to a state-1 vertex is a directed cycle"
                        : "slow = head; fast = head\nmove slow by 1 and fast by 2\n" +
                          "if they meet, the list has a cycle";
            case "Push":
                return "stack.push(value)\n// value becomes the new top";
            case "Pop":
                return "if stack is not empty:\n  value = stack.pop()";
            case "Peek":
                return currentDataType.equals("Stack")
                        ? "if stack is not empty: return stack.peek()"
                        : "if queue is not empty: return queue.peek()";
            case "Is Empty":
                return "return structure.size() == 0";
            case "Reverse Stack":
                return "while stack not empty:\n  auxiliary.push(stack.pop())\n" +
                        "move auxiliary items back to stack";
            case "Enqueue":
                return "queue.addLast(value)\n// value becomes the new rear";
            case "Dequeue":
                return "if queue is not empty:\n  value = queue.removeFirst()";
            case "Reverse Queue":
                return "while queue not empty:\n  stack.push(queue.removeFirst())\n" +
                        "while stack not empty:\n  queue.addLast(stack.pop())";
            default:
                return "Choose an operation to see its steps.";
        }
    }

    private void showSettings() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Visualizer Settings")
            .setItems(new String[]{"Change Theme", "Adjust Speed", "Reset Defaults"},
                (dialog, which) -> {
                    switch (which) {
                        case 0:
                            startActivity(new android.content.Intent(this, DSASettingsActivity.class));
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
        animationHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
        if (animator != null && animator.isRunning()) {
            cancellingAnimation = true;
            animator.cancel();
        }
    }
}

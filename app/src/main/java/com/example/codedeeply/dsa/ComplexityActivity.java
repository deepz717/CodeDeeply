package com.example.codedeeply.dsa;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.*;
import com.example.codedeeply.R;
import com.example.codedeeply.dsa.adapters.ComplexityAdapter;
import com.example.codedeeply.dsa.models.ComplexityItem;
import com.google.android.material.tabs.TabLayout;
import java.util.*;

public class ComplexityActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TabLayout tabLayout;
    private RecyclerView recyclerView;
    private SearchView searchView;
    private ComplexityAdapter adapter;
    private List<ComplexityItem> allComplexities = new ArrayList<>();
    private List<ComplexityItem> filteredComplexities = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complexity);

        initializeViews();
        setupToolbar();
        setupTabs();
        setupRecyclerView();
        loadComplexityData();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tabLayout);
        recyclerView = findViewById(R.id.recyclerView);
        searchView = findViewById(R.id.searchView);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Complexity Guide");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupTabs() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterByCategory(tab.getPosition());
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        adapter = new ComplexityAdapter(filteredComplexities);
        recyclerView.setAdapter(adapter);

        // Setup search
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterComplexities(newText);
                return true;
            }
        });
    }

    private void loadComplexityData() {
        allComplexities.clear();

        // Add data structures complexities
        addDataStructureComplexities();

        // Add algorithm complexities
        addAlgorithmComplexities();

        // Add sorting algorithm complexities
        addSortingComplexities();

        // Add searching algorithm complexities
        addSearchingComplexities();

        // Initial filter
        filterByCategory(0);
    }

    private void addDataStructureComplexities() {
        // Arrays
        allComplexities.add(new ComplexityItem(
            "Array",
            "Data Structure",
            "Access: O(1)\nSearch: O(n)\nInsertion: O(n)\nDeletion: O(n)",
            "Contiguous memory, fixed size",
            "Random access, cache friendly",
            "Fixed size, expensive insertions"
        ));

        // Linked List
        allComplexities.add(new ComplexityItem(
            "Linked List",
            "Data Structure",
            "Access: O(n)\nSearch: O(n)\nInsertion: O(1)\nDeletion: O(1)",
            "Dynamic size, node-based",
            "Dynamic size, efficient insertions",
            "No random access, extra memory for pointers"
        ));

        // Stack
        allComplexities.add(new ComplexityItem(
            "Stack",
            "Data Structure",
            "Push: O(1)\nPop: O(1)\nPeek: O(1)\nSearch: O(n)",
            "LIFO structure",
            "Simple, efficient operations",
            "Limited access (top only)"
        ));

        // Queue
        allComplexities.add(new ComplexityItem(
            "Queue",
            "Data Structure",
            "Enqueue: O(1)\nDequeue: O(1)\nPeek: O(1)\nSearch: O(n)",
            "FIFO structure",
            "Fair ordering, efficient operations",
            "Limited access (front/back only)"
        ));

        // Hash Table
        allComplexities.add(new ComplexityItem(
            "Hash Table",
            "Data Structure",
            "Insert: O(1)*\nDelete: O(1)*\nSearch: O(1)*",
            "Key-value mapping",
            "Fast average operations",
            "Poor worst-case, depends on hash function"
        ));

        // Binary Search Tree
        allComplexities.add(new ComplexityItem(
            "Binary Search Tree",
            "Data Structure",
            "Search: O(h)\nInsert: O(h)\nDelete: O(h)",
            "Sorted hierarchical structure",
            "Efficient search, sorted data",
            "Can degrade to O(n) if unbalanced"
        ));

        // Heap
        allComplexities.add(new ComplexityItem(
            "Heap",
            "Data Structure",
            "Insert: O(log n)\nExtract Min/Max: O(log n)\nGet Min/Max: O(1)",
            "Complete binary tree",
            "Efficient priority operations",
            "No efficient search, only min/max access"
        ));
    }

    private void addAlgorithmComplexities() {
        // Graph Algorithms
        allComplexities.add(new ComplexityItem(
            "BFS",
            "Graph Algorithm",
            "Time: O(V + E)\nSpace: O(V)",
            "Level-order graph traversal",
            "Finds shortest path in unweighted graphs",
            "Memory intensive for dense graphs"
        ));

        allComplexities.add(new ComplexityItem(
            "DFS",
            "Graph Algorithm",
            "Time: O(V + E)\nSpace: O(V)",
            "Depth-first graph traversal",
            "Memory efficient, finds cycles",
            "May not find shortest path"
        ));

        allComplexities.add(new ComplexityItem(
            "Dijkstra",
            "Graph Algorithm",
            "Time: O((V+E) log V)\nSpace: O(V)",
            "Single-source shortest path",
            "Works with weighted graphs",
            "Doesn't work with negative weights"
        ));

        // Dynamic Programming
        allComplexities.add(new ComplexityItem(
            "DP - Memoization",
            "Algorithm Technique",
            "Time: O(#states * transitions)\nSpace: O(#states)",
            "Top-down recursive approach",
            "Only computes needed states",
            "Recursion overhead, stack depth limit"
        ));

        allComplexities.add(new ComplexityItem(
            "DP - Tabulation",
            "Algorithm Technique",
            "Time: O(#states * transitions)\nSpace: O(#states)",
            "Bottom-up iterative approach",
            "No recursion overhead",
            "May compute unnecessary states"
        ));
    }

    private void addSortingComplexities() {
        // Bubble Sort
        allComplexities.add(new ComplexityItem(
            "Bubble Sort",
            "Sorting Algorithm",
            "Best: O(n)\nAverage: O(n²)\nWorst: O(n²)\nSpace: O(1)",
            "Repeatedly swaps adjacent elements",
            "Simple, stable, in-place",
            "Very slow for large datasets"
        ));

        // Selection Sort
        allComplexities.add(new ComplexityItem(
            "Selection Sort",
            "Sorting Algorithm",
            "Best: O(n²)\nAverage: O(n²)\nWorst: O(n²)\nSpace: O(1)",
            "Finds minimum, swaps to front",
            "In-place, minimal swaps",
            "Always O(n²), not stable"
        ));

        // Insertion Sort
        allComplexities.add(new ComplexityItem(
            "Insertion Sort",
            "Sorting Algorithm",
            "Best: O(n)\nAverage: O(n²)\nWorst: O(n²)\nSpace: O(1)",
            "Builds sorted array one element at a time",
            "Efficient for small/almost sorted data, stable",
            "Slow for large/reverse sorted data"
        ));

        // Merge Sort
        allComplexities.add(new ComplexityItem(
            "Merge Sort",
            "Sorting Algorithm",
            "Best: O(n log n)\nAverage: O(n log n)\nWorst: O(n log n)\nSpace: O(n)",
            "Divide and conquer, stable sort",
            "Guaranteed O(n log n), stable",
            "Requires O(n) extra space"
        ));

        // Quick Sort
        allComplexities.add(new ComplexityItem(
            "Quick Sort",
            "Sorting Algorithm",
            "Best: O(n log n)\nAverage: O(n log n)\nWorst: O(n²)\nSpace: O(log n)",
            "Divide and conquer, pivot-based",
            "Fast average case, in-place",
            "Worst case O(n²), not stable"
        ));

        // Heap Sort
        allComplexities.add(new ComplexityItem(
            "Heap Sort",
            "Sorting Algorithm",
            "Best: O(n log n)\nAverage: O(n log n)\nWorst: O(n log n)\nSpace: O(1)",
            "Uses heap data structure",
            "Guaranteed O(n log n), in-place",
            "Not stable, slower constants"
        ));
    }

    private void addSearchingComplexities() {
        // Linear Search
        allComplexities.add(new ComplexityItem(
            "Linear Search",
            "Searching Algorithm",
            "Best: O(1)\nAverage: O(n)\nWorst: O(n)\nSpace: O(1)",
            "Sequentially checks each element",
            "Works on unsorted data, simple",
            "Slow for large datasets"
        ));

        // Binary Search
        allComplexities.add(new ComplexityItem(
            "Binary Search",
            "Searching Algorithm",
            "Best: O(1)\nAverage: O(log n)\nWorst: O(log n)\nSpace: O(1)",
            "Divide and conquer on sorted data",
            "Very fast for sorted data",
            "Requires sorted array"
        ));

        // Hashing Search
        allComplexities.add(new ComplexityItem(
            "Hashing",
            "Searching Technique",
            "Average: O(1)\nWorst: O(n)\nSpace: O(n)",
            "Uses hash table for constant-time lookups",
            "Extremely fast average case",
            "Worst case O(n), extra memory"
        ));
    }

    private void filterByCategory(int category) {
        filteredComplexities.clear();

        String categoryName = "";
        switch (category) {
            case 0: categoryName = "Data Structure"; break;
            case 1: categoryName = "Graph Algorithm"; break;
            case 2: categoryName = "Sorting Algorithm"; break;
            case 3: categoryName = "Searching Algorithm"; break;
            case 4: categoryName = "Algorithm Technique"; break;
        }

        for (ComplexityItem item : allComplexities) {
            if (item.getCategory().equals(categoryName)) {
                filteredComplexities.add(item);
            }
        }

        adapter.updateList(filteredComplexities);

        if (filteredComplexities.isEmpty()) {
            TextView tvEmpty = findViewById(R.id.tvEmpty);
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText("No items in this category");
        }
    }

    private void filterComplexities(String query) {
        filteredComplexities.clear();

        if (query.isEmpty()) {
            // Reset to current category filter
            int currentTab = tabLayout.getSelectedTabPosition();
            filterByCategory(currentTab);
            return;
        }

        query = query.toLowerCase().trim();

        for (ComplexityItem item : allComplexities) {
            if (item.getName().toLowerCase().contains(query) ||
                item.getCategory().toLowerCase().contains(query) ||
                item.getDescription().toLowerCase().contains(query)) {
                filteredComplexities.add(item);
            }
        }

        adapter.updateList(filteredComplexities);

        TextView tvEmpty = findViewById(R.id.tvEmpty);
        if (filteredComplexities.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText("No matching items found");
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

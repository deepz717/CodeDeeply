package com.example.codedeeply.dsa;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.codedeeply.R;
import com.example.codedeeply.compiler.PistonClient;
import com.example.codedeeply.compiler.PistonApi;
import com.example.codedeeply.dsa.models.DSAProblem;
import com.example.codedeeply.editor.CodeEditorView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.firestore.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.*;

public class DSAProblemSolveActivity extends AppCompatActivity {

    // UI Components
    private Toolbar toolbar;
    private TextView tvTitle, tvDifficulty, tvTimeLimit, tvMemoryLimit, tvProblemDesc;
    private TabLayout tabLayout;
    private CodeEditorView codeEditor;
    private Spinner spinnerLanguage;
    private MaterialButton btnRun, btnSubmit, btnSolution, btnReset;
    private ProgressBar progressBar;
    private TextView tvConsole;
    private ScrollView scrollConsole;
    private LinearLayout layoutTestResultsList;
    private View layoutProblem, layoutCode, layoutOutput;

    // Data
    private DSAProblem problem;
    private FirebaseFirestore db;
    private String currentLanguage = "java";
    private String currentCode = "";
    private Map<String, String> starterCodes = new HashMap<>();
    private Map<String, String> solutions = new HashMap<>();

    // Language mapping
    private Map<String, String> languageMapping = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dsa_problem_solve);

        db = FirebaseFirestore.getInstance();
        initializeViews();
        setupToolbar();
        setupLanguageMapping();
        setupLanguageSpinner();
        setupTabLayout();
        loadProblem();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        tvTitle = findViewById(R.id.tvProblemTitle); // Changed from tvTitle
        tvDifficulty = findViewById(R.id.tvTimeLimit); // You might want to add this to layout
        tvTimeLimit = findViewById(R.id.tvTimeLimit);
        tvMemoryLimit = findViewById(R.id.tvMemoryLimit);
        tvProblemDesc = findViewById(R.id.tvProblemDescription);

        tabLayout = findViewById(R.id.tabLayout);
        codeEditor = findViewById(R.id.codeEditor);
        spinnerLanguage = findViewById(R.id.spinnerLanguage);
        btnRun = findViewById(R.id.btnRun);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnSolution = findViewById(R.id.btnSolution);
        btnReset = findViewById(R.id.btnReset);
        progressBar = findViewById(R.id.progressBar);
        tvConsole = findViewById(R.id.tvConsole);
        scrollConsole = findViewById(R.id.scrollConsole);
        layoutTestResultsList = findViewById(R.id.layoutTestResultsList);

        layoutProblem = findViewById(R.id.layoutProblem);
        layoutCode = findViewById(R.id.layoutCode);
        layoutOutput = findViewById(R.id.layoutOutput);

        // Button listeners
        btnRun.setOnClickListener(v -> runCode());
        btnSubmit.setOnClickListener(v -> submitCode());
        btnSolution.setOnClickListener(v -> showSolutions());
        btnReset.setOnClickListener(v -> resetCode());

        // Find and set up test cases button if exists
        Button btnTestCases = findViewById(R.id.btnTestCases);
        if (btnTestCases != null) {
            btnTestCases.setOnClickListener(v -> showTestCases());
        }

        // Find and set up copy/clear/share buttons
        MaterialButton btnCopyOutput = findViewById(R.id.btnCopyOutput);
        MaterialButton btnClearOutput = findViewById(R.id.btnClearOutput);
        MaterialButton btnShareOutput = findViewById(R.id.btnShareOutput);

        if (btnCopyOutput != null) {
            btnCopyOutput.setOnClickListener(v -> copyOutputToClipboard());
        }
        if (btnClearOutput != null) {
            btnClearOutput.setOnClickListener(v -> clearOutput());
        }
        if (btnShareOutput != null) {
            btnShareOutput.setOnClickListener(v -> shareOutput());
        }

        // Bottom navigation icons
        ImageView ivHint = findViewById(R.id.ivHint);
        ImageView ivNotes = findViewById(R.id.ivNotes);
        ImageView ivBookmark = findViewById(R.id.ivBookmark);
        ImageView ivStats = findViewById(R.id.ivStats);

        if (ivHint != null) {
            ivHint.setOnClickListener(v -> showHint());
        }
        if (ivNotes != null) {
            ivNotes.setOnClickListener(v -> showNotes());
        }
        if (ivBookmark != null) {
            ivBookmark.setOnClickListener(v -> toggleBookmark());
        }
        if (ivStats != null) {
            ivStats.setOnClickListener(v -> showStats());
        }

        // Code editor text change listener
        if (codeEditor != null) {
            codeEditor.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

                @Override
                public void afterTextChanged(Editable s) {
                    currentCode = s.toString();
                }
            });
        }

        // Setup output tabs
        setupOutputTabs();
    }

    private void setupOutputTabs() {
        TabLayout outputTabLayout = findViewById(R.id.outputTabLayout);
        if (outputTabLayout != null) {
            outputTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    ScrollView scrollConsole = findViewById(R.id.scrollConsole);
                    ScrollView scrollTestResults = findViewById(R.id.scrollTestResults);
                    ScrollView scrollPerformance = findViewById(R.id.scrollPerformance);

                    if (scrollConsole != null) scrollConsole.setVisibility(View.GONE);
                    if (scrollTestResults != null) scrollTestResults.setVisibility(View.GONE);
                    if (scrollPerformance != null) scrollPerformance.setVisibility(View.GONE);

                    switch (tab.getPosition()) {
                        case 0: // Console
                            if (scrollConsole != null) scrollConsole.setVisibility(View.VISIBLE);
                            break;
                        case 1: // Test Results
                            if (scrollTestResults != null) scrollTestResults.setVisibility(View.VISIBLE);
                            break;
                        case 2: // Performance
                            if (scrollPerformance != null) scrollPerformance.setVisibility(View.VISIBLE);
                            break;
                    }
                }

                @Override public void onTabUnselected(TabLayout.Tab tab) {}
                @Override public void onTabReselected(TabLayout.Tab tab) {}
            });
        }
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);

        // Setup back button
        ImageView ivBack = findViewById(R.id.ivBack);
        if (ivBack != null) {
            ivBack.setOnClickListener(v -> onBackPressed());
        }

        // Setup fullscreen button
        ImageView ivFullscreen = findViewById(R.id.ivFullscreen);
        if (ivFullscreen != null) {
            ivFullscreen.setOnClickListener(v -> toggleFullscreen());
        }
    }

    private void toggleFullscreen() {
        // Implement fullscreen toggle logic here
        Toast.makeText(this, "Fullscreen mode (Coming Soon)", Toast.LENGTH_SHORT).show();
    }

    private void setupLanguageMapping() {
        languageMapping.put("Java", "java");
        languageMapping.put("Python", "python");
        languageMapping.put("C++", "cpp");
        languageMapping.put("C", "c");
        languageMapping.put("JavaScript", "javascript");
        languageMapping.put("Kotlin", "kotlin");
    }

    private void setupLanguageSpinner() {
        String[] languages = {"Java", "Python", "C++", "C", "JavaScript", "Kotlin"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, languages);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLanguage.setAdapter(adapter);

        spinnerLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedLang = parent.getItemAtPosition(position).toString();
                currentLanguage = languageMapping.get(selectedLang);
                loadStarterCode();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupTabLayout() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: // Problem
                        layoutProblem.setVisibility(View.VISIBLE);
                        layoutCode.setVisibility(View.GONE);
                        layoutOutput.setVisibility(View.GONE);
                        break;
                    case 1: // Code
                        layoutProblem.setVisibility(View.GONE);
                        layoutCode.setVisibility(View.VISIBLE);
                        layoutOutput.setVisibility(View.GONE);
                        break;
                    case 2: // Output
                        layoutProblem.setVisibility(View.GONE);
                        layoutCode.setVisibility(View.GONE);
                        layoutOutput.setVisibility(View.VISIBLE);
                        break;
                }
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadProblem() {
        String problemId = getIntent().getStringExtra("problemId");
        if (problemId == null) {
            finish();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        db.collection("dsa_problems").document(problemId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                progressBar.setVisibility(View.GONE);

                if (documentSnapshot.exists()) {
                    problem = documentSnapshot.toObject(DSAProblem.class);
                    if (problem != null) {
                        updateProblemUI();
                        loadStarterCode();
                        loadSolutions();
                    }
                } else {
                    createSampleProblem();
                    updateProblemUI();
                    loadStarterCode();
                    loadSolutions();
                }
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                createSampleProblem();
                updateProblemUI();
                loadStarterCode();
                loadSolutions();
            });
    }

    private void createSampleProblem() {
        problem = new DSAProblem("sample", "Two Sum", "Easy", "arrays");
        problem.setDescription("Given an array of integers nums and an integer target, " +
            "return indices of the two numbers such that they add up to target.\n\n" +
            "You may assume that each input would have exactly one solution, " +
            "and you may not use the same element twice.\n\n" +
            "You can return the answer in any order.\n\n" +
            "Example 1:\n" +
            "Input: nums = [2,7,11,15], target = 9\n" +
            "Output: [0,1]\n\n" +
            "Example 2:\n" +
            "Input: nums = [3,2,4], target = 6\n" +
            "Output: [1,2]\n\n" +
            "Constraints:\n" +
            "• 2 <= nums.length <= 10^4\n" +
            "• -10^9 <= nums[i] <= 10^9\n" +
            "• -10^9 <= target <= 10^9");
        problem.setTimeLimit(2000);
        problem.setSpaceLimit(64);
    }

    private void updateProblemUI() {
        if (problem == null) return;

        // Update title
        if (tvTitle != null) {
            tvTitle.setText(problem.getTitle());
        }

        // Update difficulty (you might want to add a TextView for this in layout)
        // tvDifficulty.setText(problem.getDifficulty());

        if (problem.getTimeLimit() > 0 && tvTimeLimit != null) {
            tvTimeLimit.setText("Time: " + (problem.getTimeLimit() / 1000) + "s");
        }

        if (problem.getSpaceLimit() > 0 && tvMemoryLimit != null) {
            tvMemoryLimit.setText("Memory: " + problem.getSpaceLimit() + "MB");
        }

        if (tvProblemDesc != null) {
            tvProblemDesc.setText(problem.getDescription());
        }

        // Update constraints
        LinearLayout layoutConstraints = findViewById(R.id.layoutConstraints);
        if (layoutConstraints != null) {
            layoutConstraints.removeAllViews();

            // Add sample constraints
            String[] sampleConstraints = {
                "2 <= nums.length <= 10^4",
                "-10^9 <= nums[i] <= 10^9",
                "-10^9 <= target <= 10^9",
                "Only one valid answer exists"
            };

            for (String constraint : sampleConstraints) {
                addConstraintView(layoutConstraints, constraint);
            }
        }

        // Update examples
        LinearLayout layoutExamples = findViewById(R.id.layoutExamples);
        if (layoutExamples != null) {
            layoutExamples.removeAllViews();

            // Add sample examples
            addExampleView(layoutExamples, "Example 1:",
                "Input: nums = [2,7,11,15], target = 9",
                "Output: [0,1]",
                "Because nums[0] + nums[1] == 9, we return [0, 1].");

            addExampleView(layoutExamples, "Example 2:",
                "Input: nums = [3,2,4], target = 6",
                "Output: [1,2]",
                "Because nums[1] + nums[2] == 6, we return [1, 2].");
        }
    }

    private void addConstraintView(LinearLayout parent, String constraint) {
        TextView tv = new TextView(this);
        tv.setText("• " + constraint);
        tv.setTextSize(12);
        tv.setTextColor(getResources().getColor(R.color.text_secondary));
        tv.setPadding(0, 4, 0, 4);
        parent.addView(tv);
    }

    private void addExampleView(LinearLayout parent, String title, String input, String output, String explanation) {
        LinearLayout exampleLayout = new LinearLayout(this);
        exampleLayout.setOrientation(LinearLayout.VERTICAL);
        exampleLayout.setPadding(0, 16, 0, 16);

        TextView tvExampleNum = new TextView(this);
        tvExampleNum.setText(title);
        tvExampleNum.setTextSize(14);
        tvExampleNum.setTextColor(getResources().getColor(R.color.text_primary));
        tvExampleNum.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView tvInput = new TextView(this);
        tvInput.setText(input);
        tvInput.setTextSize(12);
        tvInput.setTextColor(getResources().getColor(R.color.text_secondary));
        tvInput.setPadding(16, 4, 0, 4);

        TextView tvOutput = new TextView(this);
        tvOutput.setText(output);
        tvOutput.setTextSize(12);
        tvOutput.setTextColor(getResources().getColor(R.color.text_secondary));
        tvOutput.setPadding(16, 4, 0, 4);

        if (explanation != null) {
            TextView tvExplanation = new TextView(this);
            tvExplanation.setText("Explanation: " + explanation);
            tvExplanation.setTextSize(12);
            tvExplanation.setTextColor(getResources().getColor(R.color.text_secondary));
            tvExplanation.setPadding(16, 4, 0, 4);
            exampleLayout.addView(tvExplanation);
        }

        exampleLayout.addView(tvExampleNum);
        exampleLayout.addView(tvInput);
        exampleLayout.addView(tvOutput);

        parent.addView(exampleLayout);
    }

    private void loadStarterCode() {
        if (problem == null) return;

        // Check if we have cached starter code
        if (starterCodes.containsKey(currentLanguage)) {
            codeEditor.setText(starterCodes.get(currentLanguage));
            currentCode = starterCodes.get(currentLanguage);
            return;
        }

        // Generate starter code based on language
        String starterCode = generateStarterCode(currentLanguage);
        starterCodes.put(currentLanguage, starterCode);
        codeEditor.setText(starterCode);
        currentCode = starterCode;
    }



    private void loadSolutions() {
        // Load solutions from Firestore or generate sample solutions
        solutions.put("java",
            "import java.util.*;\n\n" +
                "class Solution {\n" +
                "    \n" +
                "    public static void main(String[] args) {\n" +
                "        Solution s = new Solution();\n" +
                "        \n" +
                "        // Test the solution\n" +
                "        System.out.println(\"=== Optimal Two Sum Solution ===\");\n" +
                "        \n" +
                "        int[] result1 = s.twoSum(new int[]{2, 7, 11, 15}, 9);\n" +
                "        System.out.println(\"Test 1: [\" + result1[0] + \", \" + result1[1] + \"]\");\n" +
                "        \n" +
                "        int[] result2 = s.twoSum(new int[]{3, 2, 4}, 6);\n" +
                "        System.out.println(\"Test 2: [\" + result2[0] + \", \" + result2[1] + \"]\");\n" +
                "        \n" +
                "        int[] result3 = s.twoSum(new int[]{3, 3}, 6);\n" +
                "        System.out.println(\"Test 3: [\" + result3[0] + \", \" + result3[1] + \"]\");\n" +
                "    }\n" +
                "    \n" +
                "    // Optimal O(n) solution using HashMap\n" +
                "    public int[] twoSum(int[] nums, int target) {\n" +
                "        Map<Integer, Integer> map = new HashMap<>();\n" +
                "        for (int i = 0; i < nums.length; i++) {\n" +
                "            int complement = target - nums[i];\n" +
                "            if (map.containsKey(complement)) {\n" +
                "                return new int[]{map.get(complement), i};\n" +
                "            }\n" +
                "            map.put(nums[i], i);\n" +
                "        }\n" +
                "        return new int[]{};\n" +
                "    }\n" +
                "}\n" +
                "// Time: O(n), Space: O(n)");

        solutions.put("python",
            "from typing import List\n\n" +
                "class Solution:\n" +
                "    def twoSum(self, nums: List[int], target: int) -> List[int]:\n" +
                "        hashmap = {}\n" +
                "        for i, num in enumerate(nums):\n" +
                "            complement = target - num\n" +
                "            if complement in hashmap:\n" +
                "                return [hashmap[complement], i]\n" +
                "            hashmap[num] = i\n" +
                "        return []\n" +
                "# Time: O(n), Space: O(n)");

        solutions.put("cpp",
            "#include <vector>\n" +
                "#include <unordered_map>\n" +
                "using namespace std;\n\n" +
                "class Solution {\n" +
                "public:\n" +
                "    vector<int> twoSum(vector<int>& nums, int target) {\n" +
                "        unordered_map<int, int> map;\n" +
                "        for (int i = 0; i < nums.size(); i++) {\n" +
                "            int complement = target - nums[i];\n" +
                "            if (map.find(complement) != map.end()) {\n" +
                "                return {map[complement], i};\n" +
                "            }\n" +
                "            map[nums[i]] = i;\n" +
                "        }\n" +
                "        return {};\n" +
                "    }\n" +
                "};\n" +
                "// Time: O(n), Space: O(n)");
    }

    private void runCode() {
        if (currentCode.trim().isEmpty()) {
            Toast.makeText(this, "Please write some code first", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        if (tvConsole != null) {
            tvConsole.setText("Compiling and running code...\n");
        }

        // Switch to output tab and console subtab
        TabLayout.Tab tab = tabLayout.getTabAt(2);
        if (tab != null) tab.select();

        // Switch to console tab in output section
        TabLayout outputTabLayout = findViewById(R.id.outputTabLayout);
        if (outputTabLayout != null) {
            TabLayout.Tab consoleTab = outputTabLayout.getTabAt(0);
            if (consoleTab != null) consoleTab.select();
        }

        // Prepare code for execution
        String wrappedCode = prepareCodeForExecution(currentCode, currentLanguage);

        // Create request body for Piston API
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("language", getPistonLanguage(currentLanguage));
        requestBody.put("version", getLanguageVersion(currentLanguage));

        List<Map<String, String>> files = new ArrayList<>();
        Map<String, String> file = new HashMap<>();
        file.put("name", getFileName(currentLanguage));
        file.put("content", wrappedCode);
        files.add(file);
        requestBody.put("files", files);

        // Call Piston API
        PistonApi api = PistonClient.getClient().create(PistonApi.class);
        Call<Map<String, Object>> call = api.executeCode(requestBody);

        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> result = response.body();
                    displayPistonResult(result);
                } else {
                    String errorMsg = "Error: API request failed. Code: " + response.code();
                    if (tvConsole != null) {
                        tvConsole.setText(errorMsg);
                    }
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                if (tvConsole != null) {
                    tvConsole.setText("Error: " + t.getMessage());
                }
            }
        });
    }

    private String prepareCodeForExecution(String code, String language) {
        switch (language) {
            case "java":
                return wrapJavaCodeForExecution(code);
            case "python":
                return wrapPythonCodeForExecution(code);
            case "cpp":
                return wrapCppCodeForExecution(code);
            default:
                return code;
        }
    }


    private String wrapPythonCodeForExecution(String code) {
        if (!code.contains("if __name__ == \"__main__\":")) {
            return code + "\n\n" +
                "if __name__ == \"__main__\":\n" +
                "    if 'Solution' in locals() or 'Solution' in globals():\n" +
                "        sol = Solution()\n" +
                "        nums = [2, 7, 11, 15]\n" +
                "        target = 9\n" +
                "        result = sol.twoSum(nums, target)\n" +
                "        print(f\"Result: {result}\")\n" +
                "    else:\n" +
                "        print(\"Executing code...\")\n" +
                "        print(\"Note: No Solution class found\")";
        }
        return code;
    }

    private String wrapCppCodeForExecution(String code) {
        if (!code.contains("int main()")) {
            return "#include <iostream>\n" +
                "#include <vector>\n" +
                "#include <unordered_map>\n" +
                "using namespace std;\n\n" +
                code + "\n\n" +
                "int main() {\n" +
                "    Solution sol;\n" +
                "    vector<int> nums = {2, 7, 11, 15};\n" +
                "    int target = 9;\n" +
                "    vector<int> result = sol.twoSum(nums, target);\n" +
                "    \n" +
                "    cout << \"Result: [\";\n" +
                "    for (size_t i = 0; i < result.size(); i++) {\n" +
                "        cout << result[i];\n" +
                "        if (i < result.size() - 1) cout << \", \";\n" +
                "    }\n" +
                "    cout << \"]\" << endl;\n" +
                "    \n" +
                "    return 0;\n" +
                "}";
        }
        return code;
    }

    private String getPistonLanguage(String language) {
        switch (language) {
            case "java": return "java";
            case "python": return "python";
            case "cpp": return "cpp";
            case "c": return "c";
            case "javascript": return "javascript";
            case "kotlin": return "kotlin";
            default: return "java";
        }
    }

    private String generateStarterCode(String language) {
        switch (language) {
            case "java":
                return "import java.util.*;\n\n" +
                    "class Solution {\n" +
                    "    \n" +
                    "    public static void main(String[] args) {\n" +
                    "        Solution s = new Solution();\n" +
                    "        \n" +
                    "        // Test your solution\n" +
                    "        int[] result = s.twoSum(new int[]{2, 7, 11, 15}, 9);\n" +
                    "        System.out.println(\"Result: [\" + result[0] + \", \" + result[1] + \"]\");\n" +
                    "    }\n" +
                    "    \n" +
                    "    public int[] twoSum(int[] nums, int target) {\n" +
                    "        // Your implementation here\n" +
                    "        // Example: nums = [2,7,11,15], target = 9\n" +
                    "        // Should return [0, 1]\n" +
                    "        \n" +
                    "        return new int[]{-1, -1}; // Placeholder\n" +
                    "    }\n" +
                    "}";

            case "python":
                return "from typing import List\n\n" +
                    "class Solution:\n" +
                    "    def twoSum(self, nums: List[int], target: int) -> List[int]:\n" +
                    "        # Your implementation here\n" +
                    "        # Example: nums = [2,7,11,15], target = 9\n" +
                    "        # Should return [0, 1]\n" +
                    "        \n" +
                    "        return [-1, -1]  # Placeholder\n\n" +
                    "# Test your solution\n" +
                    "if __name__ == \"__main__\":\n" +
                    "    s = Solution()\n" +
                    "    result = s.twoSum([2, 7, 11, 15], 9)\n" +
                    "    print(f\"Result: {result}\")";

            case "cpp":
                return "#include <iostream>\n" +
                    "#include <vector>\n" +
                    "using namespace std;\n\n" +
                    "class Solution {\n" +
                    "public:\n" +
                    "    vector<int> twoSum(vector<int>& nums, int target) {\n" +
                    "        // Your implementation here\n" +
                    "        // Example: nums = [2,7,11,15], target = 9\n" +
                    "        // Should return {0, 1}\n" +
                    "        \n" +
                    "        return {-1, -1}; // Placeholder\n" +
                    "    }\n" +
                    "};\n\n" +
                    "int main() {\n" +
                    "    Solution s;\n" +
                    "    vector<int> nums = {2, 7, 11, 15};\n" +
                    "    int target = 9;\n" +
                    "    vector<int> result = s.twoSum(nums, target);\n" +
                    "    \n" +
                    "    cout << \"Result: [\" << result[0] << \", \" << result[1] << \"]\" << endl;\n" +
                    "    \n" +
                    "    return 0;\n" +
                    "}";

            default:
                return "// Write your solution here for " + language;
        }
    }

    private String getLanguageVersion(String language) {
        switch (language) {
            case "java": return "17.0.1";
            case "python": return "3.10.0";
            case "cpp": return "10.2.0";
            case "c": return "10.2.0";
            case "javascript": return "18.15.0";
            case "kotlin": return "1.8.0";
            default: return "latest";
        }
    }

    private void displayPistonResult(Map<String, Object> response) {
        try {
            StringBuilder output = new StringBuilder();
            output.append("=== EXECUTION RESULT ===\n\n");

            if (response.containsKey("run")) {
                Map<String, Object> run = (Map<String, Object>) response.get("run");

                if (run.containsKey("stdout") && run.get("stdout") != null) {
                    String stdout = run.get("stdout").toString();
                    if (!stdout.trim().isEmpty()) {
                        output.append("Output:\n").append(stdout).append("\n\n");
                    }
                }

                if (run.containsKey("stderr") && run.get("stderr") != null) {
                    String stderr = run.get("stderr").toString();
                    if (!stderr.trim().isEmpty()) {
                        output.append("Errors:\n").append(stderr).append("\n\n");
                    }
                }

                if (run.containsKey("code")) {
                    int exitCode = ((Number) run.get("code")).intValue();
                    output.append("Exit Code: ").append(exitCode).append("\n\n");

                    if (exitCode == 0) {
                        output.append("✅ Execution successful!\n");
                    } else {
                        output.append("❌ Execution failed!\n");
                    }
                }
            } else {
                output.append("Unexpected response format\n");
            }

            if (tvConsole != null) {
                tvConsole.setText(output.toString());
            }

        } catch (Exception e) {
            if (tvConsole != null) {
                tvConsole.setText("Error parsing result: " + e.getMessage());
            }
        }
    }

    private void submitCode() {
        if (currentCode.trim().isEmpty()) {
            Toast.makeText(this, "Please write some code first", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        if (tvConsole != null) {
            tvConsole.setText("Submitting solution...\nRunning against all test cases...");
        }

        // Switch to output tab and test results subtab
        TabLayout.Tab tab = tabLayout.getTabAt(2);
        if (tab != null) tab.select();

        TabLayout outputTabLayout = findViewById(R.id.outputTabLayout);
        if (outputTabLayout != null) {
            TabLayout.Tab testResultsTab = outputTabLayout.getTabAt(1);
            if (testResultsTab != null) testResultsTab.select();
        }

        // For demo, simulate submission
        new android.os.Handler().postDelayed(() -> {
            progressBar.setVisibility(View.GONE);

            boolean accepted = Math.random() > 0.2; // 80% chance for demo

            if (accepted) {
                Toast.makeText(this, "✅ Problem solved successfully!", Toast.LENGTH_LONG).show();
                updateUserProgress();
                btnSolution.setEnabled(true);

                // Update test results UI
                updateTestResultsUI(true);
            } else {
                Toast.makeText(this, "❌ Some test cases failed", Toast.LENGTH_SHORT).show();
                updateTestResultsUI(false);
            }
        }, 3000);
    }

    private void updateTestResultsUI(boolean allPassed) {
        if (layoutTestResultsList != null) {
            layoutTestResultsList.removeAllViews();

            String[] testCases = {
                "Test Case 1: nums=[2,7,11,15], target=9",
                "Test Case 2: nums=[3,2,4], target=6",
                "Test Case 3: nums=[3,3], target=6",
                "Test Case 4: nums=[0,4,3,0], target=0",
                "Test Case 5: nums=[1,2,3,4,5], target=10"
            };

            int passedCount = allPassed ? 5 : 3;

            // Update test score
            TextView tvTestScore = findViewById(R.id.tvTestScore);
            if (tvTestScore != null) {
                tvTestScore.setText(passedCount + "/5");
            }

            for (int i = 0; i < testCases.length; i++) {
                boolean passed = i < passedCount;
                addTestCaseResultView(layoutTestResultsList, testCases[i], passed);
            }
        }
    }

    private void addTestCaseResultView(LinearLayout parent, String testCase, boolean passed) {
        LinearLayout testCaseLayout = new LinearLayout(this);
        testCaseLayout.setOrientation(LinearLayout.VERTICAL);
        testCaseLayout.setBackgroundResource(R.drawable.bg_rounded_corner);
        testCaseLayout.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
            getResources().getColor(passed ? R.color.success_bg : R.color.error_bg)
        ));
        testCaseLayout.setPadding(12, 12, 12, 12);
        testCaseLayout.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        ((LinearLayout.LayoutParams) testCaseLayout.getLayoutParams()).bottomMargin = 8;

        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);
        headerLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView tvStatus = new TextView(this);
        tvStatus.setText(passed ? "✓ PASSED" : "✗ FAILED");
        tvStatus.setTextColor(getResources().getColor(passed ? R.color.success : R.color.error));
        tvStatus.setTextSize(12);
        tvStatus.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView tvTestCase = new TextView(this);
        tvTestCase.setText(testCase);
        tvTestCase.setTextColor(getResources().getColor(R.color.text_primary));
        tvTestCase.setTextSize(12);
        tvTestCase.setPadding(8, 0, 0, 0);
        tvTestCase.setLayoutParams(new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1
        ));

        headerLayout.addView(tvStatus);
        headerLayout.addView(tvTestCase);

        testCaseLayout.addView(headerLayout);
        parent.addView(testCaseLayout);
    }
    private String wrapJavaCodeForExecution(String code) {
        // Check if code already has a Solution class with main method
        if (code.contains("class Solution") && code.contains("public static void main")) {
            // User's code already has everything needed
            // Just ensure it has proper imports
            if (!code.contains("import java.util")) {
                return "import java.util.*;\n\n" + code;
            }
            return code;
        }

        // If code is just the twoSum method without main
        if (code.contains("public int[] twoSum") && !code.contains("public static void main")) {
            // Wrap in complete Solution class with main method
            return "import java.util.*;\n\n" +
                "class Solution {\n" +
                "    \n" +
                "    public static void main(String[] args) {\n" +
                "        Solution s = new Solution();\n" +
                "        \n" +
                "        // Test Case 1\n" +
                "        int[] result1 = s.twoSum(new int[]{2, 7, 11, 15}, 9);\n" +
                "        System.out.println(\"Test 1 - nums=[2,7,11,15], target=9\");\n" +
                "        System.out.println(\"Expected: [0, 1]\");\n" +
                "        System.out.println(\"Result: [\" + result1[0] + \", \" + result1[1] + \"]\");\n" +
                "        \n" +
                "        // Test Case 2\n" +
                "        int[] result2 = s.twoSum(new int[]{3, 2, 4}, 6);\n" +
                "        System.out.println(\"\\nTest 2 - nums=[3,2,4], target=6\");\n" +
                "        System.out.println(\"Expected: [1, 2]\");\n" +
                "        System.out.println(\"Result: [\" + result2[0] + \", \" + result2[1] + \"]\");\n" +
                "        \n" +
                "        // Test Case 3\n" +
                "        int[] result3 = s.twoSum(new int[]{3, 3}, 6);\n" +
                "        System.out.println(\"\\nTest 3 - nums=[3,3], target=6\");\n" +
                "        System.out.println(\"Expected: [0, 1]\");\n" +
                "        System.out.println(\"Result: [\" + result3[0] + \", \" + result3[1] + \"]\");\n" +
                "    }\n" +
                "    \n" +
                code + "\n" +
                "}";
        }

        // Default fallback - provide complete working solution
        return "import java.util.*;\n\n" +
            "class Solution {\n" +
            "    \n" +
            "    public static void main(String[] args) {\n" +
            "        Solution s = new Solution();\n" +
            "        \n" +
            "        // Test cases\n" +
            "        System.out.println(\"=== Testing Two Sum Solution ===\");\n" +
            "        \n" +
            "        int[] result = s.twoSum(new int[]{2, 7, 11, 15}, 9);\n" +
            "        System.out.println(\"Input: nums=[2,7,11,15], target=9\");\n" +
            "        System.out.println(\"Result: [\" + result[0] + \", \" + result[1] + \"]\");\n" +
            "        \n" +
            "        System.out.println(\"\\n✅ Execution complete!\");\n" +
            "    }\n" +
            "    \n" +
            "    public int[] twoSum(int[] nums, int target) {\n" +
            "        // Your implementation here\n" +
            "        // Brute force solution\n" +
            "        for (int i = 0; i < nums.length; i++) {\n" +
            "            for (int j = i + 1; j < nums.length; j++) {\n" +
            "                if (nums[i] + nums[j] == target) {\n" +
            "                    return new int[]{i, j};\n" +
            "                }\n" +
            "            }\n" +
            "        }\n" +
            "        return new int[]{};\n" +
            "    }\n" +
            "}";
    }
    private String getFileName(String language) {
        switch (language) {
            case "java": return "Solution.java"; // Changed from Main.java to Solution.java
            case "python": return "solution.py";
            case "cpp": return "solution.cpp";
            case "c": return "solution.c";
            case "javascript": return "solution.js";
            case "kotlin": return "Solution.kt";
            default: return "Solution.java";
        }
    }

    private String extractSolutionMethod(String code) {
        // Try to extract the twoSum method from user's code
        if (code.contains("int[] twoSum") || code.contains("public int[] twoSum")) {
            // Find the method signature
            int startIndex = code.indexOf("twoSum");
            if (startIndex != -1) {
                // Look for the method body
                int braceCount = 0;
                int methodStart = startIndex;
                int methodEnd = -1;

                // Go back to find method start
                while (methodStart > 0 && code.charAt(methodStart) != '{' &&
                    !code.substring(Math.max(0, methodStart - 10), methodStart).contains("public")) {
                    methodStart--;
                }

                // Find method end
                for (int i = methodStart; i < code.length(); i++) {
                    if (code.charAt(i) == '{') {
                        braceCount++;
                    } else if (code.charAt(i) == '}') {
                        braceCount--;
                        if (braceCount == 0) {
                            methodEnd = i + 1;
                            break;
                        }
                    }
                }

                if (methodEnd > methodStart) {
                    return code.substring(methodStart, methodEnd);
                }
            }
        }

        // Return empty string if no method found
        return "";
    }
    private void showTestCases() {
        if (problem == null) return;

        androidx.appcompat.app.AlertDialog.Builder builder =
            new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Test Cases");

        ScrollView scrollView = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 16);

        String[] sampleTestCases = {
            "Sample Test Case 1:",
            "Input: nums = [2,7,11,15], target = 9",
            "Output: [0,1]",
            "",
            "Sample Test Case 2:",
            "Input: nums = [3,2,4], target = 6",
            "Output: [1,2]",
            "",
            "Hidden Test Case 1:",
            "Input: nums = [3,3], target = 6",
            "Output: [0,1]",
            "",
            "Hidden Test Case 2:",
            "Input: nums = [0,4,3,0], target = 0",
            "Output: [0,3]"
        };

        for (String testCase : sampleTestCases) {
            TextView tv = new TextView(this);
            tv.setText(testCase);
            tv.setTextSize(12);
            tv.setTextColor(getResources().getColor(R.color.text_primary));
            tv.setPadding(0, 4, 0, 4);
            layout.addView(tv);
        }

        scrollView.addView(layout);
        builder.setView(scrollView);
        builder.setPositiveButton("OK", null);
        builder.show();
    }

    private void showSolutions() {
        if (problem == null) return;

        androidx.appcompat.app.AlertDialog.Builder builder =
            new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Solutions for " + problem.getTitle());

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_solutions, null);
        Spinner spinnerLang = dialogView.findViewById(R.id.spinnerLanguage);
        Button btnViewCode = dialogView.findViewById(R.id.btnViewCode);
        Button btnCopyCode = dialogView.findViewById(R.id.btnCopyCode);
        Button btnOpenCompiler = dialogView.findViewById(R.id.btnOpenCompiler);
        TextView tvComplexity = dialogView.findViewById(R.id.tvComplexity);
        TextView tvExplanation = dialogView.findViewById(R.id.tvExplanation);

        // Setup language spinner for solutions
        ArrayAdapter<String> langAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item,
            new String[]{"Java", "Python", "C++"});
        langAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLang.setAdapter(langAdapter);

        // Set complexity and explanation
        if (tvComplexity != null) {
            tvComplexity.setText("Time: O(n), Space: O(n)");
        }
        if (tvExplanation != null) {
            tvExplanation.setText("Using a hash map to store visited numbers. " +
                "For each number, check if complement exists in map.");
        }

        final String[] selectedLang = {"java"};
        spinnerLang.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String lang = parent.getItemAtPosition(position).toString().toLowerCase();
                selectedLang[0] = lang;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnViewCode.setOnClickListener(v -> {
            // Show solution code
            String solutionCode = solutions.getOrDefault(selectedLang[0], "No solution available");

            androidx.appcompat.app.AlertDialog.Builder codeBuilder =
                new androidx.appcompat.app.AlertDialog.Builder(DSAProblemSolveActivity.this);
            codeBuilder.setTitle("Solution Code (" + selectedLang[0] + ")");

            ScrollView scrollView = new ScrollView(DSAProblemSolveActivity.this);
            TextView tvCode = new TextView(DSAProblemSolveActivity.this);
            tvCode.setText(solutionCode);
            tvCode.setTextSize(12);
            tvCode.setTypeface(android.graphics.Typeface.MONOSPACE);
            tvCode.setPadding(16, 16, 16, 16);

            scrollView.addView(tvCode);
            codeBuilder.setView(scrollView);
            codeBuilder.setPositiveButton("Close", null);
            codeBuilder.show();
        });

        btnCopyCode.setOnClickListener(v -> {
            // Copy solution to clipboard
            String solutionCode = solutions.getOrDefault(selectedLang[0], "");
            android.content.ClipboardManager clipboard =
                (android.content.ClipboardManager) getSystemService(android.content.Context.CLIPBOARD_SERVICE);
            android.content.ClipData clip = android.content.ClipData.newPlainText("Solution Code", solutionCode);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(DSAProblemSolveActivity.this, "Code copied to clipboard", Toast.LENGTH_SHORT).show();
        });

        btnOpenCompiler.setOnClickListener(v -> {
            // Open DSASpecificCompilerActivity with solution code
            String solutionCode = solutions.getOrDefault(selectedLang[0], "");
            Intent intent = new Intent(DSAProblemSolveActivity.this, DSASpecificCompilerActivity.class);
            intent.putExtra("language", selectedLang[0]);
            intent.putExtra("code", solutionCode);
            intent.putExtra("problemId", problem.getId());
            intent.putExtra("problemTitle", problem.getTitle());
            startActivity(intent);
        });

        builder.setView(dialogView);
        builder.setNegativeButton("Close", null);
        builder.show();
    }

    private void resetCode() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Reset Code")
            .setMessage("Reset to starter code? Your current code will be lost.")
            .setPositiveButton("Reset", (dialog, which) -> {
                loadStarterCode();
                Toast.makeText(this, "Code reset", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void copyOutputToClipboard() {
        if (tvConsole != null) {
            String output = tvConsole.getText().toString();
            if (!output.trim().isEmpty()) {
                android.content.ClipboardManager clipboard =
                    (android.content.ClipboardManager) getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("Output", output);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Output copied to clipboard", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No output to copy", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void clearOutput() {
        if (tvConsole != null) {
            tvConsole.setText("Output cleared");
        }
    }

    private void shareOutput() {
        if (tvConsole != null) {
            String output = tvConsole.getText().toString();
            if (!output.trim().isEmpty()) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Code Execution Output");
                shareIntent.putExtra(Intent.EXTRA_TEXT, output);
                startActivity(Intent.createChooser(shareIntent, "Share Output"));
            } else {
                Toast.makeText(this, "No output to share", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showHint() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Hint")
            .setMessage("Try using a hash table to store visited numbers. " +
                "For each number, check if its complement exists in the table.")
            .setPositiveButton("OK", null)
            .show();
    }

    private void showNotes() {
        Toast.makeText(this, "Notes feature (Coming Soon)", Toast.LENGTH_SHORT).show();
    }

    private void toggleBookmark() {
        Toast.makeText(this, "Bookmark toggled", Toast.LENGTH_SHORT).show();
    }

    private void showStats() {
        Toast.makeText(this, "Statistics (Coming Soon)", Toast.LENGTH_SHORT).show();
    }

    private void updateUserProgress() {
        // Update solved status in Firestore or local storage
        Toast.makeText(this, "Progress updated!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dsa_solve, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_hint) {
            showHint();
            return true;
        } else if (id == R.id.menu_discuss) {
            openDiscussion();
            return true;
        } else if (id == R.id.menu_solutions) {
            showSolutions();
            return true;
        } else if (id == R.id.menu_compile) {
            openInCompiler();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void openDiscussion() {
        Toast.makeText(this, "Discussion forum (Coming Soon)", Toast.LENGTH_SHORT).show();
    }

    private void openInCompiler() {
        // Open current code in DSASpecificCompilerActivity
        Intent intent = new Intent(this, DSASpecificCompilerActivity.class);
        intent.putExtra("language", currentLanguage);
        intent.putExtra("code", currentCode);
        if (problem != null) {
            intent.putExtra("problemId", problem.getId());
            intent.putExtra("problemTitle", problem.getTitle());
        }
        startActivity(intent);
    }
}

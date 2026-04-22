package com.example.codedeeply.dsa;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.codedeeply.R;
import com.example.codedeeply.dsa.models.DSAProblem;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.firestore.*;
import java.util.*;

public class DSASolutionActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvTitle, tvDifficulty, tvComplexity;
    private TabLayout tabLayout;
    private ScrollView scrollJava, scrollPython, scrollCpp;
    private TextView tvJavaCode, tvPythonCode, tvCppCode;
    private MaterialButton btnCopyJava, btnCopyPython, btnCopyCpp, btnTryJava, btnTryPython, btnTryCpp;
    private ProgressBar progressBar;

    private DSAProblem problem;
    private FirebaseFirestore db;
    private String problemId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dsa_solution);

        problemId = getIntent().getStringExtra("problemId");
        db = FirebaseFirestore.getInstance();

        initializeViews();
        setupToolbar();
        setupTabLayout();
        loadProblemAndSolutions();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        tvTitle = findViewById(R.id.tvTitle);
        tvDifficulty = findViewById(R.id.tvDifficulty);
        tvComplexity = findViewById(R.id.tvComplexity);
        tabLayout = findViewById(R.id.tabLayout);
        scrollJava = findViewById(R.id.scrollJava);
        scrollPython = findViewById(R.id.scrollPython);
        scrollCpp = findViewById(R.id.scrollCpp);
        tvJavaCode = findViewById(R.id.tvJavaCode);
        tvPythonCode = findViewById(R.id.tvPythonCode);
        tvCppCode = findViewById(R.id.tvCppCode);
        btnCopyJava = findViewById(R.id.btnCopyJava);
        btnCopyPython = findViewById(R.id.btnCopyPython);
        btnCopyCpp = findViewById(R.id.btnCopyCpp);
        btnTryJava = findViewById(R.id.btnTryJava);
        btnTryPython = findViewById(R.id.btnTryPython);
        btnTryCpp = findViewById(R.id.btnTryCpp);
        progressBar = findViewById(R.id.progressBar);

        // Button listeners
        btnCopyJava.setOnClickListener(v -> copyCode(tvJavaCode.getText().toString(), "Java"));
        btnCopyPython.setOnClickListener(v -> copyCode(tvPythonCode.getText().toString(), "Python"));
        btnCopyCpp.setOnClickListener(v -> copyCode(tvCppCode.getText().toString(), "C++"));

        btnTryJava.setOnClickListener(v -> trySolution("java", tvJavaCode.getText().toString()));
        btnTryPython.setOnClickListener(v -> trySolution("python", tvPythonCode.getText().toString()));
        btnTryCpp.setOnClickListener(v -> trySolution("cpp", tvCppCode.getText().toString()));
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Solutions");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }
    private void trySolution(String language, String code) {
        Intent intent = new Intent(this, DSASpecificCompilerActivity.class);
        intent.putExtra("language", language);

        // Wrap the solution code with main method if it's Java
        String wrappedCode = wrapSolutionForExecution(code, language);
        intent.putExtra("code", wrappedCode);

        if (problem != null) {
            intent.putExtra("problemId", problem.getId());
            intent.putExtra("problemTitle", problem.getTitle());
        }
        startActivity(intent);
    }

    private String wrapSolutionForExecution(String code, String language) {
        switch (language) {
            case "java":
                return wrapJavaSolutionForExecution(code);
            case "python":
                return wrapPythonSolutionForExecution(code);
            case "cpp":
                return wrapCppSolutionForExecution(code);
            default:
                return code;
        }
    }



    private String wrapPythonSolutionForExecution(String solutionCode) {
        // Extract the optimal solution (not the brute force one)
        String cleanSolution = extractPythonSolutionClass(solutionCode);

        return cleanSolution + "\n\n" +
            "# Test the solution\n" +
            "if __name__ == \"__main__\":\n" +
            "    sol = Solution()\n" +
            "    \n" +
            "    print(\"=== Testing Solution ===\")\n" +
            "    \n" +
            "    # Test Case 1\n" +
            "    nums1 = [2, 7, 11, 15]\n" +
            "    target1 = 9\n" +
            "    result1 = sol.twoSum(nums1, target1)\n" +
            "    print(f\"Test 1 - Input: [2,7,11,15], Target: 9\")\n" +
            "    print(f\"Expected: [0, 1]\")\n" +
            "    print(f\"Result: {result1}\")\n" +
            "    print()\n" +
            "    \n" +
            "    # Test Case 2\n" +
            "    nums2 = [3, 2, 4]\n" +
            "    target2 = 6\n" +
            "    result2 = sol.twoSum(nums2, target2)\n" +
            "    print(f\"Test 2 - Input: [3,2,4], Target: 6\")\n" +
            "    print(f\"Expected: [1, 2]\")\n" +
            "    print(f\"Result: {result2}\")\n" +
            "    print()\n" +
            "    \n" +
            "    # Test Case 3\n" +
            "    nums3 = [3, 3]\n" +
            "    target3 = 6\n" +
            "    result3 = sol.twoSum(nums3, target3)\n" +
            "    print(f\"Test 3 - Input: [3,3], Target: 6\")\n" +
            "    print(f\"Expected: [0, 1]\")\n" +
            "    print(f\"Result: {result3}\")";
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
    private String extractPythonSolutionClass(String solutionCode) {
        // Extract the optimal solution (before the alternative solution)
        String[] lines = solutionCode.split("\n");
        StringBuilder cleanCode = new StringBuilder();
        boolean inOptimalSolution = false;
        boolean inCommentBlock = false;

        for (String line : lines) {
            String trimmed = line.trim();

            // Skip comment blocks
            if (trimmed.startsWith("'''") || trimmed.startsWith("\"\"\"")) {
                inCommentBlock = !inCommentBlock;
                continue;
            }
            if (inCommentBlock) {
                continue;
            }

            // Start capturing at the optimal solution
            if (trimmed.startsWith("class Solution:") && !inOptimalSolution) {
                inOptimalSolution = true;
            }

            // Stop before the alternative solution
            if (inOptimalSolution && trimmed.contains("# Alternative:")) {
                break;
            }

            if (inOptimalSolution) {
                cleanCode.append(line).append("\n");
            }
        }

        return cleanCode.toString().trim();
    }

    private String wrapCppSolutionForExecution(String solutionCode) {
        // Extract the optimal solution
        String cleanSolution = extractCppSolutionClass(solutionCode);

        return "#include <iostream>\n" +
            "#include <vector>\n" +
            "#include <unordered_map>\n" +
            "using namespace std;\n\n" +
            cleanSolution + "\n\n" +
            "int main() {\n" +
            "    Solution sol;\n" +
            "    \n" +
            "    cout << \"=== Testing Solution ===\" << endl;\n" +
            "    \n" +
            "    // Test Case 1\n" +
            "    vector<int> nums1 = {2, 7, 11, 15};\n" +
            "    int target1 = 9;\n" +
            "    vector<int> result1 = sol.twoSum(nums1, target1);\n" +
            "    cout << \"Test 1 - Input: [2,7,11,15], Target: 9\" << endl;\n" +
            "    cout << \"Expected: [0, 1]\" << endl;\n" +
            "    cout << \"Result: [\";\n" +
            "    for (size_t i = 0; i < result1.size(); i++) {\n" +
            "        cout << result1[i];\n" +
            "        if (i < result1.size() - 1) cout << \", \";\n" +
            "    }\n" +
            "    cout << \"]\" << endl << endl;\n" +
            "    \n" +
            "    // Test Case 2\n" +
            "    vector<int> nums2 = {3, 2, 4};\n" +
            "    int target2 = 6;\n" +
            "    vector<int> result2 = sol.twoSum(nums2, target2);\n" +
            "    cout << \"Test 2 - Input: [3,2,4], Target: 6\" << endl;\n" +
            "    cout << \"Expected: [1, 2]\" << endl;\n" +
            "    cout << \"Result: [\";\n" +
            "    for (size_t i = 0; i < result2.size(); i++) {\n" +
            "        cout << result2[i];\n" +
            "        if (i < result2.size() - 1) cout << \", \";\n" +
            "    }\n" +
            "    cout << \"]\" << endl << endl;\n" +
            "    \n" +
            "    // Test Case 3\n" +
            "    vector<int> nums3 = {3, 3};\n" +
            "    int target3 = 6;\n" +
            "    vector<int> result3 = sol.twoSum(nums3, target3);\n" +
            "    cout << \"Test 3 - Input: [3,3], Target: 6\" << endl;\n" +
            "    cout << \"Expected: [0, 1]\" << endl;\n" +
            "    cout << \"Result: [\";\n" +
            "    for (size_t i = 0; i < result3.size(); i++) {\n" +
            "        cout << result3[i];\n" +
            "        if (i < result3.size() - 1) cout << \", \";\n" +
            "    }\n" +
            "    cout << \"]\" << endl;\n" +
            "    \n" +
            "    return 0;\n" +
            "}";
    }

    private String extractCppSolutionClass(String solutionCode) {
        // Extract the optimal solution (before the alternative)
        String[] lines = solutionCode.split("\n");
        StringBuilder cleanCode = new StringBuilder();
        boolean inOptimalSolution = false;
        boolean inCommentBlock = false;

        for (String line : lines) {
            String trimmed = line.trim();

            // Handle block comments
            if (trimmed.startsWith("/*")) {
                inCommentBlock = true;
                continue;
            }
            if (inCommentBlock && trimmed.endsWith("*/")) {
                inCommentBlock = false;
                continue;
            }
            if (inCommentBlock) {
                continue;
            }

            // Skip single line comments unless they're part of the class
            if (trimmed.startsWith("//") && !trimmed.contains("class Solution") &&
                !trimmed.contains("vector<int> twoSum")) {
                continue;
            }

            // Start capturing at the optimal solution
            if (trimmed.contains("class Solution") && !inOptimalSolution) {
                inOptimalSolution = true;
            }

            // Stop before the alternative solution
            if (inOptimalSolution && trimmed.contains("// Alternative:")) {
                break;
            }

            if (inOptimalSolution) {
                cleanCode.append(line).append("\n");
            }
        }

        return cleanCode.toString().trim();
    }
    private void setupTabLayout() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: // Java
                        scrollJava.setVisibility(View.VISIBLE);
                        scrollPython.setVisibility(View.GONE);
                        scrollCpp.setVisibility(View.GONE);
                        break;
                    case 1: // Python
                        scrollJava.setVisibility(View.GONE);
                        scrollPython.setVisibility(View.VISIBLE);
                        scrollCpp.setVisibility(View.GONE);
                        break;
                    case 2: // C++
                        scrollJava.setVisibility(View.GONE);
                        scrollPython.setVisibility(View.GONE);
                        scrollCpp.setVisibility(View.VISIBLE);
                        break;
                }
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadProblemAndSolutions() {
        if (problemId == null) {
            showSampleSolutions();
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
                        updateProblemInfo();
                        loadSolutions();
                    } else {
                        showSampleSolutions();
                    }
                } else {
                    showSampleSolutions();
                }
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                showSampleSolutions();
            });
    }

    private void updateProblemInfo() {
        tvTitle.setText(problem.getTitle());
        tvDifficulty.setText(problem.getDifficulty());
        tvDifficulty.setBackgroundColor(problem.getDifficultyColor());

        // Set complexity info
        tvComplexity.setText("Time: O(n) | Space: O(n)");
    }

    private void loadSolutions() {
        // Load solutions from Firestore or use default
        String javaSolution = getJavaSolution();
        String pythonSolution = getPythonSolution();
        String cppSolution = getCppSolution();

        tvJavaCode.setText(javaSolution);
        tvPythonCode.setText(pythonSolution);
        tvCppCode.setText(cppSolution);
    }

    private void showSampleSolutions() {
        tvTitle.setText("Two Sum");
        tvDifficulty.setText("Easy");
        tvDifficulty.setBackgroundColor(0xFF4CAF50);
        tvComplexity.setText("Time: O(n) | Space: O(n)");

        // Set sample solutions
        tvJavaCode.setText(getJavaSolution());
        tvPythonCode.setText(getPythonSolution());
        tvCppCode.setText(getCppSolution());
    }



    private String getJavaSolution() {
        return "import java.util.*;\n\n" +
            "class Solution {\n\n" +
            "    public static void main(String[] args) {\n" +
            "        Solution sol = new Solution();\n\n" +
            "        System.out.println(\"=== Testing Two Sum Solution ===\");\n\n" +
            "        int[] nums1 = {2, 7, 11, 15};\n" +
            "        int[] result1 = sol.twoSum(nums1, 9);\n" +
            "        System.out.println(\"Test 1 Result: \" + Arrays.toString(result1));\n\n" +
            "        int[] nums2 = {3, 2, 4};\n" +
            "        int[] result2 = sol.twoSum(nums2, 6);\n" +
            "        System.out.println(\"Test 2 Result: \" + Arrays.toString(result2));\n\n" +
            "        int[] nums3 = {3, 3};\n" +
            "        int[] result3 = sol.twoSum(nums3, 6);\n" +
            "        System.out.println(\"Test 3 Result: \" + Arrays.toString(result3));\n" +
            "    }\n\n" +
            "    public int[] twoSum(int[] nums, int target) {\n" +
            "        Map<Integer, Integer> map = new HashMap<>();\n" +
            "        for (int i = 0; i < nums.length; i++) {\n" +
            "            int complement = target - nums[i];\n" +
            "            if (map.containsKey(complement)) {\n" +
            "                return new int[]{map.get(complement), i};\n" +
            "            }\n" +
            "            map.put(nums[i], i);\n" +
            "        }\n" +
            "        return new int[]{-1, -1};\n" +
            "    }\n" +
            "}\n";
    }


    private String wrapJavaSolutionForExecution(String solutionCode) {
        // Extract just the Solution class
        String cleanSolution = extractJavaSolutionClass(solutionCode);

        // For Piston compiler, we need Main class ABOVE Solution class
        return "import java.util.*;\n\n" +
            "public class Main {\n" +
            "    public static void main(String[] args) {\n" +
            "        Solution sol = new Solution();\n" +
            "        \n" +
            "        System.out.println(\"=== Testing Two Sum Solution ===\");\n" +
            "        \n" +
            "        // Test Case 1\n" +
            "        int[] nums1 = {2, 7, 11, 15};\n" +
            "        int target1 = 9;\n" +
            "        int[] result1 = sol.twoSum(nums1, target1);\n" +
            "        System.out.println(\"Test 1: nums=[2,7,11,15], target=9\");\n" +
            "        System.out.println(\"Expected: [0, 1]\");\n" +
            "        System.out.println(\"Result: \" + Arrays.toString(result1));\n" +
            "        System.out.println();\n" +
            "        \n" +
            "        // Test Case 2\n" +
            "        int[] nums2 = {3, 2, 4};\n" +
            "        int target2 = 6;\n" +
            "        int[] result2 = sol.twoSum(nums2, target2);\n" +
            "        System.out.println(\"Test 2: nums=[3,2,4], target=6\");\n" +
            "        System.out.println(\"Expected: [1, 2]\");\n" +
            "        System.out.println(\"Result: \" + Arrays.toString(result2));\n" +
            "        System.out.println();\n" +
            "        \n" +
            "        // Test Case 3\n" +
            "        int[] nums3 = {3, 3};\n" +
            "        int target3 = 6;\n" +
            "        int[] result3 = sol.twoSum(nums3, target3);\n" +
            "        System.out.println(\"Test 3: nums=[3,3], target=6\");\n" +
            "        System.out.println(\"Expected: [0, 1]\");\n" +
            "        System.out.println(\"Result: \" + Arrays.toString(result3));\n" +
            "        \n" +
            "        System.out.println(\"\\n✅ Solution tested successfully!\");\n" +
            "    }\n" +
            "}\n\n" +
            cleanSolution;
    }

    private String extractJavaSolutionClass(String solutionCode) {
        // Find the Solution class definition
        String[] lines = solutionCode.split("\n");
        StringBuilder cleanCode = new StringBuilder();
        boolean inSolutionClass = false;
        int braceCount = 0;

        for (String line : lines) {
            String trimmed = line.trim();

            // Skip comments
            if (trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*")) {
                continue;
            }

            // Start capturing when we find class Solution
            if (trimmed.startsWith("class Solution")) {
                inSolutionClass = true;
            }

            if (inSolutionClass) {
                cleanCode.append(line).append("\n");

                // Count braces to know when class ends
                for (char c : line.toCharArray()) {
                    if (c == '{') braceCount++;
                    if (c == '}') braceCount--;
                }

                // Stop when we've closed all braces (end of class)
                if (braceCount == 0 && inSolutionClass && line.contains("}")) {
                    break;
                }
            }
        }

        String result = cleanCode.toString().trim();

        // Ensure it ends properly
        if (!result.endsWith("}")) {
            result += "\n}";
        }

        return result;
    }
    private String getPythonSolution() {
        return "# Optimal Solution - O(n) time, O(n) space\n" +
            "class Solution:\n" +
            "    def twoSum(self, nums: List[int], target: int) -> List[int]:\n" +
            "        hashmap = {}\n" +
            "        for i, num in enumerate(nums):\n" +
            "            complement = target - num\n" +
            "            if complement in hashmap:\n" +
            "                return [hashmap[complement], i]\n" +
            "            hashmap[num] = i\n" +
            "        return []\n\n" +
            "# Alternative: Brute Force - O(n²) time, O(1) space\n" +
            "'''\n" +
            "class Solution:\n" +
            "    def twoSum(self, nums, target):\n" +
            "        for i in range(len(nums)):\n" +
            "            for j in range(i + 1, len(nums)):\n" +
            "                if nums[i] + nums[j] == target:\n" +
            "                    return [i, j]\n" +
            "        return []\n" +
            "'''\n\n" +
            "# Complexity Analysis:\n" +
            "# Time: O(n) - Single pass through list\n" +
            "# Space: O(n) - Dictionary stores up to n elements";
    }

    private String getCppSolution() {
        return "// Optimal Solution - O(n) time, O(n) space\n" +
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
            "};\n\n" +
            "// Alternative: Brute Force - O(n²) time, O(1) space\n" +
            "/*\n" +
            "class Solution {\n" +
            "public:\n" +
            "    vector<int> twoSum(vector<int>& nums, int target) {\n" +
            "        for (int i = 0; i < nums.size(); i++) {\n" +
            "            for (int j = i + 1; j < nums.size(); j++) {\n" +
            "                if (nums[i] + nums[j] == target) {\n" +
            "                    return {i, j};\n" +
            "                }\n" +
            "            }\n" +
            "        }\n" +
            "        return {};\n" +
            "    }\n" +
            "};\n" +
            "*/\n\n" +
            "// Complexity Analysis:\n" +
            "// Time: O(n) - Single pass through vector\n" +
            "// Space: O(n) - Unordered map stores up to n elements";
    }

    private void copyCode(String code, String language) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText(language + " Solution", code);
        clipboard.setPrimaryClip(clip);

        Toast.makeText(this, language + " solution copied to clipboard", Toast.LENGTH_SHORT).show();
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

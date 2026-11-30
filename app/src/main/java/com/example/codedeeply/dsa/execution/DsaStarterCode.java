package com.example.codedeeply.dsa.execution;

/** Compilable full-program starters used by the stdin/stdout DSA runner. */
public final class DsaStarterCode {
    private DsaStarterCode() {}

    public static String forProblem(String language, String problemId, DsaProblemSpec spec) {
        if ("two-sum".equals(problemId)) return twoSum(language);
        String guide = "Input: " + spec.inputFormat + "\nOutput: " + spec.outputFormat;
        switch (language) {
            case "java":
                return "import java.util.*;\n"
                        + "import java.io.*;\n\n"
                        + "public class Main {\n"
                        + "    public static void main(String[] args) throws Exception {\n"
                        + "        Scanner in = new Scanner(System.in);\n"
                        + "        // " + guide.replace("\n", "\n        // ") + "\n"
                        + "        // TODO: read the input, solve the problem, and print the answer.\n"
                        + "    }\n"
                        + "}\n";
            case "python":
                return "import sys\n\n"
                        + "def main():\n"
                        + "    data = sys.stdin.read().split()\n"
                        + "    # " + guide.replace("\n", "\n    # ") + "\n"
                        + "    # TODO: parse data, solve the problem, and print the answer.\n"
                        + "\n"
                        + "if __name__ == '__main__':\n"
                        + "    main()\n";
            case "cpp":
                return "#include <bits/stdc++.h>\n"
                        + "using namespace std;\n\n"
                        + "int main() {\n"
                        + "    ios::sync_with_stdio(false);\n"
                        + "    cin.tie(nullptr);\n"
                        + "    // " + guide.replace("\n", "\n    // ") + "\n"
                        + "    // TODO: read the input, solve the problem, and print the answer.\n"
                        + "    return 0;\n"
                        + "}\n";
            case "javascript":
                return "const fs = require('fs');\n"
                        + "const data = fs.readFileSync(0, 'utf8').trim().split(/\\s+/);\n"
                        + "// " + guide.replace("\n", "\n// ") + "\n"
                        + "// TODO: parse data, solve the problem, and print the answer.\n";
            default:
                throw new IllegalArgumentException("Unsupported language: " + language);
        }
    }

    private static String twoSum(String language) {
        switch (language) {
            case "java":
                return "import java.util.*;\n\n"
                        + "public class Main {\n"
                        + "    public static void main(String[] args) {\n"
                        + "        Scanner in = new Scanner(System.in);\n"
                        + "        int n = in.nextInt(), target = in.nextInt();\n"
                        + "        int[] nums = new int[n];\n"
                        + "        for (int i = 0; i < n; i++) nums[i] = in.nextInt();\n"
                        + "        Map<Integer, Integer> seen = new HashMap<>();\n"
                        + "        for (int i = 0; i < n; i++) {\n"
                        + "            int other = target - nums[i];\n"
                        + "            if (seen.containsKey(other)) {\n"
                        + "                int a = seen.get(other), b = i;\n"
                        + "                System.out.println(Math.min(a, b) + \" \" + Math.max(a, b));\n"
                        + "                return;\n"
                        + "            }\n"
                        + "            seen.put(nums[i], i);\n"
                        + "        }\n"
                        + "        System.out.println(-1);\n"
                        + "    }\n"
                        + "}\n";
            case "python":
                return "import sys\n\n"
                        + "data = list(map(int, sys.stdin.buffer.read().split()))\n"
                        + "n, target = data[0], data[1]\n"
                        + "nums = data[2:2 + n]\n"
                        + "seen = {}\n"
                        + "for i, value in enumerate(nums):\n"
                        + "    other = target - value\n"
                        + "    if other in seen:\n"
                        + "        print(*sorted((seen[other], i)))\n"
                        + "        break\n"
                        + "    seen[value] = i\n"
                        + "else:\n"
                        + "    print(-1)\n";
            case "cpp":
                return "#include <bits/stdc++.h>\n"
                        + "using namespace std;\n\n"
                        + "int main() {\n"
                        + "    ios::sync_with_stdio(false); cin.tie(nullptr);\n"
                        + "    int n, target; if (!(cin >> n >> target)) return 0;\n"
                        + "    vector<int> nums(n); for (int& value : nums) cin >> value;\n"
                        + "    unordered_map<int, int> seen;\n"
                        + "    for (int i = 0; i < n; ++i) {\n"
                        + "        auto it = seen.find(target - nums[i]);\n"
                        + "        if (it != seen.end()) { cout << min(it->second, i) << ' ' << max(it->second, i) << '\\n'; return 0; }\n"
                        + "        seen[nums[i]] = i;\n"
                        + "    }\n"
                        + "    cout << -1 << '\\n';\n"
                        + "}\n";
            case "javascript":
                return "const fs = require('fs');\n"
                        + "const data = fs.readFileSync(0, 'utf8').trim().split(/\\s+/).map(Number);\n"
                        + "const n = data[0], target = data[1], nums = data.slice(2, 2 + n);\n"
                        + "const seen = new Map();\n"
                        + "for (let i = 0; i < n; i++) {\n"
                        + "  const other = target - nums[i];\n"
                        + "  if (seen.has(other)) {\n"
                        + "    console.log([seen.get(other), i].sort((a, b) => a - b).join(' '));\n"
                        + "    process.exit(0);\n"
                        + "  }\n"
                        + "  seen.set(nums[i], i);\n"
                        + "}\n"
                        + "console.log(-1);\n";
            default:
                throw new IllegalArgumentException("Unsupported language: " + language);
        }
    }
}

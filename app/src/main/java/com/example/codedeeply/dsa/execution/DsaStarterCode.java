package com.example.codedeeply.dsa.execution;

import android.content.Context;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Loads complete, editable stdin/stdout programs for the bundled DSA catalog. */
public final class DsaStarterCode {
    private static final String ASSET_DIRECTORY = "dsa_starters/";
    private static final Map<String, Map<String, String>> CACHE = new ConcurrentHashMap<>();

    private DsaStarterCode() {}

    public static String forProblem(Context context, String language, String problemId,
                                    DsaProblemSpec spec) {
        if (context == null || language == null || problemId == null || spec == null) {
            throw new IllegalArgumentException("A problem, language, and input/output spec are required.");
        }
        String normalizedLanguage = language.trim().toLowerCase(java.util.Locale.ROOT);
        Map<String, String> programs = CACHE.get(normalizedLanguage);
        if (programs == null) {
            programs = loadPrograms(context, normalizedLanguage);
            CACHE.put(normalizedLanguage, programs);
        }
        String source = programs.get(problemId);
        if (source == null) {
            throw new IllegalArgumentException("No " + normalizedLanguage
                    + " solution template is bundled for problem " + problemId + ".");
        }
        return wrap(normalizedLanguage, source);
    }

    /** Returns the IDs bundled for a language; used to keep catalog and compiler coverage aligned. */
    public static Map<String, String> getPrograms(Context context, String language) {
        if (context == null || language == null) return Collections.emptyMap();
        String normalizedLanguage = language.trim().toLowerCase(java.util.Locale.ROOT);
        Map<String, String> cached = CACHE.get(normalizedLanguage);
        if (cached == null) {
            cached = loadPrograms(context, normalizedLanguage);
            CACHE.put(normalizedLanguage, cached);
        }
        return Collections.unmodifiableMap(cached);
    }

    private static Map<String, String> loadPrograms(Context context, String language) {
        if (!("java".equals(language) || "python".equals(language)
                || "cpp".equals(language) || "javascript".equals(language))) {
            throw new IllegalArgumentException("Unsupported DSA language: " + language);
        }

        String assetPath = ASSET_DIRECTORY + language + ".txt";
        Map<String, String> programs = new LinkedHashMap<>();
        try (InputStream stream = context.getAssets().open(assetPath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String currentId = null;
            StringBuilder source = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("@@@") && line.endsWith("@@@")) {
                    String marker = line.substring(3, line.length() - 3);
                    if ("END".equals(marker)) {
                        if (currentId != null) {
                            programs.put(currentId, source.toString().stripLeading());
                        }
                        currentId = null;
                        source.setLength(0);
                    } else {
                        if (currentId != null) {
                            throw new IOException("Missing @@@END@@@ before " + line);
                        }
                        currentId = marker;
                        source.setLength(0);
                    }
                } else if (currentId != null) {
                    source.append(line).append('\n');
                } else if (!line.isBlank()) {
                    throw new IOException("Unexpected text outside a problem block in " + assetPath);
                }
            }
            if (currentId != null) throw new IOException("Unclosed problem block: " + currentId);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load DSA program catalog " + assetPath, exception);
        }
        if (programs.isEmpty()) throw new IllegalStateException("DSA program catalog is empty: " + assetPath);
        return programs;
    }

    private static String wrap(String language, String body) {
        switch (language) {
            case "java":
                return javaProgram(body);
            case "python":
                return pythonProgram(body);
            case "cpp":
                return cppProgram(body);
            case "javascript":
                return javascriptProgram(body);
            default:
                throw new IllegalArgumentException("Unsupported DSA language: " + language);
        }
    }

    private static String javaProgram(String body) {
        return """
                import java.io.*;
                import java.util.*;

                public class Main {
                    static Scanner in;
                    static int tokenCount;
                    static String nextToken() { tokenCount++; return in.next(); }
                    static int nextInt() { tokenCount++; return in.nextInt(); }
                    static long nextLong() { tokenCount++; return in.nextLong(); }
                    static int[] readArray(int n) {
                        int[] values = new int[n];
                        for (int i = 0; i < n; i++) values[i] = nextInt();
                        return values;
                    }
                    static class TreeNode {
                        int val; TreeNode left, right;
                        TreeNode(int value) { val = value; }
                    }
                    static TreeNode readTree(int count) {
                        int end = inTokensRead() + count;
                        if (count == 0) return null;
                        String first = nextToken();
                        if ("#".equals(first)) {
                            while (inTokensRead() < end) nextToken();
                            return null;
                        }
                        TreeNode root = new TreeNode(Integer.parseInt(first));
                        Queue<TreeNode> queue = new ArrayDeque<>();
                        queue.add(root);
                        while (inTokensRead() < end && !queue.isEmpty()) {
                            TreeNode node = queue.remove();
                            if (inTokensRead() < end) {
                                String left = nextToken();
                                if (!"#".equals(left)) { node.left = new TreeNode(Integer.parseInt(left)); queue.add(node.left); }
                            }
                            if (inTokensRead() < end) {
                                String right = nextToken();
                                if (!"#".equals(right)) { node.right = new TreeNode(Integer.parseInt(right)); queue.add(node.right); }
                            }
                        }
                        while (inTokensRead() < end) nextToken();
                        return root;
                    }
                    static int inTokensRead() { return tokenCount; }
                    static String joinInts(int[] values) {
                        StringJoiner out = new StringJoiner(" ");
                        for (int value : values) out.add(String.valueOf(value));
                        return out.toString();
                    }
                    static String joinLongs(long[] values) {
                        StringJoiner out = new StringJoiner(" ");
                        for (long value : values) out.add(String.valueOf(value));
                        return out.toString();
                    }
                    static String joinValues(Collection<?> values) {
                        StringJoiner out = new StringJoiner(" ");
                        for (Object value : values) out.add(String.valueOf(value));
                        return out.toString();
                    }
                    static List<Integer> levelValues(TreeNode root) {
                        List<Integer> values = new ArrayList<>();
                        if (root == null) return values;
                        Queue<TreeNode> queue = new ArrayDeque<>(); queue.add(root);
                        while (!queue.isEmpty()) {
                            TreeNode node = queue.remove(); values.add(node.val);
                            if (node.left != null) queue.add(node.left);
                            if (node.right != null) queue.add(node.right);
                        }
                        return values;
                    }
                    static boolean sameTree(TreeNode a, TreeNode b) {
                        if (a == null || b == null) return a == b;
                        return a.val == b.val && sameTree(a.left, b.left) && sameTree(a.right, b.right);
                    }
                @@@BODY@@@
                    public static void main(String[] args) throws Exception {
                        in = new Scanner(System.in);
                        if (in.hasNext()) solve();
                    }
                }
                """.replace("@@@BODY@@@", body);
    }

    private static String pythonProgram(String body) {
        return """
                import sys, collections, itertools, bisect, heapq, math
                import builtins
                def print(*values, sep=' ', end='\n', file=None, flush=False):
                    builtins.print(*(str(value).lower() if isinstance(value, bool) else value for value in values),
                                   sep=sep, end=end, file=file, flush=flush)
                _tokens = sys.stdin.buffer.read().decode().split()
                _pos = 0
                def next_token():
                    global _pos
                    value = _tokens[_pos]
                    _pos += 1
                    return value
                def next_int(): return int(next_token())
                def read_array(n): return [next_int() for _ in range(n)]
                class TreeNode:
                    def __init__(self, value): self.val, self.left, self.right = value, None, None
                def read_tree(n):
                    if n == 0: return None
                    end = _pos + n
                    first = next_token()
                    if first == '#':
                        while _pos < end: next_token()
                        return None
                    root = TreeNode(int(first))
                    queue = collections.deque([root])
                    while _pos < end and queue:
                        node = queue.popleft()
                        if _pos < end:
                            value = next_token()
                            if value != '#': node.left = TreeNode(int(value)); queue.append(node.left)
                        if _pos < end:
                            value = next_token()
                            if value != '#': node.right = TreeNode(int(value)); queue.append(node.right)
                    while _pos < end: next_token()
                    return root
                def level_values(root):
                    if not root: return []
                    result, queue = [], collections.deque([root])
                    while queue:
                        node = queue.popleft(); result.append(node.val)
                        if node.left: queue.append(node.left)
                        if node.right: queue.append(node.right)
                    return result
                def same_tree(a, b):
                    if not a or not b: return a is b
                    return a.val == b.val and same_tree(a.left, b.left) and same_tree(a.right, b.right)

                @@@BODY@@@
                """.replace("@@@BODY@@@", body);
    }

    private static String cppProgram(String body) {
        return """
                #include <bits/stdc++.h>
                using namespace std;
                vector<string> _tokens; int _pos = 0;
                string nextToken() { return _tokens.at(_pos++); }
                int nextInt() { return stoi(nextToken()); }
                vector<int> readArray(int n) { vector<int> a(n); for (int& x : a) x = nextInt(); return a; }
                struct TreeNode { int val; TreeNode *left=nullptr, *right=nullptr; explicit TreeNode(int v):val(v){} };
                TreeNode* readTree(int n) {
                    if (!n) return nullptr;
                    int end = _pos + n; string first = nextToken();
                    if (first == "#") { while (_pos < end) nextToken(); return nullptr; }
                    TreeNode* root = new TreeNode(stoi(first)); queue<TreeNode*> q; q.push(root);
                    while (_pos < end && !q.empty()) {
                        TreeNode* node=q.front(); q.pop();
                        if (_pos<end) { string x=nextToken(); if(x!="#"){node->left=new TreeNode(stoi(x));q.push(node->left);} }
                        if (_pos<end) { string x=nextToken(); if(x!="#"){node->right=new TreeNode(stoi(x));q.push(node->right);} }
                    }
                    while (_pos < end) nextToken(); return root;
                }
                vector<int> levelValues(TreeNode* root) {
                    vector<int> v; if(!root)return v; queue<TreeNode*> q; q.push(root);
                    while(!q.empty()){auto n=q.front();q.pop();v.push_back(n->val);if(n->left)q.push(n->left);if(n->right)q.push(n->right);} return v;
                }
                bool sameTree(TreeNode* a, TreeNode* b) {
                    if(!a||!b)return a==b; return a->val==b->val&&sameTree(a->left,b->left)&&sameTree(a->right,b->right);
                }
                int main() {
                    string _token; while (cin >> _token) _tokens.push_back(_token);
                    if (_tokens.empty()) return 0;
                @@@BODY@@@
                }
                """.replace("@@@BODY@@@", body);
    }

    private static String javascriptProgram(String body) {
        return """
                const fs = require('fs');
                const _tokens = fs.readFileSync(0, 'utf8').trim().split(/\\s+/).filter(Boolean);
                let _pos = 0;
                const nextToken = () => _tokens[_pos++];
                const nextInt = () => Number(nextToken());
                const readArray = n => Array.from({length:n}, nextInt);
                class TreeNode { constructor(val){ this.val=val; this.left=null; this.right=null; } }
                function readTree(n) {
                  if(!n) return null;
                  const end=_pos+n, first=nextToken();
                  if(first==='#'){while(_pos<end)nextToken();return null;}
                  const root=new TreeNode(Number(first)), q=[root]; let h=0;
                  while(_pos<end && h<q.length){const node=q[h++]; if(_pos<end){const x=nextToken();if(x!=='#'){node.left=new TreeNode(Number(x));q.push(node.left);}} if(_pos<end){const x=nextToken();if(x!=='#'){node.right=new TreeNode(Number(x));q.push(node.right);}}}
                  while(_pos<end)nextToken(); return root;
                }
                function levelValues(root){if(!root)return[];const out=[],q=[root];for(let h=0;h<q.length;h++){const n=q[h];out.push(n.val);if(n.left)q.push(n.left);if(n.right)q.push(n.right);}return out;}
                function sameTree(a,b){if(!a||!b)return a===b;return a.val===b.val&&sameTree(a.left,b.left)&&sameTree(a.right,b.right);}

                @@@BODY@@@
                """.replace("@@@BODY@@@", body);
    }
}

package com.example.codedeeply.editor;

import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.text.Spannable;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.text.InputType;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

public class CodeEditorView extends LinearLayout {

    private EditText codeEditor;
    private TextView lineNumbers;
    private HorizontalScrollView horizontalScrollView;
    private String currentLanguage = "java";

    // Language patterns for syntax highlighting
    private Pattern keywordPattern;
    private Pattern commentPattern;
    private Pattern stringPattern;
    private Pattern numberPattern;

    // Color schemes
    private int keywordColor = Color.parseColor("#FF6B6B");
    private int commentColor = Color.parseColor("#6B7280");
    private int stringColor = Color.parseColor("#10B981");
    private int numberColor = Color.parseColor("#8B5CF6");
    private int defaultColor = Color.parseColor("#1F2937");
    private int lineNumberColor = Color.parseColor("#6B7280");
    private int backgroundColor = Color.parseColor("#FFFFFF");

    public CodeEditorView(Context context) {
        super(context);
        init();
    }

    public CodeEditorView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CodeEditorView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setOrientation(HORIZONTAL);
        setBackgroundColor(backgroundColor);

        // Initialize patterns for Java by default
        initializePatterns("java");

        // Create line numbers view
        createLineNumbersView();

        // Create code editor
        createCodeEditor();

        // Create horizontal scroll view
        createHorizontalScrollView();

        setupListeners();
    }

    private void createLineNumbersView() {
        lineNumbers = new TextView(getContext());
        lineNumbers.setId(View.generateViewId());
        lineNumbers.setLayoutParams(new LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.MATCH_PARENT
        ));
        lineNumbers.setTextColor(lineNumberColor);
        lineNumbers.setTextSize(14);
        lineNumbers.setTypeface(getTypeface("monospace"));
        lineNumbers.setPadding(16, 16, 16, 16);
        lineNumbers.setGravity(Gravity.TOP | Gravity.END);
        lineNumbers.setBackgroundColor(backgroundColor);
        lineNumbers.setVerticalScrollBarEnabled(false);
        lineNumbers.setText("1\n");

        addView(lineNumbers);
    }

    private void createCodeEditor() {
        codeEditor = new EditText(getContext());
        codeEditor.setId(View.generateViewId());
        codeEditor.setLayoutParams(new LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        ));
        codeEditor.setTextColor(defaultColor);
        codeEditor.setTextSize(14);
        codeEditor.setTypeface(getTypeface("monospace"));
        codeEditor.setPadding(16, 16, 16, 16);
        codeEditor.setBackgroundColor(backgroundColor);
        codeEditor.setGravity(Gravity.TOP | Gravity.START);
        // Wrap long lines on phones so the insertion point and code stay visible.
        codeEditor.setHorizontallyScrolling(false);
        codeEditor.setSingleLine(false);
        codeEditor.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        codeEditor.setLines(10);
        codeEditor.setMinLines(10);
        codeEditor.setMaxLines(100);
        // Text selection mode can replace the editor's input behavior on some Android versions.
        codeEditor.setTextIsSelectable(false);
        codeEditor.setFocusable(true);
        codeEditor.setFocusableInTouchMode(true);
        codeEditor.setCursorVisible(true);
        codeEditor.setVerticalScrollBarEnabled(true);

        // Remove default EditText background
        codeEditor.setBackground(null);
        codeEditor.setOnScrollChangeListener((view, scrollX, scrollY, oldScrollX, oldScrollY) ->
                lineNumbers.scrollTo(0, scrollY));
    }

    private void createHorizontalScrollView() {
        horizontalScrollView = new HorizontalScrollView(getContext());
        horizontalScrollView.setLayoutParams(new LayoutParams(
            0,
            LayoutParams.MATCH_PARENT,
            1
        ));
        horizontalScrollView.addView(codeEditor);

        addView(horizontalScrollView);
    }

    private void setupListeners() {
        codeEditor.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateLineNumbers();
                applySyntaxHighlighting();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void updateLineNumbers() {
        String text = codeEditor.getText().toString();
        int lines = 1;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\n') lines++;
        }

        StringBuilder lineNumbersText = new StringBuilder();
        for (int i = 1; i <= lines; i++) {
            lineNumbersText.append(i).append("\n");
        }

        lineNumbers.setText(lineNumbersText.toString());
    }

    private void applySyntaxHighlighting() {
        Editable text = codeEditor.getText();
        ForegroundColorSpan[] oldSpans = text.getSpans(0, text.length(), ForegroundColorSpan.class);
        for (ForegroundColorSpan span : oldSpans) text.removeSpan(span);
        if (text.length() == 0) return;

        applyPattern(text, keywordPattern, keywordColor);
        applyPattern(text, numberPattern, numberColor);
        applyPattern(text, stringPattern, stringColor);
        applyPattern(text, commentPattern, commentColor);
    }

    private void applyPattern(Editable text, Pattern pattern, int color) {
        if (pattern == null || pattern.pattern().isEmpty()) return;
        java.util.regex.Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            text.setSpan(new ForegroundColorSpan(color), matcher.start(), matcher.end(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private void initializePatterns(String language) {
        switch (language.toLowerCase()) {
            case "java":
                keywordPattern = Pattern.compile(
                    "\\b(abstract|assert|boolean|break|byte|case|catch|char|class|const|" +
                        "continue|default|do|double|else|enum|extends|final|finally|float|for|" +
                        "goto|if|implements|import|instanceof|int|interface|long|native|new|" +
                        "package|private|protected|public|return|short|static|strictfp|super|" +
                        "switch|synchronized|this|throw|throws|transient|try|void|volatile|while)\\b"
                );
                commentPattern = Pattern.compile("//.*|/\\*[\\s\\S]*?\\*/");
                stringPattern = Pattern.compile("\"[^\"]*\"");
                numberPattern = Pattern.compile("\\b\\d+(\\.\\d+)?\\b");
                break;

            case "python":
                keywordPattern = Pattern.compile(
                    "\\b(and|as|assert|async|await|break|class|continue|def|del|elif|else|" +
                        "except|False|finally|for|from|global|if|import|in|is|lambda|None|" +
                        "nonlocal|not|or|pass|raise|return|True|try|while|with|yield)\\b"
                );
                commentPattern = Pattern.compile("#.*");
                stringPattern = Pattern.compile("\"[^\"]*\"|'[^']*'");
                numberPattern = Pattern.compile("\\b\\d+(\\.\\d+)?\\b");
                break;

            case "cpp":
                keywordPattern = Pattern.compile(
                    "\\b(alignas|alignof|and|and_eq|asm|auto|bitand|bitor|bool|break|case|" +
                        "catch|char|char8_t|char16_t|char32_t|class|compl|concept|const|constexpr|" +
                        "const_cast|continue|co_await|co_return|co_yield|decltype|default|delete|" +
                        "do|double|dynamic_cast|else|enum|explicit|export|extern|false|float|for|" +
                        "friend|goto|if|inline|int|long|mutable|namespace|new|noexcept|not|not_eq|" +
                        "nullptr|operator|or|or_eq|private|protected|public|register|reinterpret_cast|" +
                        "requires|return|short|signed|sizeof|static|static_assert|static_cast|struct|" +
                        "switch|template|this|thread_local|throw|true|try|typedef|typeid|typename|" +
                        "union|unsigned|using|virtual|void|volatile|wchar_t|while|xor|xor_eq)\\b"
                );
                commentPattern = Pattern.compile("//.*|/\\*[\\s\\S]*?\\*/");
                stringPattern = Pattern.compile("\"[^\"]*\"");
                numberPattern = Pattern.compile("\\b\\d+(\\.\\d+)?\\b");
                break;

            case "javascript":
                keywordPattern = Pattern.compile(
                    "\\b(break|case|catch|class|const|continue|debugger|default|delete|do|" +
                        "else|export|extends|finally|for|function|if|import|in|instanceof|new|" +
                        "return|super|switch|this|throw|try|typeof|var|void|while|with|yield|" +
                        "let|static|enum|await|async)\\b"
                );
                commentPattern = Pattern.compile("//.*|/\\*[\\s\\S]*?\\*/");
                stringPattern = Pattern.compile("\"[^\"]*\"|'[^']*'|`[^`]*`");
                numberPattern = Pattern.compile("\\b\\d+(\\.\\d+)?\\b");
                break;

            case "html":
                keywordPattern = Pattern.compile("</?[a-zA-Z][^>]*?>");
                commentPattern = Pattern.compile("<!--[\\s\\S]*?-->");
                stringPattern = Pattern.compile("\\b[a-zA-Z_:][-a-zA-Z0-9_:.]*(?=\\s*=)|\"[^\"]*\"|'[^']*'");
                numberPattern = Pattern.compile("\\b\\d+(?:\\.\\d+)?(?:px|em|rem|%|vh|vw)?\\b");
                break;

            case "css":
                keywordPattern = Pattern.compile("(?m)(?:^|[;{])\\s*[-a-zA-Z]+(?=\\s*:)|\\b(important|inherit|initial|unset|auto|none|block|flex|grid|relative|absolute|fixed)\\b");
                commentPattern = Pattern.compile("/\\*[\\s\\S]*?\\*/");
                stringPattern = Pattern.compile("\"[^\"]*\"|'[^']*'");
                numberPattern = Pattern.compile("\\b\\d+(?:\\.\\d+)?(?:px|em|rem|%|vh|vw|deg|s|ms)?\\b");
                break;

            default:
                // Default patterns for unknown languages
                keywordPattern = Pattern.compile("");
                commentPattern = Pattern.compile("");
                stringPattern = Pattern.compile("");
                numberPattern = Pattern.compile("");
        }
    }

    // Public methods
    public void setText(String text) {
        codeEditor.setText(text);
        updateLineNumbers();
    }

    public String getText() {
        return codeEditor.getText().toString();
    }

    public void addTextChangedListener(TextWatcher watcher) {
        codeEditor.addTextChangedListener(watcher);
    }

    public void setLanguage(String language) {
        this.currentLanguage = language.toLowerCase();
        initializePatterns(currentLanguage);
        applySyntaxHighlighting();
    }

    public void setTextSize(float size) {
        codeEditor.setTextSize(size);
        lineNumbers.setTextSize(size);
    }

    public void setTypeface(String typefaceName) {
        android.graphics.Typeface typeface = getTypeface(typefaceName);
        codeEditor.setTypeface(typeface);
        lineNumbers.setTypeface(typeface);
    }

    private android.graphics.Typeface getTypeface(String typefaceName) {
        switch (typefaceName) {
            case "monospace":
                return android.graphics.Typeface.MONOSPACE;
            case "serif":
                return android.graphics.Typeface.SERIF;
            case "sans_serif":
                return android.graphics.Typeface.SANS_SERIF;
            default:
                return android.graphics.Typeface.MONOSPACE;
        }
    }

    public void showKeyboard() {
        codeEditor.requestFocus();
        InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(codeEditor, InputMethodManager.SHOW_IMPLICIT);
    }

    public void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(codeEditor.getWindowToken(), 0);
    }

    public void setReadOnly(boolean readOnly) {
        codeEditor.setFocusable(!readOnly);
        codeEditor.setFocusableInTouchMode(!readOnly);
        codeEditor.setClickable(!readOnly);
        codeEditor.setLongClickable(!readOnly);
    }

    public void setLineNumbersVisible(boolean visible) {
        lineNumbers.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    public void setTheme(String theme) {
        switch (theme.toLowerCase()) {
            case "dark":
                backgroundColor = Color.parseColor("#1A1D30");
                defaultColor = Color.parseColor("#F2F3FA");
                lineNumberColor = Color.parseColor("#858BA8");
                keywordColor = Color.parseColor("#FF7B72");
                commentColor = Color.parseColor("#9DA4B7");
                stringColor = Color.parseColor("#7EE787");
                numberColor = Color.parseColor("#B392F0");
                break;

            case "light":
            default:
                backgroundColor = Color.parseColor("#FFFFFF");
                defaultColor = Color.parseColor("#1F2937");
                lineNumberColor = Color.parseColor("#6B7280");
                keywordColor = Color.parseColor("#FF6B6B");
                commentColor = Color.parseColor("#6B7280");
                stringColor = Color.parseColor("#10B981");
                numberColor = Color.parseColor("#8B5CF6");
                break;
        }

        codeEditor.setTextColor(defaultColor);
        codeEditor.setBackgroundColor(backgroundColor);
        setBackgroundColor(backgroundColor);
        lineNumbers.setTextColor(lineNumberColor);
        lineNumbers.setBackgroundColor(backgroundColor);

        applySyntaxHighlighting();
    }

    public void insertText(String text) {
        int start = codeEditor.getSelectionStart();
        int end = codeEditor.getSelectionEnd();
        codeEditor.getText().replace(Math.min(start, end), Math.max(start, end), text, 0, text.length());
    }

    public void clear() {
        codeEditor.setText("");
        updateLineNumbers();
    }

    public int getCursorPosition() {
        return codeEditor.getSelectionStart();
    }

    public void setCursorPosition(int position) {
        codeEditor.setSelection(position);
    }

    public void scrollToLine(int line) {
        String text = codeEditor.getText().toString();
        String[] lines = text.split("\n");

        if (line > 0 && line <= lines.length) {
            int position = IntStream.range(0, line - 1).map(i -> lines[i].length() + 1).sum();
            // +1 for newline

            codeEditor.setSelection(position);
            codeEditor.requestFocus();

            // Scroll to position
            codeEditor.post(() -> {
                codeEditor.scrollTo(0, position);
            });
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        hideKeyboard();
    }
}

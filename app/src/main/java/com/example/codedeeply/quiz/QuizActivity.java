package com.example.codedeeply.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.codedeeply.R;
import com.example.codedeeply.model.QuizQuestion;
import com.example.codedeeply.util.AppPreferences;

import java.util.*;

public class QuizActivity extends AppCompatActivity {

    private List<QuizQuestion> questions;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private RadioGroup optionsRadioGroup;
    private TextView questionTextView, tvQuestionCounter, tvTimer, tvScore, tvQuizTitle;
    private Button btnNext, btnPrevious;
    private ProgressBar progressBar;
    private String selectedLanguage;
    private CountDownTimer timer;
    private long timeLeftInMillis = 600000; // 10 minutes in milliseconds
    private final Map<Integer, Integer> answers = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        selectedLanguage = getIntent().getStringExtra("language");
        if (selectedLanguage == null) {
            selectedLanguage = "General";
        }

        initializeViews();
        loadQuestions();
        restoreQuizState(savedInstanceState);
        displayCurrentQuestion();
        startTimer();
    }

    private void initializeViews() {
        questionTextView = findViewById(R.id.tvQuestion);
        optionsRadioGroup = findViewById(R.id.rgOptions);
        btnNext = findViewById(R.id.btnNext);
        btnPrevious = findViewById(R.id.btnPrevious);
        tvQuestionCounter = findViewById(R.id.tvQuestionCounter);
        tvTimer = findViewById(R.id.tvTimer);
        tvScore = findViewById(R.id.tvScore);
        tvQuizTitle = findViewById(R.id.tvQuizTitle);
        progressBar = findViewById(R.id.progressBar);

        // Set quiz title
        tvQuizTitle.setText(selectedLanguage + " Quiz");

        // Set up click listeners
        btnNext.setOnClickListener(v -> onNextClick());
        btnPrevious.setOnClickListener(v -> onPreviousClick());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(selectedLanguage + " Quiz");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        showExitConfirmation();
        return true;
    }

    @Override
    public void onBackPressed() {
        showExitConfirmation();
    }

    private void showExitConfirmation() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Exit Quiz")
            .setMessage("Are you sure you want to exit? Your progress will be lost.")
            .setPositiveButton("Exit", (dialog, which) -> finish())
            .setNegativeButton("Cancel", (dialog, which) -> { })
            .show();
    }

    private void loadQuestions() {
        questions = new ArrayList<>();

        switch (selectedLanguage.toLowerCase()) {
            case "python":
                loadPythonQuestions();
                break;
            case "java":
                loadJavaQuestions();
                break;
            case "javascript":
                loadJavaScriptQuestions();
                break;
            case "c":
                loadCQuestions();
                break;
            case "c++":
                loadCppQuestions();
                break;
            case "html":
                loadHtmlQuestions();
                break;
            case "css":
                loadCssQuestions();
                break;
            case "sql":
                loadSqlQuestions();
                break;
            default:
                loadGeneralQuestions();
                break;
        }
    }

    private void loadPythonQuestions() {
        questions.add(new QuizQuestion(
            "Which keyword is used to define a function in Python?",
            new String[]{"def", "function", "fun", "define"},
            0 // def
        ));
        questions.add(new QuizQuestion(
            "What does PEP 8 stand for in Python?",
            new String[]{"Python Enhancement Proposal", "Python Error Prevention",
                "Program Execution Protocol", "Python Extension Package"},
            0 // Python Enhancement Proposal
        ));
        questions.add(new QuizQuestion(
            "How do you comment a single line in Python?",
            new String[]{"// comment", "# comment", "/* comment */", "<!-- comment -->"},
            1 // # comment
        ));
        questions.add(new QuizQuestion(
            "Which of these is a mutable data type in Python?",
            new String[]{"Tuple", "String", "List", "None of the above"},
            2 // List
        ));
        questions.add(new QuizQuestion(
            "What is the output of: print(2 ** 3)",
            new String[]{"6", "8", "9", "5"},
            1 // 8
        ));
        questions.add(new QuizQuestion(
            "Which method is used to add an element to a list?",
            new String[]{"append()", "add()", "insert()", "push()"},
            0 // append()
        ));
        questions.add(new QuizQuestion(
            "What does the 'self' parameter represent in a class method?",
            new String[]{"The class itself", "The parent class", "The instance of the class", "A static method"},
            2 // The instance of the class
        ));
        questions.add(new QuizQuestion(
            "Which module is used for regular expressions in Python?",
            new String[]{"regex", "re", "regexp", "pattern"},
            1 // re
        ));
        questions.add(new QuizQuestion(
            "What is the purpose of __init__ method in Python?",
            new String[]{"To initialize class variables", "To import modules",
                "To create inheritance", "To define static methods"},
            0 // To initialize class variables
        ));
        questions.add(new QuizQuestion(
            "Which of these is NOT a valid variable name in Python?",
            new String[]{"_variable", "variable_name", "2variable", "Variable"},
            2 // 2variable
        ));
        questions.add(new QuizQuestion(
            "What is the output of: 'hello'[1:4]",
            new String[]{"hel", "ell", "llo", "hell"},
            1 // ell
        ));
        questions.add(new QuizQuestion(
            "Which of these is used for floor division?",
            new String[]{"/", "//", "%", "*"},
            1 // //
        ));
        questions.add(new QuizQuestion(
            "What does the 'yield' keyword do?",
            new String[]{"Returns a value from function", "Creates a generator",
                "Stops execution", "Imports a module"},
            1 // Creates a generator
        ));
        questions.add(new QuizQuestion(
            "Which of these creates a dictionary?",
            new String[]{"{}", "[]", "()", "<>"},
            0 // {}
        ));
        questions.add(new QuizQuestion(
            "What is the purpose of 'lambda' functions?",
            new String[]{"To create anonymous functions", "To import modules",
                "To handle exceptions", "To define classes"},
            0 // To create anonymous functions
        ));
        questions.add(new QuizQuestion(
            "Which method is used to read input from user?",
            new String[]{"input()", "read()", "scan()", "get_input()"},
            0 // input()
        ));
        questions.add(new QuizQuestion(
            "What does 'pass' do in Python?",
            new String[]{"Exits the program", "Does nothing", "Prints output", "Imports module"},
            1 // Does nothing
        ));
        questions.add(new QuizQuestion(
            "Which module is used for mathematical operations?",
            new String[]{"math", "calc", "numpy", "statistics"},
            0 // math
        ));
        questions.add(new QuizQuestion(
            "What is the purpose of 'try-except' block?",
            new String[]{"To define functions", "To handle exceptions",
                "To create loops", "To import modules"},
            1 // To handle exceptions
        ));
        questions.add(new QuizQuestion(
            "Which operator is used for membership test?",
            new String[]{"in", "is", "==", "="},
            0 // in
        ));
    }

    private void loadJavaQuestions() {
        questions.add(new QuizQuestion(
            "What is the default value of a boolean variable in Java?",
            new String[]{"true", "false", "null", "0"},
            1 // false
        ));
        questions.add(new QuizQuestion(
            "Which keyword is used to create an object in Java?",
            new String[]{"create", "new", "object", "instance"},
            1 // new
        ));
        questions.add(new QuizQuestion(
            "What is the size of int in Java?",
            new String[]{"16-bit", "32-bit", "64-bit", "Depends on platform"},
            1 // 32-bit
        ));
        questions.add(new QuizQuestion(
            "Which of these is NOT a valid access modifier in Java?",
            new String[]{"public", "private", "protected", "internal"},
            3 // internal
        ));
        questions.add(new QuizQuestion(
            "What does JVM stand for?",
            new String[]{"Java Virtual Machine", "Java Variable Method",
                "Java Visual Module", "Java Verified Machine"},
            0 // Java Virtual Machine
        ));
        questions.add(new QuizQuestion(
            "Which method is the entry point of a Java program?",
            new String[]{"main()", "start()", "run()", "init()"},
            0 // main()
        ));
        questions.add(new QuizQuestion(
            "What is inheritance in Java?",
            new String[]{"Creating multiple objects", "Reusing code from existing class",
                "Hiding implementation details", "Converting one type to another"},
            1 // Reusing code from existing class
        ));
        questions.add(new QuizQuestion(
            "Which keyword is used to prevent method overriding?",
            new String[]{"static", "final", "private", "abstract"},
            1 // final
        ));
        questions.add(new QuizQuestion(
            "What is an interface in Java?",
            new String[]{"A class with only static methods", "A blueprint of a class",
                "A collection of abstract methods", "A type of array"},
            2 // A collection of abstract methods
        ));
        questions.add(new QuizQuestion(
            "Which of these is a wrapper class in Java?",
            new String[]{"String", "Integer", "Array", "Object"},
            1 // Integer
        ));
        questions.add(new QuizQuestion(
            "What is polymorphism in Java?",
            new String[]{"Many forms", "Single form", "Data hiding", "Code optimization"},
            0 // Many forms
        ));
        questions.add(new QuizQuestion(
            "Which package contains the Scanner class?",
            new String[]{"java.util", "java.io", "java.lang", "java.net"},
            0 // java.util
        ));
        questions.add(new QuizQuestion(
            "What is the purpose of 'super' keyword?",
            new String[]{"To call parent class constructor", "To create objects",
                "To define static methods", "To handle exceptions"},
            0 // To call parent class constructor
        ));
        questions.add(new QuizQuestion(
            "Which data structure uses FIFO principle?",
            new String[]{"Stack", "Queue", "Array", "Linked List"},
            1 // Queue
        ));
        questions.add(new QuizQuestion(
            "What does 'finally' block do in exception handling?",
            new String[]{"Catches exceptions", "Throws exceptions",
                "Always executes", "Skips execution"},
            2 // Always executes
        ));
        questions.add(new QuizQuestion(
            "Which keyword is used to define a constant?",
            new String[]{"const", "final", "static", "constant"},
            1 // final
        ));
        questions.add(new QuizQuestion(
            "What is the purpose of 'this' keyword?",
            new String[]{"Refers to current object", "Refers to parent object",
                "Creates new object", "Deletes object"},
            0 // Refers to current object
        ));
        questions.add(new QuizQuestion(
            "Which collection class allows duplicate elements?",
            new String[]{"Set", "List", "Map", "Queue"},
            1 // List
        ));
        questions.add(new QuizQuestion(
            "What is method overloading?",
            new String[]{"Same method name with different parameters",
                "Same method name in parent and child class",
                "Changing method implementation", "Making method private"},
            0 // Same method name with different parameters
        ));
        questions.add(new QuizQuestion(
            "Which keyword is used to implement multiple inheritance?",
            new String[]{"extends", "implements", "interface", "abstract"},
            1 // implements
        ));
    }

    private void loadJavaScriptQuestions() {
        questions.add(new QuizQuestion(
            "Which keyword is used to declare a variable in ES6?",
            new String[]{"var", "let", "const", "All of the above"},
            3 // All of the above
        ));
        questions.add(new QuizQuestion(
            "What is JavaScript primarily used for?",
            new String[]{"Server-side programming", "Client-side scripting",
                "Database management", "System programming"},
            1 // Client-side scripting
        ));
        questions.add(new QuizQuestion(
            "Which operator is used for strict equality comparison?",
            new String[]{"==", "===", "=", "!="},
            1 // ===
        ));
        questions.add(new QuizQuestion(
            "What does DOM stand for?",
            new String[]{"Document Object Model", "Data Object Model",
                "Document Oriented Model", "Digital Object Management"},
            0 // Document Object Model
        ));
        questions.add(new QuizQuestion(
            "Which method converts JSON string to JavaScript object?",
            new String[]{"JSON.parse()", "JSON.stringify()",
                "JSON.convert()", "JSON.decode()"},
            0 // JSON.parse()
        ));
        questions.add(new QuizQuestion(
            "What is hoisting in JavaScript?",
            new String[]{"Moving declarations to top", "Creating objects",
                "Error handling", "Type conversion"},
            0 // Moving declarations to top
        ));
        questions.add(new QuizQuestion(
            "Which function is used to execute code after a delay?",
            new String[]{"setInterval()", "setTimeout()",
                "delay()", "wait()"},
            1 // setTimeout()
        ));
        questions.add(new QuizQuestion(
            "What does 'NaN' stand for?",
            new String[]{"Not a Number", "Null and Number",
                "New and Null", "Number and Null"},
            0 // Not a Number
        ));
        questions.add(new QuizQuestion(
            "Which method adds elements to the end of an array?",
            new String[]{"push()", "pop()", "shift()", "unshift()"},
            0 // push()
        ));
        questions.add(new QuizQuestion(
            "What is closure in JavaScript?",
            new String[]{"Function with access to outer scope", "Error handling",
                "Object creation", "Variable declaration"},
            0 // Function with access to outer scope
        ));
        questions.add(new QuizQuestion(
            "Which keyword creates asynchronous functions in ES2017?",
            new String[]{"async", "await", "promise", "callback"},
            0 // async
        ));
        questions.add(new QuizQuestion(
            "What does AJAX stand for?",
            new String[]{"Asynchronous JavaScript and XML", "Advanced JavaScript and XML",
                "Asynchronous JavaScript XHTML", "All JavaScript and XML"},
            0 // Asynchronous JavaScript and XML
        ));
        questions.add(new QuizQuestion(
            "Which object represents the browser window?",
            new String[]{"document", "window", "navigator", "screen"},
            1 // window
        ));
        questions.add(new QuizQuestion(
            "What is the purpose of 'use strict'?",
            new String[]{"Enables strict mode", "Disables features",
                "Optimizes code", "Compresses code"},
            0 // Enables strict mode
        ));
        questions.add(new QuizQuestion(
            "Which method creates a new array with results?",
            new String[]{"map()", "filter()", "reduce()", "forEach()"},
            0 // map()
        ));
        questions.add(new QuizQuestion(
            "What does event bubbling mean?",
            new String[]{"Events propagate from child to parent",
                "Events propagate from parent to child",
                "Events don't propagate", "Multiple events occur"},
            0 // Events propagate from child to parent
        ));
        questions.add(new QuizQuestion(
            "Which operator returns data type?",
            new String[]{"typeof", "instanceof", "in", "new"},
            0 // typeof
        ));
        questions.add(new QuizQuestion(
            "What is a promise in JavaScript?",
            new String[]{"Object representing future completion", "Error handler",
                "Function wrapper", "Variable type"},
            0 // Object representing future completion
        ));
        questions.add(new QuizQuestion(
            "Which method removes last array element?",
            new String[]{"pop()", "shift()", "slice()", "splice()"},
            0 // pop()
        ));
        questions.add(new QuizQuestion(
            "What does 'this' refer to in arrow functions?",
            new String[]{"Global object", "Parent scope", "Undefined", "Window"},
            1 // Parent scope
        ));
    }

    private void loadCQuestions() {
        questions.add(new QuizQuestion(
            "Who created the C programming language?",
            new String[]{"Bjarne Stroustrup", "Dennis Ritchie",
                "James Gosling", "Guido van Rossum"},
            1 // Dennis Ritchie
        ));
        questions.add(new QuizQuestion(
            "What is the size of int in C?",
            new String[]{"2 bytes", "4 bytes", "8 bytes", "Depends on compiler"},
            3 // Depends on compiler
        ));
        questions.add(new QuizQuestion(
            "Which header file is needed for printf()?",
            new String[]{"stdio.h", "stdlib.h", "math.h", "string.h"},
            0 // stdio.h
        ));
        questions.add(new QuizQuestion(
            "What does pointer store?",
            new String[]{"Value", "Address", "Type", "Size"},
            1 // Address
        ));
        questions.add(new QuizQuestion(
            "Which operator is used for address of variable?",
            new String[]{"*", "&", "#", "@"},
            1 // &
        ));
        questions.add(new QuizQuestion(
            "What is NULL pointer?",
            new String[]{"Pointer pointing to zero", "Pointer not initialized",
                "Pointer deleted", "Pointer to NULL"},
            0 // Pointer pointing to zero
        ));
        questions.add(new QuizQuestion(
            "Which is NOT a valid storage class?",
            new String[]{"auto", "register", "global", "static"},
            2 // global
        ));
        questions.add(new QuizQuestion(
            "What is recursion?",
            new String[]{"Function calling itself", "Multiple functions",
                "Looping structure", "Conditional statement"},
            0 // Function calling itself
        ));
        questions.add(new QuizQuestion(
            "Which is used for dynamic memory allocation?",
            new String[]{"malloc()", "calloc()", "realloc()", "All of the above"},
            3 // All of the above
        ));
        questions.add(new QuizQuestion(
            "What does structure contain?",
            new String[]{"Functions only", "Variables only",
                "Both functions and variables", "Collection of different data types"},
            3 // Collection of different data types
        ));
        questions.add(new QuizQuestion(
            "Which is the correct way to declare a pointer?",
            new String[]{"int ptr;", "int *ptr;", "*int ptr;", "ptr int;"},
            1 // int *ptr;
        ));
        questions.add(new QuizQuestion(
            "What is the purpose of typedef?",
            new String[]{"Create new data type", "Type checking",
                "Memory allocation", "Function declaration"},
            0 // Create new data type
        ));
        questions.add(new QuizQuestion(
            "Which mode opens file for reading?",
            new String[]{"w", "r", "a", "x"},
            1 // r
        ));
        questions.add(new QuizQuestion(
            "What is the output of: printf(\"%d\", sizeof(char));",
            new String[]{"1", "2", "4", "8"},
            0 // 1
        ));
        questions.add(new QuizQuestion(
            "Which is NOT a valid variable name?",
            new String[]{"_var", "var_name", "2var", "Var"},
            2 // 2var
        ));
        questions.add(new QuizQuestion(
            "What does calloc() initialize memory to?",
            new String[]{"Garbage value", "Zero", "One", "NULL"},
            1 // Zero
        ));
        questions.add(new QuizQuestion(
            "Which operator has highest precedence?",
            new String[]{"+", "*", "()", "="},
            2 // ()
        ));
        questions.add(new QuizQuestion(
            "What is union?",
            new String[]{"Collection of different data types sharing same memory",
                "Collection of same data types", "Pointer collection", "Function collection"},
            0 // Collection of different data types sharing same memory
        ));
        questions.add(new QuizQuestion(
            "Which is used to release allocated memory?",
            new String[]{"free()", "delete()", "release()", "clear()"},
            0 // free()
        ));
        questions.add(new QuizQuestion(
            "What is the default return type of function?",
            new String[]{"void", "int", "char", "float"},
            1 // int
        ));
    }

    private void loadCppQuestions() {
        questions.add(new QuizQuestion(
            "Who created C++?",
            new String[]{"Bjarne Stroustrup", "Dennis Ritchie",
                "James Gosling", "Guido van Rossum"},
            0 // Bjarne Stroustrup
        ));
        questions.add(new QuizQuestion(
            "What is C++ primarily?",
            new String[]{"Procedural language", "Object-oriented language",
                "Functional language", "Scripting language"},
            1 // Object-oriented language
        ));
        questions.add(new QuizQuestion(
            "Which operator is used for input in C++?",
            new String[]{"cin >>", "cout <<", "scanf", "printf"},
            0 // cin >>
        ));
        questions.add(new QuizQuestion(
            "What is encapsulation?",
            new String[]{"Binding data and functions", "Code reusability",
                "Multiple forms", "Data hiding"},
            0 // Binding data and functions
        ));
        questions.add(new QuizQuestion(
            "Which access specifier is default in class?",
            new String[]{"public", "private", "protected", "friend"},
            1 // private
        ));
        questions.add(new QuizQuestion(
            "What is function overloading?",
            new String[]{"Same function name, different parameters",
                "Same function in base and derived class",
                "Function with same parameters", "Virtual function"},
            0 // Same function name, different parameters
        ));
        questions.add(new QuizQuestion(
            "Which keyword is used for dynamic polymorphism?",
            new String[]{"virtual", "static", "const", "friend"},
            0 // virtual
        ));
        questions.add(new QuizQuestion(
            "What is a constructor?",
            new String[]{"Function called when object is created",
                "Function called when object is destroyed",
                "Static function", "Friend function"},
            0 // Function called when object is created
        ));
        questions.add(new QuizQuestion(
            "Which operator cannot be overloaded?",
            new String[]{"+", "-", "*", "::"},
            3 // ::
        ));
        questions.add(new QuizQuestion(
            "What is STL?",
            new String[]{"Standard Template Library", "Standard Type Library",
                "System Template Library", "Software Template Library"},
            0 // Standard Template Library
        ));
        questions.add(new QuizQuestion(
            "Which is a smart pointer in C++11?",
            new String[]{"auto_ptr", "unique_ptr", "raw_ptr", "basic_ptr"},
            1 // unique_ptr
        ));
        questions.add(new QuizQuestion(
            "What does 'using namespace std' do?",
            new String[]{"Uses standard namespace", "Creates namespace",
                "Deletes namespace", "Imports all libraries"},
            0 // Uses standard namespace
        ));
        questions.add(new QuizQuestion(
            "Which is used for exception handling?",
            new String[]{"try-catch", "throw", "Both", "None"},
            2 // Both
        ));
        questions.add(new QuizQuestion(
            "What is a pure virtual function?",
            new String[]{"Function with = 0", "Virtual function",
                "Static function", "Friend function"},
            0 // Function with = 0
        ));
        questions.add(new QuizQuestion(
            "Which container uses LIFO?",
            new String[]{"queue", "stack", "vector", "list"},
            1 // stack
        ));
        questions.add(new QuizQuestion(
            "What is the purpose of 'this' pointer?",
            new String[]{"Points to current object", "Points to base object",
                "Creates object", "Deletes object"},
            0 // Points to current object
        ));
        questions.add(new QuizQuestion(
            "Which keyword allows function to access private members?",
            new String[]{"friend", "private", "public", "protected"},
            0 // friend
        ));
        questions.add(new QuizQuestion(
            "What is template in C++?",
            new String[]{"Generic programming feature", "Class blueprint",
                "Function prototype", "Header file"},
            0 // Generic programming feature
        ));
        questions.add(new QuizQuestion(
            "Which is used for file handling?",
            new String[]{"fstream", "iostream", "sstream", "dstream"},
            0 // fstream
        ));
        questions.add(new QuizQuestion(
            "What does RTTI stand for?",
            new String[]{"Run-Time Type Information", "Real-Time Type Information",
                "Run-Time Template Information", "Real-Time Template Information"},
            0 // Run-Time Type Information
        ));
    }

    private void loadHtmlQuestions() {
        questions.add(new QuizQuestion(
            "What does HTML stand for?",
            new String[]{"Hyper Text Markup Language", "High Tech Modern Language",
                "Hyper Transfer Markup Language", "Home Tool Markup Language"},
            0 // Hyper Text Markup Language
        ));
        questions.add(new QuizQuestion(
            "Which tag creates the largest heading?",
            new String[]{"<h6>", "<h1>", "<head>", "<header>"},
            1 // <h1>
        ));
        questions.add(new QuizQuestion(
            "Which attribute specifies image source?",
            new String[]{"src", "href", "link", "source"},
            0 // src
        ));
        questions.add(new QuizQuestion(
            "Which tag creates a hyperlink?",
            new String[]{"<link>", "<a>", "<href>", "<url>"},
            1 // <a>
        ));
        questions.add(new QuizQuestion(
            "What is the purpose of DOCTYPE?",
            new String[]{"Defines document type", "Links CSS",
                "Adds JavaScript", "Creates meta data"},
            0 // Defines document type
        ));
        questions.add(new QuizQuestion(
            "Which tag creates an ordered list?",
            new String[]{"<ul>", "<ol>", "<li>", "<list>"},
            1 // <ol>
        ));
        questions.add(new QuizQuestion(
            "Which attribute makes input field required?",
            new String[]{"required", "mandatory", "must", "validate"},
            0 // required
        ));
        questions.add(new QuizQuestion(
            "What does <br> tag do?",
            new String[]{"Creates break line", "Creates bold text",
                "Creates border", "Creates button"},
            0 // Creates break line
        ));
        questions.add(new QuizQuestion(
            "Which tag defines table row?",
            new String[]{"<tr>", "<td>", "<th>", "<table>"},
            0 // <tr>
        ));
        questions.add(new QuizQuestion(
            "What is semantic HTML?",
            new String[]{"HTML with meaningful tags", "HTML with colors",
                "HTML with JavaScript", "HTML with forms"},
            0 // HTML with meaningful tags
        ));
        questions.add(new QuizQuestion(
            "Which tag embeds JavaScript?",
            new String[]{"<script>", "<js>", "<javascript>", "<code>"},
            0 // <script>
        ));
        questions.add(new QuizQuestion(
            "What does <meta> tag provide?",
            new String[]{"Metadata about document", "Navigation links",
                "Form data", "Image information"},
            0 // Metadata about document
        ));
        questions.add(new QuizQuestion(
            "Which input type creates checkbox?",
            new String[]{"checkbox", "check", "radio", "button"},
            0 // checkbox
        ));
        questions.add(new QuizQuestion(
            "What is the purpose of alt attribute in images?",
            new String[]{"Alternative text", "Alignment",
                "Animation", "Access key"},
            0 // Alternative text
        ));
        questions.add(new QuizQuestion(
            "Which tag defines important text?",
            new String[]{"<strong>", "<b>", "<i>", "<em>"},
            0 // <strong>
        ));
        questions.add(new QuizQuestion(
            "What does <form> tag do?",
            new String[]{"Creates form for user input", "Formats text",
                "Creates table", "Links to other page"},
            0 // Creates form for user input
        ));
        questions.add(new QuizQuestion(
            "Which attribute specifies character encoding?",
            new String[]{"charset", "encoding", "char", "set"},
            0 // charset
        ));
        questions.add(new QuizQuestion(
            "What is the purpose of <footer> tag?",
            new String[]{"Defines footer section", "Creates form",
                "Adds footnotes", "Creates font"},
            0 // Defines footer section
        ));
        questions.add(new QuizQuestion(
            "Which tag creates drop-down list?",
            new String[]{"<select>", "<dropdown>", "<list>", "<option>"},
            0 // <select>
        ));
        questions.add(new QuizQuestion(
            "What does iframe do?",
            new String[]{"Embeds another document", "Creates form",
                "Adds image", "Creates link"},
            0 // Embeds another document
        ));
    }

    private void loadCssQuestions() {
        questions.add(new QuizQuestion(
            "What does CSS stand for?",
            new String[]{"Cascading Style Sheets", "Computer Style Sheets",
                "Creative Style System", "Colorful Style Sheets"},
            0 // Cascading Style Sheets
        ));
        questions.add(new QuizQuestion(
            "Which property changes text color?",
            new String[]{"color", "text-color", "font-color", "text-style"},
            0 // color
        ));
        questions.add(new QuizQuestion(
            "How do you select element with id 'header'?",
            new String[]{".header", "#header", "header", "*header"},
            1 // #header
        ));
        questions.add(new QuizQuestion(
            "Which property adds space inside element?",
            new String[]{"margin", "padding", "border", "spacing"},
            1 // padding
        ));
        questions.add(new QuizQuestion(
            "What is box model in CSS?",
            new String[]{"Content, padding, border, margin",
                "Width, height, color, font", "HTML, CSS, JS", "Div, span, p, h1"},
            0 // Content, padding, border, margin
        ));
        questions.add(new QuizQuestion(
            "Which value makes position fixed?",
            new String[]{"fixed", "absolute", "relative", "static"},
            0 // fixed
        ));
        questions.add(new QuizQuestion(
            "What does z-index control?",
            new String[]{"Stacking order", "Zoom level", "Z-axis rotation", "Size"},
            0 // Stacking order
        ));
        questions.add(new QuizQuestion(
            "Which property makes text bold?",
            new String[]{"font-weight", "font-style", "text-decoration", "font-size"},
            0 // font-weight
        ));
        questions.add(new QuizQuestion(
            "What is Flexbox?",
            new String[]{"Layout model", "Color scheme",
                "Font family", "Animation tool"},
            0 // Layout model
        ));
        questions.add(new QuizQuestion(
            "Which property creates rounded corners?",
            new String[]{"border-radius", "corner-radius",
                "border-style", "border-curve"},
            0 // border-radius
        ));
        questions.add(new QuizQuestion(
            "What does 'em' unit represent?",
            new String[]{"Relative to font-size", "Absolute unit",
                "Screen width", "Parent element"},
            0 // Relative to font-size
        ));
        questions.add(new QuizQuestion(
            "Which selector selects all <p> elements?",
            new String[]{".p", "#p", "p", "*p"},
            2 // p
        ));
        questions.add(new QuizQuestion(
            "What is media query used for?",
            new String[]{"Responsive design", "Print styles",
                "Both", "Neither"},
            2 // Both
        ));
        questions.add(new QuizQuestion(
            "Which property adds shadow to text?",
            new String[]{"text-shadow", "box-shadow",
                "shadow-effect", "font-shadow"},
            0 // text-shadow
        ));
        questions.add(new QuizQuestion(
            "What does 'float' property do?",
            new String[]{"Positions element left or right", "Makes element transparent",
                "Changes font", "Adds border"},
            0 // Positions element left or right
        ));
        questions.add(new QuizQuestion(
            "Which property controls space between lines?",
            new String[]{"line-height", "letter-spacing",
                "word-spacing", "text-spacing"},
            0 // line-height
        ));
        questions.add(new QuizQuestion(
            "What is CSS Grid?",
            new String[]{"Two-dimensional layout system", "One-dimensional layout",
                "Color system", "Animation framework"},
            0 // Two-dimensional layout system
        ));
        questions.add(new QuizQuestion(
            "Which property changes cursor type?",
            new String[]{"cursor", "pointer", "mouse", "hand"},
            0 // cursor
        ));
        questions.add(new QuizQuestion(
            "What does 'opacity' control?",
            new String[]{"Transparency", "Color", "Size", "Position"},
            0 // Transparency
        ));
        questions.add(new QuizQuestion(
            "Which property creates animation?",
            new String[]{"animation", "transition",
                "transform", "All of the above"},
            3 // All of the above
        ));
    }

    private void loadGeneralQuestions() {
        questions.add(new QuizQuestion(
            "What does OOP stand for?",
            new String[]{"Object-Oriented Programming", "Object-Oriented Process",
                "Object-Oriented Protocol", "Object-Oriented Pattern"},
            0 // Object-Oriented Programming
        ));
        questions.add(new QuizQuestion(
            "Which data structure uses LIFO principle?",
            new String[]{"Queue", "Stack", "Array", "Linked List"},
            1 // Stack
        ));
        questions.add(new QuizQuestion(
            "What does API stand for?",
            new String[]{"Application Programming Interface", "Application Process Integration",
                "Advanced Programming Interface", "Automated Programming Interface"},
            0 // Application Programming Interface
        ));
        questions.add(new QuizQuestion(
            "What is an algorithm?",
            new String[]{"Step-by-step procedure", "Programming language",
                "Data structure", "Computer hardware"},
            0 // Step-by-step procedure
        ));
        questions.add(new QuizQuestion(
            "Which is NOT a programming paradigm?",
            new String[]{"Procedural", "Object-Oriented", "Functional", "Binary"},
            3 // Binary
        ));
        questions.add(new QuizQuestion(
            "What is debugging?",
            new String[]{"Finding and fixing errors", "Writing code",
                "Compiling code", "Testing code"},
            0 // Finding and fixing errors
        ));
        questions.add(new QuizQuestion(
            "What does IDE stand for?",
            new String[]{"Integrated Development Environment", "Interface Design Environment",
                "Internet Development Environment", "Integrated Design Environment"},
            0 // Integrated Development Environment
        ));
        questions.add(new QuizQuestion(
            "Which is a compiled language?",
            new String[]{"Python", "JavaScript", "C++", "PHP"},
            2 // C++
        ));
        questions.add(new QuizQuestion(
            "What is version control?",
            new String[]{"Tracking changes in code", "Compiling code",
                "Debugging code", "Testing code"},
            0 // Tracking changes in code
        ));
        questions.add(new QuizQuestion(
            "Which is a primitive data type?",
            new String[]{"Array", "Object", "Integer", "List"},
            2 // Integer
        ));
        questions.add(new QuizQuestion(
            "What is recursion?",
            new String[]{"Function calling itself", "Loop structure",
                "Conditional statement", "Variable declaration"},
            0 // Function calling itself
        ));
        questions.add(new QuizQuestion(
            "What does SQL stand for?",
            new String[]{"Structured Query Language", "Simple Query Language",
                "Standard Query Language", "System Query Language"},
            0 // Structured Query Language
        ));
        questions.add(new QuizQuestion(
            "Which is NOT a loop structure?",
            new String[]{"for", "while", "do-while", "if-else"},
            3 // if-else
        ));
        questions.add(new QuizQuestion(
            "What is a variable?",
            new String[]{"Container for storing data", "Function",
                "Data type", "Operator"},
            0 // Container for storing data
        ));
        questions.add(new QuizQuestion(
            "Which is a high-level language?",
            new String[]{"Machine language", "Assembly language",
                "Python", "Binary code"},
            2 // Python
        ));
        questions.add(new QuizQuestion(
            "What is syntax in programming?",
            new String[]{"Rules of writing code", "Meaning of code",
                "Execution of code", "Testing of code"},
            0 // Rules of writing code
        ));
        questions.add(new QuizQuestion(
            "Which is a conditional statement?",
            new String[]{"if-else", "for", "while", "function"},
            0 // if-else
        ));
        questions.add(new QuizQuestion(
            "What is a function?",
            new String[]{"Reusable block of code", "Variable",
                "Data type", "Operator"},
            0 // Reusable block of code
        ));
        questions.add(new QuizQuestion(
            "Which is NOT a valid variable name?",
            new String[]{"myVar", "_var", "123var", "varName"},
            2 // 123var
        ));
        questions.add(new QuizQuestion(
            "What is the purpose of comments?",
            new String[]{"Explain code", "Execute code",
                "Compile code", "Test code"},
            0 // Explain code
        ));
    }

    private void loadSqlQuestions() {
        questions.add(new QuizQuestion("What does SQL stand for?",
                new String[]{"Structured Query Language", "Simple Query Language", "Standard Question List", "System Query Logic"}, 0));
        questions.add(new QuizQuestion("Which statement reads data from a table?",
                new String[]{"GET", "SELECT", "READ", "FETCH ALL"}, 1));
        questions.add(new QuizQuestion("Which clause filters rows?",
                new String[]{"WHERE", "ORDER BY", "GROUP BY", "VALUES"}, 0));
        questions.add(new QuizQuestion("Which command adds a new row?",
                new String[]{"UPDATE", "INSERT", "ALTER", "CREATE"}, 1));
        questions.add(new QuizQuestion("What does a primary key do?",
                new String[]{"Sorts every query", "Uniquely identifies a row", "Encrypts a table", "Counts columns"}, 1));
        questions.add(new QuizQuestion("Which clause sorts query results?",
                new String[]{"WHERE", "HAVING", "ORDER BY", "JOIN"}, 2));
        questions.add(new QuizQuestion("Which command changes existing row values?",
                new String[]{"UPDATE", "INSERT", "DROP", "SELECT"}, 0));
        questions.add(new QuizQuestion("Which join keeps only matching rows from both tables?",
                new String[]{"INNER JOIN", "CROSS JOIN", "LEFT JOIN", "FULL JOIN"}, 0));
        questions.add(new QuizQuestion("Which data type is commonly used for text in SQLite?",
                new String[]{"TEXT", "STRING", "CHARACTERSET", "WORDS"}, 0));
        questions.add(new QuizQuestion("What does DELETE without WHERE do?",
                new String[]{"Deletes the table", "Deletes all rows", "Deletes one row", "It is invalid"}, 1));
    }

    private void restoreQuizState(Bundle state) {
        if (state == null) return;
        currentQuestionIndex = Math.max(0, Math.min(state.getInt("question_index", 0), questions.size() - 1));
        score = state.getInt("score", 0);
        timeLeftInMillis = state.getLong("time_left", timeLeftInMillis);
        ArrayList<Integer> answerKeys = state.getIntegerArrayList("answer_keys");
        ArrayList<Integer> answerValues = state.getIntegerArrayList("answer_values");
        if (answerKeys != null && answerValues != null) {
            for (int i = 0; i < Math.min(answerKeys.size(), answerValues.size()); i++) {
                answers.put(answerKeys.get(i), answerValues.get(i));
            }
        }
        recalculateScore();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("question_index", currentQuestionIndex);
        int selectedId = optionsRadioGroup.getCheckedRadioButtonId();
        if (selectedId >= 0 && currentQuestionIndex < questions.size()) {
            answers.put(currentQuestionIndex, selectedId);
            recalculateScore();
        }
        outState.putInt("score", score);
        outState.putLong("time_left", timeLeftInMillis);
        outState.putIntegerArrayList("answer_keys", new ArrayList<>(answers.keySet()));
        outState.putIntegerArrayList("answer_values", new ArrayList<>(answers.values()));
    }

    private void displayCurrentQuestion() {
        if (currentQuestionIndex >= questions.size()) {
            showResults();
            return;
        }

        QuizQuestion currentQuestion = questions.get(currentQuestionIndex);

        // Display question number
        tvQuestionCounter.setText(String.format("Q%d/%d",
            currentQuestionIndex + 1, questions.size()));

        // Update progress bar
        int progress = (int) (((float) (currentQuestionIndex + 1) / questions.size()) * 100);
        progressBar.setProgress(progress);

        // Display question
        questionTextView.setText(currentQuestion.q);

        // Clear previous options
        optionsRadioGroup.removeAllViews();
        optionsRadioGroup.clearCheck();

        // Add radio buttons for each option
        for (int i = 0; i < currentQuestion.options.length; i++) {
            RadioButton radioButton = new RadioButton(this);
            radioButton.setText(currentQuestion.options[i]);
            radioButton.setId(i);
            radioButton.setPadding(8, 16, 8, 16);
            radioButton.setTextSize(14);
            optionsRadioGroup.addView(radioButton);
        }
        Integer savedAnswer = answers.get(currentQuestionIndex);
        if (savedAnswer != null) {
            optionsRadioGroup.check(savedAnswer);
        }

        // Update button text
        if (currentQuestionIndex == questions.size() - 1) {
            btnNext.setText("Finish Quiz");
        } else {
            btnNext.setText("Next");
        }

        // Show/hide previous button
        if (currentQuestionIndex == 0) {
            btnPrevious.setVisibility(View.GONE);
        } else {
            btnPrevious.setVisibility(View.VISIBLE);
        }

        // Initially disable next button until an option is selected
        btnNext.setEnabled(savedAnswer != null);

        // Enable next button when an option is selected
        optionsRadioGroup.setOnCheckedChangeListener((group, checkedId) ->
            btnNext.setEnabled(true)
        );

        // Update score display
        tvScore.setText("Score: " + score);
    }

    private void checkAnswerAndMoveNext() {
        int selectedId = optionsRadioGroup.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
            return;
        }

        Integer previousAnswer = answers.put(currentQuestionIndex, selectedId);
        recalculateScore();

        // Show feedback only when the answer was first submitted or changed.
        QuizQuestion currentQuestion = questions.get(currentQuestionIndex);
        if (previousAnswer == null || previousAnswer != selectedId) {
            if (selectedId == currentQuestion.correct) {
                Toast.makeText(this, "Correct! ✅", Toast.LENGTH_SHORT).show();
            } else {
                String correctAnswer = currentQuestion.options[currentQuestion.correct];
                Toast.makeText(this, "Incorrect. The correct answer was: " + correctAnswer,
                        Toast.LENGTH_LONG).show();
            }
        }

        // Move to next question
        currentQuestionIndex++;
        displayCurrentQuestion();
    }

    private void onNextClick() {
        checkAnswerAndMoveNext();
    }

    private void onPreviousClick() {
        if (currentQuestionIndex > 0) {
            int selectedId = optionsRadioGroup.getCheckedRadioButtonId();
            if (selectedId != -1) answers.put(currentQuestionIndex, selectedId);
            recalculateScore();
            currentQuestionIndex--;
            displayCurrentQuestion();
        }
    }

    private void startTimer() {
        timer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerText();
            }

            @Override
            public void onFinish() {
                timeLeftInMillis = 0;
                updateTimerText();
                Toast.makeText(QuizActivity.this, "Time's up!", Toast.LENGTH_SHORT).show();
                showResults();
            }
        }.start();
    }

    private void updateTimerText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        String timeLeftFormatted = String.format("%02d:%02d", minutes, seconds);
        tvTimer.setText(timeLeftFormatted);
    }

    private void showResults() {
        int selectedId = optionsRadioGroup.getCheckedRadioButtonId();
        if (selectedId >= 0 && currentQuestionIndex < questions.size()) {
            answers.put(currentQuestionIndex, selectedId);
            recalculateScore();
        }
        if (timer != null) {
            timer.cancel();
        }

        Intent intent = new Intent(this, QuizResultActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("total", questions.size());
        intent.putExtra("language", selectedLanguage);
        startActivity(intent);
        finish();
    }

    private void recalculateScore() {
        score = 0;
        for (Map.Entry<Integer, Integer> answer : answers.entrySet()) {
            int index = answer.getKey();
            if (index >= 0 && index < questions.size() && answer.getValue() == questions.get(index).correct) {
                score++;
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }
}

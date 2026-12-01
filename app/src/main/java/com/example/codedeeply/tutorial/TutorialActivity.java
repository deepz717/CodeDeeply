package com.example.codedeeply.tutorial;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.codedeeply.R;
import com.example.codedeeply.compiler.CompilerActivity;
import com.example.codedeeply.util.AppPreferences;

public class TutorialActivity extends AppCompatActivity {

    private String language;
    private int currentSection = 0;
    private String[][] sections; // 2D array: [language][sections]
    private TextView tvTutorialContent, tvSectionTitle;
    private Button btnNext, btnPrev, btnTryExample;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutorial);

        language = getIntent().getStringExtra("language");
        if (language == null) {
            language = "Python";
        }

        initializeViews();
        setupLanguageTutorials();
        displayCurrentSection();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(language + " Tutorial");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void initializeViews() {
        tvTutorialContent = findViewById(R.id.tvTutorialContent);
        tvSectionTitle = findViewById(R.id.tvSectionTitle);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);
        btnTryExample = findViewById(R.id.btnTryExample);

        // Set up click listeners
        btnNext.setOnClickListener(v -> onNextClick());
        btnPrev.setOnClickListener(v -> onPreviousClick());
        btnTryExample.setOnClickListener(v -> onTryExampleClick());
    }

    private void setupLanguageTutorials() {
        sections = new String[][] {
            getPythonTutorial(),
            getJavaTutorial(),
            getJavaScriptTutorial(),
            getCTutorial(),
            getCppTutorial(),
            getHtmlTutorial(),
            getCssTutorial(),
            getSqlTutorial(),
            getGenericTutorial()
        };

        // Select tutorial based on language
        String[] selectedTutorial;
        switch (language.toLowerCase()) {
            case "python":
                selectedTutorial = sections[0];
                break;
            case "java":
                selectedTutorial = sections[1];
                break;
            case "javascript":
                selectedTutorial = sections[2];
                break;
            case "c":
                selectedTutorial = sections[3];
                break;
            case "c++":
                selectedTutorial = sections[4];
                break;
            case "html":
                selectedTutorial = sections[5];
                break;
            case "css":
                selectedTutorial = sections[6];
                break;
            case "sql":
                selectedTutorial = sections[7];
                break;
            default:
                selectedTutorial = sections[8];
                break;
        }

        // Convert to sections array
        sections = new String[][]{selectedTutorial};
    }

    private String[] getPythonTutorial() {
        return new String[] {
            "📘 Python Tutorial: Complete Guide\n\n" +
                "1. INTRODUCTION TO PYTHON\n" +
                "──────────────────────\n" +
                "• Created by Guido van Rossum in 1991\n" +
                "• High-level, interpreted programming language\n" +
                "• Known for its simplicity and readability\n" +
                "• Uses indentation for code blocks (no braces)\n" +
                "• Supports multiple paradigms: OOP, functional, procedural\n\n" +
                "Why Learn Python?\n" +
                "✅ Easy to learn and read\n" +
                "✅ Extensive standard library\n" +
                "✅ Cross-platform compatibility\n" +
                "✅ Large developer community\n" +
                "✅ Used in: Web Dev, Data Science, AI/ML, Automation",

            "2. VARIABLES AND DATA TYPES\n" +
                "───────────────────────────\n" +
                "Variables are containers for storing data:\n\n" +
                "# Integer (whole numbers)\n" +
                "age = 25\n" +
                "count = -10\n\n" +
                "# Float (decimal numbers)\n" +
                "price = 19.99\n" +
                "pi = 3.14159\n\n" +
                "# String (text)\n" +
                "name = \"Python\"\n" +
                "message = 'Hello World'\n\n" +
                "# Boolean (True/False)\n" +
                "is_valid = True\n" +
                "is_done = False\n\n" +
                "# List (ordered, mutable collection)\n" +
                "numbers = [1, 2, 3, 4, 5]\n" +
                "fruits = [\"apple\", \"banana\", \"cherry\"]\n\n" +
                "# Tuple (ordered, immutable collection)\n" +
                "coordinates = (10, 20)\n" +
                "colors = (\"red\", \"green\", \"blue\")\n\n" +
                "# Dictionary (key-value pairs)\n" +
                "person = {\"name\": \"John\", \"age\": 30, \"city\": \"NY\"}",

            "3. OPERATORS\n" +
                "────────────\n" +
                "# Arithmetic Operators\n" +
                "x = 10 + 5    # Addition: 15\n" +
                "y = 10 - 5    # Subtraction: 5\n" +
                "z = 10 * 5    # Multiplication: 50\n" +
                "a = 10 / 3    # Division: 3.333\n" +
                "b = 10 // 3   # Floor Division: 3\n" +
                "c = 10 % 3    # Modulus: 1\n" +
                "d = 10 ** 2   # Exponentiation: 100\n\n" +
                "# Comparison Operators\n" +
                "10 == 10      # Equal to: True\n" +
                "10 != 5       # Not equal: True\n" +
                "10 > 5        # Greater than: True\n" +
                "10 < 20       # Less than: True\n" +
                "10 >= 10      # Greater than or equal: True\n" +
                "10 <= 20      # Less than or equal: True\n\n" +
                "# Logical Operators\n" +
                "True and False   # AND: False\n" +
                "True or False    # OR: True\n" +
                "not True         # NOT: False\n\n" +
                "# Assignment Operators\n" +
                "x = 10        # Simple assignment\n" +
                "x += 5        # Add and assign: x = x + 5\n" +
                "x -= 3        # Subtract and assign\n" +
                "x *= 2        # Multiply and assign",

            "4. CONTROL FLOW\n" +
                "───────────────\n" +
                "# If-Else Statements\n" +
                "age = 18\n" +
                "if age >= 18:\n" +
                "    print(\"You are an adult\")\n" +
                "elif age >= 13:\n" +
                "    print(\"You are a teenager\")\n" +
                "else:\n" +
                "    print(\"You are a child\")\n\n" +
                "# For Loop (iterate over sequences)\n" +
                "for i in range(5):           # 0 to 4\n" +
                "    print(f\"Number: {i}\")\n\n" +
                "fruits = [\"apple\", \"banana\", \"cherry\"]\n" +
                "for fruit in fruits:\n" +
                "    print(fruit)\n\n" +
                "# While Loop\n" +
                "count = 0\n" +
                "while count < 5:\n" +
                "    print(count)\n" +
                "    count += 1\n\n" +
                "# Break and Continue\n" +
                "for i in range(10):\n" +
                "    if i == 5:\n" +
                "        break        # Exit loop\n" +
                "    if i % 2 == 0:\n" +
                "        continue     # Skip even numbers\n" +
                "    print(i)",

            "5. FUNCTIONS\n" +
                "────────────\n" +
                "# Basic Function\n" +
                "def greet(name):\n" +
                "    return f\"Hello, {name}!\"\n\n" +
                "result = greet(\"Alice\")\n" +
                "print(result)  # Output: Hello, Alice!\n\n" +
                "# Function with Default Parameters\n" +
                "def power(base, exponent=2):\n" +
                "    return base ** exponent\n\n" +
                "print(power(3))      # 9 (uses default exponent=2)\n" +
                "print(power(3, 3))   # 27\n\n" +
                "# Variable Arguments\n" +
                "def sum_numbers(*args):\n" +
                "    total = 0\n" +
                "    for num in args:\n" +
                "        total += num\n" +
                "    return total\n\n" +
                "print(sum_numbers(1, 2, 3))  # 6\n" +
                "print(sum_numbers(1, 2, 3, 4, 5))  # 15\n\n" +
                "# Lambda Functions (anonymous)\n" +
                "square = lambda x: x * x\n" +
                "print(square(5))  # 25\n\n" +
                "# Function returning multiple values\n" +
                "def min_max(numbers):\n" +
                "    return min(numbers), max(numbers)\n\n" +
                "min_val, max_val = min_max([1, 5, 3, 9, 2])",

            "6. OBJECT-ORIENTED PROGRAMMING (OOP)\n" +
                "──────────────────────────────────\n" +
                "# Class Definition\n" +
                "class Person:\n" +
                "    # Constructor (__init__ method)\n" +
                "    def __init__(self, name, age):\n" +
                "        self.name = name    # Instance variable\n" +
                "        self.age = age\n" +
                "    \n" +
                "    # Method\n" +
                "    def introduce(self):\n" +
                "        return f\"Hi, I'm {self.name} and I'm {self.age} years old.\"\n\n" +
                "# Creating Objects\n" +
                "person1 = Person(\"Alice\", 25)\n" +
                "person2 = Person(\"Bob\", 30)\n" +
                "print(person1.introduce())  # Hi, I'm Alice...\n" +
                "print(person2.introduce())  # Hi, I'm Bob...\n\n" +
                "# Inheritance\n" +
                "class Student(Person):\n" +
                "    def __init__(self, name, age, student_id):\n" +
                "        super().__init__(name, age)\n" +
                "        self.student_id = student_id\n" +
                "    \n" +
                "    def study(self):\n" +
                "        return f\"{self.name} is studying.\"\n\n" +
                "student = Student(\"Charlie\", 20, \"S12345\")\n" +
                "print(student.introduce())\n" +
                "print(student.study())",

            "7. FILE HANDLING\n" +
                "────────────────\n" +
                "# Writing to a file\n" +
                "with open(\"example.txt\", \"w\") as file:\n" +
                "    file.write(\"Hello, World!\\n\")\n" +
                "    file.write(\"This is Python file handling.\")\n\n" +
                "# Reading from a file\n" +
                "with open(\"example.txt\", \"r\") as file:\n" +
                "    content = file.read()\n" +
                "    print(content)\n\n" +
                "# Reading line by line\n" +
                "with open(\"example.txt\", \"r\") as file:\n" +
                "    for line in file:\n" +
                "        print(line.strip())  # strip() removes newline\n\n" +
                "# Appending to a file\n" +
                "with open(\"example.txt\", \"a\") as file:\n" +
                "    file.write(\"\\nAppended text.\")",

            "8. EXCEPTION HANDLING\n" +
                "─────────────────────\n" +
                "# Try-Except Block\n" +
                "try:\n" +
                "    num = int(input(\"Enter a number: \"))\n" +
                "    result = 10 / num\n" +
                "    print(f\"Result: {result}\")\n" +
                "except ValueError:\n" +
                "    print(\"Invalid input! Please enter a number.\")\n" +
                "except ZeroDivisionError:\n" +
                "    print(\"Cannot divide by zero!\")\n" +
                "except Exception as e:\n" +
                "    print(f\"An error occurred: {e}\")\n" +
                "else:\n" +
                "    print(\"Division successful!\")\n" +
                "finally:\n" +
                "    print(\"Execution completed.\")\n\n" +
                "# Raising Exceptions\n" +
                "def check_age(age):\n" +
                "    if age < 0:\n" +
                "        raise ValueError(\"Age cannot be negative!\")\n" +
                "    if age < 18:\n" +
                "        raise Exception(\"Must be 18 or older!\")\n" +
                "    return True\n\n" +
                "# Custom Exception\n" +
                "class NegativeNumberError(Exception):\n" +
                "    def __init__(self, message=\"Number cannot be negative\"):\n" +
                "        super().__init__(message)",

            "9. PRACTICE EXERCISES\n" +
                "─────────────────────\n" +
                "Exercise 1: Calculator Function\n" +
                "Create a function that takes two numbers and an operator (+, -, *, /)\n" +
                "and returns the result.\n\n" +
                "Exercise 2: Palindrome Checker\n" +
                "Write a function that checks if a string is a palindrome\n" +
                "(reads the same forwards and backwards).\n\n" +
                "Exercise 3: Student Management System\n" +
                "Create a class to manage student records with:\n" +
                "• Add student (name, age, grade)\n" +
                "• Remove student\n" +
                "• Calculate average grade\n" +
                "• Find top student\n\n" +
                "Exercise 4: File Processor\n" +
                "Write a program that reads a text file, counts word frequency,\n" +
                "and writes the results to a new file.\n\n" +
                "💡 Try these exercises in the compiler!"
        };
    }

    private String[] getJavaTutorial() {
        return new String[] {
            "📘 Java Tutorial: Complete Guide\n\n" +
                "1. INTRODUCTION TO JAVA\n" +
                "───────────────────────\n" +
                "• Created by James Gosling at Sun Microsystems (1995)\n" +
                "• Object-oriented, class-based programming language\n" +
                "• Platform-independent (Write Once, Run Anywhere)\n" +
                "• Compiled to bytecode, runs on JVM (Java Virtual Machine)\n" +
                "• Strongly typed and statically typed\n\n" +
                "Why Learn Java?\n" +
                "✅ Platform independence\n" +
                "✅ Strong memory management (automatic garbage collection)\n" +
                "✅ Multi-threading support\n" +
                "✅ Extensive libraries and frameworks\n" +
                "✅ Used in: Android Apps, Enterprise Software, Web Applications",

            "2. BASIC SYNTAX AND STRUCTURE\n" +
                "─────────────────────────────\n" +
                "// Every Java program starts with a class\n" +
                "public class Main {\n" +
                "    // Main method - entry point of the program\n" +
                "    public static void main(String[] args) {\n" +
                "        System.out.println(\"Hello, World!\");\n" +
                "    }\n" +
                "}\n\n" +
                "KEY COMPONENTS:\n" +
                "1. Class: Blueprint for objects\n" +
                "2. Method: Function inside a class\n" +
                "3. Statement: Instruction to execute\n" +
                "4. Package: Folder for organizing classes\n\n" +
                "Naming Conventions:\n" +
                "• Class: PascalCase (MyClass, StudentRecord)\n" +
                "• Method: camelCase (calculateTotal, getUserData)\n" +
                "• Variable: camelCase (studentName, totalCount)\n" +
                "• Constant: UPPER_CASE (MAX_VALUE, PI)",

            "3. VARIABLES AND DATA TYPES\n" +
                "───────────────────────────\n" +
                "// Primitive Data Types (store single values)\n" +
                "byte smallNum = 100;           // 8-bit integer (-128 to 127)\n" +
                "short mediumNum = 5000;        // 16-bit integer\n" +
                "int age = 25;                  // 32-bit integer (most common)\n" +
                "long bigNum = 15000000000L;    // 64-bit integer\n" +
                "float price = 19.99f;          // 32-bit floating point\n" +
                "double pi = 3.1415926535;      // 64-bit floating point\n" +
                "char grade = 'A';              // Single character\n" +
                "boolean isJavaFun = true;      // true or false\n\n" +
                "// Reference Data Types (store references to objects)\n" +
                "String name = \"John Doe\";      // String object\n" +
                "int[] numbers = {1, 2, 3, 4};  // Array\n" +
                "Date today = new Date();       // Date object\n\n" +
                "TYPE CONVERSION:\n" +
                "int num = 10;\n" +
                "double decimal = num;          // Widening (automatic)\n" +
                "int num2 = (int) decimal;      // Narrowing (manual cast)",

            "4. OPERATORS AND EXPRESSIONS\n" +
                "────────────────────────────\n" +
                "// Arithmetic Operators\n" +
                "int sum = 10 + 5;      // 15\n" +
                "int diff = 10 - 5;     // 5\n" +
                "int product = 10 * 5;  // 50\n" +
                "int quotient = 10 / 3; // 3 (integer division)\n" +
                "int remainder = 10 % 3; // 1\n\n" +
                "// Relational Operators (return boolean)\n" +
                "10 == 10   // true (equal to)\n" +
                "10 != 5    // true (not equal)\n" +
                "10 > 5     // true (greater than)\n" +
                "10 < 20    // true (less than)\n" +
                "10 >= 10   // true (greater than or equal)\n" +
                "10 <= 20   // true (less than or equal)\n\n" +
                "// Logical Operators\n" +
                "true && false   // AND: false\n" +
                "true || false   // OR: true\n" +
                "!true           // NOT: false\n\n" +
                "// Assignment Operators\n" +
                "int x = 10;\n" +
                "x += 5;    // x = x + 5 (15)\n" +
                "x -= 3;    // x = x - 3 (12)\n" +
                "x *= 2;    // x = x * 2 (24)\n" +
                "x /= 4;    // x = x / 4 (6)\n" +
                "x %= 4;    // x = x % 4 (2)",

            "5. CONTROL FLOW STATEMENTS\n" +
                "──────────────────────────\n" +
                "// If-Else Statement\n" +
                "int score = 85;\n" +
                "if (score >= 90) {\n" +
                "    System.out.println(\"Grade: A\");\n" +
                "} else if (score >= 80) {\n" +
                "    System.out.println(\"Grade: B\");\n" +
                "} else if (score >= 70) {\n" +
                "    System.out.println(\"Grade: C\");\n" +
                "} else {\n" +
                "    System.out.println(\"Grade: F\");\n" +
                "}\n\n" +
                "// Switch Statement\n" +
                "int day = 3;\n" +
                "switch (day) {\n" +
                "    case 1:\n" +
                "        System.out.println(\"Monday\");\n" +
                "        break;\n" +
                "    case 2:\n" +
                "        System.out.println(\"Tuesday\");\n" +
                "        break;\n" +
                "    // ... other cases\n" +
                "    default:\n" +
                "        System.out.println(\"Invalid day\");\n" +
                "}\n\n" +
                "// Ternary Operator\n" +
                "int age = 18;\n" +
                "String status = (age >= 18) ? \"Adult\" : \"Minor\";",

            "6. LOOPS\n" +
                "─────────\n" +
                "// For Loop\n" +
                "for (int i = 0; i < 5; i++) {\n" +
                "    System.out.println(\"Count: \" + i);\n" +
                "}\n\n" +
                "// Enhanced For Loop (for arrays/collections)\n" +
                "int[] numbers = {1, 2, 3, 4, 5};\n" +
                "for (int num : numbers) {\n" +
                "    System.out.println(num);\n" +
                "}\n\n" +
                "// While Loop\n" +
                "int count = 0;\n" +
                "while (count < 5) {\n" +
                "    System.out.println(count);\n" +
                "    count++;\n" +
                "}\n\n" +
                "// Do-While Loop (executes at least once)\n" +
                "int num = 1;\n" +
                "do {\n" +
                "    System.out.println(num);\n" +
                "    num++;\n" +
                "} while (num <= 5);\n\n" +
                "// Break and Continue\n" +
                "for (int i = 0; i < 10; i++) {\n" +
                "    if (i == 5) {\n" +
                "        break;    // Exit loop\n" +
                "    }\n" +
                "    if (i % 2 == 0) {\n" +
                "        continue; // Skip even numbers\n" +
                "    }\n" +
                "    System.out.println(i);\n" +
                "}",

            "7. ARRAYS\n" +
                "──────────\n" +
                "// Array Declaration and Initialization\n" +
                "int[] numbers;                // Declaration\n" +
                "numbers = new int[5];         // Creation (size 5)\n" +
                "numbers[0] = 10;              // Assign value\n" +
                "numbers[1] = 20;\n\n" +
                "// Shortcut initialization\n" +
                "int[] scores = {95, 87, 92, 88, 100};\n" +
                "String[] fruits = {\"Apple\", \"Banana\", \"Cherry\"};\n\n" +
                "// Multi-dimensional Arrays\n" +
                "int[][] matrix = {\n" +
                "    {1, 2, 3},\n" +
                "    {4, 5, 6},\n" +
                "    {7, 8, 9}\n" +
                "};\n\n" +
                "// Accessing array elements\n" +
                "System.out.println(scores[0]);       // First element: 95\n" +
                "System.out.println(scores.length);   // Array length: 5\n\n" +
                "// Array iteration\n" +
                "for (int i = 0; i < scores.length; i++) {\n" +
                "    System.out.println(scores[i]);\n" +
                "}\n\n" +
                "// Using enhanced for loop\n" +
                "for (int score : scores) {\n" +
                "    System.out.println(score);\n" +
                "}",

            "8. METHODS (FUNCTIONS)\n" +
                "──────────────────────\n" +
                "// Method Definition\n" +
                "public static int add(int a, int b) {\n" +
                "    return a + b;\n" +
                "}\n\n" +
                "// Method Overloading (same name, different parameters)\n" +
                "public static int add(int a, int b, int c) {\n" +
                "    return a + b + c;\n" +
                "}\n\n" +
                "public static double add(double a, double b) {\n" +
                "    return a + b;\n" +
                "}\n\n" +
                "// Variable Arguments (Varargs)\n" +
                "public static int sum(int... numbers) {\n" +
                "    int total = 0;\n" +
                "    for (int num : numbers) {\n" +
                "        total += num;\n" +
                "    }\n" +
                "    return total;\n" +
                "}\n\n" +
                "// Recursive Method\n" +
                "public static int factorial(int n) {\n" +
                "    if (n <= 1) {\n" +
                "        return 1;\n" +
                "    }\n" +
                "    return n * factorial(n - 1);\n" +
                "}\n\n" +
                "// Method calls\n" +
                "int result1 = add(5, 3);           // 8\n" +
                "int result2 = add(1, 2, 3);        // 6\n" +
                "double result3 = add(2.5, 3.7);    // 6.2\n" +
                "int result4 = sum(1, 2, 3, 4, 5);  // 15\n" +
                "int result5 = factorial(5);        // 120",

            "9. OBJECT-ORIENTED PROGRAMMING\n" +
                "──────────────────────────────\n" +
                "// Class Definition\n" +
                "public class Student {\n" +
                "    // Fields (Instance Variables)\n" +
                "    private String name;\n" +
                "    private int age;\n" +
                "    private double gpa;\n" +
                "    \n" +
                "    // Constructor\n" +
                "    public Student(String name, int age, double gpa) {\n" +
                "        this.name = name;\n" +
                "        this.age = age;\n" +
                "        this.gpa = gpa;\n" +
                "    }\n" +
                "    \n" +
                "    // Getter Methods\n" +
                "    public String getName() {\n" +
                "        return name;\n" +
                "    }\n" +
                "    \n" +
                "    // Setter Methods\n" +
                "    public void setName(String name) {\n" +
                "        this.name = name;\n" +
                "    }\n" +
                "    \n" +
                "    // Instance Method\n" +
                "    public void displayInfo() {\n" +
                "        System.out.println(\"Name: \" + name);\n" +
                "        System.out.println(\"Age: \" + age);\n" +
                "        System.out.println(\"GPA: \" + gpa);\n" +
                "    }\n" +
                "}\n\n" +
                "// Creating Objects\n" +
                "Student student1 = new Student(\"Alice\", 20, 3.8);\n" +
                "Student student2 = new Student(\"Bob\", 21, 3.5);\n" +
                "student1.displayInfo();",

            "10. INHERITANCE AND POLYMORPHISM\n" +
                "───────────────────────────────\n" +
                "// Parent Class\n" +
                "class Animal {\n" +
                "    protected String name;\n" +
                "    \n" +
                "    public Animal(String name) {\n" +
                "        this.name = name;\n" +
                "    }\n" +
                "    \n" +
                "    public void eat() {\n" +
                "        System.out.println(name + \" is eating.\");\n" +
                "    }\n" +
                "    \n" +
                "    public void sleep() {\n" +
                "        System.out.println(name + \" is sleeping.\");\n" +
                "    }\n" +
                "}\n\n" +
                "// Child Class (inherits from Animal)\n" +
                "class Dog extends Animal {\n" +
                "    private String breed;\n" +
                "    \n" +
                "    public Dog(String name, String breed) {\n" +
                "        super(name);  // Call parent constructor\n" +
                "        this.breed = breed;\n" +
                "    }\n" +
                "    \n" +
                "    // Method Overriding\n" +
                "    @Override\n" +
                "    public void eat() {\n" +
                "        System.out.println(name + \" the \" + breed + \" is eating dog food.\");\n" +
                "    }\n" +
                "    \n" +
                "    // New method specific to Dog\n" +
                "    public void bark() {\n" +
                "        System.out.println(\"Woof! Woof!\");\n" +
                "    }\n" +
                "}\n\n" +
                "// Using inheritance\n" +
                "Dog myDog = new Dog(\"Buddy\", \"Golden Retriever\");\n" +
                "myDog.eat();    // Calls overridden method\n" +
                "myDog.sleep();  // Calls parent method\n" +
                "myDog.bark();   // Calls dog-specific method",

            "11. PRACTICE EXERCISES\n" +
                "──────────────────────\n" +
                "Exercise 1: Bank Account System\n" +
                "Create a BankAccount class with:\n" +
                "• accountNumber, accountHolder, balance\n" +
                "• deposit(amount), withdraw(amount)\n" +
                "• displayBalance()\n\n" +
                "Exercise 2: Calculator with Methods\n" +
                "Create methods for:\n" +
                "• add, subtract, multiply, divide\n" +
                "• Use method overloading for different data types\n\n" +
                "Exercise 3: Student Grade Calculator\n" +
                "Create a program that:\n" +
                "• Takes multiple student grades\n" +
                "• Calculates average, highest, lowest grade\n" +
                "• Determines letter grades\n\n" +
                "Exercise 4: Library Management System\n" +
                "Create classes for:\n" +
                "• Book (title, author, ISBN, isCheckedOut)\n" +
                "• Library (collection of books)\n" +
                "• Methods: addBook, removeBook, findBook, checkOutBook\n\n" +
                "💡 Try these exercises in the compiler!"
        };
    }

    // Similar methods for other languages...
    private String[] getJavaScriptTutorial() {
        return new String[] {
            "📘 JavaScript Tutorial: Complete Guide\n\n" +
                "1. INTRODUCTION TO JAVASCRIPT\n" +
                "─────────────────────────────\n" +
                "• Created by Brendan Eich in 1995 (10 days!)\n" +
                "• High-level, interpreted scripting language\n" +
                "• Originally for web browsers, now runs everywhere (Node.js)\n" +
                "• Dynamic typing, prototype-based object orientation\n" +
                "• Multi-paradigm: functional, object-oriented, imperative\n\n" +
                "Why Learn JavaScript?\n" +
                "✅ Runs in all web browsers\n" +
                "✅ Full-stack development (Node.js)\n" +
                "✅ Huge ecosystem (npm packages)\n" +
                "✅ Interactive web applications\n" +
                "✅ Used in: Web Development, Mobile Apps (React Native), Servers",

            "2. VARIABLES AND DATA TYPES\n" +
                "───────────────────────────\n" +
                "// Variable Declaration (ES6+)\n" +
                "let name = \"John\";     // Block-scoped, can be reassigned\n" +
                "const PI = 3.14159;     // Block-scoped, cannot be reassigned\n" +
                "var oldWay = \"Avoid\";   // Function-scoped (older way)\n\n" +
                "// Data Types\n" +
                "let str = \"Hello\";      // String\n" +
                "let num = 42;           // Number (includes integers & floats)\n" +
                "let bool = true;        // Boolean\n" +
                "let nothing = null;     // Null\n" +
                "let notDefined;         // Undefined (default)\n" +
                "let sym = Symbol(\"id\"); // Symbol (ES6)\n\n" +
                "// Reference Types\n" +
                "let arr = [1, 2, 3];            // Array\n" +
                "let obj = {name: \"John\", age: 30}; // Object\n" +
                "let func = function() {};       // Function\n\n" +
                "// Type Checking\n" +
                "typeof \"hello\"    // \"string\"\n" +
                "typeof 42         // \"number\"\n" +
                "typeof true       // \"boolean\"\n" +
                "typeof undefined  // \"undefined\"\n" +
                "typeof null       // \"object\" (historical bug)\n" +
                "typeof []         // \"object\"\n" +
                "typeof {}         // \"object\"",

            "3. OPERATORS\n" +
                "────────────\n" +
                "// Arithmetic Operators\n" +
                "let sum = 10 + 5;      // 15\n" +
                "let diff = 10 - 5;     // 5\n" +
                "let product = 10 * 5;  // 50\n" +
                "let quotient = 10 / 3; // 3.333\n" +
                "let remainder = 10 % 3; // 1\n" +
                "let exponent = 10 ** 2; // 100 (ES7)\n\n" +
                "// Comparison Operators\n" +
                "10 == \"10\"     // true (loose equality, type coercion)\n" +
                "10 === \"10\"    // false (strict equality, no coercion)\n" +
                "10 != \"10\"     // false\n" +
                "10 !== \"10\"    // true\n" +
                "10 > 5         // true\n" +
                "10 < 20        // true\n\n" +
                "// Logical Operators\n" +
                "true && false   // AND: false\n" +
                "true || false   // OR: true\n" +
                "!true           // NOT: false\n\n" +
                "// Ternary Operator\n" +
                "let age = 18;\n" +
                "let status = age >= 18 ? \"Adult\" : \"Minor\";\n\n" +
                "// Nullish Coalescing (ES2020)\n" +
                "let value = null ?? \"default\"; // \"default\"\n" +
                "let value2 = 0 ?? \"default\";   // 0\n\n" +
                "// Optional Chaining (ES2020)\n" +
                "let user = {profile: {name: \"John\"}};\n" +
                "let userName = user?.profile?.name; // \"John\"\n" +
                "let userAge = user?.profile?.age;   // undefined (no error)",

            "4. CONTROL FLOW\n" +
                "───────────────\n" +
                "// If-Else Statement\n" +
                "let score = 85;\n" +
                "if (score >= 90) {\n" +
                "    console.log(\"Grade: A\");\n" +
                "} else if (score >= 80) {\n" +
                "    console.log(\"Grade: B\");\n" +
                "} else if (score >= 70) {\n" +
                "    console.log(\"Grade: C\");\n" +
                "} else {\n" +
                "    console.log(\"Grade: F\");\n" +
                "}\n\n" +
                "// Switch Statement\n" +
                "let day = 3;\n" +
                "switch (day) {\n" +
                "    case 1:\n" +
                "        console.log(\"Monday\");\n" +
                "        break;\n" +
                "    case 2:\n" +
                "        console.log(\"Tuesday\");\n" +
                "        break;\n" +
                "    default:\n" +
                "        console.log(\"Invalid day\");\n" +
                "}\n\n" +
                "// For Loop\n" +
                "for (let i = 0; i < 5; i++) {\n" +
                "    console.log(i);\n" +
                "}\n\n" +
                "// While Loop\n" +
                "let count = 0;\n" +
                "while (count < 5) {\n" +
                "    console.log(count);\n" +
                "    count++;\n" +
                "}\n\n" +
                "// Do-While Loop\n" +
                "let num = 1;\n" +
                "do {\n" +
                "    console.log(num);\n" +
                "    num++;\n" +
                "} while (num <= 5);",

            "5. FUNCTIONS\n" +
                "────────────\n" +
                "// Function Declaration\n" +
                "function greet(name) {\n" +
                "    return `Hello, ${name}!`;\n" +
                "}\n\n" +
                "// Function Expression\n" +
                "const add = function(a, b) {\n" +
                "    return a + b;\n" +
                "};\n\n" +
                "// Arrow Function (ES6)\n" +
                "const multiply = (a, b) => a * b;\n\n" +
                "// Arrow function with multiple lines\n" +
                "const calculate = (a, b) => {\n" +
                "    const sum = a + b;\n" +
                "    const product = a * b;\n" +
                "    return {sum, product};\n" +
                "};\n\n" +
                "// Default Parameters\n" +
                "function power(base, exponent = 2) {\n" +
                "    return base ** exponent;\n" +
                "}\n\n" +
                "// Rest Parameters\n" +
                "function sum(...numbers) {\n" +
                "    return numbers.reduce((total, num) => total + num, 0);\n" +
                "}\n\n" +
                "// Higher-Order Function\n" +
                "function createMultiplier(multiplier) {\n" +
                "    return function(num) {\n" +
                "        return num * multiplier;\n" +
                "    };\n" +
                "}\n\n" +
                "const double = createMultiplier(2);\n" +
                "console.log(double(5)); // 10",

            "6. ARRAYS\n" +
                "──────────\n" +
                "// Array Creation\n" +
                "let fruits = [\"Apple\", \"Banana\", \"Cherry\"];\n" +
                "let numbers = new Array(1, 2, 3, 4, 5);\n\n" +
                "// Array Methods\n" +
                "fruits.push(\"Orange\");        // Add to end\n" +
                "fruits.pop();                 // Remove from end\n" +
                "fruits.unshift(\"Mango\");      // Add to beginning\n" +
                "fruits.shift();               // Remove from beginning\n\n" +
                "// Iteration Methods\n" +
                "fruits.forEach(fruit => console.log(fruit));\n\n" +
                "// Map (creates new array)\n" +
                "let lengths = fruits.map(fruit => fruit.length);\n\n" +
                "// Filter (creates new array)\n" +
                "let longFruits = fruits.filter(fruit => fruit.length > 5);\n\n" +
                "// Reduce\n" +
                "let totalLength = fruits.reduce((sum, fruit) => sum + fruit.length, 0);\n\n" +
                "// Find\n" +
                "let apple = fruits.find(fruit => fruit === \"Apple\");\n\n" +
                "// Spread Operator (ES6)\n" +
                "let moreFruits = [...fruits, \"Grape\", \"Kiwi\"];\n\n" +
                "// Destructuring\n" +
                "let [first, second, ...rest] = fruits;",

            "7. OBJECTS\n" +
                "───────────\n" +
                "// Object Literal\n" +
                "let person = {\n" +
                "    name: \"John\",\n" +
                "    age: 30,\n" +
                "    city: \"New York\",\n" +
                "    // Method\n" +
                "    greet: function() {\n" +
                "        return `Hello, I'm ${this.name}`;\n" +
                "    },\n" +
                "    // Shorthand method (ES6)\n" +
                "    introduce() {\n" +
                "        return `I'm ${this.age} years old`;\n" +
                "    }\n" +
                "};\n\n" +
                "// Accessing Properties\n" +
                "console.log(person.name);        // Dot notation\n" +
                "console.log(person[\"age\"]);      // Bracket notation\n" +
                "console.log(person.greet());     // Method call\n\n" +
                "// Adding/Modifying Properties\n" +
                "person.job = \"Developer\";\n" +
                "person.age = 31;\n\n" +
                "// Object Destructuring\n" +
                "let {name, age, city} = person;\n\n" +
                "// Spread Operator with Objects\n" +
                "let updatedPerson = {...person, age: 32, country: \"USA\"};\n\n" +
                "// Object Methods\n" +
                "Object.keys(person);     // Array of keys\n" +
                "Object.values(person);   // Array of values\n" +
                "Object.entries(person);  // Array of [key, value] pairs",

            "8. OBJECT-ORIENTED JAVASCRIPT\n" +
                "────────────────────────────\n" +
                "// Constructor Function (ES5)\n" +
                "function Person(name, age) {\n" +
                "    this.name = name;\n" +
                "    this.age = age;\n" +
                "    \n" +
                "    this.introduce = function() {\n" +
                "        return `Hi, I'm ${this.name}`;\n" +
                "    };\n" +
                "}\n\n" +
                "// Prototype Method\n" +
                "Person.prototype.getAge = function() {\n" +
                "    return this.age;\n" +
                "};\n\n" +
                "// Creating Objects\n" +
                "let john = new Person(\"John\", 30);\n\n" +
                "// ES6 Classes\n" +
                "class Student {\n" +
                "    constructor(name, grade) {\n" +
                "        this.name = name;\n" +
                "        this.grade = grade;\n" +
                "    }\n" +
                "    \n" +
                "    // Instance Method\n" +
                "    getInfo() {\n" +
                "        return `${this.name}: Grade ${this.grade}`;\n" +
                "    }\n" +
                "    \n" +
                "    // Static Method\n" +
                "    static compareGrades(s1, s2) {\n" +
                "        return s1.grade - s2.grade;\n" +
                "    }\n" +
                "}\n\n" +
                "// Inheritance\n" +
                "class CollegeStudent extends Student {\n" +
                "    constructor(name, grade, major) {\n" +
                "        super(name, grade);\n" +
                "        this.major = major;\n" +
                "    }\n" +
                "    \n" +
                "    getInfo() {\n" +
                "        return `${super.getInfo()}, Major: ${this.major}`;\n" +
                "    }\n" +
                "}",

            "9. ASYNCHRONOUS JAVASCRIPT\n" +
                "─────────────────────────\n" +
                "// Callbacks (Traditional)\n" +
                "function fetchData(callback) {\n" +
                "    setTimeout(() => {\n" +
                "        callback(\"Data received\");\n" +
                "    }, 1000);\n" +
                "}\n\n" +
                "fetchData(data => console.log(data));\n\n" +
                "// Promises\n" +
                "function getData() {\n" +
                "    return new Promise((resolve, reject) => {\n" +
                "        setTimeout(() => {\n" +
                "            const success = true;\n" +
                "            success ? resolve(\"Success!\") : reject(\"Error!\");\n" +
                "        }, 1000);\n" +
                "    });\n" +
                "}\n\n" +
                "getData()\n" +
                "    .then(data => console.log(data))\n" +
                "    .catch(error => console.error(error));\n\n" +
                "// Async/Await (ES2017)\n" +
                "async function processData() {\n" +
                "    try {\n" +
                "        const data = await getData();\n" +
                "        console.log(\"Processed:\", data);\n" +
                "    } catch (error) {\n" +
                "        console.error(\"Error:\", error);\n" +
                "    }\n" +
                "}\n\n" +
                "// Fetch API (for HTTP requests)\n" +
                "async function fetchUser() {\n" +
                "    const response = await fetch(\"https://api.example.com/user\");\n" +
                "    const user = await response.json();\n" +
                "    console.log(user);\n" +
                "}",

            "10. PRACTICE EXERCISES\n" +
                "──────────────────────\n" +
                "Exercise 1: Todo List Application\n" +
                "Create a todo list with:\n" +
                "• Add, remove, mark as complete\n" +
                "• Filter by status (all/active/completed)\n" +
                "• Local storage persistence\n\n" +
                "Exercise 2: Weather App\n" +
                "Fetch weather data from API and display:\n" +
                "• Current temperature and conditions\n" +
                "• 5-day forecast\n" +
                "• Location search\n\n" +
                "Exercise 3: Calculator\n" +
                "Create a calculator with:\n" +
                "• Basic operations (+, -, *, /)\n" +
                "• Memory functions (M+, M-, MC, MR)\n" +
                "• Percentage and square root\n\n" +
                "Exercise 4: Form Validator\n" +
                "Create form validation for:\n" +
                "• Email format validation\n" +
                "• Password strength checker\n" +
                "• Real-time validation feedback\n\n" +
                "💡 Try these exercises in the compiler!"
        };
    }

    private String[] getCTutorial() {
        return new String[] {
            "📘 C Programming Tutorial\n\n" +
                "1. INTRODUCTION TO C\n" +
                "─────────────────────\n" +
                "• Created by Dennis Ritchie at Bell Labs (1972)\n" +
                "• General-purpose, procedural programming language\n" +
                "• Low-level access to memory via pointers\n" +
                "• Statically typed, compiled language\n" +
                "• Foundation for many modern languages (C++, Java, C#)\n\n" +
                "Why Learn C?\n" +
                "✅ Understand computer fundamentals\n" +
                "✅ Efficient and fast execution\n" +
                "✅ Direct memory access\n" +
                "✅ Used in: Operating Systems, Embedded Systems, Compilers",

            "2. BASIC STRUCTURE\n" +
                "──────────────────\n" +
                "#include <stdio.h>   // Standard Input Output header\n" +
                "#include <stdlib.h>  // Standard Library header\n\n" +
                "int main() {         // Main function - program entry point\n" +
                "    printf(\"Hello, World!\\n\");  // Print to console\n" +
                "    return 0;         // Exit status (0 = success)\n" +
                "}\n\n" +
                "COMPILATION PROCESS:\n" +
                "1. Preprocessing: Handles #include, #define directives\n" +
                "2. Compilation: Converts C code to assembly code\n" +
                "3. Assembly: Converts assembly to machine code\n" +
                "4. Linking: Combines object files into executable\n\n" +
                "Compile and run:\n" +
                "gcc program.c -o program  // Compile\n" +
                "./program                 // Run on Unix/Linux\n" +
                "program.exe               // Run on Windows",

            "3. VARIABLES AND DATA TYPES\n" +
                "───────────────────────────\n" +
                "// Basic Data Types\n" +
                "char grade = 'A';           // Character (1 byte)\n" +
                "int age = 25;               // Integer (usually 4 bytes)\n" +
                "float price = 19.99;        // Single precision float (4 bytes)\n" +
                "double pi = 3.1415926535;   // Double precision float (8 bytes)\n\n" +
                "// Type Modifiers\n" +
                "short int smallNum;         // Short integer (2 bytes)\n" +
                "long int bigNum;            // Long integer (8 bytes)\n" +
                "unsigned int positiveOnly;  // Only positive numbers\n" +
                "signed int canBeNegative;   // Can be negative (default)\n\n" +
                "// Type Qualifiers\n" +
                "const int MAX_SIZE = 100;   // Constant (cannot be modified)\n" +
                "volatile int sensorValue;   // May change unexpectedly\n\n" +
                "// Type Conversion\n" +
                "int num = 10;\n" +
                "double decimal = num;       // Implicit conversion\n" +
                "int num2 = (int) decimal;   // Explicit cast",

            "4. OPERATORS\n" +
                "────────────\n" +
                "// Arithmetic Operators\n" +
                "int sum = 10 + 5;      // 15\n" +
                "int diff = 10 - 5;     // 5\n" +
                "int product = 10 * 5;  // 50\n" +
                "int quotient = 10 / 3; // 3 (integer division)\n" +
                "int remainder = 10 % 3; // 1\n\n" +
                "// Relational Operators\n" +
                "10 == 10   // 1 (true in C)\n" +
                "10 != 5    // 1\n" +
                "10 > 5     // 1\n" +
                "10 < 20    // 1\n" +
                "10 >= 10   // 1\n" +
                "10 <= 20   // 1\n\n" +
                "// Logical Operators\n" +
                "1 && 0      // AND: 0\n" +
                "1 || 0      // OR: 1\n" +
                "!1          // NOT: 0\n\n" +
                "// Bitwise Operators\n" +
                "5 & 3       // AND: 1 (0101 & 0011 = 0001)\n" +
                "5 | 3       // OR: 7 (0101 | 0011 = 0111)\n" +
                "5 ^ 3       // XOR: 6 (0101 ^ 0011 = 0110)\n" +
                "~5          // Complement: -6\n" +
                "5 << 1      // Left shift: 10\n" +
                "5 >> 1      // Right shift: 2\n\n" +
                "// Assignment Operators\n" +
                "int x = 10;\n" +
                "x += 5;     // x = x + 5\n" +
                "x -= 3;     // x = x - 3\n" +
                "x *= 2;     // x = x * 2",

            "5. CONTROL FLOW\n" +
                "───────────────\n" +
                "// If-Else Statement\n" +
                "int score = 85;\n" +
                "if (score >= 90) {\n" +
                "    printf(\"Grade: A\\n\");\n" +
                "} else if (score >= 80) {\n" +
                "    printf(\"Grade: B\\n\");\n" +
                "} else if (score >= 70) {\n" +
                "    printf(\"Grade: C\\n\");\n" +
                "} else {\n" +
                "    printf(\"Grade: F\\n\");\n" +
                "}\n\n" +
                "// Switch Statement\n" +
                "int day = 3;\n" +
                "switch (day) {\n" +
                "    case 1:\n" +
                "        printf(\"Monday\\n\");\n" +
                "        break;\n" +
                "    case 2:\n" +
                "        printf(\"Tuesday\\n\");\n" +
                "        break;\n" +
                "    default:\n" +
                "        printf(\"Invalid day\\n\");\n" +
                "}\n\n" +
                "// Ternary Operator\n" +
                "int age = 18;\n" +
                "char* status = (age >= 18) ? \"Adult\" : \"Minor\";",

            "6. LOOPS\n" +
                "─────────\n" +
                "// For Loop\n" +
                "for (int i = 0; i < 5; i++) {\n" +
                "    printf(\"Count: %d\\n\", i);\n" +
                "}\n\n" +
                "// While Loop\n" +
                "int count = 0;\n" +
                "while (count < 5) {\n" +
                "    printf(\"%d\\n\", count);\n" +
                "    count++;\n" +
                "}\n\n" +
                "// Do-While Loop\n" +
                "int num = 1;\n" +
                "do {\n" +
                "    printf(\"%d\\n\", num);\n" +
                "    num++;\n" +
                "} while (num <= 5);\n\n" +
                "// Break and Continue\n" +
                "for (int i = 0; i < 10; i++) {\n" +
                "    if (i == 5) {\n" +
                "        break;    // Exit loop\n" +
                "    }\n" +
                "    if (i % 2 == 0) {\n" +
                "        continue; // Skip even numbers\n" +
                "    }\n" +
                "    printf(\"%d\\n\", i);\n" +
                "}",

            "7. ARRAYS\n" +
                "──────────\n" +
                "// Array Declaration\n" +
                "int numbers[5];                // Array of 5 integers\n" +
                "float prices[10];              // Array of 10 floats\n" +
                "char name[20];                 // String (array of chars)\n\n" +
                "// Array Initialization\n" +
                "int scores[5] = {95, 87, 92, 88, 100};\n" +
                "int values[] = {1, 2, 3, 4, 5};  // Size determined automatically\n\n" +
                "// Multi-dimensional Arrays\n" +
                "int matrix[3][3] = {\n" +
                "    {1, 2, 3},\n" +
                "    {4, 5, 6},\n" +
                "    {7, 8, 9}\n" +
                "};\n\n" +
                "// Accessing Array Elements\n" +
                "printf(\"First score: %d\\n\", scores[0]);\n" +
                "printf(\"Matrix[1][2]: %d\\n\", matrix[1][2]);\n\n" +
                "// Array Size\n" +
                "int size = sizeof(scores) / sizeof(scores[0]);\n\n" +
                "// Array Iteration\n" +
                "for (int i = 0; i < 5; i++) {\n" +
                "    printf(\"Score %d: %d\\n\", i, scores[i]);\n" +
                "}",

            "8. FUNCTIONS\n" +
                "────────────\n" +
                "// Function Declaration (Prototype)\n" +
                "int add(int a, int b);\n\n" +
                "// Function Definition\n" +
                "int add(int a, int b) {\n" +
                "    return a + b;\n" +
                "}\n\n" +
                "// Function Call\n" +
                "int result = add(5, 3);\n" +
                "printf(\"Sum: %d\\n\", result);\n\n" +
                "// Pass by Value\n" +
                "void increment(int x) {\n" +
                "    x++;  // Only modifies local copy\n" +
                "}\n\n" +
                "// Pass by Reference (using pointers)\n" +
                "void incrementRef(int *x) {\n" +
                "    (*x)++;  // Modifies original value\n" +
                "}\n\n" +
                "// Function with Array Parameter\n" +
                "int sumArray(int arr[], int size) {\n" +
                "    int total = 0;\n" +
                "    for (int i = 0; i < size; i++) {\n" +
                "        total += arr[i];\n" +
                "    }\n" +
                "    return total;\n" +
                "}\n\n" +
                "// Recursive Function\n" +
                "int factorial(int n) {\n" +
                "    if (n <= 1) {\n" +
                "        return 1;\n" +
                "    }\n" +
                "    return n * factorial(n - 1);\n" +
                "}",

            "9. POINTERS\n" +
                "───────────\n" +
                "// Pointer Basics\n" +
                "int num = 10;\n" +
                "int *ptr = &num;  // ptr stores address of num\n\n" +
                "printf(\"Value: %d\\n\", num);      // 10\n" +
                "printf(\"Address: %p\\n\", &num);   // Memory address\n" +
                "printf(\"Pointer: %p\\n\", ptr);    // Same address\n" +
                "printf(\"Dereference: %d\\n\", *ptr); // 10\n\n" +
                "// Pointer Arithmetic\n" +
                "int arr[5] = {10, 20, 30, 40, 50};\n" +
                "int *p = arr;\n" +
                "\n" +
                "printf(\"arr[0]: %d\\n\", *p);      // 10\n" +
                "printf(\"arr[1]: %d\\n\", *(p+1));  // 20\n" +
                "printf(\"arr[2]: %d\\n\", *(p+2));  // 30\n\n" +
                "// Pointers and Arrays\n" +
                "for (int i = 0; i < 5; i++) {\n" +
                "    printf(\"%d \", *(arr + i));   // Array name is a pointer\n" +
                "}\n\n" +
                "// Double Pointers\n" +
                "int value = 100;\n" +
                "int *p1 = &value;\n" +
                "int **p2 = &p1;  // Pointer to pointer\n\n" +
                "printf(\"Value: %d\\n\", **p2);  // 100",

            "10. STRUCTURES\n" +
                "──────────────\n" +
                "// Structure Definition\n" +
                "struct Student {\n" +
                "    char name[50];\n" +
                "    int age;\n" +
                "    float gpa;\n" +
                "};\n\n" +
                "// Creating Structure Variables\n" +
                "struct Student s1;\n" +
                "strcpy(s1.name, \"John Doe\");\n" +
                "s1.age = 20;\n" +
                "s1.gpa = 3.8;\n\n" +
                "// Alternative Declaration with initialization\n" +
                "struct Student s2 = {\"Alice Smith\", 21, 3.9};\n\n" +
                "// Accessing Structure Members\n" +
                "printf(\"Name: %s\\n\", s1.name);\n" +
                "printf(\"Age: %d\\n\", s1.age);\n" +
                "printf(\"GPA: %.2f\\n\", s1.gpa);\n\n" +
                "// Structure Pointer\n" +
                "struct Student *ptr = &s1;\n" +
                "printf(\"Name via pointer: %s\\n\", ptr->name);\n" +
                "printf(\"Age via pointer: %d\\n\", ptr->age);\n\n" +
                "// Typedef for Shorter Names\n" +
                "typedef struct {\n" +
                "    float x;\n" +
                "    float y;\n" +
                "} Point;\n\n" +
                "Point p1 = {10.5, 20.5};\n" +
                "printf(\"Point: (%.1f, %.1f)\\n\", p1.x, p1.y);",

            "11. FILE HANDLING\n" +
                "─────────────────\n" +
                "// Writing to a File\n" +
                "FILE *file = fopen(\"data.txt\", \"w\");\n" +
                "if (file != NULL) {\n" +
                "    fprintf(file, \"Hello, File!\\n\");\n" +
                "    fputs(\"This is C file handling.\\n\", file);\n" +
                "    fclose(file);\n" +
                "}\n\n" +
                "// Reading from a File\n" +
                "file = fopen(\"data.txt\", \"r\");\n" +
                "if (file != NULL) {\n" +
                "    char buffer[100];\n" +
                "    while (fgets(buffer, sizeof(buffer), file) != NULL) {\n" +
                "        printf(\"%s\", buffer);\n" +
                "    }\n" +
                "    fclose(file);\n" +
                "}\n\n" +
                "// Binary File Operations\n" +
                "struct Student {\n" +
                "    char name[50];\n" +
                "    int age;\n" +
                "};\n\n" +
                "struct Student s = {\"John\", 20};\n" +
                "\n" +
                "// Write structure to binary file\n" +
                "file = fopen(\"student.dat\", \"wb\");\n" +
                "fwrite(&s, sizeof(struct Student), 1, file);\n" +
                "fclose(file);\n\n" +
                "// Read structure from binary file\n" +
                "file = fopen(\"student.dat\", \"rb\");\n" +
                "fread(&s, sizeof(struct Student), 1, file);\n" +
                "printf(\"Name: %s, Age: %d\\n\", s.name, s.age);\n" +
                "fclose(file);",

            "12. PRACTICE EXERCISES\n" +
                "──────────────────────\n" +
                "Exercise 1: Calculator Program\n" +
                "Create a menu-driven calculator with functions for:\n" +
                "• Addition, subtraction, multiplication, division\n" +
                "• Square root, power\n" +
                "• Memory functions (store/recall)\n\n" +
                "Exercise 2: Student Database System\n" +
                "Create a system to manage student records:\n" +
                "• Add, delete, search students\n" +
                "• Calculate average marks\n" +
                "• Sort by name or marks\n" +
                "• Save/load from file\n\n" +
                "Exercise 3: Matrix Operations\n" +
                "Implement matrix operations:\n" +
                "• Addition, subtraction, multiplication\n" +
                "• Transpose, determinant\n" +
                "• Inverse (for 2x2, 3x3)\n\n" +
                "Exercise 4: Library Management\n" +
                "Create a library system with:\n" +
                "• Book structure (title, author, ISBN)\n" +
                "• Add, remove, search books\n" +
                "• Check-in/check-out system\n" +
                "• File persistence\n\n" +
                "💡 Try these exercises in the compiler!"
        };
    }
    private String[] getCppTutorial() {
        return new String[] {
            "📘 C++ Tutorial: Complete Guide\n\n" +
                "1. INTRODUCTION TO C++\n" +
                "───────────────────────\n" +
                "• Created by Bjarne Stroustrup at Bell Labs (1983)\n" +
                "• Extension of C with object-oriented features\n" +
                "• Statically typed, compiled, multi-paradigm language\n" +
                "• Combines high-level and low-level programming\n" +
                "• \"C with Classes\" - adds OOP to C\n\n" +
                "Why Learn C++?\n" +
                "✅ High performance and efficiency\n" +
                "✅ Object-oriented programming support\n" +
                "✅ Standard Template Library (STL)\n" +
                "✅ Used in: Game Development, System Software, Embedded Systems",

            "2. BASIC STRUCTURE\n" +
                "──────────────────\n" +
                "#include <iostream>  // Input/output stream library\n" +
                "using namespace std; // Use standard namespace\n\n" +
                "int main() {         // Main function - program entry point\n" +
                "    cout << \"Hello, World!\" << endl;  // Output to console\n" +
                "    return 0;        // Exit status (0 = success)\n" +
                "}\n\n" +
                "KEY DIFFERENCES FROM C:\n" +
                "• Uses cout/cin instead of printf/scanf\n" +
                "• Supports function overloading\n" +
                "• Has reference variables\n" +
                "• Object-oriented features\n\n" +
                "Compile and run:\n" +
                "g++ program.cpp -o program  // Compile\n" +
                "./program                    // Run on Unix/Linux",

            "3. VARIABLES AND DATA TYPES\n" +
                "───────────────────────────\n" +
                "// Fundamental Data Types\n" +
                "bool isTrue = true;           // Boolean (true/false)\n" +
                "char grade = 'A';             // Character\n" +
                "int age = 25;                 // Integer\n" +
                "float price = 19.99f;         // Single precision float\n" +
                "double pi = 3.1415926535;     // Double precision float\n" +
                "wchar_t wideChar = L'Ω';      // Wide character\n\n" +
                "// Type Modifiers\n" +
                "short int smallNum;           // Short integer\n" +
                "long int bigNum;              // Long integer\n" +
                "signed int negativeAllowed;   // Can be negative\n" +
                "unsigned int positiveOnly;    // Only positive\n" +
                "long double bigFloat;         // Extended precision\n\n" +
                "// C++ Specific Types\n" +
                "string name = \"C++ Program\";   // String class\n" +
                "auto var = 42;                // Type inference (C++11)\n" +
                "decltype(age) newVar;         // Declare type based on expression",

            "4. OPERATORS\n" +
                "────────────\n" +
                "// Arithmetic Operators\n" +
                "int sum = 10 + 5;      // 15\n" +
                "int diff = 10 - 5;     // 5\n" +
                "int product = 10 * 5;  // 50\n" +
                "int quotient = 10 / 3; // 3 (integer division)\n" +
                "int remainder = 10 % 3; // 1\n\n" +
                "// Relational Operators\n" +
                "10 == 10   // true\n" +
                "10 != 5    // true\n" +
                "10 > 5     // true\n" +
                "10 < 20    // true\n\n" +
                "// Logical Operators\n" +
                "true && false   // AND: false\n" +
                "true || false   // OR: true\n" +
                "!true           // NOT: false\n\n" +
                "// Bitwise Operators\n" +
                "5 & 3       // AND: 1\n" +
                "5 | 3       // OR: 7\n" +
                "5 ^ 3       // XOR: 6\n" +
                "~5          // Complement\n" +
                "5 << 1      // Left shift: 10\n" +
                "5 >> 1      // Right shift: 2\n\n" +
                "// Reference Operator (C++ specific)\n" +
                "int x = 10;\n" +
                "int &ref = x;   // ref is reference to x\n" +
                "ref = 20;       // x is now 20",

            "5. INPUT/OUTPUT\n" +
                "───────────────\n" +
                "#include <iostream>\n" +
                "#include <string>\n" +
                "using namespace std;\n\n" +
                "int main() {\n" +
                "    // Output\n" +
                "    cout << \"Hello, World!\" << endl;  // endl adds newline\n" +
                "    cout << \"Number: \" << 42 << \"\\n\"; // Multiple outputs\n" +
                "    \n" +
                "    // Input\n" +
                "    int age;\n" +
                "    string name;\n" +
                "    \n" +
                "    cout << \"Enter your name: \";\n" +
                "    cin >> name;                      // Read string\n" +
                "    \n" +
                "    cout << \"Enter your age: \";\n" +
                "    cin >> age;                       // Read integer\n" +
                "    \n" +
                "    cout << \"Hello \" << name << \", you are \" << age << \" years old.\" << endl;\n" +
                "    \n" +
                "    // Get entire line (with spaces)\n" +
                "    string fullName;\n" +
                "    cout << \"Enter full name: \";\n" +
                "    cin.ignore();                    // Clear input buffer\n" +
                "    getline(cin, fullName);          // Read entire line\n" +
                "    \n" +
                "    return 0;\n" +
                "}",

            "6. CONTROL FLOW\n" +
                "───────────────\n" +
                "// If-Else Statement\n" +
                "int score = 85;\n" +
                "if (score >= 90) {\n" +
                "    cout << \"Grade: A\" << endl;\n" +
                "} else if (score >= 80) {\n" +
                "    cout << \"Grade: B\" << endl;\n" +
                "} else if (score >= 70) {\n" +
                "    cout << \"Grade: C\" << endl;\n" +
                "} else {\n" +
                "    cout << \"Grade: F\" << endl;\n" +
                "}\n\n" +
                "// Switch Statement\n" +
                "int day = 3;\n" +
                "switch (day) {\n" +
                "    case 1:\n" +
                "        cout << \"Monday\" << endl;\n" +
                "        break;\n" +
                "    case 2:\n" +
                "        cout << \"Tuesday\" << endl;\n" +
                "        break;\n" +
                "    default:\n" +
                "        cout << \"Invalid day\" << endl;\n" +
                "}\n\n" +
                "// Range-based for loop (C++11)\n" +
                "int numbers[] = {1, 2, 3, 4, 5};\n" +
                "for (int num : numbers) {\n" +
                "    cout << num << \" \";\n" +
                "}\n\n" +
                "// While Loop\n" +
                "int count = 0;\n" +
                "while (count < 5) {\n" +
                "    cout << count << endl;\n" +
                "    count++;\n" +
                "}\n\n" +
                "// Do-While Loop\n" +
                "int num = 1;\n" +
                "do {\n" +
                "    cout << num << endl;\n" +
                "    num++;\n" +
                "} while (num <= 5);",

            "7. FUNCTIONS\n" +
                "────────────\n" +
                "// Function Declaration (Prototype)\n" +
                "int add(int a, int b);\n\n" +
                "// Function Definition\n" +
                "int add(int a, int b) {\n" +
                "    return a + b;\n" +
                "}\n\n" +
                "// Function Overloading (C++ feature)\n" +
                "double add(double a, double b) {\n" +
                "    return a + b;\n" +
                "}\n\n" +
                "int add(int a, int b, int c) {\n" +
                "    return a + b + c;\n" +
                "}\n\n" +
                "// Default Arguments\n" +
                "double power(double base, double exponent = 2.0) {\n" +
                "    double result = 1;\n" +
                "    for (int i = 0; i < exponent; i++) {\n" +
                "        result *= base;\n" +
                "    }\n" +
                "    return result;\n" +
                "}\n\n" +
                "// Inline Functions (suggestion to compiler)\n" +
                "inline int square(int x) {\n" +
                "    return x * x;\n" +
                "}\n\n" +
                "// Pass by Reference\n" +
                "void swap(int &a, int &b) {\n" +
                "    int temp = a;\n" +
                "    a = b;\n" +
                "    b = temp;\n" +
                "}\n\n" +
                "// Function Template\n" +
                "template <typename T>\n" +
                "T maximum(T a, T b) {\n" +
                "    return (a > b) ? a : b;\n" +
                "}",

            "8. OBJECT-ORIENTED PROGRAMMING\n" +
                "──────────────────────────────\n" +
                "// Class Definition\n" +
                "class Rectangle {\n" +
                "private:           // Access specifier\n" +
                "    double length;\n" +
                "    double width;\n" +
                "    \n" +
                "public:\n" +
                "    // Constructor\n" +
                "    Rectangle(double l, double w) {\n" +
                "        length = l;\n" +
                "        width = w;\n" +
                "    }\n" +
                "    \n" +
                "    // Getter methods\n" +
                "    double getLength() { return length; }\n" +
                "    double getWidth() { return width; }\n" +
                "    \n" +
                "    // Setter methods\n" +
                "    void setLength(double l) { length = l; }\n" +
                "    void setWidth(double w) { width = w; }\n" +
                "    \n" +
                "    // Member functions\n" +
                "    double area() {\n" +
                "        return length * width;\n" +
                "    }\n" +
                "    \n" +
                "    double perimeter() {\n" +
                "        return 2 * (length + width);\n" +
                "    }\n" +
                "};\n\n" +
                "// Creating Objects\n" +
                "Rectangle rect(10.5, 8.3);\n" +
                "cout << \"Area: \" << rect.area() << endl;\n" +
                "cout << \"Perimeter: \" << rect.perimeter() << endl;\n\n" +
                "// Dynamic object creation\n" +
                "Rectangle *rectPtr = new Rectangle(5.0, 3.0);\n" +
                "cout << \"Dynamic area: \" << rectPtr->area() << endl;\n" +
                "delete rectPtr;  // Free memory",

            "9. INHERITANCE\n" +
                "──────────────\n" +
                "// Base Class\n" +
                "class Shape {\n" +
                "protected:\n" +
                "    string color;\n" +
                "    \n" +
                "public:\n" +
                "    Shape(string c) : color(c) {}\n" +
                "    \n" +
                "    virtual double area() = 0;  // Pure virtual function\n" +
                "    \n" +
                "    void setColor(string c) {\n" +
                "        color = c;\n" +
                "    }\n" +
                "    \n" +
                "    string getColor() {\n" +
                "        return color;\n" +
                "    }\n" +
                "};\n\n" +
                "// Derived Class\n" +
                "class Circle : public Shape {\n" +
                "private:\n" +
                "    double radius;\n" +
                "    \n" +
                "public:\n" +
                "    Circle(string c, double r) : Shape(c), radius(r) {}\n" +
                "    \n" +
                "    // Override virtual function\n" +
                "    double area() override {\n" +
                "        return 3.14159 * radius * radius;\n" +
                "    }\n" +
                "    \n" +
                "    double getRadius() { return radius; }\n" +
                "    void setRadius(double r) { radius = r; }\n" +
                "};\n\n" +
                "// Another Derived Class\n" +
                "class Square : public Shape {\n" +
                "private:\n" +
                "    double side;\n" +
                "    \n" +
                "public:\n" +
                "    Square(string c, double s) : Shape(c), side(s) {}\n" +
                "    \n" +
                "    double area() override {\n" +
                "        return side * side;\n" +
                "    }\n" +
                "};\n\n" +
                "// Using inheritance\n" +
                "Circle circle(\"Red\", 5.0);\n" +
                "Square square(\"Blue\", 4.0);\n" +
                "cout << \"Circle area: \" << circle.area() << endl;\n" +
                "cout << \"Square area: \" << square.area() << endl;",

            "10. STANDARD TEMPLATE LIBRARY (STL)\n" +
                "───────────────────────────────────\n" +
                "#include <vector>\n" +
                "#include <string>\n" +
                "#include <algorithm>\n" +
                "#include <map>\n\n" +
                "// Vector (dynamic array)\n" +
                "vector<int> numbers = {1, 2, 3, 4, 5};\n" +
                "numbers.push_back(6);           // Add element\n" +
                "numbers.pop_back();             // Remove last element\n" +
                "cout << \"Size: \" << numbers.size() << endl;\n" +
                "\n" +
                "// Iterating through vector\n" +
                "for (int num : numbers) {\n" +
                "    cout << num << \" \";\n" +
                "}\n" +
                "cout << endl;\n\n" +
                "// String\n" +
                "string str = \"Hello, C++!\";\n" +
                "cout << \"Length: \" << str.length() << endl;\n" +
                "cout << \"First char: \" << str[0] << endl;\n\n" +
                "// Map (key-value pairs)\n" +
                "map<string, int> grades;\n" +
                "grades[\"Alice\"] = 95;\n" +
                "grades[\"Bob\"] = 87;\n" +
                "grades[\"Charlie\"] = 92;\n\n" +
                "// Access map elements\n" +
                "for (auto &pair : grades) {\n" +
                "    cout << pair.first << \": \" << pair.second << endl;\n" +
                "}\n\n" +
                "// Algorithm functions\n" +
                "sort(numbers.begin(), numbers.end());\n" +
                "reverse(numbers.begin(), numbers.end());\n" +
                "auto it = find(numbers.begin(), numbers.end(), 3);",

            "11. FILE HANDLING\n" +
                "─────────────────\n" +
                "#include <fstream>\n" +
                "#include <string>\n\n" +
                "// Writing to a file\n" +
                "ofstream outFile(\"data.txt\");\n" +
                "if (outFile.is_open()) {\n" +
                "    outFile << \"Hello, File!\" << endl;\n" +
                "    outFile << \"This is C++ file handling.\" << endl;\n" +
                "    outFile.close();\n" +
                "}\n\n" +
                "// Reading from a file\n" +
                "ifstream inFile(\"data.txt\");\n" +
                "string line;\n" +
                "if (inFile.is_open()) {\n" +
                "    while (getline(inFile, line)) {\n" +
                "        cout << line << endl;\n" +
                "    }\n" +
                "    inFile.close();\n" +
                "}\n\n" +
                "// Binary file operations\n" +
                "struct Student {\n" +
                "    char name[50];\n" +
                "    int age;\n" +
                "    double gpa;\n" +
                "};\n\n" +
                "Student s = {\"John Doe\", 20, 3.8};\n\n" +
                "// Write binary\n" +
                "ofstream binOut(\"student.dat\", ios::binary);\n" +
                "binOut.write((char*)&s, sizeof(Student));\n" +
                "binOut.close();\n\n" +
                "// Read binary\n" +
                "ifstream binIn(\"student.dat\", ios::binary);\n" +
                "Student s2;\n" +
                "binIn.read((char*)&s2, sizeof(Student));\n" +
                "binIn.close();\n\n" +
                "cout << \"Name: \" << s2.name << \", Age: \" << s2.age << endl;",

            "12. PRACTICE EXERCISES\n" +
                "──────────────────────\n" +
                "Exercise 1: Bank Account System\n" +
                "Create classes for:\n" +
                "• Account (base class with balance, accountNumber)\n" +
                "• SavingsAccount (adds interest rate)\n" +
                "• CheckingAccount (adds transaction fee)\n" +
                "• Implement deposit(), withdraw(), calculateInterest()\n\n" +
                "Exercise 2: Vector Operations Library\n" +
                "Create a template class for mathematical vectors:\n" +
                "• Dot product, cross product\n" +
                "• Magnitude, normalization\n" +
                "• Addition, subtraction, scalar multiplication\n\n" +
                "Exercise 3: Student Database with STL\n" +
                "Create a student management system using:\n" +
                "• Vector for student list\n" +
                "• Map for quick lookup by ID\n" +
                "• Algorithms for sorting and searching\n" +
                "• File I/O for persistence\n\n" +
                "Exercise 4: Simple Game with Classes\n" +
                "Create a text-based game with:\n" +
                "• Player class (health, inventory, position)\n" +
                "• Enemy class (inherits from Character)\n" +
                "• Item class (weapons, potions)\n" +
                "• Combat system and inventory management\n\n" +
                "💡 Try these exercises in the compiler!"
        };
    }

    private String[] getHtmlTutorial() {
        return new String[] {
            "📘 HTML Tutorial: Complete Guide\n\n" +
                "1. INTRODUCTION TO HTML\n" +
                "───────────────────────\n" +
                "• HTML = HyperText Markup Language\n" +
                "• Created by Tim Berners-Lee in 1991\n" +
                "• Standard markup language for web pages\n" +
                "• Describes structure of web content\n" +
                "• Uses tags to define elements\n\n" +
                "Why Learn HTML?\n" +
                "✅ Foundation of all websites\n" +
                "✅ Easy to learn and understand\n" +
                "✅ Works with CSS and JavaScript\n" +
                "✅ Essential for web development\n" +
                "✅ Used by every website on the internet",

            "2. BASIC HTML STRUCTURE\n" +
                "───────────────────────\n" +
                "<!DOCTYPE html>  <!-- Document type declaration -->\n" +
                "<html lang=\"en\">  <!-- Root element with language -->\n" +
                "<head>            <!-- Contains meta information -->\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>My First Page</title>  <!-- Browser tab title -->\n" +
                "</head>\n" +
                "<body>            <!-- Visible content goes here -->\n" +
                "    <h1>Hello, World!</h1>\n" +
                "    <p>This is my first HTML page.</p>\n" +
                "</body>\n" +
                "</html>\n\n" +
                "KEY COMPONENTS:\n" +
                "• DOCTYPE: Declares HTML version\n" +
                "• html: Root element of the page\n" +
                "• head: Contains metadata, title, links to CSS/JS\n" +
                "• body: Contains visible content\n" +
                "• Tags: Enclosed in angle brackets <>\n" +
                "• Elements: Opening tag + content + closing tag",

            "3. BASIC TAGS\n" +
                "─────────────\n" +
                "<!-- Headings -->\n" +
                "<h1>Main Heading</h1>      <!-- Largest heading -->\n" +
                "<h2>Subheading</h2>        <!-- Level 2 heading -->\n" +
                "<h3>Smaller Heading</h3>   <!-- Level 3 heading -->\n" +
                "<h4>Even Smaller</h4>      <!-- Level 4 heading -->\n" +
                "<h5>Small Heading</h5>     <!-- Level 5 heading -->\n" +
                "<h6>Smallest Heading</h6>  <!-- Level 6 heading -->\n\n" +
                "<!-- Paragraphs -->\n" +
                "<p>This is a paragraph.</p>\n" +
                "<p>This is another paragraph with <br>line break.</p>\n\n" +
                "<!-- Horizontal Rule -->\n" +
                "<hr>\n\n" +
                "<!-- Text Formatting -->\n" +
                "<b>Bold text</b>\n" +
                "<strong>Important text</strong>\n" +
                "<i>Italic text</i>\n" +
                "<em>Emphasized text</em>\n" +
                "<mark>Highlighted text</mark>\n" +
                "<small>Smaller text</small>\n" +
                "<del>Deleted text</del>\n" +
                "<ins>Inserted text</ins>\n" +
                "<sup>Superscript</sup>\n" +
                "<sub>Subscript</sub>\n\n" +
                "<!-- Special Characters -->\n" +
                "&lt;     <!-- < -->\n" +
                "&gt;     <!-- > -->\n" +
                "&amp;    <!-- & -->\n" +
                "&nbsp;   <!-- Non-breaking space -->\n" +
                "&copy;   <!-- © -->",

            "4. LISTS\n" +
                "─────────\n" +
                "<!-- Unordered List (bullets) -->\n" +
                "<ul>\n" +
                "    <li>First item</li>\n" +
                "    <li>Second item</li>\n" +
                "    <li>Third item</li>\n" +
                "</ul>\n\n" +
                "<!-- Ordered List (numbers) -->\n" +
                "<ol>\n" +
                "    <li>First step</li>\n" +
                "    <li>Second step</li>\n" +
                "    <li>Third step</li>\n" +
                "</ol>\n\n" +
                "<!-- Ordered List with types -->\n" +
                "<ol type=\"A\">        <!-- A, B, C -->\n" +
                "    <li>Item A</li>\n" +
                "    <li>Item B</li>\n" +
                "</ol>\n\n" +
                "<ol type=\"I\">        <!-- Roman numerals -->\n" +
                "    <li>Item I</li>\n" +
                "    <li>Item II</li>\n" +
                "</ol>\n\n" +
                "<!-- Description List -->\n" +
                "<dl>\n" +
                "    <dt>HTML</dt>           <!-- Term -->\n" +
                "    <dd>HyperText Markup Language</dd>  <!-- Description -->\n" +
                "    \n" +
                "    <dt>CSS</dt>\n" +
                "    <dd>Cascading Style Sheets</dd>\n" +
                "</dl>\n\n" +
                "<!-- Nested List -->\n" +
                "<ul>\n" +
                "    <li>Fruits\n" +
                "        <ul>\n" +
                "            <li>Apple</li>\n" +
                "            <li>Banana</li>\n" +
                "        </ul>\n" +
                "    </li>\n" +
                "    <li>Vegetables\n" +
                "        <ul>\n" +
                "            <li>Carrot</li>\n" +
                "            <li>Broccoli</li>\n" +
                "        </ul>\n" +
                "    </li>\n" +
                "</ul>",

            "5. LINKS AND ANCHORS\n" +
                "────────────────────\n" +
                "<!-- Basic Link -->\n" +
                "<a href=\"https://www.example.com\">Visit Example.com</a>\n\n" +
                "<!-- Link with target -->\n" +
                "<a href=\"https://www.example.com\" target=\"_blank\">Open in new tab</a>\n\n" +
                "<!-- Email Link -->\n" +
                "<a href=\"mailto:someone@example.com\">Send Email</a>\n\n" +
                "<!-- Phone Link -->\n" +
                "<a href=\"tel:+1234567890\">Call Us</a>\n\n" +
                "<!-- Download Link -->\n" +
                "<a href=\"file.pdf\" download>Download PDF</a>\n\n" +
                "<!-- Internal Link (within page) -->\n" +
                "<a href=\"#section2\">Go to Section 2</a>\n" +
                "<!-- ... content ... -->\n" +
                "<h2 id=\"section2\">Section 2</h2>\n\n" +
                "<!-- Link to different section in another page -->\n" +
                "<a href=\"otherpage.html#contact\">Contact on other page</a>\n\n" +
                "<!-- Link Styling with attributes -->\n" +
                "<a href=\"#\" title=\"Tooltip text\" class=\"btn\" style=\"color: blue;\">Styled Link</a>\n\n" +
                "LINK TARGETS:\n" +
                "_self      - Opens in same tab (default)\n" +
                "_blank     - Opens in new tab\n" +
                "_parent    - Opens in parent frame\n" +
                "_top       - Opens in full body of window",

            "6. IMAGES\n" +
                "──────────\n" +
                "<!-- Basic Image -->\n" +
                "<img src=\"image.jpg\" alt=\"Description of image\">\n\n" +
                "<!-- Image with dimensions -->\n" +
                "<img src=\"photo.jpg\" alt=\"Photo\" width=\"300\" height=\"200\">\n\n" +
                "<!-- Responsive Image -->\n" +
                "<img src=\"image.jpg\" alt=\"Responsive\" style=\"max-width: 100%; height: auto;\">\n\n" +
                "<!-- Image as Link -->\n" +
                "<a href=\"large-image.jpg\">\n" +
                "    <img src=\"thumbnail.jpg\" alt=\"Click to enlarge\">\n" +
                "</a>\n\n" +
                "<!-- Image with caption (HTML5) -->\n" +
                "<figure>\n" +
                "    <img src=\"landscape.jpg\" alt=\"Beautiful landscape\">\n" +
                "    <figcaption>Figure 1: A beautiful mountain landscape</figcaption>\n" +
                "</figure>\n\n" +
                "<!-- Multiple sources for different screens -->\n" +
                "<picture>\n" +
                "    <source media=\"(min-width: 768px)\" srcset=\"large.jpg\">\n" +
                "    <source media=\"(min-width: 480px)\" srcset=\"medium.jpg\">\n" +
                "    <img src=\"small.jpg\" alt=\"Responsive image\">\n" +
                "</picture>\n\n" +
                "IMAGE ATTRIBUTES:\n" +
                "• src: Source/path to image\n" +
                "• alt: Alternative text (required for accessibility)\n" +
                "• width/height: Dimensions in pixels\n" +
                "• title: Tooltip text\n" +
                "• loading: \"lazy\" for lazy loading",

            "7. TABLES\n" +
                "──────────\n" +
                "<!-- Basic Table -->\n" +
                "<table border=\"1\">\n" +
                "    <tr>                     <!-- Table Row -->\n" +
                "        <th>Name</th>        <!-- Table Header -->\n" +
                "        <th>Age</th>\n" +
                "        <th>City</th>\n" +
                "    </tr>\n" +
                "    <tr>\n" +
                "        <td>John</td>        <!-- Table Data -->\n" +
                "        <td>25</td>\n" +
                "        <td>New York</td>\n" +
                "    </tr>\n" +
                "    <tr>\n" +
                "        <td>Sarah</td>\n" +
                "        <td>30</td>\n" +
                "        <td>London</td>\n" +
                "    </tr>\n" +
                "</table>\n\n" +
                "<!-- Advanced Table -->\n" +
                "<table>\n" +
                "    <caption>Student Grades</caption>\n" +
                "    <thead>                         <!-- Table Header -->\n" +
                "        <tr>\n" +
                "            <th rowspan=\"2\">Name</th>      <!-- Span 2 rows -->\n" +
                "            <th colspan=\"3\">Scores</th>    <!-- Span 3 columns -->\n" +
                "        </tr>\n" +
                "        <tr>\n" +
                "            <th>Math</th>\n" +
                "            <th>Science</th>\n" +
                "            <th>English</th>\n" +
                "        </tr>\n" +
                "    </thead>\n" +
                "    <tbody>                         <!-- Table Body -->\n" +
                "        <tr>\n" +
                "            <td>Alice</td>\n" +
                "            <td>95</td>\n" +
                "            <td>88</td>\n" +
                "            <td>92</td>\n" +
                "        </tr>\n" +
                "        <tr>\n" +
                "            <td>Bob</td>\n" +
                "            <td>87</td>\n" +
                "            <td>91</td>\n" +
                "            <td>85</td>\n" +
                "        </tr>\n" +
                "    </tbody>\n" +
                "    <tfoot>                         <!-- Table Footer -->\n" +
                "        <tr>\n" +
                "            <th>Average</th>\n" +
                "            <td>91</td>\n" +
                "            <td>89.5</td>\n" +
                "            <td>88.5</td>\n" +
                "        </tr>\n" +
                "    </tfoot>\n" +
                "</table>\n\n" +
                "TABLE ELEMENTS:\n" +
                "• table: Defines the table\n" +
                "• caption: Table title\n" +
                "• thead: Header section\n" +
                "• tbody: Body section\n" +
                "• tfoot: Footer section\n" +
                "• tr: Table row\n" +
                "• th: Table header cell\n" +
                "• td: Table data cell",

            "8. FORMS\n" +
                "─────────\n" +
                "<form action=\"/submit\" method=\"post\">\n" +
                "    <!-- Text Input -->\n" +
                "    <label for=\"name\">Full Name:</label>\n" +
                "    <input type=\"text\" id=\"name\" name=\"name\" required placeholder=\"Enter your name\">\n\n" +
                "    <!-- Email Input -->\n" +
                "    <label for=\"email\">Email:</label>\n" +
                "    <input type=\"email\" id=\"email\" name=\"email\" required>\n\n" +
                "    <!-- Password -->\n" +
                "    <label for=\"password\">Password:</label>\n" +
                "    <input type=\"password\" id=\"password\" name=\"password\" minlength=\"8\">\n\n" +
                "    <!-- Textarea -->\n" +
                "    <label for=\"message\">Message:</label>\n" +
                "    <textarea id=\"message\" name=\"message\" rows=\"4\" cols=\"50\"></textarea>\n\n" +
                "    <!-- Select Dropdown -->\n" +
                "    <label for=\"country\">Country:</label>\n" +
                "    <select id=\"country\" name=\"country\">\n" +
                "        <option value=\"\">Select a country</option>\n" +
                "        <option value=\"us\">United States</option>\n" +
                "        <option value=\"uk\">United Kingdom</option>\n" +
                "        <option value=\"ca\">Canada</option>\n" +
                "    </select>\n\n" +
                "    <!-- Radio Buttons -->\n" +
                "    <fieldset>\n" +
                "        <legend>Gender:</legend>\n" +
                "        <input type=\"radio\" id=\"male\" name=\"gender\" value=\"male\">\n" +
                "        <label for=\"male\">Male</label><br>\n" +
                "        \n" +
                "        <input type=\"radio\" id=\"female\" name=\"gender\" value=\"female\">\n" +
                "        <label for=\"female\">Female</label><br>\n" +
                "        \n" +
                "        <input type=\"radio\" id=\"other\" name=\"gender\" value=\"other\">\n" +
                "        <label for=\"other\">Other</label>\n" +
                "    </fieldset>\n\n" +
                "    <!-- Checkboxes -->\n" +
                "    <fieldset>\n" +
                "        <legend>Interests:</legend>\n" +
                "        <input type=\"checkbox\" id=\"coding\" name=\"interests\" value=\"coding\">\n" +
                "        <label for=\"coding\">Coding</label><br>\n" +
                "        \n" +
                "        <input type=\"checkbox\" id=\"design\" name=\"interests\" value=\"design\">\n" +
                "        <label for=\"design\">Design</label><br>\n" +
                "        \n" +
                "        <input type=\"checkbox\" id=\"music\" name=\"interests\" value=\"music\">\n" +
                "        <label for=\"music\">Music</label>\n" +
                "    </fieldset>\n\n" +
                "    <!-- File Upload -->\n" +
                "    <label for=\"file\">Upload File:</label>\n" +
                "    <input type=\"file\" id=\"file\" name=\"file\">\n\n" +
                "    <!-- Submit Button -->\n" +
                "    <input type=\"submit\" value=\"Submit Form\">\n" +
                "    <input type=\"reset\" value=\"Reset Form\">\n" +
                "</form>",

            "9. SEMANTIC HTML5\n" +
                "─────────────────\n" +
                "<!-- Semantic Layout -->\n" +
                "<header>           <!-- Site header -->\n" +
                "    <h1>Website Title</h1>\n" +
                "    <nav>          <!-- Navigation -->\n" +
                "        <ul>\n" +
                "            <li><a href=\"/\">Home</a></li>\n" +
                "            <li><a href=\"/about\">About</a></li>\n" +
                "            <li><a href=\"/contact\">Contact</a></li>\n" +
                "        </ul>\n" +
                "    </nav>\n" +
                "</header>\n\n" +
                "<main>             <!-- Main content -->\n" +
                "    <article>      <!-- Independent content -->\n" +
                "        <h2>Article Title</h2>\n" +
                "        <section>  <!-- Thematic grouping -->\n" +
                "            <h3>Section 1</h3>\n" +
                "            <p>Content here...</p>\n" +
                "        </section>\n" +
                "    </article>\n" +
                "    \n" +
                "    <aside>        <!-- Sidebar content -->\n" +
                "        <h3>Related Links</h3>\n" +
                "        <ul>\n" +
                "            <li><a href=\"#\">Link 1</a></li>\n" +
                "            <li><a href=\"#\">Link 2</a></li>\n" +
                "        </ul>\n" +
                "    </aside>\n" +
                "</main>\n\n" +
                "<footer>           <!-- Site footer -->\n" +
                "    <p>&copy; 2024 My Website</p>\n" +
                "    <address>Contact: <a href=\"mailto:info@example.com\">info@example.com</a></address>\n" +
                "</footer>\n\n" +
                "OTHER SEMANTIC TAGS:\n" +
                "<figure>          - Self-contained content with caption\n" +
                "<figcaption>      - Caption for figure\n" +
                "<time>            - Date/time information\n" +
                "<mark>            - Highlighted text\n" +
                "<details>         - Disclosure widget\n" +
                "<summary>         - Summary for details\n" +
                "<progress>        - Progress indicator\n" +
                "<meter>           - Scalar measurement\n\n" +
                "BENEFITS:\n" +
                "• Better SEO\n" +
                "• Improved accessibility\n" +
                "• Cleaner code structure\n" +
                "• Easier to maintain",

            "10. MULTIMEDIA\n" +
                "───────────────\n" +
                "<!-- Audio -->\n" +
                "<audio controls>\n" +
                "    <source src=\"audio.mp3\" type=\"audio/mpeg\">\n" +
                "    <source src=\"audio.ogg\" type=\"audio/ogg\">\n" +
                "    Your browser does not support the audio element.\n" +
                "</audio>\n\n" +
                "<!-- Audio with attributes -->\n" +
                "<audio controls autoplay loop muted>\n" +
                "    <source src=\"music.mp3\" type=\"audio/mpeg\">\n" +
                "</audio>\n\n" +
                "<!-- Video -->\n" +
                "<video width=\"640\" height=\"360\" controls>\n" +
                "    <source src=\"video.mp4\" type=\"video/mp4\">\n" +
                "    <source src=\"video.webm\" type=\"video/webm\">\n" +
                "    Your browser does not support the video tag.\n" +
                "</video>\n\n" +
                "<!-- Video with poster and attributes -->\n" +
                "<video controls poster=\"thumbnail.jpg\" preload=\"metadata\">\n" +
                "    <source src=\"movie.mp4\" type=\"video/mp4\">\n" +
                "</video>\n\n" +
                "<!-- YouTube Embed -->\n" +
                "<iframe width=\"560\" height=\"315\" \n" +
                "        src=\"https://www.youtube.com/embed/VIDEO_ID\" \n" +
                "        frameborder=\"0\" \n" +
                "        allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" \n" +
                "        allowfullscreen>\n" +
                "</iframe>\n\n" +
                "<!-- PDF Embed -->\n" +
                "<embed src=\"document.pdf\" type=\"application/pdf\" width=\"100%\" height=\"600px\">\n\n" +
                "AUDIO/VIDEO ATTRIBUTES:\n" +
                "• controls: Shows player controls\n" +
                "• autoplay: Starts playing automatically\n" +
                "• loop: Replays when finished\n" +
                "• muted: Starts muted\n" +
                "• preload: \"auto\", \"metadata\", or \"none\"\n" +
                "• poster: Thumbnail image for video",

            "11. PRACTICE EXERCISES\n" +
                "──────────────────────\n" +
                "Exercise 1: Personal Portfolio Website\n" +
                "Create a portfolio site with:\n" +
                "• Semantic HTML5 structure\n" +
                "• Navigation menu\n" +
                "• About me section with image\n" +
                "• Projects gallery\n" +
                "• Contact form\n\n" +
                "Exercise 2: Online Store Product Page\n" +
                "Design a product page with:\n" +
                "• Product images (multiple views)\n" +
                "• Product description and specs\n" +
                "• Customer reviews table\n" +
                "• Add to cart form (quantity, size, color)\n" +
                "• Related products section\n\n" +
                "Exercise 3: Blog Layout\n" +
                "Create a blog layout with:\n" +
                "• Header with logo and navigation\n" +
                "• Main content area with articles\n" +
                "• Sidebar with categories and recent posts\n" +
                "• Footer with copyright and links\n" +
                "• Comments section with form\n\n" +
                "Exercise 4: Event Registration Form\n" +
                "Build a comprehensive registration form:\n" +
                "• Personal information section\n" +
                "• Event selection (radio buttons)\n" +
                "• Dietary preferences (checkboxes)\n" +
                "• Payment information\n" +
                "• Terms and conditions agreement\n\n" +
                "💡 Try these exercises in the compiler!"
        };
    }

    private String[] getCssTutorial() {
        return new String[] {
            "📘 CSS Tutorial: Complete Guide\n\n" +
                "1. INTRODUCTION TO CSS\n" +
                "───────────────────────\n" +
                "• CSS = Cascading Style Sheets\n" +
                "• Created by Håkon Wium Lie in 1994\n" +
                "• Style sheet language for web documents\n" +
                "• Controls layout, colors, fonts, and animations\n" +
                "• Works with HTML and JavaScript\n\n" +
                "Why Learn CSS?\n" +
                "✅ Complete control over web page appearance\n" +
                "✅ Responsive design for all devices\n" +
                "✅ Animations and transitions\n" +
                "✅ Separation of content and presentation\n" +
                "✅ Essential for modern web design",

            "2. CSS SYNTAX AND SELECTORS\n" +
                "───────────────────────────\n" +
                "/* CSS Syntax */\n" +
                "selector {\n" +
                "    property: value;\n" +
                "    property: value;\n" +
                "}\n\n" +
                "/* Example */\n" +
                "h1 {\n" +
                "    color: blue;\n" +
                "    font-size: 24px;\n" +
                "    text-align: center;\n" +
                "}\n\n" +
                "BASIC SELECTORS:\n" +
                "/* Element Selector */\n" +
                "p {\n" +
                "    color: #333;\n" +
                "}\n\n" +
                "/* Class Selector (multiple elements) */\n" +
                ".highlight {\n" +
                "    background-color: yellow;\n" +
                "}\n\n" +
                "/* ID Selector (single element) */\n" +
                "#header {\n" +
                "    background: #4CAF50;\n" +
                "}\n\n" +
                "/* Universal Selector */\n" +
                "* {\n" +
                "    margin: 0;\n" +
                "    padding: 0;\n" +
                "}\n\n" +
                "/* Group Selector */\n" +
                "h1, h2, h3 {\n" +
                "    font-family: Arial, sans-serif;\n" +
                "}\n\n" +
                "/* Attribute Selector */\n" +
                "input[type=\"text\"] {\n" +
                "    border: 1px solid #ccc;\n" +
                "}",

            "3. HOW TO ADD CSS\n" +
                "─────────────────\n" +
                "/* 1. Inline CSS (within HTML element) */\n" +
                "<h1 style=\"color: blue; font-size: 24px;\">Title</h1>\n\n" +
                "/* 2. Internal CSS (in HTML head) */\n" +
                "<style>\n" +
                "    body {\n" +
                "        background-color: #f0f0f0;\n" +
                "    }\n" +
                "    h1 {\n" +
                "        color: navy;\n" +
                "    }\n" +
                "</style>\n\n" +
                "/* 3. External CSS (separate .css file) */\n" +
                "<link rel=\"stylesheet\" href=\"styles.css\">\n\n" +
                "/* 4. Import CSS (within CSS file) */\n" +
                "@import url(\"other-styles.css\");\n\n" +
                "CASCADING ORDER (priority):\n" +
                "1. Inline styles (highest priority)\n" +
                "2. External and internal styles\n" +
                "3. Browser default styles (lowest)\n\n" +
                "SPECIFICITY (most specific wins):\n" +
                "1. Inline style: 1000\n" +
                "2. ID selector: 100\n" +
                "3. Class selector: 10\n" +
                "4. Element selector: 1",

            "4. COLORS AND BACKGROUNDS\n" +
                "─────────────────────────\n" +
                "/* Color Methods */\n" +
                ".color-example {\n" +
                "    /* Named colors */\n" +
                "    color: red;\n" +
                "    color: blue;\n" +
                "    color: green;\n" +
                "    \n" +
                "    /* Hexadecimal */\n" +
                "    color: #ff0000;          /* Red */\n" +
                "    color: #00ff00;          /* Green */\n" +
                "    color: #0000ff;          /* Blue */\n" +
                "    color: #333;             /* Shorthand for #333333 */\n" +
                "    \n" +
                "    /* RGB */\n" +
                "    color: rgb(255, 0, 0);   /* Red */\n" +
                "    color: rgb(0, 255, 0);   /* Green */\n" +
                "    color: rgb(0, 0, 255);   /* Blue */\n" +
                "    \n" +
                "    /* RGBA (with opacity) */\n" +
                "    color: rgba(255, 0, 0, 0.5); /* Semi-transparent red */\n" +
                "    \n" +
                "    /* HSL */\n" +
                "    color: hsl(0, 100%, 50%);   /* Red */\n" +
                "    color: hsl(120, 100%, 50%); /* Green */\n" +
                "    color: hsl(240, 100%, 50%); /* Blue */\n" +
                "}\n\n" +
                "/* Background Properties */\n" +
                ".background-example {\n" +
                "    /* Basic background color */\n" +
                "    background-color: #f8f8f8;\n" +
                "    \n" +
                "    /* Background image */\n" +
                "    background-image: url(\"image.jpg\");\n" +
                "    \n" +
                "    /* Background repeat */\n" +
                "    background-repeat: no-repeat;  /* no-repeat, repeat, repeat-x, repeat-y */\n" +
                "    \n" +
                "    /* Background position */\n" +
                "    background-position: center center;  /* x y */\n" +
                "    \n" +
                "    /* Background size */\n" +
                "    background-size: cover;  /* cover, contain, or specific dimensions */\n" +
                "    \n" +
                "    /* Multiple backgrounds */\n" +
                "    background: \n" +
                "        url(\"image1.jpg\") no-repeat top left,\n" +
                "        url(\"image2.jpg\") no-repeat bottom right,\n" +
                "        linear-gradient(to right, #ff7e5f, #feb47b);\n" +
                "    \n" +
                "    /* Background attachment */\n" +
                "    background-attachment: fixed;  /* fixed, scroll, local */\n" +
                "}",

            "5. TEXT AND FONTS\n" +
                "─────────────────\n" +
                "/* Font Properties */\n" +
                ".text-example {\n" +
                "    /* Font family */\n" +
                "    font-family: \"Arial\", \"Helvetica\", sans-serif;\n" +
                "    \n" +
                "    /* Font size */\n" +
                "    font-size: 16px;          /* Pixels */\n" +
                "    font-size: 1em;           /* Relative to parent */\n" +
                "    font-size: 1.5rem;        /* Relative to root */\n" +
                "    font-size: 100%;          /* Percentage */\n" +
                "    \n" +
                "    /* Font weight */\n" +
                "    font-weight: normal;      /* normal, bold, bolder, lighter */\n" +
                "    font-weight: 700;         /* 100 to 900 */\n" +
                "    \n" +
                "    /* Font style */\n" +
                "    font-style: normal;       /* normal, italic, oblique */\n" +
                "    \n" +
                "    /* Text color */\n" +
                "    color: #333333;\n" +
                "    \n" +
                "    /* Text alignment */\n" +
                "    text-align: left;         /* left, right, center, justify */\n" +
                "    \n" +
                "    /* Text decoration */\n" +
                "    text-decoration: none;    /* none, underline, overline, line-through */\n" +
                "    \n" +
                "    /* Text transform */\n" +
                "    text-transform: uppercase; /* uppercase, lowercase, capitalize */\n" +
                "    \n" +
                "    /* Letter spacing */\n" +
                "    letter-spacing: 1px;\n" +
                "    \n" +
                "    /* Line height */\n" +
                "    line-height: 1.6;\n" +
                "    \n" +
                "    /* Text shadow */\n" +
                "    text-shadow: 2px 2px 4px rgba(0,0,0,0.3);  /* x-offset y-offset blur color */\n" +
                "    \n" +
                "    /* White space handling */\n" +
                "    white-space: normal;      /* normal, nowrap, pre, pre-wrap */\n" +
                "    \n" +
                "    /* Word wrap */\n" +
                "    word-wrap: break-word;\n" +
                "}\n\n" +
                "/* Importing Web Fonts */\n" +
                "@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;700&display=swap');\n" +
                "\n" +
                "@font-face {\n" +
                "    font-family: 'MyCustomFont';\n" +
                "    src: url('fonts/myfont.woff2') format('woff2'),\n" +
                "         url('fonts/myfont.woff') format('woff');\n" +
                "}",

            "6. BOX MODEL\n" +
                "─────────────\n" +
                "/* Box Model Properties */\n" +
                ".box {\n" +
                "    /* Content */\n" +
                "    width: 300px;\n" +
                "    height: 200px;\n" +
                "    \n" +
                "    /* Padding (space inside border) */\n" +
                "    padding: 20px;                  /* All sides */\n" +
                "    padding: 10px 20px;             /* Top/Bottom, Right/Left */\n" +
                "    padding: 10px 20px 30px 40px;   /* Top, Right, Bottom, Left */\n" +
                "    padding-top: 10px;\n" +
                "    padding-right: 20px;\n" +
                "    padding-bottom: 30px;\n" +
                "    padding-left: 40px;\n" +
                "    \n" +
                "    /* Border */\n" +
                "    border: 2px solid #333;         /* width style color */\n" +
                "    border-width: 2px;\n" +
                "    border-style: solid;            /* solid, dotted, dashed, double, groove, ridge, inset, outset */\n" +
                "    border-color: #333;\n" +
                "    border-radius: 10px;            /* Rounded corners */\n" +
                "    \n" +
                "    /* Individual borders */\n" +
                "    border-top: 1px solid red;\n" +
                "    border-right: 2px dotted blue;\n" +
                "    border-bottom: 3px dashed green;\n" +
                "    border-left: 4px double purple;\n" +
                "    \n" +
                "    /* Margin (space outside border) */\n" +
                "    margin: 20px;                   /* All sides */\n" +
                "    margin: 0 auto;                 /* Centering block elements */\n" +
                "    margin: 10px 20px 30px 40px;    /* Top, Right, Bottom, Left */\n" +
                "    margin-top: 10px;\n" +
                "    margin-right: 20px;\n" +
                "    margin-bottom: 30px;\n" +
                "    margin-left: 40px;\n" +
                "    \n" +
                "    /* Box sizing */\n" +
                "    box-sizing: border-box;         /* width includes padding and border */\n" +
                "    box-sizing: content-box;        /* default - width excludes padding and border */\n" +
                "    \n" +
                "    /* Box shadow */\n" +
                "    box-shadow: 0 4px 8px rgba(0,0,0,0.1);  /* x-offset y-offset blur spread color */\n" +
                "    box-shadow: inset 0 0 10px #000;        /* Inset shadow */\n" +
                "}\n\n" +
                "/* Total Width Calculation */\n" +
                "Total width = width + left padding + right padding + left border + right border + left margin + right margin\n\n" +
                "/* Box Sizing Example */\n" +
                "* {\n" +
                "    box-sizing: border-box;  /* Makes layout calculations easier */\n" +
                "}",

            "7. LAYOUT: DISPLAY AND POSITION\n" +
                "───────────────────────────────\n" +
                "/* Display Property */\n" +
                ".display-example {\n" +
                "    display: block;           /* Takes full width, new line */\n" +
                "    display: inline;          /* Flows with text, width = content */\n" +
                "    display: inline-block;    /* Flows like inline, but has box properties */\n" +
                "    display: none;            /* Hidden, not in layout */\n" +
                "    display: flex;            /* Flexbox layout */\n" +
                "    display: grid;            /* Grid layout */\n" +
                "}\n\n" +
                "/* Position Property */\n" +
                ".position-example {\n" +
                "    position: static;         /* Default, normal flow */\n" +
                "    position: relative;       /* Positioned relative to normal position */\n" +
                "    position: absolute;       /* Positioned relative to nearest positioned ancestor */\n" +
                "    position: fixed;          /* Positioned relative to viewport */\n" +
                "    position: sticky;         /* Toggles between relative and fixed */\n" +
                "    \n" +
                "    /* Positioning properties (not for static) */\n" +
                "    top: 10px;\n" +
                "    right: 20px;\n" +
                "    bottom: 30px;\n" +
                "    left: 40px;\n" +
                "    \n" +
                "    /* Z-index (stacking order) */\n" +
                "    z-index: 100;\n" +
                "}\n\n" +
                "/* Float Property */\n" +
                ".float-example {\n" +
                "    float: left;              /* Floats element to left */\n" +
                "    float: right;             /* Floats element to right */\n" +
                "    float: none;              /* Default, no float */\n" +
                "    \n" +
                "    /* Clear float */\n" +
                "    clear: both;              /* both, left, right, none */\n" +
                "}\n\n" +
                "/* Visibility */\n" +
                ".visibility-example {\n" +
                "    visibility: visible;      /* Default, element is visible */\n" +
                "    visibility: hidden;       /* Hidden, but still takes up space */\n" +
                "    visibility: collapse;     /* For table elements */\n" +
                "}\n\n" +
                "/* Overflow */\n" +
                ".overflow-example {\n" +
                "    overflow: visible;        /* Default, content not clipped */\n" +
                "    overflow: hidden;         /* Content clipped, no scrollbars */\n" +
                "    overflow: scroll;         /* Content clipped, with scrollbars */\n" +
                "    overflow: auto;           /* Scrollbars only if needed */\n" +
                "    overflow-x: hidden;       /* Horizontal overflow */\n" +
                "    overflow-y: scroll;       /* Vertical overflow */\n" +
                "}",

            "8. FLEXBOX\n" +
                "───────────\n" +
                "/* Flex Container */\n" +
                ".flex-container {\n" +
                "    display: flex;\n" +
                "    \n" +
                "    /* Direction */\n" +
                "    flex-direction: row;          /* row, row-reverse, column, column-reverse */\n" +
                "    \n" +
                "    /* Wrapping */\n" +
                "    flex-wrap: nowrap;            /* nowrap, wrap, wrap-reverse */\n" +
                "    \n" +
                "    /* Shorthand: flex-flow */\n" +
                "    flex-flow: row wrap;\n" +
                "    \n" +
                "    /* Main axis alignment */\n" +
                "    justify-content: flex-start;  /* flex-start, flex-end, center, space-between, space-around, space-evenly */\n" +
                "    \n" +
                "    /* Cross axis alignment */\n" +
                "    align-items: stretch;         /* stretch, flex-start, flex-end, center, baseline */\n" +
                "    \n" +
                "    /* Multiple lines alignment */\n" +
                "    align-content: stretch;       /* stretch, flex-start, flex-end, center, space-between, space-around */\n" +
                "    \n" +
                "    /* Gap between items */\n" +
                "    gap: 10px;                    /* row-gap column-gap */\n" +
                "    row-gap: 10px;\n" +
                "    column-gap: 20px;\n" +
                "}\n\n" +
                "/* Flex Items */\n" +
                ".flex-item {\n" +
                "    /* Order */\n" +
                "    order: 0;                     /* Default 0, higher appears later */\n" +
                "    \n" +
                "    /* Grow factor */\n" +
                "    flex-grow: 0;                 /* 0 = don't grow, 1 = grow equally */\n" +
                "    \n" +
                "    /* Shrink factor */\n" +
                "    flex-shrink: 1;               /* 0 = don't shrink, 1 = shrink equally */\n" +
                "    \n" +
                "    /* Basis (initial size) */\n" +
                "    flex-basis: auto;             /* auto, length, percentage */\n" +
                "    \n" +
                "    /* Shorthand: flex */\n" +
                "    flex: 0 1 auto;               /* flex-grow flex-shrink flex-basis */\n" +
                "    flex: 1;                      /* flex-grow: 1, flex-shrink: 1, flex-basis: 0 */\n" +
                "    \n" +
                "    /* Self alignment */\n" +
                "    align-self: auto;             /* auto, stretch, flex-start, flex-end, center, baseline */\n" +
                "}\n\n" +
                "/* Common Flex Patterns */\n" +
                ".center-both {\n" +
                "    display: flex;\n" +
                "    justify-content: center;\n" +
                "    align-items: center;\n" +
                "}\n\n" +
                ".space-between {\n" +
                "    display: flex;\n" +
                "    justify-content: space-between;\n" +
                "}\n\n" +
                ".equal-columns {\n" +
                "    display: flex;\n" +
                "}\n" +
                ".equal-columns > * {\n" +
                "    flex: 1;\n" +
                "}",

            "9. CSS GRID\n" +
                "───────────\n" +
                "/* Grid Container */\n" +
                ".grid-container {\n" +
                "    display: grid;\n" +
                "    \n" +
                "    /* Define columns */\n" +
                "    grid-template-columns: 100px 100px 100px;          /* Fixed width */\n" +
                "    grid-template-columns: 1fr 2fr 1fr;                /* Fraction units */\n" +
                "    grid-template-columns: repeat(3, 1fr);             /* Repeat pattern */\n" +
                "    grid-template-columns: 200px auto 300px;           /* Mixed */\n" +
                "    \n" +
                "    /* Define rows */\n" +
                "    grid-template-rows: 50px 100px 150px;\n" +
                "    grid-template-rows: repeat(2, 100px);\n" +
                "    \n" +
                "    /* Grid areas */\n" +
                "    grid-template-areas:\n" +
                "        \"header header header\"\n" +
                "        \"sidebar content content\"\n" +
                "        \"footer footer footer\";\n" +
                "    \n" +
                "    /* Gap between items */\n" +
                "    gap: 10px;                    /* row-gap column-gap */\n" +
                "    grid-gap: 10px 20px;          /* Legacy */\n" +
                "    \n" +
                "    /* Auto placement */\n" +
                "    grid-auto-flow: row;          /* row, column, dense */\n" +
                "    \n" +
                "    /* Auto rows/columns */\n" +
                "    grid-auto-rows: 100px;\n" +
                "    grid-auto-columns: 200px;\n" +
                "}\n\n" +
                "/* Grid Items */\n" +
                ".grid-item {\n" +
                "    /* Column positioning */\n" +
                "    grid-column-start: 1;\n" +
                "    grid-column-end: 3;\n" +
                "    grid-column: 1 / 3;           /* Shorthand */\n" +
                "    grid-column: span 2;          /* Span columns */\n" +
                "    \n" +
                "    /* Row positioning */\n" +
                "    grid-row-start: 1;\n" +
                "    grid-row-end: 3;\n" +
                "    grid-row: 1 / 3;\n" +
                "    grid-row: span 2;\n" +
                "    \n" +
                "    /* Grid area */\n" +
                "    grid-area: header;            /* From grid-template-areas */\n" +
                "    grid-area: 1 / 1 / 3 / 3;    /* row-start / column-start / row-end / column-end */\n" +
                "}\n\n" +
                "/* Alignment */\n" +
                ".grid-container {\n" +
                "    /* Align items (vertical) */\n" +
                "    align-items: stretch;         /* start, end, center, stretch */\n" +
                "    \n" +
                "    /* Justify items (horizontal) */\n" +
                "    justify-items: stretch;       /* start, end, center, stretch */\n" +
                "    \n" +
                "    /* Align content (vertical for entire grid) */\n" +
                "    align-content: start;         /* start, end, center, stretch, space-around, space-between, space-evenly */\n" +
                "    \n" +
                "    /* Justify content (horizontal for entire grid) */\n" +
                "    justify-content: start;\n" +
                "}\n\n" +
                "/* Self alignment for items */\n" +
                ".grid-item {\n" +
                "    align-self: center;\n" +
                "    justify-self: center;\n" +
                "}",

            "10. RESPONSIVE DESIGN\n" +
                "─────────────────────\n" +
                "/* Viewport Meta Tag (in HTML) */\n" +
                "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n\n" +
                "/* Media Queries */\n" +
                "@media screen and (max-width: 768px) {\n" +
                "    /* Styles for screens up to 768px */\n" +
                "    .container {\n" +
                "        width: 100%;\n" +
                "        padding: 10px;\n" +
                "    }\n" +
                "    \n" +
                "    .menu {\n" +
                "        display: none;\n" +
                "    }\n" +
                "}\n\n" +
                "@media screen and (min-width: 769px) and (max-width: 1024px) {\n" +
                "    /* Styles for tablets */\n" +
                "    .container {\n" +
                "        width: 90%;\n" +
                "    }\n" +
                "}\n\n" +
                "/* Common Breakpoints */\n" +
                "@media (max-width: 576px) { }    /* Mobile */\n" +
                "@media (max-width: 768px) { }    /* Tablet portrait */\n" +
                "@media (max-width: 992px) { }    /* Tablet landscape */\n" +
                "@media (max-width: 1200px) { }   /* Desktop */\n" +
                "@media (min-width: 1201px) { }   /* Large desktop */\n\n" +
                "/* Responsive Units */\n" +
                ".responsive-unit {\n" +
                "    width: 100%;                  /* Percentage */\n" +
                "    font-size: 1.5vw;             /* Viewport width */\n" +
                "    height: 50vh;                 /* Viewport height */\n" +
                "    padding: 1em;                 /* Relative to font size */\n" +
                "    margin: 1rem;                 /* Relative to root font size */\n" +
                "}\n\n" +
                "/* Flexible Images */\n" +
                "img {\n" +
                "    max-width: 100%;\n" +
                "    height: auto;\n" +
                "}\n\n" +
                "/* Mobile-First Approach */\n" +
                ".mobile-first {\n" +
                "    /* Base styles for mobile */\n" +
                "    padding: 10px;\n" +
                "    font-size: 14px;\n" +
                "}\n" +
                "\n" +
                "@media (min-width: 768px) {\n" +
                "    /* Enhancements for larger screens */\n" +
                "    .mobile-first {\n" +
                "        padding: 20px;\n" +
                "        font-size: 16px;\n" +
                "    }\n" +
                "}\n\n" +
                "/* CSS Grid for Responsive Layout */\n" +
                ".grid-responsive {\n" +
                "    display: grid;\n" +
                "    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));\n" +
                "    gap: 20px;\n" +
                "}",

            "11. ANIMATIONS AND TRANSITIONS\n" +
                "──────────────────────────────\n" +
                "/* Transitions */\n" +
                ".transition-example {\n" +
                "    transition-property: all;              /* Properties to animate */\n" +
                "    transition-duration: 0.3s;             /* Duration */\n" +
                "    transition-timing-function: ease;      /* Timing function */\n" +
                "    transition-delay: 0s;                  /* Delay before start */\n" +
                "    \n" +
                "    /* Shorthand */\n" +
                "    transition: all 0.3s ease 0s;\n" +
                "    transition: background-color 0.5s ease-in-out, transform 0.3s ease;\n" +
                "    \n" +
                "    /* Timing Functions */\n" +
                "    transition-timing-function: linear;\n" +
                "    transition-timing-function: ease;\n" +
                "    transition-timing-function: ease-in;\n" +
                "    transition-timing-function: ease-out;\n" +
                "    transition-timing-function: ease-in-out;\n" +
                "    transition-timing-function: cubic-bezier(0.68, -0.55, 0.265, 1.55);\n" +
                "}\n\n" +
                "/* Transformations */\n" +
                ".transform-example {\n" +
                "    /* Translate (move) */\n" +
                "    transform: translate(50px, 100px);     /* X, Y */\n" +
                "    transform: translateX(50px);\n" +
                "    transform: translateY(100px);\n" +
                "    \n" +
                "    /* Scale */\n" +
                "    transform: scale(2);                   /* Uniform scaling */\n" +
                "    transform: scale(1.5, 0.5);            /* X, Y */\n" +
                "    transform: scaleX(1.5);\n" +
                "    transform: scaleY(0.5);\n" +
                "    \n" +
                "    /* Rotate */\n" +
                "    transform: rotate(45deg);              /* Degrees */\n" +
                "    transform: rotate(0.5turn);            /* Turns */\n" +
                "    \n" +
                "    /* Skew */\n" +
                "    transform: skew(30deg, 20deg);         /* X, Y */\n" +
                "    \n" +
                "    /* Multiple transformations */\n" +
                "    transform: translate(50px, 50px) rotate(45deg) scale(1.2);\n" +
                "    \n" +
                "    /* Transform origin */\n" +
                "    transform-origin: center center;       /* X, Y */\n" +
                "}\n\n" +
                "/* Animations */\n" +
                "@keyframes slideIn {\n" +
                "    from {\n" +
                "        transform: translateX(-100%);\n" +
                "        opacity: 0;\n" +
                "    }\n" +
                "    to {\n" +
                "        transform: translateX(0);\n" +
                "        opacity: 1;\n" +
                "    }\n" +
                "}\n\n" +
                "@keyframes pulse {\n" +
                "    0% {\n" +
                "        transform: scale(1);\n" +
                "    }\n" +
                "    50% {\n" +
                "        transform: scale(1.1);\n" +
                "    }\n" +
                "    100% {\n" +
                "        transform: scale(1);\n" +
                "    }\n" +
                "}\n\n" +
                ".animation-example {\n" +
                "    animation-name: slideIn;\n" +
                "    animation-duration: 1s;\n" +
                "    animation-timing-function: ease-out;\n" +
                "    animation-delay: 0s;\n" +
                "    animation-iteration-count: 1;          /* infinite */\n" +
                "    animation-direction: normal;           /* normal, reverse, alternate, alternate-reverse */\n" +
                "    animation-fill-mode: none;             /* none, forwards, backwards, both */\n" +
                "    animation-play-state: running;         /* running, paused */\n" +
                "    \n" +
                "    /* Shorthand */\n" +
                "    animation: slideIn 1s ease-out 0s 1 normal none running;\n" +
                "    animation: pulse 2s infinite alternate;\n" +
                "}",

            "12. PRACTICE EXERCISES\n" +
                "──────────────────────\n" +
                "Exercise 1: Responsive Navigation Bar\n" +
                "Create a navbar that:\n" +
                "• Shows horizontal menu on desktop\n" +
                "• Collapses to hamburger menu on mobile\n" +
                "• Has hover effects and transitions\n" +
                "• Uses flexbox for layout\n\n" +
                "Exercise 2: CSS Grid Gallery\n" +
                "Build an image gallery with:\n" +
                "• Responsive grid layout\n" +
                "• Masonry effect (different height images)\n" +
                "• Hover zoom effect with transitions\n" +
                "• Lightbox overlay for enlarged view\n\n" +
                "Exercise 3: Animated Dashboard\n" +
                "Create a dashboard with:\n" +
                "• CSS Grid for main layout\n" +
                "• Animated charts using CSS\n" +
                "• Loading animations\n" +
                "• Dark/light mode toggle with transitions\n\n" +
                "Exercise 4: Mobile-First E-commerce Product Card\n" +
                "Design a product card that:\n" +
                "• Adapts from mobile to desktop\n" +
                "• Has hover effects for desktop\n" +
                "• Includes rating stars (CSS only)\n" +
                "• Animated \"Add to Cart\" button\n\n" +
                "💡 Try these exercises in the compiler!"
        };
    }


    private String[] getGenericTutorial() {
        return new String[] {
            "📘 " + language + " Tutorial\n\n" +
                "Coming soon! Comprehensive tutorial for " + language + " is under development.\n\n" +
                "In the meantime, you can:\n" +
                "1. Use the compiler to practice " + language + " coding\n" +
                "2. Check back soon for detailed tutorials\n" +
                "3. Try existing tutorials for other languages\n\n" +
                "Basic concepts that apply to most languages:\n" +
                "• Variables and data types\n" +
                "• Control structures (if, loops)\n" +
                "• Functions/methods\n" +
                "• Object-oriented principles\n" +
                "• Error handling"
        };
    }

    private String[] getSqlTutorial() {
        return new String[] {
            "📘 SQL Basics with SQLite\n\n" +
                "SQL (Structured Query Language) lets you work with relational data. This lesson runs locally in a temporary SQLite database.\n\n" +
                "Create a table:\nCREATE TABLE students (id INTEGER PRIMARY KEY, name TEXT, score INTEGER);\n\n" +
                "Add rows:\nINSERT INTO students (name, score) VALUES ('Asha', 92), ('Ravi', 78);\n\n" +
                "Read rows:\nSELECT name, score FROM students ORDER BY score DESC;\n\n" +
                "Common types: INTEGER, REAL, TEXT, BLOB. Each statement can end with a semicolon.",
            "FILTERING AND UPDATING DATA\n\n" +
                "Use WHERE to select matching rows:\nSELECT * FROM students WHERE score >= 80;\n\n" +
                "Update a row:\nUPDATE students SET score = 95 WHERE name = 'Asha';\n\n" +
                "Remove rows carefully:\nDELETE FROM students WHERE name = 'Ravi';\n\n" +
                "Without a WHERE clause, UPDATE or DELETE can affect every row.",
            "RELATING TABLES\n\n" +
                "A primary key identifies a row. A foreign key can link it to another table.\n\n" +
                "Example query:\nSELECT students.name, courses.title\nFROM students\nJOIN courses ON courses.student_id = students.id;\n\n" +
                "Practice with SELECT, WHERE, ORDER BY, GROUP BY, JOIN, INSERT, UPDATE, and DELETE."
        };
    }

    private void displayCurrentSection() {
        if (sections.length > 0 && sections[0].length > 0) {
            String[] currentTutorial = sections[0];

            if (currentSection >= 0 && currentSection < currentTutorial.length) {
                tvSectionTitle.setText("Section " + (currentSection + 1) + " of " + currentTutorial.length);
                tvTutorialContent.setText(currentTutorial[currentSection]);

                // Update button states
                btnPrev.setEnabled(currentSection > 0);
                btnNext.setText(currentSection == currentTutorial.length - 1 ? "Finish" : "Next");

                // Show/hide Try Example button on last section
                if (currentSection == currentTutorial.length - 1) {
                    btnTryExample.setVisibility(android.view.View.VISIBLE);
                } else {
                    btnTryExample.setVisibility(android.view.View.GONE);
                }
            }
        }
    }

    private void onNextClick() {
        if (sections.length > 0 && sections[0].length > 0) {
            if (currentSection < sections[0].length - 1) {
                currentSection++;
                displayCurrentSection();
            } else {
                // Finish tutorial
                AppPreferences.getInstance(this).setTutorialCompleted(language, true);
                finish();
            }
        }
    }

    private void onPreviousClick() {
        if (currentSection > 0) {
            currentSection--;
            displayCurrentSection();
        }
    }

    private void onTryExampleClick() {
        // Open compiler with example code based on language
        Intent intent = new Intent(this, CompilerActivity.class);
        intent.putExtra("language", language);

        // Add example code based on language
        String exampleCode = getExampleCode(language);
        intent.putExtra("example_code", exampleCode);

        startActivity(intent);
    }

    private String getExampleCode(String lang) {
        switch (lang.toLowerCase()) {
            case "python":
                return "# Python Example\nprint('Hello from Python!')\n\n# Variables\nname = 'Python'\nversion = 3.10\nprint(f'{name} version {version}')\n\n# Function\ndef greet(name):\n    return f'Hello, {name}!'\n\nprint(greet('World'))";
            case "java":
                return "// Java Example\npublic class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello from Java!\");\n        \n        // Variables\n        String name = \"Java\";\n        int version = 15;\n        System.out.println(name + \" version \" + version);\n        \n        // Method call\n        System.out.println(greet(\"World\"));\n    }\n    \n    static String greet(String name) {\n        return \"Hello, \" + name + \"!\";\n    }\n}";
            case "javascript":
                return "// JavaScript Example\nconsole.log('Hello from JavaScript!');\n\n// Variables\nlet name = 'JavaScript';\nconst version = 'ES2023';\nconsole.log(`${name} ${version}`);\n\n// Function\nfunction greet(name) {\n    return `Hello, ${name}!`;\n}\n\nconsole.log(greet('World'));";
            case "c":
                return "// C Example\n#include <stdio.h>\n\nint main() {\n    printf(\"Hello from C!\\n\");\n    \n    // Variables\n    char name[] = \"C\";\n    int version = 17;\n    printf(\"%s version %d\\n\", name, version);\n    \n    // Function call\n    printf(\"%s\\n\", greet(\"World\"));\n    \n    return 0;\n}\n\nchar* greet(char* name) {\n    static char greeting[50];\n    sprintf(greeting, \"Hello, %s!\", name);\n    return greeting;\n}";
            case "c++":
                return "// C++ Example\n#include <iostream>\nusing namespace std;\n\nint main() {\n    cout << \"Hello from C++!\" << endl;\n    \n    // Variables\n    string name = \"C++\";\n    int version = 20;\n    cout << name << \" version \" << version << endl;\n    \n    // Function call\n    cout << greet(\"World\") << endl;\n    \n    return 0;\n}\n\nstring greet(string name) {\n    return \"Hello, \" + name + \"!\";\n}";
            case "html":
                return "<!DOCTYPE html>\n<html>\n<head>\n    <title>HTML Example</title>\n    <style>\n        body { font-family: Arial, sans-serif; padding: 20px; }\n        h1 { color: #333; }\n        .highlight { background-color: yellow; }\n    </style>\n</head>\n<body>\n    <h1>Hello from HTML!</h1>\n    <p>This is a sample HTML page.</p>\n    <p class=\"highlight\">Try adding your own elements!</p>\n    \n    <script>\n        console.log('JavaScript works too!');\n    </script>\n</body>\n</html>";
            case "css":
                return "/* CSS Example */\nbody {\n    font-family: 'Arial', sans-serif;\n    background-color: #f0f0f0;\n    margin: 0;\n    padding: 20px;\n}\n\n.container {\n    max-width: 800px;\n    margin: 0 auto;\n    background: white;\n    padding: 30px;\n    border-radius: 10px;\n    box-shadow: 0 2px 10px rgba(0,0,0,0.1);\n}\n\nh1 {\n    color: #333;\n    text-align: center;\n    margin-bottom: 20px;\n}\n\n.button {\n    background-color: #4CAF50;\n    color: white;\n    padding: 10px 20px;\n    border: none;\n    border-radius: 5px;\n    cursor: pointer;\n    transition: background-color 0.3s;\n}\n\n.button:hover {\n    background-color: #45a049;\n}";
            case "sql":
                return "CREATE TABLE students (id INTEGER PRIMARY KEY, name TEXT, score INTEGER);\n" +
                        "INSERT INTO students (name, score) VALUES ('Asha', 92), ('Ravi', 78);\n" +
                        "SELECT name, score FROM students ORDER BY score DESC;";
            default:
                return "// " + lang + " Example\n// Write your " + lang + " code here\n// This language is supported in our compiler";
        }
    }
}

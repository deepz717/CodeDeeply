# CodeDeeply project overview

## What this app is

CodeDeeply is a native Android learning and coding app written primarily in Java. It combines programming language lessons, quizzes, a code runner, data structures and algorithms practice, visualizations, and a file based web project workspace.

## Problem it solves

The app brings beginner programming lessons, short quizzes, code practice, DSA exercises, and a small web project workspace into one Android app. People can use it to learn a concept, try code, review DSA topics, and preview a basic website without moving between several separate tools. General code execution uses Judge0 or a browser WebView; SQL runs locally with a temporary SQLite database. The web workspace uses a folder selected by the user.

## Main technologies

- Android Gradle Plugin with Kotlin Gradle build scripts; application source is Java 17.
- AndroidX AppCompat, Activity, RecyclerView, ConstraintLayout, DocumentFile, and Preference.
- Material Components for the interface.
- Firebase Authentication and Cloud Firestore for account and profile data.
- Retrofit and OkHttp dependencies for remote compiler integrations.
- Android Storage Access Framework for selecting a web workspace folder.

The module uses namespace/application ID `com.example.codedeeply`, min SDK 24, and target/compile SDK 36. Dependency versions are catalogued in `gradle/libs.versions.toml`.

## App structure

| Area | Package | Responsibility |
| --- | --- | --- |
| Startup and account | `auth` | Splash routing, Firebase login, and registration |
| Home and learning | `home`, `tutorial`, `quiz` | Language catalog, learning content, quiz flow, and results |
| DSA | `dsa` | Topics, problems, practice compiler, complexity references, and visualizer |
| General compiler | `compiler` | Language-specific editor and remote/browser code execution |
| Web workspace | `webbuilder` | Workspace setup, project/file management, editing, and preview |
| Shared models/utilities | `model`, `util` | Language/questions and app preferences/constants |

The launcher activity is `auth.SplashActivity`. It routes an authenticated Firebase user to `home.HomeActivity`, otherwise to `auth.LoginActivity`. Activity registration and network/storage declarations are in `app/src/main/AndroidManifest.xml`; view layouts, strings, themes, menus, and drawables live under `app/src/main/res`.

See [APP_ARCHITECTURE.md](APP_ARCHITECTURE.md) for a beginner-friendly navigation map, package guide, data sources, and steps for adding a screen or DSA problem. Main tab routing and shared intent keys live in `navigation/AppNavigator.java`. Home, DSA, and Projects use the same five-tab navigation; Profile stays in the toolbar actions.

The CodeDeeply brand mark is used in the app header, authentication screens, and Android launcher. Vector icons and shared color resources keep the interface sharp and readable across screen sizes and light/dark themes.

## Web workspace flow

The user chooses a folder through Android's Storage Access Framework. `WorkspaceManager` stores the tree URI and uses `DocumentFile` to create projects and read, write, rename, copy, and delete files. A project starts with HTML, CSS, and JavaScript files plus common asset directories. `ProjectManagerActivity` assembles a preview document and `PreviewActivity` displays it in a WebView.

Persisted access depends on the document provider honoring the URI permission grant. If access is revoked or the folder is removed, select a new workspace in Web Builder settings.

## DSA practice flow

The bundled offline catalog currently contains 47 problems across 12 topics. Each catalog problem has an explicit stdin/stdout format and bundled judge cases. The solver supports Java, Python, C++, and JavaScript through the Judge0 execution service. Run executes the editable stdin in the editor; Submit executes the source against every bundled case and marks a problem solved only when all cases pass. Code drafts are stored on-device; solved/attempt history is saved locally per signed-in user, with cloud progress as an optional sync.

This is a useful working DSA practice set, not the complete Striver A2Z sheet or the full LeetCode catalog. The sample set is smaller than the full public course. Most problems start with a compilable input/output scaffold for learners to complete; Two Sum also has a complete runnable reference starter. Reference implementations are not yet included for most problems, and the optional discussion board is not connected.

## Build and run

Open the root folder in Android Studio and allow Gradle sync. Build the debug APK with `gradlew.bat :app:assembleDebug` on Windows (or `./gradlew :app:assembleDebug` on a Unix-like shell). Run on an Android device/emulator with network access for Firebase and remote code execution. Firebase setup uses `app/google-services.json`; use an environment-specific Firebase configuration for another project.

During this review, `:app:assembleDebug` completed successfully and all 263 Android XML files parsed without errors. The APK was installed and exercised on a Pixel 10 Pro XL emulator running Android 16. Live coverage included authentication, Home, language learning, tutorial navigation, Python execution, quiz flow, DSA practice and judging, profile/settings, and the Web Builder workspace/editor/preview. No automated test suite was run.

## Review fixes

- Clearing the selected workspace handles a missing URI, and persisted URI permissions are released when possible.
- Workspace text reads and writes use UTF-8. Writes truncate existing content so shorter edits do not retain trailing bytes.
- Workspace listing, project and file operations, editor reads and writes, and website preview generation run away from the UI thread.
- Quiz answers, score, and remaining time survive rotation; changing answers does not count a question twice.
- The login password-reset action now validates the email and sends a Firebase reset request; registration enforces its terms checkbox and updates password-strength feedback as the password changes.
- Light-theme status-bar icons use a dark foreground for contrast on Android 15/16 edge-to-edge windows.
- SQL has a local SQLite runner, a language-specific tutorial, and SQL quiz questions; SQL execution runs off the UI thread.
- Language learning progress comes from completed tutorial and quiz modules instead of random demo numbers.
- DSA Run output is not treated as a solved result. Submit uses problem-specific judge cases, and progress is saved only when every bundled case passes.
- DSA problem IDs are validated against the local catalog and judge specs; unknown IDs no longer fall through to Two Sum. The solver supports Java, Python, C++, and JavaScript.
- DSA test case constructors preserve their input, expected output, explanation, and sample status. Two Sum displays the same three sample cases used by its judge.
- DSA problems without examples or solutions show a clear unavailable message instead of an empty list or another problem's solution. JavaScript has a runnable general program template.
- DSA bookmarks and notes persist to the signed-in user's Firestore data. The bookmark list opens saved topics and problems.
- Settings apply the system, light, or dark theme, editor font size, autosaved drafts, default language, complexity visibility, and visualizer animation preference. Cache clearing, progress reset, and JSON export have working actions.
- Preview file loading supports both cache-file paths and `content://` URIs, reads UTF-8, and does not delete source files.
- Registration completes through Firebase Authentication even when the optional Firestore profile write fails, and the user's display name remains available through the Auth profile.
- DSA topic/problem lists keep their contents when adapters refresh; topic cards use a vertical layout, phone-sized screens use a single column, and the Learn action opens the topic's problem list.
- A code execution result is labeled as unjudged; only the Submit flow reports a judged result. DSA drafts reset to generated starters, and hints/explanations are selected for the active problem.

## Live emulator validation

The following flows were exercised in the signed-in QA session on the Pixel 10 Pro XL emulator:

- Home rendered after Firebase Authentication sign-in; the profile screen showed the signed-in account.
- Language detail, tutorial section navigation, and Python sample execution worked. The Python output included the expected greeting and numeric sequence.
- The quiz accepted an answer, advanced to the next question, and updated the score.
- DSA Practice listed 47 problems across 12 topics and opened the solver. Arrays displayed 15 problems after fixing the adapter refresh bug. The Learn action opens the topic correctly.
- Running the Two Sum Java sample produced `[0, 1]` and was labeled `Execution completed (not judged)`. Submitting it produced `ACCEPTED`, with all `3/3` bundled judge cases passed.
- Two Sum also passed `3/3` judge cases in Python, C++, and JavaScript. A Best Time to Buy and Sell Stock Java scaffold compiled and executed through the same non-Two-Sum runner.
- Web Builder workspace selection, disposable project creation, editor opening, preview rendering, and the sample button interaction worked.
- Web Builder and DSA settings opened and displayed their selected workspace and available preferences.

Firestore remains an external setup dependency. Firebase Authentication sign-in worked, but the emulator log reported that the Firestore API is not enabled for Firebase project `codedeeply-93112`. Cloud profile synchronization, bookmarks, DSA progress, and notes therefore could not be verified against Firestore; registration now proceeds without waiting indefinitely for that optional profile write.

## Follow-up areas

- The 47 catalog problems have local judge cases, but the case sets are intentionally small and do not replace a comprehensive hidden-test judge. Run each user's stdin; Submit compares standard output to bundled cases.
- Most catalog entries have an editable compile-ready scaffold rather than a complete reference solution. Add full walkthroughs and reference implementations over time.
- Notifications and reminders are not implemented; their settings control is disabled and the UI says so.
- Language tutorial and quiz completion progress is stored locally on the device. DSA progress, bookmarks, and notes are stored in Firestore.
- Validate the app on Android 15/16 devices, especially edge-to-edge layout and system bar insets with target SDK 36.
- Review Judge0 service availability, rate limits, and error behavior before release; cloud execution needs a network connection.
- Review storage and cleartext traffic declarations against actual runtime needs. The web workspace uses the Storage Access Framework.
- Enable and initialize Firestore for the configured Firebase project before validating cloud-backed profile, bookmark, note, and progress persistence.

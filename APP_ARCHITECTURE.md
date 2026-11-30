# CodeDeeply app guide

This guide explains where a beginner can find things in the app, how the main screens connect, and where to make common changes.

## How the app is organized

CodeDeeply is a native Android app. Most screen behavior is Java, and most screen layouts are Android XML.

| Folder or package | What belongs there |
| --- | --- |
| `app/src/main/java/com/example/codedeeply/auth` | Splash, sign in, and account creation |
| `.../home` | Home dashboard, language list, and language details |
| `.../tutorial` | Lesson content and lesson navigation |
| `.../quiz` | Quiz questions, answers, and result screen |
| `.../compiler` | General code editor and code execution |
| `.../dsa` | DSA topics, problem lists, practice, and visualizers |
| `.../dsa/execution` | DSA problem formats, starter code, judge cases, and local progress |
| `.../webbuilder` | Workspace setup, projects, file editor, and website preview |
| `.../navigation/AppNavigator.java` | Shared screen routes and the intent keys used between screens |
| `app/src/main/res/layout` | Screen and list-item XML layouts |
| `app/src/main/res/drawable` | Vector icons and shape backgrounds |
| `app/src/main/res/values` | Colors, dimensions, strings, and styles |

The Java activity usually owns the click handling and data for its screen. Its matching layout is named `activity_<screen>.xml`; reusable list rows are named `item_<thing>.xml`.

## Main navigation

The five main destinations are Home, DSA, Code, Quiz, and Projects. Home, DSA, and Projects share the same menu and use `AppNavigator.connectMainNavigation(...)` so the selected tab and back stack behave consistently. Profile and sign out are account actions in the toolbar, not extra navigation tabs.

```text
Splash
  ├── signed in ──> Home
  └── signed out ─> Login ──> Home

Home ──> DSA ──> Topic ──> Problem editor and judge
  ├──> Code ──> General compiler
  ├──> Quiz ──> Results
  └──> Projects ──> Workspace setup (first use) ──> Project list
                                                    └──> Project files ──> Editor / Preview
```

The Projects screen keeps Home underneath it. If workspace setup is opened from Settings, pressing Back keeps the current workspace and returns to Projects. After choosing a folder, setup returns to the existing Projects screen when one is already open.

## DSA flow and the one solver

Use `DSAHomeActivity` to browse topics. A topic opens `DSATopicActivity`, which lists its problems. Selecting a problem or its solution opens `DSASpecificCompilerActivity`.

That compiler is the only DSA screen that runs and judges code. `DsaProblemSpec` describes input/output and sample judge cases, `DsaStarterCode` builds editable programs, and `DsaProgressStore` saves local progress. The old `DSAProblemActivity`, `DSAProblemSolveActivity`, and `DSASolutionActivity` class names remain as small forwarding routes for older links; do not add a second editor or judge to them.

The current bundled catalog is a subset of the Striver A2Z course. It is not the full course or the full LeetCode catalog. The supported execution languages are Java, Python, C++, and JavaScript, and code execution needs the configured Judge0 service and a network connection.

## Where app data comes from

- Firebase Authentication handles sign in and account creation.
- Firestore is used for optional cloud profile/progress and user DSA bookmarks/notes. Cloud features need Firestore enabled and correctly configured.
- DSA problem descriptions, starter templates, and sample judge cases are bundled in the app so the practice list can open offline.
- DSA code drafts and local progress are stored on the device.
- Android's Storage Access Framework grants access to the folder the user selects for Projects. The app stores that folder URI and uses `DocumentFile` to manage project files.
- Judge0 runs general and DSA code remotely; SQL has an on-device SQLite runner, and web languages run in a WebView.

## Add a screen or feature

1. Add the Java activity under the package that owns the feature. Keep screen-specific click handling in that activity.
2. Add its layout as `res/layout/activity_<screen>.xml`. Use existing color and spacing resources instead of adding new hex colors or one-off dimensions.
3. Register the activity in `app/src/main/AndroidManifest.xml` if Android does not already know about it.
4. Add a route to `AppNavigator` when another screen needs to open it. Put intent extra names in `AppNavigator` so callers do not invent slightly different keys.
5. Link the route from the screen that owns the action. Reuse the shared bottom navigation for a main destination; do not add Profile as a sixth bottom tab.
6. For a DSA problem, add the catalog entry and its matching `DsaProblemSpec` and `DsaStarterCode` support. Keep it in the canonical problem editor so Run and Submit behave the same for every problem.
7. For a new icon, prefer a 24dp vector drawable that uses theme colors. For backgrounds, use a shape drawable and shared theme colors so dark mode remains readable.

## Useful places to start

- Change the main tabs or their back-stack behavior: `navigation/AppNavigator.java` and `res/menu/bottom_navigation.xml`.
- Change Home: `home/HomeActivity.java` and `res/layout/activity_home.xml`.
- Change DSA problem content: `dsa/data/StriverA2ZDatabase.java`, `dsa/execution/DsaProblemSpec.java`, and `dsa/execution/DsaStarterCode.java`.
- Change app colors for light/dark themes: `res/values/colors.xml` and `res/values-night/colors.xml`.
- Change app logo or launcher icon: `res/drawable-nodpi/codedeeply_brand_mark.png` and `res/mipmap-anydpi-v26/`.
- Build a debug APK on Windows: `gradlew.bat :app:assembleDebug`.

## Current limits

- The DSA judge compares the submitted program with the bundled cases. It is not a hidden-test service like LeetCode, so the sample case set does not catch every edge case.
- The full Striver A2Z catalog and worked reference solutions for every problem are not bundled yet.
- Cloud Firestore features depend on the Firebase project's Firestore API and security rules being enabled and configured.
- Code execution is network-dependent except for SQL and the WebView based web languages.

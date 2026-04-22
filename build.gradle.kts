// Top-level build file where you can add configuration options
// common to all sub-projects/modules.

plugins {
    // Android plugin (used in app module)
    alias(libs.plugins.android.application) apply false

    // Google services plugin (Firebase)
    alias(libs.plugins.google.services) apply false
}

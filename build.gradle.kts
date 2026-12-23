// Top-level build file（项目根目录的 build.gradle.kts，不是 app 里面那个）
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false // Lab 5：新增
    alias(libs.plugins.google.services) apply false // Project 2：Firebase
}

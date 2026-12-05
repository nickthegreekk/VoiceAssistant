// Top-level build file where you can add configuration options common to all subprojects/modules.

// Dependabot: AGP 9.5.x brings org.bouncycastle:bcprov-jdk18on 1.80.2 onto the build script's
// classpath (via com.android.tools.build:gradle-api / lint), and bcpkix-jdk18on 1.80.2 with it.
// Those versions are vulnerable to the Name Constraints bypass (bcprov, patched in 1.85) and a
// broken-algorithm issue (bcpkix, patched in 1.84). Force the patched versions for the build
// tooling; these are build-classpath dependencies only, nothing here reaches the app.
buildscript {
    configurations.classpath {
        resolutionStrategy.force(
            "org.bouncycastle:bcprov-jdk18on:1.85",
            "org.bouncycastle:bcpkix-jdk18on:1.85",
        )
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
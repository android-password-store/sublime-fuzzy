import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTargetWithHostTests
import org.jetbrains.kotlin.konan.target.HostManager

plugins {
  alias(libs.plugins.kotlinMultiplatform)
  alias(libs.plugins.kotlinxBenchmark)
  alias(libs.plugins.allopen)
}

fun KotlinNativeTargetWithHostTests.configureTarget() = binaries {
  executable { entryPoint = "main" }
}

allOpen { annotation("org.openjdk.jmh.annotations.State") }

benchmark {
  targets {
    register("js")
    register("jvm")
    if (providers.gradleProperty("enableNativeTargets").isPresent) {
      register("hostNative")
    }
  }
}

kotlin {
  jvm()
  js { nodejs() }
  if (providers.gradleProperty("enableNativeTargets").isPresent) {
    if (HostManager.hostIsLinux) linuxX64("hostNative") { configureTarget() }
    if (HostManager.hostIsMingw) mingwX64("hostNative") { configureTarget() }
    if (HostManager.hostIsMac) macosArm64("hostNative") { configureTarget() }
  }

  sourceSets["commonMain"].dependencies {
    implementation(project(":"))
    implementation(libs.kotlinx.benchmark.runtime)
  }

  jvmToolchain { languageVersion.set(JavaLanguageVersion.of(11)) }
}

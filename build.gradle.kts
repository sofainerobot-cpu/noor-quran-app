// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
}

gradle.buildFinished {
    val f = failure
    if (f != null) {
        var e: Throwable? = f
        while (e != null) {
            println("::error::BUILDFAIL " + (e.message ?: e.toString()).replace("\n", " | ").take(900))
            e = e.cause
        }
    }
}

gradle.taskGraph.whenReady {
    allTasks.forEach { t ->
        if (t.name in setOf("minifyDebugWithR8", "lintVitalDebug", "packageDebug", "assembleDebug", "compileDebugKotlin", "dexBuilderDebug", "mergeDexDebug", "shrinkDebugRes")) {
            t.doFirst { println("::notice::TASKSTART " + t.path) }
            t.doLast { println("::notice::TASKDONE " + t.path) }
        }
    }
}

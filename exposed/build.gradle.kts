import com.huanshankeji.cpnProject

plugins {
    id("jvm-conventions")
}

dependencies {
    api(cpnProject(project, ":core")) // for the `@ExperimentalApi` and `@Untested` annotations

    implementation(commonDependencies.exposed.core())
    implementation(commonDependencies.exposed.module("jdbc"))
    testImplementation(kotlin("test"))
}

plugins {
    `multiplatform-conventions`
}

kotlin {
    sourceSets.commonTest.dependencies {
        implementation(kotlin("test"))
    }
}

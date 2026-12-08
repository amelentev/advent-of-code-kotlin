plugins {
    kotlin("jvm") version "2.4.21"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.ksmt:ksmt-core:0.6.7")
    implementation("io.ksmt:ksmt-z3:0.6.7")
}

tasks {
    sourceSets {
        main {
            java.srcDirs("src")
        }
    }

    wrapper {
        gradleVersion = "9.9.3"
        distributionSha256Sum = "4f2135b741f272acc88c168a52202a0a63fceee0cd61ee753da79694cd2b1e4b"
    }
}

plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

repositories {
    mavenCentral()
}

dependencies {
    // grpc + protobuf
    implementation("com.google.protobuf:protobuf-java:4.33.1")
    implementation("com.google.protobuf:protobuf-kotlin:4.33.1")
    implementation("io.grpc:grpc-protobuf:1.77.0")
    implementation("io.grpc:grpc-core:1.77.0")
    implementation("io.grpc:grpc-stub:1.77.0")
    implementation("io.grpc:grpc-netty:1.77.0")
    implementation("io.grpc:grpc-kotlin-stub:1.5.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.10.2")

    // ktor
    implementation("io.ktor:ktor-server-core:3.3.3")
    implementation("io.ktor:ktor-server-netty:3.3.3")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

sourceSets {
    main {
        kotlin.srcDir("src/gen/kotlin")
        java.srcDir("src/gen/java")
    }
}

application {
    mainClass = "org.dndassistant.AppKt"
}
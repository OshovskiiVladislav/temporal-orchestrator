plugins {
    id("java")
    id("org.springframework.boot") version "3.4.5"
    id("io.spring.dependency-management") version "1.1.7"
    id("com.google.protobuf") version "0.9.4"
}

group = "com.bad.company.media.forge"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    // Spring
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("io.temporal:temporal-spring-boot-starter:1.30.1")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Other
    compileOnly("org.projectlombok:lombok")
    implementation("commons-io:commons-io:2.15.1")
    annotationProcessor("org.projectlombok:lombok")
    implementation("software.amazon.awssdk:s3:2.25.10")
    implementation("com.google.guava:guava:33.2.1-jre")
    implementation("net.logstash.logback:logstash-logback-encoder:7.4")

    // language model
    implementation("com.alphacephei:vosk:0.3.45")

    // Protobuf
    implementation ("com.google.protobuf:protobuf-java:3.25.1")
    implementation ("jakarta.annotation:jakarta.annotation-api:2.1.1")

    // Test
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:3.25.1"
    }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                java {}
            }
        }
    }
}

tasks.test {
    useJUnitPlatform()
}

sourceSets {
    main {
        java {
            srcDirs("build/generated/source/proto/main/java")
        }
    }
}

plugins {
    id("org.springframework.boot") version "3.2.2"
    id("io.spring.dependency-management") version "1.1.5"
    id("org.flywaydb.flyway") version "10.1.0"
    id("org.jetbrains.kotlin.jvm") version "1.9.23"
    id("org.jetbrains.kotlin.kapt") version "1.9.23"
    kotlin("plugin.spring") version "1.9.23"
}

repositories {
    mavenCentral()
}

group = "com.alps"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    // Spring Boot Starter Web
    implementation("org.springframework.boot:spring-boot-starter-web:3.2.2")

    // Spring Boot Starter Data JPA
    implementation("org.springframework.boot:spring-boot-starter-data-jpa:3.2.2")

    // PostgreSQL Driver
    implementation("org.postgresql:postgresql:42.7.3")

    // Spring Boot Starter Security
    implementation("org.springframework.boot:spring-boot-starter-security:3.2.2")

    // Spring Boot Starter Validation
    implementation("org.springframework.boot:spring-boot-starter-validation:3.2.2")

    // Flyway Database Migration
    implementation("org.flywaydb:flyway-core:10.1.0")
    implementation("org.flywaydb:flyway-database-postgresql:10.1.0")

    // Springdoc OpenAPI
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.5.0")

    // Jackson Kotlin Module (tùy chọn, nếu dùng Kotlin)
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.20.0")

    // Lombok (thông qua annotation processing)
    compileOnly("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")

    // JWT - manually implemented for Base Project, không có dependency bên ngoài

    // Spring Boot Test
    testImplementation("org.springframework.boot:spring-boot-starter-test:3.2.2") {
        exclude(group = "org.junit.vintage")
    }

    // Mockito
    testImplementation("org.mockito:mockito-core:5.12.0")

    // JUnit Jupiter
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")
}

// Kiểm tra
// Gradle sẽ tự động tìm và sử dụng JUnit 5 thông qua spring-boot-starter-test

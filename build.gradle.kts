import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.springframework.boot") version "3.4.2"
    id("io.spring.dependency-management") version "1.1.7"

    kotlin("jvm") version "1.9.21"
    kotlin("plugin.spring") version "1.9.21"
    kotlin("plugin.jpa") version "1.9.21"
}

group = "org.example"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

repositories {
    mavenCentral()
}

dependencies {

    /* ================= SPRING BOOT ================= */
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    implementation("org.springframework.boot:spring-boot-starter-security")

    /* ================= DATABASE ================= */
    runtimeOnly("org.postgresql:postgresql")

    /* ================= REDIS ================= */
    implementation("redis.clients:jedis:5.1.0")

    /* ================= HIBERNATE L2 CACHE (EhCache) ================= */
    implementation("org.hibernate.orm:hibernate-jcache:6.4.1.Final")
    implementation("org.ehcache:ehcache:3.10.8")
    implementation("javax.cache:cache-api:1.1.1")

    /* ================= JAXB (Required for EhCache XML config in Java 17+) ================= */
    implementation("javax.xml.bind:jaxb-api:2.3.1")
    implementation("org.glassfish.jaxb:jaxb-runtime:2.3.9")

    /* ================= JWT (Authentication) ================= */
    implementation("io.jsonwebtoken:jjwt-api:0.12.5")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.5")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.5")

    /* ================= KOTLIN ================= */
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    /* ================= JACKSON JSR310 (Java 8 Date/Time Support) ================= */
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")

    /* ================= SWAGGER / OPENAPI ================= */
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.7.0")

    /* ================= ENVIRONMENT VARIABLES (.env support) ================= */
    implementation("me.paulschwarz:spring-dotenv:4.0.0")

    /* ================= DEV TOOLS ================= */
    developmentOnly("org.springframework.boot:spring-boot-devtools")

    /* ================= TESTING ================= */
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.mockk:mockk:1.13.8")
    testImplementation("com.ninja-squad:springmockk:4.0.2")
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        freeCompilerArgs.add("-Xjsr305=strict")
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

/* ================= JPA OPEN CLASSES ================= */
allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.MappedSuperclass")
    annotation("jakarta.persistence.Embeddable")
}

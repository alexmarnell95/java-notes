plugins {
    id("java-notes.java-conventions")
}

dependencies {
    // Spring Boot's BOM pins a tested set of versions for Spring and many other libraries (JUnit,
    // Mockito, Log4j, SLF4J, Jackson, Netty), so those dependencies below don't need version numbers.
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.0"))
    // Chronicle's BOM keeps its libraries on matching versions.
    implementation(platform("net.openhft:chronicle-bom:2026.31"))

    // junit + mockito: the answers are tests, but they live in src/main (like every other topic)
    // and each has a main() that runs it, so these are normal dependencies instead of test ones.
    implementation("org.junit.jupiter:junit-jupiter")
    implementation("org.junit.platform:junit-platform-launcher")
    implementation("org.mockito:mockito-core")
    implementation("org.mockito:mockito-junit-jupiter")

    // log4j: the Log4j 2 API and implementation, plus SLF4J routed into Log4j
    implementation("org.apache.logging.log4j:log4j-api")
    implementation("org.apache.logging.log4j:log4j-core")
    implementation("org.slf4j:slf4j-api")
    implementation("org.apache.logging.log4j:log4j-slf4j2-impl")

    // jackson (Jackson 3: package tools.jackson)
    implementation("tools.jackson.core:jackson-databind")

    // spring: the plain jars rather than spring-boot-starter, which would also bring in Logback and a
    // Log4j-to-SLF4J bridge that clash with the log4j topic.
    implementation("org.springframework:spring-context")
    implementation("org.springframework.boot:spring-boot")
    implementation("org.springframework.boot:spring-boot-autoconfigure")
    implementation("jakarta.annotation:jakarta.annotation-api") // @PostConstruct / @PreDestroy

    // jmh: the annotation processor generates the benchmark code at compile time
    implementation("org.openjdk.jmh:jmh-core:1.37")
    annotationProcessor("org.openjdk.jmh:jmh-generator-annprocess:1.37")

    // Low-latency libraries
    implementation("org.hdrhistogram:HdrHistogram:2.2.2")
    implementation("org.agrona:agrona:2.7.2")
    implementation("com.lmax:disruptor:4.0.0")
    implementation("net.openhft:chronicle-queue")
    implementation("net.openhft:chronicle-map")
    implementation("uk.co.real-logic:sbe-tool:1.42.1")
    implementation("io.aeron:aeron-all:1.54.4")
    implementation("io.netty:netty-all")
}

tasks.withType<JavaCompile>().configureEach {
    // Keep constructor/method parameter names in the class files: Spring uses them to bind
    // @ConfigurationProperties records and to match beans by parameter name. (Spring Boot's
    // Gradle plugin turns this on automatically; we add it by hand because we don't use that plugin.)
    options.compilerArgs.add("-parameters")
    // JMH adds an annotation processor; stop -Xlint warning that it ignores all the other annotations
    options.compilerArgs.add("-Xlint:-processing")
}

// sbe: generate Java encoders/decoders from the XML schemas in src/main/resources/sbe, before compiling.
// SbeTool reads each schema and writes flyweight classes into build/generated/sources/sbe, which is
// added to the main source set below (so the generated classes are compiled with everything else).
val sbeSchemaDir = layout.projectDirectory.dir("src/main/resources/sbe")
val sbeOutputDir = layout.buildDirectory.dir("generated/sources/sbe")
val generateSbe = tasks.register<JavaExec>("generateSbe") {
    description = "Generates Java code from the SBE schemas in src/main/resources/sbe."
    group = "build"
    inputs.dir(sbeSchemaDir)
    outputs.dir(sbeOutputDir)
    classpath = configurations.runtimeClasspath.get()
    mainClass = "uk.co.real_logic.sbe.SbeTool"
    jvmArgs("--add-exports=java.base/jdk.internal.misc=ALL-UNNAMED")   // SBE uses Agrona
    systemProperty("sbe.output.dir", sbeOutputDir.get().asFile.path)
    systemProperty("sbe.target.language", "Java")
    systemProperty("sbe.validation.stop.on.error", "true")
    args(sbeSchemaDir.asFileTree.matching { include("*.xml") }.files.sorted().map { it.path })
}
sourceSets.main {
    java.srcDir(generateSbe)        // a task as a source dir: its output is compiled, and it runs first
}

// This module targets Java 21 (the LTS version used in practice), so its code avoids newer features.
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

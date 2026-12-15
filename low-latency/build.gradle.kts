plugins {
    id("java-notes.java-conventions")
}

dependencies {
    // Measuring tools used by the answers: percentiles (latency topics), benchmarks (small effects such
    // as cache layout or inlining), and object layout (to see padding and field order for false sharing).
    implementation("org.hdrhistogram:HdrHistogram:2.2.2")
    implementation("org.openjdk.jmh:jmh-core:1.37")
    annotationProcessor("org.openjdk.jmh:jmh-generator-annprocess:1.37")
    implementation("org.openjdk.jol:jol-core:0.17")
}

tasks.withType<JavaCompile>().configureEach {
    // JMH adds an annotation processor; stop -Xlint warning that it ignores all the other annotations
    options.compilerArgs.add("-Xlint:-processing")
    // lets falsesharing use @jdk.internal.vm.annotation.Contended (it also needs -XX:-RestrictContended at run time)
    options.compilerArgs.add("--add-exports=java.base/jdk.internal.vm.annotation=ALL-UNNAMED")
}

// This module targets Java 21 (the LTS version used in practice), so its code avoids newer features.
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

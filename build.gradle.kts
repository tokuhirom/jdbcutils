plugins {
    `java-library`
    id("com.vanniktech.maven.publish") version "0.37.0"
}

group = "me.geso"
// Release builds get the version from the GitHub release tag (see .github/workflows/release.yml).
version = System.getenv("LIB_VERSION") ?: "0.0.0-SNAPSHOT"
description = "Tiny utility library for JDBC"

repositories {
    mavenCentral()
}

dependencies {
    // Lombok is only needed at compile time.
    compileOnly("org.projectlombok:lombok:1.18.48")
    annotationProcessor("org.projectlombok:lombok:1.18.48")
    testCompileOnly("org.projectlombok:lombok:1.18.48")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.48")

    // Kept as a compile-scope dependency, as in the old Maven POM.
    api("org.slf4j:slf4j-api:1.7.36")

    testImplementation("junit:junit:4.13.2")
    testImplementation("com.mysql:mysql-connector-j:26.10.0")
    testImplementation("org.slf4j:slf4j-simple:1.7.36")
}

// The library still targets Java 8 bytecode so existing users are not cut off.
// Gradle itself needs JDK 17+ to run; javac's --release flag produces Java 8 class files.
tasks.withType<JavaCompile>().configureEach {
    options.release = 8
    options.encoding = "UTF-8"
    // The Maven build compiled with -parameters; keep it.
    options.compilerArgs.addAll(listOf("-parameters", "-Xlint:all", "-Xlint:-options", "-Xlint:-processing"))
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
}

// CI runs the tests on each LTS JDK. Pass -PtestJavaVersion=8 (etc.) to run them on that JDK
// through a Gradle toolchain instead of the JDK running Gradle.
val testJavaVersion = providers.gradleProperty("testJavaVersion")

tasks.test {
    if (testJavaVersion.isPresent) {
        javaLauncher = javaToolchains.launcherFor {
            languageVersion = JavaLanguageVersion.of(testJavaVersion.get())
        }
    }
    // The tests need a MySQL server. Override the connection with -Dtest.dburl etc.
    listOf("test.dburl", "test.dbuser", "test.dbpassword").forEach { key ->
        System.getProperty(key)?.let { systemProperty(key, it) }
    }
}

mavenPublishing {
    publishToMavenCentral(automaticRelease = true)
    signAllPublications()

    coordinates("me.geso", "jdbcutils", version.toString())

    pom {
        name = "jdbcutils"
        description = project.description
        url = "https://github.com/tokuhirom/jdbcutils"
        licenses {
            license {
                name = "MIT License"
                url = "https://opensource.org/licenses/MIT"
            }
        }
        developers {
            developer {
                id = "tokuhirom"
                name = "Tokuhiro Matsuno"
                email = "tokuhirom@gmail.com"
            }
        }
        scm {
            url = "https://github.com/tokuhirom/jdbcutils"
            connection = "scm:git:https://github.com/tokuhirom/jdbcutils.git"
            developerConnection = "scm:git:ssh://git@github.com/tokuhirom/jdbcutils.git"
        }
    }
}

plugins {
    id("java")
}

group = "com.unibo.diottanax"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    // Source: https://mvnrepository.com/artifact/io.vertx/vertx-dependencies
    implementation(platform("io.vertx:vertx-dependencies:5.2.5"))
    implementation("io.vertx:vertx-core")
    // Source: https://mvnrepository.com/artifact/io.reactivex.rxjava3/rxjava
    implementation("io.reactivex.rxjava3:rxjava:3.1.12")
}

tasks.test {
    useJUnitPlatform()
}

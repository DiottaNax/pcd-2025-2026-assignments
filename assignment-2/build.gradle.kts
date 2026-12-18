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
    implementation("io.vertx:vertx-core")
    implementation("io.vertx:vertx-web")
    implementation("io.reactivex:rxjava:1.3.8")
}

tasks.test {
    useJUnitPlatform()
}

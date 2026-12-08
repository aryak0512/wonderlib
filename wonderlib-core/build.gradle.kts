plugins {
    id("java")
    id("maven-publish")
}

group = "com.aryak.wonderlib"
version = "1.1-SNAPSHOT"

repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    // CustomConfigurator loads the shared XML configuration via Logback's API.
    implementation("ch.qos.logback:logback-classic:1.5.38")
    runtimeOnly("net.logstash.logback:logstash-logback-encoder:9.0")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = "wonderlib-core"
            from(components["java"])
        }
    }
}
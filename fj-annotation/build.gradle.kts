plugins {
  `java-library`
  jacoco
  id("fj")
  id("fj-publish")
}

description = "Base annotations of fj, supporting static analyses and providing part of JSR-305."
val publishType by extra { "jar" }

dependencies {
  //implementation(platform(project(":fj-dependencies")))
  //implementation("com.google.code.findbugs:jsr305")
  api(project(":fj-jsr305"))
  testImplementation(platform(project(":fj-dependencies")))
  testImplementation("org.junit.jupiter:junit-jupiter-api")
  testImplementation("org.junit.jupiter:junit-jupiter-params")
  testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

val javaVersionFrom = project.property("javaLangVersionFrom") as JavaLanguageVersion
val javaVersionTo = project.property("javaLangVersionTo") as JavaLanguageVersion

java {
  withJavadocJar()
  withSourcesJar()
  toolchain {
    languageVersion = javaVersionFrom
  }
}

tasks.test {
  include("**/*Test.class", "**/*TestKt.class")
  useJUnitPlatform()
  reports {
    html.required = false
  }
  javaLauncher = javaToolchains.launcherFor {
    languageVersion = javaVersionFrom
  }
}

tasks.named<Javadoc>("javadoc") {
  val ops = options as StandardJavadocDocletOptions
  ops.encoding = "UTF-8"
  ops.locale = "en-us"
  ops.charSet = "UTF-8"
  ops.docEncoding = "UTF-8"
  ops.jFlags("-Duser.language=en", "-Duser.country=US")
  ops.addStringOption("Xdoclint:none", "-quiet")
  javadocTool = javaToolchains.javadocToolFor {
    languageVersion = javaVersionTo
  }
}

jacoco {
  val jacocoToolVersion: String by project
  toolVersion = jacocoToolVersion
}

tasks.jacocoTestReport {
  dependsOn(tasks.test)
  reports {
    html.required = false
    xml.required = false
    csv.required = false
  }
}

tasks.named<Jar>("jar") {
  manifest {
    attributes("Implementation-Version" to rootProject.version)
  }
}
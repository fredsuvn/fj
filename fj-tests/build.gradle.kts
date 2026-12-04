plugins {
  `java-library`
  id("me.champeau.jmh")
  id("fj")
}

description = "Tests and benchmarks for fj."

dependencies {
  annotationProcessor(platform(project(":fj-dependencies")))
  annotationProcessor("org.projectlombok:lombok")

  implementation("org.springframework.boot:spring-boot-starter")
  implementation("com.alibaba.fastjson2:fastjson2")

  implementation(platform(project(":fj-dependencies")))
  implementation(project(":fj-annotation"))
  implementation(project(":fj-core"))
  implementation(project(":fj-internal"))

  //implementation("cglib:cglib")

  jmh(platform(project(":fj-dependencies")))
  jmh(project(":fj-annotation"))
  jmh(project(":fj-core"))
  jmh(project(":fj-internal"))
  jmh("org.openjdk.jmh:jmh-generator-annprocess")

  //testImplementation(platform(project(":fj-dependencies")))
  //testImplementation(project(":fj-internal"))
}

sourceSets {
  val jmh = getByName("jmh")
  main {
    java {
      srcDirs += jmh.java
    }
  }
  test {
    compileClasspath += jmh.output
    runtimeClasspath += jmh.output
  }
  create("samples") {
    java.srcDir("src/samples/java")
    resources.srcDir("src/samples/resources")
  }
}

val samplesImplementation by configurations.getting {
  extendsFrom(configurations.implementation.get())
}

dependencies {
  // samples
  samplesImplementation(platform(project(":fj-dependencies")))
  samplesImplementation(project(":fj-annotation"))
  samplesImplementation(project(":fj-core"))
  samplesImplementation(project(":fj-internal"))
}

jmh {
  resultFormat = "json"
  includeTests = false

  includes = listOf(
    //"internal.benchmark.(CopyPropertiesJmh|CopyPropertiesWithAnnotationsJmh)"
    //"internal.benchmark.CopyPropertiesJmh"
    //"internal.benchmark.CopyPropertiesWithAnnotationsJmh"
    //"internal.benchmark.AspectJmh"
    //"internal.benchmark.TcpServerJmh"
    //"internal.benchmark.JsonParseJmh"
    //"internal.benchmark.BytesBuilderJmh"
    //"internal.benchmark.CharsBuilderJmh"
    "internal.benchmark.BytesBuilderJmh"
  )
}

tasks.test {
  include("**/*Test.class", "**/*TestKt.class")
  useJUnitPlatform()
  failOnNoDiscoveredTests = false
  reports {
    html.required = false
  }
}
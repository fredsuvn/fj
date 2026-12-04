import space.sunqian.fj.build.gradle.FjBuildLogger

apply(plugin = "fj.build.fjLogger")

project.repositories {
  mavenLocal()
  maven {
    val xMavenRepo: String by project
    url = uri(xMavenRepo)
  }
  mavenCentral()
  //jcenter()
}

val fjLogger: FjBuildLogger by project
fjLogger.info(
  "hello, ${project.name}! " +
    "[${System.getProperty("java.vm.name")}: ${System.getProperty("java.vm.version")}] " +
    "[gradle: ${gradle.gradleVersion}]"
)

val javaVersionFrom: String by project
val javaVersionTo: String by project
val javaLangVersionFrom: JavaLanguageVersion by extra {
  JavaLanguageVersion.of(javaVersionFrom)
}
val javaLangVersionTo: JavaLanguageVersion by extra {
  JavaLanguageVersion.of(javaVersionTo)
}
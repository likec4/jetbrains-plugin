dependencies {
    intellijPlatform {
        intellijIdea(providers.gradleProperty("platformVersion"))
        bundledPlugin("com.intellij.mcpServer")
        bundledModule("intellij.mcpserver.skills")
    }
}

// The composed JAR name must match the content module name declared in the parent plugin.xml.
tasks.named<org.jetbrains.intellij.platform.gradle.tasks.ComposedJarTask>("composedJar") {
    archiveBaseName.set("likec4.plugin.skills")
    archiveVersion.set("")
}

package me.felek.phoenix.gradle

import me.felek.fenix.compiler.Compiler
import me.felek.fenix.compiler.PhoenixCompiler
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.SkipWhenEmpty
import org.gradle.api.tasks.TaskAction
import java.net.URL
import java.net.URLClassLoader
import java.nio.file.Files

/**
 * @className: CompilePhoenixTask
 * @author: Felek
 * @date: 12/15/26 8:02 PM
 */

abstract class CompilePhoenixTask : DefaultTask() {
    @get:InputFile
    @get:SkipWhenEmpty
    abstract val sourceFiles: ConfigurableFileCollection

    @get:Classpath
    abstract val classpath: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun compile() {
        val output = outputDirectory.get().asFile.toPath()
        val urls: MutableList<URL> = mutableListOf();

        for (path in classpath.files) {
            urls.add(path.toURI().toURL())
        }

        URLClassLoader(urls.toTypedArray(), javaClass.classLoader).use { loader ->
            for (file in sourceFiles.files) {
                val code = Files.readString(file.toPath())
                val result = PhoenixCompiler.compile(code, file.nameWithoutExtension, file.path, loader)

                if (result.errors.isNotEmpty()) {
                    for (err in result.errors) {
                        logger.error(err)
                    }
                    throw GradleException("Compilation failed!")
                }

                for ((name, bytes) in result.classes) {
                    val target = output.resolve("$name.class")
                    Files.createDirectories(target.parent)
                    Files.write(target, bytes)
                }
            }
        }
    }
}
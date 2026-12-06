package io.github.tulipltt.tulip.report

import org.asciidoctor.Asciidoctor
import org.asciidoctor.Attributes
import org.asciidoctor.Options
import org.asciidoctor.SafeMode
import java.io.File

/**
 * Handles AsciiDoc generation and conversion for Tulip reports.
 */
object ReportAdoc {
    /**
     * Generates an AsciiDoc summary report.
     */
    fun generateAsciiDoc(reportData: ReportData): String {
        val adoc = StringBuilder()
        adoc.appendLine("= Benchmark Configuration Report")
        adoc.appendLine(":toc: left")
        adoc.appendLine()
        adoc.appendLine("== Metadata")
        adoc.appendLine()
        adoc.appendLine("* *Version*: ${reportData.version}")
        adoc.appendLine("* *Timestamp*: ${reportData.timestamp}")
        adoc.appendLine()

        adoc.appendLine("== Actions")
        adoc.appendLine()
        val actions = reportData.config.actions
        adoc.append("""
            [cols="1,2"]
            |===
            | Description | ${actions.description}
            | User Class  | ${actions.userClass}
            | Output File | ${actions.jsonFilename}
            | Report File | ${actions.htmlFilename}
            |===
            """.trimIndent())
        adoc.appendLine()
        adoc.appendLine()

        adoc.appendLine("=== User Parameters")
        adoc.appendLine()
        adoc.append("""
            [cols="1,2"]
            |===
            """.trimIndent())
        adoc.append("\n")
        for ([val k, val v] in actions.userParams) {
            adoc.appendLine("| $k | $v")
        }
        adoc.appendLine("|===")
        adoc.appendLine()

        adoc.append("== Benchmarks\n\n")
        for ([val name, val config] in reportData.config.benchmarks) {
            adoc.appendLine("=== $name")
            adoc.appendLine()
            adoc.appendLine("* *Enabled*: ${config.enabled}")
            adoc.appendLine("* *APS Rate*: ${config.throughputRate}")
            adoc.appendLine("* *Workflow*: ${config.workflow}")
            adoc.appendLine()
        }

        return adoc.toString()
    }

    fun convertAdocToHtml(adocPath: String) {
        val asciidoctor = Asciidoctor.Factory.create()
        val cssUrl =
            "https://raw.githubusercontent.com/tulipltt/Tulip/" +
                "refs/heads/main/docs/css/adoc-foundation.css"
        val attributes =
            Attributes.builder()
                .attribute("linkcss", false)
                .attribute("data-uri", true)
                .attribute("allow-uri-read", true)
                .attribute("stylesheet", cssUrl)
                .build()

        try {
            asciidoctor.requireLibrary("asciidoctor-diagram")
        } catch (ignore: Exception) {
            // Diagram support is optional
        }

        asciidoctor.convertFile(
            File(adocPath),
            Options.builder()
                .toFile(true)
                .attributes(attributes)
                .safe(SafeMode.UNSAFE)
                .build(),
        )
        asciidoctor.shutdown()
    }
}

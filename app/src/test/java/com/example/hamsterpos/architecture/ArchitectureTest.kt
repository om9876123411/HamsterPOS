package com.example.hamsterpos.architecture

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// กฎโครงสร้าง ถ้าเทสต์ไม่ผ่านให้แก้โค้ด ห้ามแก้กฎ (ดู AGENTS.md)
class ArchitectureTest {
    private val root = File("src/main/java/com/example/hamsterpos")
    private val sources = root.walk().filter { it.extension == "kt" }.toList()
    private val comments = Regex("/\\*.*?\\*/|(?<!:)//[^\n]*", RegexOption.DOT_MATCHES_ALL)

    private fun path(file: File) = file.relativeTo(root).invariantSeparatorsPath

    private fun violations(filter: (String) -> Boolean, pattern: Regex): List<String> =
        sources.filter { filter(path(it)) }
            .filter { pattern.containsMatchIn(it.readText().replace(comments, "")) }
            .map(::path)

    private fun assertNone(found: List<String>) = assertEquals(emptyList<String>(), found)

    @Test fun findsSources() = assertTrue(sources.size > 30)

    @Test fun domainIsPureKotlin() = assertNone(
        violations({ it.startsWith("domain/") },
            Regex("import (android|androidx|com\\.example\\.hamsterpos\\.(ui|services|data\\.(?!model)))"))
    )

    @Test fun uiDoesNotTouchDatabase() = assertNone(
        violations({ it.startsWith("ui/") }, Regex("data\\.dao|AppDatabase"))
    )

    @Test fun viewModelsDoNotHoldContext() = assertNone(
        violations({ it.endsWith("ViewModel.kt") }, Regex("android\\.content\\.Context"))
    )

    @Test fun noThaiTextInUiCode() = assertNone(
        violations({ it.startsWith("ui/") }, Regex("\"[^\"\n]*[ก-๙][^\"\n]*\""))
    )

    @Test fun noDestructiveMigration() = assertNone(
        violations({ true }, Regex("fallbackToDestructiveMigration"))
    )

    @Test fun filesAreSmall() = assertNone(
        sources.filter { it.readLines().size > 150 }.map(::path)
    )
}

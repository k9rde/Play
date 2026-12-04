package com.example

import com.example.data.SalfahCatalog
import com.example.model.CustomCategoryData
import com.example.ui.components.QrMatrixGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun salfahCatalogHasCompleteBilingualPacks() {
        assertTrue(SalfahCatalog.builtInCategories.size >= 13)
        SalfahCatalog.builtInCategories.forEach { cat ->
            assertTrue("Pack ${cat.id} needs >= 8 words", cat.words.size >= 8)
            assertEquals("Pack ${cat.id} En word count mismatch", cat.words.size, cat.wordsEn.size)
            assertTrue("Pack ${cat.id} needs question starters", cat.questionStarters.isNotEmpty())
            assertTrue("Pack ${cat.id} needs En question starters", cat.questionStartersEn.isNotEmpty())
            assertTrue(cat.insiderAnswerPrompt.isNotBlank())
            assertTrue(cat.insiderAnswerPromptEn.isNotBlank())
            assertTrue(cat.outsiderAnswerPrompt.isNotBlank())
            assertTrue(cat.outsiderAnswerPromptEn.isNotBlank())
        }
    }

    @Test
    fun customPackConversionPreservesWordsAndMinimums() {
        val custom = CustomCategoryData(
            id = "custom_test",
            title = "الأفلام",
            words = listOf("تيتانيك", "إنسبشن", "إنترستيلر", "أفاتار"),
        )
        val cat = SalfahCatalog.toCategory(custom)
        assertEquals("الأفلام", cat.titleAr)
        assertEquals(4, cat.words.size)
        assertEquals(4, cat.wordsEn.size)
        assertTrue(cat.isCustom)
    }

    @Test
    fun qrMatrixGeneratorProducesValidFinderPatterns() {
        val matrix = QrMatrixGenerator.encode("https://k9rde.github.io/Play/?room=2YG6")
        assertTrue(matrix.size >= 25)
        assertEquals(matrix.size, matrix[0].size)
        // Top-left 7x7 finder corners must all be black
        assertTrue(matrix[0][0])
        assertTrue(matrix[0][6])
        assertTrue(matrix[6][0])
        assertTrue(matrix[6][6])
        assertTrue(matrix[3][3])
    }
}

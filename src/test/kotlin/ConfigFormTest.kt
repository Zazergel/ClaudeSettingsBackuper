package ui

import app.JsonNode
import app.parseJson
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ConfigFormTest {

    @Test
    fun envIsTheFirstFieldOfUiMode() {
        // требование: переменные окружения — самый верх UI-режима
        assertEquals(listOf("env"), formFields.first().path)
    }

    @Test
    fun secretEnvKeysAreDetected() {
        assertTrue(isSecretEnvKey("ANTHROPIC_AUTH_TOKEN"))
        assertFalse(isSecretEnvKey("ANTHROPIC_BASE_URL"))
        assertFalse(isSecretEnvKey("SOME_TOKEN"))
    }

    private fun treeOf(json: String): JsonNode.Obj = parseJson(json).root as JsonNode.Obj

    @Test
    fun modelOptionsBuiltFromEnvInOpusSonnetHaikuOrder() {
        assertEquals(
            listOf("opus-x" to "opus", "sonnet-y" to "sonnet", "haiku-z" to "haiku"),
            modelOptions(treeOf("""{"env":{"ANTHROPIC_DEFAULT_OPUS_MODEL":"opus-x","ANTHROPIC_DEFAULT_SONNET_MODEL":"sonnet-y","ANTHROPIC_DEFAULT_HAIKU_MODEL":"haiku-z"}}""")),
        )
    }

    @Test
    fun modelOptionsSkipMissingNonStringAndEmptyValues() {
        // частичный env, отсутствие env, не-строка и пустое значение — все молча пропускаются
        assertEquals(listOf("haiku-z" to "haiku"), modelOptions(treeOf("""{"env":{"ANTHROPIC_DEFAULT_HAIKU_MODEL":"haiku-z"}}""")))
        assertEquals(emptyList(), modelOptions(treeOf("""{"model":"custom"}""")))
        assertEquals(emptyList(), modelOptions(treeOf("""{"env":{"ANTHROPIC_DEFAULT_OPUS_MODEL":123,"ANTHROPIC_DEFAULT_SONNET_MODEL":""}}""")))
    }
}

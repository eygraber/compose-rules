// Copyright 2023 Nacho Lopez
// SPDX-License-Identifier: Apache-2.0
package io.nlopez.compose.rules

import dev.detekt.api.Config
import io.nlopez.compose.core.ComposeKtConfig

/**
 * Manages the configuration for detekt rules. Results will be memoized, as config shouldn't be changing during the
 * lifetime of a rule.
 */
internal class DetektComposeKtConfig(private val config: Config) : ComposeKtConfig {
    private val cache = mutableMapOf<String, Any?>()

    @Suppress("UNCHECKED_CAST")
    private fun <T : Any> valueOrPut(key: String, value: () -> T?): T? = cache.getOrPut(key) { value() } as? T

    override fun getInt(key: String, default: Int): Int =
        valueOrPut(key) { config.valueOrNull(key, Int::class) } ?: default

    override fun getString(key: String, default: String?): String? =
        valueOrPut(key) { config.valueOrNull(key, String::class) ?: default }

    override fun getList(key: String, default: List<String>): List<String> =
        valueOrPut(key) {
            when (val value = config.valueOrNull(key, Any::class)) {
                is List<*> -> value.map { it.toString() }
                is String -> value.split(',', ';').map { it.trim() }.filter { it.isNotEmpty() }
                else -> null
            } ?: default
        } ?: default

    override fun getSet(key: String, default: Set<String>): Set<String> =
        valueOrPut(key) { getList(key, default.toList()).toSet() } ?: default

    override fun getBoolean(key: String, default: Boolean): Boolean =
        valueOrPut(key) { config.valueOrNull(key, Boolean::class) } ?: default
}

package net.minepact.supernova.api.database.json

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue

object JsonUtil {
    val mapper: ObjectMapper = jacksonObjectMapper().configure(
        DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
        false
    )

    fun toJson(value: Any?): String? {
        if (value == null) return null
        return mapper.writeValueAsString(value)
    }
    inline fun <reified T> fromJson(json: String?): T? {
        if (json == null) return null
        return mapper.readValue(json)
    }
}


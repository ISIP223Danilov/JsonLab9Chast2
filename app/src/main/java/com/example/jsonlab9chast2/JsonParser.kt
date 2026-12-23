package com.example.jsonlab9chast2

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException

class JsonParser {

    private val gson = Gson()

    fun parse(jsonText: String): Result<EmployeeResponse> {
        return try {
            val response = gson.fromJson(jsonText, EmployeeResponse::class.java)
            if (response == null) {
                Result.failure(IllegalArgumentException("Пустой или null JSON"))
            } else {
                val safe = response.copy(employees = response.employees ?: emptyList())
                Result.success(safe)
            }
        } catch (e: JsonSyntaxException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun toPrettyJson(response: EmployeeResponse): String {
        return gson.newBuilder()
            .setPrettyPrinting()
            .create()
            .toJson(response)
    }
}
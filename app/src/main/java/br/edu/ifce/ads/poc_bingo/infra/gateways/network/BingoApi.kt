package br.edu.ifce.ads.poc_bingo.infra.gateways.network

import br.edu.ifce.ads.poc_bingo.domain.BingoSheet
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class BingoApi(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build(),
) {

    fun createGame(baseUrl: String): String {
        val response = call(
            Request.Builder()
                .url(baseUrl.endpoint("/api/v1/games"))
                .post("{}".toRequestBody(JSON))
                .build(),
        )
        return JSONObject(response).getString("gameId")
    }

    fun createSheet(baseUrl: String, gameId: String): BingoSheet {
        val body = JSONObject().put("gameId", gameId).toString()
        val response = call(
            Request.Builder()
                .url(baseUrl.endpoint("/api/v1/sheets"))
                .post(body.toRequestBody(JSON))
                .build(),
        )
        val json = JSONObject(response)
        return BingoSheet(
            listB = json.intList("listB"),
            listI = json.intList("listI"),
            listN = json.intList("listN"),
            listG = json.intList("listG"),
            listO = json.intList("listO"),
            hash = json.getString("hash"),
        )
    }

    fun drawNumber(baseUrl: String, gameId: String) {
        val body = JSONObject().put("gameId", gameId).toString()
        call(
            Request.Builder()
                .url(baseUrl.endpoint("/api/v1/games"))
                .patch(body.toRequestBody(JSON))
                .build(),
        )
    }

    private fun call(request: Request): String {
        client.newCall(request).execute().use { response ->
            val raw = response.body.string()
            if (!response.isSuccessful) {
                throw IllegalStateException(errorMessage(response.code, raw))
            }
            return raw
        }
    }

    private fun errorMessage(code: Int, raw: String): String {
        val message = runCatching { JSONObject(raw).optString("message") }.getOrNull()
        if (!message.isNullOrBlank()) return message
        if (raw.isNotBlank()) return raw.take(180)
        return "A API respondeu com erro $code."
    }

    private fun String.endpoint(path: String): String {
        val root = trim().trimEnd('/')
        require(root.startsWith("http://") || root.startsWith("https://")) {
            "Informe o endereço completo da API, começando com http://."
        }
        return root + path
    }

    private fun JSONObject.intList(name: String): List<Int> {
        val array = getJSONArray(name)
        return List(array.length()) { array.getInt(it) }
    }

    private companion object {
        val JSON = "application/json".toMediaType()
    }
}

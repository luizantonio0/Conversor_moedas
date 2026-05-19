package com.example.conversor_moedas
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
class HttpClientConversor {
    val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
            })
        }
    }

    suspend fun fetchExchangeRates(moedas: String): Map<String, CotacaoDTO> {
        val url = "https://economia.awesomeapi.com.br/json/last/$moedas"
        return client.get(url).body()
    }
}
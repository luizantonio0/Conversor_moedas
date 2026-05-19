package com.example.conversor_moedas

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CotacaoDTO(
    val code: String,
    val codein: String,
    val name: String,
    val high: String,
    val low: String,
    val varBid: String,
    val pctChange: String,
    val bid: String,
    val ask: String,
    val timestamp: String,
    @SerialName("create_date") val createDate: String
)
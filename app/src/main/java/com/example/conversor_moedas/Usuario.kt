package com.example.conversor_moedas


class Usuario {
    companion object{
        var valorDolar: Double = 50_000.0
        var valorReal: Double = 100_000.0
        var valorBtc: Double = 0.5

        fun venderMoeda(valor: Double, moeda: Moedas){
            when(moeda){
                Moedas.BRL -> valorReal -= valor
                Moedas.USD -> valorDolar -= valor
                Moedas.BTC -> valorBtc -= valor
            }
        }

        fun comprarMoeda(valor: Double, moeda: Moedas){
            when(moeda){
                Moedas.BRL -> valorReal += valor
                Moedas.USD -> valorDolar += valor
                Moedas.BTC -> valorBtc += valor
            }
        }
    }
}
package com.example.conversor_moedas

class ConversorMoedas{
    fun converterValores(valor: Double, moedaOrigem: Moedas, moedaDestino: Moedas ): Double {
        return 0.0
    }
    fun formatarValor(valor: Double, moeda: Moedas): String {

        val builder = moeda.sigla + " "

        return builder + when (moeda){
            Moedas.BTC -> "%.6f".format( valor)
            else -> "%.2f".format( valor)
        }
    }
}

class ValidadorSaldo {
    fun validar(saldo: Double, valor: Double ): Boolean {
        return saldo > valor
    }
}


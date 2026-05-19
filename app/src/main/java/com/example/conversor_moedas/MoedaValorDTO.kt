package com.example.conversor_moedas

class MoedaValorDTO {
    val tipo: Moedas
    val valor: Double

    constructor(tipo: Moedas, CotacaoDto: CotacaoDTO) {
        this.tipo = tipo
        this.valor = CotacaoDto.bid.toDouble()
    }
}
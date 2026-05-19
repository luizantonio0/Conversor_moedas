package com.example.conversor_moedas

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.enums.enumEntries

class Conversor : AppCompatActivity() {

    val conversor = ConversorMoedas()
    val client = HttpClientConversor()
    lateinit var spinnerOrigem: Spinner
    lateinit var spinnerDestino: Spinner
    lateinit var inputValue: EditText
    lateinit var outputValue: TextView
    lateinit var progressBar: ProgressBar

    var moedaOrigem: Moedas = Moedas.BRL
    var moedaDestino: Moedas = Moedas.BRL
    var valor: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_conversor)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_conversor)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        inputValue = findViewById(R.id.et_valor)
        outputValue = findViewById(R.id.tv_resultado)
        progressBar = findViewById(R.id.progress_bar)
        spinnerOrigem = findViewById(R.id.spinner_origem)
        spinnerDestino = findViewById(R.id.spinner_destino)

        configureSpinner<Moedas>(spinnerOrigem, this)
        configureSpinner<Moedas>(spinnerDestino, this)

        configureSpinnerListener(spinnerOrigem) {
                selectedValue ->
            try {
                moedaOrigem = Moedas.valueOf(selectedValue)
            } catch (e: Exception) {
                // Ignore invalid selection
            }
        }

        configureSpinnerListener(spinnerDestino) {
                selectedValue ->
            try {
                moedaDestino = Moedas.valueOf(selectedValue)
            } catch (e: Exception) {
                // Ignore invalid selection
            }
        }

    }

    fun configureSpinnerListener(spinner: Spinner, onItemSelected: (String) -> Unit) {
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val itemSelecionado = parent.getItemAtPosition(position).toString()
                onItemSelected(itemSelecionado)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Implementação obrigatória, pode deixar vazia
            }
        }
    }
    inline fun <reified T : Enum<T>> configureSpinner(spinner: Spinner, context: Context) {
        val enumList = enumEntries<T>()
        val values: List<String> = enumList.map { it.name }

        val adapter = ArrayAdapter(
            context, android.R.layout.simple_spinner_item, values
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinner.adapter = adapter
    }

    fun getString(moeda: Moedas){

    }



    suspend fun converterMoedas(de: String, para: String, quantidade: Double): Double {
        val deUpper = de.uppercase()
        val paraUpper = para.uppercase()

        if (deUpper == paraUpper) return quantidade

        return when {
            // Cases directly supported by the API
            deUpper == "USD" && paraUpper == "BRL" -> {
                val dados = client.fetchExchangeRates("USD-BRL")
                val preco = dados["USDBRL"]?.bid?.toDoubleOrNull() ?: 0.0
                quantidade * preco
            }

            deUpper == "BTC" && paraUpper == "BRL" -> {
                val dados = client.fetchExchangeRates("BTC-BRL")
                val preco = dados["BTCBRL"]?.bid?.toDoubleOrNull() ?: 0.0
                quantidade * preco
            }

            deUpper == "BRL" && paraUpper == "USD" -> {
                val dados = client.fetchExchangeRates("USD-BRL")
                val precoDolarEmBrl = dados["USDBRL"]?.bid?.toDoubleOrNull() ?: 0.0
                if (precoDolarEmBrl > 0) quantidade / precoDolarEmBrl else 0.0
            }

            deUpper == "BRL" && paraUpper == "BTC" -> {
                val dados = client.fetchExchangeRates("BTC-BRL")
                val precoBtcEmBrl = dados["BTCBRL"]?.bid?.toDoubleOrNull() ?: 0.0
                if (precoBtcEmBrl > 0) quantidade / precoBtcEmBrl else 0.0
            }

            // Crossed Cases (using BRL as bridge)
            deUpper == "BTC" && paraUpper == "USD" -> {
                val dados = client.fetchExchangeRates("BTC-BRL,USD-BRL")
                val precoBtcEmBrl = dados["BTCBRL"]?.bid?.toDoubleOrNull() ?: 0.0
                val precoUsdEmBrl = dados["USDBRL"]?.bid?.toDoubleOrNull() ?: 0.0
                if (precoUsdEmBrl > 0.0) {
                    (precoBtcEmBrl / precoUsdEmBrl) * quantidade
                } else 0.0
            }

            deUpper == "USD" && paraUpper == "BTC" -> {
                val dados = client.fetchExchangeRates("BTC-BRL,USD-BRL")
                val precoBtcEmBrl = dados["BTCBRL"]?.bid?.toDoubleOrNull() ?: 0.0
                val precoUsdEmBrl = dados["USDBRL"]?.bid?.toDoubleOrNull() ?: 0.0
                if (precoBtcEmBrl > 0.0) {
                    (precoUsdEmBrl / precoBtcEmBrl) * quantidade
                } else 0.0
            }

            else -> {
                println("Currency combination not supported: $deUpper to $paraUpper")
                0.0
            }
        }
    }

    fun voltar(view: View){
        finish()
    }


    fun converter(view: View) {

        valor = inputValue.text.toString().toDoubleOrNull() ?: 0.0


        CoroutineScope(Dispatchers.Main).launch {
            progressBar.visibility = View.VISIBLE
            val valorDestino = withContext(Dispatchers.IO) {
                converterMoedas(moedaOrigem.toString(), moedaDestino.toString(), valor)
            }
            progressBar.visibility = View.GONE

            Usuario.venderMoeda(valor, moedaOrigem)
            Usuario.comprarMoeda(valorDestino, moedaDestino)

            outputValue.text = "Resultado: " + conversor.formatarValor(valorDestino, moedaDestino)

        }

    }

}
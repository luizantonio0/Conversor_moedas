package com.example.conversor_moedas

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    val conversorMoedas = ConversorMoedas()
    val client = HttpClientConversor()
    lateinit var realText: TextView
    lateinit var dolarText: TextView
    lateinit var btcText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        realText = findViewById(R.id.tv_value_reais)
        dolarText = findViewById(R.id.tv_value_dolares)
        btcText = findViewById(R.id.tv_value_bitcoin)
        atualizarValores()
    }

    override fun onResume(){
        super.onResume()
        atualizarValores()
    }

    override fun onStart(){
        super.onResume()
        atualizarValores()
    }

    fun atualizarValores() {

        realText.text = conversorMoedas.formatarValor(Usuario.valorReal, Moedas.BRL)
        dolarText.text = conversorMoedas.formatarValor(Usuario.valorDolar, Moedas.USD)
        btcText.text = conversorMoedas.formatarValor(Usuario.valorBtc, Moedas.BTC)
    }
    fun abrirConversor(view: View) {
        val intent = Intent(this, Conversor::class.java)

        startActivity(intent)
    }
}
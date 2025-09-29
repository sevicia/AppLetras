package com.example.appejemplo

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class LetrasActivity : AppCompatActivity() {

    private lateinit var tvLetras: TextView
    private lateinit var tvTitulo: TextView
    private lateinit var tvArtista: TextView
    private lateinit var btnMain: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_letras)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.consLetras)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val intent = getIntent()
        val qry = intent.getStringExtra("Query")

        btnMain = findViewById(R.id.btnMain)
        btnMain.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }
        mostrarLetra(qry)

    }

    private fun mostrarLetra(qry: String?) {
        tvTitulo = findViewById(R.id.tvTitulo)
        tvArtista = findViewById(R.id.tvArtista)
        tvLetras = findViewById(R.id.tvLetras)

        lifecycleScope.launch {
            try {
                val jsonResponse = withContext(Dispatchers.IO) {
                    fetchLyricsJson(qry)
                }

                if (jsonResponse != null){
                    val jsonObject = JSONObject(jsonResponse)
                    val letra = jsonObject.getString("lyrics")
                    tvTitulo.text = intent.getStringExtra("Title")?.replaceFirstChar { firstChar -> firstChar.uppercase() }
                    tvArtista.text = intent.getStringExtra("Artist")?.replaceFirstChar { firstChar -> firstChar.uppercase() }
                    tvLetras.text = letra
                }
            } catch (e: IOException) {
                tvTitulo.text = "ERROR: BÚSQUEDA"
                tvArtista.text = "La búsqueda fue interrumpida o no encontró resultados."
                e.printStackTrace()
            } catch (e: JSONException) {
                tvTitulo.text = "ERROR: DATOS"
                tvArtista.text = "Hubo un error al procesar los datos."
                e.printStackTrace()
            } catch (e: Exception) {
                tvTitulo.text = "ERROR: ???"
                tvArtista.text = "Ocurrió un error inesperado."
                e.printStackTrace()
            }
        }
    } // Fin de mostrarLetra

    @Throws(IOException::class)
    fun fetchLyricsJson(qry: String?): String? {
        val url = URL("https://api.lyrics.ovh/v1/$qry")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 10000
        connection.readTimeout = 10000

        try {
            val inputStream = connection.inputStream
            val reader = BufferedReader(InputStreamReader(inputStream))
            val stringBuilder = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                stringBuilder.append(line)
            }
            reader.close()
            inputStream.close()
            return stringBuilder.toString()
        } finally {
            connection.disconnect()
        }
    } // Fin de fetchLyricsJson
}
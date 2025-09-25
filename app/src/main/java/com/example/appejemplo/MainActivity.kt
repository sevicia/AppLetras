package com.example.appejemplo

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var txtArtist: TextInputEditText
    private lateinit var txtTitle: TextInputEditText
    private lateinit var btnBuscar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtArtist = findViewById(R.id.txtArtist)
        txtTitle = findViewById(R.id.txtTitle)
        btnBuscar = findViewById(R.id.btnBuscar)

        btnBuscar.setOnClickListener {
            val artist = txtArtist.text.toString()
            val title = txtTitle.text.toString()

            if (artist != "" && title != ""){
                val intent = Intent(this, LetrasActivity::class.java)
                intent.putExtra("Artist", artist)
                intent.putExtra("Title", title)
                intent.putExtra("Query", "${artist.lowercase()}/${title.lowercase()}")
                startActivity(intent)
            }
            else {
                Toast.makeText(this, "Llene ambos campos.", Toast.LENGTH_SHORT).show()
            }

        }
    }
}
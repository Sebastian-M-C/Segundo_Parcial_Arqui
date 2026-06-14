package com.example.tiendavirtual_app.test

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

// Actividad de prueba simple para debug
class TestActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Layout simple en código para evitar problemas de XML
        val textView = TextView(this)
        textView.text = "Test Activity - Navegación funcionando correctamente!"
        textView.textSize = 18f
        textView.setPadding(32, 32, 32, 32)
        
        setContentView(textView)
    }
}
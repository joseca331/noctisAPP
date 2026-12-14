package com.example.noctisapp

import android.os.Bundle
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity


class MiNocheActivity : AppCompatActivity() {

    // Método inicial al crear la pantalla
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mi_noche)


        //Buscamos la imagen de la estrella en el diseño XML
        val ivStar: ImageView = findViewById(R.id.ivTwinklingStar)

        //  Creamos una animación de transparencia
        val twinkle = AlphaAnimation(1.0f, 0.2f).apply {
            duration = 900 // Cada transición dura 900 milisegundos (0.9 segundos)
            repeatMode = Animation.REVERSE // Al llegar al 20%, vuelve suavemente hacia atrás hasta el 100%
            repeatCount = Animation.INFINITE // Se repite en bucle infinito mientras la pantalla esté abierta
        }

        // Iniciamos la animación sobre la imagen de la estrella
        ivStar.startAnimation(twinkle)
    }
}

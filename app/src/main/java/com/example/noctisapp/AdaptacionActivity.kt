package com.example.noctisapp
import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

// Pantalla encargada de gestionar un temporizador (cuenta atrás) y su ciclo de vida
class AdaptacionActivity : AppCompatActivity() {

    // Variables principales: el texto en pantalla, el objeto temporizador, el tiempo restante y su estado
    private lateinit var tvTimer: TextView
    private var timer: CountDownTimer? = null
    private var timeLeftInMillis: Long = 20 * 60 * 1000L // 20 min por defecto
    private var isTimerRunning = false

    // Constantes estáticas: etiqueta para los Logs y claves para guardar/recuperar datos al girar el móvil
    companion object {
        private const val TAG = "NOCTIS_CICLO"
        private const val KEY_TIME_LEFT = "key_time_left"
        private const val KEY_IS_RUNNING = "key_is_running"
    }

    // Método inicial al crear la pantalla
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "AdaptacionActivity -> onCreate")
        setContentView(R.layout.activity_adaptacion)

        // Vinculamos los elementos visuales del diseño XML
        tvTimer = findViewById(R.id.tvTimer)
        val btnStart: Button = findViewById(R.id.btnStart)
        val btnPause: Button = findViewById(R.id.btnPause)
        val btnCancel: Button = findViewById(R.id.btnCancel)

        // Recuperar estado tras rotación o leer el Intent inicial

        if (savedInstanceState != null) {
            timeLeftInMillis = savedInstanceState.getLong(KEY_TIME_LEFT)
            isTimerRunning = savedInstanceState.getBoolean(KEY_IS_RUNNING)
            if (isTimerRunning) startTimer()
        } else {
            // Si es la primera vez que abre, lee el tiempo enviado desde la pantalla anterior
            timeLeftInMillis = intent.getLongExtra("EXTRA_DURATION_MS", 20 * 60 * 1000L)
        }

        // Muestra el tiempo inicial formateado en pantalla
        updateTimerText()

        // Configuración de los botones: Iniciar, Pausar y Cancelar
        btnStart.setOnClickListener {
            if (!isTimerRunning) startTimer() // Evita iniciar dos temporizadores a la vez
        }

        btnPause.setOnClickListener {
            if (isTimerRunning) pauseTimer()
        }

        btnCancel.setOnClickListener {
            pauseTimer()
            setResult(Activity.RESULT_CANCELED) // Avisa a la pantalla anterior que el usuario canceló
            finish() // Cierra esta pantalla
        }
    }

    // Crea y arranca la cuenta atrás descontando de 1000 en 1000 milisegundos (1 segundo)
    private fun startTimer() {
        timer = object : CountDownTimer(timeLeftInMillis, 1000) {
            // Se ejecuta cada segundo para actualizar el tiempo restante y el texto
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateTimerText()
            }

            // Se ejecuta al llegar a cero: devuelve resultado exitoso (RESULT_OK) y cierra la pantalla
            override fun onFinish() {
                isTimerRunning = false
                setResult(Activity.RESULT_OK)
                finish()
            }
        }.start()
        isTimerRunning = true
    }

    // Detiene el temporizador y cambia la bandera de estado a falso
    private fun pauseTimer() {
        timer?.cancel()
        isTimerRunning = false
    }

    // Convierte los milisegundos a formato visual "MM:SS" (ejemplo: 05:09)
    private fun updateTimerText() {
        val minutes = (timeLeftInMillis / 1000) / 60
        val seconds = (timeLeftInMillis / 1000) % 60
        tvTimer.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    // Guardar estado antes de destruir por giro de pantalla
    // Android destruye la pantalla al rotar el teléfono; aquí guardamos el tiempo antes de que se borre
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(KEY_TIME_LEFT, timeLeftInMillis)
        outState.putBoolean(KEY_IS_RUNNING, isTimerRunning)
    }

    // Métodos del ciclo de vida de Android para rastrear en consola (Logcat) en qué estado está la app
    override fun onStart() { super.onStart(); Log.d(TAG, "AdaptacionActivity -> onStart") }
    override fun onResume() { super.onResume(); Log.d(TAG, "AdaptacionActivity -> onResume") }
    override fun onPause() { super.onPause(); Log.d(TAG, "AdaptacionActivity -> onPause") }
    override fun onStop() { super.onStop(); Log.d(TAG, "AdaptacionActivity -> onStop") }
    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel() // Evita fugas de memoria al destruir
        Log.d(TAG, "AdaptacionActivity -> onDestroy")
    }
}

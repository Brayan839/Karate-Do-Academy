package com.brayan.karatedoacademy

import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.Typeface
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.Context

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private val prefs by lazy { getSharedPreferences("karate_progress", Context.MODE_PRIVATE) }
    private var timer: CountDownTimer? = null
    private var secondsLeft = 60
    private var timerLabel: TextView? = null
    private val ink = Color.rgb(28, 35, 48)
    private val red = Color.rgb(176, 35, 45)
    private val cream = Color.rgb(250, 248, 243)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun base(title: String) {
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(cream) }
        val header = TextView(this).apply {
            text = "🥋  KARATE-DO ACADEMY\n$title"
            textSize = 22f; setTextColor(Color.WHITE); setBackgroundColor(ink)
            setPadding(20, 22, 20, 22); gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
        }
        root.addView(header)
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 16, 18, 24) }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setBackgroundColor(ink) }
        listOf("Inicio", "Técnicas", "Clases", "Katas", "Progreso").forEach { label ->
            val b = Button(this).apply { text = label; textSize = 10f; setTextColor(Color.WHITE); setBackgroundColor(ink); isAllCaps = false }
            b.setOnClickListener { when(label) {
                "Inicio" -> showHome(); "Técnicas" -> showTechniques(); "Clases" -> showClasses()
                "Katas" -> showKatas(); else -> showProgress()
            } }
            nav.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(nav)
        setContentView(root)
    }

    private fun heading(t: String) { content.addView(TextView(this).apply { text=t; textSize=20f; setTextColor(red); setTypeface(null, Typeface.BOLD); setPadding(0,18,0,8) }) }
    private fun paragraph(t: String) { content.addView(TextView(this).apply { text=t; textSize=16f; setTextColor(ink); setPadding(0,6,0,10) }) }
    private fun action(t: String, click: () -> Unit) { content.addView(Button(this).apply { text=t; isAllCaps=false; setOnClickListener { click() } }) }
    private fun card(title: String, body: String) { heading(title); paragraph(body) }

    private fun showHome() {
        base("Tu camino empieza aquí")
        paragraph("Aprende los fundamentos del Karate-do paso a paso. Avanza con paciencia, respeto y constancia.")
        card("Tu primera sesión", "1. Prepara un espacio despejado.\n2. Calienta suavemente durante 5 minutos.\n3. Practica solo movimientos básicos, despacio.\n4. Termina con respiración y estiramientos suaves.")
        action("Ver técnicas básicas") { showTechniques() }
        action("Comenzar una clase") { showClasses() }
        card("Regla de oro", "El karate es disciplina, autocontrol y respeto. La app acompaña el aprendizaje, pero no sustituye a un instructor.")
    }

    private fun showTechniques() {
        base("Biblioteca de técnicas")
        card("Posiciones (Dachi)", "• Yoi-dachi: posición natural de preparación.\n• Heisoku-dachi: pies juntos, postura erguida.\n• Zenkutsu-dachi: posición adelantada; flexiona suavemente la rodilla delantera y mantén el equilibrio.\n• Kokutsu-dachi: posición atrasada; aprende su forma con tu instructor.")
        card("Puños (Tsuki)", "• Seiken choku-zuki: puño directo básico.\n• Oi-zuki: puño avanzando con el mismo lado de la pierna adelantada.\nPractica al aire, sin bloquear las articulaciones ni golpear objetos.")
        card("Defensas (Uke)", "• Gedan-barai: defensa baja.\n• Age-uke: defensa ascendente.\n• Soto-uke: defensa de fuera hacia dentro.\n• Uchi-uke: defensa de dentro hacia fuera.\nAprende la trayectoria lentamente con supervisión.")
        card("Patadas (Geri)", "• Mae-geri: patada frontal.\n• Yoko-geri: patada lateral.\n• Mawashi-geri: patada circular.\nPrimero practica equilibrio y elevación baja, sin objetivo ni contacto. No fuerces la altura.")
        paragraph("Técnicas mostradas como vocabulario educativo. Pide a un instructor que corrija tu postura antes de aumentar velocidad o fuerza.")
    }

    private fun showClasses() {
        base("Plan para principiantes · 8 semanas")
        val weeks = listOf(
            "Semana 1 · postura, saludo y equilibrio",
            "Semana 2 · desplazamientos lentos y controlados",
            "Semana 3 · puño directo al aire, sin fuerza",
            "Semana 4 · defensas básicas al aire",
            "Semana 5 · equilibrio y preparación de patadas bajas",
            "Semana 6 · combinación sencilla de postura y defensa",
            "Semana 7 · repaso de movimientos y coordinación",
            "Semana 8 · repaso general y evaluación con instructor"
        )
        weeks.forEachIndexed { i, w ->
            val key = "week_$i"
            val cb = CheckBox(this).apply { text=w; textSize=16f; setTextColor(ink); isChecked=prefs.getBoolean(key,false) }
            cb.setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean(key,checked).apply() }
            content.addView(cb)
        }
        card("Estructura de una sesión (20 minutos)", "5 min calentamiento suave · 5 min postura y equilibrio · 5 min repaso técnico · 5 min vuelta a la calma. Descansa si sientes dolor, mareo o falta de aire.")
        action("Abrir temporizador") { showTimer() }
    }

    private fun showTimer() {
        base("Temporizador de práctica")
        timerLabel = TextView(this).apply { text="01:00"; textSize=42f; gravity=Gravity.CENTER; setTextColor(red); setPadding(0,30,0,30) }
        content.addView(timerLabel)
        paragraph("Usa intervalos cortos para practicar movimientos suaves y descansar.")
        action("Iniciar 1 minuto") {
            timer?.cancel(); secondsLeft=60; updateTimer()
            timer = object : CountDownTimer(60000,1000) {
                override fun onTick(millis: Long) { secondsLeft=(millis/1000).toInt(); updateTimer() }
                override fun onFinish() { secondsLeft=0; updateTimer(); Toast.makeText(this@MainActivity,"¡Tiempo! Descansa.",Toast.LENGTH_LONG).show() }
            }.start()
        }
        action("Detener / reiniciar") { timer?.cancel(); secondsLeft=60; updateTimer() }
    }

    private fun updateTimer() { timerLabel?.text=String.format("%02d:%02d",secondsLeft/60,secondsLeft%60) }

    private fun showKatas() {
        base("Katas")
        card("¿Qué es un kata?", "Es una secuencia formal de movimientos que se estudia para desarrollar coordinación, postura, memoria y concentración. Aprende cada secuencia con un instructor.")
        card("Ruta de aprendizaje", "• Taikyoku Shodan (según el estilo/escuela).\n• Heian Shodan.\n• Heian Nidan.\n• Heian Sandan.\n• Heian Yondan.\n• Heian Godan.")
        card("Importante", "Los nombres, orden y ejecución pueden variar según el estilo de karate. No intentes aprender un kata avanzado solo con texto.")
    }

    private fun showProgress() {
        base("Mi progreso")
        val done=(0..7).count { prefs.getBoolean("week_$it",false) }
        heading("Semanas completadas")
        paragraph("$done de 8 semanas")
        val bar=ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply { max=8; progress=done }
        content.addView(bar,LinearLayout.LayoutParams(-1,24))
        paragraph(if(done==8) "¡Has terminado el plan inicial! Pide a tu instructor que revise tus fundamentos." else "Marca las semanas completadas en la sección Clases.")
        action("Volver al plan") { showClasses() }
    }

    override fun onDestroy() { timer?.cancel(); super.onDestroy() }
}

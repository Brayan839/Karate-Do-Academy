package com.brayan.karatedoacademy

import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.*
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.Context
import android.graphics.BitmapFactory
import android.widget.ImageView
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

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

    data class Technique(val name:String, val group:String, val type:Int, val purpose:String, val steps:String, val safety:String)

    private val techniques = listOf(
        Technique("Yoi-dachi","Posición",0,"Postura natural de preparación.","1. Coloca los pies separados al ancho de las caderas.\n2. Mantén las rodillas relajadas.\n3. Deja los hombros sueltos y mira al frente.","No bloquees las rodillas. Mantén una postura cómoda."),
        Technique("Heisoku-dachi","Posición",0,"Posición con los pies juntos.","1. Junta suavemente los pies.\n2. Mantén el cuerpo erguido.\n3. Reparte el peso en ambos pies.","Si pierdes el equilibrio, separa un poco los pies."),
        Technique("Zenkutsu-dachi","Posición",1,"Posición adelantada para estudiar estabilidad.","1. Da un paso cómodo al frente.\n2. Flexiona suavemente la rodilla delantera.\n3. Mantén el pie trasero apoyado y el tronco erguido.","No fuerces la apertura ni dejes que la rodilla duela."),
        Technique("Kokutsu-dachi","Posición",2,"Posición atrasada; requiere equilibrio.","1. Separa los pies de forma cómoda.\n2. Lleva parte del peso hacia la pierna posterior.\n3. Mantén el torso erguido.","Apréndela primero con un instructor."),
        Technique("Seiken choku-zuki","Puño",3,"Puño directo básico practicado al aire.","1. Coloca las manos relajadas cerca del cuerpo.\n2. Extiende un brazo lentamente al frente.\n3. Detén el movimiento antes de bloquear el codo.\n4. Regresa con control.","No golpees personas, paredes ni objetos."),
        Technique("Oi-zuki","Puño",3,"Puño directo coordinado con un paso.","1. Practica primero el paso sin puño.\n2. Coordina lentamente el brazo del mismo lado.\n3. Termina equilibrado y vuelve a la posición inicial.","Solo al aire y despacio; pide corrección a tu instructor."),
        Technique("Gedan-barai","Defensa",4,"Movimiento de defensa baja estudiado sin compañero.","1. Parte de una posición cómoda.\n2. Lleva el antebrazo por una trayectoria descendente.\n3. Detén el movimiento con suavidad y vuelve.","No practiques bloqueos con contacto ni golpes reales."),
        Technique("Age-uke","Defensa",4,"Movimiento de defensa ascendente.","1. Coloca el brazo delante del cuerpo.\n2. Sube el antebrazo lentamente.\n3. Mantén el hombro relajado y vuelve al inicio.","No fuerces el hombro ni arquees la espalda."),
        Technique("Soto-uke","Defensa",4,"Trayectoria de antebrazo de fuera hacia dentro.","1. Comienza con el brazo relajado.\n2. Mueve el antebrazo hacia el centro lentamente.\n3. Mantén el equilibrio y regresa.","Practica al aire, sin contacto."),
        Technique("Uchi-uke","Defensa",4,"Trayectoria de antebrazo de dentro hacia fuera.","1. Coloca el brazo cerca del torso.\n2. Abre el antebrazo hacia fuera con control.\n3. Regresa lentamente.","No hagas movimientos bruscos."),
        Technique("Mae-geri","Patada",5,"Patada frontal; comienza estudiando el equilibrio.","1. Sujétate cerca de una pared solo si necesitas equilibrio.\n2. Eleva poco la rodilla.\n3. Extiende suavemente la pierna sin buscar altura.\n4. Baja el pie con control.","No patees objetos ni personas. No fuerces la altura; mejor con instructor."),
        Technique("Yoko-geri","Patada",5,"Patada lateral; se aprende con supervisión.","1. Practica primero levantar la rodilla sin extender.\n2. Mantén el tronco estable.\n3. Baja el pie lentamente.","No intentes una patada alta ni uses apoyo inestable."),
        Technique("Mawashi-geri","Patada",5,"Patada circular; requiere coordinación y guía.","1. Aprende primero el equilibrio sobre un pie.\n2. Eleva la rodilla solo un poco.\n3. Practica el giro suave de la cadera sin patear.","No hagas contacto ni giros rápidos. Aprende con instructor.")
    )

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); showHome() }

    private fun base(title: String) {
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(cream) }
        val header = TextView(this).apply {
            text = "🥋  KARATE-DO ACADEMY\n$title"; textSize = 22f; setTextColor(Color.WHITE)
            setBackgroundColor(ink); setPadding(18,20,18,20); gravity=Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
        }
        root.addView(header)
        val scroll=ScrollView(this)
        content=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(16,14,16,22) }
        scroll.addView(content); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        val nav=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; setBackgroundColor(ink) }
        listOf("Inicio","Técnicas","Clases","Katas","Progreso").forEach { label ->
            val b=Button(this).apply { text=label; textSize=10f; setTextColor(Color.WHITE); setBackgroundColor(ink); isAllCaps=false }
            b.setOnClickListener { when(label) {
                "Inicio"->showHome(); "Técnicas"->showTechniques(); "Clases"->showClasses()
                "Katas"->showKatas(); else->showProgress()
            } }
            nav.addView(b,LinearLayout.LayoutParams(0,-2,1f))
        }
        root.addView(nav); setContentView(root)
    }

    private fun heading(t:String) { content.addView(TextView(this).apply { text=t; textSize=20f; setTextColor(red); setTypeface(null,Typeface.BOLD); setPadding(0,16,0,6) }) }
    private fun paragraph(t:String) { content.addView(TextView(this).apply { text=t; textSize=16f; setTextColor(ink); setPadding(0,5,0,8) }) }
    private fun action(t:String, click:()->Unit) { content.addView(Button(this).apply { text=t; isAllCaps=false; setOnClickListener { click() } }) }
    private fun card(title:String,body:String) { heading(title); paragraph(body) }

    private fun showHome() {
        base("Tu academia visual")
        paragraph("¡Bienvenido! Aprende los fundamentos del Karate-do con ilustraciones, explicaciones y práctica segura.")
        content.addView(TechniqueDiagram(this,3).apply { contentDescription="Ilustración de una postura de karate" },LinearLayout.LayoutParams(-1,250))
        action("📚 Abrir biblioteca ilustrada") { showTechniques() }
        action("📅 Ver plan de 8 semanas") { showClasses() }
        card("Cómo usar las lecciones","1. Abre Técnicas y elige un movimiento.\n2. Observa el dibujo de referencia.\n3. Lee los pasos y practica lentamente.\n4. Pide a un instructor que revise tu postura.")
        card("Regla de oro","Karate significa disciplina, autocontrol y respeto. Esta app es educativa y no sustituye a un instructor adulto cualificado.")
    }

    private fun showTechniques() {
        base("Biblioteca ilustrada")
        paragraph("Selecciona una técnica. Cada lección incluye un dibujo orientativo, pasos y consejos de seguridad.")
        val groups=listOf("Posición","Puño","Defensa","Patada")
        groups.forEach { group ->
            heading(when(group){"Posición"->"🧍 POSICIONES";"Puño"->"✊ PUÑOS";"Defensa"->"🛡️ DEFENSAS";else->"🦵 PATADAS"})
            techniques.filter { it.group==group }.forEach { t ->
                val b=Button(this).apply { text=t.name+"  →"; isAllCaps=false; textSize=16f }
                b.setOnClickListener { showTechnique(t) }
                content.addView(b,LinearLayout.LayoutParams(-1,-2))
            }
        }
    }

    private fun showTechnique(t:Technique) {
        base(t.name)
        heading("Ilustración de referencia")
        content.addView(photoView(t),LinearLayout.LayoutParams(-1,280))
        paragraph("La fotografía se guarda en el teléfono la primera vez que tengas Internet; después podrás verla sin conexión. Las imágenes son referencias visuales: aprende la técnica con un instructor.")
        heading("¿Para qué sirve?")
        paragraph(t.purpose)
        heading("Cómo estudiarla")
        paragraph(t.steps)
        heading("Seguridad")
        paragraph("🥋 "+t.safety+"\n\nPractica en un espacio despejado, con un adulto cerca. Detente si sientes dolor, mareo o incomodidad.")
        action("← Volver a todas las técnicas") { showTechniques() }
    }

    private fun photoView(t:Technique): ImageView {
        val view=ImageView(this).apply { scaleType=ImageView.ScaleType.FIT_CENTER; setBackgroundColor(Color.rgb(230,226,218)); contentDescription="Fotografía real de referencia para " + t.name }
        val photo = when {
            t.name.contains("Mae-geri") -> "mae_geri" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/27/Horst_Espeloer_2014-01-17_Mae-geri.jpg/960px-Horst_Espeloer_2014-01-17_Mae-geri.jpg"
            t.name.contains("Yoko-geri") -> "yoko_geri" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/dc/Yoko_geri_by_Damien_Dovy.jpg/960px-Yoko_geri_by_Damien_Dovy.jpg"
            t.name.contains("Oi-zuki") || t.name.contains("choku-zuki") -> "oi_zuki" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/29/Oi_Zuki.jpg/960px-Oi_Zuki.jpg"
            else -> "mae_geri" to "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/27/Horst_Espeloer_2014-01-17_Mae-geri.jpg/960px-Horst_Espeloer_2014-01-17_Mae-geri.jpg"
        }
        val key=photo.first
        view.tag=key
        val file=File(cacheDir,"karate_" + key + ".jpg")
        fun showCached() { if(file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.let { view.setImageBitmap(it) } }
        showCached()
        if(!file.exists()) Thread {
            try {
                val connection=URL(photo.second).openConnection() as HttpURLConnection
                connection.connectTimeout=12000; connection.readTimeout=15000
                connection.setRequestProperty("User-Agent","KarateDoAcademy/1.1")
                connection.connect()
                connection.inputStream.use { input ->
                    val bitmap=BitmapFactory.decodeStream(input)
                    bitmap?.let { b -> FileOutputStream(file).use { out -> b.compress(Bitmap.CompressFormat.JPEG,88,out) } }
                }
                connection.disconnect()
                runOnUiThread { if(view.tag==key) showCached() }
            } catch (_:Exception) { runOnUiThread { if(view.tag==key) view.setImageDrawable(null) } }
        }.start()
        return view
    }
    private fun showClasses() {
        base("Plan para principiantes · 8 semanas")
        val weeks=listOf("Semana 1 · saludo, postura y equilibrio","Semana 2 · desplazamientos lentos","Semana 3 · puño directo al aire","Semana 4 · defensas básicas al aire","Semana 5 · equilibrio y preparación de patadas bajas","Semana 6 · coordinación de postura y defensa","Semana 7 · repaso de movimientos","Semana 8 · repaso con instructor")
        weeks.forEachIndexed { i,w ->
            val cb=CheckBox(this).apply { text=w; textSize=16f; setTextColor(ink); isChecked=prefs.getBoolean("week_$i",false) }
            cb.setOnCheckedChangeListener { _,checked->prefs.edit().putBoolean("week_$i",checked).apply() }; content.addView(cb)
        }
        card("Sesión sugerida (20 minutos)","5 min de calentamiento suave · 5 min de postura y equilibrio · 5 min de repaso técnico · 5 min de vuelta a la calma. Descansa cuando lo necesites.")
        action("Abrir temporizador") { showTimer() }
    }

    private fun showTimer() {
        base("Temporizador de práctica")
        timerLabel=TextView(this).apply { text="01:00"; textSize=42f; gravity=Gravity.CENTER; setTextColor(red); setPadding(0,30,0,30) }
        content.addView(timerLabel); paragraph("El temporizador es solo una herramienta adicional. ¡Las lecciones están en Técnicas!")
        action("Iniciar 1 minuto") {
            timer?.cancel(); secondsLeft=60; updateTimer()
            timer=object:CountDownTimer(60000,1000) {
                override fun onTick(millis:Long) { secondsLeft=(millis/1000).toInt(); updateTimer() }
                override fun onFinish() { secondsLeft=0; updateTimer(); Toast.makeText(this@MainActivity,"¡Tiempo! Descansa.",Toast.LENGTH_LONG).show() }
            }.start()
        }
        action("Detener / reiniciar") { timer?.cancel(); secondsLeft=60; updateTimer() }
    }
    private fun updateTimer() { timerLabel?.text=String.format("%02d:%02d",secondsLeft/60,secondsLeft%60) }

    private fun showKatas() {
        base("Katas")
        content.addView(TechniqueDiagram(this,1),LinearLayout.LayoutParams(-1,230))
        card("¿Qué es un kata?","Es una secuencia formal de movimientos que desarrolla coordinación, postura, memoria y concentración. Aprende la secuencia con un instructor.")
        card("Ruta de aprendizaje","• Taikyoku Shodan (según estilo/escuela).\n• Heian Shodan.\n• Heian Nidan.\n• Heian Sandan.\n• Heian Yondan.\n• Heian Godan.")
        card("Importante","Los nombres, orden y ejecución pueden variar según el estilo. No intentes aprender un kata avanzado solo con texto.")
    }

    private fun showProgress() {
        base("Mi progreso")
        val done=(0..7).count { prefs.getBoolean("week_$it",false) }
        heading("Semanas completadas"); paragraph("$done de 8 semanas")
        content.addView(ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply { max=8; progress=done },LinearLayout.LayoutParams(-1,24))
        paragraph(if(done==8)"¡Terminaste el plan inicial! Pide a tu instructor que revise tus fundamentos." else "Marca las semanas completadas en la sección Clases.")
        action("Volver al plan") { showClasses() }
    }

    override fun onDestroy() { timer?.cancel(); super.onDestroy() }
}

private class TechniqueDiagram(context:Context, private val kind:Int):View(context) {
    private val bg=Paint(3).apply { color=Color.rgb(239,232,218) }
    private val line=Paint(3).apply { color=Color.rgb(34,43,58); strokeWidth=8f; strokeCap=Paint.Cap.ROUND; style=Paint.Style.STROKE }
    private val accent=Paint(3).apply { color=Color.rgb(176,35,45); strokeWidth=7f; strokeCap=Paint.Cap.ROUND; style=Paint.Style.STROKE }
    private val fill=Paint(3).apply { color=Color.WHITE; style=Paint.Style.FILL }
    private val text=Paint(3).apply { color=Color.rgb(34,43,58); textSize=27f; typeface=Typeface.create("sans-serif",Typeface.BOLD) }
    override fun onDraw(c:Canvas) {
        super.onDraw(c)
        val w=width.toFloat(); val h=height.toFloat()
        c.drawRoundRect(4f,4f,w-4,h-4,24f,24f,bg)
        c.drawText("REFERENCIA VISUAL",24f,38f,text)
        c.drawLine(20f,h-42f,w-20f,h-42f,line)
        val left=w*.32f; val right=w*.70f; val cy=h*.53f; val s=(h*.30f)
        person(c,left,cy,s,0)
        person(c,right,cy,s,kind)
        c.drawText("INICIO",left-42f,h-12f,text)
        c.drawText("MOVIMIENTO",right-90f,h-12f,text)
        c.drawLine(left+38f,cy-20f,right-45f,cy-20f,accent)
        c.drawLine(right-55f,cy-31f,right-43f,cy-20f,accent)
        c.drawLine(right-55f,cy-9f,right-43f,cy-20f,accent)
    }
    private fun person(c:Canvas,x:Float,y:Float,s:Float,pose:Int) {
        val p=Paint(3).apply { color=Color.WHITE; style=Paint.Style.FILL }
        c.drawCircle(x,y-s*1.48f,s*.24f,p); c.drawCircle(x,y-s*1.48f,s*.24f,line)
        c.drawLine(x,y-s*1.22f,x,y-s*.35f,line)
        c.drawLine(x-s*.42f,y-s*.98f,x+s*.42f,y-s*.98f,line)
        when(pose) {
            3,4 -> { c.drawLine(x,y-s*1.05f,x+s*.66f,y-s*.90f,accent); c.drawLine(x,y-s*1.05f,x-s*.50f,y-s*.72f,line) }
            5 -> { c.drawLine(x,y-s*1.05f,x+s*.25f,y-s*.58f,line); c.drawLine(x,y-s*1.05f,x-s*.55f,y-s*.82f,line) }
            else -> { c.drawLine(x,y-s*1.05f,x+s*.48f,y-s*.62f,line); c.drawLine(x,y-s*1.05f,x-s*.48f,y-s*.62f,line) }
        }
        if(pose==5) {
            c.drawLine(x,y-s*.35f,x+s*.60f,y-s*.12f,accent); c.drawLine(x+s*.60f,y-s*.12f,x+s*.82f,y-s*.12f,accent)
            c.drawLine(x,y-s*.35f,x-s*.30f,y+s*.48f,line)
        } else {
            c.drawLine(x,y-s*.35f,x-s*.34f,y+s*.48f,line); c.drawLine(x,y-s*.35f,x+s*.34f,y+s*.48f,line)
        }
        c.drawCircle(x,y-s*1.48f,s*.04f,Paint(3).apply { color=Color.rgb(176,35,45) })
    }
}
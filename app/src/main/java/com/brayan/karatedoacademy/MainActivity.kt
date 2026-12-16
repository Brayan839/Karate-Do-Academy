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
import java.net.URLEncoder
import org.json.JSONObject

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
        ,Technique("Musubi-dachi","Posición",0,"Posición formal de saludo.","1. Junta los talones suavemente.\n2. Abre las puntas de los pies sin forzar.\n3. Mantén la espalda erguida.","No fuerces tobillos ni rodillas.")
        ,Technique("Heiko-dachi","Posición",0,"Posición natural con pies paralelos.","1. Separa los pies cómodamente.\n2. Orienta ambos pies al frente.\n3. Reparte el peso.","Evita bloquear las rodillas.")
        ,Technique("Hachiji-dachi","Posición",0,"Posición natural con puntas ligeramente abiertas.","1. Separa los pies al ancho cómodo.\n2. Abre un poco las puntas.\n3. Relaja hombros y rodillas.","No exageres la apertura.")
        ,Technique("Kiba-dachi","Posición",0,"Posición de jinete para trabajar estabilidad.","1. Separa los pies.\n2. Flexiona poco las rodillas.\n3. Mantén el tronco vertical.","No bajes más de lo que tu movilidad permite.")
        ,Technique("Shiko-dachi","Posición",0,"Posición amplia usada en varios estilos.","1. Abre los pies con comodidad.\n2. Flexiona suavemente.\n3. Mantén las rodillas alineadas con los pies.","Detente si sientes dolor.")
        ,Technique("Neko-ashi-dachi","Posición",0,"Posición de gato que requiere equilibrio.","1. Coloca la mayor parte del peso atrás.\n2. Apoya delante con suavidad.\n3. Mantén el cuerpo erguido.","Practica cerca de un apoyo estable.")
        ,Technique("Sanchin-dachi","Posición",0,"Posición corta de estabilidad.","1. Coloca un pie delante del otro.\n2. Mantén las rodillas suaves.\n3. Respira con naturalidad.","Apréndela con instructor de tu estilo.")
        ,Technique("Hangetsu-dachi","Posición",0,"Posición de media luna presente en Shotokan.","1. Coloca los pies en una base cómoda.\n2. Flexiona suavemente.\n3. Mantén la postura estable.","No fuerces la rotación de las rodillas.")
        ,Technique("Fudo-dachi","Posición",0,"Posición firme y equilibrada.","1. Separa los pies.\n2. Flexiona ligeramente.\n3. Mantén el peso centrado.","Prioriza comodidad y equilibrio.")
        ,Technique("Gyaku-zuki","Puño",3,"Puño inverso coordinado con la cadera.","1. Practica primero la postura.\n2. Extiende el puño contrario a la pierna adelantada al aire.\n3. Regresa con control.","No bloquees el codo ni golpees objetos.")
        ,Technique("Kizami-zuki","Puño",3,"Puño directo corto con la mano adelantada.","1. Adopta una postura cómoda.\n2. Extiende suavemente la mano adelantada.\n3. Regresa sin perder equilibrio.","Practica al aire, sin contacto.")
        ,Technique("Uraken-uchi","Puño",3,"Golpe técnico con el dorso del puño, estudiado sin contacto.","1. Mantén la muñeca alineada.\n2. Ensaya una trayectoria pequeña y lenta.\n3. Regresa a guardia.","No impactes superficies ni personas.")
        ,Technique("Tate-zuki","Puño",3,"Puño vertical utilizado en distintas escuelas.","1. Cierra la mano sin apretar en exceso.\n2. Mantén la muñeca recta.\n3. Extiende lentamente al aire.","No hiperextiendas el codo.")
        ,Technique("Mawashi-zuki","Puño",3,"Trayectoria circular de puño.","1. Aprende primero el recorrido sin fuerza.\n2. Gira suavemente el torso.\n3. Vuelve a la posición inicial.","No practiques con un compañero sin instructor.")
        ,Technique("Kagi-zuki","Puño",3,"Puño curvo o de gancho en kihon.","1. Mantén el codo flexionado.\n2. Ensaya un arco corto y controlado.\n3. Regresa a guardia.","No hagas contacto.")
        ,Technique("Shuto-uchi","Puño",3,"Técnica de mano abierta con el borde externo.","1. Mantén los dedos juntos y relajados.\n2. Practica lentamente el recorrido.\n3. Detén el movimiento con control.","No golpees objetos.")
        ,Technique("Haito-uchi","Puño",3,"Técnica de mano abierta con el borde interno.","1. Mantén la mano relajada.\n2. Estudia el movimiento lentamente.\n3. Regresa a guardia.","Solo como ejercicio técnico al aire.")
        ,Technique("Tettsui-uchi","Puño",3,"Golpe de martillo estudiado como forma técnica.","1. Mantén la muñeca alineada.\n2. Ensaya el recorrido sin impacto.\n3. Vuelve lentamente.","No golpees superficies.")
        ,Technique("Empi-uchi","Puño",3,"Técnica de codo conocida también como hiji-ate.","1. Mantén el brazo cerca del cuerpo.\n2. Practica un recorrido corto sin contacto.\n3. Regresa a posición.","No practiques con otra persona.")
        ,Technique("Shuto-uke","Defensa",4,"Defensa con mano abierta, común en varios katas.","1. Coloca las manos relajadas.\n2. Practica la trayectoria lentamente.\n3. Mantén hombros sueltos.","No bloquees golpes reales.")
        ,Technique("Morote-uke","Defensa",4,"Defensa reforzada con ambos brazos.","1. Parte de una posición estable.\n2. Coordina ambos brazos despacio.\n3. Regresa con control.","Aprende la forma exacta con instructor.")
        ,Technique("Juji-uke","Defensa",4,"Defensa cruzada con los antebrazos.","1. Cruza los antebrazos sin apretar.\n2. Mantén las manos relajadas.\n3. Abre lentamente.","No hagas contacto.")
        ,Technique("Kake-uke","Defensa",4,"Movimiento de enganche o recepción.","1. Practica la trayectoria sin compañero.\n2. Mantén el codo cómodo.\n3. Regresa despacio.","No agarres ni retuerzas a nadie.")
        ,Technique("Nagashi-uke","Defensa",4,"Desvío suave de una trayectoria imaginaria.","1. Mantén la postura estable.\n2. Desplaza el antebrazo con suavidad.\n3. Recupera guardia.","No pruebes con ataques reales.")
        ,Technique("Otoshi-uke","Defensa",4,"Defensa descendente.","1. Eleva el brazo solo lo necesario.\n2. Desciende con control.\n3. Vuelve a la guardia.","Evita movimientos bruscos.")
        ,Technique("Ushiro-geri","Patada",5,"Patada hacia atrás; exige orientación y equilibrio.","1. Practica primero mirar por encima del hombro.\n2. Eleva la rodilla sin extender.\n3. Baja el pie lentamente.","No patees hacia personas u objetos.")
        ,Technique("Yoko-geri-keage","Patada",5,"Variante ascendente de la patada lateral.","1. Practica el equilibrio.\n2. Eleva la rodilla hacia un lado.\n3. Extiende poco y recoge.","No busques altura.")
        ,Technique("Yoko-geri-kekomi","Patada",5,"Variante penetrante de la patada lateral.","1. Practica primero la cámara de rodilla.\n2. Mantén el tronco estable.\n3. Recoge y baja el pie.","Solo al aire y con supervisión.")
        ,Technique("Mae-geri-kekomi","Patada",5,"Variante de empuje de la patada frontal.","1. Practica elevar la rodilla.\n2. Extiende lentamente sin impacto.\n3. Recoge y apoya.","No golpees sacos ni personas sin instructor.")
        ,Technique("Mikazuki-geri","Patada",5,"Patada creciente o semicircular.","1. Practica el equilibrio primero.\n2. Traza un arco pequeño con el pie.\n3. Baja con control.","No fuerces la cadera.")
        ,Technique("Ura-mawashi-geri","Patada",5,"Patada circular inversa, de nivel avanzado.","1. Estudia primero la trayectoria sin patear.\n2. Practica el giro despacio.\n3. Regresa a una postura estable.","No intentes altura ni velocidad; requiere instructor.")
        ,Technique("Hiza-geri","Patada",5,"Movimiento técnico de rodilla.","1. Mantén el equilibrio.\n2. Eleva la rodilla poco.\n3. Baja el pie con control.","No hagas contacto con nadie.")
        ,Technique("Ashi-barai","Patada",5,"Barrido de pie que requiere aprendizaje supervisado.","1. Estudia el desplazamiento sin compañero.\n2. Practica el equilibrio.\n3. No intentes derribar a nadie.","No realices barridos ni derribos en casa.")
        ,Technique("Suri-ashi","Desplazamiento",0,"Desplazamiento deslizante manteniendo la base.","1. Flexiona suavemente las rodillas.\n2. Desliza un pie sin cruzarlos.\n3. Mantén la cabeza a la misma altura.","Hazlo despacio sobre suelo no resbaladizo.")
        ,Technique("Ayumi-ashi","Desplazamiento",0,"Paso natural hacia delante o atrás.","1. Da un paso cómodo.\n2. Mantén el equilibrio.\n3. Recupera la postura.","Deja espacio alrededor.")
        ,Technique("Tsugi-ashi","Desplazamiento",0,"Paso de seguimiento sin cruzar los pies.","1. Avanza un pie.\n2. Acerca el otro sin juntarlos del todo.\n3. Mantén la base.","No aceleres al principio.")
        ,Technique("Yori-ashi","Desplazamiento",0,"Deslizamiento coordinado de ambos pies.","1. Mantén una base cómoda.\n2. Desliza y acompaña el otro pie.\n3. Mantén la distancia entre pies.","Practica en superficie segura.")

    )

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); showHome() }

    private fun base(title: String) {
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(cream) }
        val header = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(18,18,18,16); setBackgroundColor(ink) }
        header.addView(TextView(this).apply { text="🥋 KARATE-DO ACADEMY"; textSize=21f; setTextColor(Color.WHITE); gravity=Gravity.CENTER; setTypeface(null,Typeface.BOLD) })
        header.addView(TextView(this).apply { text=title.uppercase(); textSize=13f; setTextColor(Color.rgb(244,190,145)); gravity=Gravity.CENTER; setPadding(0,5,0,0); letterSpacing=.12f })
        root.addView(header)
        val scroll=ScrollView(this)
        content=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(16,14,16,22) }
        scroll.addView(content); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        val nav=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; setBackgroundColor(ink) }
        listOf("Inicio","Técnicas","Clases","Katas","Progreso").forEach { label ->
            val b=Button(this).apply { text=label; textSize=10f; setTextColor(Color.WHITE); setBackgroundColor(ink); isAllCaps=false; minWidth=0; setPadding(2,8,2,8) }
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
        base("Tu camino en el karate")
        val hero=ImageView(this).apply { scaleType=ImageView.ScaleType.FIT_CENTER; setBackgroundColor(Color.rgb(30,38,49)); contentDescription="Fotografía de karate para la portada" }
        content.addView(hero,LinearLayout.LayoutParams(-1,230))
        loadPhoto(hero,"https://commons.wikimedia.org/wiki/Special:FilePath/EVD-kumite-064.jpg","portada_gedan")
        heading("DISCIPLINA · RESPETO · CONSTANCIA")
        paragraph("Aprende los fundamentos del Karate-do con una biblioteca de técnicas, explicaciones paso a paso y práctica responsable.")
        action("🥋 Explorar la biblioteca de técnicas") { showTechniques() }
        action("📅 Comenzar el plan de 8 semanas") { showClasses() }
        card("Biblioteca ampliada","Posiciones · puños y golpes de mano · defensas · patadas · desplazamientos y katas.")
        card("Cómo aprender","Lee los pasos, observa la referencia cuando esté disponible y practica lentamente. Algunas técnicas avanzadas necesitan supervisión presencial.")
        card("Importante","Esta aplicación es educativa. No enseña a pelear ni sustituye a un instructor cualificado. Practica sin contacto, con espacio libre y un adulto cerca.")
    }

    private fun showTechniques() {
        base("Biblioteca de técnicas")
        paragraph("${techniques.size} movimientos organizados por familias. Las escuelas pueden usar nombres o variantes diferentes.")
        val groups=listOf("Posición","Puño","Defensa","Patada","Desplazamiento")
        groups.forEach { group ->
            val items=techniques.filter { it.group==group }
            if(items.isNotEmpty()) {
                heading(when(group){"Posición"->"🧍 POSICIONES";"Puño"->"✊ PUÑOS Y GOLPES";"Defensa"->"🛡️ DEFENSAS";"Patada"->"🦵 PATADAS";else->"👣 DESPLAZAMIENTOS"}+"  ·  ${items.size}")
                items.forEach { t ->
                    val b=Button(this).apply { text=t.name+"   ›"; isAllCaps=false; textSize=15f; gravity=Gravity.CENTER_VERTICAL; setTextColor(ink); setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.WHITE)); setPadding(18,12,18,12) }
                    b.setOnClickListener { showTechnique(t) }
                    val lp=LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=7; content.addView(b,lp)
                }
            }
        }
    }

    private fun showTechnique(t:Technique) {
        base(t.name)
        heading("Ilustración de referencia")
        content.addView(photoView(t),LinearLayout.LayoutParams(-1,420))
        paragraph("Buscamos una fotografía de esta técnica en Wikimedia Commons. Cuando se encuentre y se cargue, quedará guardada en el teléfono para verla después sin conexión.")
        paragraph("Las fotografías son referencias visuales y pueden variar según el estilo. Aprende la ejecución correcta con un instructor cualificado.")
        heading("¿Para qué sirve?")
        paragraph(t.purpose)
        heading("Cómo estudiarla")
        paragraph(t.steps)
        heading("Seguridad")
        paragraph("🥋 "+t.safety+"\n\nPractica en un espacio despejado, con un adulto cerca. Detente si sientes dolor, mareo o incomodidad.")
        action("← Volver a todas las técnicas") { showTechniques() }
    }

    private fun photoView(t:Technique): ImageView {
        val view=ImageView(this).apply {
            scaleType=ImageView.ScaleType.CENTER_CROP
            adjustViewBounds=false
            setBackgroundColor(Color.rgb(230,226,218))
            contentDescription="Fotografía de referencia para ${t.name}"
        }
        loadTechniquePhoto(view,t)
        return view
    }

    // Busca una imagen para cada técnica, en lugar de limitarse a ocho enlaces fijos.
    private fun loadTechniquePhoto(view:ImageView,t:Technique) {
        val key="tecnica_v3_"+t.name.lowercase().replace(" ","_")
        val file=File(cacheDir,"karate_"+key+".jpg")
        if(file.exists()) {
            val cached=BitmapFactory.decodeFile(file.absolutePath)
            if(cached!=null) {
                view.setImageBitmap(cached)
                return
            } else file.delete()
        }
        view.setImageBitmap(photoPlaceholder("Buscando foto de ${t.name}…"))
        Thread {
            var connection:HttpURLConnection?=null
            try {
                val searchName="karate "+t.name.replace("-", " ").trim()
                val query=URLEncoder.encode(searchName,"UTF-8")
                val api="https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrnamespace=6&gsrsearch=$query&gsrlimit=50&prop=imageinfo&iiprop=url|mime|mediatype&iiurlwidth=1400&format=json"
                connection=(URL(api).openConnection() as HttpURLConnection).apply {
                    connectTimeout=20000
                    readTimeout=25000
                    instanceFollowRedirects=true
                    requestMethod="GET"
                    setRequestProperty("User-Agent","KarateDoAcademy/1.4 (educational Android app)")
                }
                connection.connect()
                if(connection.responseCode !in 200..299) throw java.io.IOException("No se pudo buscar la fotografía")
                val response=connection.inputStream.bufferedReader().use { it.readText() }
                val pages=JSONObject(response).optJSONObject("query")?.optJSONObject("pages")
                    ?: throw java.io.IOException("No hay resultados para esta técnica")
                var imageUrl:String?=null
                val wanted=t.name.lowercase().replace(Regex("[^a-z0-9]"),"")
                val keys=pages.keys()
                while(keys.hasNext() && imageUrl==null) {
                    val page=pages.optJSONObject(keys.next()) ?: continue
                    val rawTitle=page.optString("title","")
                    val title=rawTitle.substringAfter(":",rawTitle).lowercase()
                    val normalizedTitle=title.replace(Regex("[^a-z0-9]"),"")
                    val info=page.optJSONArray("imageinfo")?.optJSONObject(0)
                    val mime=info?.optString("mime").orEmpty().lowercase()
                    val mediaType=info?.optString("mediatype").orEmpty().uppercase()
                    val candidate=info?.optString("thumburl")?.takeIf { it.isNotBlank() }
                        ?: info?.optString("url")?.takeIf { it.isNotBlank() }
                    val isRealBitmap=mediaType=="BITMAP" && mime in listOf("image/jpeg","image/png","image/webp")
                    val looksLikeIcon=listOf("logo","icon","speaker","audio","sound","symbol","button").any { normalizedTitle.contains(it) }
                    val aliases=when(wanted) {
                        "gyakuzuki" -> listOf("gyakuzuki","gyakucuki","gyakutsuki")
                        "oizuki" -> listOf("oizuki","oitsuki")
                        "maegerikekomi" -> listOf("maegerikekomi","maegerikomi")
                        else -> listOf(wanted)
                    }
                    val titleMatches=aliases.any { alias -> normalizedTitle.contains(alias) }
                    if(candidate!=null && isRealBitmap && !looksLikeIcon && titleMatches) imageUrl=candidate
                }
                if(imageUrl==null) throw java.io.IOException("No se encontró una foto suficientemente relacionada")
                runOnUiThread {
                    if(!isFinishing && !isDestroyed) loadPhoto(view,imageUrl!!,key)
                }
            } catch (_:Exception) {
                runOnUiThread {
                    if(!isFinishing && !isDestroyed) {
                        view.setImageBitmap(photoPlaceholder("Foto no encontrada. Prueba con Internet."))
                        view.contentDescription="No se encontró una fotografía para ${t.name}"
                    }
                }
            } finally {
                connection?.disconnect()
            }
        }.start()
    }

    private fun photoPlaceholder(message:String): Bitmap {
        val bitmap=Bitmap.createBitmap(1200,600,Bitmap.Config.ARGB_8888)
        val canvas=Canvas(bitmap)
        canvas.drawColor(Color.rgb(230,226,218))
        val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color=Color.rgb(45,52,62)
            textAlign=Paint.Align.CENTER
            textSize=42f
            typeface=Typeface.create("sans-serif-medium",Typeface.BOLD)
        }
        canvas.drawText("🥋 KARATE-DO ACADEMY",600f,265f,paint)
        paint.textSize=30f
        paint.typeface=Typeface.create("sans-serif",Typeface.NORMAL)
        canvas.drawText(message,600f,325f,paint)
        return bitmap
    }

    private fun loadPhoto(view:ImageView,url:String,key:String) {
        val file=File(cacheDir,"karate_"+key+".jpg")
        val loading=photoPlaceholder("Cargando fotografía…")
        view.setImageBitmap(loading)

        fun showFailure() {
            view.setImageBitmap(photoPlaceholder("No se pudo cargar la foto. Revisa Internet."))
            view.contentDescription="No se pudo cargar la fotografía. Comprueba la conexión a Internet."
        }

        fun showCached():Boolean {
            if(!file.exists()) return false
            val bitmap=BitmapFactory.decodeFile(file.absolutePath)
            if(bitmap==null) {
                file.delete()
                return false
            }
            view.setImageBitmap(bitmap)
            return true
        }

        if(showCached()) return

        Thread {
            var connection:HttpURLConnection?=null
            try {
                connection=(URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout=20000
                    readTimeout=25000
                    instanceFollowRedirects=true
                    requestMethod="GET"
                    setRequestProperty("User-Agent","Mozilla/5.0 (compatible; KarateDoAcademy/1.3; educational app)")
                    setRequestProperty("Accept","image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
                }
                connection.connect()
                val status=connection.responseCode
                if(status !in 200..299) throw java.io.IOException("HTTP $status")
                val contentType=connection.contentType.orEmpty()
                if(!contentType.startsWith("image/")) throw java.io.IOException("La respuesta no es una imagen")
                val bytes=connection.inputStream.use { it.readBytes() }
                val bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.size)
                    ?: throw java.io.IOException("No se pudo interpretar la imagen")
                val temporary=File(cacheDir,"karate_"+key+".tmp")
                FileOutputStream(temporary).use { out ->
                    if(!bitmap.compress(Bitmap.CompressFormat.JPEG,90,out)) throw java.io.IOException("No se pudo guardar la imagen")
                    out.flush()
                }
                if(!temporary.renameTo(file)) {
                    temporary.copyTo(file,true)
                    temporary.delete()
                }
                runOnUiThread {
                    if(!isFinishing && !isDestroyed) {
                        view.setImageBitmap(bitmap)
                        view.contentDescription="Fotografía de referencia cargada correctamente"
                    }
                }
            } catch (_:Exception) {
                runOnUiThread {
                    if(!isFinishing && !isDestroyed) showFailure()
                }
            } finally {
                connection?.disconnect()
            }
        }.start()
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
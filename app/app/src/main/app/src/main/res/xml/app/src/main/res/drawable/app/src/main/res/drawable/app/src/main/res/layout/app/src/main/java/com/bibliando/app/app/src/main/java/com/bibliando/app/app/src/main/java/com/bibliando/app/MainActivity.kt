package com.bibliando.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val prefsName = "bibliando_prefs"
    private val keyStreak = "streak_count"
    private val keyLastDate = "last_read_date"
    private val keyReadDates = "read_dates"
    private val keyReadChapters = "read_chapters"

    private val books = listOf(
        "Gênesis" to 50, "Êxodo" to 40, "Levítico" to 27, "Números" to 36, "Deuteronômio" to 34,
        "Josué" to 24, "Juízes" to 21, "Rute" to 4, "1 Samuel" to 31, "2 Samuel" to 24,
        "Salmos" to 150, "Provérbios" to 31, "Eclesiastes" to 12, "Isaías" to 66, "Jeremias" to 52,
        "Mateus" to 28, "Marcos" to 16, "Lucas" to 24, "João" to 21, "Atos" to 28,
        "Romanos" to 16, "1 Coríntios" to 16, "2 Coríntios" to 13, "Gálatas" to 6, "Efésios" to 6,
        "Filipenses" to 4, "Colossenses" to 4, "Tiago" to 5, "1 Pedro" to 5, "1 João" to 5,
        "Apocalipse" to 22
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0F172A"))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 72, 48, 72)
        }

        val title = TextView(this).apply {
            text = "📖 Bibliando"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }
        root.addView(title)

        val streakTv = TextView(this).apply {
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#FF5C67"))
            setPadding(0, 16, 0, 32)
        }
        fun refreshStreak() {
            val s = prefs.getInt(keyStreak, 0)
            val readCount = prefs.getStringSet(keyReadChapters, emptySet())?.size ?: 0
            streakTv.text = "🔥 $s ${if (s == 1) "dia" else "dias"} de constância  •  $readCount capítulos lidos"
        }
        refreshStreak()
        root.addView(streakTv)

        val cardBg = GradientDrawable().apply {
            setColor(Color.parseColor("#1E293B"))
            cornerRadius = 32f
        }

        val formCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardBg
            setPadding(40, 40, 40, 40)
        }

        val lblBook = TextView(this).apply {
            text = "Escolha o livro:"
            setTextColor(Color.parseColor("#CBD5E1"))
            textSize = 14f
        }
        formCard.addView(lblBook)

        val spinnerBook = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                books.map { it.first }
            )
            setBackgroundColor(Color.parseColor("#334155"))
            setPadding(12, 12, 12, 12)
        }
        formCard.addView(spinnerBook)

        val lblChap = TextView(this).apply {
            text = "Número do capítulo:"
            setTextColor(Color.parseColor("#CBD5E1"))
            textSize = 14f
            setPadding(0, 24, 0, 8)
        }
        formCard.addView(lblChap)

        val etChapter = EditText(this).apply {
            hint = "Ex: 1"
            setHintTextColor(Color.parseColor("#94A3B8"))
            setTextColor(Color.WHITE)
            inputType = InputType.TYPE_CLASS_NUMBER
            setText("1")
        }
        formCard.addView(etChapter)

        val lblReflection = TextView(this).apply {
            text = "O que você entendeu ou qual lição aprendeu?"
            setTextColor(Color.parseColor("#CBD5E1"))
            textSize = 14f
            setPadding(0, 24, 0, 8)
        }
        formCard.addView(lblReflection)

        val etReflection = EditText(this).apply {
            hint = "Escreva sua reflexão para liberar o comentário e os versículos relacionados..."
            setHintTextColor(Color.parseColor("#94A3B8"))
            setTextColor(Color.WHITE)
            minLines = 3
            gravity = Gravity.TOP
        }
        formCard.addView(etReflection)

        val insightCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0B1A5B"))
                cornerRadius = 24f
            }
            setPadding(36, 36, 36, 36)
        }
        val tvInsightTitle = TextView(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#38BDF8"))
        }
        val tvInsightBody = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(0, 12, 0, 12)
        }
        val tvInsightVerses = TextView(this).apply {
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#FDE047"))
        }
        insightCard.addView(tvInsightTitle)
        insightCard.addView(tvInsightBody)
        insightCard.addView(tvInsightVerses)

        val btnSave = Button(this).apply {
            text = "Marcar capítulo e salvar reflexão"
            setBackgroundColor(Color.parseColor("#FF3B47"))
            setTextColor(Color.WHITE)
            setAllCaps(false)
            textSize = 16f
            setOnClickListener {
                val bookIdx = spinnerBook.selectedItemPosition
                val (bookName, maxChap) = books[bookIdx]
                val chapNum = etChapter.text.toString().toIntOrNull() ?: 0
                val reflection = etReflection.text.toString().trim()

                if (chapNum < 1 || chapNum > maxChap) {
                    Toast.makeText(
                        this@MainActivity,
                        "$bookName vai do capítulo 1 ao $maxChap.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
                if (reflection.isEmpty()) {
                    Toast.makeText(
                        this@MainActivity,
                        "Escreva sua reflexão primeiro para liberar o comentário!",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                // Atualiza constância (streak)
                val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val today = fmt.format(Calendar.getInstance().time)
                val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
                val yesterday = fmt.format(yesterdayCal.time)

                val lastDate = prefs.getString(keyLastDate, "")
                var streak = prefs.getInt(keyStreak, 0)
                if (lastDate != today) {
                    streak = if (lastDate == yesterday) streak + 1 else 1
                }

                val readDates = (prefs.getStringSet(keyReadDates, emptySet()) ?: emptySet()).toMutableSet()
                readDates.add(today)

                val readChapters = (prefs.getStringSet(keyReadChapters, emptySet()) ?: emptySet()).toMutableSet()
                readChapters.add("$bookName $chapNum")

                prefs.edit()
                    .putInt(keyStreak, streak)
                    .putString(keyLastDate, today)
                    .putStringSet(keyReadDates, readDates)
                    .putStringSet(keyReadChapters, readChapters)
                    .apply()

                StreakWidgetProvider.updateAllWidgets(this@MainActivity)
                refreshStreak()

                // Libera o comentário específico e versículos correlacionados
                val insight = ChapterInsights.getFor(bookName, chapNum)
                insightCard.visibility = View.VISIBLE
                tvInsightTitle.text = "✨ Comentário liberado: $bookName $chapNum"
                if (insight != null) {
                    tvInsightBody.text = insight.commentary
                    tvInsightVerses.text = "📌 Versículos relacionados: ${insight.relatedVerses.joinToString(" • ")}"
                } else {
                    tvInsightBody.text = "Reflexão salva! O comentário específico para $bookName $chapNum ainda será adicionado ao app em uma próxima atualização."
                    tvInsightVerses.text = "Continue firme na leitura diária!"
                }

                Toast.makeText(
                    this@MainActivity,
                    "Leitura registrada! Widget atualizado 🔥",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val btnParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 32 }
        formCard.addView(btnSave, btnParams)

        root.addView(formCard)

        val insightParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 32 }
        root.addView(insightCard, insightParams)

        val tip = TextView(this).apply {
            text = "💡 Dica: pressione e segure um espaço vazio na tela inicial do seu celular, toque em Widgets e procure por \"Bibliando\" para fixar o card de constância!"
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 36, 0, 0)
        }
        root.addView(tip)

        scroll.addView(root)
        setContentView(scroll)
    }
}

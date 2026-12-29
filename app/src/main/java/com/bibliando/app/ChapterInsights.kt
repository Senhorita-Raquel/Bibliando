package com.bibliando.app

data class ChapterInsight(
    val reference: String,
    val summary: String,
    val keyVerse: String
)

object ChapterInsights {
    private val insights = listOf(
        ChapterInsight(
            reference = "Salmos 23",
            summary = "Confiança, descanso e direção sob o cuidado de Deus no dia a dia.",
            keyVerse = "O Senhor é o meu pastor; nada me faltará."
        ),
        ChapterInsight(
            reference = "Provérbios 3",
            summary = "Sabedoria prática, integridade e constância nas decisões.",
            keyVerse = "Confia no Senhor de todo o teu coração."
        ),
        ChapterInsight(
            reference = "João 15",
            summary = "Permanecer na videira para gerar fruto contínuo e propósito.",
            keyVerse = "Eu sou a videira; vós, as varas."
        )
    )

    fun insightForDay(dayOfYear: Int): ChapterInsight {
        val safeIndex = ((dayOfYear - 1).mod(insights.size))
        return insights[safeIndex]
    }
}

package com.bibliando.app

data class ChapterInsight(
    val commentary: String,
    val relatedVerses: List<String>
)

object ChapterInsights {
    private val insights = mapOf(
        "Gênesis 1" to ChapterInsight(
            commentary = "Deus não apenas cria todas as coisas, Ele traz ordem ao caos com a Sua Palavra. Cada dia da criação aponta para um Deus intencional que viu que tudo o que fez era muito bom — inclusive você.",
            relatedVerses = listOf("João 1:1-3", "Salmos 33:6", "Hebreus 11:3")
        ),
        "Gênesis 2" to ChapterInsight(
            commentary = "O descanso de Deus no sétimo dia ensina que o ser humano também precisa de pausa e comunhão. Além disso, o casamento nasce como uma aliança de parceria e cuidado mútuo.",
            relatedVerses = listOf("Marcos 2:27", "Efésios 5:31", "Salmos 127:2")
        ),
        "Gênesis 3" to ChapterInsight(
            commentary = "Mesmo diante da desobediência e da vergonha, Deus vai ao encontro do homem e já anuncia a primeira promessa de redenção (v. 15). A graça sempre dá o primeiro passo.",
            relatedVerses = listOf("Romanos 5:12", "Gálatas 4:4", "Isaías 59:2")
        ),
        "Salmos 1" to ChapterInsight(
            commentary = "Existem apenas dois caminhos: o de quem se enraíza na Palavra de Deus e o de quem se deixa levar pelos conselhos do mundo. A verdadeira prosperidade espiritual nasce da constância na meditação.",
            relatedVerses = listOf("Jeremias 17:7-8", "Josué 1:8", "Mateus 7:24-25")
        ),
        "Salmos 23" to ChapterInsight(
            commentary = "A confiança de Davi não era na ausência de vales escuros, mas na presença fiel do Pastor. Quem caminha com Jesus nunca está desamparado, mesmo em meio às lutas.",
            relatedVerses = listOf("João 10:11", "Isaías 40:11", "Apocalipse 7:17")
        ),
        "Provérbios 1" to ChapterInsight(
            commentary = "A verdadeira sabedoria não começa com inteligência humana, mas com o temor reverente ao Senhor. Ouvir bons conselhos evita muitos tropeços na caminhada.",
            relatedVerses = listOf("Salmos 111:10", "Tiago 1:5", "Provérbios 9:10")
        ),
        "Mateus 1" to ChapterInsight(
            commentary = "A genealogia de Jesus mostra que Deus usa pessoas comuns e até histórias marcadas por erros para cumprir Suas maiores promessas. Emanuel significa que Deus escolheu estar conosco.",
            relatedVerses = listOf("Isaías 7:14", "Lucas 1:31-33", "Gálatas 4:4-5")
        ),
        "Mateus 5" to ChapterInsight(
            commentary = "No Sermão do Monte, Jesus vira a lógica do mundo de cabeça para baixo: os humildes, mansos e pacificadores são chamados de bem-aventurados. O Reino começa no coração.",
            relatedVerses = listOf("Lucas 6:20-23", "Romanos 12:14-21", "Filipenses 2:15")
        ),
        "João 1" to ChapterInsight(
            commentary = "Jesus é o Verbo que se fez carne e habitou entre nós. A luz dEle brilha nas trevas e nenhuma escuridão tem poder para apagá-la.",
            relatedVerses = listOf("Gênesis 1:1-3", "Colossenses 1:15-17", "1 João 1:1-2")
        ),
        "João 3" to ChapterInsight(
            commentary = "Nascer de novo é uma obra do Espírito Santo que transforma completamente nossa vida. O amor de Deus se provou na entrega do Seu próprio Filho para que tivéssemos vida eterna.",
            relatedVerses = listOf("2 Coríntios 5:17", "Romanos 5:8", "Efésios 2:8-9")
        )
    )

    fun getFor(book: String, chapter: Int): ChapterInsight? {
        return insights["$book $chapter"]
    }
}

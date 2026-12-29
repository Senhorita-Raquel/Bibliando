package com.bibliando.app

enum class Testament(val label: String, val totalChapters: Int) {
    OLD("Antigo Test.", 929),
    NEW("Novo Test.", 260)
}

data class BibleBook(
    val id: String,
    val name: String,
    val chapters: Int,
    val testament: Testament,
    val section: String,
    val iconEmoji: String,
    val relatedVerses: List<String>
)

object BibleCatalog {
    val books: List<BibleBook> = listOf(
        // Pentateuco
        BibleBook(
            id = "gen",
            name = "Gênesis",
            chapters = 50,
            testament = Testament.OLD,
            section = "Pentateuco",
            iconEmoji = "🌍",
            relatedVerses = listOf("João 1:1-3", "Hebreus 11:3", "Salmos 33:6-9")
        ),
        BibleBook(
            id = "exo",
            name = "Êxodo",
            chapters = 40,
            testament = Testament.OLD,
            section = "Pentateuco",
            iconEmoji = "🔥",
            relatedVerses = listOf("1 Coríntios 10:1-4", "Salmos 105:37-43", "Atos 7:30-36")
        ),
        BibleBook(
            id = "lev",
            name = "Levítico",
            chapters = 27,
            testament = Testament.OLD,
            section = "Pentateuco",
            iconEmoji = "🕊️",
            relatedVerses = listOf("Hebreus 9:11-14", "1 Pedro 1:15-16", "Romanos 12:1")
        ),
        BibleBook(
            id = "num",
            name = "Números",
            chapters = 36,
            testament = Testament.OLD,
            section = "Pentateuco",
            iconEmoji = "🧭",
            relatedVerses = listOf("1 Coríntios 10:5-11", "Salmos 95:7-11", "Hebreus 3:16-19")
        ),
        BibleBook(
            id = "deu",
            name = "Deuteronômio",
            chapters = 34,
            testament = Testament.OLD,
            section = "Pentateuco",
            iconEmoji = "📜",
            relatedVerses = listOf("Mateus 4:4-10", "Marcos 12:29-31", "Salmos 119:1-8")
        ),

        // Históricos (AT)
        BibleBook("jos", "Josué", 24, Testament.OLD, "Históricos", "🏛️", listOf("Efésios 6:10-13", "Hebreus 4:8-9")),
        BibleBook("jdz", "Juízes", 21, Testament.OLD, "Históricos", "⚔️", listOf("Atos 13:20", "Salmos 106:34-43")),
        BibleBook("rut", "Rute", 4, Testament.OLD, "Históricos", "🌾", listOf("Mateus 1:5", "Provérbios 31:10-12")),
        BibleBook("1sm", "1 Samuel", 31, Testament.OLD, "Históricos", "👑", listOf("Atos 13:21-22", "1 Pedro 5:5-6")),
        BibleBook("2sm", "2 Samuel", 24, Testament.OLD, "Históricos", "🎵", listOf("Salmos 51:1-12", "Lucas 1:32-33")),
        BibleBook("1rs", "1 Reis", 22, Testament.OLD, "Históricos", "🏗️", listOf("2 Crônicas 6:12-21", "Tiago 1:5")),
        BibleBook("2rs", "2 Reis", 25, Testament.OLD, "Históricos", "⚡", listOf("Lucas 4:25-27", "Tiago 5:17-18")),
        BibleBook("1cr", "1 Crônicas", 29, Testament.OLD, "Históricos", "📋", listOf("Salmos 105:1-15", "Hebreus 1:5")),
        BibleBook("2cr", "2 Crônicas", 36, Testament.OLD, "Históricos", "✨", listOf("2 Crônicas 7:14", "Mateus 12:42")),
        BibleBook("esd", "Esdras", 10, Testament.OLD, "Históricos", "🧱", listOf("Neemias 8:1-8", "Salmos 126:1-3")),
        BibleBook("nee", "Neemias", 13, Testament.OLD, "Históricos", "🛡️", listOf("Filipenses 4:13", "Salmos 127:1")),
        BibleBook("est", "Ester", 10, Testament.OLD, "Históricos", "🌟", listOf("Romanos 8:28", "Provérbios 21:1")),

        // Poéticos e Sabedoria
        BibleBook("job", "Jó", 42, Testament.OLD, "Poéticos e Sabedoria", "💎", listOf("Tiago 5:11", "Romanos 8:18")),
        BibleBook("slm", "Salmos", 150, Testament.OLD, "Poéticos e Sabedoria", " Psalms"[1], listOf("Efésios 5:19", "Colossenses 3:16")),
        BibleBook("prv", "Provérbios", 31, Testament.OLD, "Poéticos e Sabedoria", "⚖️", listOf("Tiago 3:17-18", "Mateus 7:24-27")),
        BibleBook("ecl", "Eclesiastes", 12, Testament.OLD, "Poéticos e Sabedoria", "⏳", listOf("Romanos 8:20-21", "1 Coríntios 15:58")),
        BibleBook("cnt", "Cantares", 8, Testament.OLD, "Poéticos e Sabedoria", "🌹", listOf("Efésios 5:25-27", "Apocalipse 19:7-9")),

        // Profetas Maiores
        BibleBook("isa", "Isaías", 66, Testament.OLD, "Profetas Maiores", "🕯️", listOf("Lucas 4:17-21", "Romanos 10:16-21")),
        BibleBook("jer", "Jeremias", 52, Testament.OLD, "Profetas Maiores", "💧", listOf("Hebreus 8:8-12", "2 Coríntios 3:6")),
        BibleBook("lam", "Lamentações", 5, Testament.OLD, "Profetas Maiores", "🌑", listOf("Mateus 5:4", "Salmos 30:5")),
        BibleBook("ezq", "Ezequiel", 48, Testament.OLD, "Profetas Maiores", "🌀", listOf("João 3:5-8", "Apocalipse 21:1-5")),
        BibleBook("dan", "Daniel", 12, Testament.OLD, "Profetas Maiores", "🦁", listOf("Hebreus 11:33-34", "Mateus 24:15")),

        // Profetas Menores
        BibleBook("ose", "Oséias", 14, Testament.OLD, "Profetas Menores", "🌱", listOf("Romanos 9:25-26", "1 Pedro 2:10")),
        BibleBook("joe", "Joel", 3, Testament.OLD, "Profetas Menores", "🌬️", listOf("Atos 2:16-21", "Romanos 10:13")),
        BibleBook("amo", "Amós", 9, Testament.OLD, "Profetas Menores", "📐", listOf("Tiago 1:27", "Miquéias 6:8")),
        BibleBook("oba", "Obadias", 1, Testament.OLD, "Profetas Menores", "⛰️", listOf("Lucas 14:11", "1 Pedro 5:5")),
        BibleBook("jon", "Jonas", 4, Testament.OLD, "Profetas Menores", "🐋", listOf("Mateus 12:39-41", "Lucas 11:29-32")),
        BibleBook("miq", "Miquéias", 7, Testament.OLD, "Profetas Menores", "🌿", listOf("Mateus 2:5-6", "Romanos 8:31-34")),
        BibleBook("nau", "Naum", 3, Testament.OLD, "Profetas Menores", "🌩️", listOf("Romanos 10:15", "Salmos 18:1-6")),
        BibleBook("hab", "Habacuque", 3, Testament.OLD, "Profetas Menores", "🔭", listOf("Romanos 1:17", "Hebreus 10:38")),
        BibleBook("sof", "Sofonias", 3, Testament.OLD, "Profetas Menores", "🔔", listOf("1 Tessalonicenses 5:1-11", "Zefanias 3:17")),
        BibleBook("age", "Ageu", 2, Testament.OLD, "Profetas Menores", "🏛️", listOf("1 Coríntios 3:16-17", "Hebreus 12:26-29")),
        BibleBook("zac", "Zacarias", 14, Testament.OLD, "Profetas Menores", "🐎", listOf("João 12:14-16", "João 19:37")),
        BibleBook("mal", "Malaquias", 4, Testament.OLD, "Profetas Menores", "☀️", listOf("Lucas 1:17", "Mateus 11:10")),

        // Evangelhos e Atos
        BibleBook("mat", "Mateus", 28, Testament.NEW, "Evangelhos e Atos", "📖", listOf("Marcos 1", "Lucas 1", "João 20:30-31")),
        BibleBook("mrc", "Marcos", 16, Testament.NEW, "Evangelhos e Atos", "⚡", listOf("Mateus 3", "Lucas 4", "Atos 10:38")),
        BibleBook("luc", "Lucas", 24, Testament.NEW, "Evangelhos e Atos", "🩺", listOf("Atos 1:1-5", "João 1:1-18")),
        BibleBook("joa", "João", 21, Testament.NEW, "Evangelhos e Atos", "☀️", listOf("1 João 1:1-4", "Colossenses 1:15-20")),
        BibleBook("ato", "Atos", 28, Testament.NEW, "Evangelhos e Atos", "🔥", listOf("Romanos 1:16", "Efésios 2:19-22")),

        // Epístolas Paulinas
        BibleBook("rom", "Romanos", 16, Testament.NEW, "Epístolas Paulinas", "✉️", listOf("Gálatas 2:16-21", "Efésios 2:8-10")),
        BibleBook("1co", "1 Coríntios", 16, Testament.NEW, "Epístolas Paulinas", "🧩", listOf("2 Coríntios 5:17", "1 Coríntios 13")),
        BibleBook("2co", "2 Coríntios", 13, Testament.NEW, "Epístolas Paulinas", "🏺", listOf("Romanos 8:18-25", "Filipenses 3:7-11")),
        BibleBook("gal", "Gálatas", 6, Testament.NEW, "Epístolas Paulinas", "🌿", listOf("Romanos 3:21-28", "Efésios 5:22-23")),
        BibleBook("efe", "Efésios", 6, Testament.NEW, "Epístolas Paulinas", "🛡️", listOf("Colossenses 1-3", "1 Pedro 2:4-10")),
        BibleBook("flp", "Filipenses", 4, Testament.NEW, "Epístolas Paulinas", " joy"[1], listOf("Colossenses 3:1-4", "1 Tessalonicenses 5:16-18")),
        BibleBook("col", "Colossenses", 4, Testament.NEW, "Epístolas Paulinas", "👑", listOf("Efésios 1:15-23", "Hebreus 1:1-4")),
        BibleBook("1ts", "1 Tessalonicenses", 5, Testament.NEW, "Epístolas Paulinas", "🌅", listOf("2 Tessalonicenses 1-2", "1 Coríntios 15:51-57")),
        BibleBook("2ts", "2 Tessalonicenses", 3, Testament.NEW, "Epístolas Paulinas", "⏳", listOf("Mateus 24:29-31", "2 Pedro 3:8-13")),
        BibleBook("1tm", "1 Timóteo", 6, Testament.NEW, "Epístolas Paulinas", "🕯️", listOf("2 Timóteo 1-4", "Tito 1-2")),
        BibleBook("2tm", "2 Timóteo", 4, Testament.NEW, "Epístolas Paulinas", "🏅", listOf("2 Timóteo 3:16-17", "Hebreus 12:1-2")),
        BibleBook("tit", "Tito", 3, Testament.NEW, "Epístolas Paulinas", "🌱", listOf("Tiago 2:14-26", "1 Pedro 2:11-17")),
        BibleBook("flm", "Filemom", 1, Testament.NEW, "Epístolas Paulinas", "🤝", listOf("Colossenses 4:9", "Mateus 18:21-35")),

        // Epístolas Gerais e Apocalipse
        BibleBook("heb", "Hebreus", 13, Testament.NEW, "Epístolas Gerais e Apocalipse", "⚓", listOf("Levítico 16", "Salmos 110", "Romanos 8:34")),
        BibleBook("tia", "Tiago", 5, Testament.NEW, "Epístolas Gerais e Apocalipse", "⚖️", listOf("Mateus 5-7", "1 João 3:17-18")),
        BibleBook("1pe", "1 Pedro", 5, Testament.NEW, "Epístolas Gerais e Apocalipse", "🪨", listOf("Isaías 53", "Tiago 1:2-4")),
        BibleBook("2pe", "2 Pedro", 3, Testament.NEW, "Epístolas Gerais e Apocalipse", "🔭", listOf("Judas 1:17-23", "2 Timóteo 3:1-5")),
        BibleBook("1jo", "1 João", 5, Testament.NEW, "Epístolas Gerais e Apocalipse", "❤️", listOf("João 13:34-35", "João 15:9-17")),
        BibleBook("2jo", "2 João", 1, Testament.NEW, "Epístolas Gerais e Apocalipse", "🕊️", listOf("3 João 1:1-4", "2 João 1:6")),
        BibleBook("3jo", "3 João", 1, Testament.NEW, "Epístolas Gerais e Apocalipse", "📬", listOf("Romanos 12:13", "3 João 1:11")),
        BibleBook("jud", "Judas", 1, Testament.NEW, "Epístolas Gerais e Apocalipse", "🔥", listOf("2 Pedro 2", "Efésios 6:10-18")),
        BibleBook("apo", "Apocalipse", 22, Testament.NEW, "Epístolas Gerais e Apocalipse", "👑", listOf("Daniel 7", "Ezequiel 1", "Isaías 65:17-25"))
    ).map { book ->
        when (book.id) {
            "slm" -> book.copy(iconEmoji = "🎶")
            "flp" -> book.copy(iconEmoji = "☀️")
            else -> book
        }
    }

    fun sectionsFor(testament: Testament): List<String> =
        books.filter { it.testament == testament }.map { it.section }.distinct()

    fun booksFor(testament: Testament, section: String): List<BibleBook> =
        books.filter { it.testament == testament && it.section == section }
}

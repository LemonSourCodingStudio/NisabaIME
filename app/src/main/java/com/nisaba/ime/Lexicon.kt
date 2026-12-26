package com.nisaba.ime

data class SignEntry(val input: String, val sign: String, val language: String, val note: String = "")

/**
 * Starter lexicon for the prototype. The same transliteration may have
 * multiple readings/signs; candidates are intentionally kept separate.
 * This is a starter mapping, not a scholarly-complete sign list.
 */
object Lexicon {
    val entries = listOf(
        SignEntry("a", "𒀀", "Sumerian", "a"),
        SignEntry("an", "𒀭", "Sumerian", "AN / dingir"),
        SignEntry("dingir", "𒀭", "Sumerian", "神；AN"),
        SignEntry("ki", "𒆠", "Sumerian", "土地；地点"),
        SignEntry("lugal", "𒈗", "Sumerian", "国王"),
        SignEntry("nin", "𒊩𒌆", "Sumerian", "女主人；王妃"),
        SignEntry("dumu", "𒌉", "Sumerian", "子女"),
        SignEntry("e2", "𒂍", "Sumerian", "房屋"),
        SignEntry("é", "𒂍", "Sumerian", "房屋"),
        SignEntry("kur", "𒆳", "Sumerian", "山地；异邦"),
        SignEntry("ur", "𒌨", "Sumerian", "狗；Ur 的读音之一"),
        SignEntry("udu", "𒇻", "Sumerian", "羊"),
        SignEntry("ĝeš", "𒄑", "Sumerian", "木；树"),
        SignEntry("ĝe", "𒄀", "Sumerian", "ĝe"),
        SignEntry("mu", "𒈬", "Sumerian", "名字；年"),
        SignEntry("na", "𒈾", "Sumerian", "na"),
        SignEntry("še", "𒊺", "Sumerian", "大麦"),
        SignEntry("šu", "𒋗", "Sumerian", "手"),
        SignEntry("gal", "𒃲", "Sumerian", "大"),
        SignEntry("udu", "𒇻", "Sumerian", "羊"),
        SignEntry("ša", "𒊭", "Akkadian", "ša"),
        SignEntry("šarru", "𒈗", "Akkadian", "国王"),
        SignEntry("ilu", "𒀭", "Akkadian", "神"),
        SignEntry("bēlu", "𒂗", "Akkadian", "主；主人"),
        SignEntry("mātu", "𒆳", "Akkadian", "土地；国家"),
        SignEntry("ṭuppu", "𒁾", "Akkadian", "泥板"),
        SignEntry("ummānu", "𒉡", "Akkadian", "工匠；学者"),
        SignEntry("awīlu", "𒇽", "Akkadian", "人；男子"),
        SignEntry("qātu", "𒋗", "Akkadian", "手"),
        SignEntry("ēkallu", "𒂍", "Akkadian", "宫殿"),
        SignEntry("abum", "𒀊", "Akkadian", "父亲"),
        SignEntry("māru", "𒌉", "Akkadian", "儿子"),
        SignEntry("šamû", "𒀭", "Akkadian", "天空"),
        SignEntry("ummu", "𒌆", "Akkadian", "母亲"),
        SignEntry("rabû", "𒃲", "Akkadian", "伟大的")
    )

    fun candidates(query: String, mode: String): List<SignEntry> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase()
        val filtered = entries.filter {
            (mode == "全部" || it.language == mode) &&
            (it.input.lowercase() == q || it.input.lowercase().startsWith(q))
        }
        return filtered.sortedWith(compareBy<SignEntry> { if (it.input.equals(q, true)) 0 else 1 }
            .thenBy { it.input.length }).distinctBy { it.sign + it.input }
    }
}

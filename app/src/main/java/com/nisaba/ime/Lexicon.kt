package com.nisaba.ime

data class SignEntry(
    val input: String,
    val sign: String,
    val language: String,
    val note: String = ""
)

/**
 * Starter transliteration lexicon for Nisaba.
 * Entries are practical input aliases, not a complete scholarly sign list.
 * A transliteration may map to more than one sign/value in real texts.
 */
object Lexicon {
    val entries = listOf(
        // Sumerian: common signs and logograms
        SignEntry("a", "𒀀", "Sumerian", "a；水"),
        SignEntry("an", "𒀭", "Sumerian", "AN；天；神"),
        SignEntry("dingir", "𒀭", "Sumerian", "神；AN"),
        SignEntry("en", "𒂗", "Sumerian", "主人；祭司"),
        SignEntry("e", "𒂍", "Sumerian", "E；房屋的读音之一"),
        SignEntry("e2", "𒂍", "Sumerian", "房屋"),
        SignEntry("é", "𒂍", "Sumerian", "房屋"),
        SignEntry("ki", "𒆠", "Sumerian", "土地；地点"),
        SignEntry("lugal", "𒈗", "Sumerian", "国王"),
        SignEntry("nin", "𒊩𒌆", "Sumerian", "女主人；王妃"),
        SignEntry("dumu", "𒌉", "Sumerian", "子女"),
        SignEntry("kur", "𒆳", "Sumerian", "山地；异邦"),
        SignEntry("ur", "𒌨", "Sumerian", "UR"),
        SignEntry("udu", "𒇻", "Sumerian", "羊"),
        SignEntry("ĝeš", "𒄑", "Sumerian", "木；树"),
        SignEntry("nges", "𒄑", "Sumerian", "ĝeš 的 ASCII 输入别名"),
        SignEntry("ĝe", "𒄀", "Sumerian", "ĝe"),
        SignEntry("nge", "𒄀", "Sumerian", "ĝe 的 ASCII 输入别名"),
        SignEntry("ĝ", "𒄀", "Sumerian", "ĝ"),
        SignEntry("ng", "𒄀", "Sumerian", "ĝ 的 ASCII 输入别名"),
        SignEntry("mu", "𒈬", "Sumerian", "名字；年"),
        SignEntry("na", "𒈾", "Sumerian", "na"),
        SignEntry("še", "𒊺", "Sumerian", "大麦"),
        SignEntry("she", "𒊺", "Sumerian", "še 的 ASCII 输入别名"),
        SignEntry("šu", "𒋗", "Sumerian", "手"),
        SignEntry("shu", "𒋗", "Sumerian", "šu 的 ASCII 输入别名"),
        SignEntry("gal", "𒃲", "Sumerian", "大"),
        SignEntry("igi", "𒅆", "Sumerian", "眼"),
        SignEntry("du", "𒁺", "Sumerian", "行走；建造"),
        SignEntry("gu", "𒄖", "Sumerian", "gu"),
        SignEntry("kur", "𒆳", "Sumerian", "山地；异邦"),
        SignEntry("geme2", "𒊩", "Sumerian", "女奴"),
        SignEntry("ama", "𒂼", "Sumerian", "母亲"),
        SignEntry("adda", "𒀜", "Sumerian", "父亲；adda"),
        SignEntry("urim", "𒋀", "Sumerian", "Urim 的传统写法之一"),

        // Akkadian: common words and logographic conventions
        SignEntry("ša", "𒊭", "Akkadian", "关系代词/属格连接词 ša"),
        SignEntry("sha", "𒊭", "Akkadian", "ša 的 ASCII 输入别名"),
        SignEntry("šarru", "𒈗", "Akkadian", "国王；词典式转写"),
        SignEntry("sharru", "𒈗", "Akkadian", "šarru 的 ASCII 输入别名"),
        SignEntry("ilu", "𒀭", "Akkadian", "神"),
        SignEntry("ilum", "𒀭", "Akkadian", "神；词尾形式"),
        SignEntry("bēlu", "𒂗", "Akkadian", "主；主人"),
        SignEntry("belu", "𒂗", "Akkadian", "bēlu 的 ASCII 输入别名"),
        SignEntry("mātu", "𒆳", "Akkadian", "土地；国家"),
        SignEntry("mat(u)", "𒆳", "Akkadian", "mātu 的简化输入别名"),
        SignEntry("ṭuppu", "𒁾", "Akkadian", "泥板"),
        SignEntry("tuppu", "𒁾", "Akkadian", "ṭuppu 的 ASCII 输入别名"),
        SignEntry("ummānu", "𒉡", "Akkadian", "工匠；学者"),
        SignEntry("ummanu", "𒉡", "Akkadian", "ummānu 的 ASCII 输入别名"),
        SignEntry("awīlu", "𒇽", "Akkadian", "人；男子"),
        SignEntry("awilu", "𒇽", "Akkadian", "awīlu 的 ASCII 输入别名"),
        SignEntry("qātu", "𒋗", "Akkadian", "手"),
        SignEntry("qatu", "𒋗", "Akkadian", "qātu 的 ASCII 输入别名"),
        SignEntry("ēkallu", "𒂍", "Akkadian", "宫殿"),
        SignEntry("ekallu", "𒂍", "Akkadian", "ēkallu 的 ASCII 输入别名"),
        SignEntry("abum", "𒀊", "Akkadian", "父亲"),
        SignEntry("māru", "𒌉", "Akkadian", "儿子"),
        SignEntry("maru", "𒌉", "Akkadian", "māru 的 ASCII 输入别名"),
        SignEntry("šamû", "𒀭", "Akkadian", "天空"),
        SignEntry("shamu", "𒀭", "Akkadian", "šamû 的 ASCII 输入别名"),
        SignEntry("ummu", "𒌆", "Akkadian", "母亲"),
        SignEntry("rabû", "𒃲", "Akkadian", "伟大的"),
        SignEntry("rabu", "𒃲", "Akkadian", "rabû 的 ASCII 输入别名"),
        SignEntry("bītu", "𒂍", "Akkadian", "房屋"),
        SignEntry("bitu", "𒂍", "Akkadian", "bītu 的 ASCII 输入别名"),
        SignEntry("malku", "𒈗", "Akkadian", "王；统治者")
    )

    fun candidates(query: String, mode: String): List<SignEntry> {
        if (query.isBlank()) return emptyList()
        val q = query.trim().lowercase()
        return entries.asSequence()
            .filter { mode == "全部" || it.language == mode }
            .filter { it.input.lowercase().startsWith(q) }
            .sortedWith(
                compareBy<SignEntry> { if (it.input.equals(q, ignoreCase = true)) 0 else 1 }
                    .thenBy { it.input.length }
                    .thenBy { it.input }
            )
            .distinctBy { "${it.input}|${it.sign}|${it.language}" }
            .toList()
    }
}

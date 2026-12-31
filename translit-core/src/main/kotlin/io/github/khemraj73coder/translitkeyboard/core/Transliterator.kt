// SPDX-License-Identifier: LicenseRef-KRB-Proprietary-Source-Available
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.translitkeyboard.core

import kotlinx.serialization.json.*
import java.util.concurrent.ConcurrentHashMap

enum class Mode { STRICT, LENIENT }

/** Kotlin port of nepali_translit.engine. JSON resources are the shared source of truth. */
object Transliterator {
    private val json = Json { ignoreUnknownKeys = true }
    private fun resource(name: String) = javaClass.classLoader.getResourceAsStream(name)?.bufferedReader()?.use { it.readText() } ?: error("Missing $name")
    private val mapping by lazy { json.parseToJsonElement(resource("mapping.json")).jsonObject }
    private val dictionary by lazy { json.parseToJsonElement(resource("dictionary.json")).jsonObject.mapValues { it.value.jsonPrimitive.content } }
    private val corrections by lazy { json.parseToJsonElement(resource("orthography_corrections.json")).jsonObject.mapValues { it.value.jsonPrimitive.content } }
    private fun section(key: String) = mapping.getValue(key).jsonObject.mapValues { it.value.jsonPrimitive.content }
    private val vowels by lazy { section("vowels") }
    private val consonants by lazy { section("consonants") }
    private val matras by lazy { section("matras") }
    private val special by lazy { section("special") }
    private val pattern = Regex("(\\{[^}]*\\}|https?://\\S+|www\\.\\S+|[A-Za-z~]+(?:'[A-Za-z]+)?|\\d+(?:[.,:/-]\\d+)*|\\s+|[^A-Za-z]+)")
    private val locative = Regex("(?i)\\b([a-z]+)(\\s+)ma\\b")
    // The mapping is immutable for the lifetime of the process. Prepare its
    // longest-first token order once instead of sorting it for every typed word.
    private val wordMapping by lazy { vowels + consonants + special }
    private val wordKeys by lazy { wordMapping.keys.sortedByDescending { it.length } }
    private fun tokenize(input: String, keys: List<String>): List<String> {
        val out=mutableListOf<String>(); var i=0
        while(i<input.length) { val k=keys.firstOrNull { input.startsWith(it,i) }; if(k==null){out+=input[i].toString();i++}else{out+=k;i+=k.length} }
        return out
    }
    private fun correct(value:String)=corrections[value]?:value
    private fun word(source:String, mode:Mode):String {
        var s=source.replace("M","ṃ").replace("H","ḥ").lowercase()
        dictionary[s]?.let{return it}
        if(mode==Mode.LENIENT) s=when {
            s.endsWith("chu")&&s.length>3 -> s.dropLast(3)+"chhu"
            s.endsWith("chan")&&s.length>4 -> s.dropLast(4)+"chhan"
            s.endsWith("cha")&&s.length>3 -> s.dropLast(3)+"chha"
            else -> s
        }
        val ts=tokenize(s,wordKeys); val out=StringBuilder(); var i=0
        while(i<ts.size) {
            val t=ts[i]; val next=ts.getOrNull(i+1)
            when {
                consonants.containsKey(t) -> { out.append(consonants.getValue(t)); if(next!=null&&vowels.containsKey(next)){if(next!="a")out.append(matras.getValue(next));i+=2}else{if(next!=null&&consonants.containsKey(next))out.append('्');i++} }
                vowels.containsKey(t) -> {out.append(vowels.getValue(t));i++}
                special.containsKey(t) -> {out.append(special.getValue(t));i++}
                else -> {out.append(t);i++}
            }
        }
        return out.toString().removeSuffix("अ")
    }
    fun translit(text:String, mode:Mode=Mode.LENIENT, userDict:Map<String,String> = emptyMap()):String {
        val custom=userDict.mapKeys{it.key.lowercase()}
        val prepared=locative.replace(text) { m ->
            val key=(m.groupValues[1]+"ma").lowercase()
            custom[key]?:dictionary[key]?.let(::correct)?:m.value
        }
        return pattern.replace(prepared) { m ->
            val token=m.value
            when {
                special.containsKey(token) -> special.getValue(token)
                token.startsWith("{")||token.startsWith("http://")||token.startsWith("https://")||token.startsWith("www.") -> token
                token.firstOrNull()?.isDigit()==true -> token
                token.firstOrNull()?.isLetter()!=true||token.firstOrNull()?.code?.let{it<128}!=true -> token.map{special[it.toString()]?:it.toString()}.joinToString("")
                else -> { val key=token.lowercase(); custom[key]?:correct(dictionary[key]?:word(token,mode)) }
            }
        }
    }
}

// SPDX-License-Identifier: LicenseRef-KRB-Proprietary-Source-Available
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.translitkeyboard.core
import kotlinx.serialization.json.*
import kotlin.test.Test
import kotlin.test.assertEquals
class ConformanceTest {
 @Test fun everySharedVectorPasses() {
  val raw=javaClass.classLoader.getResourceAsStream("test-vectors.json")!!.bufferedReader().use{it.readText()}
  Json.parseToJsonElement(raw).jsonArray.forEach { row ->
   val v=row.jsonObject;val input=v.getValue("input").jsonPrimitive.content
   assertEquals(v.getValue("expected").jsonPrimitive.content,Transliterator.translit(input),"input=$input")
  }
 }
 @Test fun strictAndLenientAreDistinct() {
  assertEquals("जान्चु",Transliterator.translit("jaanchu",Mode.STRICT))
  assertEquals("जान्छु",Transliterator.translit("jaanchu",Mode.LENIENT))
 }
 @Test fun customDictionaryWins(){assertEquals("नमस्कार",Transliterator.translit("namaste",userDict=mapOf("namaste" to "नमस्कार")))}
 @Test fun protectedTextPassesThrough(){val x=Transliterator.translit("hello {World} https://example.com 2026 😊");listOf("{World}","https://example.com","2026","😊").forEach{assert(x.contains(it))}}
}

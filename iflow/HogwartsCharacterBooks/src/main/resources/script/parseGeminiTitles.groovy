/*
 * parseGeminiTitles.groovy
 * Integration Suite iFlow: HogwartsCharacterBooks (assignment flow 4), step 2.
 *
 * Input body : Gemini generateContent response JSON.
 * Output     : property p_appeared_titles = JSON array of book titles the character appears in.
 *              Body is left unchanged (next step calls Hogwarts /books).
 *
 * Mirrors the extractText()/parseTitles() logic in server/gemini.js.
 */
import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.json.JsonOutput

Message processData(Message message) {
    def resp = new JsonSlurper().parseText(message.getBody(String) ?: '{}')

    String text = ''
    try {
        def parts = resp.candidates[0].content.parts
        text = parts.collect { it.text ?: '' }.join('').trim()
    } catch (ignored) { text = '' }

    // Strip code fences and isolate the JSON array.
    text = text.replaceAll(/(?i)^```(?:json)?/, '').replaceAll(/```$/, '').trim()
    int s = text.indexOf('[')
    int e = text.lastIndexOf(']')
    if (s != -1 && e != -1 && e > s) text = text.substring(s, e + 1)

    def titles = []
    try {
        def arr = new JsonSlurper().parseText(text)
        if (arr instanceof List) titles = arr.findAll { it instanceof String }
    } catch (ignored) { titles = [] }

    message.setProperty('p_appeared_titles', JsonOutput.toJson(titles))
    return message
}

/*
 * mapBooks.groovy
 * Integration Suite iFlow: HogwartsCharacterBooks (assignment flow 4), step 3 (final).
 *
 * Input body : Hogwarts API /books response -> { data:[ {title, author, cover, summary, ...}, ... ] }
 * Properties : p_appeared_titles (JSON array of titles from Gemini), p_character_name
 * Output body: { data:[ <full book objects the character appears in> ], meta:{ character, source } }
 *
 * Mirrors the title->book mapping in server/server.js.
 */
import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.json.JsonOutput

Message processData(Message message) {
    def books = new JsonSlurper().parseText(message.getBody(String) ?: '{"data":[]}')
    def all = (books instanceof Map && books.data != null) ? books.data : books

    def appeared = new JsonSlurper().parseText((message.getProperty('p_appeared_titles') ?: '[]').toString())
    def wanted = (appeared as List).collect { it.toString().toLowerCase() } as Set

    def matched = all.findAll { it.title && wanted.contains(it.title.toString().toLowerCase()) }

    def out = [
        data: matched,
        meta: [ character: message.getProperty('p_character_name'), source: 'gemini' ]
    ]

    message.setBody(JsonOutput.toJson(out))
    message.setHeader('Content-Type', 'application/json')
    return message
}

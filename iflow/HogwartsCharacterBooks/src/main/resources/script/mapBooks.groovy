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

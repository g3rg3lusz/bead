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

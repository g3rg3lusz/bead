import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.json.JsonOutput

Message processData(Message message) {
    String name = (message.getProperty('p_character_name') ?: '').toString()
    def titles = new JsonSlurper().parseText((message.getProperty('p_book_titles') ?: '[]').toString())

    def numbered = titles.withIndex().collect { t, i -> "${i + 1}. ${t}" }.join('\n')

    def prompt = """You are a Harry Potter expert. The seven canonical novels are:
${numbered}

Determine in which of these seven books the character "${name}" appears (is mentioned or present in the story).

Respond with ONLY a JSON array of the exact book titles from the list above in which the character appears, e.g. ["Harry Potter and the Philosopher's Stone"]. If the character appears in none, respond with []. No prose, no code fences."""

    def requestBody = [
        contents        : [[ parts: [[ text: prompt ]] ]],
        generationConfig: [ temperature: 0, responseMimeType: 'application/json' ]
    ]

    message.setBody(JsonOutput.toJson(requestBody))
    message.setHeader('Content-Type', 'application/json')
    message.setHeader('x-goog-api-key', '{{GEMINI_API_KEY}}')
    return message
}

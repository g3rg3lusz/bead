/*
 * buildGeminiRequest.groovy
 * Integration Suite iFlow: HogwartsCharacterBooks (assignment flow 4), step 1.
 *
 * Input    : property p_character_name (set earlier from the Hogwarts character lookup),
 *            property p_book_titles (JSON array of the 7 canonical book titles)
 * Output   : request body for the Gemini generateContent call, and the API key header.
 *
 * The API key is read from an EXTERNALIZED / SECURE PARAMETER ({{GEMINI_API_KEY}}) so it is
 * never hard-coded in the flow. See iflow/README.md for how to configure it.
 */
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
    // The HTTP receiver adapter adds the key header from the externalized parameter;
    // this header is a fallback if you choose to set it in a Content Modifier instead.
    message.setHeader('x-goog-api-key', '{{GEMINI_API_KEY}}')
    return message
}

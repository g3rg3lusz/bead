/*
 * storeCharacterName.groovy
 * Integration Suite iFlow: HogwartsCharacterBooks (assignment flow 4), step after character lookup.
 *
 * Input body : Hogwarts API single-character response -> { data:{ name, ... } }  (or the object itself)
 * Output     : property p_character_name set to the character's name. Body unchanged.
 */
import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper

Message processData(Message message) {
    def parsed = new JsonSlurper().parseText(message.getBody(String) ?: '{}')
    def character = (parsed instanceof Map && parsed.data != null) ? parsed.data : parsed
    message.setProperty('p_character_name', character?.name ?: '')
    return message
}

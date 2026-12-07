import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper

Message processData(Message message) {
    def parsed = new JsonSlurper().parseText(message.getBody(String) ?: '{}')
    def character = (parsed instanceof Map && parsed.data != null) ? parsed.data : parsed
    message.setProperty('p_character_name', character?.name ?: '')
    return message
}

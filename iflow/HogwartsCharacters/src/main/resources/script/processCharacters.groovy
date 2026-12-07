/*
 * processCharacters.groovy
 * Integration Suite iFlow: HogwartsCharacters (covers assignment flows 1-3).
 *
 * Input body : JSON from the Hogwarts API /characters call -> { data:[...], meta:{...} }
 *              (when a house filter is active the iFlow collects the FULL character set via a
 *               Looping Process Call before this step — see iflow/README.md)
 * Properties : p_page, p_page_size, p_search, p_houses (comma-separated, may be empty)
 * Output body: { data:[...], meta:{ page, page_size, total_pages, total_records, search, houses } }
 *
 * This mirrors server/hogwarts.js queryCharacters() so the local emulation and the real
 * iFlow produce identical results.
 */
import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.json.JsonOutput

Message processData(Message message) {
    def body = message.getBody(String) ?: '{"data":[]}'
    def parsed = new JsonSlurper().parseText(body)
    def all = (parsed instanceof Map && parsed.data != null) ? parsed.data : parsed

    int page     = (message.getProperty('p_page')      ?: '1').toString().toInteger()
    int pageSize = (message.getProperty('p_page_size') ?: '20').toString().toInteger()
    String search = (message.getProperty('p_search')   ?: '').toString().trim()
    String housesProp = (message.getProperty('p_houses') ?: '').toString().trim()

    def houses = housesProp ? housesProp.split(',').collect { it.trim() }.findAll { it } as Set : [] as Set

    def filtered = all
    if (search) {
        def term = search.toLowerCase()
        filtered = filtered.findAll { (it.name ?: '').toString().toLowerCase().contains(term) }
    }
    if (houses) {
        filtered = filtered.findAll { it.house && houses.contains(it.house) }
    }

    int total = filtered.size()
    pageSize = Math.max(1, Math.min(pageSize, 100))
    int totalPages = Math.max(1, (int) Math.ceil(total / (double) pageSize))
    page = Math.min(Math.max(1, page), totalPages)
    int start = (page - 1) * pageSize
    int end = Math.min(start + pageSize, total)
    def pageData = (start < total) ? filtered.subList(start, end) : []

    def out = [
        data: pageData,
        meta: [
            page         : page,
            page_size    : pageSize,
            total_pages  : totalPages,
            total_records: total,
            search       : search ?: null,
            houses       : houses as List
        ]
    ]

    message.setBody(JsonOutput.toJson(out))
    message.setHeader('Content-Type', 'application/json')
    return message
}

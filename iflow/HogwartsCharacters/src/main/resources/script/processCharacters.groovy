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

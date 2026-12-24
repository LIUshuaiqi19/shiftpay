package com.shuaiqi.shiftpay.io

import org.xml.sax.Attributes
import org.xml.sax.helpers.DefaultHandler
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.xml.parsers.SAXParserFactory

/**
 * 不依赖 POI 的极简 xlsx 读写（POI 在 Android 上依赖 AWT/StAX，跑不起来）。
 * 读：SAX 解析 zip 内的 xml；写：拼 OOXML，Excel / WPS 均可直接打开。
 */
object Xlsx {

    data class Cell(val text: String, val num: Double?)

    class Sheet(val name: String, val rows: List<Map<Int, Cell>>) {
        /** 取某行某列（1-based） */
        fun cell(r: Int, c: Int): Cell? = rows.getOrNull(r - 1)?.get(c)
    }

    // ---------------- 读 ----------------

    /** namespaceAware=false 时 localName 为空，名称在 qName 里且可能带前缀 */
    private fun tag(localName: String?, qName: String?): String {
        val n = if (!localName.isNullOrEmpty()) localName else (qName ?: "")
        return n.substringAfter(':')
    }

    private fun attr(a: Attributes?, key: String): String? {
        if (a == null) return null
        for (i in 0 until a.length) {
            val ln = a.getLocalName(i)
            val qn = a.getQName(i) ?: ""
            if ((ln != null && ln == key) || qn == key || qn.substringAfter(':') == key) {
                return a.getValue(i)
            }
        }
        return null
    }

    fun read(input: InputStream): List<Sheet> {
        val files = HashMap<String, ByteArray>()
        ZipInputStream(input).use { zip ->
            var e: ZipEntry? = zip.nextEntry
            while (e != null) {
                if (!e.isDirectory) {
                    val bos = ByteArrayOutputStream()
                    val buf = ByteArray(8192)
                    while (true) {
                        val n = zip.read(buf)
                        if (n <= 0) break
                        bos.write(buf, 0, n)
                    }
                    files[e.name] = bos.toByteArray()
                }
                zip.closeEntry()
                e = zip.nextEntry
            }
        }

        val shared = readSharedStrings(files["xl/sharedStrings.xml"])
        val rels = readRels(files["xl/_rels/workbook.xml.rels"])
        val order = readWorkbook(files["xl/workbook.xml"], rels)

        val out = mutableListOf<Sheet>()
        for ((name, target) in order) {
            val key = if (target.startsWith("xl/")) target else "xl/$target"
            val bytes = files[key] ?: files[key.replace("//", "/")] ?: continue
            out.add(Sheet(name, readSheet(bytes, shared)))
        }
        return out
    }

    private fun readSharedStrings(bytes: ByteArray?): List<String> {
        if (bytes == null) return emptyList()
        val list = mutableListOf<String>()
        val handler = object : DefaultHandler() {
            private val sb = StringBuilder()
            private var inT = false
            override fun startElement(uri: String?, localName: String?, qName: String?, a: Attributes?) {
                when (tag(localName, qName)) {
                    "si" -> sb.setLength(0)
                    "t" -> inT = true
                }
            }
            override fun characters(ch: CharArray, start: Int, length: Int) {
                if (inT) sb.append(ch, start, length)
            }
            override fun endElement(uri: String?, localName: String?, qName: String?) {
                when (tag(localName, qName)) {
                    "t" -> inT = false
                    "si" -> list.add(sb.toString())
                }
            }
        }
        parse(bytes, handler)
        return list
    }

    private fun readRels(bytes: ByteArray?): Map<String, String> {
        if (bytes == null) return emptyMap()
        val map = HashMap<String, String>()
        val handler = object : DefaultHandler() {
            override fun startElement(uri: String?, localName: String?, qName: String?, a: Attributes?) {
                if (tag(localName, qName) == "Relationship") {
                    val id = attr(a, "Id") ?: return
                    val target = attr(a, "Target") ?: return
                    map[id] = target.removePrefix("/")
                }
            }
        }
        parse(bytes, handler)
        return map
    }

    private fun readWorkbook(bytes: ByteArray?, rels: Map<String, String>): List<Pair<String, String>> {
        if (bytes == null) return emptyList()
        val list = mutableListOf<Pair<String, String>>()
        val handler = object : DefaultHandler() {
            override fun startElement(uri: String?, localName: String?, qName: String?, a: Attributes?) {
                if (tag(localName, qName) == "sheet") {
                    val name = attr(a, "name") ?: return
                    val rid = attr(a, "id") ?: return
                    val target = rels[rid] ?: return
                    list.add(name to target)
                }
            }
        }
        parse(bytes, handler)
        return list
    }

    private fun readSheet(bytes: ByteArray, shared: List<String>): List<Map<Int, Cell>> {
        val rows = ArrayList<LinkedHashMap<Int, Cell>>()
        val handler = object : DefaultHandler() {
            private var rowIdx = 0
            private var colIdx = 0
            private var type: String? = null
            private val sb = StringBuilder()
            private var inV = false
            private var inT = false

            override fun startElement(uri: String?, localName: String?, qName: String?, a: Attributes?) {
                when (tag(localName, qName)) {
                    "row" -> {
                        val r = attr(a, "r")?.toIntOrNull()
                        rowIdx = r ?: (rowIdx + 1)
                        while (rows.size < rowIdx) rows.add(LinkedHashMap())
                    }
                    "c" -> {
                        colIdx = colOf(attr(a, "r"))
                        type = attr(a, "t")
                        sb.setLength(0)
                    }
                    "v" -> { inV = true; sb.setLength(0) }
                    "t" -> { inT = true }
                }
            }

            override fun characters(ch: CharArray, start: Int, length: Int) {
                if (inV || inT) sb.append(ch, start, length)
            }

            override fun endElement(uri: String?, localName: String?, qName: String?) {
                when (tag(localName, qName)) {
                    "v" -> inV = false
                    "t" -> inT = false
                    "c" -> {
                        val raw = sb.toString()
                        if (raw.isNotEmpty() || type == "inlineStr") {
                            val cell = when {
                                type == "s" -> {
                                    val i = raw.trim().toIntOrNull() ?: -1
                                    val t = if (i in shared.indices) shared[i] else ""
                                    Cell(t, t.toDoubleOrNull())
                                }
                                type == "inlineStr" -> Cell(raw, null)
                                else -> {
                                    val n = raw.trim().toDoubleOrNull()
                                    if (n != null) Cell(fmtNum(n), n) else Cell(raw, null)
                                }
                            }
                            if (rowIdx >= 1) {
                                while (rows.size < rowIdx) rows.add(LinkedHashMap())
                                rows[rowIdx - 1][colIdx] = cell
                            }
                        }
                    }
                }
            }
        }
        parse(bytes, handler)
        return rows
    }

    private fun fmtNum(n: Double): String =
        if (n == n.toLong().toDouble()) n.toLong().toString() else n.toString()

    private fun colOf(ref: String?): Int {
        if (ref.isNullOrEmpty()) return 1
        var v = 0
        for (c in ref) {
            if (c in 'A'..'Z') v = v * 26 + (c - 'A' + 1) else break
        }
        return if (v == 0) 1 else v
    }

    private fun parse(bytes: ByteArray, handler: DefaultHandler) {
        val factory = SAXParserFactory.newInstance()
        factory.isNamespaceAware = false
        val parser = factory.newSAXParser()
        parser.parse(ByteArrayInputStream(bytes), handler)
    }

    // ---------------- 写 ----------------

    /** sheets: 名称 -> 行 -> 单元格（String / Number / null） */
    fun write(sheets: List<Pair<String, List<List<Any?>>>>): ByteArray {
        val bos = ByteArrayOutputStream()
        ZipOutputStream(bos).use { zip ->
            fun put(name: String, content: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            val sbContent = StringBuilder()
            sbContent.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            sbContent.append("""<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">""")
            sbContent.append("""<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>""")
            sbContent.append("""<Default Extension="xml" ContentType="application/xml"/>""")
            sbContent.append("""<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>""")
            sheets.indices.forEach { i ->
                sbContent.append("""<Override PartName="/xl/worksheets/sheet${i + 1}.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>""")
            }
            sbContent.append("""<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>""")
            sbContent.append("</Types>")
            put("[Content_Types].xml", sbContent.toString())

            put(
                "_rels/.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>"""
            )

            val wb = StringBuilder()
            wb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            wb.append("""<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets>""")
            sheets.forEachIndexed { i, s ->
                wb.append("""<sheet name="${esc(s.first)}" sheetId="${i + 1}" r:id="rId${i + 1}"/>""")
            }
            wb.append("</sheets></workbook>")
            put("xl/workbook.xml", wb.toString())

            val rel = StringBuilder()
            rel.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            rel.append("""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""")
            sheets.indices.forEach { i ->
                rel.append("""<Relationship Id="rId${i + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet${i + 1}.xml"/>""")
            }
            rel.append("""<Relationship Id="rId${sheets.size + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>""")
            rel.append("</Relationships>")
            put("xl/_rels/workbook.xml.rels", rel.toString())

            put(
                "xl/styles.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><fonts count="1"><font><sz val="11"/><name val="宋体"/></font></fonts><fills count="2"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill></fills><borders count="1"><border/></borders><cellStyleXfs count="1"><xf/></cellStyleXfs><cellXfs count="1"><xf xfId="0"/></cellXfs></styleSheet>"""
            )

            sheets.forEachIndexed { si, s ->
                val xml = StringBuilder()
                xml.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
                xml.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><cols>""")
                for (c in 1..12) {
                    xml.append("""<col min="$c" max="$c" width="${if (c == 1) 12 else 9}" customWidth="1"/>""")
                }
                xml.append("</cols><sheetData>")
                s.second.forEachIndexed { ri, row ->
                    xml.append("""<row r="${ri + 1}">""")
                    row.forEachIndexed { ci, v ->
                        if (v == null) return@forEachIndexed
                        val ref = colName(ci + 1) + (ri + 1)
                        when (v) {
                            is Number -> xml.append("""<c r="$ref"><v>$v</v></c>""")
                            else -> xml.append("""<c r="$ref" t="inlineStr"><is><t xml:space="preserve">${esc(v.toString())}</t></is></c>""")
                        }
                    }
                    xml.append("</row>")
                }
                xml.append("</sheetData></worksheet>")
                put("xl/worksheets/sheet${si + 1}.xml", xml.toString())
            }
        }
        return bos.toByteArray()
    }

    private fun colName(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n > 0) {
            val r = (n - 1) % 26
            sb.insert(0, ('A' + r))
            n = (n - 1) / 26
        }
        return sb.toString()
    }

    private fun esc(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}

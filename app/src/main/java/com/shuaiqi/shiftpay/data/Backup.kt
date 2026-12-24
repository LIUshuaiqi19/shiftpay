package com.shuaiqi.shiftpay.data

import org.json.JSONObject

/** 整机备份：设置 + 所有月份的班次 / 考勤 / 收支，一个 JSON 文件拿走 */
object Backup {
    private const val VERSION = 1

    fun dump(store: Store): String {
        val kv = JSONObject()
        store.snapshot().forEach { (k, v) -> kv.put(k, v) }
        return JSONObject().apply {
            put("app", "jibanle")
            put("v", VERSION)
            put("at", System.currentTimeMillis())
            put("kv", kv)
        }.toString(2)
    }

    /** @return 恢复的键值条数，失败返回 -1 */
    fun restore(store: Store, text: String): Int {
        return try {
            val root = JSONObject(text)
            if (root.optString("app") != "jibanle") return -1
            val kv = root.optJSONObject("kv") ?: return -1
            val map = HashMap<String, String>()
            kv.keys().forEach { k -> map[k] = kv.optString(k, "") }
            if (map.isEmpty()) return -1
            store.restoreAll(map)
            map.size
        } catch (e: Exception) {
            -1
        }
    }
}

package com.aipaca.android.engine.memory

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Private app storage. Only the user-facing editor writes entries. */
class LocalMemoryStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("valkerie_local_memory", Context.MODE_PRIVATE)

    fun enabled(): Boolean = prefs.getBoolean("enabled", false)

    @Synchronized fun setEnabled(value: Boolean) {
        check(prefs.edit().putBoolean("enabled", value).commit()) { "Could not save memory setting" }
    }

    @Synchronized fun entries(): List<RecallEntry> {
        val array = JSONArray(prefs.getString("entries", "[]") ?: "[]")
        return (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            RecallEntry(obj.getLong("id"), obj.getString("text"))
        }
    }

    @Synchronized fun save(id: Long?, text: String) {
        val clean = text.trim()
        require(clean.isNotEmpty() && clean.length <= 1200)
        val list = entries().toMutableList()
        if (id == null) {
            val next = (list.maxOfOrNull { it.id } ?: 0L) + 1
            list.add(RecallEntry(next, clean))
        } else {
            val index = list.indexOfFirst { it.id == id }
            require(index >= 0)
            list[index] = RecallEntry(id, clean)
        }
        write(list)
    }

    @Synchronized fun delete(id: Long) {
        write(entries().filterNot { it.id == id })
    }

    private fun write(entries: List<RecallEntry>) {
        val array = JSONArray()
        entries.forEach { array.put(JSONObject().put("id", it.id).put("text", it.text)) }
        check(prefs.edit().putString("entries", array.toString()).commit()) { "Could not save memory" }
    }

    fun recall(query: String): String {
        if (!enabled()) return ""
        return MemoryRecall.render(MemoryRecall.select(query, entries(), true))
    }
}

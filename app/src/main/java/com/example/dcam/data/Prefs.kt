package com.example.dcam.data

import android.content.Context
import com.example.dcam.grade.GradeParams
import com.example.dcam.grade.Tone
import com.example.dcam.ui.common.Guide
import org.json.JSONArray
import org.json.JSONObject

/** A saved "My Preset": colour settings plus shooting setup, stored locally as JSON. */
data class Preset(
    val name: String,
    val params: GradeParams,
    val guide: Guide,
    val fps: Int,
    val lookName: String,
)

/** Local-only storage (SharedPreferences + files). No account, no network. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("dcam", Context.MODE_PRIVATE)
    private val lutDir = java.io.File(context.filesDir, "luts").apply { mkdirs() }

    var saveOriginal: Boolean
        get() = sp.getBoolean("save_original", true)
        set(v) = sp.edit().putBoolean("save_original", v).apply()

    var dateStamp: Boolean
        get() = sp.getBoolean("date_stamp", false)
        set(v) = sp.edit().putBoolean("date_stamp", v).apply()


    var hapticFeedback: Boolean
        get() = sp.getBoolean("haptics", true)
        set(v) = sp.edit().putBoolean("haptics", v).apply()

    var favourites: Set<String>
        get() = sp.getStringSet("favourites", emptySet())!!.toSet()
        set(v) = sp.edit().putStringSet("favourites", v).apply()

    fun presets(): List<Preset> {
        val raw = sp.getString("presets", null) ?: return emptyList()
        val arr = JSONArray(raw)
        return (0 until arr.length()).map { presetFromJson(arr.getJSONObject(it)) }
    }

    fun savePresets(list: List<Preset>) {
        val arr = JSONArray()
        list.forEach { arr.put(presetToJson(it)) }
        sp.edit().putString("presets", arr.toString()).apply()
    }

    fun lutFiles(): List<java.io.File> = lutDir.listFiles { f -> f.extension.equals("cube", true) }?.sortedBy { it.name } ?: emptyList()

    fun lutFile(name: String): java.io.File = java.io.File(lutDir, name)

    private fun presetToJson(p: Preset): JSONObject = JSONObject().apply {
        put("name", p.name)
        put("guide", p.guide.name)
        put("fps", p.fps)
        put("look", p.lookName)
        put("params", paramsToJson(p.params))
    }

    private fun presetFromJson(o: JSONObject): Preset = Preset(
        name = o.getString("name"),
        params = paramsFromJson(o.getJSONObject("params")),
        guide = runCatching { Guide.valueOf(o.getString("guide")) }.getOrDefault(Guide.NONE),
        fps = o.optInt("fps", 24),
        lookName = o.optString("look", "Natural"),
    )

    private fun paramsToJson(p: GradeParams): JSONObject = JSONObject().apply {
        put("ev", p.exposureEv.toDouble()); put("temp", p.temperature.toDouble()); put("tint", p.tint.toDouble())
        put("contrast", p.contrast.toDouble()); put("sat", p.saturation.toDouble())
        put("hi", p.highlights.toDouble()); put("sh", p.shadows.toDouble())
        put("fade", p.fade.toDouble()); put("bloom", p.bloom.toDouble()); put("vig", p.vignette.toDouble())
        put("grain", p.grain.toDouble()); put("lutMix", p.lutMix.toDouble()); put("intensity", p.intensity.toDouble())
        put("tone", p.toneStrength.toDouble())
        put("yellow", p.yellow.toDouble()); put("leak", p.leak.toDouble())
        put("scanlines", p.scanlines.toDouble()); put("flicker", p.flicker.toDouble())
        put("shadowTone", JSONArray(listOf(p.shadowTone.r, p.shadowTone.g, p.shadowTone.b)))
        put("highTone", JSONArray(listOf(p.highlightTone.r, p.highlightTone.g, p.highlightTone.b)))
    }

    private fun paramsFromJson(o: JSONObject): GradeParams {
        fun tone(key: String): Tone {
            val a = o.getJSONArray(key)
            return Tone(a.getDouble(0).toFloat(), a.getDouble(1).toFloat(), a.getDouble(2).toFloat())
        }
        return GradeParams(
            exposureEv = o.getDouble("ev").toFloat(),
            temperature = o.getDouble("temp").toFloat(),
            tint = o.getDouble("tint").toFloat(),
            contrast = o.getDouble("contrast").toFloat(),
            saturation = o.getDouble("sat").toFloat(),
            highlights = o.getDouble("hi").toFloat(),
            shadows = o.getDouble("sh").toFloat(),
            fade = o.getDouble("fade").toFloat(),
            bloom = o.getDouble("bloom").toFloat(),
            vignette = o.getDouble("vig").toFloat(),
            grain = o.getDouble("grain").toFloat(),
            lutMix = o.getDouble("lutMix").toFloat(),
            intensity = o.getDouble("intensity").toFloat(),
            toneStrength = o.getDouble("tone").toFloat(),
            yellow = o.optDouble("yellow", 0.0).toFloat(),
            leak = o.optDouble("leak", 0.0).toFloat(),
            scanlines = o.optDouble("scanlines", 0.0).toFloat(),
            flicker = o.optDouble("flicker", 0.0).toFloat(),
            shadowTone = tone("shadowTone"),
            highlightTone = tone("highTone"),
        )
    }
}

package com.example.dcam.grade

/** Category used for the Looks library tabs. */
enum class LookCategory(val label: String) {
    ALL("All"), FILM("Film"), CINEMATIC("Cinematic"), VINTAGE("Vintage"), FAVOURITES("Favourites"), LUTS("Imported LUTs")
}

/**
 * An original look. These are creative presets inspired by broad film aesthetics only:
 * no film-stock names, no manufacturer emulation.
 */
data class Look(val name: String, val category: LookCategory, val params: GradeParams)

private fun warm(v: Float) = Tone(1f + 0.05f * v, 1f + 0.01f * v, 1f - 0.08f * v)
private fun cool(v: Float) = Tone(1f - 0.05f * v, 1f, 1f + 0.10f * v)

object Looks {
    val all: List<Look> = listOf(
        Look("Natural", LookCategory.FILM, GradeParams()),
        Look("Warm Film", LookCategory.FILM, GradeParams(
            temperature = 0.25f, tint = 0.05f, contrast = 0.10f, saturation = 0.90f, fade = 0.15f,
            grain = 0.20f, bloom = 0.10f, toneStrength = 0.5f, highlights = -0.62f,
            shadowTone = Tone(1.05f, 1.0f, 0.92f), highlightTone = Tone(1.05f, 1.02f, 0.95f))),
        Look("Kodak-inspired", LookCategory.FILM, GradeParams(
            temperature = 0.14f, tint = -0.04f, contrast = 0.06f, saturation = 1.02f, grain = 0.25f,
            toneStrength = 0.35f, highlights = -0.56f,
            shadowTone = Tone(1.03f, 1.0f, 0.94f), highlightTone = Tone(1.06f, 1.02f, 0.88f))),
        Look("Fuji-inspired", LookCategory.FILM, GradeParams(
            temperature = -0.05f, tint = -0.10f, contrast = 0.10f, saturation = 1.15f, toneStrength = 0.35f,
            highlights = -0.28f,
            shadowTone = Tone(0.97f, 1.05f, 1.02f), highlightTone = Tone(0.98f, 1.04f, 1.0f))),
        Look("Teal and Orange", LookCategory.CINEMATIC, GradeParams(
            contrast = 0.22f, saturation = 1.15f, toneStrength = 1.0f, highlights = -0.63f,
            shadowTone = Tone(0.78f, 1.02f, 1.20f), highlightTone = Tone(1.0f, 1.0f, 0.80f))),
        Look("Vintage Film", LookCategory.VINTAGE, GradeParams(
            temperature = 0.22f, fade = 0.45f, saturation = 0.62f, contrast = -0.12f, grain = 0.40f,
            vignette = 0.30f, toneStrength = 0.9f, highlights = -0.20f,
            shadowTone = Tone(1.10f, 1.0f, 0.86f), highlightTone = Tone(1.10f, 1.02f, 0.84f))),
        Look("Blue Hour", LookCategory.CINEMATIC, GradeParams(
            temperature = -0.30f, tint = 0.05f, saturation = 0.95f, contrast = 0.05f, bloom = 0.15f,
            toneStrength = 0.6f, highlights = -0.14f,
            shadowTone = Tone(0.90f, 0.98f, 1.15f), highlightTone = Tone(1.0f, 1.0f, 1.08f))),
        Look("Golden Hour", LookCategory.CINEMATIC, GradeParams(
            temperature = 0.30f, saturation = 1.12f, bloom = 0.10f, toneStrength = 1.0f, highlights = -0.60f,
            shadowTone = Tone(1.08f, 1.02f, 0.78f), highlightTone = Tone(1.02f, 1.02f, 0.74f))),
        Look("Moody Cinema", LookCategory.CINEMATIC, GradeParams(
            exposureEv = -0.3f, contrast = 0.30f, saturation = 0.80f, shadows = -0.15f, vignette = 0.35f,
            toneStrength = 0.5f, shadowTone = Tone(0.92f, 0.97f, 1.08f))),
        Look("Noir", LookCategory.CINEMATIC, GradeParams(
            saturation = 0f, contrast = 0.35f, shadows = -0.10f, vignette = 0.30f, grain = 0.30f)),
        Look("Dreamy", LookCategory.CINEMATIC, GradeParams(
            bloom = 0.60f, fade = 0.25f, contrast = -0.28f, highlights = 0.10f, saturation = 0.90f,
            toneStrength = 0.4f, shadowTone = Tone(1.02f, 1.0f, 1.06f), highlightTone = Tone(1.06f, 1.0f, 1.10f))),
        Look("Desaturated Cinema", LookCategory.CINEMATIC, GradeParams(
            saturation = 0.50f, contrast = 0.25f, fade = 0f, toneStrength = 0.3f, highlights = -0.54f,
            shadowTone = Tone(0.94f, 1.0f, 1.06f))),
        Look("90s Camcorder", LookCategory.VINTAGE, GradeParams(
            temperature = 0.05f, tint = 0.10f, contrast = 0.12f, saturation = 1.15f, grain = 0.45f,
            bloom = 0.08f, vignette = 0.15f, highlights = -0.69f)),
        Look("Digicam", LookCategory.VINTAGE, GradeParams(
            temperature = 0.10f, tint = -0.05f, contrast = 0.38f, saturation = 1.25f, highlights = 0.30f,
            shadows = -0.15f, grain = 0.50f, vignette = 0.25f, fade = 0.12f, toneStrength = 0.7f,
            shadowTone = Tone(1.08f, 1.02f, 0.80f), highlightTone = Tone(1.04f, 1.04f, 0.84f))),
        Look("Compact CCD", LookCategory.VINTAGE, GradeParams(
            temperature = -0.08f, tint = 0.04f, contrast = 0.25f, saturation = 1.20f, grain = 0.15f,
            highlights = 0.25f, vignette = 0.05f, toneStrength = 0.4f,
            shadowTone = Tone(0.95f, 1.0f, 1.06f))),
        Look("35mm Film", LookCategory.FILM, GradeParams(
            temperature = 0.10f, tint = -0.03f, contrast = 0.12f, saturation = 1.05f, grain = 0.30f,
            fade = 0.08f, bloom = 0.12f, highlights = -0.30f, toneStrength = 0.5f,
            shadowTone = Tone(1.04f, 1.0f, 0.94f), highlightTone = Tone(1.04f, 1.02f, 0.92f))),
        Look("Disposable", LookCategory.VINTAGE, GradeParams(
            temperature = 0.15f, tint = -0.12f, contrast = 0.30f, saturation = 1.15f, grain = 0.55f,
            vignette = 0.35f, highlights = 0.35f, toneStrength = 0.5f,
            shadowTone = Tone(0.95f, 1.04f, 0.90f), highlightTone = Tone(1.05f, 1.03f, 0.80f))),
        Look("8mm Film", LookCategory.VINTAGE, GradeParams(
            temperature = 0.18f, contrast = 0.05f, saturation = 0.90f, grain = 0.60f, fade = 0.20f,
            vignette = 0.40f, toneStrength = 0.6f, highlights = -0.25f, flicker = 0.5f,
            shadowTone = Tone(1.08f, 1.0f, 0.90f), highlightTone = Tone(1.06f, 1.02f, 0.88f))),
        Look("16mm Film", LookCategory.FILM, GradeParams(
            temperature = 0.08f, contrast = 0.10f, saturation = 1.0f, grain = 0.40f, fade = 0.12f,
            bloom = 0.15f, highlights = -0.30f, toneStrength = 0.4f,
            shadowTone = Tone(1.03f, 1.0f, 0.96f), highlightTone = Tone(1.04f, 1.02f, 0.93f))),
        Look("VHS", LookCategory.VINTAGE, GradeParams(
            tint = 0.15f, contrast = 0.10f, saturation = 1.20f, grain = 0.50f, bloom = 0.06f, vignette = 0.12f,
            scanlines = 0.6f, flicker = 0.3f,
            toneStrength = 0.5f, shadowTone = Tone(0.92f, 0.98f, 1.12f), highlightTone = Tone(1.05f, 1.0f, 0.96f))),
        Look("DCR Camcorder", LookCategory.VINTAGE, GradeParams(
            temperature = -0.12f, tint = 0.12f, contrast = 0.30f, saturation = 0.82f, grain = 0.25f,
            vignette = 0.10f, toneStrength = 0.3f, highlights = -0.46f,
            shadowTone = Tone(0.95f, 1.0f, 1.08f))),
        Look("Movie Camera", LookCategory.FILM, GradeParams(
            tint = 0.05f, contrast = 0.25f, saturation = 0.90f, grain = 0.30f, bloom = 0.22f, fade = 0.12f,
            toneStrength = 0.4f, highlights = -0.64f, shadowTone = Tone(0.98f, 1.0f, 1.04f))),
        Look("Slide Projector", LookCategory.VINTAGE, GradeParams(
            temperature = 0.25f, tint = -0.04f, contrast = 0.35f, saturation = 1.10f, bloom = 0.10f, vignette = 0.45f,
            toneStrength = 0.6f, highlights = -1.0f,
            shadowTone = Tone(1.10f, 1.02f, 0.84f), highlightTone = Tone(1.08f, 1.04f, 0.80f))),
        Look("Soft Portrait", LookCategory.FILM, GradeParams(
            exposureEv = 0.10f, temperature = 0.10f, contrast = -0.04f, saturation = 1.0f, highlights = -0.63f,
            bloom = 0.14f, fade = 0.02f, toneStrength = 0.2f, highlightTone = Tone(1.03f, 1.0f, 0.94f))),
    )

    fun byName(name: String): Look? = all.firstOrNull { it.name == name }

    /** Used by the Looks thumbnails and by the cinematic recipes. */
    fun warmTone(v: Float) = warm(v)
    fun coolTone(v: Float) = cool(v)
}

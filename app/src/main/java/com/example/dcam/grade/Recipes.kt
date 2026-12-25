package com.example.dcam.grade

import com.example.dcam.ui.common.Guide

/**
 * A cinematic recipe: a starting point, never a lock. Applying it sets fps, look, guide, exposure
 * and temperature; every value remains editable afterwards. Settings the device cannot run are skipped
 * and reported.
 */
data class Recipe(
    val name: String,
    val fps: Int,
    val look: String,
    val guide: Guide,
    val exposureEv: Float,
    val temperature: Float,
    val isoBehaviour: String,
    val lighting: String,
)

object Recipes {
    val all: List<Recipe> = listOf(
        Recipe("Golden Hour", 24, "Golden Hour", Guide.GOLDEN_SPIRAL, 0.3f, 0.30f,
            "Auto, prefer ISO 100-400",
            "Shoot 30-60 min before sunset. Put the sun behind or beside the subject and expose for faces."),
        Recipe("Cafe Aesthetic", 24, "Warm Film", Guide.THIRDS, 0.0f, 0.15f,
            "Auto, ISO 400-1600",
            "Sit 1-2 m from a window. Use the window as the key light and avoid overhead lights."),
        Recipe("Rainy Street", 24, "Moody Cinema", Guide.LEADING_LINES, -0.3f, -0.10f,
            "Auto, ISO up to 3200",
            "Shoot under awnings and use reflections on wet pavement. Slight underexposure protects highlights."),
        Recipe("Night City", 24, "Teal and Orange", Guide.THIRDS, 0.0f, -0.20f,
            "Auto, ISO up to 3200 (lower is cleaner)",
            "Use neon and street lights as the key. Brace the phone or lean on a wall to avoid blur."),
        Recipe("Travel Diary", 30, "Natural", Guide.THIRDS, 0.0f, 0.0f,
            "Auto",
            "Mix wide establishing shots with close details. Keep the horizon level."),
        Recipe("Moody Portrait", 24, "Moody Cinema", Guide.GOLDEN_GRID, -0.3f, -0.10f,
            "Auto, ISO 100-800",
            "Side-light the subject from a window and let the far side fall into shadow."),
        Recipe("Sunset Silhouette", 24, "Golden Hour", Guide.SYMMETRY, -0.7f, 0.25f,
            "Auto, ISO 100-200",
            "Expose for the sky: tap the bright sky to meter. The subject should be a dark outline."),
        Recipe("Indoor Warm Lighting", 24, "Warm Film", Guide.THIRDS, 0.3f, 0.40f,
            "Auto, ISO up to 3200",
            "Auto white balance may cool the room. Warm the temperature to keep the tungsten glow."),
        Recipe("Cool Blue Night", 24, "Blue Hour", Guide.DIAGONAL, -0.3f, -0.40f,
            "Auto, ISO up to 3200",
            "Shoot about 20 minutes after sunset while the sky is still blue. Cool temperature keeps it moody."),
        Recipe("Vintage Travel Film", 24, "Vintage Film", Guide.FRAME_IN_FRAME, 0.0f, 0.10f,
            "Auto",
            "Frame through doorways and arches. The look adds grain, fade and a light vignette."),
        Recipe("Dreamy Lifestyle", 24, "Dreamy", Guide.GOLDEN_GRID, 0.3f, 0.05f,
            "Auto, ISO 100-400",
            "Backlight the subject and let the bloom soften the highlights. Keep the background simple."),
    )
}

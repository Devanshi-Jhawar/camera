# Film-Emulation Colour Grades: Settings by Look

Scope: six looks (Kodak-inspired warm film, Fuji-inspired film, Vintage film, 90s camcorder, Soft portrait, Urban documentary). Reference is the look, not any stock's exact numbers.

Source-quality note: most searches returned vendor marketing, Lightroom preset blogs, and tutorials. Few sources give numeric values. Where a value below has no citation it is a **practitioner convention from general colour-grading practice, not sourced**; treat it as a starting range to test, not a published spec. Kodak datasheets and Fuji's own pages were only partly readable (see Gaps).

Global caveat that applies to all looks: exposure (EV), white balance and tint are set by the shot and the input transform first. Film looks are then layered on top. Keep the **midtone skin ramp neutral-to-warm** and move the look mainly through shadows, highlights, and saturation.

---

## 1. Kodak-inspired warm film

### Takeaway
Character comes from warm shadows and highlights with a gently warm (not orange) midtone skin ramp, plus lifted-but-clean blacks and mild contrast. Kodak's own Portra material stresses natural, neutral-balanced tone and good skin rendering, so the warmth should be a bias, not a colour cast.

### Cited Findings
- Kodak Portra 400 datasheet (E-4050) describes "spectacular skin tones" and "exceptional color saturation" across a wide range of lighting — [Kodak E-4050 via freestylephoto](https://www.freestylephoto.com/static/pdf/product_pdf/kodak/e4050_Kodak_Portra_400.pdf) (title and claim seen in search snippet; PDF body not readable by my fetch).
- Older Kodak Portra-family sheet: "neutrally balanced tone scale from shadows to highlights" — [Kodak Portra 160/400/800 Technical Data Manual, via manualmachine](https://manualmachine.com/kodak/portra800/23977277-technical-data-manual) (search snippet only).
- Latitude: 2003 Kodak Portra-family manual lists forgiveness of up to two stops under or over — same manualmachine manual (snippet only). A third-party claim of EI 100–800 with minimal loss is secondary, not Kodak wording.
- Colour-grade method for skin: warm shadows and warm/gold highlights with a neutral midtone; apply grade through masking or luminosity so skin stays neutral — [PetaPixel colour grading in portraits](https://petapixel.com/2025/07/14/color-grading-in-portrait-photography-from-finding-inspiration-to-final-results), [Adorama guide to colour grading](https://www.adorama.com/alc/guide-to-color-grading/) (general guidance, search snippets).
- Vibrance over Saturation to protect skin — [Adobe colour grading tutorial](https://www.adobe.com/au/learn/lightroom-cc/web/adjust-photo-tone-with-color-grading) (search snippet).

### Inferences / Practitioner ranges (unsourced unless stated)
- **Exposure:** 0 to +0.3 EV on a normal exposure; the look is not an exposure change. (unsourced)
- **White balance:** 0 to +300 K warmer than neutral, tint +2 to +5 toward magenta (unsourced). Warmth is kept in shadows/highlights more than global WB.
- **Contrast:** moderate; S-curve with soft shoulder. Shadow point slightly lifted.
- **Highlights:** soft rolloff. Pull highlights −10 to −25 (scale depends on tool). Warm highlights: hue ~40–60° (orange/gold) at low saturation (5–15%).
- **Shadows:** warm amber-brown, hue ~30–50°, saturation 8–20%. Lift blacks slightly (see fade below).
- **Midtones:** near-neutral; skin preserved. Keep a very faint warm bias only.
- **Split toning:** shadows warm/amber, highlights gold/peach, balance kept near midpoint. Fuji-style green/cyan not used here.
- **Saturation:** global 0 to −5, Vibrance +5 to +15 (skin-protected).
- **Fade / lifted blacks:** 0–5% lift (small). Heavier fade belongs to the Vintage look.
- **Grain:** light, fine, 10–20% amount, small size (unsourced).
- **Halation / bloom:** optional and subtle (0–10%), warm-tinted only if used.
- **Vignette:** 0 to −10% (unsourced; Adobe Camera Raw vignette guidance not readable in fetch).

**Defining settings:** shadow and highlight split-tone hue and saturation; midtone neutrality of skin; highlight rolloff.
**Incidental:** exact WB value (varies by shot), vignette, grain.

### Gaps
- Could not read Kodak Portra 400 PDF body (latitude and skin text not confirmed in primary text).
- No published per-control values for "Kodak warm" from a colourist or LUT vendor in my results.

---

## 2. Fuji-inspired film (greens and cyans)

### Takeaway
Fuji-style character comes from **green and cyan-green handling**, deep shadows, and a controlled balance. Fuji's Velvia page calls its deep shadows "bold" and says the colour balance is kept even so "no color is emphasized more than another." Provia is listed as the reference for its softer slider ratings, but no Provia comparison text was found.

### Cited Findings
- Velvia: "deep shadows leave a bold impression" and "the color balance is maintained so that no color is emphasized more than another"; marketed for "expansive skies, deep oceans, vivid greenery, or autumn leaves" — [Fujifilm Velvia page](https://www.fujifilm-x.com/en-us/products/film-simulation/velvia/).
- Film-simulation slider chart uses "Values are based on PROVIA" with Colour (Muted–Vivid) and Highlight/Shadow Tone (Soft–Hard). Numeric values not in page text — same URL.
- Fuji's page gives no hue shift numbers for greens or cyans. **Specific green/cyan shift values are not sourced.**

### Inferences / Practitioner ranges (unsourced)
- **Exposure:** 0 to +0.2 EV.
- **White balance:** tint toward green, about −3 to −8 (negative tint = green). Temperature 0 to −200 K (cooler) common in Fuji-style grades.
- **Contrast:** medium-high; deeper shadows (lower the shadow point).
- **Highlights:** tight, slightly hard (Fuji "Hard" side on the slider chart); not heavily rolled.
- **Shadows:** deep, slightly cool/green-teal, hue ~160–190°, saturation 5–15%.
- **Greens:** hue shift of the green range toward yellow-green or cyan-green (HSL hue −5 to −15° toward cyan, or Fuji-style green-cyan lift). Saturation +10 to +25 on greens only. This is the main character control.
- **Cyans/blues:** cyan toward teal (hue ~180–200°) with saturation +5 to +15; keep skies distinct from skin.
- **Split toning:** shadows slightly green-cyan, highlights neutral to very slight warm.
- **Saturation:** global +5 to +15 with Vibrance; use HSL for the green and cyan channels rather than raising global saturation (skin stays).
- **Fade:** 0–3%.
- **Grain:** light to medium, 15–25%, unsourced.
- **Halation:** not characteristic; keep off or minimal.
- **Vignette:** 0 to −15%.

**Defining settings:** green channel hue and saturation (HSL); shadow tint toward green-teal; tight tone curve.
**Incidental:** exact EV, vignette, grain.

### Contradictions / uncertainty
- Velvia vs Provia: Fuji's own page implies Velvia is more vivid, but the comparison data was not extractable. Community sources often describe Provia as more neutral, Velvia more saturated, but I did not verify this in a source.

### Gaps
- No independent test-chart source for hue shifts. Needs film reviews, scanned chart data, or LUT vendor documentation.

---

## 3. Vintage film (faded, desaturated, grained)

### Takeaway
The most recognisable trait is **milky, lifted blacks**, followed by desaturation and a warm-cast fade. Darkroom's guide is the most concrete source; Fstoppers argues the faded look is a stylistic choice, not a film trait.

### Cited Findings
- Lifted blacks: "Somewhere around 10–15% off the bottom is a natural starting point" for the bottom-left curve point — [Darkroom: How to make photos look like film](https://darkroom.co/help/guide/vintage-film).
- Desaturation: lower Saturation by 15–30 points, "usually enough" — same source.
- Colour cast: shadows warm amber, highlights yellow/light peach, midtones very slight green or yellow — same source (no numbers).
- Grain: "light touch" for most photos, heavier for high-ISO stocks (Tri-X, HP5) — same source (no amount).
- Vignette: "subtle corner darkening" — same source (no strength).
- Lift method: Mathieu Stern curve method (bottom-left point up, top-right point down) — [Lifehacker AU summary](https://www.lifehacker.com.au/?p=752178) (search snippet; not fetched).
- Caveat: "lifted blacks are pretty uncommon in 'cinema'" and the faded look is a "film or antique" look from print or scan artefacts — [Fstoppers faded film](https://fstoppers.com/originals/create-faded-filmic-edits-5-minutes-lightroom-543247) (search snippet).
- Vidio/Filmora notes: slightly expose right in-camera so lifted blacks stay clean after fade — [Filmora faded film LUT ideas](https://filmora.wondershare.com/video-creative-tips/faded-film-color-grading-lut-filter-ideas.html) (search snippet).

### Inferences / Practitioner ranges
- **Exposure:** 0 EV; lift does the work.
- **White balance:** warm 0 to +200 K; tint 0 to +3 (magenta) or slight green in midtones (unsourced).
- **Contrast:** low to medium; flatten RGB curve (Darkroom says "flatten", no points).
- **Highlights:** soft; pull highlights −5 to −15 to avoid clipping on a lifted base.
- **Shadows:** lift to 8–15% (Darkroom 10–15% on the curve point), tint amber, hue ~30–45°, saturation 10–20%.
- **Split toning:** shadows amber, highlights peach/yellow, hue 35–50°, saturation 5–12%.
- **Saturation:** −15 to −30 points (Darkroom) or Vibrance −5 to −10.
- **Fade:** 10–15% lift, the main look control.
- **Grain:** 20–35% amount, medium size; stronger on high-ISO-style looks. (amounts unsourced)
- **Halation / bloom:** optional, low (0–10%).
- **Vignette:** −10 to −20% (subtle; Darkroom says subtle).

**Defining settings:** black lift (curve bottom-left point), desaturation, warm amber split-tone.
**Incidental:** grain strength, vignette, exact WB.

### Contradictions / uncertainty
- Sources disagree on whether faded blacks are "film" or "style". Fstoppers says cinema rarely uses lifted blacks; Darkroom treats them as the signature. Treat as stylistic.

---

## 4. 90s camcorder (DV / VHS-style)

### Takeaway
A 90s camcorder grade is defined by **low chroma bandwidth (colour bleed), soft detail, moderate-to-high contrast with crushed blacks in some sources (vs low contrast in others), and sometimes slight oversaturation**. Sources disagree on contrast direction; test against reference footage.

### Cited Findings
- DV look: "harsh contrast, a lack of clarity, and colour bleeding from the edge"; method uses light Gaussian blur, chromatic aberration, posterize — [PremiumBeat DV camcorder look](https://www.premiumbeat.com/blog/create-dv-camcorder-look-after-effects/).
- Concrete values from PremiumBeat: brightness up "a touch", contrast maxed at 100 (in their tool, not a grade scale); Gaussian blur "just three"; VR chromatic aberration default 50 is too much, they use R 5 / G 0 / B 5; posterize 30; work at 1080p, export at DV size, scale up; 4:3 letterbox 1.33.
- Resolve VHS look: Timeline Output Blanking 1.33 for 4:3; saturation +5 to +10 points above balanced; scanline overlay 15–30% opacity in Multiply; lift "a few points"; chroma bleed by raising U and V in YUV with Y at zero (no amount) — [DaVinci Resolve VHS guide](https://davinciresolve21.com/blog/davinci-resolve-how-to-create-a-vhs-retro-look).
- Format facts (not grade settings): NTSC-style 29.97 fps and PAL-style 25 fps; ~3 MHz luma bandwidth; ~300 kHz chroma bandwidth, about one-tenth of luma — same Resolve source.
- Premiumbeat: "dialing down contrast by about 20%" in most editors (search snippet, from Premiumbeat guide). Vidio.ai: true retro grade "crushes" blacks slightly while keeping highlights from clipping — [Vidio.ai retro grade](https://www.vidio.ai/blog/article/how-to-create-a-retro-look-in-premiere-pro) (search snippet). **Contradiction** on contrast direction.
- Bloom: Filmora describes "soft golden wash with low contrast and gentle highlight bloom" (search snippet).
- Blender 90s camcorder mode: "vibrant, slightly oversaturated colours" with interlacing and lens distortion (search snippet, [80.lv](https://80.lv/articles/this-blender-addon-lets-you-easily-add-a-vhs-effect-to-your-renders)).

### Inferences / Practitioner ranges
- **Exposure:** +0.1 to +0.3 EV (bright, blown highlights per PremiumBeat shooting advice).
- **White balance:** slightly warm, +100 to +300 K; tint slightly magenta (+2 to +5) (unsourced).
- **Contrast:** 0 to −20% from the source (PremiumBeat) or a mild crush of blacks (Vidio) — pick one and test.
- **Highlights:** clipped or near-clipped; do not roll off (contrary to portrait looks).
- **Shadows:** crush slightly (−5 to −10) or keep near zero, cyan-blue cast.
- **Chroma:** this is the key control. Blur chroma only, 2–6 px equivalent, or YUV U/V raise until bleed appears at hard edges (Resolve). Chroma saturation +5 to +10 points.
- **Split toning:** minimal; slight warm highlights, blue shadows.
- **Saturation:** +5 to +10 (Resolve), can exceed in camcorder look per Blender.
- **Fade:** 0–5%.
- **Grain / noise:** heavy, 30–50%, plus scanlines 15–30% opacity Multiply (Resolve).
- **Bloom / halation:** low-to-medium glow on highlights (unsourced amount).
- **Vignette:** subtle (0 to −10%).
- **Format:** 4:3 letterbox 1.33, lower-resolution downscale, chromatic aberration R5 / B5 (PremiumBeat), posterize ~30 (PremiumBeat, optional).

**Defining settings:** chroma bleed (chroma blur or U/V), scanlines/interlacing, slight oversaturation, 4:3 framing, chromatic aberration. Contrast direction is uncertain.
**Incidental:** exact grain amount, bloom strength.

### Gaps
- No source gave a numeric value for chroma blur amount or grain amount.
- Interlacing values not sourced.

---

## 5. Soft portrait

### Takeaway
Soft-portrait grades roll highlights off gently and use **diffusion (bloom or halation) at low strength**, while keeping skin neutral and texture visible. Adobe defines bloom and halation separately; the portrait case mainly uses bloom with mild warmth.

### Cited Findings
- Diffusion can mimic a cinematic highlight rolloff "without the scene needing huge dynamic range" — Videvo tutorial (URL redirected to freepik.com/blog; fetch did not complete, search snippet only: [Videvo diffusion highlight rolloff](https://videvo.net/blog/?p=40725)).
- Adobe Camera Raw: bloom gives "a soft, even glow across highlights"; halation gives "a colored, retro halo around bright edges"; halation's warmth works on a yellow-to-red range — [Adobe Camera Raw glow/vignette/grain](https://helpx.adobe.com/my_en/camera-raw/using/vignette-grain-effects-camera-raw.html) (search snippet; the fetch returned 403 — cite as snippet only).
- Glow "can stay colour-neutral and avoid pink or yellow casts"; reduce diffusion if "freckles vanish" — AI-tool pages (low authority).
- Layering: light film or teal-orange LUT at low intensity first, then soft-highlight preset on top; reduce highlights slightly to keep hair/eye detail — [Filmora soft highlight](https://filmora.wondershare.com/video-creative-tips/soft-highlight-color-filter.html) (search snippet).
- Skin: Adobe Vibrance "protects skin tones" (search snippet).

### Inferences / Practitioner ranges (unsourced)
- **Exposure:** +0.1 to +0.3 EV, soft high-key.
- **White balance:** neutral to slightly warm, +100 to +200 K; tint 0 to +3.
- **Contrast:** low to medium; soft S-curve with a shoulder roll (highlight point pulled down).
- **Highlights:** −10 to −25; soft shoulder; keep hair and eye detail.
- **Shadows:** lift +5 to +10; neutral to cool-warm split (blue-cyan shadow at 3–6%, very low saturation).
- **Split toning:** highlights warm peach, hue ~30–40°, saturation 3–8%; shadows neutral.
- **Saturation:** −5 to +5 global, Vibrance +5 to +10 (skin-protected).
- **Fade:** 3–8% lift.
- **Grain:** very light 5–10% or off (skin texture).
- **Bloom / halation:** bloom 10–25% opacity, radius moderate, neutral colour (halation optional, warm, 0–10%).
- **Vignette:** 0 to −10%, or none.

**Defining settings:** highlight shoulder, bloom amount/colour, neutral skin ramp.
**Incidental:** grain, vignette, exact WB.

### Gaps
- No numeric bloom radius or opacity from a published colourist guide.
- Videvo fetch failed; numeric diffusion values not confirmed.

---

## 6. Urban documentary

### Takeaway
Documentary grades are **neutral in correction, then lightly stylised** (a small colour bias, modest contrast, natural saturation). Sources agree the base should be neutral and the look restrained so it reads as real.

### Cited Findings
- Observational or interview-heavy work: pictures should look "natural" or "realistic", not stylised — [RedShark News](https://www.redsharknews.com/is-colour-grading-essential-perhaps-we-are-too-obsessed-with-it) (search snippet).
- Correction first: "harmonizing our image to have a neutral base" before creative grading — search snippets from Fiveable and Descript (general guidance).
- Rec.709 workflow: convert Log to Rec.709, then check highlights and neutrals on scopes — [Skillshare/Fiveable-style colourist walkthrough](https://library.fiveable.me/documentary-production/unit-13/color-grading-documentary-aesthetics/study-guide/y4AXtH2TXV6iPLVw) (search snippet; the source is a study guide, treat as secondary).
- Nature documentary (Planet Earth II as example): amplify colours already in the footage with subtle saturation and contrast changes — same Fiveable-linked source (secondary).
- Counterpoint: a FilmLight case study describes a documentary with deliberately stronger colour treatment, so neutrality is a choice — [FilmLight Hatton case study](https://www.filmlight.ltd.uk/customers/case-studies/hatton.php) (search snippet).

### Inferences / Practitioner ranges (unsourced)
- **Exposure:** 0 EV; scope-checked, no clipping.
- **White balance:** match the shot; tint 0 to ±2.
- **Contrast:** medium; S-curve with light roll. Black point set on scope (no crush or lift).
- **Highlights:** −5 to −15 for detail. Keep neutrals neutral (scopes).
- **Shadows:** neutral to slightly cool (hue ~200–220°, saturation 2–5%) for an urban look.
- **Midtones:** neutral; skin is the reference point.
- **Split toning:** minimal (2–4% max) or none.
- **Saturation:** global −5 to +5; Vibrance +0 to +5. Avoid strong saturation.
- **Fade:** 0–3%.
- **Grain:** 0–10%, optional (documentary sometimes uses light grain for texture).
- **Halation / bloom:** off.
- **Vignette:** off or −5% max.

**Defining settings:** black and white point set on scopes; skin ramp kept accurate; restrained saturation.
**Incidental:** shadow cool tint, grain.

### Gaps
- No documentary-specific numeric recipe from a published colourist was found.

---

## Cross-look summary: what defines each look vs incidental

| Look | Defining controls | Incidental |
|---|---|---|
| Kodak warm | Warm shadow/highlight split, neutral skin ramp, highlight rolloff | Exact WB, vignette, grain |
| Fuji | Green/cyan HSL, shadow green-teal tint, tight curve | EV, vignette, grain |
| Vintage | Black lift (10–15%), desaturation (−15 to −30), amber split | Grain amount, vignette |
| 90s camcorder | Chroma bleed, scanlines, 4:3 framing, chromatic aberration | Bloom strength, exact grain |
| Soft portrait | Highlight shoulder, bloom, neutral skin | Grain, vignette |
| Urban doc | Scope-set black/white points, neutral skin, restrained saturation | Shadow cool tint, grain |

## Key contradictions to test
- 90s camcorder contrast: PremiumBeat says reduce about 20%; Vidio.ai says crush blacks slightly. Decide by reference footage.
- Vintage: Darkroom presents lifted blacks as the signature; Fstoppers calls it a stylistic choice, not a cinema norm.
- Fuji: Velvia vs Provia comparison not extractable from Fuji's page; green/cyan hue values are unsourced.

## Overall gaps
- Kodak Portra PDF body and Adobe Camera Raw fetch failed (403 / unreadable); those values rely on search snippets.
- Videvo diffusion page redirected and was not read.
- No published numeric grades for Fuji greens, soft portrait bloom, or documentary neutrality were found. All such ranges here are practitioner conventions and should be tested on real footage.
- Most grain, halation, and vignette amounts are unsourced.

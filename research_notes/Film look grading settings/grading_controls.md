# Colour Grading Controls: Behaviour, Safe Ranges, and Failure Modes (8-bit sRGB display-referred, phone)

## Scope and confidence note
- Target: 8-bit sRGB, display-referred, phone preview and export. Code values 0-255.
- Most numeric ranges below are engineering inferences from the sRGB transfer function and general practice, NOT from a cited standard. They are marked "(inference)". Use them as starting points and verify on device with a waveform/histogram.
- Sources found were mostly vendor blogs, forum posts and tool manuals. Where they disagree or are silent, that is stated.

## Key question 1: Which value ranges avoid highlight clipping in 8-bit output, and how does saturation interact with clipping on one channel?

### Takeaway
In 8-bit display-referred output, white is code 255 and there is no headroom above it. Every positive exposure or gain push moves highlights toward a hard clip. A per-channel clip also shifts hue, so saturation and clipping are coupled.

### Cited Findings
- sRGB reference: 8-bit encoding uses black code 0 and white code 255; values outside 0.0-1.0 are clipped when the encoder cannot support extended range — [W3C sRGB page](https://www.w3.org/Graphics/Color/sRGB.html) (page is marked obsolete; it points to IEC 61966-2-1 for the normative curve).
- sRGB primaries are BT.709 (R 0.64/0.33, G 0.30/0.60, B 0.15/0.06), D65 white, 80 cd/m2 reference luminance — [W3C sRGB page](https://www.w3.org/Graphics/Color/sRGB.html).
- The sRGB curve is linear below encoded 0.04045 (linear 0.00313) and a power law above; the official IEC 61966-2-1:1999 text is the authority — [Wikipedia SRGB](https://en.wikipedia.org/wiki/SRGB) (secondary; the IEC text itself was not retrieved).
- 8-bit holds 256 tones per channel vs 65,536 at 16-bit — [Boris FX banding article](https://borisfx.com/blog/what-is-color-banding-and-how-to-work-with-it/).
- Without highlight compression or desaturation, hue shifts appear in non-achromatic colours because one channel clips while others keep rising; fix is to move channels toward the achromatic axis as luminance rises — [ACES Central, Gamut Mapping Part 2](https://community.acescentral.com/t/gamut-mapping-part-2-getting-to-the-display) (forum post, informal).
- A hard per-channel clamp changes hue; a ratio-preserving soft clip keeps hue constant (clip max channel to 1.0, scale the middle channel to keep ratio) — [zentone gamut.rs](https://docs.rs/crate/zentone/0.1.0/source/src/gamut.rs) (small third-party library).
- Darktable's "clip highlights" method clips R and B to the G clip point; it can discard valid data but suits naturally desaturated objects — [darktable highlight reconstruction manual](https://docs.darktable.org/usermanual/4.0/en/module-reference/processing-modules/highlight-reconstruction/).
- Pushing grading hard on an 8-bit file is risky; RAW tolerates it better — [Boris FX banding article](https://borisfx.com/blog/what-is-color-banding-and-how-to-work-with-it/).

### Inferences (engineering arithmetic, not sourced)
- sRGB code 188 is approximately linear 0.50 (middle grey region). Code 255 is linear 1.0. So a +1 EV push on display-referred data clips anything above code ~188 at the top of its range: linear 0.5 x 2 = 1.0.
- Exposure multiplier = 2^EV on linear light. Converting back to code values:
  - +0.3 EV: x1.23 linear. Code 230 (linear ~0.79) becomes ~0.97 (code ~251). Code 235+ clips.
  - +0.5 EV: x1.41. Code 230 clips (~1.12).
  - +1.0 EV: x2.0. Anything above code ~188 clips.
- Safe highlight ceiling before any positive gain (inference): keep the brightest skin and specular areas at code ~225-240 (linear ~0.75-0.87) so a later +0.2 to +0.3 EV or a contrast curve does not hit 255. Keep whites that must not clip (sky, paper) at 240-250 max.
- Safe exposure edit on an already-exposed 8-bit frame: roughly -1.0 to +0.3 EV. Beyond +0.5 EV, expect permanent highlight loss (inference).
- Saturation and clipping: if one channel (usually R on warm skin or B on blue sky) hits 255 while others don't, the colour shifts hue and goes flat. A saturation push of +10-20% on a bright orange or red area is the usual cause. Limit saturation boost in highlights, or pull highlight saturation down with a luminance-keyed control (inference, consistent with the ACES notes above).

### Gaps
- No authoritative source gave a specific 8-bit "safe headroom" percentage. The code-230/235/240 thresholds above are inference.
- The IEC 61966-2-1 exact piecewise formula was not retrieved. Verify the 0.04045 threshold against the normative text before relying on it.
- Blender bug report notes 8-bit JPG textures behave badly under ACES; the fix was higher bit depth. Confirms that 8-bit sources are fragile, but it is one bug report.

## Key question 2: How do colour temperature and tint values map to actual gain changes?

### Takeaway
No standard Kelvin-to-RGB-gain formula exists for grading sliders. Each app uses its own mapping, and the mapping depends on the camera or the reference white. Treat temperature and tint as relative per-channel multipliers, and keep the implied gains small.

### Cited Findings
- In grading tools, the temperature value is a correction factor, not the true colour temperature of the scene — [RED colour cast tutorial](https://www.red.com/red-101/color-cast-tutorial) (redirected to reddigitalcinema.com; the redirect was not followed, so only the search snippet was seen).
- Tint balances magenta vs green; together with temperature it can remove most uniform casts — same RED source (search snippet, not fully read).
- Apple AVFoundation converts device-independent temperature and tint to device RGB gains, and warns that some combinations yield out-of-range gains — [Apple AVCaptureDevice docs](https://developer.apple.com/tutorials/data/documentation/avfoundation/avcapturedevice/devicewhitebalancegains(for:)-3wtsa.md) (snippet only, not fetched).
- darktable: the relation between channel coefficients and temperature/tint depends on the camera; some coefficient sets have no valid temperature/tint equivalent, mainly at very high temperature — [darktable white balance manual](https://docs.darktable.org/usermanual/4.6/en/module-reference/processing-modules/white-balance).
- Unity shader node: temperature shifts toward yellow or blue; tint shifts toward magenta or green; uses a D65 chromaticity reference — [Unity White Balance Node](https://docs.unity3d.com/Packages/com.unity.shadergraph@12.1/manual/White-Balance-Node.html).
- A small third-party project uses r = 1 + T/200, b = 1 - T/200, g = 1 - Tint/200 and notes b hits 0 at T = 200 — [agx-photo white_balance.md](https://docs.rs/crate/agx-photo/0.2.0/source/src/adjust/white_balance.md). This is ad hoc, not a standard, but it illustrates the scale: a slider at +200 is a total collapse of one channel.

### Inferences
- Apply WB as per-channel linear gains (multiply linear RGB, then re-encode to sRGB). Applying gains directly to gamma-encoded codes is a different curve and shifts midtones more than shadows (inference).
- A practical mapping: temperature moves R and B in opposite directions, tint moves G against R+B. Keep each channel's gain within about +/-8% of 1.0 on a phone grade (inference). Beyond that, R or B clips in highlights, or the blacks lift into a visible cast.
- Each step of the slider has a non-linear effect. Small moves near neutral are subtle; large moves near the edges tint highlights and shadows far more than midtones (inference).
- Skin is the best reference for WB. If skin is correct, the overall WB is usually acceptable (see Key question 5).

### Gaps
- No primary source gave an exact slider-to-gain formula. The +/-8% per-channel limit is inference.
- The Apple formula and the RED tutorial body were not read in full.

## Key question 3: Contrast, highlight/shadow lift, saturation, split toning, fade/lifted blacks, grain, bloom/halation, vignette

### Takeaway
These controls are mostly curve shapes and masks. Their risks are endpoint clipping (highlights and blacks), hue drift (saturation, split toning), and fake texture (grain, bloom). Each has a narrow comfort zone on 8-bit.

### Control reference (with safe ranges)

**Exposure**
- Behaviour: linear gain (2^EV). Moves the whole curve, clips top first.
- Safe: -1.0 to +0.3 EV on display-referred 8-bit (inference; see Q1).

**White balance: temperature and tint**
- Behaviour: per-channel gain (see Q2).
- Safe: each channel within ~+/-8% (inference).

**Contrast (S-curve)**
- Behaviour: pivots around mid grey, increases slope in the middle, compresses endpoints. Crushes shadows and clips highlights if pushed.
- Safe: slope at the pivot about 1.05-1.20 (inference). Keep both endpoints away from 0 and 255 (blacks at code ~8-15, whites at ~240-248).

**Highlight and shadow lift (tone recovery)**
- Behaviour: moves the highlight or shadow region of the curve. Lifting shadows adds detail but also raises noise and flattens the image.
- Safe: shadow lift that puts deep shadows at code 10-25 (inference). Highlight pull-down keeps skin and whites below ~240.

**Saturation**
- Behaviour: scales chroma. On 8-bit, a boost clips the strongest channel first and causes hue shift.
- Safe: global +/-10% for a film-like grade (inference). Skin hues: keep saturation below the level where the skin line on the vectorscope bends away (see Q5). Use a luminance-keyed or hue-vs-sat control for bright colours.

**Split toning**
- Behaviour: tints shadows and highlights different hues. Balance controls the split point (in Lightroom, moving balance left treats more pixels as shadows, right as highlights).
- Safe: low saturation per tone (inference: roughly 3-8%). Keep the shadow and highlight hues opposed for a film look.
- Source: [Adobe Lightroom split toning](https://helpx.adobe.com/si/lightroom-classic/how-to/stylize-photo-with-split-toning.html) and [SLR Lounge split toning](https://www.slrlounge.com/workshop/split-toning/). Notes: keep subtle; it can change the feel without necessarily changing skin tones.
- Frame.io adds: set Lum Mix to 0 and un-gang the curves before building warm and cool pushes (DaVinci Resolve specific) — [Frame.io skin tones guide](https://blog.frame.io/2020/10/05/skin-tones-in-davinci-resolve/).

**Fade / lifted blacks**
- Behaviour: raises the black floor (sRGB black is code 0; raising to ~8-20 gives a faded, matte look).
- Safe: black floor at code 8-20 (inference). Above ~25, the image looks washed out and low-contrast. Do not let shadows lift unevenly in colour (causes a cast in the blacks).
- Source: none found specific to fade. Inference from the sRGB code mapping (code 0 = black, [W3C sRGB](https://www.w3.org/Graphics/Color/sRGB.html)).

**Grain**
- Behaviour: adds per-pixel noise. Amount is global strength (like opacity). Size sets clump size (larger = more like high-ISO film). Roughness sets uniformity.
- Safe: Amount low-to-moderate; noise amplitude about 1-3 code values RMS at mid-tones (inference). Keep size small for digital phones.
- Sources: [PetaPixel film grain guide](https://petapixel.com/2025/09/19/how-to-emulate-film-grain-in-your-digital-photos/): use film-like grain, not uniform digital noise. Black-and-white grain rougher than colour. [Adobe Camera Raw vignette/grain](https://helpx.adobe.com/camera-raw/desktop/edit-and-enhance-images/tone-and-color/vignette-grain-effects-camera-raw.html): size at 25% or higher can blur the image.
- Dated Lightroom 4 preset (Amount in the 30s, Size ~28, Roughness 40-50) is a starting point only.
- Grain also hides 8-bit banding (see Q4).

**Bloom and halation**
- Behaviour: bloom spreads the brightest areas outward (threshold-based). Halation is a warm red-orange halo only on hard edges of high-contrast highlights.
- Sources: [VSCO halation vs bloom](https://www.vsco.co/learn/halation-vs-bloom-vs-lens-flare) and [Dehancer bloom](https://dehancer.com/learn/article/bloom-how-it-works) and [Dehancer halation](https://blog.dehancer.com/halation/). Dehancer warns bloom makes highlights brighter, which can clip in a digital pipeline. Dehancer notes halation on films without remjet is usually excessive, so reduce it from default.
- Imgix: bloom only shows on content with bright regions; flat footage gets little effect. Stack bloom and halation together for a cinematic look.
- Safe: threshold high enough that only the top ~5-10% of luminance glows (inference). Halation strength low. Keep glow additive and check that it does not push skin or whites to 255.

**Vignette**
- Behaviour: darkens corners by a radial mask. Midpoint sets how far it reaches; Highlights preserves highlight contrast in a darkening vignette; Softness sets transition.
- Safe: corner darkening of about 0.85-0.95 (about -0.2 to -0.5 EV at the corner) for a subtle film look (inference). Keep it soft.
- Sources: [Adobe Lightroom Mobile vignette](https://helpx.adobe.com/mena_ar/lightroom/mobile/edit-videos/add-vignette-and-grain-effects-to-videos.html); [Pixelmator Pro stylized finishing](https://support.apple.com/guide/pixelmator-pro/pixb8f3ebca/macos) (Softness).

### Gaps
- No colorist source gave numeric ranges for grain, bloom or vignette strength. Those numbers are inference.
- Fade/lift guidance: no specific source found.

## Key question 4: Order of operations (exposure, WB, contrast, LUT, then effects)

### Takeaway
Order changes the result. Scene-level corrections (exposure, WB) should come first. Look or LUT transforms come next. Texture and optical effects come last, in display space, so they are not re-graded.

### Recommended order (inference, consistent with the sources below)
1. Decode and camera or log transform (phone: already display-referred sRGB; do not apply a log-to-display transform twice).
2. Exposure (linear gain, 2^EV).
3. White balance (per-channel linear gain).
4. Tone curve / contrast / highlight-shadow recovery.
5. Look LUT or film emulation (if baked; placing WB after a LUT shifts the LUT's neutral).
6. Colour: saturation, hue-vs-hue, split toning, skin fixes.
7. Effects: bloom, halation, vignette.
8. Grain and dither last, then output encode to 8-bit sRGB.

### Cited Findings
- Frame.io: a color-managed workflow with corrections placed before the output transform; the skin-check node goes after the output transform — [Frame.io skin tones guide](https://blog.frame.io/2020/10/05/skin-tones-in-davinci-resolve/).
- Ellisdon: exposure and WB first; if the image is too green or warm, skin will never look natural — [Ellisdon skin tone guide](https://experience.ellisdon.com/brandguide/photography-guide/colour-grading-skin-tones) (search snippet).
- Imgix compose order: chromatic aberration -> film grain -> bloom -> halation -> vignette — [Imgix video VFX docs](https://docs.imgix.com/apis/video/vfx/video-vfx-bloom) (note: Imgix's order puts grain before bloom and halation; this differs from grain-last advice, so treat as one source's choice).
- Adobe forum: subtle grain as the final step on comps — [Adobe AE forum on banding](https://community.adobe.com/questions-529/why-am-i-getting-this-artifacting-how-do-i-render-to-avoid-54469) (informal).

### Source disagreement
- Grain placement: Imgix puts grain before bloom and halation; practitioner advice puts grain last. Preferred choice for this pipeline: grain last so it is not smeared or re-graded, and it hides banding in the final 8-bit output.

## Key question 5: What makes a grade look off, and what do references recommend for skin?

### Takeaway
Skin is the main signal of a wrong grade. Healthy skin sits in a narrow hue and saturation band, and stylised looks push it out of range. Fix the base (exposure, WB) first, then check skin against the vectorscope skin line.

### Cited Findings
- Healthy skin occupies "a remarkably narrow range of hues and saturations." Red or oversaturated skin looks "blotchy, almost intoxicated or over-exerted." Yellow or desaturated skin looks "pale, sick, or malnourished." Source: [Frame.io skin tones](https://blog.frame.io/2020/10/05/skin-tones-in-davinci-resolve/).
- Sample a clean, well-lit patch (forehead or cheek), excluding hair, eyes, mouth and background; enable the vectorscope skin-tone indicator and check the patch sits on the line — same Frame.io source.
- Magenta cast on skin: add green gain with a primary to move the signal toward the skin line — same source.
- Hue vs Hue fixes (Frame.io example): for over-saturated orange-yellow skin, move the orange-yellow control point up about 7-8 degrees; for orange, move the middle point down about 5-6 degrees. Numeric values are from one colourist article and not generalised.
- Ellisdon gives a histogram sanity check for skin: in RGB, blue lowest, green above blue, red highest and at least two points above green — [Ellisdon](https://experience.ellisdon.com/brandguide/photography-guide/colour-grading-skin-tones) (search snippet; not fully read).
- Skin must be adjusted contextually; no single hue/sat/lum target is right for every frame — Ellisdon (snippet) and a colourist comment surfaced in search.
- Stylised looks push skin outside the normal range; trying to hold a neutral skin tone in such a look leads to brittle, unnatural images — [Frame.io](https://blog.frame.io/2020/10/05/skin-tones-in-davinci-resolve/).
- Beginner pitfall: over-saturation. Pull global saturation down slightly before adding contrast; if skin looks right, the rest can be stylised — multiple colourist sources (search snippets).
- Qualifier approach: qualify skin and adjust only its hue and saturation to avoid orange faces — search snippets (Adobe Photoshop guides use Selective Color or Color Mixer and sample a reference skin tone).

### Common failure modes (cause and fix)

| Failure | Typical cause | Fix |
|---|---|---|
| Orange or red skin | WB too warm; saturation boost in orange-red hues | Reduce temperature; Hue vs Hue on orange; lower saturation in skin band |
| Green or magenta skin | Tint off; green cast from grade | Adjust tint; add magenta or green gain; check skin line |
| Blotchy or "intoxicated" skin | Oversaturation | Lower skin-band saturation; check vectorscope |
| Pale, sick, grey skin | Desaturation or yellow drift; shadows lifted too far | Restore skin saturation a little; reduce lift; check WB |
| Crushed shadows | Contrast S-curve too steep; black point pushed to 0 | Raise black floor to code ~8-15; reduce contrast slope |
| Clipped highlights | Exposure or gain above +0.3 EV; saturation boost in bright colours | Pull highlights; keep skin at code ~225-240; limit saturation in highlights |
| Hue-shifted highlights (e.g., yellow sky, pink whites) | Per-channel clip on one channel | Desaturate highlights toward neutral; ratio-preserving clip (see Q1) |
| Muddy midtones | Lift raised across all channels; contrast curve flattened; grey mids pushed toward a cast | Lower midtone lift; check neutral grey patch; restore contrast in mid |
| Banding in sky or gradients | 8-bit codes stretched by grade; no dither | Grade gently; add grain or dither at the final step; export higher bit depth where possible |
| Digital-looking grain | Uniform square-pixel noise, or noise added before a scale-down | Use film-like grain (varied size and roughness); apply grain last at low amount; avoid large size settings |
| Halos or glow that look like filter | Bloom threshold too low or amount too high; halation not limited to hard edges | Raise threshold; reduce amount; limit halation to bright edges |
| Dirty or uneven corners | Vignette too strong or hard | Soften; keep corners about 0.85-0.95 of mid |

### Inferences
- Most "off" grades are a skin problem first. If skin is right, the overall grade usually reads right.
- On 8-bit, stacking several small pushes (WB, saturation, contrast, lift) is riskier than one larger move on a 16-bit source. Keep each push small.

### Gaps
- Numeric skin targets (hue angle, saturation percent, luminance) were not published in the sources found. The Ellisdon RGB ordering is a qualitative check, not a numeric target.
- No source directly tied banding or digital grain to a numeric grade threshold.

## Key question 6 (cross-cutting): Summary of source quality and where to verify

- Strongest sources: W3C sRGB page (primaries, black/white codes); Boris FX (bit depth); Frame.io (skin, vectorscope). All are secondary or vendor-authored, not standards.
- Weakest: forum posts (ACES Central, Adobe, Blender bug report), Lightroom-specific presets, one third-party WB formula.
- Not retrieved: IEC 61966-2-1 normative text; ITU-R BT.1886 / BT.709 display EOTF; Apple AVFoundation gain formula body; RED colour cast tutorial body; Ellisdon skin guide body.
- Verify on device: use a waveform and histogram. Check skin on the vectorscope skin line. Test grain at 100% and at phone-screen size.

## Source list
- [W3C sRGB reference](https://www.w3.org/Graphics/Color/sRGB.html)
- [Wikipedia SRGB](https://en.wikipedia.org/wiki/SRGB)
- [Boris FX: colour banding](https://borisfx.com/blog/what-is-color-banding-and-how-to-work-with-it/)
- [ACES Central: Gamut Mapping Part 2](https://community.acescentral.com/t/gamut-mapping-part-2-getting-to-the-display)
- [zentone gamut.rs](https://docs.rs/crate/zentone/0.1.0/source/src/gamut.rs)
- [darktable white balance](https://docs.darktable.org/usermanual/4.6/en/module-reference/processing-modules/white-balance)
- [darktable highlight reconstruction](https://docs.darktable.org/usermanual/4.0/en/module-reference/processing-modules/highlight-reconstruction/)
- [Unity White Balance Node](https://docs.unity3d.com/Packages/com.unity.shadergraph@12.1/manual/White-Balance-Node.html)
- [agx-photo white_balance.md](https://docs.rs/crate/agx-photo/0.2.0/source/src/adjust/white_balance.md)
- [Apple AVCaptureDevice WB gains](https://developer.apple.com/tutorials/data/documentation/avfoundation/avcapturedevice/devicewhitebalancegains(for:)-3wtsa.md)
- [RED colour cast tutorial](https://www.red.com/red-101/color-cast-tutorial)
- [Frame.io: skin tones in DaVinci Resolve](https://blog.frame.io/2020/10/05/skin-tones-in-davinci-resolve/)
- [Ellisdon: colour grading skin tones](https://experience.ellisdon.com/brandguide/photography-guide/colour-grading-skin-tones)
- [Adobe Lightroom split toning](https://helpx.adobe.com/si/lightroom-classic/how-to/stylize-photo-with-split-toning.html)
- [SLR Lounge split toning](https://www.slrlounge.com/workshop/split-toning/)
- [PetaPixel film grain](https://petapixel.com/2025/09/19/how-to-emulate-film-grain-in-your-digital-photos/)
- [Adobe Camera Raw vignette and grain](https://helpx.adobe.com/camera-raw/desktop/edit-and-enhance-images/tone-and-color/vignette-grain-effects-camera-raw.html)
- [VSCO halation vs bloom](https://www.vsco.co/learn/halation-vs-bloom-vs-lens-flare)
- [Dehancer bloom](https://dehancer.com/learn/article/bloom-how-it-works)
- [Dehancer halation](https://blog.dehancer.com/halation/)
- [Imgix video VFX bloom](https://docs.imgix.com/apis/video/vfx/video-vfx-bloom)
- [Adobe AE forum on banding](https://community.adobe.com/questions-529/why-am-i-getting-this-artifacting-how-do-i-render-to-avoid-54469)

# Skin anchors film looks; few numbers are sourced

Thirteen film and cinematic looks share one base: exposure and white balance are set first, skin is kept on a neutral-to-warm ramp, and the look is carried by a small set of controls. Those controls are split-tone hue and saturation, black lift, per-hue saturation, and (for some looks) bloom, halation, and grain. Exposure, white balance and vignette are mostly incidental. The number that matters most is not a grade value at all: on 8-bit sRGB output, any positive exposure push above about +0.3 EV starts clipping highlights, so every look has to fit inside a narrow headroom. Almost every per-look value in the research notes is a practitioner convention. The only numbers taken from a cited source are a handful: Vintage lift (10-15%) and desaturation (-15 to -30 points) from a vendor guide, 90s VHS scanline and saturation values from a DaVinci Resolve tutorial, Kelvin ranges for golden and blue light (which sources contradict), and the sRGB code limits from the W3C page. Treat every other value as a starting point to test on reference footage with a waveform, a vectorscope and a skin patch.

## Shared base: exposure, white balance and the skin check

Every look begins with the same correction. The notes recommend a fixed order (inference, consistent with the Frame.io and Ellisdon guidance): exposure, then white balance, then tone curve, then look or LUT, then colour (saturation and split toning), then effects (bloom, halation, vignette), and grain last. The reason for putting grain last is that it hides banding in the final 8-bit output and is not re-graded. Frame.io's guide states that healthy skin occupies "a remarkably narrow range of hues and saturations" and that red or oversaturated skin looks "blotchy" ([Frame.io](https://blog.frame.io/2020/10/05/skin-tones-in-davinci-resolve/)). That is the skin test each look below has to pass. Numeric skin targets (hue angle, saturation percentage) were not published in any source the notes found, so the skin check is visual and on the vectorscope skin line.

The tag key used in every table is:

- **[Src]**: the number is stated by a cited source. Where the notes record the verification level, it is given.
- **[Weak]**: the number comes from a search snippet, a vendor blog, a tutorial or a forum post. Treat it as opinion.
- **[Conv]**: a practitioner convention or inference with no source. Needs device testing.
- **[Math]**: arithmetic from the sRGB transfer function or standard luma coefficients. Not a grade value.

Units differ between tools, so the ranges below are in generic units (EV, Kelvin offset, tint, percent of saturation, hue in degrees) and need mapping to the target app.

## Film emulations split by hue placement and black lift

The four film-emulation looks differ mainly in where the colour sits, not how strong it is. Kodak-inspired warm film puts warmth into the shadows and highlights while keeping midtone skin neutral. Kodak's own Portra material is described as having a "neutrally balanced tone scale from shadows to highlights" ([Kodak Portra technical manual, snippet only](https://manualmachine.com/kodak/portra800/23977277-technical-data-manual)), so the warmth should be a bias, not a cast. Fuji-inspired film works the other way: the character comes from greens and cyan-greens, with deep shadows. Fuji's Velvia page says "deep shadows leave a bold impression" and that "no color is emphasized more than another" ([Fujifilm Velvia](https://www.fujifilm-x.com/en-us/products/film-simulation/velvia/)). That page gives no hue numbers for greens, so the green-shift values below are convention. Vintage film is defined by lifted, milky blacks and desaturation. Darkroom's guide places the bottom-left curve point "somewhere around 10-15% off the bottom" and says desaturation of "15-30 points" is "usually enough" ([Darkroom](https://darkroom.co/help/guide/vintage-film)). Those two are the only sourced numbers for this look, and they come from a single vendor guide. The 90s camcorder look is a different kind of grade: it is mostly chroma bleed, scanlines and 4:3 framing, and the sources disagree on contrast direction.

| Kodak-inspired warm film | Range | Tag |
|---|---|---|
| Exposure | 0 to +0.3 EV | Conv |
| White balance / tint | 0 to +300 K warm (shadows and highlights more than global); tint +2 to +5 magenta | Conv |
| Contrast | Moderate S-curve, soft shoulder; pivot slope about 1.05-1.20 | Conv |
| Highlights | Pull -10 to -25; warm gold 40-60 deg at 5-15% sat | Conv |
| Shadows / split | Amber-brown 30-50 deg, 8-20% sat; midtones near neutral | Conv |
| Saturation | Global 0 to -5; vibrance +5 to +15 | Conv |
| Fade | 0 to 5% black lift | Conv |
| Grain | 10-20%, fine | Conv |
| Bloom / halation | 0-10%, warm if used | Conv |
| Vignette | 0 to -10% | Conv |

| Fuji-inspired film | Range | Tag |
|---|---|---|
| Exposure | 0 to +0.2 EV | Conv |
| White balance / tint | Temperature 0 to -200 K; tint -3 to -8 (green) | Conv |
| Contrast | Medium-high; lower shadow point | Conv |
| Highlights | Tight, not rolled off | Conv |
| Shadows | Deep, green-teal 160-190 deg, 5-15% sat | Conv |
| Greens (HSL) | Hue shift of -5 to -15 deg (the notes do not settle the direction); sat +10 to +25 on greens only | Conv |
| Cyans / blues | Teal 180-200 deg, sat +5 to +15; keep skies apart from skin | Conv |
| Saturation | Global +5 to +15 with vibrance; greens via HSL, not global | Conv |
| Fade / grain / vignette | 0-3% / 15-25% / 0 to -15% | Conv |
| Halation | Off or minimal | Conv |

| Vintage film | Range | Tag |
|---|---|---|
| Exposure | 0 EV; slightly expose right so blacks stay clean | Conv; [Weak](https://filmora.wondershare.com/video-creative-tips/faded-film-color-grading-lut-filter-ideas.html) |
| White balance / tint | Warm 0 to +200 K; tint 0 to +3 | Conv |
| Contrast | Low to medium; flattened RGB curve | Conv |
| Highlights | Pull -5 to -15 to avoid clipping on a lifted base | Conv |
| Black lift | Bottom-left point 10-15% | [Src (vendor)](https://darkroom.co/help/guide/vintage-film) |
| Split toning | Shadows amber 30-45 deg, 10-20%; highlights peach 35-50 deg, 5-12% | Conv |
| Saturation | -15 to -30 points (Darkroom); or vibrance -5 to -10 | Src (vendor); Conv |
| Grain | 20-35%, medium size; "light touch" per Darkroom | Conv |
| Vignette | -10 to -20%, subtle | Conv |

| 90s camcorder (DV / VHS) | Range | Tag |
|---|---|---|
| Exposure | +0.1 to +0.3 EV; blown highlights accepted | Conv; [Weak](https://www.premiumbeat.com/blog/create-dv-camcorder-look-after-effects/) |
| White balance / tint | +100 to +300 K warm; tint +2 to +5 magenta | Conv |
| Contrast | 0 to -20%; sources disagree (one says reduce about 20%, another says crush blacks slightly) | [Weak](https://www.vidio.ai/blog/article/how-to-create-a-retro-look-in-premiere-pro) |
| Highlights | No roll-off; allow clipping in named areas only | Conv |
| Shadows | -5 to -10 or near zero; cyan-blue cast | Conv |
| Chroma bleed | Chroma blur 2-6 px; or raise U and V with Y held (no amount given) | Conv; [Src (tutorial)](https://davinciresolve21.com/blog/davinci-resolve-how-to-create-a-vhs-retro-look) |
| Saturation | +5 to +10 points over balanced | [Src (tutorial)](https://davinciresolve21.com/blog/davinci-resolve-how-to-create-a-vhs-retro-look) |
| Scanlines | 15-30% opacity, Multiply | [Src (tutorial)](https://davinciresolve21.com/blog/davinci-resolve-how-to-create-a-vhs-retro-look) |
| Grain / noise | 30-50% | Conv |
| Bloom | Low to medium, soft golden wash with gentle highlight bloom (Filmora description, no URL retained in notes) | Conv; Weak |
| Framing | 4:3 letterbox 1.33 | [Src (tutorial)](https://davinciresolve21.com/blog/davinci-resolve-how-to-create-a-vhs-retro-look) |
| Chromatic aberration | R 5 / B 5 (tool units, not grade units) | [Weak](https://www.premiumbeat.com/blog/create-dv-camcorder-look-after-effects/) |
| Vignette / fade | 0 to -10% / 0-5% | Conv |

The Resolve VHS guide also gives the chroma subsampling facts that explain the look: about 3 MHz of luma against about 300 kHz of chroma, roughly one-tenth of the luma bandwidth ([DaVinci Resolve VHS guide](https://davinciresolve21.com/blog/davinci-resolve-how-to-create-a-vhs-retro-look)). Those are format facts, not grade settings, but they justify why chroma blur is the key control here.

## Time-of-day and teal-orange looks move the white balance

Teal and orange works because skin sits in the orange range and teal is close to its complement, so cool shadows separate a warm subject from the background. Adobe's explanation is qualitative and confirms the placement rule: push blues and teals into the shadows, oranges and yellows into the highlights ([Adobe](https://www.adobe.com/creativecloud/video/hub/features/why-use-orange-teal-grading)). The notes found no numeric split-toning values in any readable source. The teal-orange figures below are conventions, and the one caution the notes raise is that the look was calibrated on lighter skin, so on deeper skin the orange push can read as oversaturated and cost shadow detail (weak sources: [Pixflow](https://pixflow.net/blog/teal-and-orange-color-grading/)).

Golden and blue hour are graded as the same kind of move in opposite directions. The Kelvin figures for the light itself are contradictory: [Adobe's golden hour page](https://www.adobe.com/creativecloud/photography/discover/golden-hour) and a second Adobe guide give about 2500-4000 K for sunrise and sunset light, and the blue-hour figure of about 9000-10000 K is also only a snippet. The sources also disagree on the direction of the blue-hour white balance change: [Adorama](https://www.adorama.com/alc/white-balance-photography/) says cooler suits blue hour, while [Videomaker](https://www.videomaker.com/article/14939) says a lower setting makes the scene bluer. The notes say the blue-hour white balance direction has to be calibrated on test footage.

| Teal and orange | Range | Tag |
|---|---|---|
| Exposure | -0.3 to +0.1 EV | Conv |
| White balance / tint | Temperature -200 to +200 K (cool shadow bias); tint near 0 | Conv |
| Contrast | +10 to +25, moderate S-curve | Conv |
| Shadows | Teal 180-210 deg, 15-35% sat | Conv |
| Highlights | Orange 25-40 deg, 8-25% sat; halve on deeper skin | Conv |
| Saturation | Global 90-110%; teal and orange carried by split toning | Conv |

| Golden hour | Range | Tag |
|---|---|---|
| Exposure | 0 to +0.3 EV | Conv |
| White balance / tint | +300 to +1000 K warm; tint 0 to +5 magenta | Conv |
| Contrast | +5 to +15 | Conv |
| Highlight split | Gold 35-50 deg, 10-25% sat | Conv |
| Shadow split | Warm-neutral 25-40 deg, 5-10% sat | Conv |
| Saturation | 105-115% overall, oranges pushed | Conv |
| Bloom / halation | 5-15% | Conv |
| Note | Watch red-channel clipping in the highlights | [Weak](https://www.adobe.com/creativecloud/photography/discover/golden-hour) |

| Blue hour | Range | Tag |
|---|---|---|
| Exposure | -0.3 to -0.7 EV | Conv |
| White balance / tint | Cool -500 to -1500 K (or blue shadow split); tint 0 to +5 to avoid green | Conv; direction disputed |
| Contrast | +10 to +20 | Conv |
| Saturation | 80-100% overall; blues 110-120% on the blue hue only | Conv |
| Blacks | Lifted 2-5% toward blue | Conv |
| Practicals | Warm split 30-40 deg, 15-30% sat, masked to the lights | Conv |

## Moody, noir and desaturated looks trade saturation for black control

These three looks share a restraint on saturation and a firm black point, but they reach it differently. Moody cinema crushes the shadows so the frame reads as dark and heavy, and it uses a dark vignette and teal or blue shadows. The notes have one sourced definition: crushed blacks push shadows to black to tighten the frame, while lifted blacks give a faded look ([Higgsfield](https://higgsfield.ai/@shion_movie_creator/blogs/62-color-grades-en), weak). The numbers for crushing (about 1-2% of pixels clipping to 0) and the vignette (20-40%) are conventions. Black-and-white noir is a channel mix before it is a curve. A neutral conversion uses the luma weights of 30% red, 59% green and 11% blue, which are the Rec.601 coefficients rather than Rec.709 (about 21/72/7). A red-filter emulation pushes red up and blue down to darken skies; the notes give it as 40-60 red, 20-40 green and -10 to 0 blue. Those numbers conflict with a Creative COW user who keeps reds at 20% or below ([Creative COW](https://creativecow.net/?p=58150), anecdote), but the two describe different intents, and the notes do not resolve it. The B&W image should also be somewhat more contrasty than its colour equivalent ([Google Groups thread](https://groups.google.com/g/tpagviewhamco/c/JOvGvGSYdwU), weak).

Desaturated cinema is a global-saturation pull with skin protected. Adobe's guidance that vibrance "protects skin tones" (search snippet) is the reason the notes prefer vibrance over saturation. The percent figures are conventions. The only tutorial number, Filmora's 5-10% reduction, is for a mild muted look, not a moody one ([Filmora](https://filmora.wondershare.com/video-creative-tips/muted-color-tone-video-filter.html), weak). Vintage uses "15-30 points" and desaturated cinema uses 60-85% of original; those are different scales and should not be compared directly.

| Moody cinema | Range | Tag |
|---|---|---|
| Blacks | Black point so about 1-2% of pixels clip to 0; blacks -5 to -15 | Conv |
| Contrast | +15 to +30; lower shadow gamma | Conv |
| Saturation | Global 60-85%; keep skin via vibrance or hue-selective control | Conv |
| Shadows | Teal or blue at 20-35% sat | Conv |
| Vignette | 20-40%, midpoint 40-50%, feather wide | Conv |
| Grain | 10-25, medium, heavier in shadows | Conv |
| Fade | 3-6% if a faded variant is wanted; crush and fade conflict, so pick one | Conv |

| Noir (black and white) | Range | Tag |
|---|---|---|
| Channel mix (neutral) | Red 30 / green 59 / blue 11 (Rec.601 luma) | Math |
| Channel mix (red filter) | Red 40-60 / green 20-40 / blue -10 to 0; keep total near 100 | Conv |
| Contrast | S-curve +20 to +40; blacks -5 to -15; whites +5 to +10 | Conv |
| Exposure | Keep skin midtones near 50-60% luma | Conv |
| Grain | 15-35, coarser size, more in shadows | Conv |
| Vignette | 15-30% | Conv |
| Fade | 0-2% | Conv |

| Desaturated cinema | Range | Tag |
|---|---|---|
| Saturation | Global 60-85%; vibrance 0 to -20; skin hues held at 85-95% | Conv |
| Contrast | S-curve +15 to +25; blacks lifted 2-5% | Conv |
| Split toning | Teal shadows 10-20%; warm highlights 5-15%; both kept low | Conv |
| Grain | 5-15 | Conv |

## Diffusion and portrait looks run on bloom and black lift, not blur

Dreamy and soft-portrait looks depend on two separate effects that Adobe distinguishes: bloom gives "a soft, even glow across highlights", and halation gives "a colored, retro halo around bright edges" ([Adobe Camera Raw, snippet](https://helpx.adobe.com/my_en/camera-raw/using/vignette-grain-effects-camera-raw.html)). Physical diffusion filters lift the blacks and reduce contrast across the whole frame ([Moment vs Tiffen](https://www.shopmoment.com/articles/moment-cinebloom-vs-tiffen-black-pro-mist-diffusion-filter), vendor). The notes recommend approximating this with a highlight-keyed bloom plus a small black lift, not a global lift, so deep blacks survive. Halation is warm because the film's yellow filter layer sits ahead of the blue-sensitive emulsion, and Digital Production notes that it can be recreated as a parallel node in a grade ([Digital Production](https://digitalproduction.com/2024/01/30/halation-and-diffusion-on-the-hunt-for-the-ultimate-film-look/), numeric sections paywalled). The bloom threshold, radius and opacity values below are conventions: no published colourist guide gave numeric bloom settings.

Soft portrait is a gentler version of the same approach. Its highlights roll off with a shoulder, skin stays neutral, and bloom is kept neutral and low. The notes recommend a neutral-coloured bloom because a pink or yellow glow can cast onto skin. Urban documentary is the opposite: it is the least stylised look in the set, and its black and white points are set on a scope rather than by taste.

| Dreamy / soft diffusion | Range | Tag |
|---|---|---|
| Contrast / clarity | Contrast -10 to -20; clarity -10 to -20 | Conv |
| Black lift | +3 to +8% | Conv |
| Bloom | Threshold top 5-10% luminance; radius 10-30 px at 1080p; amount 10-30% | Conv |
| Halation | Parallel node on highlights; hue 15-30 deg; opacity 10-25%; blacks protected | Conv |
| Saturation | 90-100% | Conv |
| Grain | 5-15, fine | Conv |

| Soft portrait | Range | Tag |
|---|---|---|
| Exposure | +0.1 to +0.3 EV (high-key) | Conv |
| White balance / tint | Neutral to +200 K; tint 0 to +3 | Conv |
| Contrast | Low to medium; soft S-curve with highlight shoulder | Conv |
| Highlights | Pull -10 to -25; keep hair and eye detail | Conv |
| Shadows | Lift +5 to +10; blue-cyan 3-6%, very low sat | Conv |
| Split toning | Highlights peach 30-40 deg, 3-8%; shadows neutral | Conv |
| Saturation | Global -5 to +5; vibrance +5 to +10 | Conv |
| Fade | 3-8% | Conv |
| Bloom | 10-25% opacity, neutral colour; halation optional, 0-10% warm | Conv |
| Grain / vignette | 5-10% or off / 0 to -10% or none | Conv |

| Urban documentary | Range | Tag |
|---|---|---|
| Exposure | 0 EV; check the scope for clipping | Conv |
| White balance / tint | Match the shot; tint 0 to +/-2 | Conv |
| Contrast | Medium S-curve with light roll; black point on scope | Conv |
| Highlights | Pull -5 to -15 | Conv |
| Shadows | Neutral to slightly cool, 200-220 deg, 2-5% | Conv |
| Split toning | 2-4% maximum, or none | Conv |
| Saturation | Global -5 to +5; vibrance 0 to +5 | Conv |
| Fade / grain / vignette | 0-3% / 0-10% / off or -5% max | Conv |
| Bloom / halation | Off | Conv |

## What makes a grade feel off

The most common failure is clipping, and the 8-bit limit makes it a hard ceiling. In display-referred sRGB, code 255 is the top of the range with no headroom. Using the sRGB transfer function, code 188 is about linear 0.50, so a +1 EV push clips anything above roughly code 188 ([Math](https://www.w3.org/Graphics/Color/sRGB.html)). At +0.3 EV, code 230 (linear about 0.79) rises to about 252. The notes' safe ceiling is therefore skin and specular highlights at code 225-240, and the exposure window at -1.0 to +0.3 EV ([Conv]). The W3C page confirms that 8-bit codes run from 0 to 255 and that values outside range are clipped. Boris FX notes that 8-bit gives 256 tones per channel against 65,536 at 16-bit, which is why stacked pushes band in sky and gradients ([Boris FX](https://borisfx.com/blog/what-is-color-banding-and-how-to-work-with-it/)). A saturation boost on a bright colour clips the strongest channel first and shifts the hue, so highlights need their own saturation limit.

Colour casts come from white balance and tint. The notes' estimate is that each channel's gain should stay within about 8% of 1.0 on a phone grade, which is a convention. The app-specific Kelvin numbers in the tables above cannot be checked against that limit without the app's mapping, and the one published formula the notes found is ad hoc and hits a total channel collapse at +200 (r = 1 + T/200), which shows how far slider scales vary ([agx-photo](https://docs.rs/crate/agx-photo/0.2.0/source/src/adjust/white_balance.md)). Red or magenta skin is a sign of too much warmth or saturation in the skin band. The Frame.io skin guide suggests a green gain on a primary to bring a magenta cast back to the skin line, and hue-vs-hue fixes of about 5-8 degrees, though that figure comes from one colourist article and is not generalised. Over-saturated skin looks "blotchy, almost intoxicated" and washed-out skin looks "pale, sick, or malnourished" ([Frame.io](https://blog.frame.io/2020/10/05/skin-tones-in-davinci-resolve/)). Those are qualitative, and they are the reason the notes say most "off" grades are a skin problem first.

Crushed shadows, muddy midtones from a flattened curve, and digital-looking grain are the other frequent faults. The notes give no numeric threshold for any of them, so the fixes listed (raise the black floor to code 8-15, lower the midtone lift, use varied grain and apply it last) are conventions to check on the phone.

## Conclusion

The research supports a simpler model than the number of looks suggests. Each look is a short list of decisions: the split-tone hue pair (warm against cool, or green against neutral), how much the blacks are lifted or crushed, how far saturation is pulled per hue, and whether bloom, halation or grain carry the character. Exposure, white balance and vignette mostly set the frame before the look starts. Two conclusions stand out. First, the notes disagree on several points that matter for the look itself: the direction of the blue-hour white balance change, the direction of the Fuji green shift, the contrast direction for 90s camcorder, and the red-channel weight for noir. These are not settled by the sources and need reference footage. Second, the notes' Kelvin, grain and vignette values are on different scales across tools (the same "10-20%" grain is not the same amount in two apps), so no look can be shipped with these numbers without a calibration pass.

The practical next step is a test set rather than more research: one skin patch, one grey card and one highlight test frame, graded through each look and checked on a waveform, a vectorscope and a histogram on the phone. Only the numbers marked [Src] carry a citation, and even those are one vendor's or one tutorial's figures. Everything else is a starting point for testing.

## Verification status

Verified in the notes: the W3C sRGB facts (code limits, primaries) from a read page; Adobe's qualitative teal-orange rationale (fetched); the Fuji Velvia wording (page read, no numbers); and the Darkroom vintage figures (cited from the vendor guide; the notes do not record whether the page was read in full). The Kodak Portra 400 PDF and the Adobe Camera Raw bloom, halation and vignette pages could not be read (403 or unreadable), so their statements are search snippets. The Dehancer bloom article returned 404. The Digital Production numeric sections are paywalled. Every other number in this report is a convention or inference and needs on-device testing before use.

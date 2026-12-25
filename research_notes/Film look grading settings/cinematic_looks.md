# Cinematic Colour Grade Looks: Grading Settings and Value Ranges

Label key used below: **[S]** = stated in a fetched or search-visible source (link given). **[S-weak]** = only in a search snippet, a product/vendor blog or a forum post, so treat as opinion. **[C]** = colourist convention from general practice, NOT verified against a published source; these numbers are starting points to test, not citable facts. Value ranges are given in generic app units (EV, Kelvin offset, tint -100..+100, saturation %, hue in degrees on the colour wheel, 0-100 amounts) and must be mapped to the target app's scale.

## Why does teal-and-orange work, and what are typical shadow/highlight offsets?

### Takeaway
Teal-and-orange works because skin sits in the orange part of the spectrum and teal is close to complementary to it, so cool shadows separate a warm subject from the background. Published sources agree on the reasoning but give no numeric offsets, so the offsets below are conventions to test.

### Cited Findings
- Skin tones generally fall in the orange range, so teal in the shadows makes skin stand out — [PetaPixel](https://petapixel.com/2017/02/23/orange-teal-look-popular-hollywood/) (summary via search; page returned 403/404 on fetch) and [Adobe Creative Cloud](https://www.adobe.com/creativecloud/video/hub/features/why-use-orange-teal-grading) (fetched, confirmed).
- Teal and orange are complementary and contrast strongly; cool shadows behind a warm subject create separation — [Adobe Creative Cloud](https://www.adobe.com/creativecloud/video/hub/features/why-use-orange-teal-grading) (fetched).
- Placement guidance: push blues/teals into shadows, oranges/yellows into highlights — [Adobe Creative Cloud](https://www.adobe.com/creativecloud/video/hub/features/why-use-orange-teal-grading) (fetched). Adobe gives no numeric values.
- The look was calibrated around lighter skin tones; on deeper skin the orange push can look oversaturated and cost shadow detail — [Pixflow](https://pixflow.net/blog/teal-and-orange-color-grading/) and [DIYPhotography](https://www.diyphotography.net/?p=312750) (search summary, full article truncated on fetch) [S-weak]. Practitioners protect skin with masks or secondary corrections — [DIYPhotography](https://www.diyphotography.net/?p=312750) [S-weak]; [Mixing Light](https://mixinglight.com/color-grading-tutorials/protecting_skin_tone) (title only, members-only).
- The look fights green/earth-toned material such as period drama or moody horror — [search summary of multiple blogs] [S-weak].

### Inferences
- Shadows: teal/cyan hue roughly 180-210 deg, saturation 15-35 % in the shadow tone or split-tone shadow control [C].
- Highlights: orange hue roughly 25-40 deg, saturation 8-25 % [C]. Keep highlight saturation lower than shadow saturation so skin stays readable [C].
- White balance: slight cool shadow bias, temperature offset around -200 to +200 K, tint near 0; skin should stay near neutral-warm [C].
- Exposure: -0.3 to +0.1 EV overall; contrast +10 to +25 (S-curve, moderate) [C].
- Saturation: global 90-110 %, with the teal and orange carried by split toning [C].
- Skin protection: keep the orange channel off skin with a luminance/hue mask or a secondary correction; reduce the orange highlight amount by roughly half on deeper skin [C, supported by [S-weak] sources above].
- Intensity scales with how far the wheels are dragged from centre; one colourist's remark on this is in the search summary (Pixflow / Vegas blog) [S-weak].

### Gaps
- No primary source gives numeric split-toning hue or saturation values; all numbers above are conventions.
- The DIYPhotography and Mixing Light articles (the most specific on skin protection) were not readable (truncated or members-only).

## How are blue hour and golden hour graded (colour temperature, saturation, contrast)?

### Takeaway
Golden hour is a warm push and blue hour is a cool push. Source Kelvin figures for the light itself disagree, so the grade values here are conventions to check on your own footage.

### Cited Findings
- Golden hour light is about 3000-4000 K in one source and 2500-3500 K in another (sunrise/sunset) — [Adobe "What is golden hour?"](https://www.adobe.com/creativecloud/photography/discover/golden-hour) and [Adobe camera settings guide](https://www.adobe.com/creativecloud/photography/hub/guides/camera-settings-sunrise-photography.html) (search summaries) [S-weak]. Warm yellows, oranges and reds dominate; watch red-channel clipping [S-weak].
- Blue hour is listed at about 9000-10000 K in one guide [S-weak] (Videomaker/Scribd/Pixflow search summaries). Another source gives a range from daylight (about 5500 K, bluish) up to 10000 K (warm/magenta) — same search summary [S-weak]. The sources disagree on direction: Adorama says cooler white balance suits blue hour; Videomaker says a lower WB setting makes the scene bluer — [Adorama](https://www.adorama.com/alc/white-balance-photography/), [Videomaker](https://www.videomaker.com/article/14939) [S-weak].
- A blue-hour example used WB over 15000 K as a deliberate creative shift; the same article says most cases need a much smaller change — [Adorama](https://www.adorama.com/alc/white-balance-photography/) [S-weak].
- Kelvin is the most precise way to dial WB — [Ulanzi](https://www.ulanzi.com/en-ca/blogs/knowledges/kelvin-matching-golden-hour-fill-guide) [S-weak]. A Vimeo tutorial from Color Grading Central covers suggesting golden hour, dusk and day-for-night in post — [Vimeo](https://vimeo.com/26353987) [S-weak].

### Inferences
- Golden hour grade [C]: WB shift warm +300 to +1000 K relative to neutral; tint 0 to +5 magenta; exposure 0 to +0.3 EV; contrast +5 to +15; saturation 105-115 % overall with oranges pushed; highlight split warm (hue 35-50 deg, saturation 10-25 %); shadow split warm-neutral (hue 25-40 deg, saturation 5-10 %); bloom or halation low (5-15 %).
- Blue hour grade [C]: WB shift cool -500 to -1500 K (or equivalent blue split in shadows); tint 0 to +5 magenta to avoid green cast; exposure -0.3 to -0.7 EV; contrast +10 to +20; saturation 80-100 % with blues boosted in HSL (saturation 110-120 % on blue hue only); blacks lifted 2-5 % blue; warm practical lights kept as a warm highlight split (hue 30-40 deg, sat 15-30 % masked to the lights).

### Gaps
- No source gives a single agreed blue-hour Kelvin value; the direction of the WB change is disputed.
- No source gives a measured saturation or contrast number for either look.

## What makes moody cinema grades (crushed blacks, desaturation, vignette)?

### Takeaway
Moody grades rely on crushed or near-black shadows, desaturation with cool or teal shadows, and a dark vignette. The numbers below are conventions; the only sourced definition is the crushed-versus-lifted distinction.

### Cited Findings
- Crushed blacks: shadows go fully black to tighten the frame, suited to strong cool night scenes; lifted blacks give a faded look — [Higgsfield LUT blog](https://higgsfield.ai/@shion_movie_creator/blogs/62-color-grades-en) [S-weak].
- Avoid letting important shadow detail clip to pure black; fine-tune the curve — [Filmora](https://filmora.wondershare.com/video-creative-tips/muted-color-tone-video-filter.html) [S-weak].
- Lowering overall saturation by about 5-10 % while lifting blacks slightly keeps shadows soft — [Filmora](https://filmora.wondershare.com/video-creative-tips/muted-color-tone-video-filter.html) [S-weak]. This is a mild desaturation, not a moody one.

### Inferences
- Crushed blacks [C]: black point set so about 1-2 % of pixels clip to 0; blacks -5 to -15; contrast +15 to +30; shadow gamma slightly lower.
- Desaturation [C]: global saturation 60-85 %; keep skin via a per-hue or vibrance control, not global saturation; shadows teal or blue at saturation 20-35 %.
- Vignette [C]: amount 20-40 %, midpoint about 40-50 %, feather wide.
- Grain [C]: 10-25 amount, medium size, applied more in shadows.

### Gaps
- No source gave measured numbers for crushed-black percentages or vignette amounts. Adobe's Camera Raw vignette and grain reference could not be read (HTTP 403).

## How is black-and-white graded (channel mix, contrast, grain)?

### Takeaway
A B&W conversion is a weighted channel mix, followed by a stronger curve than the colour version and a grain layer. Sources agree on the logic but give few numbers, and the forum numbers are anecdotal.

### Cited Findings
- Different B&W film stocks have different sensitivity to R, G and B; this is simulated by setting grey-destination coefficients (channel mixer) — [darktable manual](https://docs.darktable.org/usermanual/stable/en/module-reference/processing-modules/channel-mixer/) (the manual page was redirected and the numbers were not extracted) [S-weak]; and a Taylor & Francis chapter on simulating coloured-filter B&W (search summary) [S-weak].
- A Creative COW user keeps reds at 20 % or less, uses lots of green, and notes that too much blue adds grain — [Creative COW](https://creativecow.net/?p=58150) [S-weak; anecdote].
- Most skin colour is in the red channel, so lowering red changes skin rendering — [PremiumBeat](https://www.premiumbeat.com/blog/using-the-channel-mixer-for-a-better-black-and-white) [S-weak].
- A B&W image should be somewhat more contrasty than its colour equivalent — [Google Groups thread](https://groups.google.com/g/tpagviewhamco/c/JOvGvGSYdwU) [S-weak].
- Adobe Premiere's channel mixer was reportedly replaced by Film Impact Tools FX Channel Mix in version 25.5.0 — user report on an Adobe community thread [S-weak].

### Inferences
- Channel mix [C]: a neutral start is R 30 %, G 59 %, B 11 % (luminance weights, sums to 100). Noir (red-filter emulation): R 40-60 %, G 20-40 %, B -10 to 0 %; this darkens blue skies. Keep the total at about 100 % so exposure is preserved.
- Contrast [C]: S-curve +20 to +40; blacks -5 to -15; whites +5 to +10.
- Grain [C]: 15-35 amount, coarser size for noir; more in shadows.
- Vignette [C]: 15-30 %.
- Exposure: adjust to keep skin midtones around 50-60 % luminance.

### Gaps
- Grain and B&W: the Creative COW question about adding grain after the colour conversion got no answer in the search results.
- No source gives a validated set of channel-mix values for a noir look.

## How is diffusion or dreamy softness approximated (bloom, lifted blacks, contrast reduction)?

### Takeaway
Diffusion lifts blacks and reduces contrast across the whole frame, while halation is a warm glow around highlights. A grade can approximate both with a highlight-keyed bloom layer and a black lift, but sources give few measured numbers.

### Cited Findings
- Adobe's Camera Raw styles distinguish diffusion (hazy softening across the frame), bloom (soft even glow on highlights) and halation (coloured halo around bright edges) — [Adobe Camera Raw Glow/Vignette/Grain](https://helpx.adobe.com/be_en/camera-raw/desktop/edit-and-enhance-images/tone-and-color/vignette-grain-effects-camera-raw.html) (summary via search, not fetched) [S-weak].
- Soft optics cause a global drop in contrast; bloom is local, at areas of maximum exposure — [Dehancer](https://dehancer.com/learn/article/bloom-how-it-works) (search summary; the fetch returned 404) [S-weak].
- Physical diffusion filters lift black levels and reduce contrast across the frame — [Moment CineBloom review](https://alikgriffin.com/moment-cinebloom-filter-review-sample-photos) and [Moment vs Tiffen shootout](https://www.shopmoment.com/articles/moment-cinebloom-vs-tiffen-black-pro-mist-diffusion-filter) [S-weak; vendor].
- Real halation can sit on highlights while blacks stay deep — [Fstoppers guest article](https://fstoppers.com/guest/use-halation-624893) (search summary) [S-weak].
- Halation is warm or orange-red, not blue, because of the yellow filter layer ahead of the blue-sensitive emulsion layer; Adobe's Halation Warmth control runs yellow to red — [Digital Production](https://digitalproduction.com/2024/01/30/halation-and-diffusion-on-the-hunt-for-the-ultimate-film-look/) (fetched; the article's numeric sections are paywalled) and Adobe Camera Raw docs (search summary) [S-weak]. The Digital Production article also notes that halation can be recreated with parallel nodes in a colour grade — [Digital Production](https://digitalproduction.com/2024/01/30/halation-and-diffusion-on-the-hunt-for-the-ultimate-film-look/) (fetched excerpt).
- Halation is strictly a film-stock effect; digital is always a simulation — [search summary] [S-weak].

### Inferences
- Bloom [C]: threshold high so only highlights bloom (top 5-10 % of luminance); radius 10-30 px at 1080p; amount 10-30 %.
- Halation [C]: a parallel node keyed on highlights; warm tint (hue 15-30 deg); opacity 10-25 %; blacks protected.
- Lifted blacks [C]: +3 to +8 % black lift for diffusion.
- Contrast [C]: -10 to -20 global; clarity -10 to -20 if available.
- Saturation [C]: 90-100 %.
- Grain [C]: 5-15, fine.
- Recommendation: apply the glow as a localised bloom, not a global lift, so deep blacks survive — [search summaries of Digital Production and Dehancer] [S-weak].

### Gaps
- The Digital Production numeric parameters (radius, threshold, blend mode) are paywalled.
- The Dehancer bloom article returned 404 and Adobe's Camera Raw page returned 403, so parameter ranges are unverified.
- No sourced measurement of halation radius or intensity was found.

## What does desaturated cinema involve (saturation levels, contrast, skin protection)?

### Takeaway
Desaturated cinema lowers global saturation, keeps contrast firm, and protects skin with vibrance or hue-selective controls rather than global saturation. The saturation level in published sources is vague, so the numbers are conventions.

### Cited Findings
- Vibrance changes colour intensity while leaving skin tones alone, which makes it safer than global saturation — [Adobe Premiere Pro natural colour corrections](https://helpx.adobe.com/ro/premiere-pro/how-to/natural-color-corrections.html) (search summary; the Adobe page returned 404 on fetch) [S-weak].
- Keep global saturation low and adjust saturation per colour channel — [Filmora natural skin tone pack](https://filmora.wondershare.com/video-creative-tips/natural-skin-tone-cinematic-lut-filter-pack.html) [S-weak].
- Mask the warm or heavy grade off faces with a subject or luminosity mask — [DIYPhotography](https://www.diyphotography.net/?p=312750) (search summary) [S-weak].
- Skin should still read as skin when chroma is pulled back; a teal-orange split can work at moderate saturation — [Melies](https://melies.co/cinematic-techniques/color/desaturation) (search summary) [S-weak].
- A working colourist argues skin tone matters more than any other part of the grade, and the saturation level depends on creative intent — [No Film School](https://nofilmschool.com/color-grading-skin-tone-secrets) (search summary) [S-weak].

### Inferences
- Saturation [C]: global 60-85 %; vibrance +0 to -20 if available; skin hue protected at 85-95 % saturation.
- Contrast [C]: medium-high, S-curve +15 to +25; blacks lifted 2-5 % to avoid harsh shadows.
- Split toning [C]: shadows teal or cool at saturation 10-20 %; highlights warm at saturation 5-15 %; both kept low.
- Grain [C]: 5-15.
- Skin check [C]: view on a vectorscope skin-tone line and a waveform.

### Gaps
- No sourced desaturation percentage for "cinema" looks was found; the Filmora figure (5-10 % reduction) is a rough tutorial number only.
- The Adobe Premiere Pro page could not be fetched to confirm the vibrance claim directly.

## Cross-cutting notes for a grading app with exposure, WB, contrast, saturation, split toning, fade, grain, bloom and vignette

- Halation is not a separate control in the target set. Approximate it with bloom plus a warm highlight split (see the diffusion section).
- Fade is the lifted-black control. Use it for diffusion (3-8 %), faded moody looks (3-6 %), and avoid it for noir (0-2 %).
- Sources disagree on blue-hour WB direction and on teal-orange hue placement. Calibrate on test footage.
- Most numeric values above are conventions [C]; the only numbers taken from sources are the Kelvin ranges for golden and blue hour and the crushed-black definition, all of which come from weak or aggregated sources.

## Overall gaps
- No source with measured split-toning hue or saturation values for teal-orange was readable.
- Paywalled or blocked: DIYPhotography full article, Mixing Light tutorial, Digital Production numeric sections, Adobe Camera Raw vignette/grain page (403), Adobe Premiere natural colour page (404), PetaPixel (403), Dehancer bloom (404).
- Recommend verifying every [C] value on reference footage (a skin-tone patch and a grey card) before shipping presets.

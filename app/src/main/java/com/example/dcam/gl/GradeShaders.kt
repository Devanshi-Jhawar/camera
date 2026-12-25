package com.example.dcam.gl

/**
 * GLSL ES 3.00 shaders for the live colour pipeline. The arithmetic mirrors
 * `grade/GradeMath.kt` line for line; if you change one, change the other.
 */
object GradeShaders {

    const val VERTEX = """#version 300 es
layout(location = 0) in vec2 aPosition;
layout(location = 1) in vec2 aTexCoord;
uniform mat4 uTexMatrix;
out vec2 vUv;
void main() {
    gl_Position = vec4(aPosition, 0.0, 1.0);
    // Camera transform (rotation/mirroring) supplied by CameraX via SurfaceOutput.updateTransformMatrix.
    vUv = (uTexMatrix * vec4(aTexCoord, 0.0, 1.0)).xy;
}
"""

    const val FRAGMENT = """#version 300 es
#extension GL_OES_EGL_image_external_essl3 : require
precision highp float;
precision highp sampler3D;

in vec2 vUv;
out vec4 fragColor;

uniform samplerExternalOES uCamera;
uniform sampler3D uLut;
uniform float uHasLut;
uniform float uLutSize;
uniform vec3 uLutMin;
uniform vec3 uLutInvRange;
uniform float uLutMix;

uniform float uExposure;
uniform vec3 uWb;
uniform float uContrastK;
uniform float uSaturation;
uniform float uShadows;
uniform float uHighlights;
uniform vec3 uShadowTone;
uniform vec3 uHighlightTone;
uniform float uToneStrength;
uniform float uFade;
uniform float uBloom;
uniform float uVignette;
uniform float uGrain;
uniform float uIntensity;
uniform float uSeed;
uniform float uLeak;
uniform float uScanlines;
uniform float uFlicker;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    vec3 orig = texture(uCamera, vUv).rgb;
    // 1. exposure + white balance (temperature/tint gains)
    vec3 c = orig * uExposure * uWb;
    // 2. contrast around mid grey
    c = (c - 0.5) * uContrastK + 0.5;
    // 3. luminance-weighted shadows / highlights
    float l = dot(c, vec3(0.2126, 0.7152, 0.0722));
    float sw = (1.0 - l) * (1.0 - l);
    float hw = l * l;
    c += uShadows * 0.15 * sw + uHighlights * 0.15 * hw;
    // 4. saturation about luminance
    c = vec3(l) + (c - vec3(l)) * uSaturation;
    // 5. split toning
    c *= 1.0 + (uShadowTone - 1.0) * (uToneStrength * sw);
    c *= 1.0 + (uHighlightTone - 1.0) * (uToneStrength * hw);
    // 6. fade (lifted blacks, compressed range)
    c = c * (1.0 - 0.5 * uFade) + 0.12 * uFade;
    c = clamp(c, 0.0, 1.0);
    // 7. 3D LUT, trilinear via GPU sampler, blended by strength
    if (uHasLut > 0.5) {
        vec3 n = clamp((c - uLutMin) * uLutInvRange, 0.0, 1.0);
        vec3 coord = (n * (uLutSize - 1.0) + 0.5) / uLutSize;
        vec3 lc = texture(uLut, coord).rgb;
        c += (lc - c) * uLutMix;
    }
    // 8. bloom / halation: glow only in the brightest tones
    float glow = uBloom * 0.25 * smoothstep(0.7, 1.0, dot(c, vec3(0.2126, 0.7152, 0.0722)));
    c += glow;
    // 9. vignette
    float dist = length(vUv - 0.5) * 1.414;
    c *= 1.0 - uVignette * 0.85 * smoothstep(0.35, 1.0, dist);
    // 9b. light leak: warm bleed that grows toward the edges (same distance as the vignette)
    float leakA = uLeak * 0.5 * smoothstep(0.5, 1.0, dist);
    c = 1.0 - (1.0 - c) * (1.0 - vec3(1.0, 0.45, 0.12) * leakA);
    // 9c. scanlines (every second row) and flicker (video only, driven by the frame seed)
    float scanRow = step(0.5, fract(gl_FragCoord.y * 0.5));
    c *= 1.0 - uScanlines * 0.25 * scanRow;
    c *= 1.0 + uFlicker * 0.06 * (hash(vec2(uSeed, 1.0)) - 0.5);
    // 10. grain
    float n = (hash(gl_FragCoord.xy + vec2(uSeed)) - 0.5) * uGrain * 0.10;
    c += n;
    c = clamp(c, 0.0, 1.0);
    // 11. overall intensity: mix graded result with the untouched camera frame
    c = orig + (c - orig) * uIntensity;
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
"""
}

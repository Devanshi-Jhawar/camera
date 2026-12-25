package com.example.dcam.gl

/**
 * Shaders for the date-stamp overlay, drawn as a full-screen pass. The fragment shader keeps only a
 * small rectangle (in buffer coordinates) and samples the text rotated, because the output buffer is
 * landscape while the display shows it rotated 90 degrees.
 */
object StampShaders {
    const val VERTEX = """#version 300 es
layout(location = 0) in vec2 aPosition;
layout(location = 1) in vec2 aTexCoord;
out vec2 vUv;
void main() {
    gl_Position = vec4(aPosition, 0.0, 1.0);
    vUv = aTexCoord;
}
"""

    const val FRAGMENT = """#version 300 es
precision highp float;
in vec2 vUv;
out vec4 fragColor;
uniform sampler2D uStamp;
uniform vec4 uRect;   // stamp rectangle in normalised buffer coordinates (x0, y0, x1, y1)
uniform vec2 uRes;    // buffer size in pixels
void main() {
    vec2 q = (gl_FragCoord.xy / uRes - uRect.xy) / (uRect.zw - uRect.xy);
    if (q.x < 0.0 || q.x > 1.0 || q.y < 0.0 || q.y > 1.0) discard;
    // Text runs along buffer y and its top is at buffer x = 0, so it reads upright on screen.
    fragColor = texture(uStamp, vec2(q.y, q.x));
}
"""
}

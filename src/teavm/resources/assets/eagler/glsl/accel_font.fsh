uniform sampler2D u_inputTexture;
uniform vec4 u_color4f;
uniform vec4 u_colorBias4f;
varying vec2 v_textureCoords2f;
varying vec4 v_color4f;

void main() {
    vec4 glyph = texture2D(u_inputTexture, v_textureCoords2f);
    vec4 color = v_color4f * u_color4f + u_colorBias4f;
    gl_FragColor = vec4(color.rgb * glyph.rgb, color.a * glyph.a);
}

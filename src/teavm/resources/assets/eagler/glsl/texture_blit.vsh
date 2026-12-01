EAGLER_VSH_LAYOUT_BEGIN()
EAGLER_IN(0, vec2, a_position2f)
EAGLER_VSH_LAYOUT_END()

uniform vec4 u_srcCoords4f;
uniform vec4 u_dstCoords4f;
varying vec2 v_textureCoords2f;

void main() {
    vec2 quadCoord = a_position2f * 0.5 + 0.5;
    v_textureCoords2f = u_srcCoords4f.xy + quadCoord * u_srcCoords4f.zw;
    gl_Position = vec4(u_dstCoords4f.xy + quadCoord * u_dstCoords4f.zw, 0.0, 1.0);
}

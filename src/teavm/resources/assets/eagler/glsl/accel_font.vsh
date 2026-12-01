EAGLER_VSH_LAYOUT_BEGIN()
EAGLER_IN(0, vec3, a_position3f)
EAGLER_IN(1, vec2, a_charPosition2s)
EAGLER_IN(2, vec2, a_charCoord2b)
EAGLER_IN(3, vec4, a_color4b)
EAGLER_VSH_LAYOUT_END()

uniform mat4 u_matrixTransform;
uniform vec2 u_charSize2f;
uniform vec2 u_charCoordSize2f;
varying vec2 v_textureCoords2f;
varying vec4 v_color4f;

void main() {
    vec2 pixelPosition = a_charPosition2s + a_position3f.xy * u_charSize2f;
    gl_Position = u_matrixTransform * vec4(pixelPosition, 0.0, 1.0);
    v_textureCoords2f = (a_charCoord2b + vec2(a_position3f.x, a_position3f.z))
            * u_charCoordSize2f;
    v_color4f = a_color4b;
}

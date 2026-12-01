EAGLER_VSH_LAYOUT_BEGIN()
EAGLER_IN(0, vec3, a_position3f)
EAGLER_VSH_LAYOUT_END()

varying vec2 v_position2f;

void main() {
    v_position2f = a_position3f.xy * 0.5 + 0.5;
    gl_Position = vec4(a_position3f, 1.0);
}

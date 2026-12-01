uniform vec4 u_color4f;
#ifdef COMPILE_ENABLE_TEXTURE2D
uniform sampler2D u_samplerTexture;
#endif
#ifdef COMPILE_ENABLE_LIGHTMAP
uniform sampler2D u_samplerLightmap;
#endif
#ifdef COMPILE_ENABLE_ALPHA_TEST
uniform float u_alphaTestRef1f;
#endif
#ifdef COMPILE_ENABLE_FOG
uniform vec4 u_fogParameters4f;
uniform vec4 u_fogColor4f;
#endif
#ifdef COMPILE_ENABLE_BLEND_ADD
uniform vec4 u_colorBlendSrc4f;
uniform vec4 u_colorBlendAdd4f;
#endif

varying vec4 v_color4f;
varying vec2 v_textureCoords01;
#ifdef COMPILE_ENABLE_LIGHTMAP
varying vec2 v_textureCoords02;
#endif
#ifdef COMPILE_ENABLE_MC_LIGHTING
varying vec3 v_lighting3f;
#endif
#ifdef COMPILE_ENABLE_FOG
varying float v_fogDistance1f;
#endif

void main() {
    vec4 color = v_color4f * u_color4f;
#ifdef COMPILE_ENABLE_TEXTURE2D
    color *= texture2D(u_samplerTexture, v_textureCoords01);
#endif
#ifdef COMPILE_ENABLE_LIGHTMAP
    color.rgb *= texture2D(u_samplerLightmap, v_textureCoords02).rgb;
#endif
#ifdef COMPILE_ENABLE_MC_LIGHTING
    color.rgb *= v_lighting3f;
#endif
#ifdef COMPILE_ENABLE_ALPHA_TEST
    if (color.a < u_alphaTestRef1f) {
        discard;
    }
#endif
#ifdef COMPILE_ENABLE_BLEND_ADD
    color = color * u_colorBlendSrc4f + u_colorBlendAdd4f;
#endif
#ifdef COMPILE_ENABLE_FOG
    float visibility;
    if (u_fogParameters4f.x > 1.5) {
        float density = u_fogParameters4f.y * v_fogDistance1f;
        visibility = exp(-(density * density));
    } else if (u_fogParameters4f.x > 0.5) {
        visibility = exp(-u_fogParameters4f.y * v_fogDistance1f);
    } else {
        visibility = (u_fogParameters4f.w - v_fogDistance1f)
                / max(u_fogParameters4f.w - u_fogParameters4f.z, 0.00001);
    }
    color = mix(u_fogColor4f, color, clamp(visibility, 0.0, 1.0));
#endif
    gl_FragColor = color;
}

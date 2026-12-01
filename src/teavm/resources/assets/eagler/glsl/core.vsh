attribute vec3 a_position3f;
#ifdef COMPILE_TEXTURE_ATTRIB
attribute vec2 a_texture2f;
#endif
#ifdef COMPILE_COLOR_ATTRIB
attribute vec4 a_color4f;
#endif
#ifdef COMPILE_NORMAL_ATTRIB
attribute vec4 a_normal4f;
#endif
#ifdef COMPILE_LIGHTMAP_ATTRIB
attribute vec2 a_lightmap2f;
#endif

uniform mat4 u_modelviewMat4f;
uniform mat4 u_modelviewProjMat4f;
uniform mat4 u_textureMat4f01;
#ifdef COMPILE_ENABLE_LIGHTMAP
uniform mat4 u_textureMat4f02;
#endif
#ifdef COMPILE_ENABLE_TEXTURE2D
uniform vec2 u_textureCoords01;
#endif
#ifdef COMPILE_ENABLE_LIGHTMAP
uniform vec2 u_textureCoords02;
#endif
#ifdef COMPILE_ENABLE_TEX_GEN
uniform ivec4 u_texGenPlane4i;
uniform vec4 u_texGenS4f;
uniform vec4 u_texGenT4f;
uniform vec4 u_texGenR4f;
uniform vec4 u_texGenQ4f;
#endif
#ifdef COMPILE_ENABLE_MC_LIGHTING
uniform int u_lightsEnabled1i;
uniform vec4 u_lightsDirections4fv[2];
uniform vec3 u_lightsAmbient3f;
#ifndef COMPILE_NORMAL_ATTRIB
uniform vec3 u_uniformNormal3f;
#endif
#endif
#ifdef COMPILE_ENABLE_FOG
uniform vec4 u_fogParameters4f;
#endif
#ifdef COMPILE_ENABLE_ANISOTROPIC_FIX
uniform vec2 u_textureAnisotropicFix;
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
    vec4 position = vec4(a_position3f, 1.0);
    gl_Position = u_modelviewProjMat4f * position;

#ifdef COMPILE_COLOR_ATTRIB
    v_color4f = a_color4f;
#else
    v_color4f = vec4(1.0);
#endif

#ifdef COMPILE_ENABLE_TEXTURE2D
    vec4 texCoord;
#ifdef COMPILE_ENABLE_TEX_GEN
    vec4 modelPosition = position;
    if (u_texGenPlane4i.x != 0 || u_texGenPlane4i.y != 0
            || u_texGenPlane4i.z != 0 || u_texGenPlane4i.w != 0) {
        modelPosition = u_modelviewMat4f * position;
    }
    vec4 generatedCoord = vec4(
        dot(u_texGenS4f, modelPosition),
        dot(u_texGenT4f, modelPosition),
        dot(u_texGenR4f, modelPosition),
        dot(u_texGenQ4f, modelPosition)
    );
    texCoord = u_textureMat4f01 * generatedCoord;
#elif defined(COMPILE_TEXTURE_ATTRIB)
    texCoord = u_textureMat4f01 * vec4(a_texture2f, 0.0, 1.0);
#else
    texCoord = vec4(u_textureCoords01, 0.0, 1.0);
#endif
    v_textureCoords01 = texCoord.xy / max(abs(texCoord.w), 0.00001);
#ifdef COMPILE_ENABLE_ANISOTROPIC_FIX
    v_textureCoords01 = v_textureCoords01 * (vec2(1.0) - u_textureAnisotropicFix)
            + u_textureAnisotropicFix * 0.5;
#endif
#else
    v_textureCoords01 = vec2(0.0);
#endif

#ifdef COMPILE_ENABLE_LIGHTMAP
#ifdef COMPILE_LIGHTMAP_ATTRIB
    vec4 lightCoord = u_textureMat4f02 * vec4(a_lightmap2f, 0.0, 1.0);
    v_textureCoords02 = lightCoord.xy / max(abs(lightCoord.w), 0.00001);
#else
    v_textureCoords02 = u_textureCoords02;
#endif
#endif

#ifdef COMPILE_ENABLE_MC_LIGHTING
#ifdef COMPILE_NORMAL_ATTRIB
    vec3 normal = normalize(mat3(u_modelviewMat4f) * a_normal4f.xyz);
#else
    vec3 normal = normalize(u_uniformNormal3f);
#endif
    vec3 lighting = u_lightsAmbient3f;
    if (u_lightsEnabled1i > 0) {
        lighting += vec3(max(dot(normal, normalize(u_lightsDirections4fv[0].xyz)), 0.0));
    }
    if (u_lightsEnabled1i > 1) {
        lighting += vec3(max(dot(normal, normalize(u_lightsDirections4fv[1].xyz)), 0.0));
    }
    v_lighting3f = lighting;
#endif

#ifdef COMPILE_ENABLE_FOG
    v_fogDistance1f = length((u_modelviewMat4f * position).xyz);
#endif
}

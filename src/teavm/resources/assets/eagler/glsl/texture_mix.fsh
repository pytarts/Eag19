uniform sampler2D u_inputTexture;
uniform float u_textureLod1f;
uniform vec4 u_blendFactor4f;
uniform vec4 u_blendBias4f;
varying vec2 v_textureCoords2f;

vec4 sampleInputTexture(vec2 coords) {
#if defined(EAGLER_HAS_GLES_300)
    return textureLod(u_inputTexture, coords, u_textureLod1f);
#elif defined(EAGLER_HAS_GLES_200_SHADER_TEXTURE_LOD)
    return texture2DLodEXT(u_inputTexture, coords, u_textureLod1f);
#else
    return texture2D(u_inputTexture, coords);
#endif
}

void main() {
    gl_FragColor = sampleInputTexture(v_textureCoords2f) * u_blendFactor4f + u_blendBias4f;
}

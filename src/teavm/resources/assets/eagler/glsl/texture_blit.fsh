uniform sampler2D u_inputTexture;
uniform float u_textureLod1f;
uniform vec4 u_srcCoords4f;
uniform vec4 u_dstCoords4f;
varying vec2 v_textureCoords2f;

#ifdef COMPILE_PIXEL_ALIGNMENT
uniform vec4 u_pixelAlignmentSizes4f;
uniform vec2 u_pixelAlignmentOffset2f;
#endif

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
    vec2 coords = v_textureCoords2f;
#ifdef COMPILE_PIXEL_ALIGNMENT
    coords = (floor(coords * u_pixelAlignmentSizes4f.xy + u_pixelAlignmentOffset2f)
            + 0.5) * u_pixelAlignmentSizes4f.zw;
#endif
    vec4 sampled = sampleInputTexture(coords);
#ifdef COMPILE_BLIT_DEPTH
#if defined(EAGLER_HAS_GLES_300)
    gl_FragDepth = sampled.r;
#endif
#endif
    gl_FragColor = sampled;
}

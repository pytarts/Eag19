#define EAGLER_VSH_LAYOUT_BEGIN()
#define EAGLER_VSH_LAYOUT_END()

#if defined(EAGLER_HAS_GLES_300)
#if defined(EAGLER_IS_VERTEX_SHADER)
#define attribute in
#define varying out
#else
#define varying in
out vec4 eagler_FragColor;
#define gl_FragColor eagler_FragColor
#endif
#define texture2D texture
#define textureCube texture
#define EAGLER_IN(slot, type, name) layout(location=slot) in type name;
#else
#define EAGLER_IN(slot, type, name) attribute type name;
#endif

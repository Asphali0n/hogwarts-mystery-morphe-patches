// Draws the target of the Focus circle as a wide green band: exactly the radii that native/easy_lessons.c accepts.
// Placed inside dtObstacleAvoidanceDebugData::normalizeSamples, after native/easy_games.c.
#define H __attribute__((visibility("hidden")))
#define REACH 25.0f                                                        // same value as in easy_lessons.c
typedef struct { void **vt; } Node;
typedef struct { float x, y; } Vec2;
typedef struct { char pad0[0x18]; float min, max; char pad1[0x88 - 0x20]; float points; } Grade;
typedef struct { char pad[0x18]; Grade **begin, **end; } GradeSet;
#define V(o, slot, type) ((type)((o)->vt[(slot) / 8]))
#define AT(p, off, type) (*(type *)((char *)(p) + (off)))
extern H void createCircle(Node **out, const void *size, const float *color, float radius, float width);   // CircleNode::create
extern H Vec2 center(void);                                                // ScreenUtils::safeAreaCenterInPoints

H __attribute__((used)) void drawTarget(char *vc, const void *size) {
    GradeSet *set = AT(vc, 0x1a8, GradeSet *);
    Node *view = AT(vc, 0x30, Node *), *band = 0;
    const Grade *best = 0;
    if (!set || !view) return;
    for (Grade **g = set->begin; g != set->end; g++) if (!best || (*g)->points > best->points) best = *g;
    if (!best) return;
    static const float green[4] = { 0.25f, 0.9f, 0.35f, 1.0f };
    createCircle(&band, size, green, best->max > 0 ? (best->min + best->max) * 0.5f : best->min, 2 * REACH);
    if (!band) return;
    V(view, 0x1c8, void (*)(void *, void *))(view, band);                  // addChild, before the moving line, which stays on top
    Vec2 at = center();
    V(band, 0x90, void (*)(void *, const Vec2 *))(band, &at);              // setPosition
    V(band, 0x420, void (*)(void *, int))(band, 0x80);                     // setOpacity
    V(band, 0, void (*)(void *))(band);                                    // release; the view keeps it
}
// entry replaces the CircleNode::create call that makes the moving line: draws the target, then makes the line.
#ifdef __x86_64__
__asm__(".section .text.a,\"ax\"\n.globl entry\nentry: pushq %rdi\npushq %rsi\npushq %rdx\nsubq $16,%rsp\nmovss %xmm0,(%rsp)\nmovss %xmm1,4(%rsp)\n"
        "movq %rbx,%rdi\ncall drawTarget\nmovss (%rsp),%xmm0\nmovss 4(%rsp),%xmm1\naddq $16,%rsp\npopq %rdx\npopq %rsi\npopq %rdi\njmp createCircle\n.text\n");
#else
__asm__(".section .text.a,\"ax\"\n.globl entry\nentry: stp x29,x30,[sp,#-48]!\nstp x8,x0,[sp,#16]\nstr x1,[sp,#32]\nstp s0,s1,[sp,#40]\n"
        "mov x1,x0\nmov x0,x19\nbl drawTarget\nldp s0,s1,[sp,#40]\nldr x1,[sp,#32]\nldp x8,x0,[sp,#16]\nldp x29,x30,[sp],#48\nb gameCreate\n"
        ".globl createCircle\ncreateCircle: mov x8,x0\nmov x0,x1\nmov x1,x2\nb gameCreate\n.text\n");
#endif

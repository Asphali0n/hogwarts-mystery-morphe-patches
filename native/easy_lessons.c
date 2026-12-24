// Graded lesson minigames: a skip button that earns the best grade when tracing a spell, and a slower circle with a
// wider target. Placed inside duDebugDrawTileCacheLayerRegions, an unused debug routine, after native/spell_skip.c.
#define H __attribute__((visibility("hidden")))
#define ENTRY __attribute__((used, section(".text.a")))
typedef struct { char pad0[0x18]; float min, max; char byAnswer, pad1, correct, pad2[0x88 - 0x23]; float points; } Grade;
typedef struct { char pad[0x18]; Grade **begin, **end; } GradeSet;
extern H const Grade *getGradeForAmount(const GradeSet *set, float amount);
extern H const Grade *getFinalGrade(char *tracing);
extern H const void *gestureAt(const void *gestures, char *index, const char *a, const char *b, const char *c, int line);

#ifdef __x86_64__                                     // the tracing node is 0x30 bytes longer there
#define GRADES 0xbe8
#define SCORE(tracing) (*(float *)((tracing) + 0xc08))
#else
#define GRADES 0xbb8
#define SCORE(tracing) (*(float *)((tracing) + 0xbd8))
#endif
#define REACH 25.0f                                   // around the middle of the best zone; the circle spans 20 to 110

static const Grade *best(const GradeSet *set) {       // most points; the game lists the best grade first
    const Grade *b = 0;
    if (set) for (Grade **g = set->begin; g != set->end; g++) if (!b || (*g)->points > b->points) b = *g;
    return b;
}

// Replaces getGradeForAmount in FocusVC, for the green ring and for the tap.
ENTRY const Grade *circleGrade(const GradeSet *set, float radius) {
    const Grade *b = best(set);
    if (b) {
        float middle = b->max > 0 ? (b->min + b->max) * 0.5f : b->min;
        if (radius >= middle - REACH && radius <= middle + REACH) return b;
    }
    return getGradeForAmount(set, radius);
}

// Replaces the first call of the skip button's handler: marks a graded trace as skipped.
ENTRY const void *skipping(const void *gestures, char *index, const char *a, const char *b, const char *c, int line) {
    char *vc = index - 0x160, *tracing = *(char **)(vc + 0x158);
    if (tracing && *(int *)(vc + 0x1c4) == 1) SCORE(tracing) = -1.0f;
    return gestureAt(gestures, index, a, b, c, line);
}

// Replaces getFinalGrade in GestureCheckVC::onGesturePassed. A traced spell keeps the grade it earned.
ENTRY const Grade *finalGrade(char *tracing) {
    if (SCORE(tracing) < 0) {
        const Grade *b = best(*(GradeSet **)(tracing + GRADES));
        SCORE(tracing) = 0;                           // onProjectEnd may read the grade again
        if (b) return b;
    }
    return getFinalGrade(tracing);
}
#ifdef __x86_64__
__asm__(".section .text.z,\"ax\"\n.balign 4\n.globl SECONDS\nSECONDS: .float 8.0\n.globl STROKE\nSTROKE: .float 12.0\n.text\n");
#endif

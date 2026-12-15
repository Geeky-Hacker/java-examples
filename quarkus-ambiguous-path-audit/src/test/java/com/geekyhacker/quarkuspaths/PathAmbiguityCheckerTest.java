package com.geekyhacker.quarkuspaths;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PathAmbiguityCheckerTest {

    @Test
    void rejectsEncodedDotSegments() {
        assertTrue(PathAmbiguityChecker.check("/public/%2e%2e/admin").isPresent());
        assertTrue(PathAmbiguityChecker.check("/public/..;/admin").isPresent());
    }

    @Test
    void rejectsBackslashAndNul() {
        assertTrue(PathAmbiguityChecker.check("/admin%5Csecret").isPresent());
        assertTrue(PathAmbiguityChecker.check("/a%00b").isPresent());
    }

    @Test
    void rejectsEncodedSlashWithMatrixParameters() {
        assertEquals("%2F combined with matrix parameters",
                PathAmbiguityChecker.check("/a%2Fb;x=1").orElseThrow());
    }

    @Test
    void acceptsNormalPaths() {
        assertTrue(PathAmbiguityChecker.check("/admin/secret").isEmpty());
        assertTrue(PathAmbiguityChecker.check("/a;x=1/b").isEmpty());
        assertTrue(PathAmbiguityChecker.check("/a%2Fb").isEmpty());
        assertTrue(PathAmbiguityChecker.check("/caf%C3%A9").isEmpty());
    }
}

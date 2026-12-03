package com.geekyhacker.pqc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PostQuantumDemoTest {

    private final KeyAuditor auditor = new KeyAuditor();

    @BeforeEach
    void requirePostQuantumSupport() {
        assumeTrue(PostQuantumDemo.isAvailable(), "ML-KEM and ML-DSA need JDK 24 or newer");
    }

    @Test
    void mlKemProducesSameSharedSecretOnBothSides() throws Exception {
        KeyPair receiver = PostQuantumDemo.generateMlKemKeyPair();

        assertTrue(PostQuantumDemo.mlKemRoundTrip(receiver));
    }

    @Test
    void mlDsaSignatureVerifiesAndDetectsTampering() throws Exception {
        KeyPair keyPair = PostQuantumDemo.generateMlDsaKeyPair();
        byte[] message = "release 1.0".getBytes(StandardCharsets.UTF_8);

        byte[] signature = PostQuantumDemo.sign(keyPair, message);

        assertTrue(PostQuantumDemo.verify(keyPair, message, signature));
        assertFalse(PostQuantumDemo.verify(keyPair, "release 1.1".getBytes(StandardCharsets.UTF_8), signature));
    }

    @Test
    void auditorAcceptsPostQuantumKeys() throws Exception {
        Finding kem = auditor.audit("kem", PostQuantumDemo.generateMlKemKeyPair().getPublic());
        Finding dsa = auditor.audit("dsa", PostQuantumDemo.generateMlDsaKeyPair().getPublic());

        assertEquals(Risk.OK, kem.risk());
        assertEquals(Risk.OK, dsa.risk());
    }
}

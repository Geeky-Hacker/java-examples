package com.geekyhacker.pqc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.spec.ECGenParameterSpec;
import org.junit.jupiter.api.Test;

class KeyAuditorTest {

    private final KeyAuditor auditor = new KeyAuditor();

    @Test
    void rsa2048IsQuantumVulnerable() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);

        Finding finding = auditor.audit("rsa", generator.generateKeyPair().getPublic());

        assertEquals(Risk.QUANTUM_VULNERABLE, finding.risk());
        assertEquals(2048, finding.bits());
    }

    @Test
    void rsa1024IsWeak() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(1024);

        Finding finding = auditor.audit("old-rsa", generator.generateKeyPair().getPublic());

        assertEquals(Risk.WEAK, finding.risk());
    }

    @Test
    void ecP256IsQuantumVulnerable() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));

        Finding finding = auditor.audit("ec", generator.generateKeyPair().getPublic());

        assertEquals(Risk.QUANTUM_VULNERABLE, finding.risk());
        assertEquals(256, finding.bits());
    }

    @Test
    void emptyKeyStoreHasNoFindings() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        keyStore.load(null, null);

        assertTrue(auditor.auditKeyStore(keyStore).isEmpty());
    }
}

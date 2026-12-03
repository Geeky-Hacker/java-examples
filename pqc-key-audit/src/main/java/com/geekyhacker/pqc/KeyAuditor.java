package com.geekyhacker.pqc;

import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.cert.Certificate;
import java.security.interfaces.DSAKey;
import java.security.interfaces.ECKey;
import java.security.interfaces.RSAKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.crypto.interfaces.DHKey;

public class KeyAuditor {

    static final int MIN_RSA_BITS = 2048;
    private static final String PLAN = "Plan migration to ML-KEM (key exchange) or ML-DSA (signatures)";

    public Finding audit(String subject, Key key) {
        String algorithm = key.getAlgorithm();
        if (algorithm.startsWith("ML-KEM") || algorithm.startsWith("ML-DSA")) {
            return new Finding(subject, algorithm, 0, Risk.OK, "Post-quantum algorithm");
        }
        return switch (algorithm) {
            case "RSA" -> {
                int bits = ((RSAKey) key).getModulus().bitLength();
                yield bits < MIN_RSA_BITS
                        ? new Finding(subject, algorithm, bits, Risk.WEAK, "Replace now, key is too small")
                        : new Finding(subject, algorithm, bits, Risk.QUANTUM_VULNERABLE, PLAN);
            }
            case "EC" -> {
                int bits = ((ECKey) key).getParams().getOrder().bitLength();
                yield new Finding(subject, algorithm, bits, Risk.QUANTUM_VULNERABLE, PLAN);
            }
            case "DSA" -> {
                int bits = ((DSAKey) key).getParams().getP().bitLength();
                yield new Finding(subject, algorithm, bits, Risk.QUANTUM_VULNERABLE, PLAN);
            }
            case "DH", "DiffieHellman" -> {
                int bits = ((DHKey) key).getParams().getP().bitLength();
                yield new Finding(subject, algorithm, bits, Risk.QUANTUM_VULNERABLE, PLAN);
            }
            case "XDH", "EdDSA", "Ed25519", "Ed448", "X25519", "X448" ->
                    new Finding(subject, algorithm, 0, Risk.QUANTUM_VULNERABLE, PLAN);
            default -> new Finding(subject, algorithm, 0, Risk.UNKNOWN, "Check manually");
        };
    }

    public List<Finding> auditKeyStore(KeyStore keyStore) throws KeyStoreException {
        List<Finding> findings = new ArrayList<>();
        for (String alias : Collections.list(keyStore.aliases())) {
            Certificate certificate = keyStore.getCertificate(alias);
            if (certificate != null) {
                findings.add(audit(alias, certificate.getPublicKey()));
            }
        }
        return findings;
    }
}

package com.geekyhacker.pqc;

import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.Signature;
import java.util.Arrays;
import javax.crypto.KEM;
import javax.crypto.SecretKey;

/**
 * ML-KEM and ML-DSA are available in the JDK since version 24 (JEP 496 and JEP 497).
 * Algorithm names are plain strings, so this compiles on JDK 21 and fails at runtime there.
 */
public class PostQuantumDemo {

    public static boolean isAvailable() {
        try {
            KeyPairGenerator.getInstance("ML-KEM-768");
            KeyPairGenerator.getInstance("ML-DSA-65");
            return true;
        } catch (NoSuchAlgorithmException e) {
            return false;
        }
    }

    public static KeyPair generateMlKemKeyPair() throws GeneralSecurityException {
        return KeyPairGenerator.getInstance("ML-KEM-768").generateKeyPair();
    }

    public static boolean mlKemRoundTrip(KeyPair receiver) throws GeneralSecurityException {
        KEM kem = KEM.getInstance("ML-KEM");

        KEM.Encapsulated encapsulated = kem.newEncapsulator(receiver.getPublic()).encapsulate();

        SecretKey recovered = kem.newDecapsulator(receiver.getPrivate())
                .decapsulate(encapsulated.encapsulation());

        return Arrays.equals(encapsulated.key().getEncoded(), recovered.getEncoded());
    }

    public static KeyPair generateMlDsaKeyPair() throws GeneralSecurityException {
        return KeyPairGenerator.getInstance("ML-DSA-65").generateKeyPair();
    }

    public static byte[] sign(KeyPair keyPair, byte[] message) throws GeneralSecurityException {
        Signature signer = Signature.getInstance("ML-DSA");
        signer.initSign(keyPair.getPrivate());
        signer.update(message);
        return signer.sign();
    }

    public static boolean verify(KeyPair keyPair, byte[] message, byte[] signature) throws GeneralSecurityException {
        Signature verifier = Signature.getInstance("ML-DSA");
        verifier.initVerify(keyPair.getPublic());
        verifier.update(message);
        return verifier.verify(signature);
    }
}

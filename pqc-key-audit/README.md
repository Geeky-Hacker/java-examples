# pqc-key-audit

Audits Java keys and key stores for RSA/EC (quantum vulnerable) versus ML-KEM/ML-DSA, and shows ML-KEM and ML-DSA usage with the JDK API.
The ML-KEM and ML-DSA tests are skipped automatically on JDKs older than 24. Run it with `mvn verify`.

# Related articles

- [Audit your RSA and ECC keys and try ML-KEM in Java](https://www.geekyhacker.com/audit-rsa-ecc-keys-try-ml-kem-in-java/)

# spring-ldap-external-tls-auth

Shows a safe Spring LDAP setup for CVE-2026-59484: user authentication goes through its own ContextSource, never the one using ExternalTlsDirContextAuthenticationStrategy. Also includes an RFC 2849 LDIF value encoder.

Run the tests (in-memory UnboundID LDAP server, no Docker) with `mvn verify`.

# Related articles

- [Spring LDAP CVE-2026-59484: any password accepted with ExternalTls](https://www.geekyhacker.com/spring-ldap-cve-2026-59484-externaltls-password-bypass/)

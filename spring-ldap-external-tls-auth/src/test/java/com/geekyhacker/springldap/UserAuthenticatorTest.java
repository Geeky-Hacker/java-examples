package com.geekyhacker.springldap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.unboundid.ldap.listener.InMemoryDirectoryServer;
import com.unboundid.ldap.listener.InMemoryDirectoryServerConfig;
import com.unboundid.ldap.listener.InMemoryListenerConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.ldap.core.support.ExternalTlsDirContextAuthenticationStrategy;
import org.springframework.ldap.core.support.SimpleDirContextAuthenticationStrategy;

class UserAuthenticatorTest {

    private static final String BASE = "dc=example,dc=com";

    private static InMemoryDirectoryServer server;
    private static UserAuthenticator authenticator;

    @BeforeAll
    static void startServer() throws Exception {
        InMemoryDirectoryServerConfig config = new InMemoryDirectoryServerConfig(BASE);
        config.setSchema(null);
        config.setListenerConfigs(InMemoryListenerConfig.createLDAPConfig("default", 0));
        server = new InMemoryDirectoryServer(config);
        server.add("dn: " + BASE, "objectClass: top", "objectClass: domain", "dc: example");
        server.add("dn: ou=people," + BASE, "objectClass: top", "objectClass: organizationalUnit", "ou: people");
        server.add("dn: uid=alice,ou=people," + BASE,
                "objectClass: top", "objectClass: person", "objectClass: inetOrgPerson",
                "uid: alice", "cn: Alice", "sn: Test", "userPassword: s3cret");
        server.startListening();

        String url = "ldap://localhost:" + server.getListenPort();
        authenticator = new UserAuthenticator(LdapContextSources.userAuthenticationSource(
                url, BASE, new SimpleDirContextAuthenticationStrategy()));
    }

    @AfterAll
    static void stopServer() {
        server.shutDown(true);
    }

    @Test
    void correctPasswordIsAccepted() {
        assertTrue(authenticator.authenticate("alice", "s3cret"));
    }

    @Test
    void wrongPasswordIsRejected() {
        assertFalse(authenticator.authenticate("alice", "anything-else"));
    }

    @Test
    void unknownUserIsRejected() {
        assertFalse(authenticator.authenticate("nobody", "s3cret"));
    }

    @Test
    void externalTlsIsRefusedForUserAuthentication() {
        assertThrows(IllegalArgumentException.class, () -> LdapContextSources.userAuthenticationSource(
                "ldap://localhost:389", BASE, new ExternalTlsDirContextAuthenticationStrategy()));
    }
}

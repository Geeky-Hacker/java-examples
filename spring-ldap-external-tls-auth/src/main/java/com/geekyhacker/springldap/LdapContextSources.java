package com.geekyhacker.springldap;

import org.springframework.ldap.core.support.DirContextAuthenticationStrategy;
import org.springframework.ldap.core.support.ExternalTlsDirContextAuthenticationStrategy;
import org.springframework.ldap.core.support.LdapContextSource;

public final class LdapContextSources {

    private LdapContextSources() {
    }

    /**
     * ContextSource for the application's own LDAP operations. It may use any strategy,
     * including ExternalTlsDirContextAuthenticationStrategy.
     */
    public static LdapContextSource applicationSource(
            String url, String base, DirContextAuthenticationStrategy strategy) {
        return build(url, base, strategy);
    }

    /**
     * ContextSource used only to verify user passwords. The external TLS strategy is refused,
     * because it authenticates with the client certificate and ignores the user's password.
     */
    public static LdapContextSource userAuthenticationSource(
            String url, String base, DirContextAuthenticationStrategy strategy) {
        if (strategy instanceof ExternalTlsDirContextAuthenticationStrategy) {
            throw new IllegalArgumentException(
                    "ExternalTls does not verify user passwords, use a Simple or Default TLS strategy");
        }
        return build(url, base, strategy);
    }

    private static LdapContextSource build(
            String url, String base, DirContextAuthenticationStrategy strategy) {
        LdapContextSource source = new LdapContextSource();
        source.setUrl(url);
        source.setBase(base);
        source.setAuthenticationStrategy(strategy);
        source.afterPropertiesSet();
        return source;
    }
}

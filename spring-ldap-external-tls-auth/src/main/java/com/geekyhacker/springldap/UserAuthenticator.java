package com.geekyhacker.springldap;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.ldap.NamingException;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.ldap.query.LdapQueryBuilder;

public class UserAuthenticator {

    private final LdapTemplate ldapTemplate;

    public UserAuthenticator(LdapContextSource userAuthenticationSource) {
        this.ldapTemplate = new LdapTemplate(userAuthenticationSource);
    }

    /**
     * LdapTemplate#authenticate(LdapQuery, String) returns nothing and throws on failure:
     * a NamingException for wrong credentials, EmptyResultDataAccessException when the
     * entry is missing. We translate both into false.
     */
    public boolean authenticate(String uid, String password) {
        try {
            ldapTemplate.authenticate(
                    LdapQueryBuilder.query().base("ou=people").where("uid").is(uid), password);
            return true;
        } catch (NamingException | EmptyResultDataAccessException e) {
            return false;
        }
    }
}

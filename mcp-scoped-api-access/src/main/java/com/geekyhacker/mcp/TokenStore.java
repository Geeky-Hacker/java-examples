package com.geekyhacker.mcp;

import java.util.Map;
import java.util.Optional;

/**
 * Stand-in for real token verification. In production, verify a signed JWT
 * (issuer, audience, expiry) from your identity provider instead.
 */
public class TokenStore {

    private static final String PREFIX = "Bearer ";

    private final Map<String, Caller> tokens;

    public TokenStore(Map<String, Caller> tokens) {
        this.tokens = Map.copyOf(tokens);
    }

    public Optional<Caller> authenticate(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith(PREFIX)) {
            return Optional.empty();
        }
        return Optional.ofNullable(tokens.get(authorizationHeader.substring(PREFIX.length()).trim()));
    }
}

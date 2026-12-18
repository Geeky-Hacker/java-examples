package com.geekyhacker.springldap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LdifValuesTest {

    @Test
    void plainValueIsWrittenAsIs() {
        assertFalse(LdifValues.needsBase64("Alice"));
        assertEquals("cn: Alice", LdifValues.line("cn", "Alice"));
    }

    @Test
    void lineBreakIsBase64Encoded() {
        String evil = "x\ndn: uid=evil,dc=example,dc=com";
        assertTrue(LdifValues.needsBase64(evil));
        String line = LdifValues.line("description", evil);
        assertTrue(line.startsWith("description:: "));
        assertFalse(line.contains("\n"));
    }

    @Test
    void leadingSpecialCharactersAreBase64Encoded() {
        assertTrue(LdifValues.needsBase64(" space"));
        assertTrue(LdifValues.needsBase64(":colon"));
        assertTrue(LdifValues.needsBase64("<less"));
    }
}

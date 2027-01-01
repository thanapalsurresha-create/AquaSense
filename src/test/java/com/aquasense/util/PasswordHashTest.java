package com.aquasense.util;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PasswordHashTest {
    @Test void hashAndVerify(){
        String a=PasswordHash.hash("demoPass");
        String b=PasswordHash.hash("demoPass");
        assertNotEquals(a,b);
        assertTrue(PasswordHash.matches("demoPass",a));
        assertFalse(PasswordHash.matches("DemoPass",a));
        assertFalse(a.contains("demoPass"));
    }
    @Test void legacyPasswordRemainsCaseSensitive(){
        assertTrue(PasswordHash.matches("user123","user123"));
        assertFalse(PasswordHash.matches("User123","user123"));
    }
}

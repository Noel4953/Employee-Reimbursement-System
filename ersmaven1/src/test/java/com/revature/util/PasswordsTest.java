package com.revature.util;

import com.revature.models.User;
import org.junit.Test;
import static org.junit.Assert.*;

public class PasswordsTest {
    @Test public void saltedHashesRejectWrongAndLegacyValues() {
        String input = "synthetic input";
        String hash = Passwords.hash(input);
        assertNotEquals(hash, Passwords.hash(input));
        assertTrue(Passwords.matches(input, hash));
        assertFalse(Passwords.matches("wrong", hash));
        assertFalse(Passwords.matches(input, input));
        assertFalse(Passwords.matches(null, hash));
        assertFalse(Passwords.matches(input, null));
        assertFalse(Passwords.matches(input, "$argon2id$bad"));
        User user = new User();
        user.setPassword(hash);
        assertFalse(user.toString().contains(hash));
    }

    @Test(expected = IllegalStateException.class)
    public void missingConfigurationFailsClosed() {
        ConnectionFactory.required("ERS_TEST_MISSING_SETTING");
    }
}

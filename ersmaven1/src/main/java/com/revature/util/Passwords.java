package com.revature.util;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;

public final class Passwords {
    private Passwords() {}

    public static boolean valid(String password) {
        return password != null && !password.isEmpty() && password.length() <= 1024;
    }

    public static String hash(String password) {
        if (!valid(password)) throw new IllegalArgumentException("Invalid password length");
        Argon2 argon = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);
        char[] input = password.toCharArray();
        try {
            return argon.hash(2, 19456, 1, input);
        } finally {
            argon.wipeArray(input);
        }
    }

    public static boolean matches(String password, String hash) {
        if (!valid(password) || hash == null || !hash.startsWith("$argon2id$")) return false;
        Argon2 argon = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);
        char[] input = password.toCharArray();
        try {
            return argon.verify(hash, input);
        } finally {
            argon.wipeArray(input);
        }
    }
}

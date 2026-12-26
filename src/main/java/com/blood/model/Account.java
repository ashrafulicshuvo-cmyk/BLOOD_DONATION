package com.blood.model;

import java.io.Serializable;

/** Login account. Holds a salted password hash, never the password. */
public class Account implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String username;
    private final byte[] salt, hash;
    private final int iterations;

    public Account(String username, byte[] salt, byte[] hash, int iterations) {
        this.username = username;
        this.salt = salt.clone();
        this.hash = hash.clone();
        this.iterations = iterations;
    }

    public String getUsername() { return username; }
    public byte[] getSalt() { return salt.clone(); }
    public byte[] getHash() { return hash.clone(); }
    public int getIterations() { return iterations; }
}

package com.blood.service;

import com.blood.model.Account;
import com.blood.repository.FileRepository;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Registration, login and the active session. Accounts live in accounts.dat. */
public class AuthService {
    private static final int ITERATIONS = 210_000;
    private final FileRepository<Account> file;
    private final List<Account> accounts;
    private String currentUser;

    public AuthService(String dir) {
        file = new FileRepository<>(dir + "/accounts.dat");
        accounts = file.load();
    }

    public boolean hasAccounts() { return !accounts.isEmpty(); }

    public String getCurrentUser() { return currentUser; }

    public void register(String username, char[] password, char[] confirm) {
        check(username.matches("[A-Za-z0-9._]{3,20}"), "Username: 3 to 20 letters, numbers, dots or underscores.");
        check(find(username) == null, "That username is already taken.");
        check(password.length >= 8 && password.length <= 128 && has(password, true) && has(password, false),
                "Password: 8 to 128 characters with a letter and a number.");
        check(Arrays.equals(password, confirm), "Passwords do not match.");
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        Account account = new Account(username, salt, hash(password, salt, ITERATIONS), ITERATIONS);
        List<Account> updated = new ArrayList<>(accounts);
        updated.add(account);
        file.save(updated);
        accounts.add(account);
    }

    public void login(String username, char[] password) {
        check(!username.isEmpty() && password.length > 0, "Enter your username and password.");
        Account a = find(username);
        check(a != null && MessageDigest.isEqual(a.getHash(), hash(password, a.getSalt(), a.getIterations())),
                "Username or password is incorrect.");
        currentUser = a.getUsername();
    }

    public void logout() { currentUser = null; }

    private Account find(String username) {
        return accounts.stream().filter(a -> a.getUsername().equalsIgnoreCase(username)).findFirst().orElse(null);
    }

    private static boolean has(char[] value, boolean letter) {
        for (char c : value) if (letter ? Character.isLetter(c) : Character.isDigit(c)) return true;
        return false;
    }

    private static byte[] hash(char[] password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is unavailable", e);
        } finally {
            spec.clearPassword();
        }
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }
}

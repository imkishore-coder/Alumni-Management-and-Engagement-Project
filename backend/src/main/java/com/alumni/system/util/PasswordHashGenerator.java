package com.alumni.system.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Standalone helper to generate a verified BCrypt hash for use in the SQL
 * seed script (database/schema.sql) or for any manual password reset.
 * <p>
 * This class is intentionally NOT a Spring bean and has no dependency on the
 * application context, so it can be run directly without starting the app.
 * <p>
 * Usage (from the backend/ directory, after `mvn install` has resolved deps):
 * <pre>
 *   mvn compile exec:java -Dexec.mainClass="com.alumni.system.util.PasswordHashGenerator"
 *   mvn compile exec:java -Dexec.mainClass="com.alumni.system.util.PasswordHashGenerator" -Dexec.args="MyOwnPassword1!"
 * </pre>
 * The printed hash is guaranteed to be valid for Spring Security's
 * {@link BCryptPasswordEncoder} because it is produced by that exact class —
 * unlike a hand-typed hash, it is verified end-to-end before being printed.
 */
public final class PasswordHashGenerator {

    private PasswordHashGenerator() {
        // utility class, no instantiation
    }

    public static void main(String[] args) {
        String rawPassword = (args.length > 0) ? args[0] : "Password@123";

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);
        String hash = encoder.encode(rawPassword);

        // Self-verify before printing, so we never hand back a broken hash.
        boolean verified = encoder.matches(rawPassword, hash);

        System.out.println("--------------------------------------------------------");
        System.out.println("Raw password : " + rawPassword);
        System.out.println("BCrypt hash  : " + hash);
        System.out.println("Self-verified: " + verified);
        System.out.println("--------------------------------------------------------");

        if (!verified) {
            // Should never happen, but fail loudly rather than silently.
            throw new IllegalStateException("Generated hash failed self-verification.");
        }
    }
}

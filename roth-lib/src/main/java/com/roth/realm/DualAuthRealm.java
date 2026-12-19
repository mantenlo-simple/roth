package com.roth.realm;

import java.security.Principal;
import java.security.cert.X509Certificate;
import java.util.List;
import java.util.Optional;
import org.apache.catalina.connector.Request;
import org.apache.catalina.realm.GenericPrincipal;
import org.apache.catalina.realm.RealmBase;
import org.apache.juli.logging.Log;
import org.apache.juli.logging.LogFactory;

/**
 * Custom Tomcat 11 Realm leveraging Java 25.
 * Authenticates via X.509 Client Certs, or falls back to Username + Password + TOTP MFA.
 */
public class DualAuthRealm extends RealmBase {
    
    private static final Log log = LogFactory.getLog(DualAuthRealm.class);
    private static final String MFA_PROVIDER_ENV = "MFA_PROVIDER";
    
    private enum MfaProvider { GOOGLE, MICROSOFT }
    private final MfaProvider activeProvider;

    public DualAuthRealm() {
        // Read choice populated from JAVA_OPTS (passed as a system property or fallback env var)
        String providerOpt = System.getProperty("mfa.provider", System.getenv(MFA_PROVIDER_ENV));
        
        this.activeProvider = switch (providerOpt != null ? providerOpt.toUpperCase().trim() : "") {
            case "MICROSOFT" -> MfaProvider.MICROSOFT;
            default          -> MfaProvider.GOOGLE; // Default fallback
        };
        log.info("DualAuthRealm initialized. Active MFA Provider: " + activeProvider);
    }

    /**
     * Tomcat 11 X.509 Authentication hook.
     */
    @Override
    public Principal authenticate(X509Certificate[] certs) {
        if (certs == null || certs.length == 0) {
            return null;
        }
        
        // Java 21+ Sequenced Collections usage (.getFirst())
        X509Certificate clientCert = List.of(certs).getFirst();
        String dn = clientCert.getSubjectX500Principal().getName();
        log.debug("Attempting X.509 authentication for DN: " + dn);
        
        // Map DN or Common Name to a Principal in your user database
        String username = extractUsernameFromDn(dn);
        return Optional.ofNullable(getPrincipal(username))
                       .orElse(null);
    }

    /**
     * Fallback Form-based Authentication hook accepting Username, Password, and an MFA Code.
     * Custom contexts/valves should extract the TOTP token and pass it here.
     */
    public Principal authenticate(String username, String credentials, String mfaCode) {
        // 1. Verify standard Username & Password against the underlying directory
        Principal principal = super.authenticate(username, credentials);
        if (principal == null) {
            log.warn("Password authentication failed for user: " + username);
            return null;
        }

        // 2. Enforce MFA validation
        if (mfaCode == null || !verifyTotpToken(username, mfaCode)) {
            log.warn("MFA verification failed for user: " + username + " via " + activeProvider);
            return null;
        }

        return principal;
    }

    private boolean verifyTotpToken(String username, String code) {
        // Fetch the user's registered shared secret key from your secure DB/Vault
        String secretKey = fetchUserMfaSecret(username);
        if (secretKey == null) {
            return false;
        }

        // Parse code safely using Java 25 wrapper mechanics
        return tryParseInt(code)
                .map(numericCode -> TotpVerifier.verify(secretKey, numericCode, activeProvider))
                .orElse(false);
    }

    private Optional<Integer> tryParseInt(String value) {
        try {
            return Optional.of(Integer.parseInt(value.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private String extractUsernameFromDn(String dn) {
        // Simplistic CN extraction regex/parsing logic
        if (dn.contains("CN=")) {
            var parts = dn.split("CN=");
            if (parts.length > 1) {
                return parts[1].split(",")[0].trim();
            }
        }
        return dn;
    }

    private String fetchUserMfaSecret(String username) {
        // Implement database lookup for the user's TOTP Secret Seed
        return "SECRET_BASE32_KEY_FROM_DATABASE"; 
    }

    @Override
    protected String getPassword(String username) {
        // Mock method required by RealmBase if relying on default super.authenticate() logic
        return "stored_hashed_password"; 
    }

    @Override
    protected Principal getPrincipal(String username) {
        return new GenericPrincipal(username, List.of("user-role"));
    }
}

package com.roth.realm;

import com.roth.realm.DualAuthRealm;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.Principal;
import java.security.cert.X509Certificate;
import org.apache.catalina.connector.Request;
import org.apache.catalina.authenticator.FormAuthenticator;
import org.apache.juli.logging.Log;
import org.apache.juli.logging.LogFactory;

/**
 * Custom Tomcat 11 Authenticator Valve leveraging Java 25 features.
 * Tries X.509 cert validation first; falls back to checking Username, Password, and MFA code.
 */
public class DualAuthAuthenticator extends FormAuthenticator {

    private static final Log log = LogFactory.getLog(DualAuthAuthenticator.class);
    private static final String MFA_CODE_PARAM = "j_mfa_code";

    @Override
    public boolean authenticate(Request request, HttpServletResponse response) throws IOException {
        // 1. Check if the user is already authenticated in this session
        Principal principal = request.getUserPrincipal();
        if (principal != null) {
            log.debug("User already authenticated: " + principal.getName());
            return true;
        }

        // 2. Strategy A: Check for X.509 Client Certificates first
        X509Certificate[] certs = (X509Certificate[]) request.getAttribute("jakarta.servlet.request.X509Certificate");
        // Java 25 pattern matching / smart evaluation
        if (certs != null && certs.length > 0) {
            log.debug("X.509 Client Certificate found. Attempting cert login.");
            
            // Safe casting check for our custom Realm using Java Pattern Matching
            if (request.getContext().getRealm() instanceof DualAuthRealm dualRealm) {
                Principal certPrincipal = dualRealm.authenticate(certs);
                if (certPrincipal != null) {
                    register(request, response, certPrincipal, "CLIENT_CERT", null, null);
                    return true;
                }
            }
            // If cert authentication fails, don't automatically crash—fall through to form auth if allowed
        }

        // 3. Strategy B: Fallback to Form Authentication with MFA
        String contextPath = request.getContextPath();
        String requestURI = request.getRequestURI();
        boolean isLoginAction = requestURI.endsWith("/j_security_check");

        if (isLoginAction) {
            String username = request.getParameter("j_username");
            String password = request.getParameter("j_password");
            String mfaCode = request.getParameter(MFA_CODE_PARAM);

            log.debug("Processing multi-factor form authentication for user: " + username);

            if (request.getContext().getRealm() instanceof DualAuthRealm dualRealm) {
                // Call our explicit 3-argument auth method from the Realm
                Principal formPrincipal = dualRealm.authenticate(username, password, mfaCode);
                /*
                if (formPrincipal != null) {
                    // Successful structural authentication match! Save session parameters & forward
                    register(request, response, formPrincipal, "FORM_MFA", username, password);
                    return changeSessionGenerateRedirect(request, response);
                }
                */
            }
            
            // Auth failed on landing logic: forward user to designated error page
            forwardToErrorPage(request, response, request.getContext().getLoginConfig());
            return false;
        }

        // 4. Default: User is unauthenticated and not submitting the login form. Show them the login page.
        //showLoginPage(request, response, request.getContext().getLoginConfig());
        return false;
    }
}

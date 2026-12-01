package org.acme.rest;

import io.quarkus.qute.TemplateExtension;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.inject.spi.CDI;

@TemplateExtension(namespace = "security")
public class QuteExtension {

    static String getUsername(SecurityIdentity identity) {
        if (identity.isAnonymous()) {
            return "anonymous";
        }
        return identity.getPrincipal().getName();
    }

    static boolean hasRole(SecurityIdentity identity, String role) {
        return identity.hasRole(role);
    }

    static boolean isLoggedIn(SecurityIdentity identity) {
        return identity != null && !identity.isAnonymous();
    }

    static SecurityIdentity currentUser() {
        return CDI.current().select(SecurityIdentity.class).get();
    }
}

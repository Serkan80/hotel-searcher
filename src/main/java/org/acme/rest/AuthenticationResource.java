package org.acme.rest;

import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.vertx.http.runtime.security.FormAuthenticationMechanism;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;

@Path("/api/auth")
public class AuthenticationResource {

    @Inject
    SecurityIdentity identity;

    @POST
    @Path("/logout")
    @Authenticated
    public void logout() {
        FormAuthenticationMechanism.logout(this.identity);
    }
}

package org.acme.rest;

import io.quarkiverse.qute.web.DataInitializer;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class FrontendIdentity implements DataInitializer {

    @Inject
    SecurityIdentity identity;

    @Override
    public void initialize(InitContext context) {
        context.templateInstance().data("admin", this.identity.hasRole("admin"));
        context.templateInstance().data("authenticated", !this.identity.isAnonymous());
        context.templateInstance().data("user", this.identity.isAnonymous() ? null : this.identity.getPrincipal().getName());
        context.templateInstance().data("error", context.request().getParam("error") != null);
        context.request().response().putHeader("Cache-Control", "no-store");
    }
}

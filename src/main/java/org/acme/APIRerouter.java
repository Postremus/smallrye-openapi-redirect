package org.acme;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;
import io.vertx.ext.web.Router;

@ApplicationScoped
public class APIRerouter {

    @Inject
    Router router;

    void init(@Observes StartupEvent ev) {
        router.route().order(-1000).handler(rc -> {

            String originalPath = rc.request().path();
            String newPath = originalPath;

            if (newPath.equals("/api/doc")) {
                rc.response().putHeader("Location", "./").setStatusCode(301);
                rc.end();
                return;
            }

            if (newPath.startsWith("/api/doc")) {
                newPath = newPath.replaceFirst("/api/doc", "/q/swagger-ui/");
            }

            // Normalize multiple slashes
            newPath = newPath.replaceAll("//+", "/");

            // Reroute if path changed, otherwise continue
            if (!newPath.equals(originalPath)) {
                // Preserve query parameters
                String query = rc.request().query();
                if (query != null && !query.isBlank()) {
                    newPath += "?" + query;
                }

                Log.debugf("Rerouting %s %s -> %s %s", rc.request().method(), originalPath, rc.request().method(), newPath);
                rc.reroute(newPath);
            } else {
                rc.next();
            }

        });
    }
}

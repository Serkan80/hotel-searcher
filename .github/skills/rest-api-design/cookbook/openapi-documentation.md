# MicroProfile OpenAPI Documentation

## Intent

Document REST APIs using MicroProfile OpenAPI annotations. Generate OpenAPI/Swagger specifications automatically.

---

## Basic Annotations

Don't clutter the OpenAPI annotation within the REST controller, but extract into a separate interface to make it more readable:

```java

import jakarta.ws.rs.Path;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.RestPath;

@ApplicationScoped
public class UserResource implements UserOpenApi {

    @Override
    public User getById(Long id) {
        return userRepository.findById(id);
    }
}

@Tag("Users")
@Path("/users")
public interface UserOpenApi {

    @GET
    @Path("/{id}")
    @Operation(summary = "Get user by ID", description = "Returns a single user")
    @APIResponse(responseCode = "200", description = "User found")
    @APIResponse(responseCode = "404", description = "User not found")
    public User getById(@RestPath Long id);

}
```

The OpenAPI info can be put inside `application.properties`.

---

## @Operation

Document endpoint purpose:

```java
@POST
@Operation(
    summary = "Create a new user",
    description = "Creates a user account and returns the created user with generated ID"
)
public Response create(User user) { }
```

---

## @APIResponse

Document possible responses:

```java
@POST
@APIResponse(responseCode = "201", description = "User created", headers = @Header(name = "Location", description = "URL of created user"))
@APIResponse(responseCode = "400", description = "Invalid input", content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class)))
@APIResponse(responseCode = "409", description = "User already exists")
public Response create(User user) { }
```

---

## @Schema

Document data models:

```java
@Schema(description = "User account information")
public record User(
        
    @Schema(description = "Unique identifier", example = "123", readOnly = true)
    Long id,

    @Schema(description = "User's full name", example = "John Doe", required = true)
    String name,

    @Schema(description = "Email address", example = "john@example.com", required = true)
    String email,

    @Schema(description = "Account status", defaultValue = "ACTIVE")
    UserStatus status
) {}

@Schema(description = "User account status")
public enum UserStatus {
    @Schema(description = "Active user")
    ACTIVE,
    @Schema(description = "Suspended user")
    SUSPENDED,
    @Schema(description = "Deleted user")
    DELETED
}
```

---

## @Tag

Group related endpoints:

```java
@Tag(name = "Users", description = "User management")
@Tag(name = "Admin", description = "Administrative operations")
@Path("/admin/users")
public class AdminUserResource { }
```

---

## @SecurityScheme and @SecurityRequirement

Document authentication either in `application.properties` (preferred) or via code: 

```java
@SecurityScheme(
    securitySchemeName = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
@ApplicationPath("/api")
public class RestApplication extends Application { }

@Path("/users")
@SecurityRequirement(name = "bearerAuth")
public class UserResource { }
```

---

## Accessing OpenAPI Spec

Quarkus exposes the spec at:

- **JSON**: `/q/openapi`
- **YAML**: `/q/openapi?format=yaml`
- **Swagger UI**: `/q/swagger-ui`

---

## Related Recipes

- [Status Codes](./status-codes.md): Which codes to document
- [Filtering & Pagination](./filtering-pagination.md): Query param patterns

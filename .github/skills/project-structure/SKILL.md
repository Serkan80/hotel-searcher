---
name: project-structure
description: >
  Use this skill to enforce existing project structure conventions and patterns on the Quarkus service.
---

## Goal

Structure the project as follows:

- nl.facesearch = the main package, containing the Quarkus service code and tests.
  - rest = the REST API layer, containing the REST endpoints and related code.
  - rest.openapi = the OpenAPI layer, containing the OpenAPI definitions and related code.
  - rest.dto = the DTO layer, containing the data transfer objects and related code, these DTO's are returned by the REST endpoints and are used to transfer data between the layers.
  - service = the service layer, containing the business logic and related code.
  - service.<topic> = to group different service together we use a new package name (a topic. For example: service.image, service.photo.
  - model = the model layer, containing the JPA entities and related code.
  - model.dto = contains the dto's used as projections in Panache queries.
  - exception = the exception layer, containing the custom exceptions and related code.
  - client = the REST client layer, containing the REST clients and related code.
  - config = the configuration layer, containing the configuration classes and related code.

See also section `## Package Organization` in skill: [ddd-da-massa](ddd-da-massa/cookbook/cohesive-services.md).

## Rules

- for defining custom exceptions, extend the WebApplicationException class or try to reuse WebApplicationException subclasses, such as NotFoundException, BadRequestException, etc.
- if you need to define an ExceptionMapper, define it in the exception package by making use of @ServerExceptionMapper.
  - use one global ExceptionMapper with many @ServerExceptionMapper inside it and use a global response structure for all exceptions.
- extend the PanacheEntity(Base) for doing CRUD, use repositories for exceptional cases and complex queries.
- put the @Transactional annotation on the service layer methods, not on the repository methods.
- use the class `nl.facesearch.model.repository.DynamicQuery` for building dynamic queries, instead of using the PanacheQuery API directly. 




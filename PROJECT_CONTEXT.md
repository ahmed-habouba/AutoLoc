# AutoLoc API - Project and Architecture Handoff

## 1. Purpose

AutoLoc API is a small REST API for managing a vehicle rental business. It covers agencies, employees, clients, vehicles, equipments, reservations, contracts, payments, and vehicle maintenance.

The project is a Java 17 / Spring Boot backend using Spring MVC, Spring Data JPA, Hibernate, MySQL, Lombok, Bean Validation dependencies, and SpringDoc OpenAPI.

This document is intended to give a future coding agent enough context to continue the project without having to rediscover its structure.

## 2. Current State

- Git branch: `master`
- Repository: `ahmed-habouba/AutoLoc`
- Maven artifact: `tn.esprit.autoloc:autoloc-api:0.0.1-SNAPSHOT`
- Spring Boot: `4.1.1`
- Java: `17`
- Worktree: clean at the time this document was created
- Latest local commits:
  - `ab2444d Atelier 5   Spring MVC & SpringDoc`
  - `ea4c397 atelier4:chouche service, inversion of control`
  - `f6aafce atelier3:couche repository +sonarqube analyse`
  - `39e4625 Atelier 2 : ajout des associations`
  - `8455907 Atelier 1 : init Spring Boot + entités restantes sans associations`
- The project currently has entity, repository, service, and REST controller layers implemented.
- The payment module is read-only in the service/controller layers; payments are intended to be created through contracts.
- There is only a basic Spring context-load test. There are no focused unit or integration tests for the CRUD modules.
- `target/` contains generated Maven build output and compiled classes. It is not source code.
- `base de donne.png` and `img.png` appear to be project/database-related image references; their exact purpose should be inferred from the existing project context before changing code.

## 3. Build Status

The original `application.properties` was saved in a legacy encoding, which caused Maven resource filtering to fail with `MalformedInputException: Input length = 1` before application startup or database access. It has been normalized to UTF-8, and Maven's source encoding is explicitly set to UTF-8 in `pom.xml`.

The database configuration itself points to:

The database configuration itself points to:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/autoloc_db_v2?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
```

MySQL must be running and accessible for application startup and JPA integration.

## 4. Technology Stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.1.1 |
| Web | Spring MVC / `spring-boot-starter-webmvc` |
| Persistence | Spring Data JPA / Hibernate |
| Database | MySQL with `mysql-connector-j` |
| Validation dependency | `spring-boot-starter-validation` |
| Boilerplate | Lombok |
| API documentation | SpringDoc OpenAPI `springdoc-openapi-starter-webmvc-ui` 3.0.0 |
| Development | Spring Boot DevTools |
| Build | Maven Wrapper |
| Tests | JUnit Jupiter / Spring Boot test dependencies |

## 5. How to Run

Requirements:

1. Java 17
2. MySQL running on `localhost:3306`
3. A local MySQL account matching `root` with an empty password, or an update to `application.properties`
4. Maven dependencies downloaded

Commands on Windows:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Alternatively, run `AutolocApiApplication` from the IDE.

The application base context path is:

```text
/api
```

Therefore controllers mounted at `/agences`, `/clients`, and so on are accessed under `/api/agences`, `/api/clients`, etc.

## 6. Architecture

The application follows a conventional layered Spring architecture:

```text
HTTP REST request
  -> @RestController
  -> service interface
  -> service implementation (@Service)
  -> Spring Data JPA repository
  -> Hibernate / MySQL
```

### Domain layer

JPA entities and enums live under `tn.esprit.autoloc.domain`.

- `@Entity` and `@Table` define MySQL mappings.
- Primary keys use `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
- Lombok generates getters, setters, and constructors.
- Lazy loading is used for several `@ManyToOne` and `@OneToOne` associations.
- Jackson annotations such as `@JsonIgnore`, `@JsonManagedReference`, and `@JsonBackReference` are used to prevent or control serialization loops.

### Repository layer

Interfaces in `tn.esprit.autoloc.repository` extend `JpaRepository<Entity, Long>`.

They inherit CRUD methods such as `findAll`, `findById`, `save`, `existsById`, and `deleteById`. No custom JPQL or native queries are currently implemented.

### Service layer

Interfaces in `tn.esprit.autoloc.service` define operations.

Implementations:

- are annotated with `@Service`
- receive repositories through Lombok-generated constructor injection with `@RequiredArgsConstructor`
- return `ResourceNotFoundException` for missing entities
- reject a new entity if it already contains an ID
- perform some manual validation
- use `JpaRepository.save` for create and update

There is no DTO or mapping layer: entities are passed directly between controller, service, and JSON serialization.

### Web layer

REST controllers in `tn.esprit.autoloc.web.controller`:

- use `@RestController`
- expose resource-specific base paths
- use `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, and `@DeleteMapping`
- use SpringDoc annotations for operation summaries and tags
- use `@RequiredArgsConstructor` for service injection
- return `201 Created` for create operations
- return `204 No Content` for delete operations

`GlobalExceptionHandler` converts domain/service exceptions into JSON:

- `ResourceNotFoundException` -> `404`
- `IllegalArgumentException` -> `400`

Response fields:

```json
{
  "statut": 404,
  "message": "Agence introuvable avec l'identifiant 1",
  "horodatage": "2026-12-15T12:00:00"
}
```

`OpenApiConfig` defines the API title, description, and version `1.0.0`.

## 7. Domain Model

### Agence

File: `tn/esprit/autoloc/domain/Agence.java`

Fields:

- `idAgence: Long`
- `nom: String`
- `ville: String`
- `adresse: String`
- `telephone: String`

Relationships:

- one agency has many `Vehicule`
- one agency has many `Employe`
- vehicle and employee collections are ignored in JSON serialization
- association cascades use `ALL` with `orphanRemoval = true`

### Client

File: `tn/esprit/autoloc/domain/Client.java`

Fields:

- `idClient: Long`
- `nom: String`
- `prenom: String`
- `email: String`, unique and non-null
- `telephone: String`
- `numPermis: String`, unique and non-null
- `dateInscription: LocalDate`

Relationships:

- one client has many `Reservation`
- the reservation collection is ignored in JSON serialization

### Employe

File: `tn/esprit/autoloc/domain/Employe.java`

Fields:

- `idEmploye: Long`
- `nom: String`
- `prenom: String`
- `role: RoleEmploye`

Relationships:

- many employees belong to one `Agence`
- one employee may handle many `Reservation`
- reservation collection is ignored in JSON serialization

Employee roles:

- `AGENT`
- `MANAGER`

### Vehicule

File: `tn/esprit/autoloc/domain/Vehicule.java`

Fields:

- `idVehicule: Long`
- `immatriculation: String`, unique
- `marque: String`
- `modele: String`
- `categorie: CategorieVehicule`
- `tarifJournalier: BigDecimal`
- `statut: StatutVehicule`

Relationships:

- many vehicles belong to one `Agence`
- one vehicle has many `Reservation`
- one vehicle has many `Maintenance`
- many vehicles may have many `Equipement`
- join table: `vehicule_equipement`
- join columns: `id_vehicule` and `id_equipement`
- reservation and maintenance collections are ignored in JSON serialization

Vehicle categories:

- `CITADINE`
- `BERLINE`
- `SUV`
- `UTILITAIRE`

Vehicle statuses:

- `DISPONIBLE`
- `LOUE`
- `MAINTENANCE`

### Equipement

File: `tn/esprit/autoloc/domain/Equipement.java`

Fields:

- `idEquipement: Long`
- `libelle: String`

Relationships:

- inverse side of the many-to-many relationship with `Vehicule`
- vehicles are ignored in JSON serialization

### Reservation

File: `tn/esprit/autoloc/domain/Reservation.java`

Fields:

- `idReservation: Long`
- `dateDebut: LocalDate`
- `dateFin: LocalDate`
- `statut: StatutReservation`

Relationships:

- many reservations belong to one `Client`
- many reservations belong to one `Vehicule`
- many reservations may belong to one `Employe`
- one reservation has one optional inverse `Contrat`
- contract is ignored in JSON serialization

Reservation statuses:

- `EN_ATTENTE`
- `CONFIRMEE`
- `ANNULEE`
- `TERMINEE`

### Contrat

File: `tn/esprit/autoloc/domain/Contrat.java`

Fields:

- `idContrat: Long`
- `dateSignature: LocalDate`
- `montantTotal: BigDecimal`
- `valide: boolean`

Relationships:

- owning side of a one-to-one relationship with `Reservation`
- join column: `id_reservation`
- unique constraint on `id_reservation`
- one contract has many `Paiement`
- contract/payments serialization uses `@JsonManagedReference("contrat-paiements")`
- payment/contract serialization uses `@JsonBackReference("contrat-paiements")`

### Paiement

File: `tn/esprit/autoloc/domain/Paiement.java`

Fields:

- `idPaiement: Long`
- `montant: BigDecimal`
- `datePaiement: LocalDate`
- `modePaiement: ModePaiement`

Relationships:

- many payments belong to one `Contrat`
- join column: `id_contrat`

Payment modes:

- `CARTE`
- `ESPECES`
- `VIREMENT`

### Maintenance

File: `tn/esprit/autoloc/domain/Maintenance.java`

Fields:

- `idMaintenance: Long`
- `dateDebut: LocalDate`
- `dateFin: LocalDate`
- `description: String`

Relationships:

- many maintenance records belong to one `Vehicule`
- join column: `id_vehicule`

## 8. Relationship Diagram

```text
Agence 1 ---> * Employe
Agence 1 ---> * Vehicule

Client 1 ---> * Reservation
Employe 1 ---> * Reservation
Vehicule 1 ---> * Reservation

Reservation 1 <---> 1 Contrat
Contrat 1 ---> * Paiement

Vehicule 1 ---> * Maintenance
Vehicule * <--- many-to-many ---> * Equipement
```

The Many-to-Many line is represented physically by `vehicule_equipement`.

## 9. REST API

All base paths below are relative to the application context `/api`.

| Resource | Base path | GET all | GET by ID | POST | PUT | DELETE |
|---|---|---|---|---|---|---|
| Agence | `/agences` | yes | yes | yes | yes | yes |
| Client | `/clients` | yes | yes | yes | yes | yes |
| Employe | `/employes` | yes | yes | yes | yes | yes |
| Equipement | `/equipements` | yes | yes | yes | yes | yes |
| Maintenance | `/maintenances` | yes | yes | yes | yes | yes |
| Vehicule | `/vehicules` | yes | yes | yes | yes | yes |
| Reservation | `/reservations` | yes | yes | yes | yes | yes |
| Contrat | `/contrats` | yes | yes | yes | yes | yes |
| Paiement | `/paiements` | yes | yes | no | no | no |

Example URLs:

- `GET /api/agences`
- `GET /api/agences/{id}`
- `POST /api/agences`
- `PUT /api/agences/{id}`
- `DELETE /api/agences/{id}`

The same GET/POST/PUT/DELETE shape is used for the eight writable resources. Payments intentionally expose only:

- `GET /api/paiements`
- `GET /api/paiements/{id}`

The controller classes contain SpringDoc `@Operation`, `@ApiResponse`, and `@Tag` metadata.

The likely Swagger UI location after a successful startup is:

```text
http://localhost:8080/api/swagger-ui/index.html
```

The exact SpringDoc UI path should be confirmed once the application starts.

## 10. Request and Validation Behavior

### Common create behavior

For writable entities, creating a resource:

1. receives the entity in `@RequestBody`
2. rejects a non-null ID
3. performs manual validation
4. calls `repository.save`
5. returns HTTP `201 Created`

### Common update behavior

Updating a resource:

1. validates the submitted entity
2. loads the existing entity by ID
3. copies supported scalar fields
4. saves the existing entity

The implementation does not use DTOs, partial PATCH operations, or automatic bean validation annotations on controller parameters.

### Common delete behavior

Deleting a resource:

1. calls `existsById`
2. throws `ResourceNotFoundException` when absent
3. calls `deleteById`
4. returns HTTP `204 No Content`

### Resource-specific validation

- Agence: `nom` must not be null or blank
- Client: `nom` and `email` must be provided
- Employe: `nom` must not be null or blank
- Equipement: `libelle` must not be null or blank
- Vehicule: `tarifJournalier` must not be negative
- Reservation: `dateFin` must not be before `dateDebut`
- Maintenance: `dateFin` must not be before `dateDebut`
- Contrat: `montantTotal` must not be negative

No dedicated validation was found for every database constraint. Important constraints can still be enforced by JPA/MySQL:

- unique immatriculation
- unique client email
- unique license number
- non-null columns
- unique reservation on each contract

## 11. Source File Inventory

### Application entry point

```text
src/main/java/tn/esprit/autoloc/
  AutolocApiApplication.java
  domain/
  exception/
  repository/
  service/
  web/
```

`AutolocApiApplication.java` contains `SpringApplication.run(...)`.

### Domain files

```text
src/main/java/tn/esprit/autoloc/domain/
  Agence.java
  CategorieVehicule.java
  Client.java
  Contrat.java
  Employe.java
  Equipement.java
  Maintenance.java
  ModePaiement.java
  Paiement.java
  Reservation.java
  RoleEmploye.java
  StatutReservation.java
  StatutVehicule.java
  Vehicule.java
```

### Exception

```text
src/main/java/tn/esprit/autoloc/exception/
  ResourceNotFoundException.java
```

### Repositories

```text
src/main/java/tn/esprit/autoloc/repository/
  IAgenceRepository.java
  IClientRepository.java
  IContratRepository.java
  IEmployeRepository.java
  IEquipementRepository.java
  IMaintenanceRepository.java
  IPaiementRepository.java
  IReservationRepository.java
  IVehiculeRepository.java
```

Every repository extends `JpaRepository<Entity, Long>`.

### Service interfaces

```text
src/main/java/tn/esprit/autoloc/service/
  IAgenceService.java
  IClientService.java
  IContratService.java
  IEmployeService.java
  IEquipementService.java
  IMaintenanceService.java
  IPaiementService.java
  IReservationService.java
  IVehiculeService.java
```

### Service implementations

```text
src/main/java/tn/esprit/autoloc/service/
  AgenceServiceImpl.java
  ClientServiceImpl.java
  ContratServiceImpl.java
  EmployeServiceImpl.java
  EquipementServiceImpl.java
  MaintenanceServiceImpl.java
  PaiementServiceImpl.java
  ReservationServiceImpl.java
  VehiculeServiceImpl.java
```

### Controllers

```text
src/main/java/tn/esprit/autoloc/web/controller/
  AgenceController.java
  ClientController.java
  ContratController.java
  EmployeController.java
  EquipementController.java
  GlobalExceptionHandler.java
  MaintenanceController.java
  OpenApiConfig.java
  PaiementController.java
  ReservationController.java
  VehiculeController.java
```

### Resources and tests

```text
src/main/resources/application.properties
src/test/java/tn/esprit/autoloc/AutolocApiApplicationTests.java
```

The test currently contains:

```java
@SpringBootTest
void contextLoads()
```

It verifies application context startup but does not test CRUD behavior.

### Root files

```text
pom.xml
mvnw
mvnw.cmd
.mvn/wrapper/maven-wrapper.properties
.gitignore
.gitattributes
HELP.md
repository_note.md
base de donne.png
img.png
.idea/
target/
```

`repository_note.md` documents the choice of nine `JpaRepository` interfaces and contains a SonarQube note.

## 12. Configuration

`application.properties` contains:

- application name: `autoloc-api`
- MySQL database URL: `jdbc:mysql://localhost:3306/autoloc_db_v2?createDatabaseIfNotExist=true`
- username: `root`
- password: empty
- `spring.jpa.hibernate.ddl-auto=update`
- SQL logging enabled
- formatted Hibernate SQL enabled
- application logging for `tn.esprit.autoloc` at `INFO`
- Hibernate SQL logging at `DEBUG`
- server context path: `/api`
- Jackson empty-bean serialization disabled by fail-on-empty-beans setting

Security/identity configuration is not present. CORS configuration is not present.

## 13. Maven Configuration

Important POM dependencies:

- `spring-boot-starter-data-jpa`
- `spring-boot-starter-validation`
- `spring-boot-starter-webmvc`
- `spring-boot-devtools`
- `mysql-connector-j`
- `lombok`
- Spring Boot JPA test starter
- Spring Boot validation test starter
- SpringDoc OpenAPI starter
- Spring Boot Web MVC test starter

The Maven compiler plugin explicitly configures Lombok as an annotation processor for main and test compilation.

## 14. Current Limitations and Likely Next Work

The following items are known from the source, not assumptions of hidden tasks:

1. Fix `application.properties` encoding so Maven resources filtering succeeds.
2. Add robust tests:
   - repository integration tests
   - service unit tests
   - REST controller tests
   - application context test with a proper test database strategy
3. Consider adding DTO/request/response classes to avoid exposing JPA entities directly.
4. Add complete validation for:
   - email format
   - required relationship objects
   - dates
   - monetary values
   - enum values
   - unique constraints
5. Review bidirectional association serialization and update behavior.
6. Implement custom repository methods or business methods if required:
   - vehicle availability
   - overlapping reservations
   - active maintenance
   - payments by contract
   - reservations by client/vehicle/status
7. Improve payment handling:
   - payment creation currently appears possible through contract persistence rather than a payment POST endpoint
   - define and enforce payment creation/update rules
8. Improve database setup:
   - remove or externalize the local MySQL credentials
   - consider environment-specific profiles
   - ensure consistent schema initialization
9. Add pagination and sorting if the API is expected to serve larger datasets.
10. Add API error handling for more exception types, such as binding/validation errors and database constraint violations.
11. Add authentication and authorization only if required by the project specification; none is implemented now.
12. Add CORS configuration only if a separate front-end will call this API.

## 15. Guidance for a Future Coding Agent

Before making changes:

- preserve the existing package structure and naming conventions
- keep interfaces and `Impl` implementations separate
- place CRUD behavior in services, not controllers
- use Spring Data repository interfaces for persistence
- continue using Lombok constructor injection via `@RequiredArgsConstructor`
- keep entity field names consistent with the existing public API unless a breaking JSON rename is explicitly requested
- use `Long` identifiers
- use `LocalDate` for dates and `BigDecimal` for monetary values
- use `EnumType.STRING`
- return resource JSON directly unless introducing DTOs as a deliberate migration
- add tests covering behavior rather than only the Spring context
- do not treat `target/` as source
- do not commit generated build output or IDE-specific changes
- normalize `application.properties` before attempting a clean build
- verify MySQL availability and credentials before integration testing

When extending the project:

- add a domain entity first
- add its JPA repository interface
- add a service interface and implementation
- add a REST controller
- add SpringDoc annotations
- add exception/validation behavior consistent with existing modules
- add focused tests

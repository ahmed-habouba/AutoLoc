# AutoLoc API - Atelier 5 Notes

## A. Endpoints

All routes below are prefixed by the servlet context path `/api`. Controller mappings do not include `/api`.

| Controller | Verb + route | Service method called | Success code | Error codes |
|---|---|---|---:|---|
| `AgenceController` | `GET /agences` | `IAgenceService.findAll()` | 200 | — |
| `AgenceController` | `GET /agences/{id}` | `IAgenceService.findById(id)` | 200 | 404 |
| `AgenceController` | `POST /agences` | `IAgenceService.create(agence)` | 201 | 400 |
| `AgenceController` | `PUT /agences/{id}` | `IAgenceService.update(id, agence)` | 200 | 400, 404 |
| `AgenceController` | `DELETE /agences/{id}` | `IAgenceService.deleteById(id)` | 204 | 404 |
| `ClientController` | `GET /clients` | `IClientService.findAll()` | 200 | — |
| `ClientController` | `GET /clients/{id}` | `IClientService.findById(id)` | 200 | 404 |
| `ClientController` | `POST /clients` | `IClientService.create(client)` | 201 | 400 |
| `ClientController` | `PUT /clients/{id}` | `IClientService.update(id, client)` | 200 | 400, 404 |
| `ClientController` | `DELETE /clients/{id}` | `IClientService.deleteById(id)` | 204 | 404 |
| `EmployeController` | `GET /employes` | `IEmployeService.findAll()` | 200 | — |
| `EmployeController` | `GET /employes/{id}` | `IEmployeService.findById(id)` | 200 | 404 |
| `EmployeController` | `POST /employes` | `IEmployeService.create(employe)` | 201 | 400 |
| `EmployeController` | `PUT /employes/{id}` | `IEmployeService.update(id, employe)` | 200 | 400, 404 |
| `EmployeController` | `DELETE /employes/{id}` | `IEmployeService.deleteById(id)` | 204 | 404 |
| `EmployeController` | `PUT /employes/{idEmploye}/desaffecter` | `IEmployeService.desaffecterEmploye(idEmploye)` | 200 | 404 |
| `EmployeController` | `PUT /employes/{idEmploye}/affecter/{idAgence}` | `IEmployeService.affecterEmploye(idEmploye, idAgence)` | 200 | 404 |
| `EquipementController` | `GET /equipements` | `IEquipementService.findAll()` | 200 | — |
| `EquipementController` | `GET /equipements/{id}` | `IEquipementService.findById(id)` | 200 | 404 |
| `EquipementController` | `POST /equipements` | `IEquipementService.create(equipement)` | 201 | 400 |
| `EquipementController` | `PUT /equipements/{id}` | `IEquipementService.update(id, equipement)` | 200 | 400, 404 |
| `EquipementController` | `DELETE /equipements/{id}` | `IEquipementService.deleteById(id)` | 204 | 404 |
| `VehiculeController` | `GET /vehicules` | `IVehiculeService.findAll()` | 200 | — |
| `VehiculeController` | `GET /vehicules/{id}` | `IVehiculeService.findById(id)` | 200 | 404 |
| `VehiculeController` | `POST /vehicules` | `IVehiculeService.create(vehicule)` | 201 | 400 |
| `VehiculeController` | `PUT /vehicules/{id}` | `IVehiculeService.update(id, vehicule)` | 200 | 400, 404 |
| `VehiculeController` | `DELETE /vehicules/{id}` | `IVehiculeService.deleteById(id)` | 204 | 404 |
| `VehiculeController` | `PUT /vehicules/{idVehicule}/affecter/{idAgence}` | `IVehiculeService.affecterVehicule(idVehicule, idAgence)` | 200 | 404 |
| `VehiculeController` | `POST /vehicules/{idVehicule}/equipements/{idEquipement}` | `IVehiculeService.affecterEquipement(idVehicule, idEquipement)` | 200 | 404 |
| `VehiculeController` | `DELETE /vehicules/{idVehicule}/equipements/{idEquipement}` | `IVehiculeService.desaffecterEquipement(idVehicule, idEquipement)` | 200 | 404 |
| `ReservationController` | `GET /reservations` | `IReservationService.findAll()` | 200 | — |
| `ReservationController` | `GET /reservations/{id}` | `IReservationService.findById(id)` | 200 | 404 |
| `ReservationController` | `POST /reservations` | `IReservationService.create(reservation)` | 201 | 400 |
| `ReservationController` | `PUT /reservations/{id}` | `IReservationService.update(id, reservation)` | 200 | 400, 404 |
| `ReservationController` | `DELETE /reservations/{id}` | `IReservationService.deleteById(id)` | 204 | 404 |
| `ContratController` | `GET /contrats` | `IContratService.findAll()` | 200 | — |
| `ContratController` | `GET /contrats/{id}` | `IContratService.findById(id)` | 200 | 404 |
| `ContratController` | `POST /contrats` | `IContratService.create(contrat)` | 201 | 400 |
| `ContratController` | `PUT /contrats/{id}` | `IContratService.update(id, contrat)` | 200 | 400, 404 |
| `ContratController` | `DELETE /contrats/{id}` | `IContratService.deleteById(id)` | 204 | 404 |
| `MaintenanceController` | `GET /maintenances` | `IMaintenanceService.findAll()` | 200 | — |
| `MaintenanceController` | `GET /maintenances/{id}` | `IMaintenanceService.findById(id)` | 200 | 404 |
| `MaintenanceController` | `POST /maintenances` | `IMaintenanceService.create(maintenance)` | 201 | 400 |
| `MaintenanceController` | `PUT /maintenances/{id}` | `IMaintenanceService.update(id, maintenance)` | 200 | 400, 404 |
| `MaintenanceController` | `DELETE /maintenances/{id}` | `IMaintenanceService.deleteById(id)` | 204 | 404 |
| `PaiementController` | `GET /paiements` | `IPaiementService.findAll()` | 200 | — |
| `PaiementController` | `GET /paiements/{id}` | `IPaiementService.findById(id)` | 200 | 404 |
| `PaiementController` | `POST /paiements` | No handler (read-only resource) | — | 405 |

`ResourceNotFoundException` is translated to HTTP 404 and `IllegalArgumentException` to HTTP 400 by `GlobalExceptionHandler`. POST and DELETE success codes are set with `@ResponseStatus`.

The employee/agency association has dedicated `affecter` and `desaffecter` endpoints because assigning or clearing the owning foreign key is a distinct operation from editing an employee's profile. This also allows the employee to be temporarily unassigned without making the association optional in the create validation.

The vehicle/agency association uses a dedicated `affecter` endpoint to change the owning agency reference without mixing that operation with ordinary vehicle-field updates.

The vehicle/equipment many-to-many association uses dedicated add/remove endpoints because it edits one join-table relationship independently of vehicle attributes. The service operations are idempotent: assigning an existing link or removing a missing link leaves the association in the requested state.

## B. Jackson Annotations

| Association | JSON annotation | Reason |
|---|---|---|
| `Agence.vehicules` | `@JsonIgnore` | Prevents serializing the agency's vehicle collection back through the parent. |
| `Agence.employes` | `@JsonIgnore` | Prevents a bidirectional agency/employee serialization loop. |
| `Client.reservations` | `@JsonIgnore` | Prevents serializing a client's reservation collection back through each reservation. |
| `Employe.reservations` | `@JsonIgnore` | Prevents the employee/reservation relationship from cycling. |
| `Vehicule.reservations` | `@JsonIgnore` | Avoids returning the vehicle's reservation collection from reservation payloads. |
| `Vehicule.maintenances` | `@JsonIgnore` | Avoids returning the vehicle's maintenance collection recursively. |
| `Equipement.vehicules` | `@JsonIgnore` | The inverse many-to-many collection is omitted to prevent vehicle/equipment recursion. |
| `Reservation.contrat` | `@JsonIgnore` | Prevents returning the inverse contract reference from reservation JSON. |
| `Contrat.paiements` | `@JsonManagedReference("contrat-paiements")` | Includes payments in contract JSON while managing the matching back-reference. The collection cascades `ALL` and uses `orphanRemoval = true`. |
| `Paiement.contrat` | `@JsonBackReference("contrat-paiements")` | Omits the parent contract reference while serializing payments in the managed contract/payment pair. |

`Reservation.client` and `Reservation.vehicule` are left readable and writable: clients can submit references such as `{"client":{"idClient":1},"vehicule":{"idVehicule":1}}`. Other owning `ManyToOne` references are not hidden by these loop-prevention annotations. The global Jackson setting `spring.jackson.serialization.fail-on-empty-beans=false` remains in place for lazy-proxy serialization.

`@JsonBackReference` is the child side of a paired parent/child reference: it is excluded from serialization but participates in the managed pair. `@JsonIgnore` simply excludes a property from Jackson serialization and deserialization; it does not define a two-sided managed relationship. This is why a contract can expose its payments while the agency's child collections are omitted entirely.

## C. Postman et Swagger

Postman sends HTTP requests and checks responses, making it useful for exercising the API and its status codes without writing a front end. For example, the `Créer agence invalide (nom vide)` request posts an agency with a blank name to `/api/agences` and asserts HTTP 400.

Import `postman/AutoLoc.postman_collection.json` and `postman/AutoLoc.local.postman_environment.json` into Postman, then select the `AutoLoc - Local` environment. It sets `baseUrl` to `http://localhost:8080`. Run the folders in order so IDs from created agencies, clients, vehicles, employees, and reservations are available to later requests. Run `Nettoyage (exécuter en dernier)` after the functional requests to remove records when dependencies allow it.

The Contracts folder also creates a contract containing two payments and then verifies that both payment IDs appear in `GET /api/paiements`. The Paiements folder checks that a POST is rejected with HTTP 405.

SpringDoc generates an OpenAPI description from the controller annotations and serves interactive Swagger UI for exploring and trying endpoints. With the local server running, use:

- OpenAPI JSON: `http://localhost:8080/api/v3/api-docs`
- Swagger UI: `http://localhost:8080/api/swagger-ui/index.html` (the `/api/swagger-ui.html` redirect may also be available)

## D. Anomalies SonarQube

- TODO: Run **Analyze with SonarQube for IDE**.
- TODO: Record the rule/key and file/line for each finding.
- TODO: Record whether each finding was fixed, accepted, or deferred, with a short reason.

No SonarQube findings are claimed here; fill in this section after running the analysis.

## E. Questions

1. **What is the role of `DispatcherServlet`?**  
   It is Spring MVC's front controller: it receives HTTP requests, finds the matching handler/controller, coordinates request processing, and writes the response.

2. **Why depend on `IContratService` instead of the repository or implementation?**  
   The controller depends on the service contract, which keeps HTTP handling separate from business rules and persistence. The interface also allows the service implementation to change and makes it easier to replace or mock the service in tests.

3. **Why return 201/204/404 instead of 500 for these outcomes?**  
   They describe the actual HTTP outcome: 201 means a resource was created, 204 means deletion succeeded without a response body, and 404 means the requested resource does not exist. A 500 incorrectly labels expected application outcomes as server failures.

4. **Why is `PaiementController` GET-only?**  
   Payments are managed through their parent contract and contract/payment cascade. A standalone payment write endpoint could bypass that relationship and its lifecycle rules; unsupported POST requests therefore receive Spring MVC's 405 Method Not Allowed.

5. **What are the risks of exposing JPA entities directly, and why use different annotations for contracts and agencies?**  
   Direct entity exposure couples the API to persistence details, can unintentionally expose fields or associations, creates serialization cycles, and makes input validation and compatibility harder. `Contrat.paiements` uses a managed/back-reference pair because payments should be included when reading a contract without serializing the contract back from each payment. `Agence.vehicules` uses `@JsonIgnore` because that child collection is not needed in the agency response and should simply be omitted.

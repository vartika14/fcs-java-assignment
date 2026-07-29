# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
The codebase currently mixes three different data-access strategies: Active Record
(Store extends PanacheEntity and calls Store.findById/listAll/persist directly on
itself), Repository-over-entity (ProductRepository wraps the Product JPA entity with
PanacheRepository, so callers go through a repository even though the entity and the
persistence model are the same object), and full hexagonal Repository-behind-a-port
(WarehouseRepository implements the WarehouseStore port, translating between the
domain Warehouse model and the DbWarehouse JPA entity).

I would not force all three into one pattern - the right amount of ceremony depends on
how complex the business rules around an entity are. But I would reduce the spread
from three strategies to two:

- For simple CRUD-shaped resources (Product, Store) I'd standardize on the
  Repository pattern (what ProductRepository already does) and drop Active Record for
  Store. Active Record couples persistence to the domain object, makes it impossible
  to unit test business logic without a running database/Hibernate session, and reads
  inconsistently next to ProductRepository doing the same job one class over. This is
  a low-risk, mechanical refactor.

- For Warehouse, I'd keep the port/adapter split, because the assignment's own
  validation rules (business unit code uniqueness, location capacity, feasibility,
  replace semantics) are exactly the kind of logic worth testing in isolation - which
  is why CreateWarehouseUseCase/ReplaceWarehouseUseCase/ArchiveWarehouseUseCase here
  are unit-tested with plain in-memory fakes and no database at all. Applying that same
  weight to Product or Store today would be over-engineering for what they currently
  do.

So: consolidate on Repository-over-entity as the default, and reserve the
domain-model/port/adapter split for the areas that actually carry non-trivial business
rules, rather than applying either extreme uniformly.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
Contract-first (Warehouse, generated from warehouse-openapi.yaml):
+ The YAML is the single source of truth, so the documentation can never silently
  drift from what the endpoint actually accepts/returns the way hand-written code and
  a hand-written spec can.
+ Forces you to think about the wire contract (request/response shape, status codes)
  up front, and the same spec can drive client SDK generation for other teams/services.
+ Breaking changes are visible as diffs to a single file, which is easy to review and
  easy to run through spec-diff/compat tooling in CI.
- Extra build-time indirection: I had to run a full `./mvnw compile` before the
  generated `com.warehouse.api.beans.Warehouse` / `WarehouseResource` interface even
  existed on disk, and the project README itself calls out IDE trouble with generated
  sources - this is real friction for local development.
- The generated bean is a dumb DTO decoupled from the domain model, so every handler
  needs a manual mapping layer both ways (see WarehouseResourceImpl.toDomainWarehouse /
  toWarehouseResponse). For a small resource that's boilerplate for boilerplate's sake.
- Harder to bend to framework-specific needs (custom validation annotations, extra
  computed fields) without going back to edit the YAML and regenerating.

Hand-written (Product, Store):
+ Fast to iterate on - add a field, add an endpoint, no codegen step, no regenerating
  and re-wiring a DTO mapper.
+ The entity, the validation, and the endpoint live in one place, which is easy to
  read for a resource this simple.
- Nothing stops the real behavior and any external documentation of it (e.g. a Swagger
  UI generated from annotations, or a wiki page) from drifting apart over time - the
  contract is only as good as developer discipline.
- No single artifact to diff for breaking-change review, and no free client generation.

My choice: it depends on the blast radius of the API, so I would not necessarily force
one approach on every resource. For anything with external or cross-team consumers
where the contract itself is a deliverable, I'd go contract-first, the same way
Warehouse does it here. For small internal CRUD resources like Product/Store that are
only consumed by this same codebase's own tests/UI, the overhead of codegen buys less
than it costs. If I had to pick one for consistency across this whole codebase, though,
I'd lean contract-first for all three - the up-front friction is a one-time cost, while
spec/implementation drift on hand-written endpoints is a recurring cost that tends to
surface at the worst time (a consumer breaking in production).
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
Priority order, roughly a test pyramid:

1. Unit tests on the domain/business rules first. This is where the actual risk lives
   (business unit code uniqueness, location capacity/feasibility, the replace-must-
   accommodate-and-match-stock rules) and it's the cheapest to test - no DB, no
   container, no Quarkus context. That's why CreateWarehouseUseCaseTest,
   ReplaceWarehouseUseCaseTest and ArchiveWarehouseUseCaseTest here run against a
   plain in-memory WarehouseStore/LocationResolver fake instead of a real repository:
   they run in milliseconds and pin down the rules precisely, including the edge cases
   (duplicate business unit code, unknown location, stock > capacity, location at max
   warehouses, replace with mismatched stock, replace whose new capacity can't absorb
   the old stock, archiving an already-archived warehouse). This tier gives the most
   confidence per minute spent, both writing and running.

2. A thin layer of endpoint/integration tests next (what WarehouseEndpointIT and
   ProductEndpointTest already sketch), one or two per resource, covering the happy
   path plus the most likely wiring failures: JSON (de)serialization, HTTP status
   codes, path/query param binding, and the exception-mapper -> status-code
   translation (e.g. WarehouseNotFoundException -> 404, WarehouseValidationException
   -> 400). These are slower (they need Dev Services/Postgres) and shouldn't be used
   to re-verify business rules already covered by unit tests - just that the pieces
   are actually wired together correctly.

3. A small number of true end-to-end/smoke tests last (start the app, hit a handful of
   critical endpoints), mainly to catch environment/config issues (datasource, schema
   generation) rather than logic bugs.

For this specific assignment, given the time box, I'd stop after (1) and a couple of
representative cases in (2) - full endpoint coverage for every validation branch would
mostly duplicate what the unit tests already prove, at 10-50x the runtime cost per
test.

Keeping coverage effective over time is mostly a design discipline, not a testing
one: keep business rules in plain objects behind small ports (like WarehouseStore /
LocationResolver) so they can keep being tested without a database, review new PRs for
"does this change need a new unit test at the rule level" rather than chasing a global
coverage percentage, and treat a red/flaky integration test as a wiring bug to fix
immediately rather than something to retry - flaky tests are the main way test suites
lose people's trust and stop getting maintained.
```
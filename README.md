# Java Code Assignment

This is a short code assignment that explores various aspects of software development, including API implementation, documentation, persistence layer handling, and testing.

## About the assignment

You will find the tasks of this assignment on [CODE_ASSIGNMENT](CODE_ASSIGNMENT.md) file

## About the code base

This is based on https://github.com/quarkusio/quarkus-quickstarts

### Requirements

To compile and run this demo you will need:

- JDK 17+

In addition, you will need either a PostgreSQL database, or Docker to run one.

### Configuring JDK 17+

Make sure that `JAVA_HOME` environment variables has been set, and that a JDK 17+ `java` command is on the path.

## Building the demo

Execute the Maven build on the root of the project:

```sh
./mvnw package
```

## Running the demo

### Live coding with Quarkus

The Maven Quarkus plugin provides a development mode that supports
live coding. To try this out:

```sh
./mvnw quarkus:dev
```

In this mode you can make changes to the code and have the changes immediately applied, by just refreshing your browser.

    Hot reload works even when modifying your JPA entities.
    Try it! Even the database schema will be updated on the fly.

## (Optional) Run Quarkus in JVM mode

When you're done iterating in developer mode, you can run the application as a conventional jar file.

First compile it:

```sh
./mvnw package
```

Next we need to make sure you have a PostgreSQL instance running (Quarkus automatically starts one for dev and test mode). To set up a PostgreSQL database with Docker:

```sh
docker run -it --rm=true --name quarkus_test -e POSTGRES_USER=quarkus_test -e POSTGRES_PASSWORD=quarkus_test -e POSTGRES_DB=quarkus_test -p 15432:5432 postgres:13.3
```

Connection properties for the Agroal datasource are defined in the standard Quarkus configuration file,
`src/main/resources/application.properties`.

Then run it:

```sh
java -jar ./target/quarkus-app/quarkus-run.jar
```
    Have a look at how fast it boots.
    Or measure total native memory consumption...


## Running against a local Postgres instead of Docker

If you don't have Docker available, a `local` config profile is provided in
`src/main/resources/application-local.properties` that points at a Postgres instance
running directly on your machine instead of using Dev Services.

1. Create a `.env` file in the project root (same directory as `pom.xml`) with your
   local Postgres credentials:
   ```
   DB_USERNAME=<your-postgres-username>
   DB_PASSWORD=<your-postgres-password>
   ```
   This file is gitignored and never committed. Adjust the `quarkus.datasource.jdbc.url`
   in `application-local.properties` too if your database isn't reachable at
   `localhost:5432` or isn't named `taskdb`.
2. Activate the profile when running:
   ```sh
   # dev mode
   ./mvnw quarkus:dev -Dquarkus.profile=local

   # tests (@QuarkusTest reads a different property than dev mode)
   ./mvnw test -Dquarkus.test.profile=local
   ```

This does not change the default behavior described above — without `-Dquarkus.profile=local`
/ `-Dquarkus.test.profile=local`, the project still uses Docker-based Dev Services as usual.

## See the demo in your browser

Navigate to:

<http://localhost:8080/index.html>

Have fun, and join the team of contributors!

## Troubleshooting

Using **IntelliJ**, in case the generated code is not recognized and you have compilation failures, you may need to add `target/.../jaxrs` folder as "generated sources".
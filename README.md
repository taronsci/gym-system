# WCA Java Specialization 2025

## Project Overview

This project is a microservices-based application consisting of a gym management service and a trainer analytics service. The services communicate through **ActiveMQ**, use **Eureka** for service discovery, and rely on **PostgreSQL** and **MongoDB** for data persistence.

The application supports both Docker-based and standalone execution. It also includes integration and component tests implemented using **Cucumber**, with test scenarios written in **Gherkin** syntax, following a Behavior-Driven Development (BDD) approach.

Refer to the sections below for instructions on starting the services, accessing their APIs, and running the tests.

## Project Structure

The project is organized into 8 Maven modules, each responsible for a specific part of the application.

```text
gym-system/
├── analytics-integration-test/
├── eureka-server/
├── gym-component-tests/
├── gym-service/
├── gym-service-integration-test/
├── shared/
├── shared-gym-service-test/
└── trainer-analytics-service/
```

| Module | Responsibility |
|---|---|
| `gym-service` | Gym management functionality |
| `trainer-analytics-service` | Trainer training analytics |
| `eureka-server` | Service discovery |
| `shared` | Shared DTOs used by both services |
| `gym-service-integration-test` | Integration tests for gym-service |
| `analytics-integration-test` | Integration tests for trainer-analytics-service |
| `gym-component-tests` | Component tests |
| `shared-gym-service-test` | Shared steps used by gym testing modules |

## Starting the services

### To start the microservices (with docker) do the following:
``` bash
# build modules and create JARs
# if you want to skip tests, add -DskipTests flag
mvn clean package

# build docker images and start containers
# you may have to use: docker-compose command
docker compose up -d --build

# verify that all services are running
docker ps
```

### To start the microservices (without Docker) follow the steps below:
- Start an ActiveMQ broker
- Start Eureka discovery server: run main method of eureka-server module
- Start trainer-analytics-service microservice: run main method of [trainer-analytics-service](trainer-analytics-service/README.md) module
- Start the gym-service: run main method of [gym-service](gym-service/README.md) module

## Accessing the Services
The activeMQ web console can be accessed via the following URL:  
http://localhost:8161/admin

The Eureka discovery service can be accessed via the following URL:  
http://127.0.0.1:8761  

The database(mongoDB) that the trainer-analytics-service microservice uses is run on the following connection:  
mongodb://test:test@localhost:27017/trainerDatabase  
The name of the database is ```trainerDatabase```, collection is named ```trainerTrainingSummary``` (default, from document class)

The service API's can be accessed via the following URL:  
http://127.0.0.1:8080/gym/swagger-ui/index.html  

Refer to README.md's of [gym-service](gym-service/README.md) and [trainer-analytics-service](trainer-analytics-service/README.md) modules for more info about how to try out endpoints.  

## Integration/Component tests
I am not using test containers, so make sure you are running the required services (PostgresSQL, MongoDB, ActiveMQ).

To run integration/component tests please first run:
``` bash
mvn clean install
```
Then run the tests with the following commands:
``` bash
# for integration tests
mvn clean verify -P integration-tests  

# for component tests
mvn clean verify -P component-tests
```

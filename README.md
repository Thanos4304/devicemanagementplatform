# IoT Device Management Platform

An educational full-stack IoT application that simulates smart plugs and provides a browser dashboard for controlling devices, monitoring power, and organizing devices into groups.

**Author / student contributor:** Sai Ravi Ganesh Viswanathan · Illinois Institute of Technology

**Source visibility:** Private pending course and third-party redistribution clearance. See [Copyright and attribution](COPYRIGHT.md).

## Features

- Simulated smart plugs with on/off/toggle commands and periodic power readings.
- MQTT publish/subscribe messaging between simulator and hub; retained telemetry supports late subscribers.
- Java/Spring Boot HTTP API for querying devices, sending device commands, and managing groups.
- React dashboard with device selection, one-second polling, power readings, membership editing, and group actions.
- Thread-safe in-memory hub state and groups.
- JUnit 5 unit tests covering simulator, MQTT, configuration, services, and group endpoints.

## Architecture

```mermaid
flowchart LR
    UI[React dashboard] <-->|HTTP / JSON| HUB[Spring Boot IoT hub]
    HUB <-->|MQTT commands and updates| BROKER[Local MQTT broker]
    BROKER <-->|MQTT commands and updates| SIM[Java IoT simulator]
    SIM --> PLUGS[Simulated smart plugs]
```

The browser polls the hub for current readings and calls the HTTP API to issue commands. The hub publishes device commands through an MQTT broker. The simulator applies commands and publishes device state and power updates back to the hub. The simulator also exposes a separate simple HTTP interface.

## Stack

Java 17 · Spring Boot 3.4.4 · React 16 · Bootstrap 4 · MQTT (Eclipse Paho) · HTTP/JSON · Gradle · JUnit 5 · Mockito · JaCoCo

## Run locally

Requirements: Java 17, an installed Gradle version compatible with the project's Spring Boot/Java build, and a local MQTT broker such as Mosquitto on port 1883. Dependencies and browser CDN assets require internet access. The upload did not contain a Gradle wrapper.

From the repository root, with the broker already running on localhost:

```bash
# Terminal 1: simulator (HTTP port 8081)
gradle iot_sim

# Terminal 2: hub/dashboard (HTTP port 8080)
gradle iot_hub
```

Open http://127.0.0.1:8080/ for the device dashboard, http://127.0.0.1:8080/members.html for group management, and http://127.0.0.1:8081/ for the simulator interface. Start both processes from the repository root; the frontend assets are in public/.

To select a simulator config, use `gradle iot_sim -Pconfig=simConfig.json`. The hub defaults are set in HubConfig.java. A second simulator example is bundled in simConfigEx.json; it uses the same HTTP port, so use it instead of the default simulator or change its port before running both.

```bash
gradle test jacocoTestReport
```

Example API requests after local startup:

```bash
curl http://127.0.0.1:8080/api/plugs
curl "http://127.0.0.1:8080/api/plugs/a?action=on"
curl -X POST -H "Content-Type: application/json" -d '["a","cc"]' http://127.0.0.1:8080/api/groups/living-room
curl http://127.0.0.1:8080/api/groups
```

## Testing and scope

The original archive includes reports for 95 tests with zero reported failures, errors or skips, summarized in [test evidence](docs/test-evidence.md). This cleaned export has not been rebuilt or rerun, so the historical results are not a fresh execution result.

This is a local educational prototype, not a production device controller. It has no application authentication, TLS or durable group storage; HTTP control actions use GET requests. Use only on your machine with a loopback-only broker and simulated devices. Do not expose it to a public network. The hub and simulator were configured to bind to loopback interfaces for this export. Verify dependency security before any deployment.

## Source and attribution

See [Copyright and attribution](COPYRIGHT.md) and [export notes](docs/export-notes.md). Course grading tools, original Git history, lecture materials, build products and logs were deliberately excluded.

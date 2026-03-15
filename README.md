# Flowable Learning Project

A step-by-step learning project to understand the [Flowable](https://www.flowable.com/) BPM engine by building state machines incrementally using Spring Boot.

## Tech Stack

- **Java** 21 (Amazon Corretto)
- **Spring Boot** 3.4.3
- **Flowable** 7.1.0 (Process Engine)
- **PostgreSQL** 17 (via Docker)
- **Gradle** 9.3.1

## Prerequisites

- Java 21+
- Docker & Docker Compose
- Gradle (or use the included `gradlew` wrapper)

## Getting Started

### 1. Start PostgreSQL

```bash
docker compose up -d
```

This starts a PostgreSQL 17 container with a named volume (`flowable-pgdata`) for data persistence.

### 2. Run the Application

```bash
./gradlew bootRun
```

The app starts on `http://localhost:8080`. Flowable auto-creates its schema tables on first run. Both BPMN processes (leave-request and order-lifecycle) auto-deploy from `resources/processes/`.

## Learning Path

### Step 1: Project Setup
- Spring Boot + Flowable + PostgreSQL wiring
- Flowable auto-configures ProcessEngine, IdmEngine, EventRegistryEngine
- 45+ tables created in PostgreSQL for process management

### Step 2: Simple BPMN Process
- Created a Leave Request process: `Start -> UserTask -> End`
- REST APIs to start a process, list tasks, and complete tasks
- Learned: BPMN XML, `RuntimeService`, `TaskService`, auto-deployment from `resources/processes/`

### Step 3: Service Tasks
- Added automatic Java logic via `JavaDelegate` implementations
- Flow: `Start -> ValidateRequest (auto) -> ApproveTask (waits) -> SendNotification (auto) -> End`
- Learned: `JavaDelegate`, `DelegateExecution`, process variables, `flowable:class`

### Step 4: User Tasks
- Replaced direct assignment with `candidateGroups` for group-based task routing
- Seeded identity data (users, groups, memberships) via `CommandLineRunner`
- Learned: `candidateGroups`, `taskCandidateUser`, claim/unclaim workflow, `IdentityService`

### Step 5: Gateways
- Added an Exclusive Gateway to route approved vs rejected leave requests
- Separate delegates for approval and rejection notification branches
- Learned: `<exclusiveGateway>`, conditional expressions, null-safe UEL (`execution.getVariable()`), `default` path

### Step 6: Events & Timers
- Added boundary timer events to the approval user task
- Non-interrupting reminder timer (configurable, default PT1M) sends a reminder while the task continues
- Interrupting deadline timer (configurable, default PT3M) auto-rejects and cancels the task
- Timer durations configured in `application.yaml`, accessed via Spring bean UEL in BPMN
- Added `HistoryService` endpoint to prove which BPMN path was taken
- Learned: `<boundaryEvent>`, `cancelActivity`, `<timeDuration>`, `@ConfigurationProperties` bean in BPMN UEL, `HistoryService`

### Step 7: Full State Machine (Order Lifecycle)
- Built a complete Order Lifecycle process alongside the leave-request process
- Introduced the **Parallel Gateway** for concurrent execution (payment + inventory check)
- Combined parallel gateway (fork/join) with exclusive gateway for routing
- Four terminal states: COMPLETED, CANCELLED, BACKORDERED, ESCALATED
- Warehouse user tasks with shipping reminder and deadline timers
- Learned: `<parallelGateway>` fork/join, multiple end events, multiple process definitions, simulation flags for testing

## BPMN Processes

### Leave Request Process (`leaveRequest`)
```
Start -> Validate -> ApproveTask -> Gateway -> Approve/Reject -> End
                       |    |
                       |    +-- [reminder timer, non-interrupting]
                       |
                       +-- [deadline timer, interrupting] -> AutoReject -> End
```

### Order Lifecycle Process (`orderProcess`)
```
Start -> ValidateOrder -> PARALLEL FORK
                            |-- ProcessPayment
                            +-- CheckInventory
                          PARALLEL JOIN -> Exclusive Gateway
                            |-- [OK] -> PrepareShipment (warehouse) -> ShipOrder -> COMPLETED
                            |-- [payment fail] -> HandlePaymentFailure -> CANCELLED
                            +-- [no stock] -> HandleBackorder -> BACKORDERED
                                       PrepareShipment timers:
                                         +-- [reminder, non-interrupting]
                                         +-- [deadline, interrupting] -> Escalate -> ESCALATED
```

## API Reference

### Leave Request

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/leave-request` | Submit a leave request |
| GET | `/api/tasks?assignee={user}` | List tasks assigned to a user |
| GET | `/api/tasks/user?userId={user}` | List unclaimed candidate tasks for a user |
| GET | `/api/tasks/group?group={group}` | List unclaimed tasks for a group |
| POST | `/api/tasks/{taskId}/claim?userId={user}` | Claim a task |
| POST | `/api/tasks/{taskId}/unclaim` | Release a task back to the group |
| POST | `/api/tasks/{taskId}/complete` | Complete a task (with optional variables) |
| GET | `/api/process/{pid}/variables` | Get process variables |
| GET | `/api/process/{pid}/history` | Get process activity history |

### Order Lifecycle

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Start an order process |
| GET | `/api/orders/{pid}/status` | Get order status (works for running and completed) |
| GET | `/api/orders/{pid}/history` | Get order activity history |

Task endpoints from the leave-request API are reused for order tasks (Flowable's TaskService is process-agnostic).

## Configuration

Timer durations are configured in `application.yaml` and accessed directly in BPMN via Spring bean UEL:

```yaml
app:
  timers:
    reminder-duration: PT1M              # Leave request reminder
    deadline-duration: PT3M              # Leave request auto-reject deadline
    shipping-reminder-duration: PT1M     # Order shipping reminder
    shipping-deadline-duration: PT3M     # Order shipping deadline
```

## Identity (Seeded at Startup)

| User | Groups | Can do |
|------|--------|--------|
| kermit | managers, employees, warehouse | Approve leave requests, prepare shipments |
| fozzie | managers, employees | Approve leave requests |
| gonzo | employees, warehouse | Prepare shipments |

## Project Structure

```
src/main/
  java/org/example/flowable/
    FlowableApplication.java
    IdentityInitializer.java              # Seeds users, groups, memberships
    config/
      TimerConfig.java                    # Timer durations from application.yaml
    controller/
      LeaveRequestController.java         # Leave request + task APIs
      OrderController.java                # Order lifecycle APIs
    delegate/
      ValidateLeaveRequestDelegate.java   # Leave: validates request
      SendApprovalDelegate.java           # Leave: approved notification
      SendRejectionDelegate.java          # Leave: rejected notification
      SendReminderDelegate.java           # Leave: reminder timer
      AutoRejectDelegate.java             # Leave: deadline auto-reject
      ValidateOrderDelegate.java          # Order: validates order data
      ProcessPaymentDelegate.java         # Order: parallel branch - payment
      CheckInventoryDelegate.java         # Order: parallel branch - inventory
      ShipOrderDelegate.java              # Order: ships the order
      HandlePaymentFailureDelegate.java   # Order: payment failure
      HandleBackorderDelegate.java        # Order: out of stock
      ShippingReminderDelegate.java       # Order: shipping reminder timer
      EscalateShipmentDelegate.java       # Order: shipping deadline escalation
  resources/
    application.yaml
    processes/
      leave-request.bpmn20.xml            # Leave request BPMN
      order-process.bpmn20.xml            # Order lifecycle BPMN
```

## Postman Collection

Import `flowable-leave-request.postman_collection.json` into Postman. The collection contains 12 test folders organized by step:

- **Steps 4-6**: Leave request flows (approve, reject, default, timers)
- **Step 7**: Order lifecycle flows (happy path, payment failure, backorder)

Set the `baseUrl` variable to `http://localhost:8080` and run each folder's requests in order.

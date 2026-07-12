# Kafka Producer Setup & Testing Guide

This guide explains how to set up the Kafka cluster (KRaft mode), start the Spring Boot application, send a test message, and verify that the message is successfully published to Kafka.

---

# Scenario 1: Kafka Cluster is Already Configured

## Step 1: Start Controllers

```bash
./bin/kafka-server-start.sh ./config/controller1.properties
```

Open another terminal and run:

```bash
./bin/kafka-server-start.sh ./config/controller2.properties
```

---

## Step 2: Start Brokers

Open another terminal and run:

```bash
./bin/kafka-server-start.sh ./config/broker1.properties
```

Open another terminal and run:

```bash
./bin/kafka-server-start.sh ./config/broker2.properties
```

---

## Step 3: Create Kafka Topic

```bash
./bin/kafka-topics.sh \
--bootstrap-server localhost:9092 \
--create \
--topic order-events \
--partitions 3 \
--replication-factor 2
```

---

## Step 4: Start Spring Boot Application

Run the application from IntelliJ.

---

## Step 5: Send Test Request

**POST**

```
http://localhost:8080/orders
```

**Request Body**

```json
{
    "orderId": "O101",
    "customerId": "C201",
    "productId": "P1",
    "status": "HOLD",
    "quantity": 1,
    "amount": 20.5
}
```

---

## Step 6: Verify Topic Details

```bash
./bin/kafka-topics.sh \
--bootstrap-server localhost:9092 \
--describe \
--topic order-events
```

Example Output:

```
Topic: order-events

Partition:0  Leader:3  Replicas:3,4
Partition:1  Leader:4  Replicas:4,3
Partition:2  Leader:3  Replicas:3,4
```

The **Leader** column indicates which broker is currently the leader for each partition.

---

## Step 7: Consume Messages

```bash
./bin/kafka-console-consumer.sh \
--bootstrap-server localhost:9092 \
--topic order-events \
--from-beginning
```

If everything is configured correctly, you should see the JSON message sent from Postman.

---

# Scenario 2: Kafka Cluster is NOT Configured

If the Kafka cluster is not already configured, follow the steps below.

## Step 1: Create Configuration Files

Inside the **config** folder, create the following files.

---

### controller1.properties

```properties
process.roles=controller
node.id=1

controller.quorum.voters=1@localhost:9093,2@localhost:9193

listeners=CONTROLLER://localhost:9093
controller.listener.names=CONTROLLER

listener.security.protocol.map=CONTROLLER:PLAINTEXT

log.dirs=D:/kafka_2.13-4.2.0/data/controller-1-logs
```

---

### controller2.properties

```properties
process.roles=controller
node.id=2

controller.quorum.voters=1@localhost:9093,2@localhost:9193

listeners=CONTROLLER://localhost:9193
controller.listener.names=CONTROLLER

listener.security.protocol.map=CONTROLLER:PLAINTEXT

log.dirs=D:/kafka_2.13-4.2.0/data/controller-2-logs
```

---

### broker1.properties

```properties
process.roles=broker
node.id=3

controller.quorum.voters=1@localhost:9093,2@localhost:9193

listeners=BROKER://localhost:9092
advertised.listeners=BROKER://localhost:9092

inter.broker.listener.name=BROKER
controller.listener.names=CONTROLLER

listener.security.protocol.map=CONTROLLER:PLAINTEXT,BROKER:PLAINTEXT

log.dirs=D:/kafka_2.13-4.2.0/data/broker-1-logs

num.partitions=3

offsets.topic.replication.factor=2
transaction.state.log.replication.factor=2
transaction.state.log.min.isr=1
```

---

### broker2.properties

```properties
process.roles=broker
node.id=4

controller.quorum.voters=1@localhost:9093,2@localhost:9193

listeners=BROKER://localhost:9192
advertised.listeners=BROKER://localhost:9192

inter.broker.listener.name=BROKER
controller.listener.names=CONTROLLER

listener.security.protocol.map=CONTROLLER:PLAINTEXT,BROKER:PLAINTEXT

log.dirs=D:/kafka_2.13-4.2.0/data/broker-2-logs

num.partitions=3

offsets.topic.replication.factor=2
transaction.state.log.replication.factor=2
transaction.state.log.min.isr=1
```

---

## Step 2: Generate Cluster ID

Run:

```bash
./bin/kafka-storage.sh random-uuid
```

Example Output:

```
YrBP-sQ6T0ynkqPuk3r0mw
```

Copy the generated Cluster ID.

---

## Step 3: Format All Nodes

Replace `<CLUSTER_ID>` with the generated Cluster ID.

```bash
./bin/kafka-storage.sh format -t <CLUSTER_ID> -c ./config/controller1.properties
```

```bash
./bin/kafka-storage.sh format -t <CLUSTER_ID> -c ./config/controller2.properties
```

```bash
./bin/kafka-storage.sh format -t <CLUSTER_ID> -c ./config/broker1.properties
```

```bash
./bin/kafka-storage.sh format -t <CLUSTER_ID> -c ./config/broker2.properties
```

---

## Step 4: Start Controllers

```bash
./bin/kafka-server-start.sh ./config/controller1.properties
```

```bash
./bin/kafka-server-start.sh ./config/controller2.properties
```

---

## Step 5: Start Brokers

```bash
./bin/kafka-server-start.sh ./config/broker1.properties
```

```bash
./bin/kafka-server-start.sh ./config/broker2.properties
```

---

## Step 6: Create Kafka Topic

```bash
./bin/kafka-topics.sh \
--bootstrap-server localhost:9092 \
--create \
--topic order-events \
--partitions 3 \
--replication-factor 2
```

---

## Step 7: Start the Spring Boot Application

Run the application from IntelliJ.

---

## Step 8: Send Test Request

**POST**

```
http://localhost:8080/orders
```

**Request Body**

```json
{
    "orderId": "O101",
    "customerId": "C201",
    "productId": "P1",
    "status": "HOLD",
    "quantity": 1,
    "amount": 20.5
}
```

---

## Step 9: Check Partition Leaders

```bash
./bin/kafka-topics.sh \
--bootstrap-server localhost:9092 \
--describe \
--topic order-events
```

Example Output:

```
Partition:0  Leader:3
Partition:1  Leader:4
Partition:2  Leader:3
```

The **Leader** value indicates which broker currently owns the partition.

---

## Step 10: Consume Messages

```bash
./bin/kafka-console-consumer.sh \
--bootstrap-server localhost:9092 \
--topic order-events \
--from-beginning
```

If the setup is successful, you should see the JSON message sent from Postman.

---

# Troubleshooting

### Topic already exists

```bash
./bin/kafka-topics.sh \
--bootstrap-server localhost:9092 \
--list
```

---

### Delete Topic (if needed)

```bash
./bin/kafka-topics.sh \
--bootstrap-server localhost:9092 \
--delete \
--topic order-events
```

---

### Verify Brokers are Running

```bash
./bin/kafka-metadata-quorum.sh \
--bootstrap-server localhost:9092 \
describe --status
```

---

### Verify Topic Configuration

```bash
./bin/kafka-topics.sh \
--bootstrap-server localhost:9092 \
--describe \
--topic order-events
```

---

### Common Issues

| Issue | Solution |
|-------|----------|
| Broker fails to start | Ensure all nodes are formatted using the same Cluster ID. |
| Topic creation fails | Make sure both brokers are running. |
| Consumer shows no messages | Verify the Spring Boot application is running and the POST request completed successfully. |
| Connection refused | Check that ports 9092, 9192, 9093, and 9193 are free and Kafka is running. |
| No partition leader | Wait a few seconds after starting Kafka and run the describe command again. |
#!/bin/bash

echo "=============================================="
echo "  Starting Microservices App (Konsole Tabs)"
echo "=============================================="

PROJECT_ROOT="$(pwd)"

# =========================
# Scripts directory
# =========================
SCRIPTS_DIR="/tmp/microservices"
mkdir -p "$SCRIPTS_DIR"

EUREKA_SCRIPT="$SCRIPTS_DIR/run_eureka.sh"
KAFKA_SCRIPT="$SCRIPTS_DIR/run_kafka.sh"
CONFIG_SCRIPT="$SCRIPTS_DIR/run_config.sh"
LOGS_SCRIPT="$SCRIPTS_DIR/run_logs.sh"
GATEWAY_SCRIPT="$SCRIPTS_DIR/run_gateway.sh"
CHAT_SCRIPT="$SCRIPTS_DIR/run_chat.sh"
USER_SCRIPT="$SCRIPTS_DIR/run_user.sh"

# =========================
# Eureka Server
# =========================
cat <<EOF > "$EUREKA_SCRIPT"
#!/bin/bash
cd "$PROJECT_ROOT/eureka-service"
echo "Starting Eureka Server..."
./mvnw spring-boot:run
exec bash
EOF

# =========================
# Kafka Server
# =========================
cat <<EOF > "$KAFKA_SCRIPT"
#!/bin/bash
cd "$PROJECT_ROOT"
docker start kafka
exec bash
EOF

# =========================
# logs Server
# =========================
cat <<EOF > "$LOGS_SCRIPT"
#!/bin/bash
sleep 20
cd "$PROJECT_ROOT/log-service"
echo "Starting logs Server..."
./mvnw spring-boot:run
exec bash
EOF
# =========================
# Config Server
# =========================
cat <<EOF > "$CONFIG_SCRIPT"
#!/bin/bash
sleep 10
cd "$PROJECT_ROOT/config-service"
echo "Starting Config Server..."
./mvnw spring-boot:run
exec bash
EOF
# =========================
# API Gateway
# =========================
cat <<EOF > "$GATEWAY_SCRIPT"
#!/bin/bash
sleep 20
cd "$PROJECT_ROOT/api-service"
echo "Starting API Gateway..."
./mvnw spring-boot:run
exec bash
EOF

# =========================
# chat Service
# =========================
cat <<EOF > "$CHAT_SCRIPT"
#!/bin/bash
sleep 20
cd "$PROJECT_ROOT/chat-service"
echo "Starting chat Service..."
./mvnw spring-boot:run
exec bash
EOF

# =========================
# User Service
# =========================
cat <<EOF > "$USER_SCRIPT"
#!/bin/bash
sleep 20
cd "$PROJECT_ROOT/user-service"
echo "Starting User Service..."
./mvnw spring-boot:run
exec bash
EOF

# =========================
# Make executable
# =========================
chmod +x $SCRIPTS_DIR/*.sh

# =========================
# Konsole tabs config
# =========================
TABS_FILE="$SCRIPTS_DIR/tabs.conf"

cat <<EOF > "$TABS_FILE"
title: Eureka Server;; command: $EUREKA_SCRIPT
title: Kafka Server;; command: $KAFKA_SCRIPT
title: Config Server;; command: $CONFIG_SCRIPT
title: logs Server;; command: $LOGS_SCRIPT
title: API Gateway;; command: $GATEWAY_SCRIPT
title: chat Service;; command: $CHAT_SCRIPT
title: User Service;; command: $USER_SCRIPT
EOF

echo "Launching microservices..."

konsole --tabs-from-file "$TABS_FILE" &

echo "Done ✔"



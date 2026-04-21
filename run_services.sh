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

GATEWAY_SCRIPT="$SCRIPTS_DIR/run_gateway.sh"
CHAT_SCRIPT="$SCRIPTS_DIR/run_conversation.sh"
USER_SCRIPT="$SCRIPTS_DIR/run_user.sh"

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
# Conversation Service
# =========================
cat <<EOF > "$CHAT_SCRIPT"
#!/bin/bash
sleep 20
cd "$PROJECT_ROOT/chat-service"
echo "Starting Conversation Service..."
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
title: API Gateway;; command: $GATEWAY_SCRIPT
title: Conversation Service;; command: $CHAT_SCRIPT
title: User Service;; command: $USER_SCRIPT
EOF

echo "Launching microservices..."

konsole --tabs-from-file "$TABS_FILE" &

echo "Done ✔"



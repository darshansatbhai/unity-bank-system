#!/bin/sh
set -eu

# Dynamically bind Tomcat HTTP connector to cloud-injected PORT (default 8080)
TARGET_PORT="${PORT:-8080}"
sed -i "s/port=\"8080\"/port=\"${TARGET_PORT}\"/" /usr/local/tomcat/conf/server.xml

echo "[unity-start] Starting Tomcat 10.1 on port ${TARGET_PORT} (JDBC auto-bootstrap runs on startup)..."
exec catalina.sh run

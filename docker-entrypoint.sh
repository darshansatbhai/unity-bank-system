#!/bin/sh
set -eu

# 1. Dynamically bind Tomcat HTTP connector to cloud-injected PORT (default 8080)
TARGET_PORT="${PORT:-8080}"
sed -i "s/port=\"8080\"/port=\"${TARGET_PORT}\"/" /usr/local/tomcat/conf/server.xml

# 2. Resolve database connection settings (BANK_DB_* takes precedence, then Railway MYSQL*)
DB_HOST=""
DB_PORT="3306"
DB_NAME=""
DB_USER="${BANK_DB_USERNAME:-${MYSQLUSER:-}}"
DB_PASS="${BANK_DB_PASSWORD:-${MYSQLPASSWORD:-}}"

if [ -n "${BANK_DB_URL:-}" ]; then
    # Parse jdbc:mysql://host:port/dbname?...
    STRIPPED="${BANK_DB_URL#jdbc:mysql://}"
    HOSTPORT="${STRIPPED%%/*}"
    REST="${STRIPPED#*/}"
    DB_NAME="${REST%%\?*}"
    case "$HOSTPORT" in
        *:*)
            DB_HOST="${HOSTPORT%%:*}"
            DB_PORT="${HOSTPORT##*:}"
            ;;
        *)
            DB_HOST="$HOSTPORT"
            ;;
    esac
elif [ -n "${MYSQLHOST:-}" ]; then
    DB_HOST="$MYSQLHOST"
    DB_PORT="${MYSQLPORT:-3306}"
    DB_NAME="${MYSQLDATABASE:-railway}"
fi

# 3. Auto-bootstrap schema & 500-customer demo seed on first boot if database is empty
if [ -n "$DB_HOST" ] && [ -n "$DB_NAME" ] && [ -n "$DB_USER" ]; then
    echo "[unity-bootstrap] Checking database ${DB_HOST}:${DB_PORT}/${DB_NAME} ..."
    export MYSQL_PWD="$DB_PASS"
    SSL_FLAG="--skip-ssl-verify-server-cert"
    if echo "${BANK_DB_URL:-}" | grep -q 'useSSL=false'; then
        SSL_FLAG="--skip-ssl"
    fi

    READY=0
    for i in $(seq 1 15); do
        if mysql $SSL_FLAG -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" --default-character-set=utf8mb4 -N -s -e "SELECT 1" "$DB_NAME" >/dev/null 2>&1; then
            READY=1
            break
        fi
        echo "[unity-bootstrap] Waiting for MySQL ($i/15)..."
        sleep 2
    done

    if [ "$READY" -eq 1 ]; then
        HAS_USERS=$(mysql $SSL_FLAG -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" --default-character-set=utf8mb4 -N -s -e "SHOW TABLES LIKE 'users';" "$DB_NAME" 2>/dev/null || true)
        if [ -z "$HAS_USERS" ]; then
            echo "[unity-bootstrap] Empty database detected — importing Unity Bank schema & 500-customer seed..."
            for f in database.sql database_unity_upgrade.sql database_unity_seed_500.sql database_upi_prod_upgrade.sql; do
                echo "[unity-bootstrap] Applying $f ..."
                sed -E \
                    -e '/^[[:space:]]*CREATE DATABASE IF NOT EXISTS bank_management_system/d' \
                    -e '/^[[:space:]]*CHARACTER SET utf8mb4/d' \
                    -e '/^[[:space:]]*COLLATE utf8mb4_unicode_ci;/d' \
                    -e '/^[[:space:]]*USE bank_management_system;/d' \
                    "/opt/unity-sql/$f" \
                    | mysql $SSL_FLAG -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" --default-character-set=utf8mb4 "$DB_NAME"
            done
            echo "[unity-bootstrap] Database initialization COMPLETE (21 tables + 500 customers + UPI)."
        else
            echo "[unity-bootstrap] Database already initialized (table 'users' present) — skipping seed."
        fi
    else
        echo "[unity-bootstrap] WARNING: Could not connect to MySQL at ${DB_HOST}:${DB_PORT}/${DB_NAME}."
    fi
    unset MYSQL_PWD
else
    echo "[unity-bootstrap] WARNING: No database env vars set (add MySQL service + link MYSQL* or set BANK_DB_URL/USERNAME/PASSWORD)."
fi

echo "[unity-bootstrap] Starting Tomcat 10.1 on port ${TARGET_PORT} ..."
exec catalina.sh run

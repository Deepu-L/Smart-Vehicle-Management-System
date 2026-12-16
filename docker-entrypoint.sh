#!/bin/sh
set -e

PORT_TO_USE="${PORT:-${SERVER_PORT:-8081}}"
export SERVER_PORT="$PORT_TO_USE"

# 1. Explicit external JDBC URL (e.g., external MySQL or custom JDBC string)
if [ -n "$DB_URL" ]; then
    echo "Starting FleetPulse with configured DB_URL on port $SERVER_PORT..."

# 2. Render PostgreSQL DATABASE_URL (postgres://user:pass@host:port/db or postgresql://...)
elif [ -n "$DATABASE_URL" ]; then
    echo "Detected DATABASE_URL; configuring PostgreSQL datasource on port $SERVER_PORT..."
    CLEAN_URL="${DATABASE_URL#postgres://}"
    CLEAN_URL="${CLEAN_URL#postgresql://}"
    USER_PASS="${CLEAN_URL%%@*}"
    HOST_DB="${CLEAN_URL#*@}"
    export DB_USERNAME="${USER_PASS%%:*}"
    export DB_PASSWORD="${USER_PASS#*:}"
    export DB_URL="jdbc:postgresql://${HOST_DB}"
    export DB_DRIVER="org.postgresql.Driver"
    export HIBERNATE_DIALECT="org.hibernate.dialect.PostgreSQLDialect"

# 3. Zero-config Render / standalone container fallback (H2 in MySQL compatibility mode)
else
    echo "No external DB_URL or DATABASE_URL found; using embedded H2 (MySQL mode) on port $SERVER_PORT..."
    export DB_URL="jdbc:h2:file:/tmp/svms_db;MODE=MySQL;DB_CLOSE_DELAY=-1"
    export DB_USERNAME="sa"
    export DB_PASSWORD=""
    export DB_DRIVER="org.h2.Driver"
    export HIBERNATE_DIALECT="org.hibernate.dialect.H2Dialect"
fi

exec java $JAVA_OPTS -Dserver.port="$SERVER_PORT" -jar /app/app.jar

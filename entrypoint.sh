#!/bin/bash

app_env=${1:-development}

# Development environment commands
dev_commands() {
    echo "Running development environment commands..."
    ./mvnw spring-boot:run -pl book-app
}

# Production environment commands
prod_commands() {
    echo "Running production environment commands..."
    nohup java -jar book-app/target/book-app-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod > book-app.log 2>&1 &
    java -jar book-gateway/target/book-gateway-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
}

check_env() {
    if ! command -v java &> /dev/null
    then
        echo "Java could not be found, setting JAVA_HOME and PATH..."
        export JAVA_HOME=/opt/jdk-21.0.8/
        export PATH=$JAVA_HOME/bin:/opt/apache-maven-3.9.11/bin:$PATH
    fi
}

check_env

# prod_commands
# Check environment variables to determine the running environment
if [ "$app_env" = "production" ] || [ "$app_env" = "prod" ] ; then
    echo "Production environment detected"
    prod_commands
else
    echo "Development environment detected"
    dev_commands
fi

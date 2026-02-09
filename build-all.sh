#!/bin/bash
set -e


echo "=========================================="
echo "Building SOA Lab Project"
echo "=========================================="


# Build Service A
echo ""
echo "Building Service A..."
cd soa_service_a
./gradlew clean bootWar
cd ..


# Build Service B EJB
echo ""
echo "Building Service B EJB module..."
cd soa_service_b_ejb
./gradlew clean jar
cd ..


# Build Service B Web
echo ""
echo "Building Service B Web application..."
cd soa_service_b
./gradlew clean bootWar
cd ..


echo ""
echo "=========================================="
echo "Build completed successfully!"
echo "=========================================="
echo ""
echo "To start the application, run:"
echo "  docker-compose up -d"
echo ""
echo "To view logs:"
echo "  docker-compose logs -f"
echo ""
echo "To stop the application:"
echo "  docker-compose down"
echo ""





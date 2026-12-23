.PHONY: build test run-webmvc run-webflux docker-build up down logs clean

build:
	mvn -B package -DskipTests

test:
	mvn -B verify

run-webmvc:
	mvn -B -q install -DskipTests -pl core-service
	mvn -B -pl api-webmvc spring-boot:run

run-webflux:
	mvn -B -q install -DskipTests -pl core-service
	mvn -B -pl api-webflux spring-boot:run

docker-build:
	docker compose build

up:
	docker compose up --build -d

down:
	docker compose down

logs:
	docker compose logs -f

clean:
	mvn -B -q clean

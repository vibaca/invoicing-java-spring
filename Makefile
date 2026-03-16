.PHONY: help install up down build test test-unit test-integration test-acceptance test-db-create test-db-drop migrate migrate-test db-reset check reset quality verify

help: ## Show this help message
	@echo 'Usage: make [target]'
	@echo ''
	@echo 'Available targets:'
	@awk 'BEGIN {FS = ":.*?## "} /^[a-zA-Z_-]+:.*?## / {printf "  %-20s %s\n", $$1, $$2}' $(MAKEFILE_LIST)

install: ## Install dependencies
	docker-compose run --rm app mvn dependency:resolve

update: ## Update dependencies
	docker-compose run --rm app mvn versions:display-dependency-updates

up: ## Start all containers
	docker-compose up -d

down: ## Stop all containers
	docker-compose down

down-volumes: ## Stop containers and remove volumes
	docker-compose down -v

build: ## Build Docker images
	docker-compose build

test: test-unit test-integration test-acceptance ## Run all tests

test-unit: ## Run unit tests (no database)
	docker-compose run --rm app mvn test

test-integration: ## Run integration tests
	docker-compose run --rm app mvn verify

test-acceptance: ## Run Cucumber acceptance tests (creates test DB, runs tests, drops test DB)
	@$(MAKE) test-db-create && \
		(docker-compose run --rm \
			-e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/invoicing_test_db \
			-e SPRING_PROFILES_ACTIVE=test \
			app mvn test -Dtest=CucumberTest; \
		r=$$?; $(MAKE) test-db-drop; exit $$r)

test-db-create: ## Create test database (drop if exists, then create)
	@echo "Creating test database..."
	-docker-compose exec -T postgres psql -U invoicing_user -d postgres -c "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = 'invoicing_test_db' AND pid <> pg_backend_pid();" 2>/dev/null || true
	docker-compose exec -T postgres psql -U invoicing_user -d postgres -c "DROP DATABASE IF EXISTS invoicing_test_db;"
	docker-compose exec -T postgres psql -U invoicing_user -d postgres -c "CREATE DATABASE invoicing_test_db;"
	@echo "✓ Test database 'invoicing_test_db' created"

test-db-drop: ## Drop test database
	@echo "Dropping test database..."
	-docker-compose exec -T postgres psql -U invoicing_user -d postgres -c "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = 'invoicing_test_db' AND pid <> pg_backend_pid();" 2>/dev/null || true
	docker-compose exec -T postgres psql -U invoicing_user -d postgres -c "DROP DATABASE IF EXISTS invoicing_test_db;" 2>/dev/null || true
	@echo "✓ Test database 'invoicing_test_db' dropped"

migrate: ## Run database migrations (development DB)
	docker-compose run --rm app mvn flyway:migrate \
		-Dflyway.url=jdbc:postgresql://postgres:5432/invoicing_db \
		-Dflyway.user=invoicing_user \
		-Dflyway.password=invoicing_pass

db-reset: ## Reinitialize development database (terminate connections, drop, create, migrate)
	@echo "Reinitializing development database..."
	-docker-compose exec -T postgres psql -U invoicing_user -d postgres -c "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = 'invoicing_db' AND pid <> pg_backend_pid();" 2>/dev/null || true
	docker-compose exec -T postgres psql -U invoicing_user -d postgres -c "DROP DATABASE IF EXISTS invoicing_db;"
	docker-compose exec -T postgres psql -U invoicing_user -d postgres -c "CREATE DATABASE invoicing_db;"
	@echo "✓ Development database 'invoicing_db' recreated"
	$(MAKE) migrate
	@echo "✓ Migrations applied"

migrate-test: ## Run migrations on test database
	docker-compose run --rm app mvn flyway:migrate \
		-Dflyway.url=jdbc:postgresql://postgres:5432/invoicing_test_db \
		-Dflyway.user=invoicing_user \
		-Dflyway.password=invoicing_pass

migrate-info: ## Show migration status
	docker-compose run --rm app mvn flyway:info

clean: ## Clean build artifacts
	docker-compose run --rm app mvn clean
	rm -rf target/

checkstyle: ## Run Checkstyle
	docker-compose run --rm app mvn checkstyle:check

spotbugs: ## Run SpotBugs
	docker-compose run --rm app mvn clean compile spotbugs:check

coverage: ## Generate code coverage report
	docker-compose run --rm app mvn jacoco:report

quality: ## Run code quality checks (checkstyle, spotbugs, coverage)
	@$(MAKE) checkstyle
	@$(MAKE) spotbugs
	@$(MAKE) coverage

shell: ## Open application container shell
	docker-compose exec app sh

logs: ## Show container logs
	docker-compose logs -f

status: ## Show container status
	docker-compose ps

check: ## Check if services are running
	@echo "Checking containers..."
	@docker-compose ps
	@echo "\nChecking application..."
	@curl -s http://localhost:8081/actuator/health || echo "Application not responding"

setup: build migrate up ## Complete setup (build, migrate, start)

verify: ## Run full verification (quality first, then tests)
	@$(MAKE) quality
	@$(MAKE) test

reset: ## Complete reset - remove all containers, images, volumes and generated folders (⚠️  destructive operation)
	@echo "⚠️  WARNING: This will remove ALL containers, images, volumes, and generated folders"
	@echo "Press Ctrl+C to cancel, or wait 5 seconds to continue..."
	@sleep 5
	@echo ""
	@echo "🗑️  Stopping containers and removing volumes..."
	docker-compose down -v --rmi all 2>/dev/null || true
	@echo ""
	@echo "🗑️  Removing generated folders..."
	rm -rf target/ 2>/dev/null || true
	rm -rf .m2/ 2>/dev/null || true
	rm -rf build/ 2>/dev/null || true
	rm -rf dist/ 2>/dev/null || true
	rm -rf coverage/ 2>/dev/null || true
	rm -rf reports/ 2>/dev/null || true
	@echo ""
	@echo "✅ Reset complete! Run 'make setup' to rebuild everything from scratch"

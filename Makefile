.DEFAULT_GOAL := help
.RECIPEPREFIX := >

.PHONY: help up down restart status logs \
        tools-up tools-down \
        db-bootstrap db-migrate db-info \
        db-validate db-test db-backup db-restore

help:
> @echo "========================================"
> @echo " IPOFrame Developer Command Center"
> @echo "========================================"
> @echo ""
> @echo "Infrastructure:"
> @echo "  make up            Start infrastructure"
> @echo "  make down          Stop infrastructure"
> @echo "  make restart       Restart infrastructure"
> @echo "  make status        Container status"
> @echo "  make logs          View logs"
> @echo ""
> @echo "Administration:"
> @echo "  make tools-up      Start admin tools"
> @echo "  make tools-down    Stop admin tools"
> @echo ""
> @echo "Database:"
> @echo "  make db-bootstrap  Initialize database"
> @echo "  make db-migrate    Apply migrations"
> @echo "  make db-info       Migration status"
> @echo "  make db-validate   Validate migrations"
> @echo "  make db-test       Integration tests"
> @echo "  make db-backup     Create backup"
> @echo "  make db-restore BACKUP=/path/to/file.dump"

up:
> docker compose up -d

down:
> docker compose --profile tools down

restart:
> docker compose restart postgres redis rabbitmq

status:
> docker compose --profile tools ps

logs:
> docker compose logs -f

tools-up:
> docker compose --profile tools up -d pgadmin redis-commander

tools-down:
> docker compose --profile tools stop pgadmin redis-commander

db-bootstrap:
> bash infrastructure/database/bootstrap/01-bootstrap-ipo-core.sh

db-migrate:
> docker compose run --rm flyway migrate

db-info:
> docker compose run --rm flyway info

db-validate:
> docker compose run --rm flyway validate

db-test:
> bash infrastructure/database/scripts/test.sh

db-backup:
> bash infrastructure/database/scripts/backup.sh

db-restore:
> bash infrastructure/database/scripts/restore.sh "$(BACKUP)"

.PHONY: core-run core-build core-test core-health core-status

core-run:
>bash infrastructure/scripts/run-ipo-core-dev.sh

core-build:
>cd services/ipo-core-service && bash mvnw clean package -DskipTests

core-test:
>bash infrastructure/scripts/test-ipo-core.sh

core-health:
>curl -fsS http://127.0.0.1:8080/actuator/health | jq

core-status:
>curl -fsS http://127.0.0.1:8080/api/v1/reference/status | jq

.PHONY: ingestion-run ingestion-test ingestion-lint ingestion-health

ingestion-run:
>cd services/ingestion-service && uv run uvicorn app.main:app --host 127.0.0.1 --port 8002 --reload

ingestion-test:
>cd services/ingestion-service && uv run pytest -v

ingestion-lint:
>cd services/ingestion-service && uv run ruff check app tests

ingestion-health:
>curl -fsS http://127.0.0.1:8002/health | jq

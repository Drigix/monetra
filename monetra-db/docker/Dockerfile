# Local PostgreSQL for Monetra.
# Credentials are not baked into the image; they are passed at runtime from .env (see docker-compose.yml).
FROM postgres:18-alpine

# Optional SQL/shell scripts executed once, on the first start with an empty data volume
COPY init/ /docker-entrypoint-initdb.d/

EXPOSE 5432

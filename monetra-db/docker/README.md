# monetra-db

Local PostgreSQL for development.

```bash
cd monetra-db/docker
cp .env.example .env   # first time only, then set the password
docker compose up -d --build
```

Connection: `jdbc:postgresql://localhost:5432/monetra_db`, user and password from `.env`.

Stop: `docker compose down`. Remove data as well: `docker compose down -v`.

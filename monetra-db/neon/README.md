# Shared database on Neon

The server and the client still run locally; only PostgreSQL is hosted, so every computer sees the same data.
The scripts need Docker, not a local PostgreSQL installation.

1. In Neon create a project with **PostgreSQL 18** in a European region (e.g. Frankfurt).
2. In **Connect** turn connection pooling off and copy the values to `monetra-server/.env`
   (template: `monetra-server/.env.example`):

   ```properties
   DB_URL=jdbc:postgresql://<host>/<database>?sslmode=require
   DB_USERNAME=<user>
   DB_PASSWORD=<password>
   ```

   Keep the old local values commented out with `#` to be able to switch back.
3. Stop the server and make a fresh dump of the local database (container `monetra-db` must be running):

   ```powershell
   powershell -ExecutionPolicy Bypass -File monetra-db\neon\backup.ps1
   ```

4. Import the newest dump. The target database must be empty, so do this before the first server start:

   ```powershell
   powershell -ExecutionPolicy Bypass -File monetra-db\neon\import.ps1
   ```

5. Start the server. The Liquibase history is in the dump, so no change set runs again.
6. On the other computer only create the same `monetra-server/.env`. Move it in a password manager, not through git.

`.env` and `backups/*.dump` are ignored by git. A dump contains financial data and password hashes.

Both computers share one schema: a new Liquibase change set runs on the first computer that starts the server with it,
so pull the same code on the other one before starting it there.

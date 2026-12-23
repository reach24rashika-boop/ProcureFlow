# Deployment notes

## Container build

Build the Spring Boot artifact first, then build the same-origin frontend proxy:

```bash
cd backend
mvn --batch-mode clean package -DskipTests
cd ..
docker compose -f compose.production.yaml build
```

The runtime API image uses a non-root account. The browser container serves static assets and proxies `/api` to the private backend service. PostgreSQL has no published host port in the production compose file; its data is on a named volume. The web container binds to `127.0.0.1` by default.

## Required runtime values

Provide a deployment secret store or a locked-down environment file for `DATABASE_PASSWORD`, `APP_BOOTSTRAP_ADMIN_EMAIL`, and `APP_BOOTSTRAP_ADMIN_PASSWORD`. Choose a new unique password for the deployed environment. Never copy the developer `.env` into a deployment. The first admin is created only when both bootstrap values are set; remove them from the runtime after initial provisioning. Back up PostgreSQL and test restore before production use.

For external access, put a maintained TLS reverse proxy or managed load balancer in front of port 3000. Keep HTTPS enabled so the `Secure` session cookie is sent only over TLS. Restrict who can reach the proxy and database, use a managed database for a real production workload, and configure monitoring and restore drills. `compose.production.yaml` is a reproducible portfolio deployment example, not a replacement for those operational controls.

## SMTP notifications

Order emails are queued transactionally in `notification_outbox`. Delivery is disabled by default. To enable the worker, configure a trusted SMTP host, port, username, password, sender address, and set `PROCUREFLOW_OUTBOX_ENABLED=true`. The worker sends only the order number and a link instruction; it does not email pricing or line details. Failures retry with capped exponential delay and stop after eight attempts for operator review.

## Demo catalogue

Set `APP_DEMO_SEED=true` only in a disposable demo environment to add synthetic catalogue, vendor, request, approval, purchase order, and partial receipt examples. Demo actors use `.invalid` email addresses and random, undisclosed password hashes, so they cannot sign in with a known password. The seed is idempotent and false by default. Turn the flag off after the first seed run.


## Railway public demo

The repository-root `Dockerfile` builds the frontend and Spring Boot app into one non-root Java 25 container. Railway should build from the repository root with the Dockerfile builder and expose the detected port `8080`. The app serves the frontend and `/api` from the same HTTPS origin.

Use the existing Railway Postgres service with a separate `procureflow` schema, for example `jdbc:postgresql://<private-host>:<private-port>/<database>?currentSchema=procureflow`. Bind the username and password to Railway's Postgres variables. Set a new `APP_BOOTSTRAP_ADMIN_EMAIL` and `APP_BOOTSTRAP_ADMIN_PASSWORD` as Railway secrets, `APP_DEMO_SEED=true`, and `SESSION_COOKIE_SECURE=true`. Keep the admin password out of Git and rotate it after sharing the demo if needed. Synthetic vendor/request/order/receipt records are inserted by the demo seed; the demo-only actors have random inaccessible credentials.

The public demo runs on Railway's trial allowance and may stop when the allowance expires or is exhausted. It is for portfolio review, not production purchasing or real supplier data.

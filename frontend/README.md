# Digital Banking — Angular frontend

Angular 18 frontend for the **digital-banking-service** backend: JWT sign-in, an accounts table, a money-transfer form, payment history, and a GraphQL example call.

## Run it

1. Start the backend (`digital-banking-service`) on `http://localhost:8080`:
   ```bash
   mvn spring-boot:run
   ```
2. In this folder:
   ```bash
   npm install
   npm start      # ng serve
   ```
3. Open `http://localhost:4200` and sign in with **demo / demo123**.

The dev proxy (`proxy.conf.json`) forwards `/api` and `/graphql` to the backend, so no CORS configuration is needed.

## Build

```bash
npm run build    # outputs to dist/
```

## Tech
Angular 18 (standalone components), HttpClient, RxJS, FormsModule, TypeScript.

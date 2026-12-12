# Loan Application — Angular micro-frontend

Angular 18 micro-frontend for the **loan-credit-service** backend: a loan-application form that submits to the REST API and shows the automated decision (approve / refer / decline) with APR, estimated monthly payment, debt-to-income, and the reasons.

## Run it

1. Start the backend (`loan-credit-service`) on `http://localhost:8080`:
   ```bash
   mvn spring-boot:run
   ```
2. In this folder:
   ```bash
   npm install
   npm start      # ng serve
   ```
3. Open `http://localhost:4200`, fill in the form, and click **Get decision**.

The dev proxy (`proxy.conf.json`) forwards `/api` to the backend, so no CORS configuration is needed.

## Build

```bash
npm run build    # outputs to dist/
```

## Tech
Angular 18 (standalone components), HttpClient, RxJS, FormsModule, TypeScript.

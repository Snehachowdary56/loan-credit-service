export const environment = {
  production: false,
  // Empty base -> requests are relative and handled by the dev proxy (proxy.conf.json),
  // which forwards /api and /graphql to the backend on http://localhost:8080.
  apiBaseUrl: '',
};

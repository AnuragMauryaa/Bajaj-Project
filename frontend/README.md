# Mingled frontend

Angular 22 discovery UI styled with Bootstrap and Bootstrap Icons. See the [workspace README](../README.md) for full-stack setup and the Spring Boot service commands.

## Run locally

```powershell
npm install
npm start
```

The app runs at `http://localhost:4200` and uses the profile service on port `8081` and discovery service on port `8082`.

## Verify

```powershell
npm run build
npm test -- --watch=false
```

# FHIR Patient Service

A REST API for managing Patients and Organizations using the FHIR R4 standard. Built with Spring Boot and secured with JWT authentication.

## Features

- FHIR R4 compliant Patient and Organization resources
- JWT-based authentication with role support (READ/WRITE)
- PostgreSQL database with automatic schema management
- Docker and Kubernetes deployment support
- Health check endpoints

## Technology

- Java 21
- Spring Boot 4.0.3
- HAPI FHIR 7.6.2
- PostgreSQL 16
- Maven

## API Endpoints

### Authentication
- `POST /api/auth/token` - Generate JWT token
- `POST /api/auth/validate` - Validate token

### Patient
- `GET /fhir/r4/Patient` - List all patients (READ)
- `GET /fhir/r4/Patient/{id}` - Get patient by ID (READ)
- `GET /fhir/r4/Patient?family={name}` - Search by family name, min 3 characters (READ)
- `POST /fhir/r4/Patient` - Create patient (WRITE)
- `PUT /fhir/r4/Patient/{id}` - Update patient (WRITE)
- `DELETE /fhir/r4/Patient/{id}` - Delete patient (WRITE)

### Organization
- `GET /fhir/r4/Organization` - List all organizations (READ)
- `GET /fhir/r4/Organization/{id}` - Get organization by ID (READ)
- `POST /fhir/r4/Organization` - Create organization (WRITE)
- `PUT /fhir/r4/Organization/{id}` - Update organization (WRITE)
- `DELETE /fhir/r4/Organization/{id}` - Delete organization (WRITE)

### Health
- `GET /actuator/health` - Service health check (public)

## Getting Started

### Local Development

**Prerequisites:** Java 21, Maven, PostgreSQL

1. Start PostgreSQL:
```powershell
docker run -d --name postgres -e POSTGRES_DB=fhir_db -e POSTGRES_USER=fhir_user -e POSTGRES_PASSWORD=fhir_password -p 5432:5432 postgres:16-alpine
```

2. Run the application:
```powershell
mvn spring-boot:run
```

Access the API at http://localhost:8080

**Optional:** Set environment variables to override defaults:
```powershell
$env:DB_HOST="localhost"
$env:DB_USER="fhir_user"
$env:DB_PASSWORD="fhir_password"
$env:JWT_SECRET="your-secret-key"
$env:JWT_EXPIRATION="86400000"
```

### Docker

Start both the database and application:
```powershell
docker-compose up -d
```

Stop everything:
```powershell
docker-compose down
```

Access the API at http://localhost:8080

### Kubernetes

**Prerequisites:** Docker Desktop with Kubernetes enabled

1. Build or load the Docker image:
```powershell
docker build -t fhir-patient-service:1.0 .
```

Or load from tar:
```powershell
docker load -i fhir-patient-service-1.0.tar
```

2. Deploy to cluster:
```powershell
kubectl apply -f kubernetes-deployment.yaml
```

3. Check deployment:
```powershell
kubectl get pods
kubectl get services
```

Access the API at http://localhost:30080

**View logs:**
```powershell
kubectl logs -l app=fhir-service -f
```

**Remove deployment:**
```powershell
kubectl delete -f kubernetes-deployment.yaml
```

## Usage

### 1. Get an authentication token

```http
POST /api/auth/token HTTP/1.1
Content-Type: application/json

{
  "username": "admin",
  "password": "password",
  "role": "WRITE"
}
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "message": "Token generated successfully"
}
```

### 2. Create a patient

```http
POST /fhir/r4/Patient HTTP/1.1
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

{
  "resourceType": "Patient",
  "name": [{
    "family": "Smith",
    "given": ["John"]
  }],
  "gender": "male",
  "birthDate": "1990-05-15"
}
```

### 3. Search patients

```http
GET /fhir/r4/Patient?family=Smith HTTP/1.1
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

## Configuration

Environment variables:

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_HOST` | Database host | localhost |
| `DB_PORT` | Database port | 5432 |
| `DB_USER` | Database username | fhir_user |
| `DB_PASSWORD` | Database password | fhir_password |
| `JWT_SECRET` | JWT signing key (min 256 bits) | (default provided) |
| `JWT_EXPIRATION` | Token lifetime in milliseconds | 86400000 (24h) |

**Important:** Change `JWT_SECRET` for production deployments.

## Testing

Import `fhirtest-postman-collection.json` into Postman to test all endpoints.

## Development Notes

- The authentication endpoint accepts any username/password for demonstration. Implement proper user validation for production.
- Database tables are created automatically via Hibernate.
- Tokens expire after 24 hours by default.
- Family name search requires at least 3 characters.



# Example: Custom Header Configuration for Different API Gateways

## Kong API Gateway

```env
# Kong typically uses X-Kong-* headers
AUTH_HEADER_USER_ID=X-Kong-User-Id
AUTH_HEADER_USERNAME=X-Kong-Username
AUTH_HEADER_USER_EMAIL=X-Kong-Email
AUTH_HEADER_PERMISSIONS=X-Kong-Permissions
AUTH_HEADER_ROLES=X-Kong-Roles
```

## AWS API Gateway

```env
# AWS API Gateway uses X-Amzn-* headers
AUTH_HEADER_USER_ID=X-Amzn-User-Id
AUTH_HEADER_USERNAME=X-Amzn-Username
AUTH_HEADER_USER_EMAIL=X-Amzn-Email
AUTH_HEADER_PERMISSIONS=X-Amzn-Permissions
AUTH_HEADER_ROLES=X-Amzn-Roles
```

## Azure API Management

```env
# Azure APIM custom headers
AUTH_HEADER_USER_ID=X-Azure-User-Id
AUTH_HEADER_USERNAME=X-Azure-Username
AUTH_HEADER_USER_EMAIL=X-Azure-Email
AUTH_HEADER_PERMISSIONS=X-Azure-Permissions
AUTH_HEADER_ROLES=X-Azure-Roles
```

## Google Cloud Endpoints

```env
# Google Cloud custom headers
AUTH_HEADER_USER_ID=X-Endpoint-User-Id
AUTH_HEADER_USERNAME=X-Endpoint-Username
AUTH_HEADER_USER_EMAIL=X-Endpoint-Email
AUTH_HEADER_PERMISSIONS=X-Endpoint-Permissions
AUTH_HEADER_ROLES=X-Endpoint-Roles
```

## Nginx API Gateway

```env
# Nginx custom headers
AUTH_HEADER_USER_ID=X-Nginx-User-Id
AUTH_HEADER_USERNAME=X-Nginx-Username
AUTH_HEADER_USER_EMAIL=X-Nginx-Email
AUTH_HEADER_PERMISSIONS=X-Nginx-Permissions
AUTH_HEADER_ROLES=X-Nginx-Roles
```

## Custom Internal Gateway

```env
# Your custom gateway
AUTH_HEADER_USER_ID=X-Gateway-User-ID
AUTH_HEADER_USERNAME=X-Gateway-Username
AUTH_HEADER_USER_EMAIL=X-Gateway-Email
AUTH_HEADER_PERMISSIONS=X-Gateway-Permissions
AUTH_HEADER_ROLES=X-Gateway-Roles
```

## OAuth2 Proxy

```env
# OAuth2 Proxy headers
AUTH_HEADER_USER_ID=X-Forwarded-User-Id
AUTH_HEADER_USERNAME=X-Forwarded-User
AUTH_HEADER_USER_EMAIL=X-Forwarded-Email
AUTH_HEADER_PERMISSIONS=X-Forwarded-Permissions
AUTH_HEADER_ROLES=X-Forwarded-Groups
```

## Istio Service Mesh

```env
# Istio custom headers
AUTH_HEADER_USER_ID=X-Istio-User-Id
AUTH_HEADER_USERNAME=X-Istio-Username
AUTH_HEADER_USER_EMAIL=X-Istio-Email
AUTH_HEADER_PERMISSIONS=X-Istio-Permissions
AUTH_HEADER_ROLES=X-Istio-Roles
```

## Testing Different Configurations

### Test Kong Configuration

```bash
# Set Kong headers
export AUTH_HEADER_USER_ID=X-Kong-User-Id
export AUTH_HEADER_USERNAME=X-Kong-Username

# Restart app
mvn spring-boot:run

# Test
curl http://localhost:8080/api/demo/authenticated \
  -H "X-Kong-User-Id: 1" \
  -H "X-Kong-Username: john"
```

### Test AWS Configuration

```bash
# Set AWS headers
export AUTH_HEADER_USER_ID=X-Amzn-User-Id
export AUTH_HEADER_USERNAME=X-Amzn-Username

# Restart app
mvn spring-boot:run

# Test
curl http://localhost:8080/api/demo/authenticated \
  -H "X-Amzn-User-Id: 1" \
  -H "X-Amzn-Username: john"
```

## Quick Switch Between Configurations

Create separate .env files for each gateway:

### .env.kong
```env
AUTH_HEADER_USER_ID=X-Kong-User-Id
AUTH_HEADER_USERNAME=X-Kong-Username
AUTH_HEADER_USER_EMAIL=X-Kong-Email
AUTH_HEADER_PERMISSIONS=X-Kong-Permissions
AUTH_HEADER_ROLES=X-Kong-Roles
```

### .env.aws
```env
AUTH_HEADER_USER_ID=X-Amzn-User-Id
AUTH_HEADER_USERNAME=X-Amzn-Username
AUTH_HEADER_USER_EMAIL=X-Amzn-Email
AUTH_HEADER_PERMISSIONS=X-Amzn-Permissions
AUTH_HEADER_ROLES=X-Amzn-Roles
```

### Switch Configuration

```bash
# Use Kong config
cp .env.kong .env
mvn spring-boot:run

# Use AWS config
cp .env.aws .env
mvn spring-boot:run
```

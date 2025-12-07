# Multi-Strategy Authentication Architecture

## System Overview

```mermaid
graph TB
    Client[Client Application]
    Filter[MultiStrategyAuthenticationFilter]
    Strategy1[HeaderPermissionStrategy<br/>Priority: 50]
    Strategy2[TokenAuthenticationStrategy<br/>Priority: 100]
    SecurityContext[Spring SecurityContext]
    Controller[Controller]
    
    Client -->|HTTP Request| Filter
    Filter -->|Sort by Priority| Strategy1
    Filter -->|Sort by Priority| Strategy2
    
    Strategy1 -->|canAuthenticate?| Filter
    Strategy2 -->|canAuthenticate?| Filter
    
    Strategy1 -->|authenticate| SecurityContext
    Strategy2 -->|authenticate| SecurityContext
    
    SecurityContext -->|Authorized| Controller
    Controller -->|Response| Client
    
    style Strategy1 fill:#90EE90
    style Strategy2 fill:#87CEEB
    style Filter fill:#FFD700
    style SecurityContext fill:#FFA07A
```

## Authentication Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant F as Filter
    participant S1 as HeaderStrategy
    participant S2 as TokenStrategy
    participant SC as SecurityContext
    participant Ctrl as Controller
    
    C->>F: HTTP Request
    F->>F: Sort strategies by priority
    
    F->>S1: canAuthenticate(request)?
    alt Has X-User-Id header
        S1-->>F: true
        F->>S1: authenticate(request)
        S1->>S1: Parse headers
        S1->>S1: Create UserAuthenticationDetails
        S1->>S1: Create authorities
        S1-->>F: Authentication object
        F->>SC: Set authentication
        F->>Ctrl: Continue request
        Ctrl-->>C: Response
    else No X-User-Id header
        S1-->>F: false
        F->>S2: canAuthenticate(request)?
        alt Has Authorization: Bearer header
            S2-->>F: true
            F->>S2: authenticate(request)
            S2->>S2: Extract token
            S2->>S2: Validate & parse token
            S2->>S2: Create UserAuthenticationDetails
            S2->>S2: Create authorities
            S2-->>F: Authentication object
            F->>SC: Set authentication
            F->>Ctrl: Continue request
            Ctrl-->>C: Response
        else No Bearer token
            S2-->>F: false
            F->>Ctrl: Continue without auth
            Ctrl-->>C: 401 Unauthorized
        end
    end
```

## Header Authentication Strategy

```mermaid
graph LR
    Request[HTTP Request]
    Check{Has<br/>X-User-Id?}
    Extract[Extract Headers]
    Parse[Parse Values]
    Create[Create UserDetails]
    Auth[Create Authentication]
    
    Request --> Check
    Check -->|Yes| Extract
    Check -->|No| Return[Return false]
    Extract --> Parse
    Parse --> Create
    Create --> Auth
    
    subgraph "Headers"
        H1[X-User-Id]
        H2[X-User-Name]
        H3[X-User-Email]
        H4[X-User-Permissions]
        H5[X-User-Roles]
    end
    
    Extract -.-> H1
    Extract -.-> H2
    Extract -.-> H3
    Extract -.-> H4
    Extract -.-> H5
    
    style Check fill:#FFD700
    style Create fill:#90EE90
```

## Token Authentication Strategy

```mermaid
graph LR
    Request[HTTP Request]
    Check{Has<br/>Authorization<br/>Bearer?}
    Extract[Extract Token]
    Validate{Token<br/>Format?}
    JWT[Parse JWT]
    Simple[Parse Simple Token]
    Create[Create UserDetails]
    Auth[Create Authentication]
    
    Request --> Check
    Check -->|Yes| Extract
    Check -->|No| Return[Return false]
    Extract --> Validate
    Validate -->|JWT| JWT
    Validate -->|Simple| Simple
    JWT --> Create
    Simple --> Create
    Create --> Auth
    
    style Check fill:#FFD700
    style Validate fill:#FFA07A
    style Create fill:#90EE90
```

## Authorization Flow

```mermaid
graph TB
    Request[Authenticated Request]
    Controller{Controller<br/>Endpoint}
    PreAuth{@PreAuthorize<br/>Check}
    HasRole{hasRole?}
    HasAuth{hasAuthority?}
    Execute[Execute Method]
    Response[Return Response]
    Forbidden[403 Forbidden]
    
    Request --> Controller
    Controller --> PreAuth
    PreAuth --> HasRole
    PreAuth --> HasAuth
    
    HasRole -->|Yes| Execute
    HasRole -->|No| Forbidden
    HasAuth -->|Yes| Execute
    HasAuth -->|No| Forbidden
    
    Execute --> Response
    
    style PreAuth fill:#FFD700
    style Execute fill:#90EE90
    style Forbidden fill:#FF6B6B
```

## Component Relationships

```mermaid
classDiagram
    class AuthenticationStrategy {
        <<interface>>
        +canAuthenticate(request) boolean
        +authenticate(request) Authentication
        +getPriority() int
        +getStrategyName() String
    }
    
    class HeaderPermissionStrategy {
        -HEADER_USER_ID String
        -HEADER_USERNAME String
        -HEADER_PERMISSIONS String
        +canAuthenticate(request) boolean
        +authenticate(request) Authentication
        +getPriority() int
    }
    
    class TokenAuthenticationStrategy {
        -AUTHORIZATION_HEADER String
        -BEARER_PREFIX String
        +canAuthenticate(request) boolean
        +authenticate(request) Authentication
        +validateAndParseToken(token) UserDetails
    }
    
    class MultiStrategyAuthenticationFilter {
        -List~AuthenticationStrategy~ strategies
        +doFilterInternal(request, response, chain)
        +shouldNotFilter(request) boolean
    }
    
    class UserAuthenticationDetails {
        +Long userId
        +String username
        +String email
        +Set~String~ permissions
        +Set~String~ roles
        +boolean active
    }
    
    class SecurityConfig {
        -MultiStrategyAuthenticationFilter filter
        +securityFilterChain(http) SecurityFilterChain
        +passwordEncoder() PasswordEncoder
    }
    
    AuthenticationStrategy <|.. HeaderPermissionStrategy
    AuthenticationStrategy <|.. TokenAuthenticationStrategy
    MultiStrategyAuthenticationFilter o-- AuthenticationStrategy
    HeaderPermissionStrategy ..> UserAuthenticationDetails : creates
    TokenAuthenticationStrategy ..> UserAuthenticationDetails : creates
    SecurityConfig --> MultiStrategyAuthenticationFilter : uses
```

## Data Flow

```mermaid
graph LR
    subgraph "Client"
        C1[Headers/Token]
    end
    
    subgraph "Filter Layer"
        F1[MultiStrategyFilter]
    end
    
    subgraph "Strategy Layer"
        S1[HeaderStrategy]
        S2[TokenStrategy]
    end
    
    subgraph "Security Layer"
        SC[SecurityContext]
        Auth[Authentication]
    end
    
    subgraph "Application Layer"
        Ctrl[Controller]
        Service[Service]
    end
    
    C1 --> F1
    F1 --> S1
    F1 --> S2
    S1 --> Auth
    S2 --> Auth
    Auth --> SC
    SC --> Ctrl
    Ctrl --> Service
    
    style F1 fill:#FFD700
    style SC fill:#FFA07A
    style Ctrl fill:#90EE90
```

## Permission & Role Mapping

```mermaid
graph TB
    subgraph "Input"
        P[Permissions: READ,WRITE]
        R[Roles: USER,ADMIN]
    end
    
    subgraph "Processing"
        Map[Authority Mapper]
    end
    
    subgraph "Spring Security Authorities"
        A1[PERMISSION_READ]
        A2[PERMISSION_WRITE]
        A3[ROLE_USER]
        A4[ROLE_ADMIN]
    end
    
    subgraph "Authorization"
        Check1[@PreAuthorize hasAuthority]
        Check2[@PreAuthorize hasRole]
    end
    
    P --> Map
    R --> Map
    Map --> A1
    Map --> A2
    Map --> A3
    Map --> A4
    
    A1 --> Check1
    A2 --> Check1
    A3 --> Check2
    A4 --> Check2
    
    style Map fill:#FFD700
    style Check1 fill:#90EE90
    style Check2 fill:#87CEEB
```

## Error Handling Flow

```mermaid
graph TB
    Request[Request]
    Auth{Authentication<br/>Success?}
    Authz{Authorization<br/>Success?}
    Success[200 OK]
    Unauthorized[401 Unauthorized]
    Forbidden[403 Forbidden]
    Error[500 Internal Error]
    
    Request --> Auth
    Auth -->|Yes| Authz
    Auth -->|No| Unauthorized
    Auth -->|Exception| Error
    
    Authz -->|Yes| Success
    Authz -->|No| Forbidden
    
    style Success fill:#90EE90
    style Unauthorized fill:#FFD700
    style Forbidden fill:#FFA07A
    style Error fill:#FF6B6B
```

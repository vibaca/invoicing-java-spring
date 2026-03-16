# 🏗️ Estructura Visual: Controller-Per-Use-Case

## Antes vs Después

### ❌ ANTES: Controller Monolítico

```
┌─────────────────────────────────────────────────┐
│          InvoiceController.java                 │
│  (246 líneas, 7 handlers, múltiples try-catch) │
├─────────────────────────────────────────────────┤
│  - createInvoiceCommandHandler                  │
│  - getInvoiceQueryHandler                       │
│  - getInvoiceListQueryHandler                   │
│  - addInvoiceItemCommandHandler                 │
│  - updateInvoiceItemQuantityCommandHandler      │
│  - removeInvoiceItemCommandHandler              │
│  - issueInvoiceCommandHandler                   │
│                                                  │
│  ❌ 7 dependencias                              │
│  ❌ 7 razones para cambiar (viola SRP)         │
│  ❌ Try-catch repetitivo en cada método        │
│  ❌ Tests complejos con múltiples mocks        │
└─────────────────────────────────────────────────┘
```

### ✅ DESPUÉS: Controllers por Caso de Uso

```
┌──────────────────────────────────────────────────────────────────┐
│                    GlobalExceptionHandler                        │
│            (Manejo centralizado con @RestControllerAdvice)       │
└──────────────────────────────────────────────────────────────────┘
                                ↓ (intercepta errores)
┌──────────────────────────────────────────────────────────────────┐
│                         Controllers                               │
├──────────────────────────────────────────────────────────────────┤
│                                                                   │
│  ┌─────────────────────────┐  ┌────────────────────────┐        │
│  │ CreateInvoiceController │  │ GetInvoiceController   │        │
│  │  • 1 handler            │  │  • 1 handler           │        │
│  │  • POST /invoices       │  │  • GET /invoices/{id}  │        │
│  │  • ~30 líneas           │  │  • ~35 líneas          │        │
│  └─────────────────────────┘  └────────────────────────┘        │
│                                                                   │
│  ┌─────────────────────────┐  ┌────────────────────────┐        │
│  │GetInvoiceListController │  │AddInvoiceItemController│        │
│  │  • 1 handler            │  │  • 1 handler           │        │
│  │  • GET /invoices        │  │  • POST /invoices/{id}/│        │
│  │  • ~30 líneas           │  │    items               │        │
│  └─────────────────────────┘  └────────────────────────┘        │
│                                                                   │
│  ┌──────────────────────────┐ ┌─────────────────────────┐       │
│  │UpdateItemQuantity...     │ │RemoveInvoiceItem...     │       │
│  │Controller                │ │Controller               │       │
│  │  • 1 handler             │ │  • 1 handler            │       │
│  │  • PATCH /invoices/{id}/ │ │  • DELETE /invoices/    │       │
│  │    items/{idx}           │ │    {id}/items/{idx}     │       │
│  └──────────────────────────┘ └─────────────────────────┘       │
│                                                                   │
│  ┌─────────────────────────┐                                     │
│  │ IssueInvoiceController  │                                     │
│  │  • 1 handler            │                                     │
│  │  • POST /invoices/{id}/ │                                     │
│  │    issue                │                                     │
│  └─────────────────────────┘                                     │
│                                                                   │
│  ✅ 1 dependencia por controller                                │
│  ✅ 1 responsabilidad por controller (SRP)                      │
│  ✅ Sin try-catch (manejo centralizado)                         │
│  ✅ Tests simples con 1 mock                                    │
└──────────────────────────────────────────────────────────────────┘
```

## Comparación de Complejidad

### Metrics

| Métrica | Antes (Monolítico) | Después (Por Caso de Uso) |
|---------|-------------------|---------------------------|
| Líneas por archivo | 246 | ~25-35 por controller |
| Dependencias por clase | 7 handlers | 1 handler |
| Bloques try-catch | 7 (uno por método) | 0 (manejo global) |
| Responsabilidades | 7 (viola SRP) | 1 (cumple SRP) |
| Mocks en tests | 7 | 1 |
| Facilidad de cambio | Baja | Alta |
| Riesgo de merge conflicts | Alto | Bajo |

## Beneficios Visualizados

### 🎯 Cohesión y Acoplamiento

```
ANTES:                          DESPUÉS:
┌──────────────┐                ┌────────┐ ┌────────┐ ┌────────┐
│              │                │ Ctrl 1 │ │ Ctrl 2 │ │ Ctrl 3 │
│   Un Gran    │                │   ↓    │ │   ↓    │ │   ↓    │
│  Controller  │                │ Hdlr 1 │ │ Hdlr 2 │ │ Hdlr 3 │
│      ↓       │                └────────┘ └────────┘ └────────┘
│ 7 Handlers   │                ✅ Alta cohesión    ✅ Bajo acoplamiento
└──────────────┘
❌ Baja cohesión    ❌ Alto acoplamiento
```

## Resumen Visual

```
                    Controller-Per-Use-Case Pattern
    
    ┌─────────────────────────────────────────────────────────┐
    │                   SOLID Principles                      │
    ├─────────────────────────────────────────────────────────┤
    │ ✅ Single Responsibility - 1 controller = 1 use case   │
    │ ✅ Open/Closed - Fácil extender sin modificar          │
    │ ✅ Liskov Substitution - Controllers intercambiables   │
    │ ✅ Interface Segregation - Interfaces pequeñas         │
    │ ✅ Dependency Inversion - Depende de abstracciones    │
    └─────────────────────────────────────────────────────────┘
                              ↓
    ┌─────────────────────────────────────────────────────────┐
    │                  Beneficios Prácticos                   │
    ├─────────────────────────────────────────────────────────┤
    │ 📦 Más modular y mantenible                            │
    │ 🧪 Tests más simples y enfocados                       │
    │ 👥 Menos conflictos en git                             │
    │ 🔒 Seguridad granular por endpoint                     │
    │ 🚀 Listo para microservicios                           │
    │ 📖 Código más fácil de leer y entender                │
    └─────────────────────────────────────────────────────────┘
```

---

**Este es el patrón recomendado para proyectos con:**
- ✅ DDD + CQRS + Arquitectura Hexagonal
- ✅ Múltiples casos de uso
- ✅ Equipos colaborativos
- ✅ Requisitos de escalabilidad

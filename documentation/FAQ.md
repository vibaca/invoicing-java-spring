# ❓ FAQ - Controller-Per-Use-Case Pattern

## Preguntas Frecuentes sobre la Refactorización

### 1. ¿Por qué separar en controllers individuales?

**R:** Para seguir el **Single Responsibility Principle (SRP)**. Cada controller tiene:
- Una sola razón para cambiar
- Una sola dependencia (un handler)
- Una sola responsabilidad (un caso de uso)

Esto hace el código más mantenible, testeable y escalable.

---

### 2. ¿Los endpoints de la API cambiaron?

**R:** **No, absolutamente ningún cambio en los endpoints**. Solo cambió la estructura interna:

```
POST   /api/invoices                           ✅ Mismo endpoint
GET    /api/invoices                           ✅ Mismo endpoint
GET    /api/invoices/{id}                      ✅ Mismo endpoint
POST   /api/invoices/{id}/items                ✅ Mismo endpoint
PATCH  /api/invoices/{id}/items/{itemIndex}    ✅ Mismo endpoint
DELETE /api/invoices/{id}/items/{itemIndex}    ✅ Mismo endpoint
POST   /api/invoices/{id}/issue                ✅ Mismo endpoint
```

Los clientes de la API no notan ninguna diferencia.

---

### 3. ¿Los tests existentes siguen funcionando?

**R:** **Sí**, especialmente los tests de integración y Cucumber. Los tests unitarios de controllers pueden necesitar ajustes menores para apuntar a los nuevos nombres de clases, pero la lógica permanece igual.

```bash
# Verifica que todo funcione
make test
```

---

### 4. ¿No es mucho código repetitivo tener 7 controllers?

**R:** Sí, hay un poco más de boilerplate, pero:
- **Cada controller es más simple** (~25-35 líneas vs 246 líneas)
- **No hay try-catch blocks** (manejo centralizado)
- **Solo 1 dependencia** por controller
- **Beneficios superan el costo** en mantenibilidad y escalabilidad

Además, el código repetitivo es mínimo gracias a `GlobalExceptionHandler`.

---

### 19. ¿Hay ejemplos de empresas que usan este patrón?

**R:** **Sí, muchas**:
- Microservicios de Amazon (AWS)
- Netflix (arquitectura de microservicios)
- Uber (separación por casos de uso)
- Airbnb (controllers granulares)

Es un patrón común en **arquitecturas modernas y escalables**.

---

**¿Dónde puedo aprender más?**

**R:** Consulta:
- [REFACTORING_SUMMARY.md](REFACTORING_SUMMARY.md) - Resumen completo
- [VISUAL_ARCHITECTURE.md](VISUAL_ARCHITECTURE.md) - Diagramas visuales
- [EXAMPLES.md](EXAMPLES.md) - Ejemplos de uso
- [ARCHITECTURE.md](ARCHITECTURE.md) - Arquitectura completa

---

## 💡 Tips Adicionales

### Nomenclatura
- Usa verbos para controllers: `CreateXxx`, `GetXxx`, `UpdateXxx`
- Sé específico: `UpdateInvoiceItemQuantityController` mejor que `UpdateController`
- Mantén consistencia con los comandos/queries

### Testing
- Un archivo de test por controller
- Nombra los tests claramente: `CreateInvoiceControllerTest`
- Usa mocks para handlers, pero considera integration tests end-to-end

---

**¿Más preguntas?** Consulta la documentación o revisa el código de los controllers implementados.

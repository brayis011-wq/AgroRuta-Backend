# 7. Referencias

## Normas y guías de ingeniería de software

1. ISO/IEC/IEEE 29148:2018. *Systems and software engineering — Life cycle processes — Requirements engineering.* (Formato de RF y RNF.)
2. ISO/IEC 25010:2023. *Systems and software Quality Requirements and Evaluation (SQuaRE) — Product quality model.* (Clasificación de los RNF.)
3. IEEE Std 830-1998. *Recommended Practice for Software Requirements Specifications.* (Antecedente de la 29148.)
4. Object Management Group. *Unified Modeling Language (UML) 2.5.1*, 2017. https://www.omg.org/spec/UML/ (Casos de uso, estados, secuencia.)
5. Cockburn, A. *Writing Effective Use Cases.* Addison-Wesley, 2000. (Plantilla de especificación de casos de uso.)
6. Cockburn, A. *Hexagonal Architecture (Ports and Adapters)*, 2005. https://alistair.cockburn.us/hexagonal-architecture/
7. Martin, R. C. *Clean Architecture.* Prentice Hall, 2017. (Dependencias hacia el dominio, SOLID.)
8. Evans, E. *Domain-Driven Design.* Addison-Wesley, 2003. (Entidades con reglas, lenguaje del dominio en español.)
9. Wiggins, A. *The Twelve-Factor App.* https://12factor.net/ (Configuración por entorno, procesos sin estado.)
10. Fowler, M. *Refactoring*, 2.ª ed. Addison-Wesley, 2018. (Código muerto, nombres, extracción de métodos.)

## Seguridad

11. OWASP Foundation. *OWASP Top 10:2021.* https://owasp.org/Top10/
12. OWASP Foundation. *Application Security Verification Standard (ASVS) 4.0.3.* https://owasp.org/www-project-application-security-verification-standard/
13. OWASP Cheat Sheet Series: *JSON Web Token for Java*, *Session Management*, *Logging*, *Password Storage*. https://cheatsheetseries.owasp.org/
14. GitHub Docs. *Security hardening for GitHub Actions* (uso de secretos y permisos del `GITHUB_TOKEN`). https://docs.github.com/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions
15. IETF RFC 6238. *TOTP: Time-Based One-Time Password Algorithm.* (Verificación en dos pasos.)
16. IETF RFC 7519. *JSON Web Token (JWT).*
17. IETF RFC 8030 y RFC 8292. *Generic Event Delivery Using HTTP Push* y *VAPID.* (Notificaciones push.)

## Accesibilidad, web y PWA

18. W3C. *Web Content Accessibility Guidelines (WCAG) 2.2.* https://www.w3.org/TR/WCAG22/
19. W3C. *ARIA Authoring Practices Guide — Dialog (Modal) y Combobox patterns.* https://www.w3.org/WAI/ARIA/apg/
20. MDN Web Docs. *Progressive web apps*, *Service Worker API*, *IndexedDB API*, *Content Security Policy.* https://developer.mozilla.org/
21. angular-eslint. *Template accessibility rules.* https://github.com/angular-eslint/angular-eslint

## Documentación de las tecnologías

22. Spring Boot Reference Documentation 4.0. https://docs.spring.io/spring-boot/
23. Spring Security Reference. https://docs.spring.io/spring-security/reference/
24. Spring Data JPA Reference (métodos derivados, `In`, `@Query`). https://docs.spring.io/spring-data/jpa/reference/
25. Hibernate ORM User Guide — *Fetching* (`default_batch_fetch_size`, problema N+1). https://hibernate.org/orm/documentation/
26. Flyway Documentation. https://documentation.red-gate.com/flyway
27. Angular Documentation (standalone, signals, `OnPush`, lazy loading). https://angular.dev/
28. Testcontainers for Java. https://java.testcontainers.org/
29. ArchUnit User Guide. https://www.archunit.org/userguide/html/000_Index.html
30. Playwright Documentation. https://playwright.dev/
31. Mermaid (diagramas de este directorio). https://mermaid.js.org/

## Datos y servicios externos

32. DANE. *Sistema de Información de Precios y Abastecimiento del Sector Agropecuario (SIPSA).* https://www.dane.gov.co/
33. OpenWeather. *Current weather and 5 day / 3 hour forecast API.* https://openweathermap.org/api
34. Google. *Gemini API.* https://ai.google.dev/
35. Google. *Gmail API — Sending email.* https://developers.google.com/gmail/api
36. OpenStreetMap Nominatim y Leaflet. https://nominatim.org/ · https://leafletjs.com/
37. Cloudflare Workers, Render y TiDB Cloud — documentación de despliegue de cada proveedor.

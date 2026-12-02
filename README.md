# AquaGest - Poseidón Splash Resort (Spring Boot MVC + Thymeleaf)

## Requisitos
- JDK 17 o superior
- MySQL 8 corriendo en `localhost:3306` (usuario `root`, sin contraseña por defecto)
- STS / Eclipse / VS Code con Extension Pack for Java + Spring Boot Extension Pack (o Maven por consola)

## Cómo correrlo
1. Inicia MySQL (XAMPP, MySQL Workbench o servicio de Windows).
2. Ajusta usuario/clave en `src/main/resources/application.properties` si tu MySQL los tiene.
   La base `aquagest_db` se crea sola; las tablas y los datos de prueba también.
3. Ejecuta `AquagestApplication.java` (Run As > Spring Boot App) o por consola: `mvn spring-boot:run`
4. Abre http://localhost:8081

## Usuarios de prueba
admin@poseidon.com / Admin123* · taquilla@poseidon.com / Taquilla123* · operador@poseidon.com / Operador123* · pos@poseidon.com / Pos123* · visitante@poseidon.com / Visitante123*

## Correo (recuperar contraseña)
No dejes la contraseña de Gmail escrita en `application.properties`. Usa variables de entorno
(`SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD`) o un archivo local fuera del repositorio.

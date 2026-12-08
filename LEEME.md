# ISWZ2202 · Estrategia de pruebas (Ejercicios A, B y C)

Autor: Alexander López · Docente: Diego Salazar · UDLA

## Requisitos
- JDK 21
- Maven 3.9 o superior (o el wrapper de tu IDE)
- Docker Desktop encendido (solo para la prueba de Postgres con Testcontainers)

## Un solo comando (resultado: 60/60 pruebas en verde, PIT 29/29)
```bash
mvn verify
```
Ese comando ejecuta, en orden:

| Fase | Plugin | Qué corre |
|---|---|---|
| `test` | Surefire | Ejercicio A (unitarias + Mockito), Ejercicio B en H2 (`@DataJpaTest`), Ejercicio C consumidor (Pact + WireMock). Genera `target/pacts/checkout-service-payments-service.json` |
| `integration-test` | Failsafe | Ejercicio B en Postgres con Testcontainers y verificación del contrato Pact en el proveedor |
| `verify` | PIT | Mutation testing de `ec.udla.pruebas.commission`; el build falla si queda algún mutante vivo |

En Windows también puedes hacer doble clic en `ejecutar-pruebas.bat`: busca el JDK 21 y Maven, ejecuta `mvn verify`, reintenta si una descarga se corta y guarda la salida en `resultado-mvn-verify.txt`.

`pit-inicial.bat` ejecuta PIT solo con la suite inicial (`CommissionServiceTest`) para ver los mutantes que sobreviven antes de agregar las pruebas de límites. Su informe queda en `target/pit-inicial/index.html` (21/29, 72 %).

## Dónde ver los resultados
- Pruebas unitarias: `target/surefire-reports/`
- Pruebas de integración: `target/failsafe-reports/`
- Informe de PIT: `target/pit-reports/index.html`
- Contrato Pact: `target/pacts/checkout-service-payments-service.json`

## Comandos sueltos
```bash
mvn test                                   # solo unitarias + H2 + consumidor Pact/WireMock
mvn verify -Dpg.image=postgres:16          # usar otra imagen de Postgres
mvn test-compile org.pitest:pitest-maven:mutationCoverage   # solo PIT
```

## Estructura
```
src/main/java/ec/udla/pruebas/
  commission/     CommissionService (tramos 2 %, 3,5 %, 5 %, 7 %; redondeo HALF_UP)
  transactions/   Transaction + TransactionRepository (Between, periodo semiabierto, suma)
  payments/       PaymentClient (consumidor) y PaymentController (proveedor de demostración)
src/test/java/ec/udla/pruebas/
  commission/     CommissionServiceTest, CommissionServiceBoundaryTest
  transactions/   TransactionRepositoryContract, ...H2Test, ...PostgresIT
  payments/       PaymentAuthorizationPactTest, PaymentClientWireMockTest, PaymentsProviderPactIT
```

## Capturas
La carpeta `capturas/` contiene la salida de `mvn verify` y los informes de PIT inicial y final.

## Declaración del uso de IA
Se usó Claude (Anthropic), modelo Claude Opus 5.5, para generar el código, las pruebas, el `pom.xml`, los scripts `.bat` y este LEEME; para diagnosticar los fallos de cada ejecución a partir de los registros; y para redactar los borradores del informe y la presentación. Por criterio propio, el estudiante decidió hacer la tarea individualmente, ejecutar el proyecto en su equipo con Docker Desktop para probar contra un Postgres real, ejecutar y comprobar cada corrida y pedir la corrida inicial de PIT para analizar los mutantes vivos con datos reales.

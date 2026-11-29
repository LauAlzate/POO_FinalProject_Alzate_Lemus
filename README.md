# Gym Membership Management System

Proyecto final de Programación Orientada a Objetos. 

Repositorio: `POO_FinalProject_Alzate_Lemus`

## Integrantes

| Nombre completo | Código estudiantil | 
|-----------------|--------------------|
| Laura Sofía Alzate Salazar | 75287
| Nicolás Lemus Mora | 73648

## Descripción general

Sistema de consola para el personal de un gimnasio. Permite:

- Registrar, consultar, editar y desactivar **miembros** y **entrenadores**.
- Crear **planes de membresía** con precio, duración y condiciones de acceso.
- **Vender** membresías (alta), **renovarlas**, registrar **pagos** (efectivo, tarjeta o transferencia), **anular** pagos y **cancelar** membresías.
- **Verificar la vigencia** de un miembro y registrar su **ingreso** (check-in). Cada intento queda guardado en el historial de accesos, sea concedido o negado, con el motivo.
- **Asignar entrenadores** a miembros con plan Premium respetando el cupo máximo de clientes de cada entrenador.
- Generar **reportes por período** (ingresos por plan, pagos de un miembro) y otros reportes (clientes por entrenador, membresías por estado, deudores) y **exportarlos a CSV**.


## Instrucciones para ejecutar

1. Abrir en VS Code la carpeta que **contiene** la carpeta `src` (no la carpeta `src` en sí ni una carpeta superior). Si VS Code pregunta, elegir "Trust" para salir del modo restringido.
2. Abrir `src/ui/Main.java` y pulsar **Run** 


### Archivos que crea el programa

| Archivo | Cuándo se crea |
|---------|----------------|
| `gym.dat` | Al elegir "8. Save data" o "0. Save and exit". Se crea en la carpeta desde la que se ejecuta el programa. Para volver a los datos de ejemplo basta con borrarlo. |
| `exports/*.csv` | Al responder `y` a "Export to CSV?" después de ver un reporte. |


## Ejemplo de entrada/salida

Sesión real con los datos de ejemplo, ejecutada el 2026-11-29 (las fechas de los datos de ejemplo se calculan a partir del día en que se ejecuta, así que cambian). Lo que escribe el usuario aparece después de cada `Option:` o pregunta. Se omiten las repeticiones de los menús.

**1. Listar miembros**

```
No saved data. Loading example data.

========== PowerFit Gym - Staff menu (2026-11-29) ==========
...
Option: 1

--- MEMBERS ---
...
Option: 2
[Member] M001 | Doc: 1012345678 | Carlos Ramirez | carlos@mail.com | ACTIVE | Registered: 2026-09-30
[Member] M002 | Doc: 1023456789 | Ana Torres | ana@mail.com | ACTIVE | Registered: 2026-09-30
[Member] M003 | Doc: 1034567890 | Luis Gomez | luis@mail.com | ACTIVE | Registered: 2026-09-30
[Member] M004 | Doc: 1045678901 | Maria Lopez | maria@mail.com | ACTIVE | Registered: 2026-09-30
[Member] M005 | Doc: 1090123456 | Valentina Ruiz | valentina@mail.com | ACTIVE | Registered: 2026-09-30
```


**2. Control de acceso (negado y concedido)**

```
--- ACCESS CONTROL ---
Option: 1
Member id or document: M001
Use the current date and time? (y/n): y
ACCESS DENIED: Membership MS001 expired on 2026-11-23

Option: 1
Member id or document: M002
Use the current date and time? (y/n): n
Date (yyyy-MM-dd): 2026-12-01
Hour (0-23): 7
ACCESS GRANTED: OK - Premium Monthly until 2026-12-08
```



## Diagrama de clases

Diagrama del paquete `domain` y su relación con `ui` y `data`. GitHub lo dibuja automáticamente.

```mermaid
classDiagram
    direction TB

    class Person {
        <<abstract>>
        -String id
        -String documentId
        -String firstName
        -String lastName
        -String email
        -boolean active
        +getFullName() String
        +setEmail(String email)
        +isActive() boolean
        +deactivate()
        +activate()
        +getRole() String
        +describe() String
    }

    class Member {
        -LocalDate registrationDate
        -ArrayList~Membership~ memberships
        +addMembership(Membership ms)
        +getActiveMembership(LocalDate date) Membership
        +hasActiveMembership(LocalDate date) boolean
        +getLastMembership() Membership
        +getRole() String
        +describe() String
    }

    class Trainer {
        -int maxClients
        +setMaxClients(int max, int currentClients)
        +canAcceptClient(int currentClients) boolean
        +getRole() String
    }

    class MembershipPlan {
        <<abstract>>
        -String code
        -String name
        -int durationDays
        -double basePrice
        -boolean active
        +setName(String name)
        +setBasePrice(double price)
        +deactivate()
        +calculatePrice()* double
        +allowsAccessAt(LocalDateTime time)* boolean
        +includesTrainer() boolean
        +getType()* String
        +describe() String
    }

    class BasicPlan {
        +int OPEN_HOUR = 6$
        +int CLOSE_HOUR = 22$
        +calculatePrice() double
        +allowsAccessAt(LocalDateTime time) boolean
        +getType() String
    }

    class PremiumPlan {
        -double trainerFee
        +setTrainerFee(double fee)
        +calculatePrice() double
        +allowsAccessAt(LocalDateTime time) boolean
        +includesTrainer() boolean
        +getType() String
    }

    class Membership {
        -String id
        -LocalDate startDate
        -LocalDate endDate
        -double priceAtPurchase
        -MembershipStatus status
        -ArrayList~Payment~ payments
        +addPayment(Payment p)
        +getAmountPaid() double
        +getBalance() double
        +isPaid() boolean
        +isActiveOn(LocalDate date) boolean
        +daysRemaining(LocalDate date) long
        +cancel()
        +updateStatus(LocalDate today)
    }

    class Payment {
        -String id
        -double amount
        -LocalDate date
        -PaymentMethod method
        -PaymentStatus status
        +isValid() boolean
        +voidPayment()
    }

    class AccessRecord {
        -String id
        -LocalDateTime dateTime
        -boolean granted
        -String reason
    }

    class TrainerAssignment {
        -LocalDate startDate
        -LocalDate endDate
        +isActive() boolean
        +end(LocalDate date)
    }

    class Gym {
        -String name
        -ArrayList~Member~ members
        -ArrayList~Trainer~ trainers
        -ArrayList~MembershipPlan~ plans
        -ArrayList~AccessRecord~ accessLog
        -ArrayList~TrainerAssignment~ assignments
        -int paymentSeq
        +registerMember(Member m)
        +findMemberById(String id) Member
        +removeOrDeactivateMember(String id) boolean
        +registerTrainer(Trainer t)
        +findTrainerById(String id) Trainer
        +removeOrDeactivateTrainer(String id) boolean
        +addPlan(MembershipPlan p)
        +findPlanByCode(String code) MembershipPlan
        +isPlanInUse(MembershipPlan p) boolean
        +removeOrDeactivatePlan(String code) boolean
        +sellMembership(String memberId, String planCode, LocalDate start) Membership
        +getRenewalStartDate(String memberId, LocalDate today) LocalDate
        +findMembership(String id) Membership
        +getAllMemberships() ArrayList~Membership~
        +registerPayment(String membershipId, double amount, PaymentMethod method) Payment
        +voidPayment(String paymentId, String reason)
        +checkIn(String memberId, LocalDateTime time) AccessRecord
        +getAccessRecords(Member m) ArrayList~AccessRecord~
        +assignTrainer(String memberId, String trainerId, LocalDate date) TrainerAssignment
        +endTrainerAssignment(String memberId, LocalDate date)
        +getActiveAssignment(Member m) TrainerAssignment
        +getActiveClientsCount(Trainer t) int
        +getClientsOf(Trainer t) ArrayList~Member~
    }

    class Report {
        -String title
        -String[] headers
        -ArrayList~String[]~ rows
        +addRow(String[] row)
        +isEmpty() boolean
    }

    class ReportGenerator {
        +incomeByPlan(Gym gym, LocalDate from, LocalDate to) Report
        +expiringMemberships(Gym gym, int days, LocalDate today) Report
        +clientsByTrainer(Gym gym) Report
        +debtorMembers(Gym gym) Report
        +paymentsOfMember(Member m, LocalDate from, LocalDate to) Report
        +membershipsByStatus(Gym gym, MembershipStatus status) Report
    }

    class MembershipStatus {
        <<enumeration>>
        PENDING_PAYMENT
        ACTIVE
        EXPIRED
        CANCELLED
    }

    class PaymentMethod {
        <<enumeration>>
        CASH
        CARD
        TRANSFER
    }

    class PaymentStatus {
        <<enumeration>>
        VALID
        VOIDED
    }

    class Main {
        +main(String[] args)$
    }
    class ConsoleMenu {
        -Gym gym
        +start()
    }
    class ConsoleInput {
        -Scanner scanner
        +readText(String prompt) String
        +readInt(String prompt, int min, int max) int
        +readDouble(String prompt, double min) double
        +readDate(String prompt) LocalDate
        +confirm(String prompt) boolean
    }
    class GymDataStore {
        -String filePath
        +exists() boolean
        +save(Gym gym)
        +load() Gym
    }
    class CsvExporter {
        +export(Report report, String path)
    }
    class SampleData {
        +create()$ Gym
    }

    Person <|-- Member
    Person <|-- Trainer
    MembershipPlan <|-- BasicPlan
    MembershipPlan <|-- PremiumPlan

    Gym "1" *-- "*" Member : members
    Gym "1" *-- "*" Trainer : trainers
    Gym "1" *-- "*" MembershipPlan : plans
    Gym "1" *-- "*" AccessRecord : accessLog
    Gym "1" *-- "*" TrainerAssignment : assignments

    Member "1" *-- "*" Membership : memberships
    Membership "*" --> "1" MembershipPlan : plan
    Membership "1" *-- "*" Payment : payments
    Membership --> MembershipStatus
    Payment --> PaymentMethod
    Payment --> PaymentStatus
    AccessRecord "*" --> "1" Member : member
    TrainerAssignment "*" --> "1" Member : member
    TrainerAssignment "*" --> "1" Trainer : trainer

    ReportGenerator ..> Gym : reads
    ReportGenerator ..> Report : creates

    Main ..> ConsoleMenu
    ConsoleMenu --> Gym
    ConsoleMenu --> ConsoleInput
    ConsoleMenu --> ReportGenerator
    ConsoleMenu --> GymDataStore
    ConsoleMenu --> CsvExporter
    GymDataStore ..> Gym : serializes
    CsvExporter ..> Report : exports
    SampleData ..> Gym : creates
```

Notas del diagrama:

- `*--` es composición (la parte vive dentro del todo y se guarda con él en `gym.dat`), `-->` es asociación, `..>` es dependencia (la clase usa a la otra sin guardarla como atributo) y `<|--` es herencia.
- Los métodos marcados con `*` son abstractos y los marcados con `$` son estáticos.
- Todas las clases del dominio, excepto `ReportGenerator`, implementan `Serializable` para poder guardarse con `ObjectOutputStream`.
- Por legibilidad se omiten los getters simples (`getId()`, `getName()`, etc.) y los constructores.



## Persistencia y CSV

- **Serialización:** `GymDataStore.save()` escribe el objeto `Gym` completo (con todas sus listas) en `gym.dat` con `ObjectOutputStream`; `load()` lo lee con `ObjectInputStream`. Al iniciar, si `gym.dat` existe se cargan esos datos; si no, se usan los de `SampleData`. Los datos se guardan con la opción 8 y al salir con la opción 0.
- **CSV:** cualquier reporte (`Report`) puede exportarse con `CsvExporter.export()`. La primera fila son los encabezados, se usa coma como separador y los valores que contienen coma o comillas se escriben entre comillas. Los archivos quedan en la carpeta `exports/`.

# HotelHub

Java 17 console application for Part C. The application keeps bookings, room status, cleaning tasks, and the audit log in memory. Email and SMS appear in the console.

## Where to start reading

1. Read `DateRange.java` to see how the two dates are stored and how overlaps are detected.
2. Read `ConsoleMenu.create()` to see how a receptionist enters a booking.
3. Follow `CreateBookingCommand.execute()` into `BookingService.create()`. That method checks availability, asks for the price, and builds the booking.
4. Read `Main.java` to see where the application creates and connects its services.

The application uses regular classes, constructors, interfaces, and ordinary loops. Fixed room statuses and membership names use `static final` constants, and their constructors validate the supplied values. Each application class and interface has its own source file. `BookingBuilder.java` builds bookings and `BookingListener.java` declares the Observer interface. `BigDecimal`, `LocalDate`, and `Clock` support the assignment's money and date rules.

`AcceptanceScenarios.java` contains the sample inputs and expected outputs from Appendix A. Each scenario creates its own data, so running the suite does not alter bookings created from the console.

## Run in Eclipse

1. Import the unpacked `HotelHub` folder as an existing project if it has a separate workspace. Use a JDK compatible with Java 17.
2. If your Eclipse workspace already has a `HotelHub` project, review your local changes before replacing its source tree with this version. The class layout has changed, so import this folder in a separate workspace if you want to compare the versions.
3. Run `src/hotelhub/Main.java` as a Java Application. The run configuration's working directory should be the project root containing `rooms.txt`.
4. Choose **4 Acceptance scenarios** to compare the actual and expected results for all 24 scenarios from Appendix A. Scenario data is isolated from the interactive session.

## Run in Windows PowerShell

From the project root, using a JDK that provides `javac`:

```powershell
$javaFiles = @(Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object FullName)
javac --release 17 -d bin $javaFiles
if ($LASTEXITCODE -eq 0) { java -cp bin hotelhub.Main }
```

To run the same scenarios directly after compilation:

```powershell
java -cp bin hotelhub.Main --acceptance
```

Default provider is PayFast. To start with GlobalPay, put the quoted JVM option before the main class:

```powershell
java "-Dhotelhub.provider=GlobalPay" -cp bin hotelhub.Main
```

The Manager menu also changes the active provider and pricing policy. A refund always uses the original provider.

## Code and design patterns

| Feature | Source |
|---|---|
| Model and room charges | `model/Booking.java`, `model/Guest.java`, `model/Room.java`, `model/DateRange.java`, `model/Email.java`, `model/Money.java` |
| Factory Method | `model/RoomFactory.java`, `model/RoomLoader.java`, and the concrete room factories |
| Builder | `model/BookingBuilder.java` |
| Strategy | `pricing/PricingPolicy.java`, `pricing/RefundPolicy.java` |
| Decorator | `pricing/PriceCalculator.java`, `pricing/ExtraBedDecorator.java`, `pricing/AirportPickupDecorator.java`, `pricing/LateCheckoutDecorator.java` |
| Adapter | `payment/PayFastAdapter.java`, `payment/GlobalPayAdapter.java` |
| State | `model/BookingState.java` |
| Observer | `service/BookingEvents.java`, `service/BookingListener.java`, `service/Housekeeping.java` |
| Command | `service/Command.java`, `service/CommandHistory.java` |
| Repositories and reporting | `model/BookingRepository.java`, `model/RoomRepository.java`, and `service/ReportService.java` |
| Application and UI | `Main.java`, `ui/ConsoleMenu.java`, `ui/AcceptanceScenarios.java` |

## Reporting conventions

Occupancy counts reserved nights falling within the requested month. Pending bookings reserve dates. Cancelled bookings and no-shows release their dates. Capacity counts all configured rooms, as in the assignment formula. Revenue uses the check-in month of a qualifying booking and deducts refunds in the month they were issued. The console exports a text file for the requested month.

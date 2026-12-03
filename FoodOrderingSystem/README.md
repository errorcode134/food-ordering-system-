# Food Ordering System — Final Project (Assignment 5)

**Student:** [YOUR NAME]
**Registration No:** [YOUR REG NO]
**Course:** Software Design & Analysis

A desktop food ordering application written in Java. For the final assignment the
Assignment 4 console program was refactored using the SOLID principles and the
console menu was replaced with a Java Swing GUI (JDK only, no external libraries).

## Packages and classes

| Package | Classes | Purpose |
|---|---|---|
| `model` | `User` (abstract), `Customer`, `Chef`, `DeliveryRider`, `Administrator`, `MenuItem`, `Cart`, `Order`, `Payment`, `PromoCode`, `Report` | Entity classes: data with getters/setters, inheritance, composition |
| `interfaces` | `StatusUpdatable`, `PaymentProcessor`, `Refundable` | Small focused interfaces |
| `service` | `MenuService`, `OrderService`, `OnlinePaymentProcessor`, `CashOnDeliveryProcessor`, `WalletPaymentProcessor` | Business logic: menu storage, checkout, orders, payment processing |
| `ui` | `MainFrame`, `HomePanel`, `MenuOrderPanel`, `OrdersPanel` | Swing screens only — they collect input and show results |
| `app` | `Main` | Entry point: builds the services, preloads sample data, starts the GUI |

## How to run the GUI

You need a JDK (version 8 or higher). From the `FoodOrderingSystem` folder:

```bash
javac -d out $(find src -name "*.java")
java -cp out app.Main
```

Or open the `src` folder as a project in Eclipse/IntelliJ and run `app.Main`.

The window has three tabs:

1. **Home** — welcome screen and the preloaded system users (roles shown through runtime polymorphism).
2. **Menu & Order** — search the menu, add items to the cart (with quantity), apply a promo code
   (`SAVE10` = 10% off, `STUDENT20` = 20% off), enter a delivery address, choose a payment
   method (Online / COD / Wallet) and place the order.
3. **Orders** — table of all orders (3 sample orders are preloaded), track an order by ID,
   cancel an order, and view sales statistics.

## SOLID summary

| Principle | Applied | What changed |
|---|---|---|
| SRP | Yes | The Assignment 4 `OrderManagementController` did everything (menu storage, orders, checkout, payments, searching, statistics, printing). It was split into `MenuService`, `OrderService` and the payment processor classes. `Cart.displayCart()` and the processing methods inside `Payment` were also removed — entities now hold data only. |
| OCP | Yes | Checkout no longer has an if/else on the payment method name. It calls the `PaymentProcessor` interface, and the new `WalletPaymentProcessor` was added without modifying any existing class. |
| LSP | No | Not needed: every `User` subclass (Customer, Chef, DeliveryRider, Administrator) already substitutes for `User` safely — none of them weakens the parent contract, throws unexpected exceptions or refuses an inherited operation, so there was no violation to fix. |
| ISP | Yes | Payment capability was split into two small interfaces: `PaymentProcessor` (every method) and `Refundable` (only Online and Wallet implement it). Cash on Delivery is not forced to implement a refund it cannot perform. |
| DIP | Yes | `OrderService` depends on the `PaymentProcessor` interface and receives it through its constructor (dependency injection in `app.Main`). `Order` also receives its `Payment` from the caller instead of deciding internally how payment works. |

## Screenshots

![Home screen](screenshots/gui-home.png)
*Home screen — preloaded users with roles from runtime polymorphism.*

![Menu and Order screen](screenshots/gui-menu-order.png)
*Menu & Order screen — menu table, cart and checkout form.*

![Orders screen](screenshots/gui-orders.png)
*Orders screen — all orders with track and cancel.*

## Notes

- Data is stored in memory (arrays). The menu (8 items), 4 users and 3 sample orders are preloaded.
- Input is validated in the GUI (empty address, empty cart, non-numeric or zero quantity,
  unknown order ID) and errors are shown with `JOptionPane`.

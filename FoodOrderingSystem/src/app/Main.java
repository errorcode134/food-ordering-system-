package app;

import javax.swing.SwingUtilities;
import model.Administrator;
import model.Chef;
import model.Customer;
import model.DeliveryRider;
import model.User;
import service.MenuService;
import service.OnlinePaymentProcessor;
import service.OrderService;
import ui.MainFrame;

// Entry point: builds the services (with the payment processor INJECTED into
// OrderService through its constructor - DIP), preloads the sample data and
// starts the Swing GUI. There is no console menu any more.
public class Main {
    public static void main(String[] args) {
        MenuService menuService = new MenuService();

        // Constructor injection: OrderService depends on the PaymentProcessor
        // interface; the concrete processor is chosen here, not inside it.
        OrderService orderService = new OrderService(new OnlinePaymentProcessor());
        orderService.preloadSampleOrders();

        // Sample users - stored as the abstract type so getRole() shows
        // runtime polymorphism on the Home screen.
        User[] users = {
            new Customer("C01", "Demo Customer", "customer@email.com", "03000000000", "Peshawar", 10),
            new Chef("CH01", "Ali", "chef@email.com", "03001111111", "KITCHEN-1"),
            new DeliveryRider("DR01", "Ahmed", "rider@email.com", "03002222222", "ABC-123"),
            new Administrator("AD01", "Admin", "admin@email.com", "03003333333", "Management")
        };

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MainFrame(menuService, orderService, users).setVisible(true);
            }
        });
    }
}

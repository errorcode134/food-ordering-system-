package service;

import model.MenuItem;

// SRP: in Assignment 4 the single OrderManagementController stored the menu,
// stored the orders, ran checkout, processed payments, searched and printed.
// This class now has ONE job: looking after the menu.
public class MenuService {
    private MenuItem[] menu;
    private int menuCount;

    public MenuService() {
        menu = new MenuItem[50];
        menuCount = 0;
        // Preloaded sample menu items so the system is never empty.
        addMenuItem(new MenuItem("M01", "Zinger Burger", 450, "Fast Food"));
        addMenuItem(new MenuItem("M02", "Chicken Pizza", 1200, "Pizza"));
        addMenuItem(new MenuItem("M03", "Fries", 250, "Sides"));
        addMenuItem(new MenuItem("M04", "Cold Drink", 100, "Drinks"));
        addMenuItem(new MenuItem("M05", "Chicken Biryani", 350, "Desi"));
        addMenuItem(new MenuItem("M06", "Club Sandwich", 400, "Fast Food"));
        addMenuItem(new MenuItem("M07", "Chocolate Shake", 300, "Drinks"));
        addMenuItem(new MenuItem("M08", "Loaded Fries", 450, "Sides"));
    }

    public boolean addMenuItem(MenuItem item) {
        if (item != null && menuCount < menu.length) {
            menu[menuCount] = item;
            menuCount++;
            return true;
        }
        return false;
    }

    public MenuItem[] getMenu() { return menu; }
    public int getMenuCount() { return menuCount; }

    // Menu choices in the GUI are numbered from 1, like the old console menu.
    public MenuItem findMenuItem(int choice) {
        if (choice >= 1 && choice <= menuCount) return menu[choice - 1];
        return null;
    }

    public MenuItem findById(String itemID) {
        for (int i = 0; i < menuCount; i++) {
            if (menu[i].getItemID().equalsIgnoreCase(itemID)) return menu[i];
        }
        return null;
    }

    public MenuItem[] searchMenu(String keyword) {
        MenuItem[] found = new MenuItem[menuCount];
        int index = 0;
        for (int i = 0; i < menuCount; i++) {
            if (menu[i].getItemName().toLowerCase().contains(keyword.toLowerCase())
                    || menu[i].getCategory().toLowerCase().contains(keyword.toLowerCase())) {
                found[index] = menu[i];
                index++;
            }
        }
        MenuItem[] result = new MenuItem[index];
        for (int i = 0; i < index; i++) result[i] = found[i];
        return result;
    }

    public int countAvailable() {
        int count = 0;
        for (int i = 0; i < menuCount; i++) {
            if (menu[i].checkAvailability()) count++;
        }
        return count;
    }
}

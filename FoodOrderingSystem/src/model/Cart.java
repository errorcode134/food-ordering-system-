package model;

// SRP: in Assignment 4 the Cart stored items, calculated the total AND printed
// the cart to the console (displayCart). Printing/display now belongs to the
// GUI classes; the Cart only stores items and calculates the total.
public class Cart {
    private String cartID;
    private MenuItem[] items; // composition: a Cart has MenuItems (array)
    private int itemCount;

    public Cart(String cartID) {
        this.cartID = cartID;
        items = new MenuItem[20];
        itemCount = 0;
    }

    public String getCartID() { return cartID; }
    public void setCartID(String cartID) { this.cartID = cartID; }
    public int getItemCount() { return itemCount; }
    public MenuItem[] getItems() { return items; }

    // Returns true when the item was actually added (GUI shows the message).
    public boolean addItem(MenuItem item) {
        if (item != null && item.checkAvailability() && itemCount < items.length) {
            items[itemCount] = item;
            itemCount++;
            return true;
        }
        return false;
    }

    // Method overloading: add the same item several times.
    public int addItem(MenuItem item, int quantity) {
        int added = 0;
        if (quantity > 0) {
            for (int i = 0; i < quantity; i++) {
                if (addItem(item)) added++;
                else break;
            }
        }
        return added;
    }

    public void removeItem(MenuItem item) {
        for (int i = 0; i < itemCount; i++) {
            if (items[i] == item) {
                for (int j = i; j < itemCount - 1; j++) items[j] = items[j + 1];
                items[itemCount - 1] = null;
                itemCount--;
                return;
            }
        }
    }

    public double calculateTotal() {
        double total = 0;
        for (int i = 0; i < itemCount; i++) total = total + items[i].getPrice();
        return total;
    }

    public void clear() {
        for (int i = 0; i < itemCount; i++) items[i] = null;
        itemCount = 0;
    }
}

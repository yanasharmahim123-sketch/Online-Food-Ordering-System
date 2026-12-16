import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;
import java.util.Stack;

class MenuItem {
    private final int id;
    private final String name;
    private final String category;
    private final double price;
    private final double rating;

    public MenuItem(int id, String name, String category, double price, double rating) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.rating = rating;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public double getRating() { return rating; }

    @Override
    public String toString() {
        return String.format("%-4d %-18s %-12s Rs.%-7.0f %.1f", id, name, category, price, rating);
    }
}

class CartItem {
    private final MenuItem item;
    private final int quantity;

    public CartItem(MenuItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public MenuItem getItem() { return item; }
    public int getQuantity() { return quantity; }
    public double getSubtotal() { return item.getPrice() * quantity; }

    @Override
    public String toString() {
        return String.format("%s x%d = Rs.%.0f", item.getName(), quantity, getSubtotal());
    }
}


/** Cart: ArrayList of items + Stack for Undo (LIFO). */
class Cart {
    private final ArrayList<CartItem> items = new ArrayList<>();
    private final Stack<CartItem> undoStack = new Stack<>();

    public void addItem(MenuItem m, int qty) {
        CartItem ci = new CartItem(m, qty);
        items.add(ci);
        undoStack.push(ci); // remember for Undo
    }

    /** Removes the most recent addition. Returns it, or null if nothing to undo. */
    public CartItem undoLast() {
        if (undoStack.isEmpty()) {
            return null;
        }
        CartItem last = undoStack.pop();
        items.remove(last);
        return last;
    }

    public double getTotal() {
        double total = 0;
        for (CartItem ci : items) {
            total += ci.getSubtotal();
        }
        return total;
    }

    public boolean isEmpty() { return items.isEmpty(); }

    public ArrayList<CartItem> getItems() { return items; }

    public void clear() {
        items.clear();
        undoStack.clear();
    }
}


class Order {
    private final int orderId;
    private final String customerName;
    private final ArrayList<CartItem> items;
    private final double total;
    private String status;

    public Order(int orderId, String customerName, ArrayList<CartItem> cartItems, double total) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.items = new ArrayList<>(cartItems); // snapshot so clearing the cart doesn't affect the order
        this.total = total;
        this.status = "PLACED";
    }

    public int getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public ArrayList<CartItem> getItems() { return items; }
    public double getTotal() { return total; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("#%d - %s - Rs.%.0f [%s]", orderId, customerName, total, status);
    }
}


/** Insertion Sort: O(n^2) worst case, O(n) best case. Stable. */
class SortUtil {

    /** Price: low to high. */
    public static void sortByPrice(ArrayList<MenuItem> list) {
        for (int i = 1; i < list.size(); i++) {
            MenuItem key = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).getPrice() > key.getPrice()) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }

    /** Rating: high to low. */
    public static void sortByRating(ArrayList<MenuItem> list) {
        for (int i = 1; i < list.size(); i++) {
            MenuItem key = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).getRating() < key.getRating()) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }

    /** Name: A to Z (case-insensitive). */
    public static void sortByName(ArrayList<MenuItem> list) {
        for (int i = 1; i < list.size(); i++) {
            MenuItem key = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).getName().compareToIgnoreCase(key.getName()) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }
}


/** Core logic: menu (ArrayList), cart, order queue (FIFO) and history (Stack, LIFO). */
class FoodOrderingSystem {
    private final ArrayList<MenuItem> menu = new ArrayList<>();
    private final Cart cart = new Cart();
    private final Queue<Order> orderQueue = new LinkedList<>();
    private final Stack<Order> history = new Stack<>();
    private int nextOrderId = 1001;

    public FoodOrderingSystem() {
        menu.add(new MenuItem(101, "Veg Burger", "Fast Food", 120, 4.1));
        menu.add(new MenuItem(102, "Margherita Pizza", "Pizza", 250, 4.5));
        menu.add(new MenuItem(103, "Paneer Roll", "Snacks", 90, 4.2));
        menu.add(new MenuItem(104, "French Fries", "Snacks", 80, 3.9));
        menu.add(new MenuItem(105, "Cold Coffee", "Beverages", 110, 4.3));
        menu.add(new MenuItem(106, "Veg Biryani", "Main Course", 180, 4.6));
    }

    // ---------- Menu ----------
    public void displayMenu() {
        System.out.println("\n----------------------------- MENU -----------------------------");
        System.out.printf("%-4s %-18s %-12s %-10s %s%n", "ID", "Name", "Category", "Price", "Rating");
        System.out.println("----------------------------------------------------------------");
        for (MenuItem m : menu) {
            System.out.println(m);
        }
    }

    public void sortMenu(int choice) {
        switch (choice) {
            case 1:
                SortUtil.sortByPrice(menu);
                System.out.println("Menu sorted by price (low to high).");
                break;
            case 2:
                SortUtil.sortByRating(menu);
                System.out.println("Menu sorted by rating (high to low).");
                break;
            case 3:
                SortUtil.sortByName(menu);
                System.out.println("Menu sorted by name (A to Z).");
                break;
            default:
                System.out.println("Invalid sort option.");
                return;
        }
        displayMenu();
    }

    private MenuItem findById(int id) {
        for (MenuItem m : menu) {   // linear search O(n)
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
    }

    // ---------- Cart ----------
    public void addToCart(int itemId, int qty) {
        MenuItem m = findById(itemId);
        if (m == null) {
            System.out.println("No item with ID " + itemId + ".");
            return;
        }
        if (qty <= 0) {
            System.out.println("Quantity must be at least 1.");
            return;
        }
        cart.addItem(m, qty);
        System.out.println("Added: " + m.getName() + " x" + qty);
    }

    public void undoLastAdd() {
        CartItem removed = cart.undoLast();
        if (removed == null) {
            System.out.println("Nothing to undo.");
        } else {
            System.out.println("Undo: " + removed.getItem().getName() + " removed.");
        }
    }

    public void viewCart() {
        if (cart.isEmpty()) {
            System.out.println("\nYour cart is empty.");
            return;
        }
        System.out.println("\n------------- YOUR CART -------------");
        for (CartItem ci : cart.getItems()) {
            System.out.println(ci);
        }
        System.out.printf("Total Bill: Rs.%.0f%n", cart.getTotal());
    }

    // ---------- Orders ----------
    public void placeOrder(String customerName) {
        if (cart.isEmpty()) {
            System.out.println("Cart is empty. Add items before placing an order.");
            return;
        }
        Order o = new Order(nextOrderId++, customerName, cart.getItems(), cart.getTotal());
        orderQueue.add(o);              // enqueue at rear
        cart.clear();
        System.out.printf("Order #%d queued (position %d). Total: Rs.%.0f%n",
                o.getOrderId(), orderQueue.size(), o.getTotal());
    }

    public void processNextOrder() {
        Order o = orderQueue.poll();    // dequeue from front
        if (o == null) {
            System.out.println("No pending orders.");
            return;
        }
        o.setStatus("DELIVERED");
        history.push(o);
        System.out.println("Order #" + o.getOrderId() + " (" + o.getCustomerName() + ") DELIVERED");
        System.out.println("Pending orders in queue: " + orderQueue.size());
    }

    public void viewPendingOrders() {
        if (orderQueue.isEmpty()) {
            System.out.println("\nNo pending orders.");
            return;
        }
        System.out.println("\n--------- PENDING ORDERS (FIFO) ---------");
        int pos = 1;
        for (Order o : orderQueue) {
            System.out.println(pos++ + ". " + o);
        }
    }

    public void viewHistory() {
        if (history.isEmpty()) {
            System.out.println("\nNo order history yet.");
            return;
        }
        System.out.println("\n----- ORDER HISTORY (latest first) -----");
        for (int i = history.size() - 1; i >= 0; i--) {   // top of the stack first
            System.out.println(history.get(i));
        }
    }
}


public class Main {
    private static final Scanner sc = new Scanner(System.in);

    /** Reads an integer safely; keeps asking until valid. Returns -1 if input ends. */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNextLine()) {
                return -1;
            }
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readName() {
        while (true) {
            System.out.print("Enter customer name: ");
            if (!sc.hasNextLine()) {
                return "Guest";
            }
            String name = sc.nextLine().trim();
            if (!name.isEmpty()) {
                return name;
            }
            System.out.println("Name cannot be empty.");
        }
    }

    public static void main(String[] args) {
        FoodOrderingSystem sys = new FoodOrderingSystem();
        System.out.println("=== Welcome to the Online Food Ordering System ===");

        while (true) {
            System.out.println("\n============== MAIN MENU ==============");
            System.out.println("1. View Menu");
            System.out.println("2. Sort Menu");
            System.out.println("3. Add Item to Cart");
            System.out.println("4. Undo Last Add");
            System.out.println("5. View Cart / Bill");
            System.out.println("6. Place Order");
            System.out.println("7. Process Next Order (Kitchen)");
            System.out.println("8. View Pending Orders");
            System.out.println("9. View Order History");
            System.out.println("0. Exit");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    sys.displayMenu();
                    break;
                case 2:
                    System.out.println("1. Price (low to high)  2. Rating (high to low)  3. Name (A-Z)");
                    sys.sortMenu(readInt("Sort by: "));
                    break;
                case 3:
                    sys.displayMenu();
                    int id = readInt("Enter item ID: ");
                    int qty = readInt("Enter quantity: ");
                    sys.addToCart(id, qty);
                    break;
                case 4:
                    sys.undoLastAdd();
                    break;
                case 5:
                    sys.viewCart();
                    break;
                case 6:
                    sys.viewCart();
                    sys.placeOrder(readName());
                    break;
                case 7:
                    sys.processNextOrder();
                    break;
                case 8:
                    sys.viewPendingOrders();
                    break;
                case 9:
                    sys.viewHistory();
                    break;
                case 0:
                case -1:
                    System.out.println("Thank you for using the system. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}

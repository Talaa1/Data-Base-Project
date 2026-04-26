public class Inventory{
    private static int nextInventoryID = 1;

    private final int inventoryID;   
    private final int productID;     
    private int quantityAvailable;

  
    public Inventory(int productID, int quantityAvailable) {
        this.inventoryID = nextInventoryID++;
        this.productID = productID;
        setQuantityAvailable(quantityAvailable);
    }

   
    public Inventory(int inventoryID, int productID, int quantityAvailable) {
        this.inventoryID = inventoryID;
        this.productID = productID;
        setQuantityAvailable(quantityAvailable);

        
        if (inventoryID >= nextInventoryID) {
            nextInventoryID = inventoryID + 1;
        }
    }

    public int getInventoryID() {
        return inventoryID;
    }

    public int getProductID() {
        return productID;
    }

    public int getQuantityAvailable() {
        return quantityAvailable;
    }

    public void setQuantityAvailable(int quantityAvailable) {
        if (quantityAvailable < 0) {
            throw new CustomException("Quantity available cannot be negative");
        }
        this.quantityAvailable = quantityAvailable;
    }

    public void addStock(int quantity) {
        if (quantity <= 0) {
            throw new CustomException("Quantity to add must be positive");
        }
        this.quantityAvailable += quantity;
    }

    public void removeStock(int quantity) {
        if (quantity <= 0) {
            throw new CustomException("Quantity to remove must be positive");
        }
        if (quantity > this.quantityAvailable) {
            throw new CustomException("Cannot remove more than available quantity");
        }
        this.quantityAvailable -= quantity;
    }

    public boolean isInStock() {
        return quantityAvailable > 0;
    }

    @Override
    public String toString() {
        return "InventoryID: " + inventoryID + ", ProductID: " + productID + ", QuantityAvailable: " + quantityAvailable;
    }

    
}
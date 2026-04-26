import java.math.BigDecimal;

public class InventoryWithProduct {
    private int inventoryID;
    private int productID;
    private int quantityAvailable;
    private String productName;
    private String type;
    private BigDecimal unitPrice;
    private int minStockLevel;

    public InventoryWithProduct(int inventoryID, int productID, int quantityAvailable,
                               String productName, String type, BigDecimal unitPrice, int minStockLevel) {
        this.inventoryID = inventoryID;
        this.productID = productID;
        this.quantityAvailable = quantityAvailable;
        this.productName = productName;
        this.type = type;
        this.unitPrice = unitPrice;
        this.minStockLevel = minStockLevel;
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
    
    public String getProductName() { 
        return productName; 
    }
    
    public String getType() { 
        return type; 
    }
    
    public BigDecimal getUnitPrice() { 
        return unitPrice; 
    }
    
    public int getMinStockLevel() { 
        return minStockLevel; 
    }

    public void setQuantityAvailable(int quantityAvailable) { 
        this.quantityAvailable = quantityAvailable; 
    }
    
    public boolean isLowStock() { 
        return quantityAvailable < minStockLevel; 
    }
    
    public boolean isOutOfStock() { 
        return quantityAvailable == 0; 
    }
    
    public BigDecimal getTotalValue() {
        return unitPrice.multiply(BigDecimal.valueOf(quantityAvailable));
    }
}
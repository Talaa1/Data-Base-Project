import java.math.BigDecimal;

public class ProductionMaterial {
    private int productionID;
    private int materialID;
    private BigDecimal quantityUsed;
    private String materialName; // For display purposes
    
    public ProductionMaterial() {
    }
    
    public ProductionMaterial(int productionID, int materialID, BigDecimal quantityUsed) {
        this.productionID = productionID;
        this.materialID = materialID;
        setQuantityUsed(quantityUsed);
    }
    
    public ProductionMaterial(int materialID, BigDecimal quantityUsed) {
        this.materialID = materialID;
        setQuantityUsed(quantityUsed);
    }
    
    public int getProductionID() {
        return productionID;
    }
    
    public void setProductionID(int productionID) {
        this.productionID = productionID;
    }
    
    public int getMaterialID() {
        return materialID;
    }
    
    public void setMaterialID(int materialID) {
        this.materialID = materialID;
    }
    
    public BigDecimal getQuantityUsed() {
        return quantityUsed;
    }
    
    public void setQuantityUsed(BigDecimal quantityUsed) {
        if (quantityUsed == null || quantityUsed.compareTo(BigDecimal.ZERO) < 0) {
            throw new CustomException("Quantity used cannot be null or negative");
        }
        this.quantityUsed = quantityUsed;
    }
    
    public String getMaterialName() {
        return materialName;
    }
    
    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }
    
    @Override
    public String toString() {
        return "ProductionMaterial{" +
                "productionID=" + productionID +
                ", materialID=" + materialID +
                ", materialName='" + materialName + '\'' +
                ", quantityUsed=" + quantityUsed +
                '}';
    }
}
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class CustomException extends IllegalArgumentException {
    public CustomException(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Invalid Input");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
package controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.*;
import javafx.scene.image.Image;
import javafx.scene.control.Hyperlink;



import java.net.URL;
import java.util.ResourceBundle;


public class MainView implements Initializable {
    private static final String KWH = "kWh";
    private static final String ILS = "ILS";
    private static final String CONSUMPTION = "Consumption";
    private static final String AVERAGE = "kWh/day";
    private static final double RESIDENTIAL_PRICE = 0.60;
    private static final double COMMERCIAL_PRICE = 0.90;
    private static final double ECONOMY_FACTOR = 0.80;
    private static final double STANDARD_FACTOR = 1.00;
    private static final double PREMIUM_FACTOR = 1.20;
    private static final double LOW_LIMIT = 5.0;
    private static final double MEDIUM_LIMIT = 15.0;
    private static final String LOW_STATUS = "Low Consumption";
    private static final String MEDIUM_STATUS = "Medium Consumption";
    private static final String HIGH_STATUS = "High Consumption";
    private static final String GREEN_IMAGE = "/images/green.png";
    private static final String YELLOW_IMAGE = "/images/yellow.png";
    private static final String RED_IMAGE = "/images/red.png";
    private static final String DEFAULT_CONSUMPTION = "000";
    private static final String DEFAULT_BILL = "000.00";
    private static final String DEFAULT_AVERAGE = "00.00";
    private static final String RESULT_FORMAT = "%.2f %s";


    @FXML
    private Label Label_Total_Consumption;
    @FXML
    private Label Label_Total_Bill;
    @FXML
    private Label Label_Average;
    @FXML
    private Label Label_Consumption_Status;
    @FXML
    private Label Label_Title;
    @FXML
    private TextField TF_PreviosReading;
    @FXML
    private TextField TF_Cureent_Reading;
    @FXML
    private Button Button_Calculate;
    @FXML
    private Button Button_New;
    @FXML
    private CheckBox ChBo_DisplayImage;
    @FXML
    private ComboBox<String> Combo_Box_Tariff_Plan;
    @FXML
    private TextField TF_NumberOfDays;
    @FXML
    private RadioButton RaBu_Commercial;
    @FXML
    private RadioButton RaBu_Residental;
    @FXML
    private Hyperlink Button_Click_Me;
    @FXML
    private ImageView ImaVie_displayed_photo;
    @FXML
    private ToggleGroup CustomerType;


    private String currentImagePath;

    @FXML
    public void New() {
        TF_Cureent_Reading.clear();
        TF_NumberOfDays.clear();
        TF_PreviosReading.clear();
        Combo_Box_Tariff_Plan.setValue(null);
        ChBo_DisplayImage.setSelected(false);
        Label_Consumption_Status.setText(CONSUMPTION);
        Label_Average.setText(DEFAULT_AVERAGE + " " + AVERAGE);
        Label_Total_Consumption.setText(DEFAULT_CONSUMPTION + " " + KWH);
        Label_Total_Bill.setText(DEFAULT_BILL + " " + ILS);
        CustomerType.selectToggle(null);
        ImaVie_displayed_photo.setImage(null);
        currentImagePath = null;
        TF_PreviosReading.requestFocus();
    }

    @FXML
    public void calculate() {
        if (!validateInput()) {
            return;
        }
        double consumption = ConsumptionTotal();
        double average = AverageConsumption(consumption);
        double bill = CalculateBill(consumption);
        displayResults(consumption, average, bill);
    }


    private boolean validateInput() {
        try {
            double previous = Double.parseDouble(TF_PreviosReading.getText().trim());
            double current = Double.parseDouble(TF_Cureent_Reading.getText().trim());
            int days = Integer.parseInt(TF_NumberOfDays.getText().trim());
            if (previous < 0 || current < 0) {
                showError("Meter readings cannot be negative. Please correct the values.");
                return false;
            }
            if (current < previous) {
                showError("The current reading cannot be less than the previous reading. Please correct the readings.");
                return false;
            }
            if (days <= 0) {
                showError("The number of days must be greater than zero.");
                return false;
            }
            if (!RaBu_Residental.isSelected() && !RaBu_Commercial.isSelected()) {
                showError("Please select a customer type before calculating.");
                return false;
            }
            if (Combo_Box_Tariff_Plan.getValue() == null) {
                showError("Please select a tariff plan before calculating.");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            showError("Please enter valid numeric values in all reading and days fields.");
            return false;
        }
    }



    public double ConsumptionTotal() {
        double previous = Double.parseDouble(TF_PreviosReading.getText().trim());
        double current = Double.parseDouble(TF_Cureent_Reading.getText().trim());
        return current - previous;
    }

    private double AverageConsumption(double consumption) {
        int days = Integer.parseInt(TF_NumberOfDays.getText().trim());
        return consumption / days;
    }

    private double getCustomerPrice() {
        if (RaBu_Residental.isSelected()) {
            return RESIDENTIAL_PRICE;
        }
        if (RaBu_Commercial.isSelected()) {
            return COMMERCIAL_PRICE;
        }
        return 0.0;
    }

    private double getTariffFactor() {
        String tariff = Combo_Box_Tariff_Plan.getValue();
        switch (tariff) {
            case "Economy":
                return ECONOMY_FACTOR;
            case "Standard":
                return STANDARD_FACTOR;
            case "Premium":
                return PREMIUM_FACTOR;
            default:
                return 0.0;
        }
    }

    private double CalculateBill(double consumption) {
        double price = getCustomerPrice();
        double factor = getTariffFactor();
        return consumption * price * factor;
    }

    private void displayResults(double consumption, double average, double bill) {
        Label_Total_Consumption.setText(String.format(RESULT_FORMAT, consumption, KWH));
        Label_Average.setText(String.format(RESULT_FORMAT, average, AVERAGE));
        Label_Total_Bill.setText(String.format(RESULT_FORMAT, bill, ILS));
        updateConsumptionStatus(average);
    }


    private void updateConsumptionStatus(double average) {
        if (average < LOW_LIMIT) {
            Label_Consumption_Status.setText(LOW_STATUS);
            currentImagePath = GREEN_IMAGE;
        } else if (average < MEDIUM_LIMIT) {
            Label_Consumption_Status.setText(MEDIUM_STATUS);
            currentImagePath = YELLOW_IMAGE;
        } else {
            Label_Consumption_Status.setText(HIGH_STATUS);
            currentImagePath = RED_IMAGE;
        }
        updateDisplayedImage();
    }

    private void updateDisplayedImage() {
        if (ChBo_DisplayImage.isSelected() && currentImagePath != null) {
            URL imageURL = getClass().getResource(currentImagePath);
            if (imageURL != null) {
                ImaVie_displayed_photo.setImage(new Image(imageURL.toExternalForm()));
            } else {
                ImaVie_displayed_photo.setImage(null);
                Label_Consumption_Status.setText(Label_Consumption_Status.getText() + " (Image not found)");
            }
        } else {
            ImaVie_displayed_photo.setImage(null);
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Input Error");
        alert.setHeaderText("Calculation Cannot Be Completed");
        alert.setContentText(message);
        alert.showAndWait();
    }
    @FXML
    private void openGoogle() {
        try {
            new ProcessBuilder("xdg-open", "https://www.google.com").start();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Unable to open Google.");
        }
    }
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Combo_Box_Tariff_Plan.getItems().addAll(
                "Premium",
                "Standard",
                "Economy"
        );
        ChBo_DisplayImage.selectedProperty().addListener(
                (observable, oldValue, newValue) -> updateDisplayedImage()
        );
    }

}

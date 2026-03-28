module com.example.cq_hackathon {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.cq_hackathon to javafx.fxml;
    exports com.example.cq_hackathon;
}
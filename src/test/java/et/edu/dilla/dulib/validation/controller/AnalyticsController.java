package et.edu.dilla.dulib.ui.controller;

import et.edu.dilla.dulib.ui.AppContext;
import et.edu.dilla.dulib.ui.SceneRouter;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public final class AnalyticsController {

    private final AppContext ctx;
    private final SceneRouter router;

    @FXML private Label totalBooksLabel;
    @FXML private Label examPapersLabel;
    @FXML private Label thesisLabel;
    @FXML private Label totalUsersLabel;
    @FXML private Label adminBooksLabel;
    @FXML private Label onlineBooksLabel;
    @FXML private BarChart<String, Number> categoryChart;
    @FXML private BarChart<String, Number> collegeChart;
    @FXML private VBox analyticsContainer;

    public AnalyticsController(AppContext ctx, SceneRouter router) {
        this.ctx = ctx;
        this.router = router;
    }

    @FXML
    private void initialize() {
        loadAnalyticsData();
        setupCharts();
    }

    private void loadAnalyticsData() {
        try {
            // Simulate loading analytics data
            // In real implementation, these would come from database queries
            
            // Total counts
            int totalBooks = 1250;
            int examPapers = 340;
            int thesis = 180;
            int totalUsers = 850;
            int adminBooks = 45;
            int onlineBooks = 1205;

            // Update labels
            totalBooksLabel.setText(String.valueOf(totalBooks));
            examPapersLabel.setText(String.valueOf(examPapers));
            thesisLabel.setText(String.valueOf(thesis));
            totalUsersLabel.setText(String.valueOf(totalUsers));
            adminBooksLabel.setText(String.valueOf(adminBooks));
            onlineBooksLabel.setText(String.valueOf(onlineBooks));

        } catch (Exception e) {
            System.err.println("Error loading analytics: " + e.getMessage());
        }
    }

    private void setupCharts() {
        setupCategoryChart();
        setupCollegeChart();
    }

    private void setupCategoryChart() {
        categoryChart.setTitle("Books by Category");
        categoryChart.setLegendVisible(false);

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Category");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Number of Books");

        categoryChart.getXAxis().setTickLabelsVisible(true);
        categoryChart.getYAxis().setTickLabelsVisible(true);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Books");

        // Sample data
        series.getData().add(new XYChart.Data<>("Computer Science", 280));
        series.getData().add(new XYChart.Data<>("Engineering", 220));
        series.getData().add(new XYChart.Data<>("Medicine", 180));
        series.getData().add(new XYChart.Data<>("Business", 150));
        series.getData().add(new XYChart.Data<>("Agriculture", 120));
        series.getData().add(new XYChart.Data<>("Social Science", 100));
        series.getData().add(new XYChart.Data<>("Natural Science", 90));
        series.getData().add(new XYChart.Data<>("Education", 80));
        series.getData().add(new XYChart.Data<>("Law", 60));
        series.getData().add(new XYChart.Data<>("Exam Papers", 340));
        series.getData().add(new XYChart.Data<>("Thesis", 180));

        categoryChart.getData().clear();
        categoryChart.getData().add(series);
    }

    private void setupCollegeChart() {
        collegeChart.setTitle("Books by College");
        collegeChart.setLegendVisible(false);

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("College");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Number of Books");

        collegeChart.getXAxis().setTickLabelsVisible(true);
        collegeChart.getYAxis().setTickLabelsVisible(true);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Books");

        // Sample data by college
        series.getData().add(new XYChart.Data<>("College of CS", 280));
        series.getData().add(new XYChart.Data<>("College of Engineering", 220));
        series.getData().add(new XYChart.Data<>("College of Medicine", 180));
        series.getData().add(new XYChart.Data<>("College of Business", 150));
        series.getData().add(new XYChart.Data<>("College of Agriculture", 120));
        series.getData().add(new XYChart.Data<>("College of Social Science", 100));
        series.getData().add(new XYChart.Data<>("College of Natural Science", 90));
        series.getData().add(new XYChart.Data<>("College of Education", 80));
        series.getData().add(new XYChart.Data<>("School of Law", 60));

        collegeChart.getData().clear();
        collegeChart.getData().add(series);
    }
}

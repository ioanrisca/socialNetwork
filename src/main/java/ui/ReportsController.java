package ui;

import domain.User;
import domain.reports.ActivityItem;
import domain.reports.FriendSuggestion;
import domain.reports.MonthlyFriendshipStat;
import domain.reports.RequestStatusStat;
import domain.reports.UserStat;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import repository.RepositoryException;
import service.ReportService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for the Reports window, providing on-demand generation and display
 * of activity history, top users, friend suggestions, and network statistics.
 */
public class ReportsController {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ReportService reportService;
    private User currentUser;
    private Stage dialogStage;

    @FXML
    private Label currentUserLabel;

    // R1: History
    @FXML
    private DatePicker fromDatePicker;
    @FXML
    private DatePicker toDatePicker;
    @FXML
    private TableView<ActivityItem> historyTable;
    @FXML
    private TableColumn<ActivityItem, String> colHistoryDate;
    @FXML
    private TableColumn<ActivityItem, String> colHistoryType;
    @FXML
    private TableColumn<ActivityItem, String> colHistoryDetails;
    @FXML
    private TableColumn<ActivityItem, String> colHistoryStatus;

    // R2: Top N Users
    @FXML
    private Spinner<Integer> topNSpinner;
    @FXML
    private TableView<UserStat> topUsersTable;
    @FXML
    private TableColumn<UserStat, String> colTopUsername;
    @FXML
    private TableColumn<UserStat, String> colTopFirstName;
    @FXML
    private TableColumn<UserStat, String> colTopLastName;
    @FXML
    private TableColumn<UserStat, Long> colTopFriendCount;

    // R3: Friend Suggestions
    @FXML
    private TableView<FriendSuggestion> suggestionsTable;
    @FXML
    private TableColumn<FriendSuggestion, String> colSugUsername;
    @FXML
    private TableColumn<FriendSuggestion, String> colSugFirstName;
    @FXML
    private TableColumn<FriendSuggestion, String> colSugLastName;
    @FXML
    private TableColumn<FriendSuggestion, Long> colSugMutualCount;

    // R4: Statistics
    @FXML
    private PieChart requestsPieChart;
    @FXML
    private BarChart<String, Number> friendshipsBarChart;

    /**
     * Initializes table cell value factories and spinner configuration.
     */
    @FXML
    private void initialize() {
        // R1 columns
        colHistoryDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().date().format(DATE_TIME_FORMATTER)));
        colHistoryType.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().type()));
        colHistoryDetails.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().details()));
        colHistoryStatus.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().status()));

        // R2 columns
        colTopUsername.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().user().getUsername()));
        colTopFirstName.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().user().getFirstname()));
        colTopLastName.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().user().getLastname()));
        colTopFriendCount.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().friendCount()));

        topNSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 5));

        // R3 columns
        colSugUsername.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().suggestedUser().getUsername()));
        colSugFirstName.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().suggestedUser().getFirstname()));
        colSugLastName.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().suggestedUser().getLastname()));
        colSugMutualCount.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().mutualFriendsCount()));

    }

    /**
     * Sets the service, selected user, and owning stage for this controller.
     *
     * @param reportService the service used to compute reports
     * @param currentUser   the user currently selected in the main window
     * @param dialogStage   the stage hosting this view
     */
    public void setService(ReportService reportService, User currentUser, Stage dialogStage) {
        this.reportService = reportService;
        this.currentUser = currentUser;
        this.dialogStage = dialogStage;

        if (currentUser != null) {
            currentUserLabel.setText("Reports for user: " + currentUser.getUsername()
                    + " (" + currentUser.getFirstname() + " " + currentUser.getLastname() + ")");
        }
    }

    /**
     * Handles generation of R1 (chronological activity history within a date range).
     */
    @FXML
    private void handleGenerateHistory() {
        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();

        if (fromDate == null || toDate == null) {
            MessageAlert.showErrorMessage("Invalid Date", "Please select both start and end dates.");
            return;
        }
        if (fromDate.isAfter(toDate)) {
            MessageAlert.showErrorMessage("Invalid Interval", "Start date cannot be after end date.");
            return;
        }

        try {
            List<ActivityItem> items = reportService.getUserHistory(currentUser.getId(), fromDate, toDate);
            historyTable.setItems(FXCollections.observableArrayList(items));

            if (items.isEmpty()) {
                MessageAlert.showMessage("Empty Report", "No activity found in the selected date range.");
            }
        } catch (IllegalArgumentException | RepositoryException e) {
            MessageAlert.showErrorMessage("Report Error", e.getMessage());
        }
    }

    @FXML
    private void handleGenerateTopN() {
        Integer n = topNSpinner.getValue();
        if (n == null || n <= 0) {
            MessageAlert.showErrorMessage("Invalid Value", "Please enter a positive value for N.");
            return;
        }

        try {
            List<UserStat> stats = reportService.getTopNUsers(n);
            topUsersTable.setItems(FXCollections.observableArrayList(stats));

            if (stats.isEmpty()) {
                MessageAlert.showMessage("Empty Report", "No users found to display.");
            }
        } catch (IllegalArgumentException | RepositoryException e) {
            MessageAlert.showErrorMessage("Report Error", e.getMessage());
        }
    }

    @FXML
    private void handleGenerateSuggestions() {
        try {
            List<FriendSuggestion> suggestions = reportService.getFriendSuggestions(currentUser.getId());
            suggestionsTable.setItems(FXCollections.observableArrayList(suggestions));

            if (suggestions.isEmpty()) {
                MessageAlert.showMessage("Empty Report", "No friend suggestions available for this user.");
            }
        } catch (IllegalArgumentException | RepositoryException e) {
            MessageAlert.showErrorMessage("Report Error", e.getMessage());
        }
    }

    @FXML
    private void handleGenerateStatistics() {
        try {
            List<RequestStatusStat> requestStats = reportService.getRequestStatsByStatus();
            List<MonthlyFriendshipStat> monthlyStats = reportService.getNewFriendshipsPerMonth();

            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
                    requestStats.stream()
                            .map(stat -> new PieChart.Data(stat.status() + " (" + stat.count() + ")", stat.count()))
                            .toList()
            );
            requestsPieChart.setData(pieData);

            friendshipsBarChart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("New Friendships");
            monthlyStats.stream()
                    .map(stat -> new XYChart.Data<String, Number>(stat.month(), stat.count()))
                    .forEach(series.getData()::add);
            friendshipsBarChart.getData().add(series);

            double gap = monthlyStats.size() <= 1 ? 120 : 25;
            friendshipsBarChart.setCategoryGap(gap);
            friendshipsBarChart.setBarGap(4);

            NumberAxis yAxis = (NumberAxis) friendshipsBarChart.getYAxis();
            yAxis.setAutoRanging(false);
            long maxVal = monthlyStats.stream().mapToLong(MonthlyFriendshipStat::count).max().orElse(5);
            yAxis.setLowerBound(0);
            yAxis.setUpperBound(maxVal + 1);
            yAxis.setTickUnit(1);
            yAxis.setMinorTickVisible(false);

            if (requestStats.isEmpty() && monthlyStats.isEmpty()) {
                MessageAlert.showMessage("Empty Report", "No statistical data available.");
            }
        } catch (IllegalArgumentException | RepositoryException e) {
            MessageAlert.showErrorMessage("Report Error", e.getMessage());
        }
    }
}
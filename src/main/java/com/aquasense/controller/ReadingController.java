package com.aquasense.controller;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;

import javax.swing.SwingUtilities;

import com.aquasense.dao.ReadingDAO;
import com.aquasense.model.MeterReading;
import com.aquasense.view.ReadingView;

public class ReadingController {
	
	private final ReadingView view;
    private final int userId;

    private final ReadingDAO readingDAO =
            new ReadingDAO();

    public ReadingController(ReadingView view, int userId) {

        this.view = view;
        this.userId = userId;

        addButtonActions();
        loadReadings("");
    }

    // Connect buttons to their functions
    private void addButtonActions() {

        view.addAddListener(e -> addReading());

        view.addUpdateListener(e -> updateReading());

        view.addDeleteListener(e -> deleteReading());

        view.addSearchListener(e -> searchReading());

        view.addRefreshListener(e -> {
            view.clearSearch();
            view.clearForm();
            loadReadings("");
        });

        view.addClearListener(e -> view.clearForm());

        view.addBackListener(e -> view.dispose());

        view.getReadingTable()
                .getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {
                        selectReading();
                    }
                });
    }

    // ADD METER READING
    private void addReading() {

        try {

            if (view.getSelectedReadingId() != -1) {
                view.showError("A record is selected. Use Update to correct it, or Clear to add a new reading.");
                return;
            }
            MeterReading reading = validateInput(-1);

            if (!readingDAO.addReading(reading)) {
                view.showError("Failed to add meter reading.");
                return;
            }

            view.clearSearch();
            view.clearForm();

            loadReadings("");

            view.showMessage(
                    "Meter reading added successfully!");

        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        } catch (SQLException e) {
            view.showError("Database error: " + e.getMessage());
        }
    }

    // VIEW METER READINGS
    private void loadReadings(String keyword) {

        view.getTableModel().setRowCount(0);

        List<MeterReading> sortedReadings;

        try {
            sortedReadings = readingDAO.getAllReadings(userId);
        } catch (SQLException e) {
            view.showError("Database error: " + e.getMessage());
            return;
        }
        sortedReadings.sort(
                Comparator.comparing(
                        MeterReading::getReadingDate));

        MeterReading previous = null;

        for (MeterReading reading : sortedReadings) {

            String usage = "-";

            if (previous != null) {

                double waterUsage =
                        reading.getReadingValue()
                        - previous.getReadingValue();

                usage = (waterUsage<0 || !reading.getReadingDate().isAfter(previous.getReadingDate())) ? "Invalid interval" : String.format("%.2f", waterUsage);
            }

            if (keyword.isEmpty()
                    || reading.getReadingDate()
                    .toString().startsWith(keyword)) {

                view.getTableModel().addRow(
                        new Object[]{
                                reading.getReadingId(),
                                reading.getReadingDate(),
                                String.format("%.2f",
                                        reading.getReadingValue()),
                                usage,
                                reading.getNote()
                        });
            }

            previous = reading;
        }
    }

    // SEARCH METER READING
    private void searchReading() {

        String keyword = view.getSearchText();

        try {
            keyword = com.aquasense.util.DateInput.normalizeSearch(keyword, LocalDate.now());
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
            return;
        }
        view.clearForm();
        loadReadings(keyword);

        if (view.getTableModel().getRowCount() == 0) {

            view.showMessage("No matching readings found.");
        }
    }

    // UPDATE METER READING
    private void updateReading() {

        int selectedId = view.getSelectedReadingId();

        if (selectedId == -1) {

            view.showError(
                    "Please select a reading to update.");

            return;
        }

        try {

            MeterReading updated =
                    validateInput(selectedId);

            MeterReading existing =
                    findReading(selectedId);

            if (existing == null) {

                view.showError("Reading not found.");
                return;
            }

            if(existing.getReadingDate().equals(updated.getReadingDate()) && existing.getReadingValue()==updated.getReadingValue()
                && java.util.Objects.equals(existing.getNote(),updated.getNote())) {view.showError("No changes to save."); return;}
            String reason=javax.swing.JOptionPane.showInputDialog(view,"Reason for correcting this reading (e.g. mistyped meter value):");
            if(reason==null) return;
            if (!readingDAO.updateReading(updated,reason)) {
                view.showError("Failed to update meter reading.");
                return;
            }

            view.clearSearch();
            view.clearForm();

            loadReadings("");

            view.showMessage(
                    "Meter reading updated successfully!");

        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        } catch (SQLException e) {
            view.showError("Database error: " + e.getMessage());
        }
    }

 // SOFT DELETE METER READING

    private void deleteReading() {

        int selectedId = view.getSelectedReadingId();

        if (selectedId == -1) {

            view.showError(
                    "Please select a reading to delete.");

            return;
        }

        if (!view.confirmDelete()) {
            return;
        }

        MeterReading reading = findReading(selectedId);

        if (reading == null) {

            view.showError("Reading not found.");
            return;
        }

        try {
            String reason=javax.swing.JOptionPane.showInputDialog(view,"Reason for removing this incorrect reading:");
            if(reason==null) return;
            if (!readingDAO.deleteReading(selectedId, userId,reason)) {
                view.showError("Failed to delete meter reading.");
                return;
            }
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
            return;
        } catch (SQLException e) {
            view.showError("Database error: " + e.getMessage());
            return;
        }

        view.clearSearch();
        view.clearForm();

        loadReadings("");

        view.showMessage(
                "Meter reading deleted successfully!");
    }

    // FIND READING BY ID
    private MeterReading findReading(int readingId) {
        try {
            return readingDAO.findReading(readingId, userId);
        } catch (SQLException e) {
            view.showError("Database error: " + e.getMessage());
            return null;
        }
    }

    // DISPLAY SELECTED RECORD IN FORM
    private void selectReading() {

        int selectedId = view.getSelectedReadingId();

        if (selectedId == -1) {
            return;
        }

        MeterReading reading = findReading(selectedId);

        if (reading != null) {

            view.setFormValues(
                    reading.getReadingDate().toString(),
                    Double.toString(
                            reading.getReadingValue()),
                    reading.getNote());
        }
    }

    // INPUT VALIDATION
    private MeterReading validateInput(int excludedId)
            throws SQLException {

        String dateText = view.getReadingDate();
        String valueText = view.getReadingValue();
        String note = view.getNote();

        if (dateText.isEmpty() || valueText.isEmpty()) {

            throw new IllegalArgumentException(
                    "Reading date and meter reading are required.");
        }

        LocalDate date;

        try {

            // accepts 2026-12-30, 20261230, 30/12/2026 ...
            date = com.aquasense.util.DateInput.parse(dateText);

        } catch (DateTimeParseException e) {

            throw new IllegalArgumentException(
                    "Invalid date \"" + dateText + "\".\n"
                    + "Example: 2026-12-30 or 20261230, or click Calendar.");
        }

        if (date.getYear()<1000) throw new IllegalArgumentException("Enter a four-digit year from 1000 onward.");
        if (date.isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Reading date cannot be in the future.");
        }

        double value;

        try {

            value = com.aquasense.util.MeterInput.parse(valueText);

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Meter reading must be a valid number.");
        }

        if (!Double.isFinite(value) || value < 0) {

            throw new IllegalArgumentException(
                    "Meter reading must be a valid non-negative number.");
        }

        if (value > 99999999.99 || java.math.BigDecimal.valueOf(value).stripTrailingZeros().scale()>2) {

            throw new IllegalArgumentException(
                    "Use at most 2 decimal places and a maximum of 99999999.99.");
        }

        if (note.length() > 255) {

            throw new IllegalArgumentException(
                    "Note cannot exceed 255 characters.");
        }

        for (MeterReading reading : readingDAO.getAllReadings(userId)) {

            if (reading.getReadingId() == excludedId
                    || reading.getUserId() != userId) {

                continue;
            }

            if (reading.getReadingDate().equals(date)) {

                throw new IllegalArgumentException(
                        "A reading already exists for this date.");
            }

            if (reading.getReadingDate().isBefore(date)
                    && value < reading.getReadingValue()) {

                throw new IllegalArgumentException(
                        "Meter reading cannot be lower "
                        + "than an earlier reading.");
            }

            if (reading.getReadingDate().isAfter(date)
                    && value > reading.getReadingValue()) {

                throw new IllegalArgumentException(
                        "Meter reading cannot be higher "
                        + "than a later reading.");
            }
        }

        return new MeterReading(
                excludedId,
                userId,
                date,
                value,
                note);
    }

    // TEMPORARY MAIN METHOD FOR TESTING
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ReadingView view = new ReadingView();

            new ReadingController(view, 2);

            view.setVisible(true);
        });
    }

}

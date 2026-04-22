package gui;

import core.DataProcessor;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class WindowApp extends Application {

    private TextArea  inputArea;
    private ListView<String> outputList;
    private Label     lblStatus;
    private TextField thresholdField;

    @Override
    public void start(Stage stage) {

        // ── Заголовок ──────────────────────────────────────────────
        Label title = new Label("Обработка данных");
        title.setFont(Font.font("System", FontWeight.BOLD, 16));
        title.setStyle("-fx-text-fill: white;");

        Label subtitle = new Label("Вариант 5: числа, встречающиеся ≥ n раз (без дубликатов)");
        subtitle.setStyle("-fx-text-fill: #aaa; -fx-font-size: 12px;");

        VBox header = new VBox(4, title, subtitle);
        header.setStyle("-fx-background-color: #2a2a3e; -fx-padding: 12 16;");

        // ── Левая панель: ввод ─────────────────────────────────────
        Label lblInput = new Label("Входные данные (по одному числу на строку):");
        lblInput.setStyle("-fx-text-fill: #ccc; -fx-font-size: 12px;");

        inputArea = new TextArea();
        inputArea.setPromptText("Введи числа, каждое с новой строки:\n7\n2\n3\n2\n...");
        inputArea.setPrefRowCount(12);
        inputArea.setStyle("""
            -fx-background-color: #1e1e2e;
            -fx-text-fill: white;
            -fx-control-inner-background: #1e1e2e;
            -fx-font-size: 14px;
            -fx-font-family: monospace;
            """);

        // Демо-данные из условия варианта 5
        inputArea.setText("7\n2\n3\n2\n2\n6\n5\n7\n8\n8\n3");

        // ── Поле порога n ──────────────────────────────────────────
        Label lblThreshold = new Label("Мин. повторений (n):");
        lblThreshold.setStyle("-fx-text-fill: #ccc; -fx-font-size: 12px;");

        thresholdField = new TextField("2");
        thresholdField.setPrefWidth(55);
        thresholdField.setStyle("""
            -fx-background-color: #1e1e2e;
            -fx-text-fill: white;
            -fx-control-inner-background: #1e1e2e;
            -fx-font-size: 13px;
            """);

        HBox thresholdRow = new HBox(8, lblThreshold, thresholdField);
        thresholdRow.setAlignment(Pos.CENTER_LEFT);

        VBox leftPane = new VBox(8, lblInput, inputArea, thresholdRow);
        leftPane.setPadding(new Insets(12));

        // ── Центр: кнопки ──────────────────────────────────────────
        Button btnProcess = new Button("▶  Обработать");
        btnProcess.setStyle("""
            -fx-background-color: #7c3aed;
            -fx-text-fill: white;
            -fx-font-size: 13px;
            -fx-font-weight: bold;
            -fx-padding: 10 20;
            -fx-background-radius: 8;
            -fx-cursor: hand;
            """);

        Button btnClear = new Button("🗑 Очистить");
        btnClear.setStyle("""
            -fx-background-color: #3a3a5e;
            -fx-text-fill: #ccc;
            -fx-font-size: 12px;
            -fx-padding: 8 14;
            -fx-background-radius: 8;
            -fx-cursor: hand;
            """);

        VBox centerPane = new VBox(12, btnProcess, btnClear);
        centerPane.setAlignment(Pos.CENTER);
        centerPane.setPadding(new Insets(12));

        // ── Правая панель: вывод ────────────────────────────────────
        Label lblOutput = new Label("Результат обработки:");
        lblOutput.setStyle("-fx-text-fill: #ccc; -fx-font-size: 12px;");

        outputList = new ListView<>();
        outputList.setPrefHeight(300);
        outputList.setStyle("""
            -fx-background-color: #1e1e2e;
            -fx-control-inner-background: #1e1e2e;
            -fx-text-fill: white;
            -fx-font-size: 14px;
            -fx-font-family: monospace;
            """);

        outputList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: #1e1e2e;");
                } else {
                    setText("  " + item);
                    setStyle("""
                        -fx-background-color: #1e1e2e;
                        -fx-text-fill: #a6e3a1;
                        -fx-font-family: monospace;
                        -fx-font-size: 14px;
                        """);
                }
            }
        });

        VBox rightPane = new VBox(8, lblOutput, outputList);
        rightPane.setPadding(new Insets(12));
        HBox.setHgrow(rightPane, Priority.ALWAYS);

        // ── Статус-бар ─────────────────────────────────────────────
        lblStatus = new Label("Готово к работе");
        lblStatus.setStyle("-fx-text-fill: #888; -fx-font-size: 11px; -fx-padding: 4 16;");

        // ── Сборка layout ───────────────────────────────────────────
        HBox mainContent = new HBox(leftPane, centerPane, rightPane);
        HBox.setHgrow(leftPane, Priority.ALWAYS);
        mainContent.setStyle("-fx-background-color: #12121f;");

        VBox root = new VBox(header, mainContent, lblStatus);
        VBox.setVgrow(mainContent, Priority.ALWAYS);
        root.setStyle("-fx-background-color: #12121f;");

        // ── Обработчики ─────────────────────────────────────────────
        btnProcess.setOnAction(e -> handleProcess());
        btnClear.setOnAction(e -> {
            inputArea.clear();
            outputList.getItems().clear();
            lblStatus.setText("Очищено");
        });

        // ── Сцена ───────────────────────────────────────────────────
        Scene scene = new Scene(root, 820, 500);
        stage.setTitle("Обработка данных — Вариант 5");
        stage.setScene(scene);
        stage.show();
    }

    private void handleProcess() {
        String text = inputArea.getText().trim();

        if (text.isEmpty()) {
            lblStatus.setText("⚠ Введи данные в поле слева");
            outputList.getItems().clear();
            return;
        }

        int n;
        try {
            n = Integer.parseInt(thresholdField.getText().trim());
            if (n < 1) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            lblStatus.setText("⚠ Некорректное значение n (целое число ≥ 1)");
            return;
        }

        String[] lines = text.split("\\n");

        DataProcessor processor = new DataProcessor(n);
        String[] result = processor.processPipeline(lines);

        outputList.getItems().clear();
        if (result.length == 0) {
            outputList.getItems().add("(нет чисел с частотой ≥ " + n + ")");
            lblStatus.setText("Обработано. Подходящих чисел не найдено.");
        } else {
            for (String s : result) {
                outputList.getItems().add(s);
            }
            lblStatus.setText("✅ Обработано: " + lines.length
                    + " входных → " + result.length
                    + " результатов (n=" + n + ")");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
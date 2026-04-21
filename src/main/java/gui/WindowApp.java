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

    private TextArea inputArea;
    private ListView<String> outputList;
    private Label lblStatus;

    @Override
    public void start(Stage stage) {
        // ─── Заголовок ───────────────────────────────────────────────
        Label title = new Label("Lab4 — DataProcessing");
        title.setFont(Font.font("System", FontWeight.BOLD, 16));
        title.setStyle("-fx-text-fill: white;");

        Label subtitle = new Label("Фильтр: положительные числа → квадрат");
        subtitle.setStyle("-fx-text-fill: #aaa; -fx-font-size: 12px;");

        VBox header = new VBox(4, title, subtitle);
        header.setStyle("-fx-background-color: #2a2a3e; -fx-padding: 12 16;");

        // ─── Левая панель: ввод ──────────────────────────────────────
        Label lblInput = new Label("Входные данные (по одному числу на строку):");
        lblInput.setStyle("-fx-text-fill: #ccc; -fx-font-size: 12px;");

        inputArea = new TextArea();
        inputArea.setPromptText("Введи числа, каждое с новой строки:\n10\n-3\n7\n42\n...");
        inputArea.setPrefRowCount(14);
        inputArea.setStyle("""
            -fx-background-color: #1e1e2e;
            -fx-text-fill: white;
            -fx-control-inner-background: #1e1e2e;
            -fx-font-size: 14px;
            -fx-font-family: monospace;
            """);

        // Заполнить демо-данными
        inputArea.setText("10\n-3\n7\n0\n-15\n42\n8\n-1\n100\n25\n-7\n3");

        VBox leftPane = new VBox(8, lblInput, inputArea);
        leftPane.setPadding(new Insets(12));

        // ─── Центр: кнопка ───────────────────────────────────────────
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

        // ─── Правая панель: вывод ────────────────────────────────────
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

        // Стиль ячеек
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

        // ─── Статус-бар ──────────────────────────────────────────────
        lblStatus = new Label("Готово к работе");
        lblStatus.setStyle("-fx-text-fill: #888; -fx-font-size: 11px; -fx-padding: 4 16;");

        // ─── Сборка layout ───────────────────────────────────────────
        HBox mainContent = new HBox(leftPane, centerPane, rightPane);
        HBox.setHgrow(leftPane, Priority.ALWAYS);
        mainContent.setStyle("-fx-background-color: #12121f;");

        VBox root = new VBox(header, mainContent, lblStatus);
        VBox.setVgrow(mainContent, Priority.ALWAYS);
        root.setStyle("-fx-background-color: #12121f;");

        // ─── Обработчики ─────────────────────────────────────────────
        btnProcess.setOnAction(e -> handleProcess());
        btnClear.setOnAction(e -> {
            inputArea.clear();
            outputList.getItems().clear();
            lblStatus.setText("Очищено");
        });

        // ─── Сцена ───────────────────────────────────────────────────
        Scene scene = new Scene(root, 780, 480);
        stage.setTitle("Lab4 — DataProcessing (JavaFX)");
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

        // 1. Получить строки из TextArea
        String[] lines = text.split("\\n");

        // 2. Вызвать тот же DataProcessor что и в консольном приложении
        DataProcessor processor = new DataProcessor();
        String[] result = processor.processPipeline(lines);

        // 3. Отобразить результаты в ListView
        outputList.getItems().clear();
        if (result.length == 0) {
            outputList.getItems().add("(нет положительных чисел)");
            lblStatus.setText("Обработано. Положительных чисел не найдено.");
        } else {
            for (String s : result) {
                outputList.getItems().add(s);
            }
            lblStatus.setText("✅ Обработано: " + lines.length
                    + " входных → " + result.length + " результатов");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
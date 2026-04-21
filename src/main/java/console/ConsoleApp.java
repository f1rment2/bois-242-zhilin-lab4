package console;

import core.DataProcessor;
import core.FileUtils;
import models.InputArgs;

import java.util.List;

public class ConsoleApp {

    public static void main(String[] args) {
        System.out.println("=== Lab4 DataProcessing — Консольное приложение ===");

        // 1. Разбор аргументов
        InputArgs inputArgs = new InputArgs(args);

        if (!inputArgs.isValid()) {
            inputArgs.printUsage();

            // Для удобства тестирования — запуск с дефолтными значениями
            System.out.println("\n[Демо-режим] Используем test/input01.txt");
            runWithFile("test/input01.txt", "output/result.txt");
            return;
        }

        String outputPath = inputArgs.hasOutputFile()
                ? inputArgs.getOutputFile()
                : "output/result.txt";

        runWithFile(inputArgs.getInputFile(), outputPath);
    }

    private static void runWithFile(String inputPath, String outputPath) {
        try {
            // 2. Загрузка данных из файла
            System.out.println("\n📂 Чтение файла: " + inputPath);
            List<String> lines = FileUtils.readLines(inputPath);
            String[] input = FileUtils.listToArray(lines);

            System.out.println("Входные данные (" + input.length + " значений):");
            for (String s : input) System.out.println("  " + s);

            // 3. Обработка через DataProcessor
            DataProcessor processor = new DataProcessor();
            String[] result = processor.processPipeline(input);

            // 4. Вывод результатов в консоль
            System.out.println("\nРезультат после обработки (" + result.length + " значений):");
            System.out.println("(фильтр: только положительные → возведены в квадрат)");
            for (String s : result) System.out.println("  " + s);

            // 5. Запись в файл
            FileUtils.writeLines(outputPath, result);
            System.out.println("\n✅ Результат сохранён в: " + outputPath);

        } catch (Exception e) {
            System.err.println("❌ Ошибка: " + e.getMessage());
        }
    }
}
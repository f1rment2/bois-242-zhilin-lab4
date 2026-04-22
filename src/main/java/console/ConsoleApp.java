package console;

import core.DataProcessor;
import core.FileUtils;
import models.InputArgs;

import java.util.List;

public class ConsoleApp {

    public static void main(String[] args) {
        System.out.println("=== Lab4 DataProcessing — Консольное приложение ===");
        System.out.println("Вариант 5: числа, встречающиеся >= n раз\n");

        InputArgs inputArgs = new InputArgs(args);

        if (!inputArgs.isValid()) {
            inputArgs.printUsage();
            System.out.println("\n[Демо-режим] Используем test/input01.txt, n=2");
            runWithFile("test/input01.txt", "output/result.txt", 2);
            return;
        }

        String outputPath = inputArgs.hasOutputFile()
                ? inputArgs.getOutputFile()
                : "output/result.txt";

        runWithFile(inputArgs.getInputFile(), outputPath, inputArgs.getThreshold());
    }

    private static void runWithFile(String inputPath, String outputPath, int n) {
        try {
            System.out.println("📂 Чтение файла: " + inputPath);
            List<String> lines = FileUtils.readLines(inputPath);
            String[] input = FileUtils.listToArray(lines);

            System.out.println("Входные данные (" + input.length + " значений):");
            for (String s : input) System.out.println("  " + s);

            DataProcessor processor = new DataProcessor(n);
            String[] result = processor.processPipeline(input);

            System.out.println("\nПорог повторений: n = " + n);
            System.out.println("Результат (" + result.length + " значений):");
            System.out.println("(числа, встречающиеся >= " + n + " раз, без дубликатов)");
            for (String s : result) System.out.println("  " + s);

            FileUtils.writeLines(outputPath, result);
            System.out.println("\n✅ Результат сохранён в: " + outputPath);

        } catch (Exception e) {
            System.err.println("❌ Ошибка: " + e.getMessage());
        }
    }
}
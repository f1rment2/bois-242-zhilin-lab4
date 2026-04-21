package core;

import java.util.ArrayList;
import java.util.List;

public class DataProcessor {

    /**
     * Главный конвейер: String[] → обработка → String[]
     * Используется и в консольном, и в графическом приложении.
     */
    public String[] processPipeline(String[] input) {
        // 1. Строки → числа (с обработкой ошибок)
        List<Double> numbers = stringsToDoubles(input);

        // 2. Основная обработка данных
        List<Double> processed = processData(numbers);

        // 3. Числа → строки
        return doublesToStrings(processed);
    }

    /**
     * Бизнес-логика: оставить только положительные числа и возвести в квадрат.
     */
    public List<Double> processData(List<Double> input) {
        List<Double> result = new ArrayList<>();
        for (Double number : input) {
            if (number > 0) {
                result.add(number * number);
            }
        }
        return result;
    }

    /**
     * Преобразование строк в числа.
     * Строки, которые не удаётся распарсить — пропускаются.
     */
    public List<Double> stringsToDoubles(String[] strings) {
        List<Double> result = new ArrayList<>();
        for (String s : strings) {
            if (s == null) continue;
            String trimmed = s.trim();
            if (trimmed.isEmpty()) continue;
            try {
                result.add(Double.parseDouble(trimmed));
            } catch (NumberFormatException e) {
                System.err.println("Пропущена строка (не число): \"" + trimmed + "\"");
            }
        }
        return result;
    }

    /**
     * Преобразование чисел в строки.
     * Целые числа выводятся без дробной части.
     */
    public String[] doublesToStrings(List<Double> doubles) {
        String[] result = new String[doubles.size()];
        for (int i = 0; i < doubles.size(); i++) {
            double val = doubles.get(i);
            // Если число целое — убираем ".0"
            if (val == Math.floor(val) && !Double.isInfinite(val)) {
                result[i] = String.valueOf((long) val);
            } else {
                result[i] = String.valueOf(val);
            }
        }
        return result;
    }
}
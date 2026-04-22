package models;

public class InputArgs {

    private String inputFile;
    private String outputFile;
    private int threshold = 2;

    public InputArgs(String[] args) {
        parse(args);
    }

    private void parse(String[] args) {
        for (int i = 0; i < args.length - 1; i++) {
            if ("-i".equals(args[i])) {
                inputFile = args[i + 1];
            } else if ("-o".equals(args[i])) {
                outputFile = args[i + 1];
            } else if ("-n".equals(args[i])) {
                try {
                    threshold = Integer.parseInt(args[i + 1]);
                } catch (NumberFormatException e) {
                    System.err.println("Некорректное значение n, используется 2");
                }
            }
        }
    }

    public boolean isValid() {
        return inputFile != null && !inputFile.isEmpty();
    }

    public String getInputFile()   { return inputFile; }
    public String getOutputFile()  { return outputFile; }
    public int    getThreshold()   { return threshold; }
    public boolean hasOutputFile() { return outputFile != null && !outputFile.isEmpty(); }

    public void printUsage() {
        System.out.println("Использование: java -jar app.jar -i <входной файл> [-o <выходной файл>] [-n <порог>]");
        System.out.println("Пример: java -jar app.jar -i test/input01.txt -o output/result.txt -n 2");
    }
}
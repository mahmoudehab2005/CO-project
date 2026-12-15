import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;

public class Parser {
    private String[][] instructions = new String[0][0];
    private Map<String, Integer> labels = new HashMap<>();
    private int[] lineNumbers = new int[0];

    public void parseFile(String filePath) {
        List<String> lines;
        try {
            lines = Files.readAllLines(Paths.get(filePath));
        } catch (NoSuchFileException e) {
            System.out.println("Error: File not found: " + filePath);
            System.exit(1);
            return;
        } catch (IOException e) {
            System.out.println("Error: Cannot read file: " + filePath);
            System.exit(1);
            return;
        }

        instructions = new String[lines.size()][];
        lineNumbers = new int[lines.size()];
        labels.clear();
        int count = 0;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int comment = line.indexOf(';');
            if (comment != -1) {
                line = line.substring(0, comment);
            }
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }

            // A label points to the next instruction and takes no space.
            if (line.endsWith(":")) {
                String label = line.substring(0, line.length() - 1).trim().toUpperCase(Locale.ROOT);
                if (label.isEmpty() || labels.containsKey(label)) {
                    System.out.println("Error [Line " + (i + 1) + "]: Empty or duplicate label.");
                    System.exit(1);
                }
                labels.put(label, count);
                continue;
            }

            String[] parts = line.split("\\s+", 2);
            String opcode = parts[0].toUpperCase(Locale.ROOT);
            if (parts.length == 1) {
                instructions[count] = new String[] {opcode};
            } else {
                String[] operands = parts[1].split(",", -1);
                instructions[count] = new String[operands.length + 1];
                instructions[count][0] = opcode;
                for (int j = 0; j < operands.length; j++) {
                    String operand = operands[j].trim();
                    if (operand.isEmpty() || operand.contains(" ") || operand.contains("\t")) {
                        System.out.println("Error [Line " + (i + 1) + "]: Check commas between operands.");
                        System.exit(1);
                    }
                    instructions[count][j + 1] = operand;
                }
            }
            lineNumbers[count] = i + 1;
            count++;
        }

        // Skip unused slots left by comments, labels and blank lines.
        instructions = Arrays.copyOf(instructions, count);
        lineNumbers = Arrays.copyOf(lineNumbers, count);
    }

    public String[][] getInstructions() {
        return instructions;
    }

    public Map<String, Integer> getLabels() {
        return labels;
    }

    public int[] getLineNumbers() {
        return lineNumbers;
    }
}

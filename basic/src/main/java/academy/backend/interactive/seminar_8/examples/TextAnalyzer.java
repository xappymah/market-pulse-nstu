package academy.backend.interactive.seminar_8.examples;

public class TextAnalyzer {

    public int countWords(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return text.trim().split("\\s+").length;
    }

    public String acronym(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        for (String word : text.trim().split("\\s+")) {
            result.append(Character.toUpperCase(word.charAt(0)));
        }
        return result.toString();
    }
}

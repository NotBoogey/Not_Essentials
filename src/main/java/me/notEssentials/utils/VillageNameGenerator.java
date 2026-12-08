package me.notEssentials.utils;

import java.util.Random;
import java.util.Set;

public final class VillageNameGenerator {

    private static final Random RANDOM = new Random();

    private static final String[] PREFIXES = {
            "Oak", "Stone", "Silver", "Briar", "Frost", "Sun", "Ash", "River", "Iron", "Dawn",
            "Green", "Gold", "Shadow", "Mist", "Storm", "Pine", "Maple", "Cedar", "Birch", "Willow",
            "Amber", "Crystal", "Copper", "Bright", "Dark", "High", "Low", "Deep", "Fair", "Wild",
            "Red", "White", "Blue", "Black", "Grey", "Swift", "Quiet", "Old", "New", "North"
    };

    private static final String[] ROOTS = {
            "wood", "brook", "ford", "vale", "hollow", "stead", "haven", "ridge", "field", "crest",
            "watch", "gate", "bridge", "mill", "well", "fall", "spring", "meadow", "glen", "hill",
            "cliff", "rock", "creek", "pond", "lake", "marsh", "moor", "fen", "heath", "grove",
            "glade", "thorn", "moss", "fern", "reed", "hearth", "keep", "hall", "port", "bay"
    };

    private static final String[] SUFFIXES = {
            "", "", "", "ton", "ham", "wick", "shire", "ford", "stead", "ville",
            "burg", "haven", "crest", "wood", "vale", "brook", "dale", "moor", "holm", "thorpe"
    };

    private static final String[] CONSONANTS = {"b", "c", "d", "f", "g", "h", "k", "l", "m", "n", "p", "r", "s", "t", "v", "w"};
    private static final String[] VOWELS = {"a", "e", "i", "o", "u"};
    private static final String[] COLORS = {
            "<aqua>", "<green>", "<gold>", "<light_purple>", "<yellow>",
            "<#00D4FF>", "<#55FF55>", "<#FFAA00>", "<#FF55FF>", "<#55FFFF>"
    };

    private VillageNameGenerator() {
    }

    public static String generateUnique(Set<String> usedNames) {
        for (int attempt = 0; attempt < 200; attempt++) {
            String name = COLORS[RANDOM.nextInt(COLORS.length)]
                    + PREFIXES[RANDOM.nextInt(PREFIXES.length)]
                    + ROOTS[RANDOM.nextInt(ROOTS.length)]
                    + SUFFIXES[RANDOM.nextInt(SUFFIXES.length)];
            if (!usedNames.contains(name)) {
                return name;
            }
        }

        // Phonetic fallback if combinatorial space is exhausted
        while (true) {
            StringBuilder sb = new StringBuilder();
            int syllables = 2 + RANDOM.nextInt(2);
            for (int i = 0; i < syllables; i++) {
                sb.append(CONSONANTS[RANDOM.nextInt(CONSONANTS.length)]);
                sb.append(VOWELS[RANDOM.nextInt(VOWELS.length)]);
                if (RANDOM.nextBoolean()) {
                    sb.append(CONSONANTS[RANDOM.nextInt(CONSONANTS.length)]);
                }
            }
            String raw = sb.toString();
            String name = COLORS[RANDOM.nextInt(COLORS.length)]
                    + Character.toUpperCase(raw.charAt(0)) + raw.substring(1);
            if (!usedNames.contains(name)) {
                return name;
            }
        }
    }
}

package sorting;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

interface Parsable {
    void addFromString(String s);
    void sort(String sortingType);
    String output();
}

abstract class DataTypeParser<T extends Comparable<? super T>> implements Parsable{
    protected ArrayList<T> list = new ArrayList<>();
    protected ArrayList<Map.Entry<T, Long[]>> sortedByCount = new ArrayList<>();
    protected String sortingType = "natural";
    protected String outputType = "numbers";

    abstract public void addValue(T value);
    abstract protected T parse(String s);

    public final void addFromString(String s) {
        addValue(parse(s));
    }

    public int getCount() {
        return list.size();
    }

    public T getMax() {
        return list.getLast();
    }

    public long getMaxCount() {
        return list
                .stream()
                .filter(i-> i== getMax())
                .count();
    }

    public long getMaxPercentage() {
        return (int) ((double) getMaxCount() / getCount() * 100);
    }

    public void sort(String sortingType) {
        this.sortingType = sortingType;
        if (this.sortingType.equals("byCount")) {
            sortByCount();
        } else {
            sortByNaturalOrder();
        }
    }

    public String output() {
        String output = "";
        if (sortingType.equals("natural")) {
            output = String.format("Total %s: %d.%n" +
                            "Sorted data: %s",
                    outputType,
                    getCount(),
                    getList().stream()
                            .map(String::valueOf)
                            .reduce("", (acc, nxt) -> acc + nxt + (outputType.equals("lines") ? "\n" : " "))
            );
        } else {
            output = String.format("Total %s: %d.%n" +
                            "%s",
                    outputType,
                    getCount(),
                    getSortByCount()
                            .stream()
                            .map(entry -> String.valueOf(entry.getKey()) + ": " + entry.getValue()[0] + " times, " + entry.getValue()[1] +"%")
                            .reduce("", (acc, nxt) -> acc + nxt + "\n")

            ).trim();
        }
        return output;
    }
    abstract protected void sortByNaturalOrder();

    protected ArrayList<T> getList() {
        return list;
    }

    protected ArrayList<Map.Entry<T, Long[]>> getSortByCount() {
        return sortedByCount;
    }

    protected void sortByCount() {
         sortedByCount = list.stream()
        .collect(Collectors.collectingAndThen(
                Collectors.groupingBy(Function.identity(),Collectors.counting()),
                m -> m.entrySet().stream()
                        .map(e -> {
                            long percent = (int) ((double) e.getValue() / getCount() * 100);
                            return new AbstractMap.SimpleEntry<>(e.getKey(), new Long[]{e.getValue(), percent});
                        })
                        .collect(Collectors.toCollection(ArrayList::new))

        ));
         sortedByCount.sort((ent1, ent2) -> ent2.getValue()[0] < ent1.getValue()[0] ? 1 :ent2.getValue()[0] > ent1.getValue()[0] ? -1 : ent1.getKey().compareTo(ent2.getKey()));
    }
}

class LongParser extends DataTypeParser<Long> {

    @Override
    protected Long parse(String s) {
        return Long.valueOf(s);
    }

    @Override
    public void addValue(Long value) {
        list.add(value);
    }

    @Override
    public void sortByNaturalOrder() {
        list.sort(Comparator.naturalOrder());
    }
}

class IntegerParser extends DataTypeParser<Integer> {

    @Override
    protected Integer parse(String s) {
        return Integer.valueOf(s);
    }

    @Override
    public void addValue(Integer value) {
        list.add(value);
    }

    @Override
    public void sortByNaturalOrder() {
        list.sort(Comparator.naturalOrder());
    }
}

class LineParser extends DataTypeParser<String> {
    protected String outputType = "line";

    @Override
    protected String parse(String s) {
        return s;
    }

    @Override
    public void addValue(String value) {
        list.add(value);
    }

    @Override
    public void sortByNaturalOrder() {
        list.sort((fst, snd) -> Integer.compare(fst.length(), snd.length()));
    }
}

class WordParser extends DataTypeParser<String> {

    protected String outputType = "word";

    @Override
    protected String parse(String s) {
        return s;
    }

    @Override
    public void addValue(String value) {
        list.add(value);
    }
    @Override
    public void sortByNaturalOrder() {
        list.sort((fst, snd) -> Integer.compare(fst.length(), snd.length()));
    }
}

class ArgParser {
    private static final ArrayList<String> ALLOWED_ARGS = new ArrayList<>(List.of("-dataType", "-sortingType"));

    private ArrayList<AbstractMap.SimpleEntry<String, Optional<String>>> args = new ArrayList<>();

    public ArgParser(String[] args) throws IllegalArgumentException {
        for (String arg : args) {
            if (arg.startsWith("-")) {
                if (!ALLOWED_ARGS.contains(arg)) {
                    System.out.println("\"" + arg + "\" is not a valid parameter. It will be skipped.");
                }

                AbstractMap.SimpleEntry<String, Optional<String>> entry = new AbstractMap.SimpleEntry<>(arg, Optional.empty());
                this.args.add(entry);

            } else {
                this.args.getLast().setValue(Optional.of(arg));
            }
        }
        for (AbstractMap.SimpleEntry<String, Optional<String>> arg : this.args) {
            if (arg.getValue().isEmpty()) {
                throw new IllegalArgumentException("No " +(arg.getKey().equals("-dataType") ? " data type" : "sorting type") + " defined!");
            }
        }
    }
    public Optional<String> get(String key) {
        Optional<AbstractMap.SimpleEntry<String, Optional<String>>> first = args.stream()
                .filter(arg -> arg.getKey().equals(key))
                .findFirst();

        if (first.isEmpty()) {
            return Optional.empty();
        }

        if (first.get().getValue().isEmpty()) {
            return Optional.of("");
        }

        return first.get().getValue();

    }

    public String getOrDefault(String key, String defaultString) {
        Optional<AbstractMap.SimpleEntry<String, Optional<String>>> first = args.stream()
                .filter(arg -> arg.getKey().equals(key))
                .findFirst();

        if (first.isEmpty()) {
            return defaultString;
        }

        if (first.get().getValue().isEmpty()) {
            return "";
        }

        return first.get().getValue().get();
    }
}

public class Main {

    public static void main(final String[] args) {
        try {
            ArgParser argParser = new ArgParser(args);

            String dataType = argParser.getOrDefault("-dataType", "word");
            String sortingType = argParser.getOrDefault("-sortingType", "natural");
            Optional<String> inputFile = argParser.get("-inputFile");
            Optional<String> outputFile = argParser.get("-outputFile");



            parse(dataType, sortingType, inputFile, outputFile);
        } catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private static void parse(String dataType, String sortingType, Optional<String> inputFile, Optional<String> outputFile) throws FileNotFoundException {
        Parsable parser;
        Scanner scanner = new Scanner(System.in);

        if (inputFile.isPresent()) {
            File file = new File(inputFile.get());
            scanner = new Scanner(file);
        }

        switch (dataType) {
            case "line" -> {
                parser = new LineParser();
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    parser.addFromString(line);
                }
            }
            case "long" -> {
                parser = new LongParser();
                while (scanner.hasNext()) {
                    String str = scanner.next();
                    try {
                        parser.addFromString(String.valueOf(str));
                    } catch (NumberFormatException e) {
                        System.out.println("\"" +str + "\" is not a long. It will be skipped.");
                    }
                }
            }
            case "integers" -> {
                parser = new IntegerParser();
                while (scanner.hasNext()) {
                    int number = scanner.nextInt();
                    parser.addFromString(String.valueOf(number));
                }
            }
            default -> {
                parser = new WordParser();
                while (scanner.hasNext()) {
                    String word = scanner.next();
                    parser.addFromString(word);
                }
            }
        }
        parser.sort(sortingType);
        if (outputFile.isPresent()) {
            try (FileWriter fileWriter = new FileWriter(outputFile.get())) {
                fileWriter.write(parser.output());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            System.out.println(parser.output());
        }
    }
}

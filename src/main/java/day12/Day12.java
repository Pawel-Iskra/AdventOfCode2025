package day12;

import utils.MyUtils;

import java.util.*;

public class Day12 {

    private static final char SHAPE_ICON = '#';
    private static final String SMALL_X = "x";
    private static final String COLON = ":";
    private static final List<Region> REGION_LIST = new ArrayList<>();
    private static final Map<Integer, char[][]> PRESENT_SHAPES_MAP = new HashMap<>();

    private record Region(int rows, int cols, int[] presentsCount) {
        @Override
        public String toString() {
            return "Region{" +
                    "rows=" + rows +
                    ", cols=" + cols +
                    ", presentsCount=" + Arrays.toString(presentsCount) +
                    '}';
        }
    }

    private static void prepareData(List<String> inputLines) {
        boolean readShape = false;
        int index = -1;
        List<char[]> shapeAsList = new ArrayList<>();
        for (String line : inputLines) {
            if (!line.contains(SMALL_X) && line.contains(COLON)) {
                index = Integer.parseInt(line.replaceAll("[^0-9]", ""));
                readShape = true;
                continue;
            }
            if (line.isBlank() && readShape) {
                char[][] shapeArray = shapeAsList.toArray(char[][]::new);
                PRESENT_SHAPES_MAP.put(index, shapeArray);
                shapeAsList = new ArrayList<>();
                readShape = false;
                continue;
            }
            if (readShape) {
                shapeAsList.add(line.strip().toCharArray());
            }
            if (line.contains(SMALL_X) && line.contains(COLON)) {
                String[] lineParts = line.split(COLON);
                String[] rowsCols = lineParts[0].split(SMALL_X);
                int rows = Integer.parseInt(rowsCols[1]);
                int cols = Integer.parseInt(rowsCols[0]);
                int[] presentsCounts = Arrays.stream(lineParts[1].split(" "))
                        .filter(currentPart -> !currentPart.isBlank())
                        .map(Integer::parseInt)
                        .mapToInt(Integer::intValue)
                        .toArray();
                REGION_LIST.add(new Region(rows, cols, presentsCounts));
            }
        }
        System.out.println("REGION_LIST = " + REGION_LIST);
        System.out.println("PRESENT_SHAPES_MAP = ");
        PRESENT_SHAPES_MAP.forEach(
                (key, value) -> System.out.println(key + ": " + Arrays.deepToString(value))
        );
    }


    static void partOne() {
        int pressesCount = 0;

        System.out.println("PART I: pressesCount = " + pressesCount);
    }
    // 777 to high
    // 432 to low


    static void partTwo() {
        int pressesCount = 0;

        System.out.println("PART II: pressesCount = " + pressesCount);
    }


    static void main() {
        String pathToInputFile = "src/main/resources/day12.txt";
        List<String> inputLines = MyUtils.getInputLines(pathToInputFile);

        prepareData(inputLines);
        partOne();
        partTwo();
    }
}

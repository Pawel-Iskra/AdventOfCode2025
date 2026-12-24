package day12;

import utils.MyUtils;

import java.util.*;

public class Day12 {

    private static final char SHAPE_ICON = '#';
    private static final String SMALL_X = "x";
    private static final String COLON = ":";
    private static final List<Region> REGION_LIST = new ArrayList<>();
    private static final Map<Integer, List<Shape>> PRESENT_SHAPES_MAP = new HashMap<>();

    private record Region(int rows, int cols, int[] presentsCount) {
    }

    private record Placement(BitSet cellsInRegion) {
    }

    private record Shape(char[][] shape) {
        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Shape(char[][] otherShape))) return false;
            return Objects.deepEquals(shape, otherShape);
        }

        @Override
        public int hashCode() {
            return Arrays.deepHashCode(shape);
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
                PRESENT_SHAPES_MAP.put(index, getRotatedAndReflected(shapeArray));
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
    }

    private static List<BitSet> getBitSets(List<Shape> shapes) {
        List<BitSet> bitSetList = new ArrayList<>();
        for (Shape shape : shapes) {
            char[][] shapeAsArr = shape.shape();
            int size = shapeAsArr.length;
            BitSet bitSet = new BitSet(size * size);
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    if (shapeAsArr[i][j] == SHAPE_ICON) bitSet.set(i * size + j);
                }
            }
            bitSetList.add(bitSet);
        }
        return bitSetList;
    }

    private static List<Shape> getRotatedAndReflected(char[][] shape) {
        Set<Shape> rotationsAndReflections = new HashSet<>();
        rotationsAndReflections.add(new Shape(shape));
        int size = shape.length;
        char[][] newShape = new char[size][size];
        for (int i = 0; i < 4; i++) { // rotations to right (row, col) -> (col, height -1 - row)

            for (int row = 0; row < size; row++) {
                for (int col = 0; col < size; col++) {
                    newShape[col][size - 1 - row] = shape[row][col];
                }
            }
            rotationsAndReflections.add(new Shape(newShape));

            // reflection left-right: (row, col) -> (row, width -1 -col)
            char[][] reflection = new char[size][size];
            for (int row = 0; row < size; row++) {
                for (int col = 0; col < size; col++) {
                    reflection[row][size - 1 - col] = newShape[row][col];
                }
            }
            rotationsAndReflections.add(new Shape(reflection));

            shape = newShape;
            newShape = new char[size][size];
        }
        return rotationsAndReflections.stream().toList();
    }

    private static List<Placement> generatePresentPlacementsInRegion(int rows, int cols, int presentId) {
        List<Placement> placementList = new ArrayList<>();
        for (Shape presentShape : PRESENT_SHAPES_MAP.get(presentId)) {
            char[][] shapeAsArr = presentShape.shape();
            int presentSize = shapeAsArr.length;

            for (int row = 0; row < rows - presentSize; row++) {
                for (int col = 0; col < cols - presentSize; col++) {
                    BitSet cellsInRegion = new BitSet(rows * cols);

                    for (int presentShapeRow = 0; presentShapeRow < shapeAsArr.length; presentShapeRow++) {
                        for (int presentShapeCol = 0; presentShapeCol < shapeAsArr[presentShapeRow].length; presentShapeCol++) {
                            if (shapeAsArr[presentShapeRow][presentShapeCol] == SHAPE_ICON) {
                                int indexInRegion = (row + presentShapeRow) * cols + (col + presentShapeCol);
                                cellsInRegion.set(indexInRegion);
                            }
                        }
                    }
                    placementList.add(new Placement(cellsInRegion));
                }
            }
        }
        return placementList;
    }


    private static boolean checkRegion(Region region) {
        int rows = region.rows();
        int cols = region.cols();
        int presentAreaSize = 3;
//        int[] presentsCount = region.presentsCount();

        int presentsBlocks = Arrays.stream(region.presentsCount()).sum();
        int availableBlocks = (rows / presentAreaSize) * (cols / presentAreaSize);
        return presentsBlocks <= availableBlocks; // looks like enough to check
    }


    static void partOne() {
        int counter = 0;
        for (Region region : REGION_LIST) {
            if (checkRegion(region)) counter++;
        }
        System.out.println("PART I: counter = " + counter);
    }


    static void partTwo() {
        // nothing to solve
        System.out.println("PART II: click button");
    }


    static void main() {
        String pathToInputFile = "src/main/resources/day12.txt";
        List<String> inputLines = MyUtils.getInputLines(pathToInputFile);

        prepareData(inputLines);
        partOne();
        partTwo();
    }
}

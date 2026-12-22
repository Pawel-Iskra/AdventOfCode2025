package day10;

import utils.MyUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Day10 {

    private static final List<Machine> MACHINE_LIST = new ArrayList<>();


    private static void prepareData(List<String> inputLines) {
        for (String line : inputLines) {
            String[] lineParts = line.split(" ");
            char[] lightDiagram = lineParts[0]
                    .substring(1, lineParts[0].length() - 1)
                    .toCharArray();

            int lastIndex = lineParts.length - 1;
            List<Integer> joltageConfig = extractIntegerListFromBrackets(lineParts[lastIndex]);

            List<List<Integer>> buttonList = new ArrayList<>();
            for (int i = 1; i < lastIndex; i++) {
                List<Integer> button = extractIntegerListFromBrackets(lineParts[i]);
                buttonList.add(button);
            }
            MACHINE_LIST.add(new Machine(lightDiagram, buttonList, joltageConfig));
        }
    }

    private static List<Integer> extractIntegerListFromBrackets(String intsInBracketsString) {
        return Arrays.stream(intsInBracketsString.replaceAll("[^0-9,]", "").split(","))
                .map(Integer::parseInt)
                .toList();
    }


    static void partOne() {
        int pressesCount = 0;
        for (Machine machine : MACHINE_LIST) {
            pressesCount += machine.getFewestPressesToGetTargetLightDiagram();
        }
        System.out.println("PART I: pressesCount = " + pressesCount);
    }


    static void partTwo() {
        int pressesCount = 0;
        for (Machine machine : MACHINE_LIST) {
            pressesCount += machine.getFewestPressesToGetTargetJoltageConfig();

        }
        System.out.println("PART II: pressesCount = " + pressesCount);
    }


    static void main() {
        String pathToInputFile = "src/main/resources/day10.txt";
        List<String> inputLines = MyUtils.getInputLines(pathToInputFile);

        prepareData(inputLines);
        partOne();
        partTwo();
    }
}

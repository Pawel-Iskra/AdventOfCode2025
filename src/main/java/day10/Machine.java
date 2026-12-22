package day10;

import java.util.Arrays;
import java.util.List;

public class Machine {

    private static final char LIGHT_ON = '#';
    private static final char LIGHT_OFF = '.';

    private final int buttons;
    private final char[] targetLightDiagram;
    private final int[] tagetJoltageConfig;
    private final List<List<Integer>> buttonList;

    public Machine(char[] targetLightDiagram, List<List<Integer>> buttonList, List<Integer> tagetJoltageConfig) {
        this.targetLightDiagram = targetLightDiagram;
        this.buttonList = buttonList;
        this.buttons = buttonList.size();
        this.tagetJoltageConfig = tagetJoltageConfig.stream()
                .mapToInt(Integer::intValue)
                .toArray();
    }


    public int getFewestPressesToGetTargetLightDiagram() {
        int minPresses = Integer.MAX_VALUE;
        int[][] buttonCombinations = getAllButtonPressesCombinations();

        for (int[] currentCombination : buttonCombinations) {
            char[] currentDiagram = getInitialLightDiagram();
            int pressCount = 0;

            for (int i = 0; i < buttons; i++) {
                if (currentCombination[i] == 1) {
                    pressLightButton(currentDiagram, buttonList.get(i));
                    pressCount++;
                }
            }
            if (checkIfLightDiagramIsEqualToTarget(currentDiagram)) {
                minPresses = Math.min(minPresses, pressCount);
            }
        }
        return minPresses;
    }


    public int getFewestPressesToGetTargetJoltageConfig() {
        int minPresses = Integer.MAX_VALUE;

        // Z3 ?

        return minPresses;
    }


    private void pressJoltageButton(int[] currentJoltageConfig, List<Integer> button) {
        for (int currentButtonPart : button) {
            currentJoltageConfig[currentButtonPart]++;
        }
    }

    private int[] getInitialJoltageConfig() {
        return new int[tagetJoltageConfig.length]; // counters are all initially set to zero.
    }

    private char[] getInitialLightDiagram() {
        char[] initialLightDiagram = new char[targetLightDiagram.length];
        Arrays.fill(initialLightDiagram, LIGHT_OFF); // indicator lights are all initially off.
        return initialLightDiagram;
    }

    private int[][] getAllButtonPressesCombinations() {
        int combinations = (int) Math.pow(2, buttons);
        int[][] result = new int[combinations][buttons];

        for (int i = 0; i < combinations; i++) {
            int value = i;
            for (int j = buttons - 1; j >= 0; j--) {
                result[i][j] = value % 2;
                value /= 2;
            }
        }
        return result;
    }
    // each row is now binary representation of numbers from 0 to 2^size
    // which means the result is all possible 0/1 combinations in the given size


    private void pressLightButton(char[] diagram, List<Integer> button) {
        for (int lightNumber : button) {
            if (diagram[lightNumber] == LIGHT_OFF) {
                diagram[lightNumber] = LIGHT_ON;
            } else {
                diagram[lightNumber] = LIGHT_OFF;
            }
        }
    }

    private boolean checkIfLightDiagramIsEqualToTarget(char[] currentLightDiagram) {
        return Arrays.equals(targetLightDiagram, currentLightDiagram);
    }

    private boolean checkIfJoltageConfigIsEqualToTarget(int[] currentJoltageConfig) {
        return Arrays.equals(tagetJoltageConfig, currentJoltageConfig);
    }


    @Override
    public String toString() {
        return "\nMachine{" +
                "lightDiagram='" + Arrays.toString(targetLightDiagram) + '\'' +
                ", buttonList=" + buttonList +
                ", joltageReq='" + tagetJoltageConfig + '\'' +
                '}';
    }
}

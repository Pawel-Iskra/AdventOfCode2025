package day10;

import com.microsoft.z3.*;

import java.util.ArrayList;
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
        int[][] buttonCombinations = getAllButtonPressesCombinations(); // 1-> pressed, 0-> not pressed

        for (int[] currentCombination : buttonCombinations) {
            char[] currentDiagram = getInitialLightDiagram();
            int pressCount = 0;

            for (int i = 0; i < buttons; i++) {
                if (currentCombination[i] == 1) { // 1->pressed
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

    // usage of Z3 optimizer
    public int getFewestPressesToGetTargetJoltageConfig() {
        try (Context context = new Context()) {
            Optimize optimizer = context.mkOptimize();

            IntExpr[] contextButtonPresses = new IntExpr[buttons];
            for (int i = 0; i < buttons; i++) {
                IntExpr buttonName = context.mkIntConst("p_" + i); // name
                contextButtonPresses[i] = buttonName;
                optimizer.Add(context.mkGe(buttonName, context.mkInt(0))); // value >= 0
            }

            int joltageCounters = tagetJoltageConfig.length;
            for (int joltageCounter = 0; joltageCounter < joltageCounters; joltageCounter++) {

                List<IntExpr> buttonsForJoltageCounter = new ArrayList<>();
                for (int i = 0; i < buttons; i++) {
                    if (buttonList.get(i).contains(joltageCounter)) {
                        buttonsForJoltageCounter.add(contextButtonPresses[i]);
                    }
                }

                IntExpr[] buttonsForJoltageCounterArray = new IntExpr[buttonsForJoltageCounter.size()];
                for (int i = 0; i < buttonsForJoltageCounter.size(); i++) {
                    buttonsForJoltageCounterArray[i] = buttonsForJoltageCounter.get(i);
                }
                optimizer.Add(context.mkEq(
                        context.mkAdd(buttonsForJoltageCounterArray), // sumOfButtonPresses
                        context.mkInt(tagetJoltageConfig[joltageCounter])
                ));
            }

            optimizer.MkMinimize(context.mkAdd(contextButtonPresses));
            if (optimizer.Check() == Status.SATISFIABLE) {
                Model model = optimizer.getModel();
                int sumOfPresses = 0;
                for (IntExpr buttonPreses : contextButtonPresses) {
                    int presses = ((IntNum) model.evaluate(buttonPreses, true)).getInt();
                    sumOfPresses += presses;
                }
                return sumOfPresses;
            }
            throw new IllegalStateException("No solution found. Optimizer status=" + optimizer.Check());
        }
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
    } // each row is now binary representation of numbers from 0 to 2^size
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

    private int[] getInitialJoltageConfig() {
        return new int[tagetJoltageConfig.length]; // counters are all initially set to zero.
    }

    private void pressJoltageButton(int[] currentJoltageConfig, List<Integer> button) {
        for (int currentButtonPart : button) {
            currentJoltageConfig[currentButtonPart]++;
        }
    }

}

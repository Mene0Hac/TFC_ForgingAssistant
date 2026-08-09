package Overplay;

import net.dries007.tfc.common.capabilities.forge.ForgeRule;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Objects;

public class RuleProcessor {
    public static List<String> searchProcess(int work,int target, ForgeRule[] rules) {

        int marker;
        String rules_result = "";
        String forg_result = "Not found";
        int min_steps = 100;
        boolean hit_flag = false;
        String rul = "";

        List<List<String>> rules_in_numbers = new ArrayList<>(); // for example -> [[-,hit],[-,15],[+,7]]
        List<Integer> hits_list = List.of(-3, -6, -9);

        try {
            for (ForgeRule rule : rules) {

                List<String> res = RuleProcessor.searchRule(rule.toString());
                if (Objects.equals(res.get(1), "hit")) {
                    hit_flag = true;
                }

                rules_in_numbers.add(res);
            }

            if (hit_flag) {
                for (int hit : hits_list) {
                    marker = hit;

                    for (List<String> rule : rules_in_numbers) {

                        if (!rul.equals("")){rul = ", " + rul;}

                        if (Objects.equals(rule.get(1), "hit")){
                            if (hit_flag){
                                hit_flag=false;
                                rul = hit + rul;
                            }else{
                                marker = marker - 6;
                                rul = "-6"+rul;
                            }
                        }else {
                            if (Objects.equals(rule.get(0), "+")){
                                marker = marker + Integer.parseInt(rule.get(1));
                                rul = "+"+ rule.get(1)+rul;
                            } else if (Objects.equals(rule.get(0), "-")) {
                                marker = marker - Integer.parseInt(rule.get(1));
                                rul = "-"+ rule.get(1)+rul;
                            }else{return List.of("Error in one of the rules","Null");}
                        }
                    }

                    marker = target - marker;

                    String res = RuleProcessor.minHit(work,marker);
                    int steps = RuleProcessor.countSteps(res);

                    if (steps < min_steps){
                        forg_result = res;
                        rules_result = rul;
                    }
                    rul = "";
                    hit_flag=true;
                }
            }else{
                marker = 0;
                for (List<String> rule : rules_in_numbers) {

                    if ((!rules_result.equals(""))&(!rules_result.equals("None"))){rules_result = ", " + rules_result ;}

                    if (Objects.equals(rule.get(0), "+")){
                        marker = marker + Integer.parseInt(rule.get(1));
                        rules_result = "+"+ rule.get(1)+rules_result;
                    } else if (Objects.equals(rule.get(0), "-")) {
                        marker = marker - Integer.parseInt(rule.get(1));
                        rules_result = "-"+ rule.get(1)+rules_result;
                    }else{return List.of("Error in one of the rules","Null");}
                }
                forg_result=RuleProcessor.minHit(work,target-marker);
            }

            return List.of(forg_result,rules_result);

        } catch (Exception e) {
            return List.of("Critical error","Error");
        }
    }
    public static String Optimizer(String input){

        if (input == null || input.trim().isEmpty()) {
            return "No Data";
        }

        String[] steps = input.split(",\\s*");
        StringBuilder result = new StringBuilder();

        String currentStep = steps[0];
        int count = 1;

        for (int i = 1; i < steps.length; i++) {

            if (steps[i].equals(currentStep)) {
                count++;
            } else {

                result.append(currentStep);
                if (count > 1) {
                    result.append("(x").append(count).append(")");
                }
                result.append(", ");

                currentStep = steps[i];
                count = 1;
            }
        }

        result.append(currentStep);
        if (count > 1) {
            result.append("(x").append(count).append(")");
        }
        return result.toString();
    }
    public static List<String> searchRule(String rule){

        String[] parts = rule.split("_");

        for (String part : parts){
            if (Objects.equals(part, "HIT")) return List.of("-","hit");
            else if (Objects.equals(part, "DRAW")) return List.of("-","15");
            else if (Objects.equals(part, "BEND")) return List.of("+","7");
            else if (Objects.equals(part, "PUNCH")) return List.of("+","2");
            else if (Objects.equals(part, "UPSET")) return List.of("+","13");
            else if (Objects.equals(part, "SHRINK")) return List.of("+","16");
        }
        return List.of("null","null");
    }
    public static String minHit(int work,int target) {
        if (work==target){
            return "No need";
        }

        int[] moves = {16, -15, 13, -9, 7, -6, -3, 2};

        List<Integer> queueSum = new ArrayList<>();
        List<String> queuePath = new ArrayList<>();
        Set<Integer> visited = new HashSet<>();

        queueSum.add(work);
        queuePath.add("");
        visited.add(0);

        int head = 0;

        final int MAX_ITERATIONS = 1000;

        while (head < queueSum.size()) {
            if (head > MAX_ITERATIONS) {
                return "Not found (limit exceeded)";
            }

            int currentSum = queueSum.get(head);
            String currentPath = queuePath.get(head);
            head++;

            if (currentSum == target) {
                return currentPath;
            }

            for (int i = 0; i < moves.length; i++) {
                int move = moves[i];
                int newSum = currentSum + move;

                if (!visited.contains(newSum)) {
                    visited.add(newSum);

                    // Формируем строку шагов
                    String moveStr = move > 0 ? "+" + move : String.valueOf(move);
                    String newPath = currentPath.isEmpty() ? moveStr : currentPath + ", " + moveStr;

                    queueSum.add(newSum);
                    queuePath.add(newPath);
                }
            }
        }

        return "Not found";
    }
    public static int countSteps(String path) {
        if (path == null || path.isEmpty() || path.startsWith("Не")) {
            return 0;
        }

        int stepsCount = 0;

        for (char c : path.toCharArray()) {

            if (c == '+' || c == '-') {
                stepsCount++;
            }
        }

        return stepsCount;
    }
}

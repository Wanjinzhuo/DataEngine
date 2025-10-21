package org.example;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CSVUpdater {

    public static void main(String[] args) {
        try {
            // 读取header文件，建立列名与索引的映射
            List<String> headers = readHeaders("C:\\repo\\header.txt");

            // 解析更新规则
            List<Map.Entry<String, String>> updateRules = parseUpdateRules("C:\\repo\\updaterule.txt");

            // 处理CSV文件
            processCSVFile("C:\\repo\\data.csv", headers, updateRules);

            System.out.println("CSV文件更新完成");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 读取header.txt文件，获取列名列表
     */
    private static List<String> readHeaders(String headerFile) throws IOException {
        List<String> headers = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(headerFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    headers.add(line);
                }
            }
        }
        return headers;
    }

    /**
     * 解析updaterule.txt文件，提取更新规则
     */
    private static List<Map.Entry<String, String>> parseUpdateRules(String ruleFile) throws IOException {
        List<Map.Entry<String, String>> rules = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(ruleFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    // 按引号分割，然后提取需要的部分
                    String[] parts = line.split("\"");
                    if (parts.length >= 4) {
                        // 第1个引号内容：parts[1] (fieldName)
                        // 第2个引号内容：parts[3] (invalidValue)
                        String fieldName = parts[1].trim();
                        String invalidValue = parts[3].trim();

                        // 添加到列表中，保留所有规则
                        rules.add(new AbstractMap.SimpleEntry<>(fieldName, invalidValue));
                    }
                }
            }
        }
        return rules;
    }




    /**
     * 处理CSV文件，应用更新规则
     */
    /**
     * 处理CSV文件，应用更新规则
     */
    /**
     * 处理CSV文件，应用更新规则
     */
    private static void processCSVFile(String csvFile, List<String> headers, List<Map.Entry<String, String>> updateRules)
            throws IOException {
        List<String> lines = new ArrayList<>();

        // 读取所有行
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(csvFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }

        // 处理数据行（除了第一行和最后一行）
        for (int i = 1; i < lines.size() - 1; i++) {
            lines.set(i, updateLine(lines.get(i), headers, updateRules));
        }

        // 写回文件
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(csvFile), StandardCharsets.UTF_8))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }


    /**
     * 更新单行数据
     */
    private static String updateLine(String line, List<String> headers, List<Map.Entry<String, String>> updateRules) {
        // 简单按逗号分割，实际CSV解析可能需要更复杂的处理
        String[] fields = line.split(",");

        // 遍历每个更新规则
        for (Map.Entry<String, String> rule : updateRules) {
            String fieldName = rule.getKey();
            String invalidValue = rule.getValue();

            // 查找对应的列索引
            int columnIndex = findColumnIndex(headers, fieldName);
            if (columnIndex != -1 && columnIndex < fields.length) {
                // 检查字段值是否匹配无效值（去除引号和空格）
                String fieldValue = fields[columnIndex].trim().replaceAll("^\"|\"$", "");
                fields[columnIndex] = getValidValue(fieldName);
            }
        }

        // 重新组合行数据
        return String.join(",", fields);
    }



    /**
     * 查找字段在header中的索引位置
     */
    private static int findColumnIndex(List<String> headers, String fieldName) {
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i).trim().equals(fieldName)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 根据字段名获取有效的默认值
     */
    private static String getValidValue(String fieldName) {
        // 根据字段类型返回合适的默认值
        switch (fieldName) {
            case "record type":
                return "\"01\"";
            case "clearing date":
                return "\"20250610\"";
            case "position account":
                return "\"HK CAPF CI\"";
            case "exchange id":
                return "\"HK\"";
            case "participant id":
                return "\"CAPF\"";
            case "account id":
                return "\"C1\"";
            case "instrument id ":
                return "\"HSIZ5\"";
            case "long":
                return "0";
            case "short":
                return "0";
            default:
                return "0";
        }
    }
}

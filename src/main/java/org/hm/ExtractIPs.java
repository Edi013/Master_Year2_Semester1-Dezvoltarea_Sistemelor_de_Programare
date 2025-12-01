package org.hm;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

// Hm 1 Ex 2

public class ExtractIPs {
    public static void main(String[] args) {
        String resourcePath = "Linux_2k.log";
        String outputDir = "src/output";
        String outputFile = outputDir + "/Linux2k_IP_stat.txt";

        String ipPattern = "\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b";
        // This regex says:
        // double \ means a \ but bypassed
        // \b = means a word separation, use it before and after the sequence to specify the limits of our sequence
        // \d{1,3} = string of 1 to 3 characters
        // \. = represents the value of dot as a string + the \ says it has no special meaning, just a string/char
        // (?: ... {number}) This allows the ... sequence to be searched for as many times as number says

        Pattern pattern = Pattern.compile(ipPattern);

        Map<String, Integer> ipCount = new HashMap<>();

        try {
            Files.createDirectories(Paths.get(outputDir));

            InputStream inputStream = ExtractIPs.class.getClassLoader().getResourceAsStream(resourcePath);
            if (inputStream == null) {
                System.err.println("Input file was not found: " + resourcePath);
                return;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String line;
            while ((line = reader.readLine()) != null) {
                Matcher matcher = pattern.matcher(line);
                while (matcher.find()) {
                    String ip = matcher.group();
                    ipCount.put(ip, ipCount.getOrDefault(ip, 0) + 1);
                }
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
                for (Map.Entry<String, Integer> entry : ipCount.entrySet()) {
                    writer.write(entry.getKey() + " " + entry.getValue());
                    writer.newLine();
                }
            }

            System.out.println("Output file present at " + outputFile);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}


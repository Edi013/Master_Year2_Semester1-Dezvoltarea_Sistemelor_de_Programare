package org.hm;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

// Hm 1 Ex 1

public class ApacheLogSplitter {

    public static void main(String[] args) {

        String inputFile = "src/main/resources/Apache_2k.log";
        String outputDir = "output/";
        Map<String, BufferedWriter> writers = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {

            File dir = new File(outputDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }


            String line;

            while ((line = br.readLine()) != null) {

                String keyword = extractKeyword(line);
                if (keyword == null) {
                    System.out.println("One malformed line was encountered in the log file :\n" + line);
                    continue;
                }

                writers.putIfAbsent(
                        keyword,
                        new BufferedWriter(new FileWriter(outputDir + "Apache_2k-" + keyword + ".log", true))
                );

                // Scrie linia în fișierul potrivit
                BufferedWriter bw = writers.get(keyword);
                bw.write(line);
                bw.newLine();
            }

            System.out.println("Log file parsed successfully.!");

        }catch (FileNotFoundException e) {
            System.out.println("Input file / The log file hasn't been found: " + e.getMessage());
            e.printStackTrace();
        }catch (IOException e) {
            System.out.println("The parsing process has stoped unexpectedly. Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            for (BufferedWriter bw : writers.values()) {
                try { bw.close(); }
                catch (IOException ignored) {}
            }
        }
    }

    private static String extractKeyword(String line) {

        int firstClose = line.indexOf("]");
        if (firstClose == -1) return null;

        int secondOpen = line.indexOf("[", firstClose + 1);
        if (secondOpen == -1) return null;

        int secondClose = line.indexOf("]", secondOpen + 1);
        if (secondClose == -1) return null;

        return line.substring(secondOpen + 1, secondClose).trim();
    }
}

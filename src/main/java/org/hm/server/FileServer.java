package org.hm.server;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.*;

public class FileServer {
    private int port;
    private Path rootDir;
    private Path currentDir;
    private final String endFlag = "END";

    public FileServer(int port, String rootFolder) {
        this.port = port;
        this.rootDir = Paths.get(rootFolder).toAbsolutePath().normalize();
        this.currentDir = rootDir;
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started on port " + port + ". Waiting for client...");
            try (Socket clientSocket = serverSocket.accept();
                 BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                 PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

                System.out.println("Client connected: " + clientSocket.getInetAddress());

                String command;
                while ((command = in.readLine()) != null) {
                    System.out.println("Received command: " + command);
                    String response = handleCommand(command);
                    out.println(response);
                }

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String handleCommand(String command) {
        StringBuilder result = new StringBuilder();

        try {
            String[] parts = command.split("\\s+", 2);
            String cmd = parts[0].toLowerCase();

            switch (cmd) {
                case "dir":
                    result.append(listDir());
                    break;

                case "cd":
                    if (parts.length < 2) {
                        result.append("ERROR: Path not specified");
                    } else {
                        result.append(changeDir(parts[1]));
                    }
                    break;

                case "mkdir":
                    if (parts.length < 2) {
                        result.append("ERROR: Folder name not specified");
                    } else {
                        result.append(makeDir(parts[1]));
                    }
                    break;

                case "copy":
                    if (parts.length < 2) {
                        result.append("ERROR: Source and destination not specified");
                    } else {
                        result.append(copyFile(parts[1]));
                    }
                    break;

                default:
                    result.append("ERROR: Unknown command");
                    break;
            }

        } catch (Exception e) {
            result.append("ERROR: ").append(e.getMessage());
        }
        if (!result.isEmpty() && result.charAt(result.length() - 1) != '\n') {
            result.append('\n');
        }
        result.append(endFlag);
        return result.toString();
    }

    private String listDir() throws IOException {
        StringBuilder sb = new StringBuilder();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(currentDir)) {
            for (Path entry : stream) {
                sb.append(entry.getFileName()).append(entry.toFile().isDirectory() ? "/" : "").append("\n");
            }
        }
        return sb.toString();
    }

    private String changeDir(String pathStr) {
        Path newPath;
        if (pathStr.equals("..")) {
            newPath = currentDir.getParent() != null ? currentDir.getParent() : currentDir;
        } else {
            newPath = currentDir.resolve(pathStr).normalize();
        }

        if (!newPath.toAbsolutePath().startsWith(rootDir)) {
            return "ERROR: Cannot leave root directory";
        }

        if (!Files.exists(newPath) || !Files.isDirectory(newPath)) {
            return "ERROR: Directory does not exist";
        }

        currentDir = newPath;
        return "Current directory: " + rootDir.relativize(currentDir).toString();
    }

    private String makeDir(String folderName) throws IOException {
        Path newDir = currentDir.resolve(folderName).normalize();
        if (!newDir.toAbsolutePath().startsWith(rootDir)) {
            return "ERROR: Cannot create folder outside root";
        }
        Files.createDirectories(newDir);
        return "Folder created: " + folderName;
    }

    private String copyFile(String args) throws IOException {
        String[] paths = args.split("\\s+");
        if (paths.length < 2) return "ERROR: Need source and destination";

        Path source = currentDir.resolve(paths[0]).normalize();
        Path dest = currentDir.resolve(paths[1]).normalize();

        if (!source.toAbsolutePath().startsWith(rootDir) || !dest.toAbsolutePath().startsWith(rootDir)) {
            return "ERROR: Cannot copy outside root";
        }

        if (!Files.exists(source) || Files.isDirectory(source)) {
            return "ERROR: Source file does not exist or is a directory";
        }

        if (Files.exists(dest) && Files.isDirectory(dest)) {
            dest = dest.resolve(source.getFileName());
        }

        if (!Files.exists(dest) && paths[1].endsWith("/")) {
            Files.createDirectories(dest);
            dest = dest.resolve(source.getFileName());
        }


        Files.copy(source, dest, StandardCopyOption.REPLACE_EXISTING);
        return "File copied to: " + paths[1];
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java FileServer <port> <rootFolder>");
            return;
        }

        int port = Integer.parseInt(args[0]);
        String rootFolder = args[1];

        FileServer server = new FileServer(port, rootFolder);
        server.start();
    }
}


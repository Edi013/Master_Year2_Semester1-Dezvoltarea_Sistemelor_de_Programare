package org.hm.client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class FileClient {
    private static final String endFlag = "END";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter server IP: ");
        String serverIP = scanner.nextLine();

        System.out.print("Enter server port: ");
        int port = Integer.parseInt(scanner.nextLine());

        try (Socket socket = new Socket(serverIP, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.println("Connected to server at " + serverIP + ":" + port);

            while (true) {
                System.out.print("> ");
                String command = scanner.nextLine();
                if (command.equalsIgnoreCase("exit")) break;

                out.println(command);

                String response;
                while ((response = in.readLine()) != null && !response.equals(endFlag)) {
                    System.out.println(response);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

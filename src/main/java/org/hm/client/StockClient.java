package org.hm.client;

import java.io.*;
import java.net.*;

public class StockClient {

    public static void main(String[] args) {
        try {
            BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

            System.out.print("Enter server IP address: ");
            String ip = console.readLine();

            System.out.print("Enter server port: ");
            int port = Integer.parseInt(console.readLine());

            try(Socket socket = new Socket(ip, port)){
                System.out.println("Connected to server " + ip + ":" + port);

                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                new Thread(() -> {
                    try {
                        String line;
                        while ((line = in.readLine()) != null) {
                            System.out.println("[UPDATE] " + line);
                        }
                    } catch (IOException ignored) {}
                }).start();

                String cmd;
                while ((cmd = console.readLine()) != null) {
                    out.println(cmd);
                    if (cmd.equalsIgnoreCase("QUIT"))
                        break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

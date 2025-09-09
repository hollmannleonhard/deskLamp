package org.loetgott.ArtNetLamp.Model;

import org.loetgott.ArtNetLamp.Controller.Controller;

import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;

public class Model {
    public Model(Controller controller) {
        startPingLoop();
    }

    public static void setIpAddress(String ipAdress){
        Server.setArtnetIp(ipAdress);
    }

    public static void setCompleteColor(int r, int g, int b){
        try{
            ArrayList<Integer> werte = new ArrayList<>();

            for (int i = 0; i < 513; i = i + 3) { // testweise mehr als 512
                werte.add(r);
                werte.add(g);
                werte.add(b);
            }
            Server.writeDMX(werte);
        }catch(Exception e){
            System.err.println("An error occurred while setting the color!");
        }
    }

    public static void startPingLoop() {
        new Thread(() -> {
            Boolean lastStatus = null;

            while (true) {
                boolean currentStatus = isReachable();
                System.out.println("Ping Wemos: " + currentStatus);

                if (lastStatus == null || currentStatus != lastStatus) {
                    //System.out.println("Wemos online: " + currentStatus);
                    Controller.updateStatus(currentStatus); // falls gewünscht
                    lastStatus = currentStatus;
                }

                try {
                    Thread.sleep(5000); // 5 Sekunden Pause
                } catch (InterruptedException e) {
                    System.err.println("An error occurred while checking the reachability of the Lamp!");
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }).start();
    }

    public static boolean isReachable(){
        return Server.isReachable(100);
    }
}

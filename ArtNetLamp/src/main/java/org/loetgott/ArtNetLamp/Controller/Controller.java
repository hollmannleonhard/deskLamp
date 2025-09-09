package org.loetgott.ArtNetLamp.Controller;

import org.loetgott.ArtNetLamp.Model.Model;
import org.loetgott.ArtNetLamp.View.GUI;

public class Controller {
    static GUI gui;

    public Controller() {
        gui = new GUI(this);
        Model.startPingLoop();
    }

    public static void setIpAddress(String ipAdress){
        Model.setIpAddress(ipAdress);
    }

    public static void setCompleteColor(int r, int g, int b) {
        Model.setCompleteColor(r,g,b);
        System.out.println("Farbe gesetzt: " + r + g + b);
    }

    public static void updateStatus(boolean currentStatus) {
        GUI.setStatus(currentStatus);
    }
}

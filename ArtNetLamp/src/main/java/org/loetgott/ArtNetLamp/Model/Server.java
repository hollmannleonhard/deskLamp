package org.loetgott.ArtNetLamp.Model;

import java.io.IOException;
import java.net.*;
import java.util.List;

public class Server {

    private static String ARTNET_IP = "192.168.178.26"; // Zielgerät
    private static final int ARTNET_PORT = 6454;

    public static String getArtnetIp() {
        return ARTNET_IP;
    }

    public static void setArtnetIp(String artnetIp) {
        ARTNET_IP = artnetIp;
    }

    public static boolean isReachable(int timeoutMillis) {
        try {
            InetAddress address = InetAddress.getByName(ARTNET_IP);
            return address.isReachable(timeoutMillis);
        } catch (IOException e) {
            return false;
        }
    }

    public static void writeDMX(List<Integer> values) throws IllegalArgumentException, IOException {
        int totalChannels = values.size();
        int universes = (int) Math.ceil(totalChannels / 512.0);

        InetAddress address = InetAddress.getByName(ARTNET_IP);
        DatagramSocket socket = new DatagramSocket();

        for (int u = 0; u < universes; u++) {
            int startChannel = u * 512;
            int endChannel = Math.min(startChannel + 512, totalChannels);
            byte[] dmxData = new byte[512];

            for (int i = startChannel; i < endChannel; i++) {
                int value = values.get(i);
                if (value < 0 || value > 255)
                    throw new IllegalArgumentException("Wert muss zwischen 0 und 255 liegen (Index " + i + ")");
                dmxData[i - startChannel] = (byte) value;
            }

            byte[] packet = new byte[18 + dmxData.length];
            System.arraycopy("Art-Net\0".getBytes(), 0, packet, 0, 8);
            packet[8] = 0x00; // OpCode LSB
            packet[9] = 0x50; // OpCode MSB
            packet[10] = 0x00;
            packet[11] = 14;
            packet[12] = 0x00; // Sequence
            packet[13] = 0x00; // Physical
            packet[14] = (byte)(u & 0xFF);         // Universe LSB
            packet[15] = (byte)((u >> 8) & 0xFF);  // Universe MSB
            packet[16] = 0x02; // Data length hi (512 = 0x0200)
            packet[17] = 0x00;
            System.arraycopy(dmxData, 0, packet, 18, dmxData.length);

            DatagramPacket dp = new DatagramPacket(packet, packet.length, address, ARTNET_PORT);
            socket.send(dp);
            System.out.printf("Gesendet: Universum %d (Kanäle %d bis %d)%n", u, startChannel + 1, endChannel);
        }

        socket.close();
    }
}

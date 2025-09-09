package org.loetgott.ArtNetLamp.View;

import org.loetgott.ArtNetLamp.Controller.Controller;
import com.formdev.flatlaf.*;

import javax.swing.*;
import javax.swing.colorchooser.AbstractColorChooserPanel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class GUI{

    static TrayIcon trayIcon;

    public GUI(Controller controller) {

        if (!SystemTray.isSupported()) {
            System.err.println("System Tray wird nicht unterstützt!");
        }

        try {
            UIManager.setLookAndFeel(new FlatDarculaLaf());
        } catch (UnsupportedLookAndFeelException e) {
            throw new RuntimeException(e);
        }

        JFrame frame = new JFrame("ArtNetLamp");
        frame.setType(JFrame.Type.UTILITY);

        JPanel mainPanel = new JPanel(new GridBagLayout());

        JPanel ipAddressPanel = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0; // erste Zeile

        gbc.gridx = 0;
        gbc.insets = new Insets(5,5,5,5);
        ipAddressPanel.add(new JLabel("ipAdresse:"), gbc);

        JTextField ipAddressTextField = new JTextField("192.168.178.26");

        JButton ipAddressEnterButton = new JButton("anwenden!");
        ipAddressEnterButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                setIpAddress(ipAddressTextField.getText());
            }
        });

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        ipAddressPanel.add(ipAddressTextField, gbc);

        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        ipAddressPanel.add(ipAddressEnterButton, gbc);

        gbc.gridy = 0;
        gbc.gridx = 0;

        mainPanel.add(ipAddressPanel,gbc);

        gbc.gridy = 0;
        gbc.gridx = 0;

        JPanel colorPanel = new JPanel(new GridBagLayout());
        JColorChooser colorChooser = new JColorChooser();
        colorChooser.setPreviewPanel(new JPanel());

        for (AbstractColorChooserPanel panel : colorChooser.getChooserPanels()) {
            if (panel.getDisplayName().equals("HSL")) {
                colorChooser.removeChooserPanel(panel);
                break;
            }
        }
        for (AbstractColorChooserPanel panel : colorChooser.getChooserPanels()) {
            if (panel.getDisplayName().equals("CMYK")) {
                colorChooser.removeChooserPanel(panel);
                break;
            }
        }
        for (AbstractColorChooserPanel panel : colorChooser.getChooserPanels()) {
            if (panel.getDisplayName().equals("Swatches")) {
                colorChooser.removeChooserPanel(panel);
                break;
            }
        }
        colorPanel.add(colorChooser,gbc);

        JButton colorButton = new JButton("Farbe anwenden!");
        colorButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                setCompleteColor(colorChooser.getColor().getRed(), colorChooser.getColor().getGreen(), colorChooser.getColor().getBlue());
            }
        });

        gbc.gridy = 1;
        gbc.gridx = 0;

        colorPanel.add(colorButton,gbc);

        mainPanel.add(colorPanel,gbc);

        frame.add(mainPanel);
        frame.setSize(new Dimension(800,600));

        // Popup Menü
        PopupMenu menu = new PopupMenu();
        MenuItem exitItem = new MenuItem("Beenden");
        menu.add(exitItem);

        Image image = Toolkit.getDefaultToolkit().getImage(
                "src/main/resources/icons/general.png"
        );

        // Tray Icon
        trayIcon = new TrayIcon(image, "Mein Tool", menu);
        trayIcon.setImageAutoSize(true);

        SystemTray tray = SystemTray.getSystemTray();
        try {
            tray.add(trayIcon);
        } catch (AWTException e) {
            throw new RuntimeException(e);
        }

        trayIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Linksklick prüfen
                if (e.getButton() == MouseEvent.BUTTON1) {
                    if(!frame.isVisible()){
                        // Bildschirmgröße bestimmen
                        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
                        int x = (int) (screen.getWidth() - frame.getWidth() - 10);
                        int y = (int) (screen.getHeight() - frame.getHeight() - 50); // etwas über der Taskleiste
                        frame.setLocation(x, y);

                        frame.setVisible(true);
                    }else{
                        frame.setVisible(false);
                    }
                }
            }
        });

        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                frame.setVisible(false); // Fenster unsichtbar
            }
        });

        exitItem.addActionListener(e -> {
            tray.remove(trayIcon);
            System.exit(0);
        });
    }

    public static void setStatus(boolean status){
        Image redLampImage = new ImageIcon(GUI.class.getResource("/images/red.png")).getImage();
        Image greenLampImage = new ImageIcon(GUI.class.getResource("/images/green.png")).getImage();

        if(status){
            trayIcon.setImage(greenLampImage);
        } else {
            trayIcon.setImage(redLampImage);
        }
    }

    private void setIpAddress(String ipAdress){
        Controller.setIpAddress(ipAdress);
    }

    private void setCompleteColor(int r, int g, int b){
        Controller.setCompleteColor(r,g,b);
    }
}


import view.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import controller.LoginController;
import com.formdev.flatlaf.FlatLightLaf;

import java.awt.Color;

public class Main {

    public static void main(String[] args) {

        // Mengaktifkan FlatLaf
        FlatLightLaf.setup();

        // Pengaturan bentuk komponen
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);

        // Warna dasar aplikasi
        UIManager.put("Panel.background",
                new Color(245, 248, 252));

        UIManager.put("Component.focusColor",
                new Color(40, 120, 200));

        UIManager.put("Component.borderColor",
                new Color(220, 226, 235));

        // Pengaturan tabel
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground",
                new Color(45, 55, 72));

        UIManager.put("Table.selectionBackground",
                new Color(215, 232, 250));

        UIManager.put("Table.selectionForeground",
                new Color(23, 59, 103));

        UIManager.put("Table.alternateRowColor",
                new Color(245, 248, 252));

        UIManager.put("Table.gridColor",
                new Color(230, 235, 242));

        UIManager.put("TableHeader.background",
                new Color(232, 240, 249));

        UIManager.put("TableHeader.foreground",
                new Color(23, 59, 103));

        SwingUtilities.invokeLater(() -> {

            LoginFrame login = new LoginFrame();
            LoginController controller = new LoginController(login);

            login.setVisible(true);
        });
    }
}

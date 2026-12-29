import javax.swing.SwingUtilities;

import core.Records;
import gui.BuscaminasGUI;

public class App {
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      new BuscaminasGUI(new Records("records.txt"));
    });
  }
}
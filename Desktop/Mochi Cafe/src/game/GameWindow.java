
package game;

import javax.swing.JFrame;

public class GameWindow extends JFrame {

    public GameWindow() {

        setTitle("Mochi Cafe");
        setSize(1000, 650);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);
        setResizable(false);

        GamePanel gamePanel = new GamePanel();

        add(gamePanel);

        setVisible(true);

    }

}

import javax.swing.JFrame;

public class SnakeGame extends JFrame {

    public SnakeGame() {
        this.setContentPane(new MenuPanel(this));
        this.setTitle("Snake Game - DSA Version");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);
        this.pack();
        this.setVisible(true);
        this.setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        new SnakeGame();
    }
}

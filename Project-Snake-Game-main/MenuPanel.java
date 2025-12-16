import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel {

    public MenuPanel(JFrame frame) {

        setPreferredSize(new Dimension(GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT));
        setBackground(Color.black);
        setLayout(new BorderLayout(20, 20));

        JLabel title = new JLabel("Snake Game", SwingConstants.CENTER);
        title.setFont(new Font("Ink Free", Font.BOLD, 52));
        title.setForeground(Color.green);
        title.setBorder(BorderFactory.createEmptyBorder(35, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // ===== CENTER: LEVEL START =====
        JPanel levelPanel = new JPanel(new GridLayout(1, 3, 18, 18));
        levelPanel.setOpaque(false);
        levelPanel.setBorder(BorderFactory.createEmptyBorder(25, 40, 15, 40));

        levelPanel.add(makeBtn("EASY", "No obstacles", new Color(0, 160, 0),
                () -> frame.setContentPane(new GamePanel(frame, GameLevel.EASY)), frame));

        levelPanel.add(makeBtn("MEDIUM", "Static obstacles + BFS (A)", new Color(255, 165, 0),
                () -> frame.setContentPane(new GamePanel(frame, GameLevel.MEDIUM)), frame));

        levelPanel.add(makeBtn("HARD", "Moving obstacles", new Color(200, 60, 60),
                () -> frame.setContentPane(new GamePanel(frame, GameLevel.HARD)), frame));

        add(levelPanel, BorderLayout.CENTER);

        // ===== SOUTH: LEADERBOARD + EXIT =====
        JPanel bottom = new JPanel(new GridLayout(2, 1, 12, 12));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 40, 35, 40));

        JPanel lbRow = new JPanel(new GridLayout(1, 3, 12, 12));
        lbRow.setOpaque(false);

        JButton lbEasy = new JButton("LB EASY");
        JButton lbMed = new JButton("LB MEDIUM");
        JButton lbHard = new JButton("LB HARD");

        styleBottomBtn(lbEasy);
        styleBottomBtn(lbMed);
        styleBottomBtn(lbHard);

        lbEasy.addActionListener(e -> { frame.setContentPane(new RankingPanel(frame, GameLevel.EASY)); frame.validate(); });
        lbMed.addActionListener(e -> { frame.setContentPane(new RankingPanel(frame, GameLevel.MEDIUM)); frame.validate(); });
        lbHard.addActionListener(e -> { frame.setContentPane(new RankingPanel(frame, GameLevel.HARD)); frame.validate(); });

        lbRow.add(lbEasy);
        lbRow.add(lbMed);
        lbRow.add(lbHard);

        JButton exitBtn = new JButton("Exit");
        styleBottomBtn(exitBtn);
        exitBtn.addActionListener(e -> System.exit(0));

        bottom.add(lbRow);
        bottom.add(exitBtn);

        add(bottom, BorderLayout.SOUTH);
    }

    private JButton makeBtn(String title, String desc, Color bg, Runnable action, JFrame frame) {
        JButton b = new JButton("<html><center><h2>" + title + "</h2><p>" + desc + "</p></center></html>");
        b.setFont(new Font("Ink Free", Font.BOLD, 22));
        b.setBackground(bg);
        b.setForeground(Color.white);
        b.setFocusPainted(false);
        b.addActionListener(e -> { action.run(); frame.validate(); });
        return b;
    }

    private void styleBottomBtn(JButton b) {
        b.setFont(new Font("Ink Free", Font.BOLD, 22));
        b.setFocusPainted(false);
    }
}

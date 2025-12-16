import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;

public class RankingPanel extends JPanel {

    private final JFrame frame;
    private final GameLevel level;

    public RankingPanel(JFrame frame, GameLevel level) {
        this.frame = frame;
        this.level = level;

        setPreferredSize(new Dimension(GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT));
        setBackground(Color.black);
        setLayout(new BorderLayout(20, 20));

        JLabel title = new JLabel(level + " Leaderboard", SwingConstants.CENTER);
        title.setFont(new Font("Ink Free", Font.BOLD, 46));
        title.setForeground(Color.white);
        title.setBorder(BorderFactory.createEmptyBorder(25, 0, 0, 0));
        add(title, BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setBackground(Color.black);
        area.setForeground(Color.white);
        area.setFont(new Font("Ink Free", Font.PLAIN, 24));

        java.util.List<Integer> scores = loadScores(getFileByLevel(level));
        scores.sort(Comparator.reverseOrder());

        if (scores.isEmpty()) {
            area.append("No scores yet!\n");
        } else {
            int rank = 1;
            for (int s : scores) {
                area.append(rank++ + ". " + s + "\n");
                if (rank > 10) break;
            }
        }

        add(new JScrollPane(area), BorderLayout.CENTER);

        JButton backBtn = new JButton("Back");
        backBtn.setFont(new Font("Ink Free", Font.BOLD, 28));
        backBtn.addActionListener(e -> {
            frame.setContentPane(new MenuPanel(frame));
            frame.validate();
        });
        add(backBtn, BorderLayout.SOUTH);
    }

    private String getFileByLevel(GameLevel level) {
        return switch (level) {
            case EASY -> "ranking_easy.txt";
            case MEDIUM -> "ranking_medium.txt";
            case HARD -> "ranking_hard.txt";
        };
    }

    private java.util.List<Integer> loadScores(String filename) {
        java.util.List<Integer> list = new ArrayList<>();
        File f = new File(filename);
        if (!f.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    list.add(Integer.parseInt(line.trim()));
                } catch (Exception ignored) {}
            }
        } catch (IOException ignored) {}

        return list;
    }
}

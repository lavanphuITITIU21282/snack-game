import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.Queue;

public class GamePanel extends JPanel implements ActionListener {

    // ================= CONSTANTS =================
    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 600;
    static final int UNIT_SIZE = 25;
    static final int DELAY = 100;

    // ================= GAME STATE =================
    Deque<Point> snake = new LinkedList<>();
    GameLevel level;


    char direction = 'R';
    boolean running = false;
    boolean paused = false;
    boolean autoMode = false;

    Timer timer;
    Random random = new Random();

    // ================= APPLE =================
    int appleX, appleY;
    int appleSize = UNIT_SIZE;
    int applesEaten = 0;

    // bonus apple
    boolean isBonusApple = false;
    long bonusAppleSpawnTime;
    static final int BONUS_DURATION = 5000;

    // ================= OBSTACLES =================
    java.util.List<MovingObstacle> obstacles = new ArrayList<>();

    int obstacleTick = 0;
    static final int OBSTACLE_SPEED = 5; 

    // ================= FRAME =================
    private final JFrame frame;

    // ================= CONSTRUCTOR =================
    public GamePanel(JFrame frame, GameLevel level) {
    this.frame = frame;
    this.level = level;

    setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
    setBackground(Color.black);
    setFocusable(true);
    addKeyListener(new MyKeyAdapter());

    startGame();
    }


    @Override
    public void addNotify() {
        super.addNotify();
        requestFocusInWindow();
    }

    // ================= START GAME =================
    public void startGame() {
        snake.clear();
        snake.addFirst(new Point(100, 100));
        snake.addLast(new Point(75, 100));
        snake.addLast(new Point(50, 100));

        direction = 'R';
        applesEaten = 0;
        appleSize = UNIT_SIZE;
        isBonusApple = false;

        createObstacles();
        newApple();

        running = true;
        paused = false;

        timer = new Timer(DELAY, this);
        timer.start();
    }


    // ================= OBSTACLES =================
   public void createObstacles() {
    obstacles.clear();

    if (level == GameLevel.EASY) return;

    char[] dirs = {'U','D','L','R'};
    int count = (level == GameLevel.MEDIUM) ? 6 : 8;

    for (int i = 0; i < count; i++) {
        int x = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
        int y = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;

        char dir = (level == GameLevel.HARD)
                ? dirs[random.nextInt(4)]
                : 'S'; 

        obstacles.add(new MovingObstacle(new Point(x, y), dir));
    }
}


    public void moveObstaclesSlow() {

    obstacleTick++;

    if (obstacleTick < OBSTACLE_SPEED) return;

    obstacleTick = 0;

    for (MovingObstacle o : obstacles) {

        if (o.dir == 'S') continue; 

        switch (o.dir) {
            case 'U' -> o.pos.y -= UNIT_SIZE;
            case 'D' -> o.pos.y += UNIT_SIZE;
            case 'L' -> o.pos.x -= UNIT_SIZE;
            case 'R' -> o.pos.x += UNIT_SIZE;
        }

        if (o.pos.x < 0) o.pos.x = SCREEN_WIDTH - UNIT_SIZE;
        if (o.pos.x >= SCREEN_WIDTH) o.pos.x = 0;
        if (o.pos.y < 0) o.pos.y = SCREEN_HEIGHT - UNIT_SIZE;
        if (o.pos.y >= SCREEN_HEIGHT) o.pos.y = 0;
    }
}



    // ================= APPLE =================
    public void newApple() {
        appleX = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
        appleY = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;

        if (applesEaten > 0 && applesEaten % 5 == 0) {
            isBonusApple = true;
            appleSize = UNIT_SIZE * 2;
            bonusAppleSpawnTime = System.currentTimeMillis();
        } else {
            isBonusApple = false;
            appleSize = UNIT_SIZE;
        }
    }

    // ================= MOVE =================
    public void move() {
        Point head = snake.peekFirst();
        Point newHead = new Point(head);

        switch (direction) {
            case 'U' -> newHead.y -= UNIT_SIZE;
            case 'D' -> newHead.y += UNIT_SIZE;
            case 'L' -> newHead.x -= UNIT_SIZE;
            case 'R' -> newHead.x += UNIT_SIZE;
        }

        // 🌍 wrap map
        if (newHead.x < 0) newHead.x = SCREEN_WIDTH - UNIT_SIZE;
        if (newHead.x >= SCREEN_WIDTH) newHead.x = 0;
        if (newHead.y < 0) newHead.y = SCREEN_HEIGHT - UNIT_SIZE;
        if (newHead.y >= SCREEN_HEIGHT) newHead.y = 0;

        snake.addFirst(newHead);
        snake.removeLast();
    }

    // ================= CHECK APPLE =================
    public void checkApple() {
        Point head = snake.peekFirst();

        if (head.x == appleX && head.y == appleY) {
            snake.addLast(new Point(snake.peekLast()));
            applesEaten += isBonusApple ? 2 : 1;
            isBonusApple = false;
            newApple();
        }

        if (isBonusApple) {
            long now = System.currentTimeMillis();
            if (now - bonusAppleSpawnTime > BONUS_DURATION) {
                isBonusApple = false;
                newApple();
            }
        }
    }

    // ================= COLLISION =================
    public void checkCollisions() {
        Point head = snake.peekFirst();

        for (Point p : snake) {
            if (p != head && p.equals(head)) running = false;
        }

        for (MovingObstacle o : obstacles) {
            if (o.pos.equals(head)) {
                running = false;
            }
        }


        if (!running) {
            timer.stop();
            saveScore();
            frame.setContentPane(new RankingPanel(frame, level));
            frame.revalidate();
        }
    }

    // ================= AUTO BFS =================
    private char bfsNextDirection() {

    Point start = snake.peekFirst();
    Point target = new Point(appleX, appleY);

    Queue<Point> queue = new LinkedList<>();
    Map<Point, Point> parent = new HashMap<>();
    Set<Point> visited = new HashSet<>();

    queue.add(start);
    visited.add(start);

    int[][] dirs = {
            {0, -UNIT_SIZE}, // U
            {0, UNIT_SIZE},  // D
            {-UNIT_SIZE, 0}, // L
            {UNIT_SIZE, 0}   // R
    };

    while (!queue.isEmpty()) {
        Point cur = queue.poll();

        if (cur.equals(target)) break;

        for (int[] d : dirs) {

            int nx = cur.x + d[0];
            int ny = cur.y + d[1];

            // 🌍 wrap map
            if (nx < 0) nx = SCREEN_WIDTH - UNIT_SIZE;
            if (nx >= SCREEN_WIDTH) nx = 0;
            if (ny < 0) ny = SCREEN_HEIGHT - UNIT_SIZE;
            if (ny >= SCREEN_HEIGHT) ny = 0;

            Point next = new Point(nx, ny);

            // 1️⃣ đã thăm
            if (visited.contains(next)) continue;

            // 2️⃣ né obstacle
            boolean hitObstacle = false;
            for (MovingObstacle o : obstacles) {
                if (o.pos.equals(next)) {
                    hitObstacle = true;
                    break;
                }
            }
            if (hitObstacle) continue;

            // 3️⃣ né thân rắn (cho phép đi vào đuôi)
            Point tail = snake.peekLast();
            if (snake.contains(next) && !next.equals(tail)) continue;

            visited.add(next);
            parent.put(next, cur);
            queue.add(next);
        }
    }
    if (!parent.containsKey(target)) {
        return direction;
    }

    Point step = target;
    while (!parent.get(step).equals(start)) {
        step = parent.get(step);
    }

    int dx = step.x - start.x;
    int dy = step.y - start.y;

    if (dx == UNIT_SIZE || dx == -(SCREEN_WIDTH - UNIT_SIZE)) return 'R';
    if (dx == -UNIT_SIZE || dx == (SCREEN_WIDTH - UNIT_SIZE)) return 'L';
    if (dy == UNIT_SIZE || dy == -(SCREEN_HEIGHT - UNIT_SIZE)) return 'D';
    if (dy == -UNIT_SIZE || dy == (SCREEN_HEIGHT - UNIT_SIZE)) return 'U';

    return direction;

}
    // ================= SAVE SCORE =================
    private void saveScore() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(getRankingFile(), true))) {
            bw.write(String.valueOf(applesEaten));
            bw.newLine();
        } catch (IOException ignored) {}
    }

    private String getRankingFile() {
        return switch (level) {
            case EASY -> "ranking_easy.txt";
            case MEDIUM -> "ranking_medium.txt";
            case HARD -> "ranking_hard.txt";
        };
    }



    // ================= DRAW =================
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (!running) return;

        g.setColor(isBonusApple ? Color.ORANGE : Color.RED);
        g.fillOval(appleX, appleY, appleSize, appleSize);

        g.setColor(Color.GRAY);
        for (MovingObstacle o : obstacles) {
            g.fillRect(o.pos.x, o.pos.y, UNIT_SIZE, UNIT_SIZE);
        }


        for (Point p : snake) {
            g.setColor(Color.GREEN);
            g.fillRect(p.x, p.y, UNIT_SIZE, UNIT_SIZE);
        }

        g.setColor(Color.MAGENTA);
        for (MovingObstacle o : obstacles) {
            g.fillRect(o.pos.x, o.pos.y, UNIT_SIZE, UNIT_SIZE);
        }

        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Ink Free", Font.BOLD, 22));
        g.drawString("Score: " + applesEaten, 15, 30);

        if (paused) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Ink Free", Font.BOLD, 40));
            g.drawString("PAUSED", SCREEN_WIDTH / 2 - 90, SCREEN_HEIGHT / 2);
        }

        if (autoMode) {
            g.setColor(Color.CYAN);
            g.setFont(new Font("Ink Free", Font.BOLD, 20));
            g.drawString("AUTO MODE", SCREEN_WIDTH - 150, 30);
        }
    }

    // ================= LOOP =================
@Override
public void actionPerformed(ActionEvent e) {

    if (!running || paused) {
        repaint();
        return;
    }

    // BFS chỉ cho MEDIUM
    if (level == GameLevel.MEDIUM && autoMode) {
        direction = bfsNextDirection();
    }

    move();

    // Obstacle chỉ di chuyển ở HARD
    if (level == GameLevel.HARD) {
        moveObstaclesSlow();  
    }

    checkApple();
    checkCollisions();
    repaint();
}



    // ================= KEY =================
    class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT -> { if (direction != 'R') direction = 'L'; }
                case KeyEvent.VK_RIGHT -> { if (direction != 'L') direction = 'R'; }
                case KeyEvent.VK_UP -> { if (direction != 'D') direction = 'U'; }
                case KeyEvent.VK_DOWN -> { if (direction != 'U') direction = 'D'; }
                case KeyEvent.VK_P -> paused = !paused;
                case KeyEvent.VK_A -> {
                    if (level == GameLevel.MEDIUM) {
                        autoMode = !autoMode;
                    }
                }

            }
        }
    }
}

package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.io.BufferedReader;
import java.io.BufferedWriter;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedList;


import entity.Bullet;
import entity.Entity;
import entity.Player;
import guns.Gun;
import tile.TileManager;

import javax.swing.JPanel;

public class GamePanel extends JPanel implements Runnable {

    // SCREEN SETTINGS
    final int originalTileSize = 48; // 48x48 tile
    final int scale = 1;

    public final int tileSize = originalTileSize * scale; // 48x48 tile
    public final int maxScreenCol = 16;
    public final int maxScreenRow = 12;
    public final int screenWidth = tileSize * maxScreenCol; // 768 pixels
    public final int screenHeight = tileSize * maxScreenRow; // 576 pixels

    // WORLD SETTINGS
    public final int maxWorldCol = 50;
    public final int maxWorldRow = 50;

    // FPS
    int FPS = 60;
    

    // GAMESTATE
    public int gameState = 1;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int menuState = 3;
    public final int gameOverState = 4;


    public boolean gameWon = false;
    public boolean gameOver = false;

    public TileManager tileM = new TileManager(this);
    KeyHandler keyH = new KeyHandler(this);
    public Sounds ses = new Sounds();
    UI uı = new UI(this);
    public LinkedList<Entity> zombieList = new LinkedList<>();

    public CollisionChecker cChecker = new CollisionChecker(this);
    Thread gameThread;
    // MUSİC İÇİN
    public int currentMusicIndex = -1;
    public int lastGameState = -1;

    public Player player;
    public int playerScore = 0;
    public WaveManager waveManager;

    public int mouseX, mouseY;
    public boolean mouseLeftPressed = false;

    public LinkedList<Bullet> bulletList = new LinkedList<Bullet>();

    public GamePanel() {
        waveManager = new WaveManager(this);
        gameState = menuState;

        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true); // Eğer bunu true yaparsan bu componentten olan bütün çizimler offscreen olacak
        // improve game rendering performance
        this.addKeyListener(keyH);
        this.setFocusable(true); // With this, this GamePanel can be "focused" to receive key input

        addMouseMotionListener(new MouseMotionListener() {
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }

            public void mouseDragged(MouseEvent e) {
                mouseMoved(e);
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    mouseLeftPressed = true;
                }
        
                if (gameState == pauseState || gameState == gameOverState) {
                    handlePauseMenuClick(e.getX(), e.getY());
                } else if (gameState == menuState) {
                    handleMainMenuClick(e.getX(), e.getY());
                }
            }
        
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    mouseLeftPressed = false;
                }
            }
        });
        

        addMouseWheelListener(new java.awt.event.MouseWheelListener() {
            @Override
            public void mouseWheelMoved(java.awt.event.MouseWheelEvent e) {
                int notches = e.getWheelRotation();
                // notches > 0: wheel aşağı kaydırıldı, notches < 0: yukarı kaydırıldı.
                if (notches < 0) {
                    // Yukarı kaydırınca önceki silaha geç
                    player.switchToPreviousGun();
                } else {
                    // Aşağı kaydırınca sonraki silaha geç
                    player.switchToNextGun();
                }
            }
        });


    }

    public void setupGame() {
        player = new Player(this, keyH);
        bulletList = new LinkedList<>();
        playerScore = 0;

        waveManager.currentWave = 1;
        waveManager.spawnWave(); // İlk dalgayı başlat

        playerScore = 0; // Skoru sıfırla
    }

    public void handleMainMenuClick(int mouseX, int mouseY) {
        int menuX = screenWidth / 2;
        int startY = 220;
        int optionHeight = 50;

        String[] menuItems = { "OYNA", "AYARLAR", "ÇIKIŞ" };

        for (int i = 0; i < menuItems.length; i++) {
            int itemWidth = getFontMetrics(new Font("Arial", Font.PLAIN, 30)).stringWidth(menuItems[i]);
            int x = menuX - itemWidth / 2;
            int y = startY + i * optionHeight;

            Rectangle optionRect = new Rectangle(x, y - 30, itemWidth, optionHeight);

            if (optionRect.contains(mouseX, mouseY)) {
                uı.commandNum = i;
                if (i == 0) {
                    setupGame(); // <---- Oyunu başlatmadan önce player ve zombileri yükle
                    gameState = playState;
                } else if (i == 1) {
                    loadGame();
                } else if (i == 2)
                    System.exit(0);
            }
        }
    }

    public void startGameThread() {

        gameThread = new Thread(this);
        gameThread.start();
    }

    public void run() {
        handleMusicSwitch(); // Başlangıçta menü müziği çalsın
        this.requestFocus();
        long lastTime = System.nanoTime();
        double amountOfThickks = 60.0;
        double ns = 1000000000 / amountOfThickks;
        double delta = 0;
        long timer = System.currentTimeMillis();
        int frames = 0;

        while (gameThread != null) {
            long now = System.nanoTime();
            delta += (now - lastTime) / ns;
            lastTime = now;
            while (delta >= 1) {
                update();
                // updates ++;
                repaint();
                delta--;
                frames++;
            }

            if (System.currentTimeMillis() - timer > 1000) {
                System.out.println("FPS: " + frames);
                timer += 1000;
                frames = 0;
            }

            // 1 UPDATE: update information such as character position
            // update();
            // 2 DRAW: draw the screen with the updated information
            // repaint(); // Biraz karışık ama paintComponent komutu bununla çağrılıyor
        }
    }

    public void handlePauseMenuClick(int mouseX, int mouseY) {

        if (gameState == gameOverState) {
            int menuX = screenWidth / 2;
            int menuYStart = screenHeight / 2;
            int optionHeight = 40;
        
            String[] options = {"Çıkış Yap"};
        
            for (int i = 0; i < options.length; i++) {
                int optionWidth = getFontMetrics(new Font("Arial", Font.PLAIN, 30)).stringWidth(options[i]);
                int x = menuX - optionWidth / 2;
                int y = menuYStart + (i * optionHeight); // 🔥 artık -30 YOK
        
                Rectangle optionRect = new Rectangle(x, y - 30, optionWidth, optionHeight); // 🔥 y - 30 buraya geldi
        
                if (optionRect.contains(mouseX, mouseY)) {
                    System.exit(0);
                }
            }
            return;
        }
        int menuX = screenWidth / 2;
        int menuYStart = screenHeight / 2;
        int optionHeight = 40;

        String[] options = { "Devam Et", "Oyunu Kaydet", "Çıkış Yap" };



        for (int i = 0; i < options.length; i++) {
            int optionWidth = getFontMetrics(new Font("Arial", Font.PLAIN, 30)).stringWidth(options[i]);
            int x = menuX - optionWidth / 2;
            int y = menuYStart + (i * optionHeight) - 30; // yazının üst hizası

            Rectangle optionRect = new Rectangle(x, y, optionWidth, optionHeight);

            if (optionRect.contains(mouseX, mouseY)) {
                uı.commandNum = i; // seçilen butonun indeksi
                System.out.println("Tıklanan Menü: " + options[i]);

                switch (i) {
                    case 0:
                        // Devam Et
                        gameState = playState;
                        break;
                    case 1:
                        saveGame();
                        break;
                    case 2:
                        System.exit(0);
                        break;
                }
            }
        }
    }

    public void update() {


        if (gameState == playState && player != null) {
            player.update();
            for (Entity zombie : zombieList) {
                zombie.update();
            }

            for (int i = 0; i < bulletList.size(); i++) {
                Bullet b = bulletList.get(i);
                b.update();

                if (!b.active || cChecker.checkBulletCollision(b)) {
                    bulletList.remove(i);
                    i--;
                }
            }
            cChecker.checkEntityCollisions();

            if (waveManager.isWaveCleared()) {
                waveManager.nextWave();
            }
            if (player.health <= 0) {
                gameOver = true;
                gameState = pauseState; // Oyun dursun
                return;
            }

        }
        if (player != null && player.health <= 0) {
            gameState = gameOverState;
        }

        if (gameState != lastGameState) {
            handleMusicSwitch();
            lastGameState = gameState;
        }
    }
    public void handleMusicSwitch() {
        if (currentMusicIndex != -1) {
            ses.stop(currentMusicIndex);  // Mevcut müziği durdur
        }
    
        if (gameState == menuState) {
            currentMusicIndex = 5;  // Menü müziği
        } else if (gameState == playState) {
            currentMusicIndex = 6;  // Savaş müziği
        } else {
            currentMusicIndex = -1;
            return;
        }
    
        ses.play(currentMusicIndex);
        ses.loop(currentMusicIndex);
    }

    public void saveGame() {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter("save.txt"));
    
            // Oyuncu verileri
            bw.write(String.valueOf(player.health)); bw.newLine();
            bw.write(String.valueOf(player.worldX)); bw.newLine();
            bw.write(String.valueOf(player.worldY)); bw.newLine();
            bw.write(String.valueOf(player.currentGunIndex)); bw.newLine();
            bw.write(String.valueOf(playerScore)); bw.newLine();
    
            // Dalga bilgisi
            bw.write(String.valueOf(waveManager.currentWave)); bw.newLine();
    
            // Silah verileri
            for (Gun g : player.guns) {
                bw.write(String.valueOf(g.unlocked)); bw.newLine();
                bw.write(String.valueOf(g.currentAmmo)); bw.newLine();
                bw.write(String.valueOf(g.totalAmmo)); bw.newLine();
            }
    
            bw.close();
            System.out.println("Oyun başarıyla kaydedildi.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    

    public void loadGame() {
        try {
            BufferedReader br = new BufferedReader(new FileReader("save.txt"));
    
            // Oyuncu verileri
            int health = Integer.parseInt(br.readLine());
            int x = Integer.parseInt(br.readLine());
            int y = Integer.parseInt(br.readLine());
            int gunIndex = Integer.parseInt(br.readLine());
            int score = Integer.parseInt(br.readLine());
    
            // Dalga bilgisi
            int wave = Integer.parseInt(br.readLine());
    
            // Player'ı oluştur
            player = new Player(this, keyH);
            player.health = health;
            player.worldX = x;
            player.worldY = y;
            player.currentGunIndex = gunIndex;
            player.currentGun = player.guns.get(gunIndex);
            playerScore = score;
    
            // Dalga geri yükle
            waveManager.currentWave = wave;
            waveManager.spawnWave();
    
            // Silah bilgilerini geri al
            for (Gun g : player.guns) {
                g.unlocked = Boolean.parseBoolean(br.readLine());
                g.currentAmmo = Integer.parseInt(br.readLine());
                g.totalAmmo = Integer.parseInt(br.readLine());
            }
    
            br.close();
            gameState = playState;
            System.out.println("Oyun başarıyla yüklendi.");
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }
    
    

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        tileM.draw(g2);

        if (gameState == playState && zombieList != null && player != null) {
            for (Entity zombie : zombieList) {
                zombie.draw(g2);
            }

            for (Bullet b : bulletList) {
                b.draw(g2);
            }

            player.draw(g2);
        }

        uı.draw(g2);
        // g2.dispose();// Program bu olmadan da çalışır ancak pratikliği artırır, ne
        // yapıyor bilmiyom :D
    }
}
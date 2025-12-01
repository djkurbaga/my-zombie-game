package main;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import guns.Gun;

public class UI {

    GamePanel gp;
    Font font30, font60;
    BufferedImage menuBackground;

    public int commandNum = 0;

    public UI(GamePanel gp) {
        this.gp = gp;
        font30 = new Font("Arial", Font.PLAIN, 30);
        font60 = new Font("Arial", Font.BOLD, 60);

        try {
            menuBackground = ImageIO.read(getClass().getResourceAsStream("/menu.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void draw(Graphics2D g2) {

        if (gp.gameState == gp.gameOverState) {
            g2.setFont(new Font("Arial", Font.BOLD, 60));
            g2.setColor(Color.RED);
            String text = "OYUNU KAYBETTİNİZ";
            int x = gp.screenWidth / 2 - g2.getFontMetrics().stringWidth(text) / 2;
            g2.drawString(text, x, gp.screenHeight / 2 - 100);
        
            g2.setFont(new Font("Arial", Font.PLAIN, 30));
            g2.setColor(commandNum == 0 ? Color.YELLOW : Color.WHITE);
            String exit = "> Çıkış Yap";
            int exitX = gp.screenWidth / 2 - g2.getFontMetrics().stringWidth(exit) / 2;
            g2.drawString(exit, exitX, gp.screenHeight / 2 + 50);
        }

        if (gp.gameState == gp.menuState) {
            drawMainMenu(g2);
        } else if (gp.gameState == gp.playState) {
            drawPlayerUI(g2);
        } else if (gp.gameState == gp.pauseState) {
            drawPauseScreen(g2);
        }

        if (gp.gameWon) {
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 40F));
            g2.setColor(Color.YELLOW);
            String text = "🎉 OYUNU KAZANDINIZ! 🎉";
            int x = gp.screenWidth / 2 - g2.getFontMetrics().stringWidth(text) / 2;
            int y = gp.screenHeight / 2;
            g2.drawString(text, x, y);
        }

        if (gp.player == null || gp.player.currentGun == null) return;

        int y = 120;
        g2.setFont(new Font("Arial", Font.PLAIN, 20));
        g2.setColor(Color.WHITE);
        g2.drawString("Açılan Silahlar:", 20, y);
        y += 25;
        for (Gun gun : gp.player.guns) {
            if (gun.unlocked) {
                g2.drawString("✔ " + gun.getName(), 20, y);
                y += 20;
            }
        }
    }

    // Ana Menü
    public void drawMainMenu(Graphics2D g2) {
        // Arkaplan resmi çiz
        g2.drawImage(menuBackground, 0, 0, gp.screenWidth, gp.screenHeight, null);

        g2.setFont(font60);
        String title = "ZOMBIE HUNTER";
        int titleWidth = (int) g2.getFontMetrics().getStringBounds(title, g2).getWidth();
        g2.setColor(Color.white);
        g2.drawString(title, gp.screenWidth / 2 - titleWidth / 2, 100);

        g2.setFont(font30);
        String[] menuItems = { "OYNA", "OYUN YÜKLE", "ÇIKIŞ" };
        for (int i = 0; i < menuItems.length; i++) {
            int itemWidth = (int) g2.getFontMetrics().getStringBounds(menuItems[i], g2).getWidth();
            int x = gp.screenWidth / 2 - itemWidth / 2;
            int y = 225 + (i * 50);

            if (commandNum == i) {
                g2.setColor(Color.yellow);
                g2.drawString("> " + menuItems[i], x - 30, y);
            } else {
                g2.setColor(Color.white);
                g2.drawString(menuItems[i], x, y);
            }
        }
    }

    public void drawPlayerUI(Graphics2D g2) {
        if (gp.player == null || gp.player.currentGun == null) {
            return; // player veya currentGun null ise metottan çık.
        }

        g2.setFont(font30);
        g2.setColor(Color.white);

        // Sol üst: seçili silah ve mermi miktarı
        String currentGun = gp.player.currentGun.getName();
        int ammo = gp.player.currentGun.getCurrentAmmo();
        int totalAmmo = gp.player.currentGun.getTotalAmmo();
        g2.drawString("Silah: " + currentGun, 20, 40);
        g2.drawString("Mermi: " + ammo + " / " + totalAmmo, 20, 80);

        // Sağ üst: oyuncu canı ve puanı
        int health = gp.player.health;
        int score = gp.playerScore;
        String healthText = "Can: " + health;
        String scoreText = "Puan: " + score;
        int healthWidth = (int) g2.getFontMetrics().getStringBounds(healthText, g2).getWidth();
        int scoreWidth = (int) g2.getFontMetrics().getStringBounds(scoreText, g2).getWidth();

        g2.drawString(healthText, gp.screenWidth - healthWidth - 20, 40);
        g2.drawString(scoreText, gp.screenWidth - scoreWidth - 20, 80);

        // Dalga numarasını göster (ortaya üst tarafa)
        String waveText = "Dalga: " + gp.waveManager.currentWave;
        int waveTextWidth = (int) g2.getFontMetrics().getStringBounds(waveText, g2).getWidth();
        g2.drawString(waveText, gp.screenWidth / 2 - waveTextWidth / 2, 40);
    }

    public void drawPauseScreen(Graphics2D g2) {
        g2.setFont(font60);
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        g2.setColor(Color.white);
        String pauseText = "OYUN DURDU";
        int pauseWidth = (int) g2.getFontMetrics().getStringBounds(pauseText, g2).getWidth();
        g2.drawString(pauseText, gp.screenWidth / 2 - pauseWidth / 2, gp.screenHeight / 2 - 100);

        g2.setFont(font30);
        String[] options = { "Devam Et", "Oyunu Kaydet", "Çıkış Yap" };

        for (int i = 0; i < options.length; i++) {
            int optionWidth = (int) g2.getFontMetrics().getStringBounds(options[i], g2).getWidth();
            int x = gp.screenWidth / 2 - optionWidth / 2;
            int y = gp.screenHeight / 2 + (i * 40);

            if (commandNum == i) {
                g2.setColor(Color.yellow);
                g2.drawString("> " + options[i], x - 20, y);
            } else {
                g2.setColor(Color.white);
                g2.drawString(options[i], x, y);
            }
        }
    }
}

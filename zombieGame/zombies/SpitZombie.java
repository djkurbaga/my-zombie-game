package zombies;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import entity.Bullet;
import entity.Entity;
import main.GamePanel;

public class SpitZombie extends Entity {

    int screenX;
    int screenY;

    private int shootCooldown = 0;
    private final int shootingRange = 200;

    public SpitZombie(GamePanel gp, int x, int y) {
        super(gp);
        getZombieImage();
        puan = 25;
        health = 20;
        maxHealth = health;
        damage = 5;

        worldX = x * gp.tileSize;
        worldY = y * gp.tileSize;

        this.direction = "sag";
        solidArea = new Rectangle(16, 0, 16, 36);
    }

    public void update() {
        oldWorldX1 = worldX;
        oldWorldY1 = worldY;

        int distanceX = gp.player.worldX - worldX;
        int distanceY = gp.player.worldY - worldY;
        double distanceToPlayer = Math.sqrt(distanceX * distanceX + distanceY * distanceY);

        if (distanceToPlayer > shootingRange) {
            playerSpeedX = (distanceX > 0) ? 2 : -2;
            playerSpeedY = (distanceY > 0) ? 2 : -2;

            if (playerSpeedX > 0)
                direction = "sag";
            else
                direction = "sol";

            // yatay çarpışma kontrolü
            int oldWorldX = worldX;
            worldX += playerSpeedX;
            collisionOnX = false;
            gp.cChecker.checkTileHorizontal(this);
            if (collisionOnX || gp.cChecker.checkZombieCollision(this)) {
                worldX = oldWorldX;
            }

            // dikey çarpışma kontrolü
            int oldWorldY = worldY;
            worldY += playerSpeedY;
            collisionOnY = false;
            gp.cChecker.checkTileVertical(this);
            if (collisionOnY || gp.cChecker.checkZombieCollision(this)) {
                worldY = oldWorldY;
            }

        } else {
            // Atış mekanizması
            if (shootCooldown <= 0) {
                shootAtPlayer();
                shootCooldown = 90; // yeniden ateşleme süresi (2 saniye)
            }
        }

        if (shootCooldown > 0)
            shootCooldown--;

        // Sprite animasyonu güncelleme
        spriteCounter++;
        if (spriteCounter > 5) {
            spriteNum = (spriteNum + 1) % 6;
            spriteCounter = 0;
        }

    }

    private void shootAtPlayer() {
        // Zombi world pozisyonundan oyuncuya doğru açı hesaplanıyor
        double angle = Math.atan2(gp.player.worldY + gp.tileSize / 2 - worldY, gp.player.worldX + gp.tileSize / 2 - worldX);

        // Zombinin world pozisyonundan bullet oluştur
        int spitX = worldX - (gp.player.worldX - gp.player.screenX) + gp.tileSize / 2;
        int spitY = worldY - (gp.player.worldY - gp.player.screenY) + gp.tileSize / 2;

        Bullet spit = new Bullet(spitX, spitY, angle, 10, false, false, true, gp);
        gp.bulletList.add(spit);

    }

    public void getZombieImage() {
        try {
            right[0] = ImageIO.read(getClass().getResourceAsStream("/zombies/spitZ/sag1.png"));
            right[1] = ImageIO.read(getClass().getResourceAsStream("/zombies/spitZ/sag2.png"));
            right[2] = ImageIO.read(getClass().getResourceAsStream("/zombies/spitZ/sag3.png"));
            right[3] = ImageIO.read(getClass().getResourceAsStream("/zombies/spitZ/sag4.png"));
            right[4] = ImageIO.read(getClass().getResourceAsStream("/zombies/spitZ/sag5.png"));
            right[5] = ImageIO.read(getClass().getResourceAsStream("/zombies/spitZ/sag6.png"));

            left[0] = ImageIO.read(getClass().getResourceAsStream("/zombies/spitZ/sol1.png"));
            left[1] = ImageIO.read(getClass().getResourceAsStream("/zombies/spitZ/sol2.png"));
            left[2] = ImageIO.read(getClass().getResourceAsStream("/zombies/spitZ/sol3.png"));
            left[3] = ImageIO.read(getClass().getResourceAsStream("/zombies/spitZ/sol4.png"));
            left[4] = ImageIO.read(getClass().getResourceAsStream("/zombies/spitZ/sol5.png"));
            left[5] = ImageIO.read(getClass().getResourceAsStream("/zombies/spitZ/sol6.png"));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void draw(Graphics2D g2) {
        BufferedImage image = null;

        switch (direction) {
            case "sol":
                image = left[spriteNum];
                break;
            case "sag":
                image = right[spriteNum];
                break;
            default:
                image = right[spriteNum];
                break;
        }

        screenX = worldX - gp.player.worldX + gp.player.screenX;
        screenY = worldY - gp.player.worldY + gp.player.screenY;

        g2.drawImage(image, screenX, screenY, image.getWidth(), image.getHeight(), null);

        // Health bar çiz (örnek: genişlik=40, yükseklik=5)
        drawHealthBar(g2, screenX + image.getWidth()/2, screenY, 40, 5);        
    }
}

package zombies;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import entity.Entity;
import main.GamePanel;

public class ReptileZombie extends Entity{

    int screenX;
    int screenY;

    // Sürüngen zombiye özel değişkenler
    // Atlamayı kontrol etmek için
    boolean isJumping = false;
    boolean preparingJump = false;
    int jumpCooldown = 0;
    int jumpDistance = 350; // zombi atlama için oyuncuya ne kadar yakın olmalı
    int jumpSpeed = 25; // atlama sırasındaki hareket hızı
    int normalSpeed = 2; // normal hareket hızı
    int jumpDuration = 30; // atlama süresi (frame cinsinden)
    int jumpCounter = 0;

    // Oyuncunun pozisyonunu atlama sırasında takip etmek için
    int targetX, targetY;

    public ReptileZombie(GamePanel gp, int x, int y) {
        super(gp);
        getZombieImage();
        puan = 20;
        health = 20;
        maxHealth = health;
        damage = 1;

        worldX = x * gp.tileSize;
        worldY = y * gp.tileSize;

        this.direction = "sag";
        solidArea = new Rectangle(16, 0, 16 ,36);
    }

        public void getZombieImage(){
        try {

            right[0] = ImageIO.read(getClass().getResourceAsStream("/zombies/sürüngen/sag1.png"));
            right[1] = ImageIO.read(getClass().getResourceAsStream("/zombies/sürüngen/sag2.png"));
            right[2] = ImageIO.read(getClass().getResourceAsStream("/zombies/sürüngen/sag3.png"));
            right[3] = ImageIO.read(getClass().getResourceAsStream("/zombies/sürüngen/sag4.png"));
            right[4] = ImageIO.read(getClass().getResourceAsStream("/zombies/sürüngen/sag5.png"));
            right[5] = ImageIO.read(getClass().getResourceAsStream("/zombies/sürüngen/sag6.png"));

            left[0] = ImageIO.read(getClass().getResourceAsStream("/zombies/sürüngen/saol1.png"));
            left[1] = ImageIO.read(getClass().getResourceAsStream("/zombies/sürüngen/saol2.png"));
            left[2] = ImageIO.read(getClass().getResourceAsStream("/zombies/sürüngen/saol3.png"));
            left[3] = ImageIO.read(getClass().getResourceAsStream("/zombies/sürüngen/saol4.png"));
            left[4] = ImageIO.read(getClass().getResourceAsStream("/zombies/sürüngen/saol5.png"));
            left[5] = ImageIO.read(getClass().getResourceAsStream("/zombies/sürüngen/saol6.png"));

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void update() {
        oldWorldX1 = worldX;
        oldWorldY1 = worldY;
        
        //System.out.println(worldX + " " + worldY + " " + gp.player.worldX + " " + gp.player.worldY);

        playerSpeedX = 0;
        playerSpeedY = 0;

        // Oyuncu ile mesafeyi hesapla
        int distanceX = gp.player.worldX - worldX;
        int distanceY = gp.player.worldY - worldY;
        double distanceToPlayer = Math.sqrt(distanceX * distanceX + distanceY * distanceY);

        if (!isJumping && jumpCooldown <= 0 && distanceToPlayer <= jumpDistance && !preparingJump) {
            preparingJump = true;
            jumpCounter = 0;

            // Oyuncunun şu anki pozisyonunu hedef olarak al
            targetX = gp.player.worldX;
            targetY = gp.player.worldY;
        }

        if (preparingJump) {
            jumpCounter++;
            if (jumpCounter >= 10) { // hazırlık süresi, bu süre animasyonun başlaması için bekleyecek süre
                isJumping = true;
                preparingJump = false;
                jumpCounter = 0;
            }
        }

        if (isJumping) {
            // Atlama işlemi sırasında hızlı hareket et
            double angle = Math.atan2(targetY - worldY, targetX - worldX);
            playerSpeedX = (int) (jumpSpeed * Math.cos(angle));
            playerSpeedY = (int) (jumpSpeed * Math.sin(angle));

            jumpCounter++;
            if (jumpCounter >= jumpDuration) {
                isJumping = false;
                jumpCooldown = 50; // yeniden atlama için cooldown (2 saniye gibi düşünebilirsin)
                jumpCounter = 0;
            }
        } else {
            // Normal hareket (oyuncuya doğru)
            playerSpeedX = (distanceX > 0) ? normalSpeed : -normalSpeed;
            playerSpeedY = (distanceY > 0) ? normalSpeed : -normalSpeed;
        }

        // Cooldown azaltımı
        if (jumpCooldown > 0) {
            jumpCooldown--;
        }

        // X ekseninde hareket
        if (gp.player.worldX <= worldX && !isJumping) {
            playerSpeedX = -2;;// sola hareket
            if (gp.player.worldX < worldX ) direction = "sol";
        } else if (gp.player.worldX > worldX) {
            playerSpeedX = 2;   ;// sağa hareket
            direction = "sag";
        }

        // yatay çarpışma kontrolü
        int oldWorldX = worldX;
        worldX += playerSpeedX;
        collisionOnX = false;
        gp.cChecker.checkTileHorizontal(this);
        if(collisionOnX|| gp.cChecker.checkZombieCollision(this)) {
            worldX = oldWorldX;
            playerSpeedX = 0;
        }

        // Y ekseninde hareket 
        if (gp.player.worldY <= worldY && !isJumping) {// yukarı
            playerSpeedY = -2;
        } else if (gp.player.worldY > worldY) {//asagı
            playerSpeedY = 2;
        }

        // dikey çarpışma kontrolü
        int oldWorldY = worldY;
        worldY += playerSpeedY;
        collisionOnY = false;
        gp.cChecker.checkTileVertical(this);
        if(collisionOnY|| gp.cChecker.checkZombieCollision(this)) {
            worldY = oldWorldY;
            playerSpeedY = 0;
        }

        // Sprite animasyonu güncelleme
        spriteCounter++;
        if(spriteCounter > 5){
            if(spriteNum > 5){
                spriteNum = 1;
            }
            spriteNum++;
            spriteCounter = 0;
        }
    }

    public void draw(Graphics2D g2){

        BufferedImage image = null;

        switch(direction) {
            case "sol":
                image = left[spriteNum - 1];
                break;
            case "sag":
                image = right[spriteNum - 1];
                break;
            case "up":// şimdilik gerek yok
                image = up[spriteNum -1];
                break;
            case "down":
                image = down[spriteNum -1];
                break;
        }

        screenX = worldX - gp.player.worldX + gp.player.screenX;
        screenY = worldY - gp.player.worldY + gp.player.screenY;

        g2.drawImage(image, screenX, screenY, image.getWidth(), image.getHeight(), null);

        // Health bar çiz (örnek: genişlik=40, yükseklik=5)
        drawHealthBar(g2, screenX + image.getWidth()/2, screenY, 40, 5);
    }



    
}

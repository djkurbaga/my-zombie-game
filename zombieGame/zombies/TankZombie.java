package zombies;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import entity.Entity;
import main.GamePanel;

public class TankZombie extends Entity{

    int screenX;
    int screenY;

    public TankZombie(GamePanel gp, int x, int y) {
        super(gp);
        getZombieImage();
        puan = 40;
        health = 200;
        maxHealth = health;
        damage = 10;

        worldX = x * gp.tileSize;
        worldY = y * gp.tileSize;

        this.direction = "sag";
        solidArea = new Rectangle(16, 0, 16 ,36);
    }

        public void getZombieImage(){
        try {

            right[0] = ImageIO.read(getClass().getResourceAsStream("/zombies/tankZ/sag1.png"));
            right[1] = ImageIO.read(getClass().getResourceAsStream("/zombies/tankZ/sag2.png"));
            right[2] = ImageIO.read(getClass().getResourceAsStream("/zombies/tankZ/sag3.png"));
            right[3] = ImageIO.read(getClass().getResourceAsStream("/zombies/tankZ/sag4.png"));
            right[4] = ImageIO.read(getClass().getResourceAsStream("/zombies/tankZ/sag5.png"));
            right[5] = ImageIO.read(getClass().getResourceAsStream("/zombies/tankZ/sag6.png"));

            left[0] = ImageIO.read(getClass().getResourceAsStream("/zombies/tankZ/sol1.png"));
            left[1] = ImageIO.read(getClass().getResourceAsStream("/zombies/tankZ/sol2.png"));
            left[2] = ImageIO.read(getClass().getResourceAsStream("/zombies/tankZ/sol3.png"));
            left[3] = ImageIO.read(getClass().getResourceAsStream("/zombies/tankZ/sol4.png"));
            left[4] = ImageIO.read(getClass().getResourceAsStream("/zombies/tankZ/sol5.png"));
            left[5] = ImageIO.read(getClass().getResourceAsStream("/zombies/tankZ/sol6.png"));


        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void update(){
        oldWorldX1 = worldX;
        oldWorldY1 = worldY;
        //System.out.println(worldX + " " + worldY + " " + gp.player.worldX + " " + gp.player.worldY);

        playerSpeedX = 0;
        playerSpeedY = 0;

        // X ekseninde hareket
        if (gp.player.worldX <= worldX ) {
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

        // Y ekseninde hareket (isteğe bağlı: diagonal hareket için ayrı bir kontrol eklenebilir)
        if (gp.player.worldY <= worldY ) {// yukarı
            playerSpeedY = -1;
        } else if (gp.player.worldY > worldY) {//asagı
            playerSpeedY = 1;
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

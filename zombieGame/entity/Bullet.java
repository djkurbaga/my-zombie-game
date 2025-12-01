package entity;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

import main.GamePanel;

public class Bullet {
    public int mermiX, mermiY;
    public double angle;
    public int speed;
    public boolean active = true;
    public BufferedImage bulletImage;
    boolean isItRoket = false;
    public boolean sniper = false;
    public boolean spit = false;
    GamePanel gp;

    public Rectangle hitbox;

    public Bullet(int x, int y, double angle, int speed, boolean roket, boolean sniper, boolean spit, GamePanel gp) {
        this.gp = gp;

        this.angle = angle;
        this.speed = speed;
        
        this.isItRoket = roket;
        this.sniper = sniper;
        this.spit = spit;

        loadBulletImage();

        int offsetX = bulletImage.getWidth() / 2;
        int offsetY = bulletImage.getHeight() / 2;
        
        mermiX += x - offsetX;
        mermiY += y - offsetY;

        hitbox = new Rectangle(mermiX, mermiY, bulletImage.getWidth(), bulletImage.getHeight());
        
    }
    
    private void loadBulletImage() {
        try {
            if(!isItRoket&&!spit){
                bulletImage = ImageIO.read(getClass().getResourceAsStream("/guns/mermi.png"));
            }
            else if(spit){
                bulletImage = ImageIO.read(getClass().getResourceAsStream("/guns/spit.png"));
            }
            else if(isItRoket){
                bulletImage = ImageIO.read(getClass().getResourceAsStream("/guns/roket.png"));
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void update() {
        if(gp.player.playerSpeedX != 0) {
            mermiX += speed * Math.cos(angle) - gp.player.playerSpeedX;
        } else mermiX += speed * Math.cos(angle) ;
        if(gp.player.screenY != 0) {
            mermiY += speed * Math.sin(angle) - gp.player.playerSpeedY;
        }
        
        
        hitbox.x = mermiX;
        hitbox.y = mermiY;

        //checkCollisionWithTiles();

        // Ekran dışına çıktıysa aktifliğini kapat
        if (mermiX < 0 || mermiX > 768 || mermiY < 0 || mermiY > 576) { //768 = gp.screenWidth 576 = gp.screenHeight
            active = false;
        }
        if (isItRoket && gp.cChecker.checkBulletCollision(this)) {
            explode();
            active = false;
        }


    }
    private void explode() {
        int explosionRadius = 200;
    
        for (Entity zombie : gp.zombieList) {
            int dx = (zombie.worldX + gp.tileSize / 2) - (mermiX + gp.player.worldX - gp.player.screenX);
            int dy = (zombie.worldY + gp.tileSize / 2) - (mermiY + gp.player.worldY - gp.player.screenY);
            double distance = Math.sqrt(dx*dx + dy*dy);
    
            if (distance <= explosionRadius) {
                zombie.health -= 50; // Roket hasarı ayarlayabilirsin
                System.out.println("Roket patlamasıyla zombiye hasar verildi!");
            }
        }
    }

    public void checkCollisionWithTiles() {
        int tileX = (mermiX) / gp.tileSize;
        int tileY = (mermiY) / gp.tileSize;

        int tileNum = gp.tileM.mapTileNum[tileX][tileY];
    
        if (gp.tileM.tile[tileNum].collision) {
            active = false;
        }
    }
    
    
    public void draw(Graphics2D g2) {
        if(active) {

            //g2.drawImage(mermi, mermiX, mermiY, 48, 48, null);

            // Mermiyi, currentGun.gunImage'i, oyuncunun merkezine göre döndürülmüş olarak çizelim
            AffineTransform oldTransform = g2.getTransform();
            AffineTransform at = new AffineTransform();
            // Mermiyi konumuna taşı
            at.translate(mermiX, mermiY);
            // Resmin kendi merkezini pivot alarak döndür (pivot: resmin yarısı)
            at.rotate(angle, bulletImage.getWidth() / 2, bulletImage.getHeight() / 2); // mermi.getWidth() / 2.0
            g2.drawImage(bulletImage, at, null);
            g2.setTransform(oldTransform);
        }
    }
}

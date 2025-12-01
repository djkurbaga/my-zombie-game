package entity;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import guns.Gun;
import guns.PiyadeTufek;
import guns.Pompali;
import guns.RoketAtar;
import guns.Sniper;
import guns.Tabanca;
import main.GamePanel;
import main.KeyHandler;

public class Player extends Entity{
    
    KeyHandler keyH;

    public Gun currentGun;    // Oyuncunun o an elinde olan silah

 // Sarı sarı yanıyordu sinirimi bozdu
    private Gun tabanca;
    @SuppressWarnings("unused")
    private Gun piyadeTufek;
    @SuppressWarnings("unused")
    private Gun sniper;
    @SuppressWarnings("unused")
    private Gun pompali;
    @SuppressWarnings("unused")
    private Gun roketAtar;

    private long lastSwitchTime = 0;
    private long switchCooldown = 500;

    public List<Gun> guns = new ArrayList<>();
    public int currentGunIndex = 0;
    public double bulletAngle = 0;

    public final int screenX;
    public final int screenY;
    public int gunX;
    public int gunY;
    int yariCap = 5;
    double angle;
    double currentGunAngle;

    int centerX;
    int centerY;

    private long lastShotTime = 0;

    public Player(GamePanel gp, KeyHandler keyH){

        super(gp);

        this.keyH = keyH;

        health = 500;
        maxHealth = health;

        screenX = gp.screenWidth/2 - gp.tileSize / 2;
        screenY = gp.screenHeight/2 - gp.tileSize / 2;

        solidArea = new Rectangle();
        solidArea.x = 16;
        solidArea.y = 24;
        solidArea.width = 16;
        solidArea.height = 24;

        setDefaultValues();
        getPlayerImage();

        guns.add(tabanca = new Tabanca(gp)); tabanca.unlocked = true;
        guns.add(piyadeTufek = new PiyadeTufek(gp));
        guns.add(pompali = new Pompali(gp));
        guns.add(sniper = new Sniper(gp));
        guns.add(roketAtar = new RoketAtar(gp));

        currentGun = guns.get(currentGunIndex);

        currentGunAngle = 0;
        angle = 0;
        currentGun.gunImage = currentGun.gunImage_sol;

    }
    public void setDefaultValues() {
        
        worldX = gp.tileSize * 9;
        worldY = gp.tileSize * 8; // karakterin başlangıç konumu belirlendi
        direction = "down";
    }
    public void getPlayerImage(){
        try {
            up[0] = ImageIO.read(getClass().getResourceAsStream("/player/arka_kos1.png"));
            up[1] = ImageIO.read(getClass().getResourceAsStream("/player/arka_kos2.png"));
            up[2] = ImageIO.read(getClass().getResourceAsStream("/player/arka_kos3.png"));
            up[3] = ImageIO.read(getClass().getResourceAsStream("/player/arka_kos4.png"));
            up[4] = ImageIO.read(getClass().getResourceAsStream("/player/arka_kos5.png"));
            up[5] = ImageIO.read(getClass().getResourceAsStream("/player/arka_kos6.png"));

            down[0] = ImageIO.read(getClass().getResourceAsStream("/player/one_kos1.png"));
            down[1] = ImageIO.read(getClass().getResourceAsStream("/player/one_kos2.png"));
            down[2] = ImageIO.read(getClass().getResourceAsStream("/player/one_kos3.png"));
            down[3] = ImageIO.read(getClass().getResourceAsStream("/player/one_kos4.png"));
            down[4] = ImageIO.read(getClass().getResourceAsStream("/player/one_kos5.png"));
            down[5] = ImageIO.read(getClass().getResourceAsStream("/player/one_kos6.png"));

            right[0] = ImageIO.read(getClass().getResourceAsStream("/player/saga_kos1.png"));
            right[1] = ImageIO.read(getClass().getResourceAsStream("/player/saga_kos2.png"));
            right[2] = ImageIO.read(getClass().getResourceAsStream("/player/saga_kos3.png"));
            right[3] = ImageIO.read(getClass().getResourceAsStream("/player/saga_kos4.png"));
            right[4] = ImageIO.read(getClass().getResourceAsStream("/player/saga_kos5.png"));
            right[5] = ImageIO.read(getClass().getResourceAsStream("/player/saga_kos6.png"));

            left[0] = ImageIO.read(getClass().getResourceAsStream("/player/sola_kos1.png"));
            left[1] = ImageIO.read(getClass().getResourceAsStream("/player/sola_kos2.png"));
            left[2] = ImageIO.read(getClass().getResourceAsStream("/player/sola_kos3.png"));
            left[3] = ImageIO.read(getClass().getResourceAsStream("/player/sola_kos4.png"));
            left[4] = ImageIO.read(getClass().getResourceAsStream("/player/sola_kos5.png"));
            left[5] = ImageIO.read(getClass().getResourceAsStream("/player/sola_kos6.png"));

            idle[0] = ImageIO.read(getClass().getResourceAsStream("/player/pia1.png"));
            idle[1] = ImageIO.read(getClass().getResourceAsStream("/player/pia2.png"));
            idle[2] = ImageIO.read(getClass().getResourceAsStream("/player/pia3.png"));
            idle[3] = ImageIO.read(getClass().getResourceAsStream("/player/pia4.png"));
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void unlockGun(String gunName) {
        for (Gun g : guns) {
            if (g.getName().equalsIgnoreCase(gunName)) {
                g.unlocked = true;
                System.out.println(gunName + " açıldı!");
            }
        }
    }

    public void update() {

        
        //System.out.println(worldX + " " + worldY);
        if(!keyH.downPressed||!keyH.upPressed||!keyH.rightPressed||!keyH.leftPressed){
            direction = "idle";
        }
        playerSpeedX = 0;
        playerSpeedY = 0;
    
        // hareket yönüne göre hız belirleniyor
        if(keyH.downPressed) {
            direction = "down";
            playerSpeedY = 6;
        } else if(keyH.upPressed) {
            direction = "up";
            playerSpeedY = -6;
        }
    
        if(keyH.rightPressed) {
            direction = "right";
            playerSpeedX = 6;
        } else if(keyH.leftPressed) {
            direction = "left";
            playerSpeedX = -6;
        }
    
        // dikey çarpışma kontrolü
        int oldWorldY = worldY;
        worldY += playerSpeedY;
        collisionOnY = false;
        gp.cChecker.checkTileVertical(this);
        if(collisionOnY) {
            worldY = oldWorldY;
            playerSpeedY = 0;
        }
    
        // yatay çarpışma kontrolü
        int oldWorldX = worldX;
        worldX += playerSpeedX;
        collisionOnX = false;
        gp.cChecker.checkTileHorizontal(this);
        if(collisionOnX) {
            worldX = oldWorldX;
            playerSpeedX = 0;
        }
        
        spriteCounter++;
        if(spriteCounter > 5){
            if(spriteNum > 5){
                spriteNum = 1;
            }
            if(idleNum > 3){
                idleNum = 1;
            }
            spriteNum ++;
            idleNum++;
            spriteCounter = 0;
        }

        // Fare koordinatlarını GamePanel'den al (MouseMotionListener ile)

        // Oyuncu merkezini hesapla (panel koordinatları)
        centerX = screenX + gp.tileSize / 2;
        centerY = screenY + gp.tileSize / 2;

        // Eğer farenin konumu oyuncunun solundaysa, sol silah görüntüsünü kullan
        if (gp.mouseX < centerX) {
            angle = Math.atan2(centerY - gp.mouseY, centerX - gp.mouseX);
            currentGun.gunImage = currentGun.gunImage_sol; // sol 
            // Sol taraf için, silahı oyuncunun soluna yakın bir noktaya yerleştirelim
            gunX = centerX - (int)(yariCap * Math.cos(angle)) - currentGun.gunImage.getWidth()/2;
            gunY = centerY - (int)(yariCap * Math.sin(angle)) - currentGun.gunImage.getHeight()/2;

        } else { // Sağ tarafta ise
            angle = Math.atan2(gp.mouseY - centerY, gp.mouseX - centerX);
            currentGun.gunImage = currentGun.gunImage_sag; // sağ
            // Sağ taraf için, oyuncunun sağında uygun bir pozisyon hesaplayalım
            gunX = centerX + (int)(yariCap * Math.cos(angle)) - currentGun.gunImage.getWidth()/2;
            gunY = centerY + (int)(yariCap * Math.sin(angle)) - currentGun.gunImage.getHeight()/2;

        }

        // Klavyede R'ye basılırsa reload
        if(keyH.reloadPressed) {
            currentGun.reload();
            currentGun.isReloading = false;
        } 

        // Farenin sol tuşuna basıldıysa veya klavyede ateş tuşu vs. -> shoot
        long shootCooldown = (long)((60/currentGun.fireRate)*1000);
        long currentTime = System.currentTimeMillis();

        if (gp.mouseLeftPressed) {
            if (currentTime - lastShotTime >= shootCooldown) {
                
                bulletAngle = Math.atan2(gp.mouseY - centerY, gp.mouseX - centerX);


                currentGun.shoot(centerX , centerY , bulletAngle, gp);
                lastShotTime = currentTime;
            }
        }
        // if(mouseLeftClicked) currentGun.shoot();


    }

    // Silah değiştirme
    public void switchToNextGun() {
        long now = System.currentTimeMillis();
        if(now - lastSwitchTime < switchCooldown) return;
    
        int originalIndex = currentGunIndex;
        do {
            currentGunIndex = (currentGunIndex + 1) % guns.size();
        } while (!guns.get(currentGunIndex).unlocked && currentGunIndex != originalIndex);
    
        currentGun = guns.get(currentGunIndex);
        lastSwitchTime = now;
    }
    public void switchToPreviousGun() {
        long now = System.currentTimeMillis();
        if (now - lastSwitchTime < switchCooldown) return;
    
        int originalIndex = currentGunIndex;
        do {
            currentGunIndex = (currentGunIndex - 1 + guns.size()) % guns.size();
        } while (!guns.get(currentGunIndex).unlocked && currentGunIndex != originalIndex);
    
        currentGun = guns.get(currentGunIndex);
        lastSwitchTime = now;
    }
    public void draw(Graphics2D g2) {

/*         g2.setColor(Color.white);
        g2.fillRect(x, y, gp.tileSize, gp.tileSize); */

        BufferedImage image = null;

        switch(direction) {
        case "up":
            image = up[spriteNum - 1];
            break;
        case "down":
            image = down[spriteNum - 1];
            break;
        case "right":
            image = right[spriteNum - 1];
            break;
        case "left":
            image = left[spriteNum - 1];
            break;
        case "idle":
            image = idle[idleNum -1];
            break;
        }
        // Player konum çizdik
        g2.drawImage(image, screenX, screenY, gp.tileSize, gp.tileSize, null);
        
        // Health bar çiz (örnek: genişlik=40, yükseklik=5)
        drawHealthBar(g2, screenX + image.getWidth()/2, screenY, 40, 5);
        
        // Silahı, currentGun.gunImage'i, oyuncunun merkezine göre döndürülmüş olarak çizelim
        AffineTransform oldTransform = g2.getTransform();
        AffineTransform at = new AffineTransform();
        // Silahın konumuna taşı
        at.translate(gunX, gunY);
        // Resmin kendi merkezini pivot alarak döndür (pivot: resmin yarısı)
        if (currentGun.gunImage != null) {
            at.rotate(angle, currentGun.gunImage.getWidth() / 2.0, currentGun.gunImage.getHeight() / 2.0);
            g2.drawImage(currentGun.gunImage, at, null);
        }
        g2.setTransform(oldTransform);

        
    }

}

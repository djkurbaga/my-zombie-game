package entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import main.GamePanel;

public abstract class Entity {

    public enum DropType { NONE, AMMO, HEALTH }
    public DropType dropType = DropType.NONE;
    
    public GamePanel gp;

    public int oldWorldX1, oldWorldY1;

    public int puan;


    public int health;
    public int damage;
    public int maxHealth;
 
    public int worldX, worldY; // karakterin konumu olacak
    public int playerSpeedX ;
    public int playerSpeedY ;

    public Rectangle solidArea;
    public boolean collisionOnX = false;
    public boolean collisionOnY = false; 

    public BufferedImage[] up = new BufferedImage[6];
    public BufferedImage[] down = new BufferedImage[6];
    public BufferedImage[] right = new BufferedImage[6];
    public BufferedImage[] left = new BufferedImage[6];
    BufferedImage[] idle = new BufferedImage[4];
    public String direction;
 
    public int spriteCounter = 1;
    public int spriteNum = 1;
    public int idleNum = 1;

    public Entity(GamePanel gp){
        this.gp = gp;
    }
    
    public abstract void draw(Graphics2D g2);

    public abstract void update();

    public void drawHealthBar(Graphics2D g2, int screenX, int screenY, int width, int height) {
        double healthPercent = (double) health / maxHealth;
        
        // Arkaplan (siyah)
        g2.setColor(Color.black);
        g2.fillRect(screenX - width / 2, screenY - height, width, height);
        
        // Can (yeşil)
        g2.setColor(Color.red);
        if(this instanceof Player){
            g2.setColor(Color.green);
        }
        g2.fillRect(screenX - width / 2, screenY - height, (int)(width * healthPercent), height);
        
        // Kenarlık (beyaz)
        g2.setColor(Color.white);
        g2.drawRect(screenX - width / 2, screenY - height, width, height);
    }
}

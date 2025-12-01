package guns;

import java.awt.image.BufferedImage;

import main.GamePanel;

public abstract class Gun {

    public boolean unlocked = false;
    
    protected String name;       // Silahın adı
    protected int magazineSize;   // Şarjör kapasitesi (örn. 12, 30 vs.)
    public int currentAmmo;    // Şarjörde kalan mermi
    public int totalAmmo;      // Toplam eldeki mermi (yedek)
    protected int damage;         // Her bir mermi veya atışın verdiği hasar
    public double fireRate;    // Ateş hızı (örn. saniyede kaç mermi, ya da 120 mermi/dk)
    protected double reloadTime;  // Yeniden doldurma süresi
    public boolean isReloading; 
    public BufferedImage gunImage, gunImage_sag, gunImage_sol;
    public int bulletSpeed;

    GamePanel gp;

    public abstract void shoot(int startX, int startY, double angle, GamePanel gp);

    public abstract void reload();
    
    // Bazı ortak getter/setter veya yardımcı metotlar (opsiyonel).
    public String getName() { return name; }
    public int getMagazineSize() { return magazineSize; }
    public int getCurrentAmmo() { return currentAmmo; }
    public int getTotalAmmo() { return totalAmmo; }
    public int getDamage() { return damage; }
    
}

package guns;

import java.io.IOException;

import javax.imageio.ImageIO;

import entity.Bullet;
import main.GamePanel;

public class Pompali extends Gun{

    public Pompali(GamePanel gp) {
        this.name = "Pompalı";
        this.magazineSize = 5;
        this.currentAmmo = 5;
        this.totalAmmo = 45;     // Sınırsız gibi davranmak istersen
        this.damage = 35;
        this.fireRate = 60.0;     
        this.reloadTime = 1.5;     
        this.isReloading = false;
        this.gp = gp;
        this.bulletSpeed = 15;
        try{
            gunImage_sag =  ImageIO.read(getClass().getResourceAsStream("/guns/pompali_sag.png"));
            gunImage_sol =  ImageIO.read(getClass().getResourceAsStream("/guns/pompali_sol.png"));
        }catch(IOException e){
            e.printStackTrace();
        }

    }
    public void reload() {
        if (isReloading) return;
    
        if (currentAmmo < magazineSize && totalAmmo > 0) {
            isReloading = true;
    
            int neededAmmo = magazineSize - currentAmmo;
            int ammoToLoad = Math.min(neededAmmo, totalAmmo);
    
            currentAmmo += ammoToLoad;
            totalAmmo -= ammoToLoad;
    
            isReloading = false;
            System.out.println(name + " yeniden dolduruldu: +" + ammoToLoad + " mermi");
        }
    }

    public void shoot(int startX, int startY, double angle, GamePanel gp) {

        if (isReloading || currentAmmo <= 0) {
            return;
        }

        if(currentAmmo == 0){
            return;
        }

        currentAmmo--;

        gp.ses.play(4);
        Bullet bullet1 = new Bullet(startX, startY, angle , bulletSpeed, false, false, false, gp);
        gp.bulletList.add(bullet1);

        Bullet bullet2 = new Bullet(startX, startY, angle + 0.1, bulletSpeed, false, false, false, gp);
        gp.bulletList.add(bullet2);

        Bullet bullet3 = new Bullet(startX, startY, angle - 0.1, bulletSpeed, false, false, false, gp);
        gp.bulletList.add(bullet3);

    }
}

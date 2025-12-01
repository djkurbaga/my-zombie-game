package guns;

import java.io.IOException;

import javax.imageio.ImageIO;

import entity.Bullet;
import main.GamePanel;

public class Tabanca extends Gun {

    public Tabanca(GamePanel gp) {
        this.name = "Tabanca";
        this.magazineSize = 12;
        this.currentAmmo = 12;
        this.totalAmmo = 9999;     // Sınırsız gibi davranmak istersen
        this.damage = 20;
        this.fireRate = 120.0;     // 120 mermi/dk
        this.reloadTime = 1.0;     // 1 saniye
        this.isReloading = false;
        this.gp = gp;
        this.bulletSpeed = 10;

        try{
            gunImage_sag =  ImageIO.read(getClass().getResourceAsStream("/guns/tabanca_sag.png"));
            gunImage_sol =  ImageIO.read(getClass().getResourceAsStream("/guns/tabanca_sol.png"));
        }catch(IOException e){
            e.printStackTrace();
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


        gp.ses.play(0);
        Bullet bullet = new Bullet(startX, startY, angle, bulletSpeed, false, false, false, gp);
        gp.bulletList.add(bullet);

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


}

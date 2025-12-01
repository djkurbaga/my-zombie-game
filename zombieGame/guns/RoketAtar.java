package guns;

import java.io.IOException;

import javax.imageio.ImageIO;

import entity.Bullet;
import main.GamePanel;

public class RoketAtar extends Gun{
    
    public RoketAtar(GamePanel gp) {
        this.name = "Roketatar";
        this.magazineSize = 1;
        this.currentAmmo = 1;
        this.totalAmmo = 10;     // Sınırsız gibi davranmak istersen
        this.damage = 90;
        this.fireRate = 30.0;     // 120 mermi/dk
        this.reloadTime = 2.0;     
        this.isReloading = false;
        this.gp = gp;
        this.bulletSpeed = 35;
        try{
            gunImage_sag =  ImageIO.read(getClass().getResourceAsStream("/guns/roketAtar_sag.png"));
            gunImage_sol =  ImageIO.read(getClass().getResourceAsStream("/guns/roketAtar_sol.png"));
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
        Bullet bullet = new Bullet(startX, startY, angle, bulletSpeed, true, false, false, gp);
        gp.bulletList.add(bullet);

    }
}

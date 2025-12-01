package guns;

import java.io.IOException;

import javax.imageio.ImageIO;

import entity.Bullet;
import main.GamePanel;

public class Sniper extends Gun{

    public Sniper(GamePanel gp) {
        this.name = "Sniper";
        this.magazineSize = 5;
        this.currentAmmo = 5;
        this.totalAmmo = 15;     // Sınırsız gibi davranmak istersen
        this.damage = 55;
        this.fireRate = 30.0;     // 30 mermi/dk
        this.reloadTime = 2.0;     // 2 saniye
        this.isReloading = false;
        this.gp = gp;
        this.bulletSpeed = 25;
        try{
            gunImage_sag =  ImageIO.read(getClass().getResourceAsStream("/guns/sniper_sag.png"));
            gunImage_sol =  ImageIO.read(getClass().getResourceAsStream("/guns/sniper_sol.png"));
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


        gp.ses.play(3);;
        currentAmmo--;

        Bullet bullet = new Bullet(startX, startY, angle, bulletSpeed, false, true, false, gp);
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

package guns;

import java.io.IOException;

import javax.imageio.ImageIO;

import entity.Bullet;
import main.GamePanel;

public class PiyadeTufek extends Gun{

    public PiyadeTufek(GamePanel gp) {
        this.name = "Piyade Tüfeği";
        this.magazineSize = 30;
        this.currentAmmo = 30;
        this.totalAmmo = 120;     // Sınırsız gibi davranmak istersen
        this.damage = 15;
        this.fireRate = 600.0;     
        this.reloadTime = 2.5;     
        this.isReloading = false;
        this.gp = gp;
        this.bulletSpeed = 20;
        try{
            gunImage_sag =  ImageIO.read(getClass().getResourceAsStream("/guns/piyade_sag.png"));
            gunImage_sol =  ImageIO.read(getClass().getResourceAsStream("/guns/piyade_sol.png"));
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

        double sapma = - 0.1 + 0.2 * Math.random();
        

        gp.ses.play(2);;
        currentAmmo--;

        Bullet bullet = new Bullet(startX, startY, angle + sapma, bulletSpeed, false, false, false, gp);
        gp.bulletList.add(bullet);

    }
}

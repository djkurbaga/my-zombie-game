package main;

import java.util.Random;
import entity.Entity;
import entity.Entity.DropType;
import zombies.*;

public class WaveManager {

    GamePanel gp;
    Random rand = new Random();

    public int currentWave = 1;
    public final int totalWaves = 15;

    public WaveManager(GamePanel gp) {
        this.gp = gp;
    }

    public void spawnWave() {
        gp.zombieList.clear(); // Önceki zombileri temizle
        int zombieCount = 1 + currentWave * 2; // Dalga arttıkça zombi sayısı artar

        for (int i = 0; i < zombieCount; i++) {
            Entity zombi = generateRandomZombie();
            gp.zombieList.add(zombi);
        }
    }

    private Entity generateRandomZombie() {
        Entity zombie;
        int x, y;

        // Rastgele zombi türleri, dalga sayısına göre değişir:
        int type = rand.nextInt(Math.min(currentWave, 4)); // wave arttıkça çeşitlilik artar

        do {
            x = rand.nextInt(gp.maxWorldCol);
            y = rand.nextInt(gp.maxWorldRow);
        } while (isTileBlocked(x, y));

        switch (type) {
            case 0:
                zombie = new NormalZombie(gp, x, y);
                break;
            case 1:
                zombie = new ReptileZombie(gp, x, y);
                break;
            case 2:
                zombie = new SpitZombie(gp, x, y);
                break;
            case 3:
                zombie = new TankZombie(gp, x, y);
                break;
            default:
                zombie = new NormalZombie(gp, x, y);
        }

        // %25 ihtimalle drop verir
        int dropChance = rand.nextInt(100);
        if (dropChance < 10)
            zombie.dropType = DropType.HEALTH;
        else if (dropChance < 25)
            zombie.dropType = DropType.AMMO;
        else
            zombie.dropType = DropType.NONE;
        return zombie;
    }

    private boolean isTileBlocked(int col, int row) {
        int tileNum = gp.tileM.mapTileNum[col][row];
        return gp.tileM.tile[tileNum].collision;
    }

    public void nextWave() {
        currentWave++;

        if (currentWave > 15) {
            gp.gameWon = true; // Oyun kazanıldı!
            gp.gameState = gp.pauseState; // Oyunu duraklat
            return;
        }

        spawnWave(); // Normal dalga spawn

        if (currentWave == 2) {
            gp.player.unlockGun("Piyade Tüfeği");
            System.out.println("Piyade Tüfeği kazandın!");
        }
        if (currentWave == 4) {
            gp.player.unlockGun("Pompalı");
            System.out.println("Pompalı kazandın!");
        }
        if (currentWave == 6) {
            gp.player.unlockGun("Sniper");
            System.out.println("Sniper kazandın!");
        }
        if (currentWave == 11) {
            gp.player.unlockGun("Roketatar");
            System.out.println("Roketatar kazandın!");
        }
    }

    public boolean isWaveCleared() {
        return gp.zombieList.isEmpty();
    }
}

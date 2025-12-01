package main;

import java.awt.Rectangle;

import entity.Bullet;
import entity.Entity;
import entity.Entity.DropType;
import zombies.SpitZombie;
import zombies.TankZombie;

public class CollisionChecker {

    GamePanel gp;

    public CollisionChecker(GamePanel gp) {

        this.gp = gp;
    }

    public void checkTileHorizontal(Entity entity) {
        int entityLeftWorldX = entity.worldX + entity.solidArea.x;
        int entityRightWorldX = entity.worldX + entity.solidArea.x + entity.solidArea.width;
        int entityTopWorldY = entity.worldY + entity.solidArea.y;
        int entityBottomWorldY = entity.worldY + entity.solidArea.y + entity.solidArea.height;

        int tileNum1, tileNum2;

        if (entity.playerSpeedX > 0) { // Sağ hareket
            int futureRightWorldX = entityRightWorldX + entity.playerSpeedX;
            int futureRightCol = futureRightWorldX / gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[futureRightCol][entityTopWorldY / gp.tileSize];
            tileNum2 = gp.tileM.mapTileNum[futureRightCol][entityBottomWorldY / gp.tileSize];
            if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision)
                entity.collisionOnX = true;
        } else if (entity.playerSpeedX < 0) { // Sol hareket
            int futureLeftWorldX = entityLeftWorldX + entity.playerSpeedX;
            int futureLeftCol = futureLeftWorldX / gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[futureLeftCol][entityTopWorldY / gp.tileSize];
            tileNum2 = gp.tileM.mapTileNum[futureLeftCol][entityBottomWorldY / gp.tileSize];
            if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision)
                entity.collisionOnX = true;
        }
    }

    public void checkTileVertical(Entity entity) {
        int entityLeftWorldX = entity.worldX + entity.solidArea.x;
        int entityRightWorldX = entity.worldX + entity.solidArea.x + entity.solidArea.width;
        int entityTopWorldY = entity.worldY + entity.solidArea.y;
        int entityBottomWorldY = entity.worldY + entity.solidArea.y + entity.solidArea.height;

        int tileNum1, tileNum2;

        if (entity.playerSpeedY > 0) { // Aşağı hareket
            int futureBottomWorldY = entityBottomWorldY + entity.playerSpeedY;
            int futureBottomRow = futureBottomWorldY / gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[entityLeftWorldX / gp.tileSize][futureBottomRow];
            tileNum2 = gp.tileM.mapTileNum[entityRightWorldX / gp.tileSize][futureBottomRow];
            if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision)
                entity.collisionOnY = true;
        } else if (entity.playerSpeedY < 0) { // Yukarı hareket
            int futureTopWorldY = entityTopWorldY + entity.playerSpeedY;
            int futureTopRow = futureTopWorldY / gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[entityLeftWorldX / gp.tileSize][futureTopRow];
            tileNum2 = gp.tileM.mapTileNum[entityRightWorldX / gp.tileSize][futureTopRow];
            if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision)
                entity.collisionOnY = true;
        }
    }

    public boolean checkBulletCollision(entity.Bullet bullet) {
        // Bullet'ın ekran koordinatlarından world koordinatlarına dönüştürme
        int bulletWorldX = bullet.mermiX + gp.player.worldX - gp.player.screenX;
        int bulletWorldY = bullet.mermiY + gp.player.worldY - gp.player.screenY;

        int bulletLeftWorldX = bulletWorldX;
        int bulletRightWorldX = bulletWorldX + bullet.bulletImage.getWidth();
        int bulletTopWorldY = bulletWorldY;
        int bulletBottomWorldY = bulletWorldY + bullet.bulletImage.getHeight();

        // Hangi tile'lara denk geldiği
        int leftCol = bulletLeftWorldX / gp.tileSize;
        int rightCol = bulletRightWorldX / gp.tileSize;
        int topRow = bulletTopWorldY / gp.tileSize;
        int bottomRow = bulletBottomWorldY / gp.tileSize;

        // World sınırlarına uygun tile'ları kontrol
        for (int col = leftCol; col <= rightCol; col++) {
            for (int row = topRow; row <= bottomRow; row++) {
                if (col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow)
                    continue;
                int tileNum = gp.tileM.mapTileNum[col][row];
                if (gp.tileM.tile[tileNum].collision)
                    if (tileNum != 2)// su üzerinden mermi geçebilir yaptık 2 yi koyarak
                        return true;
            }
        }
        return false;
    }

    public void checkEntityCollisions() {
        Rectangle playerRect = new Rectangle(
                gp.player.worldX + gp.player.solidArea.x,
                gp.player.worldY + gp.player.solidArea.y,
                gp.player.solidArea.width,
                gp.player.solidArea.height);

        for (int i = 0; i < gp.zombieList.size(); i++) {
            Rectangle zombieRect = new Rectangle(gp.zombieList.get(i).worldX + gp.zombieList.get(i).solidArea.x,
                    gp.zombieList.get(i).worldY + gp.zombieList.get(i).solidArea.y,
                    gp.zombieList.get(i).solidArea.width,
                    gp.zombieList.get(i).solidArea.height);

            if (playerRect.intersects(zombieRect)) {
                gp.player.health -= gp.zombieList.get(i).damage; // Player'ın canını azalt, miktarı ihtiyacına göre
                                                                 // değiştirebilirsin
                System.out.println("Player'a zombi çarptı, kalan can: " + gp.player.health);
            }

            // Spit'in player ile çarpışmasını kontrol edelim
            for (int j = 0; j < gp.bulletList.size(); j++) {

                // Eğer bullet zombinin tükürüğü değilse, playera zarar vermesin
                if (!gp.bulletList.get(j).spit)
                    continue;

                // Bullet'ın hitbox'ını world koordinatlarında alalım
                Rectangle bulletRect = new Rectangle(
                        gp.bulletList.get(j).mermiX + gp.player.worldX - gp.player.screenX,
                        gp.bulletList.get(j).mermiY + gp.player.worldY - gp.player.screenY,
                        gp.bulletList.get(j).bulletImage.getWidth(),
                        gp.bulletList.get(j).bulletImage.getHeight());

                // Eğer mermi oyuncuya çarparsa
                if (bulletRect.intersects(playerRect)) {
                    gp.player.health -= 25; // zombinin verdiği hasarı uygula
                    gp.bulletList.get(j).active = false;
                    gp.bulletList.remove(j);
                    j--;
                    System.out.println("Player'a tükürük çarptı, kalan can: " + gp.player.health);
                }
            }

            // Mermi ile zombie çarpışması
            for (int j = 0; j < gp.bulletList.size(); j++) {
                Bullet bullet = gp.bulletList.get(j);
                if (bullet.spit)
                    continue;

                Rectangle bulletRect = new Rectangle(
                        bullet.mermiX + gp.player.worldX - gp.player.screenX,
                        bullet.mermiY + gp.player.worldY - gp.player.screenY,
                        bullet.bulletImage.getWidth(),
                        bullet.bulletImage.getHeight());

                if (bulletRect.intersects(zombieRect)) {

                    double angle = gp.player.bulletAngle;
                    int knockbackDistance = 20;

                    if (!(gp.zombieList.get(i) instanceof TankZombie)) {
                        int newX = gp.zombieList.get(i).worldX + (int) (knockbackDistance * Math.cos(angle));
                        int newY = gp.zombieList.get(i).worldY + (int) (knockbackDistance * Math.sin(angle));

                        // Collision kontrolü ekleyelim
                        Entity tempZombie = gp.zombieList.get(i);
                        int oldX = tempZombie.worldX;
                        int oldY = tempZombie.worldY;

                        tempZombie.worldX = newX;
                        tempZombie.worldY = newY;

                        gp.cChecker.checkTileHorizontal(tempZombie);
                        gp.cChecker.checkTileVertical(tempZombie);

                        if (tempZombie.collisionOnX || tempZombie.collisionOnY) {
                            // Eğer çarpışma varsa eski pozisyona dön
                            tempZombie.worldX = oldX;
                            tempZombie.worldY = oldY;
                        } else {
                            gp.zombieList.get(i).worldX = newX;
                            gp.zombieList.get(i).worldY = newY;
                        }
                    }
                    gp.zombieList.get(i).health -= gp.player.currentGun.getDamage();
                    System.out.println("Zombiye mermi çarptı, kalan can: " + gp.zombieList.get(i).health);

                    if (!bullet.sniper) {
                        bullet.active = false;
                        gp.bulletList.remove(j);
                        j--;
                    }

                    if (gp.zombieList.get(i).health <= 0) {
                        if (gp.zombieList.get(i) instanceof SpitZombie) {
                            for (Entity z : gp.zombieList) {
                                double distance = Math.hypot(z.worldX - gp.zombieList.get(i).worldX,
                                        z.worldY - gp.zombieList.get(i).worldY);
                                if (distance < 80) { // alan hasarı
                                    z.health -= 15; // asit patlaması hasarı
                                    System.out.println("Asit zombi patladı, çevreye zarar verdi!");
                                }
                            }
                        }

                        // DROP: Şarjör veya can
                        if (gp.zombieList.get(i).dropType == DropType.AMMO) {
                            int ammoDrop = 10 + (int)(10*Math.random()); // 10-20 mermi arası
                            gp.player.currentGun.totalAmmo += ammoDrop;
                            System.out.println("Zombi şarjör düşürdü! +" + ammoDrop + " mermi");
                        } else if (gp.zombieList.get(i).dropType == DropType.HEALTH) {
                            int heal = 25 + (int)(25*Math.random()); // 25-50 can arası
                            gp.player.health = Math.min(gp.player.health + heal, gp.player.maxHealth);
                            System.out.println("Zombi can düşürdü! +" + heal + " sağlık");
                        }

                        gp.playerScore += gp.zombieList.get(i).puan; // Öldürülen zombi başına 10 puan
                        System.out.println("Zombi öldü.");
                        gp.zombieList.remove(gp.zombieList.get(i));
                        i--;
                        break;// Zombie silindikten sonra döngüden çık çünkü zombi artık yok.
                        // Zombi öldüğünde ne yapacağının kodunu buraya yazabilirsin.
                    }
                }
            }

        }
    }

    public boolean checkZombieCollision(Entity zombie) {
        Rectangle zombieRect = new Rectangle(
                zombie.worldX + zombie.solidArea.x,
                zombie.worldY + zombie.solidArea.y,
                zombie.solidArea.width,
                zombie.solidArea.height);

        for (Entity otherZombie : gp.zombieList) {
            if (otherZombie != zombie) {
                Rectangle otherRect = new Rectangle(
                        otherZombie.worldX + otherZombie.solidArea.x,
                        otherZombie.worldY + otherZombie.solidArea.y,
                        otherZombie.solidArea.width,
                        otherZombie.solidArea.height);

                if (zombieRect.intersects(otherRect)) {
                    separateZombies(zombie, otherZombie);
                    return true;
                }
            }
        }
        return false;
    }

    private void separateZombies(Entity zombie1, Entity zombie2) {
        int dx = zombie1.worldX - zombie2.worldX;
        int dy = zombie1.worldY - zombie2.worldY;

        double distance = Math.sqrt(dx * dx + dy * dy);
        if (distance == 0) {
            dx = 1;
            dy = 1;
            distance = Math.sqrt(2);
        }

        int overlap = (zombie1.solidArea.width + zombie2.solidArea.width) / 2 - (int) distance;
        if (overlap > 0) {
            zombie1.worldX += (dx / distance) * overlap / 2;
            zombie1.worldY += (dy / distance) * overlap / 2;

            zombie2.worldX -= (dx / distance) * overlap / 2;
            zombie2.worldY -= (dy / distance) * overlap / 2;
        }
    }

}
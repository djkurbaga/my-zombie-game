package main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {

    GamePanel gp;
    public boolean upPressed, downPressed, leftPressed, rightPressed;

    public boolean reloadPressed;

    public KeyHandler(GamePanel gp) {

        this.gp = gp;
    }

    public void keyTyped(KeyEvent e) {

    }

    public void keyPressed(KeyEvent e) {

        int code = e.getKeyCode();

        if (gp.gameWon && code == KeyEvent.VK_ENTER) {
            gp.gameState = gp.menuState;
            gp.gameWon = false;
        }

        if (gp.gameState == gp.menuState) {
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.uı.commandNum--;
                if (gp.uı.commandNum < 0) {
                    gp.uı.commandNum = 2;
                }
            }

            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.uı.commandNum++;
                if (gp.uı.commandNum > 2) {
                    gp.uı.commandNum = 0;
                }
            }

            if (code == KeyEvent.VK_ENTER) {
                switch (gp.uı.commandNum) {
                    case 0: // OYNA
                        gp.setupGame(); // <-- oyun verilerini yükle
                        gp.gameState = gp.playState;
                        break;
                    case 1: // YÜKLE
                        gp.loadGame(); // <-- yükleme varsa çağır
                        break;
                    case 2: // ÇIKIŞ
                        System.exit(0);
                        break;
                }
            }
        } else if (gp.gameState == gp.playState) {
            if (code == KeyEvent.VK_ESCAPE) {
                gp.gameState = gp.pauseState;
            }
            // mevcut hareket kontrolleri

            if (code == KeyEvent.VK_W) {
                upPressed = true;
            }
            if (code == KeyEvent.VK_S) {
                downPressed = true;
            }
            if (code == KeyEvent.VK_A) {
                leftPressed = true;
            }
            if (code == KeyEvent.VK_D) {
                rightPressed = true;
            }
            if (code == KeyEvent.VK_R) {
                reloadPressed = true;
            }
        } else if (gp.gameState == gp.pauseState) {
            if (code == KeyEvent.VK_ESCAPE) {
                gp.gameState = gp.playState;
            }
        }

    }

    public void keyReleased(KeyEvent e) {

        int code = e.getKeyCode();

        if (code == KeyEvent.VK_W) {
            upPressed = false;
        }
        if (code == KeyEvent.VK_S) {
            downPressed = false;
        }
        if (code == KeyEvent.VK_A) {
            leftPressed = false;
        }
        if (code == KeyEvent.VK_D) {
            rightPressed = false;
        }
        if (code == KeyEvent.VK_R) {
            reloadPressed = false;
        }
    }

}

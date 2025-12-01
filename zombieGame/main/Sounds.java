package main;

import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class Sounds {

    Clip[] sesler = new Clip[10];
    URL[] sesURL = new URL[10];

    public Sounds() {
        sesURL[0] = getClass().getResource("/sounds/tabanca.wav");   // tabanca
        sesURL[1] = getClass().getResource("/sounds/pompalı.wav");   // pompali
        sesURL[2] = getClass().getResource("/sounds/makineli.wav");  // piyade tüfeği
        sesURL[3] = getClass().getResource("/sounds/nişancı.wav");   // sniper
        sesURL[4] = getClass().getResource("/sounds/roketatar.wav"); // roketatar
        sesURL[5] = getClass().getResource("/sounds/menu.wav");      // menu muzigi
        sesURL[6] = getClass().getResource("/sounds/savas.wav");     // savas muzigi

        for(int i = 0; i < sesURL.length; i++){
            if(sesURL[i] != null){
                sesler[i] = loadSound(sesURL[i]);
            }
        }
    }

    private Clip loadSound(URL url){
        Clip clip = null;
        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(url);
            clip = AudioSystem.getClip();
            clip.open(ais);
        } catch(Exception e){
            e.printStackTrace();
        }
        return clip;
    }

    public void play(int i) {
        if(sesler[i] != null){
            if(sesler[i].isRunning()){
                sesler[i].stop();          // Zaten oynuyorsa durdur.
            }
            sesler[i].setFramePosition(0); // Baştan başlat.
            sesler[i].start();             // Oynat.
        }
    }

    public void loop(int i) {
        if(sesler[i] != null){
            sesler[i].loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void stop(int i) {
        if(sesler[i] != null){
            sesler[i].stop();
        }
    }
}

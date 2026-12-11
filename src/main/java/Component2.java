import processing.core.PApplet;
import processing.sound.Sound;
import processing.sound.SoundFile;

import java.util.ArrayList;

public class Component2 {

    private PApplet p;
    private ArrayList<SoundObject> soundObjects;
    private int gridNumRows = 6;
    private int gridNumCols = 8;
    private int cellHeight = 120;
    private int cellWidth = 140;

    private SoundFile kick;
    private SoundFile hihat;


    public Component2(PApplet p) {
        this.p = p;
        p.background(0);
        p.stroke(255,255,255);
        soundObjects = new ArrayList<SoundObject>();
        kick = new SoundFile(p, "kickdrumv1.wav");
    }


    public void handleKeyPressed(char key) {

    }

    public void mousePressed(int xPos, int yPos) {
        for(int i = 0; i < soundObjects.size(); i++) {
            SoundObject cur = soundObjects.get(i);
            if(xPos > (cur.getxPos() - cur.getSize()) && xPos < (cur.getxPos() + cur.getSize())) {
                if(yPos > (cur.getyPos() - cur.getSize()) && yPos < (cur.getyPos() + cur.getSize())) {
                    cur.setDragging(true);
                    return;
                }
            }
        }
        SoundObject temp = new SoundObject(xPos, yPos, p);
        soundObjects.add(temp);

        kick.play();

    }

    public void mouseReleased() {
        for(int i = 0; i < soundObjects.size(); i++) {
            SoundObject cur = soundObjects.get(i);

            if(cur.getDragging()) {
                cur.setDragging(false);
            }
        }
    }


    public void draw() {
        p.background(0);
        drawSoundObjects();
    }

    public void drawSoundObjects() {
        for(int i = 0; i < soundObjects.size(); i++) {
            SoundObject cur = soundObjects.get(i);
            cur.draw();
        }
    }
}

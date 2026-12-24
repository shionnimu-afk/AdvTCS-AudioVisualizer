import processing.core.PApplet;
import processing.sound.Sound;
import processing.sound.SoundFile;

import java.util.ArrayList;

public class Component2 {

    private PApplet p;
    private ArrayList<SoundObject> soundObjects;

    private int numColumns = 16;

    private SoundFile kick;
    private SoundFile hihat;
    private SoundFile snare;
    private SoundFile clap;
    private SoundFile bass;
    private SoundFile synth;
    private SoundFile pad;
    private SoundFile whoosh;

    private CreationHub hub;

    private Instrument[] instruments;

    private ArrayList<ArrayList<SoundObject>> columns;

    private int bpm = 200;
    private int currentColumn = 0;
    private float columnStepDuration;
    private float nextStep;

    private boolean isPlaying;




    public Component2(PApplet p) {
        this.p = p;
        p.background(0);
        p.stroke(255,255,255);
        soundObjects = new ArrayList<SoundObject>();
        columns = new ArrayList<ArrayList<SoundObject>>();
        isPlaying = false;

        for(int i = 0; i < numColumns; i++) {
            ArrayList<SoundObject> column = new ArrayList<SoundObject>();
            columns.add(column);
        }

        columnStepDuration = 60000f/bpm;
        nextStep = p.millis();


        kick = new SoundFile(p, "kickdrumv1.wav");
        hihat = new SoundFile(p, "hihatclosedv1.wav");
        snare = new SoundFile(p, "snarev1.wav");
        clap = new SoundFile(p, "clapv1.wav");
        bass = new SoundFile(p, "bassv1.wav");
        synth = new SoundFile(p, "synthC4v1.wav");
        pad = new SoundFile(p, "padchordv1.wav");
        whoosh = new SoundFile(p, "techwhooshv1.wav");

        InstrumentSelector selector = new InstrumentSelector(p);

        hub = new CreationHub(p);

    }


    public void handleKeyPressed(char key) {
        if(key == PApplet.ENTER) {
            isPlaying = !isPlaying;

            if(isPlaying) {
                nextStep = p.millis();
            }
        }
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
        columns.get(temp.getColumn()).add(temp);

       // kick.play();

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
        updateColumns();
        drawHub();
        updateSequencer();
    }

    public void drawSoundObjects() {
        for(int i = 0; i < soundObjects.size(); i++) {
            SoundObject cur = soundObjects.get(i);
            cur.draw();
        }
    }

    public void updateColumns() {
        for(int i = 0; i < numColumns; i++) {
            ArrayList<SoundObject> column = columns.get(i);
            for(int j = 0; j < column.size(); j++) {
                SoundObject cur = column.get(j);
                if(cur.getColumn() != i) {
                    SoundObject moving = column.remove(j);
                    columns.get(moving.getColumn()).add(moving);
                    j--;
                }
            }
        }
    }

    public void drawHub() {
        if(hub.isOpen()) {
            hub.draw();
        }
    }

    public void updateSequencer() {
        if(!isPlaying) {
            return;
        }
        if(p.millis() > nextStep) {
            playColumn(currentColumn);
            currentColumn++;
            if(currentColumn >= numColumns) {
                currentColumn = 0;
            }
            nextStep += columnStepDuration;
        }

    }

    public void playColumn(int colNum) {
        ArrayList<SoundObject> column = columns.get(colNum);
        for(SoundObject obj : column) {
            whoosh.play(); // change later once each object has an instrument
        }
    }
}

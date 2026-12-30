import processing.core.PApplet;
import processing.core.PShape;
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
    private InstrumentSelector selector;

    private ArrayList<ArrayList<SoundObject>> columns;

    private int bpm = 200;
    private int currentColumn = 0;
    private float columnStepDuration;
    private float nextStep;

    private int initialTime;

    private boolean isPlaying;
    private boolean currentlyDragging;
    private boolean currentlyCreatingSelector;

    private float selectorHoldX;
    private float selectorHoldY;

    private ArrayList<SoundObject> savedObjects;

    private PShape trashIcon;




    public Component2(PApplet p) {
        this.p = p;
        p.background(0);
        p.stroke(255,255,255);
        soundObjects = new ArrayList<SoundObject>();
        columns = new ArrayList<ArrayList<SoundObject>>();
        isPlaying = false;
        currentlyDragging = false;
        currentlyCreatingSelector = false;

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

        selector = new InstrumentSelector(p);

        hub = new CreationHub(p);

        savedObjects = new ArrayList<SoundObject>();

        trashIcon = p.loadShape("deleteicon.svg");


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

        if(selector.isOpen()) {
            return;
        }

        for(int i = 0; i < soundObjects.size(); i++) {
            SoundObject cur = soundObjects.get(i);
            if(xPos > (cur.getxPos() - cur.getSize()) && xPos < (cur.getxPos() + cur.getSize())) {
                if(yPos > (cur.getyPos() - cur.getSize()) && yPos < (cur.getyPos() + cur.getSize())) {
                    cur.setDragging(true);
                    currentlyDragging = true;
                    return;
                }
            }
        }

        if(!selector.isOpen() && !currentlyDragging && !currentlyCreatingSelector) {
            initialTime = p.millis();
            currentlyCreatingSelector = true;
            selectorHoldX = xPos;
            selectorHoldY = yPos;
        }

    }

    public void mouseReleased() {

        if(selector.isOpen()) {
            selector.select();
            if(selector.getSelectedInstrument() != null) {
                SoundObject obj = new SoundObject(selector.getXPos(), selector.getYPos(), p, selector.getSelectedInstrument(), selector.getColor());
                soundObjects.add(obj);
                columns.get(obj.getColumn()).add(obj);
                savedObjects.add(obj.copy(0,0));
            }
            return;
        }

        if(p.mouseX >= 0 && p.mouseX <= 80) {
            if(p.mouseY >= 820 && p.mouseY <= 900) {
                if(currentlyDragging) {
                    for(SoundObject obj : soundObjects) {
                        if(obj.getDragging()) {
                            soundObjects.remove(obj);
                            columns.get(obj.getColumn()).remove(obj);
                            currentlyDragging = false;
                            break;
                        }
                    }
                }
            }
        }

        for(int i = 0; i < soundObjects.size(); i++) {
            SoundObject cur = soundObjects.get(i);

            if(cur.getDragging()) {
                cur.setDragging(false);
                currentlyDragging = false;
            }
        }
        currentlyCreatingSelector = false;


    }


    public void draw() {
        p.background(0);
        drawSoundObjects();
        drawHub();
        if(selector.isOpen()) {
            selector.draw();
        }
        updateColumns();
        updateSequencer();
        updateSelectorCreation();
        drawTrashcan();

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
            if(p.millis() >= nextStep) {
                nextStep = p.millis() + columnStepDuration; // write on notebook as bug fix
            }
        }

    }

    public void playColumn(int colNum) {
        ArrayList<SoundObject> column = columns.get(colNum);
        for(SoundObject obj : column) {
            switch(obj.getInstrument()) {
                case KICK:
                    kick.play();
                    break;
                case HIHAT:
                    hihat.play();
                    break;
                case SNARE:
                    snare.play();
                    break;
                case CLAP:
                    clap.play();
                    break;
                case BASS:
                    bass.play();
                    break;
                case SYNTH:
                    synth.play();
                    break;
                case PAD:
                    pad.play();
                    break;
                case WHOOSH:
                    whoosh.play();
                    break;
            }
            obj.playback();
        }
    }

    public void updateSelectorCreation() {
        if(!currentlyCreatingSelector) {
            return;
        }
        if(p.millis() > initialTime + 1000) {
            selector.open(selectorHoldX, selectorHoldY);
            currentlyCreatingSelector = false;
        }
    }

    public void drawTrashcan() {
        p.shapeMode(PApplet.CENTER);
        p.shape(trashIcon, 40, 860, 50, 50);
    }
}

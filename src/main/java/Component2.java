import processing.core.PApplet;
import processing.core.PShape;
import processing.sound.Sound;
import processing.sound.SoundFile;
import processing.core.PFont;

import java.util.ArrayList;

public class Component2 {

    private PApplet p;
    private ArrayList<SoundObject> soundObjects;

    private float middleX;
    private float middleY;

    private int numColumns = 16;

    private SoundFile[] kicks = new SoundFile[8];
    private SoundFile[] hihats = new SoundFile[8];
    private SoundFile[] snares = new SoundFile[8];
    private SoundFile[] claps = new SoundFile[16];
    private SoundFile[] basses = new SoundFile[8];
    private SoundFile[] synths = new SoundFile[16];
    private SoundFile[] pads = new SoundFile[16];
    private SoundFile[] whooshes = new SoundFile[16];
    private SoundFile clap2;

   // private SoundFile

    private CreationHub hub;

    private Instrument[] instruments;
    private InstrumentSelector selector;

    private ArrayList<ArrayList<SoundObject>> columns;

    private int bpm = 80;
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

    private Instrument previousHoveredInstrument;

    private PShape trashIcon;

    // dock instance variables

    private float tileSize = 50;
    private float gap = 10;
    private float startX = 1360;
    private float tileY = 835;
    private int dockNum = 0;

    private SoundObject selectedObject;
    private float pressX;
    private float pressY;
    ObjectSettings objectSettings;
    private boolean settingsOpen;
    private boolean draggingVolume = false;

    private int counter;

    private int curSubdivision = 0;

    private PFont font;




    public Component2(PApplet p) {
        this.p = p;
        font = p.createFont("Avenir Next", 24);
        middleX = p.width / 2f;
        middleY = p.height / 2f;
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

        counter = 0;

        columnStepDuration = 60000f / bpm / 4;
        nextStep = p.millis();


        for(int i = 0; i < kicks.length; i++) {
            kicks[i] = new SoundFile(p, "kickdrumv1.wav");
        }

        for(int i = 0; i < hihats.length; i++) {
            hihats[i] = new SoundFile(p, "hihatclosedv1.wav");
        }

        for(int i = 0; i < snares.length; i++) {
            snares[i] = new SoundFile(p, "snarev1.wav");
        }

        for(int i = 0; i < claps.length; i++) {
            claps[i] = new SoundFile(p, "clapv1.wav");
        }

        for(int i = 0; i < basses.length; i++) {
            basses[i] = new SoundFile(p, "bassv1.wav");
        }

        for(int i = 0; i < synths.length; i++) {
            synths[i] = new SoundFile(p, "synthC4v1.wav");
        }

        for(int i = 0; i < pads.length; i++) {
            pads[i] = new SoundFile(p, "padchordv1.wav");
        }

        for(int i = 0; i < whooshes.length; i++) {
            whooshes[i] = new SoundFile(p, "techwhooshv1.wav");
        }

        clap2 = new SoundFile(p, "clapv1.wav");

        selector = new InstrumentSelector(p);

        hub = new CreationHub(p);

        savedObjects = new ArrayList<SoundObject>();

        objectSettings = new ObjectSettings(p);
        settingsOpen = false;

        trashIcon = p.loadShape("deleteicon.svg");


    }


    public void handleKeyPressed(char key) {
        if(key == PApplet.ENTER) {
            isPlaying = !isPlaying;

            if(isPlaying) {
                currentColumn = 0;
                curSubdivision = 0;
                nextStep = p.millis();
            }
        }
    }

    public void mousePressed(int xPos, int yPos) {

        if(selector.isOpen()) {
            return;
        }

        if(objectSettings.isOpen()) {
            if(objectSettings.mouseOnSettings()) {
                if(objectSettings.mouseOnVolume()) {
                    draggingVolume = true;
                }
                else if(objectSettings.mouseOnSubs()) {
                    objectSettings.updateSubdivisions();
                }
                else if(objectSettings.mouseOnPitch()) {
                    objectSettings.updatePitch();
                }
                return;
            }
            objectSettings.close();
            draggingVolume = false;
        }

        for(int i = 0; i < savedObjects.size(); i++) {
            float x = startX - i * (tileSize + gap);
            if(xPos >= x && xPos <= x + tileSize) {
                if(yPos >= tileY && yPos <= tileY + tileSize) {
                    SoundObject obj = savedObjects.get(i);
                    SoundObject copy = obj.copy(xPos, yPos);
                    soundObjects.add(copy);
                    columns.get(copy.getColumn()).add(copy);
                    copy.setDragging(true);
                    currentlyDragging = true;
                    return;
                }
            }
        }

        if(changeInTempo() != 0) {
            addTempo(changeInTempo());
        }

        for(int i = 0; i < soundObjects.size(); i++) {
            SoundObject cur = soundObjects.get(i);
            if(xPos > (cur.getxPos() - cur.getSize()) && xPos < (cur.getxPos() + cur.getSize())) {
                if(yPos > (cur.getDisplayY() - cur.getSize()) && yPos < (cur.getDisplayY() + cur.getSize())) {
                    selectedObject = cur;
                    pressX = xPos;
                    pressY = yPos;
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
                if(dockNum < 8) {
                    savedObjects.add(obj.copy(0, 0));
                }
                dockNum++;
            }
            return;
        }

        if(objectSettings.isOpen() && draggingVolume) {
            draggingVolume = false;
            return;
        }

        if(selectedObject != null && !currentlyDragging) {
            objectSettings.open(selectedObject);
            settingsOpen = true;
        }
        selectedObject = null;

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
            playInstrument();
        }
        else {
            previousHoveredInstrument = null;
        }
        updateColumns();
        updateSequencer();
        updateSelectorCreation();
        drawTrashcan();
        drawDock();
        checkDragging();
        if(objectSettings.isOpen() && draggingVolume) {
            objectSettings.updateVolume();
        }
        objectSettings.draw();
        drawTempo();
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
            curSubdivision++;
            if(curSubdivision >= 4) {
                curSubdivision = 0;
                currentColumn++;
            }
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
            if(obj.getSubdivisions()[curSubdivision]) {
                playSound(obj);
                obj.playback();
            }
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

    public void drawDock() {
            p.pushStyle();
            for (int i = 0; i < savedObjects.size(); i++) {
                SoundObject obj = savedObjects.get(i);
                float x = startX - i * (gap + tileSize);
                p.colorMode(PApplet.HSB, 360, 100, 100, 255);
                p.fill(obj.getColor(), 80, 100);
                p.rect(x, tileY, tileSize, tileSize, 5);
            }
            p.popStyle();
    }

    public void playInstrument() {
        Instrument hovered = selector.getHoveredInstrument();
        if(hovered != null && hovered != previousHoveredInstrument) {
            playSound(hovered);
        }
        previousHoveredInstrument = hovered;
    }

    public void playSound(Instrument instrument) {
        playSound(instrument, 1.0f, 0.5f);
    }

    public void playSound(SoundObject obj) {
        float rate = PApplet.pow(2, obj.getPitch() / 12f);
        playSound(obj.getInstrument(), rate, (obj.getVolume() * obj.getVolume()));
    }

    public void playSound(Instrument instrument, float rate, float volume) {
        switch(instrument) {
            case KICK:
                for(SoundFile kick : kicks) {
                    if(!kick.isPlaying()) {
                        kick.play(rate, volume);
                        kick.amp(volume);
                        break;
                    }
                }
                break;
            case HIHAT:
                for(SoundFile hihat : hihats) {
                    if(!hihat.isPlaying()) {
                        hihat.play(rate, volume);
                        hihat.amp(volume);
                        break;
                    }
                }
                break;
            case SNARE:
                for(SoundFile snare : snares) {
                    if(!snare.isPlaying()) {
                        snare.play(rate, volume);
                        snare.amp(volume);
                        break;
                    }
                }
                break;
            case CLAP:
                for(SoundFile clap : claps) {
                    if(!clap.isPlaying()) {
                        clap.play(rate, volume);
                        clap.amp(volume);
                        break;
                    }
                }
                break;
            case BASS:
                for(SoundFile bass : basses) {
                    if(!bass.isPlaying()) {
                        bass.play(rate, volume);
                        bass.amp(volume);
                        break;
                    }
                }
                break;
            case SYNTH:
                for(SoundFile synth : synths) {
                    if(!synth.isPlaying()) {
                        synth.play(rate, volume);
                        synth.amp(volume);
                        break;
                    }
                }
                break;
            case PAD:
                for(SoundFile pad : pads) {
                    if(!pad.isPlaying()) {
                        pad.play(rate, volume);
                        pad.amp(volume);
                        break;
                    }
                }
                break;
            case WHOOSH:
                for(SoundFile whoosh : whooshes) {
                    if(!whoosh.isPlaying()) {
                        whoosh.play(rate, volume);
                        whoosh.amp(volume);
                        break;
                    }
                }
                break;
        }
    }

    public void drawTrashcan() {
        p.shapeMode(PApplet.CENTER);
        p.shape(trashIcon, 110, 850, 50, 50);
    }

    public void checkDragging() {
        if(selectedObject != null && p.mousePressed && !currentlyDragging) {
            float distance = PApplet.dist(pressX, pressY, p.mouseX, p.mouseY);
            if(distance > 10) {
                selectedObject.setDragging(true);
                currentlyDragging = true;
            }
        }
    }

    public void drawTempo() {
        p.textFont(font);
        p.textSize(40);
        p.textAlign(PApplet.CENTER, PApplet.CENTER);
        p.text(bpm, middleX, 850);
        p.textSize(15);
        p.text("BPM", middleX, 880);
        p.textSize(30);
        p.text("-", middleX-60, 850);
        p.text("+", middleX+60, 850);
    }

    public int changeInTempo() {
        if(p.mouseY >= 825 && p.mouseY <= 875) {
            if(p.mouseX >= middleX + 35 && p.mouseX <= middleX + 85) {
                return 5;
            }
            if(p.mouseX >= middleX - 85 && p.mouseX <= middleX - 35) {
                return -5;
            }
        }
        return 0;
    }

    public void addTempo(int tempo) {
        bpm += tempo;
        bpm = PApplet.constrain(bpm, 40, 280);
        columnStepDuration = 60000f / bpm / 4;
    }
}

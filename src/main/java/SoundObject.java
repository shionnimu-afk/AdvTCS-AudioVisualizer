import processing.core.PApplet;

public class SoundObject {

    private PApplet p;
    private Instrument instrument;

    private String shape;
    private float size = 30;

    private float xPos;
    private float yPos;

    private float targetX;
    private float targetY;

    private boolean dragging;
    private float objectOpacity;
    private float firstGlow;
    private float secondGlow;

    private int columnWidth = 90;
    private int column;

    private float color;

    private float pulse;

    private float playedTime;

    private float saturation;
    private float brightness;
    private float displaySize;

    private float pitch;
    private float volume;

    private boolean[] subdivisions = {true, false, false, false};

    private float floatPhase;
    private float floatOffset;

    private float displayY;


    public SoundObject(float xPos, float yPos, PApplet p, Instrument instrument, float color) {
        shape = "circle";
        this.xPos = xPos;
        this.yPos = yPos;
        this.p = p;
        dragging = false;
        objectOpacity = 255;
        firstGlow = 30;
        secondGlow = 20;
        column = (int) (p.mouseX / columnWidth);
        this.instrument = instrument;
        this.color = color;

        targetX = xPos;
        targetY = yPos;

        snapToColumn();

        pitch = 0.0f;
        volume = 0.5f;

        floatPhase = p.random(PApplet.TWO_PI);

    }

    public void draw() {
        size = 25 + 35 * volume;
        updatePosition();
        floatOffset = PApplet.sin(p.millis() * 0.002f + floatPhase) * 6;
        displayY = yPos + floatOffset;
        if(dragging) {
            updateSelectingGlow();
        }

        if(!dragging) {
            resetGlow();
        }

        drawObject();
    }

    public void addGlowEffect() {
        p.noStroke();
        int numRings = 6;

        for(int i = numRings; i > 0; i--) {
            float glowRingSize = displaySize + (i * 8);
            float glowAmount = ((numRings - i) * 5) + 8;
            if(dragging) {
                glowAmount *= pulse + 1;
            }
            p.fill(color, saturation, brightness, glowAmount);
            p.circle(xPos, displayY, glowRingSize);
        }
        
    }

    public float getSize() {
        return size;
    }

    public float getxPos() {
        return xPos;
    }

    public float getyPos() {
        return yPos;
    }

    public float getDisplayY() {
        return displayY;
    }

    public void setDragging(boolean dragging) {
        this.dragging = dragging;
        if(!dragging) {
            snapToColumn();
        }
    }

    public boolean getDragging() {
        return dragging;
    }

    public void updatePosition() {
        if(dragging) {
            targetX = p.mouseX;
            targetY = p.mouseY;

        }
        xPos += 0.1f * (targetX - xPos);
        yPos += 0.1f * (targetY - yPos);
    }

    public void drawObject() {
        p.pushStyle();
        p.colorMode(PApplet.HSB, 360, 100, 100, 255);


        displaySize = size;
        saturation = 80;
        brightness = 80;

        if(p.millis() - playedTime < 200) {
            saturation = 40;
            brightness = 100;
            displaySize = size + 10;
        }

        addGlowEffect();

        p.fill(color, saturation, brightness, objectOpacity);
            p.circle(xPos, displayY, displaySize);

            p.popStyle();
    }

    public void updateSelectingGlow() {
        if(dragging) {
            pulse = (PApplet.sin(p.frameCount * 0.1f) + 1) / 2;
            firstGlow = 30 + (pulse * 80);
            secondGlow = 20 + (pulse * 80);
            objectOpacity = 255;
        }
    }

    public void resetGlow() {
        firstGlow = 30;
        secondGlow = 20;
        objectOpacity = 200;
    }

    public void snapToColumn() {
        column = (int)(targetX/columnWidth);
        targetX = columnWidth*column + columnWidth/2;
    }

    public int getColumn() {
        return column;
    }

    public Instrument getInstrument() {
        return instrument;
    }

    public SoundObject copy(float x, float y) {
        SoundObject copy = new SoundObject(x, y, p, getInstrument(), color);
        copy.pitch = this.pitch;
        copy.volume = this.volume;
        copy.subdivisions = this.subdivisions;
        return copy;
    }

    public void playback() {
        playedTime = p.millis();
    }

    public float getColor() {
        return color;
    }

    public float getPitch() {
        return pitch;
    }

    public float getVolume() {
        return volume;
    }

    public void setVolume(float volume) {
        this.volume = volume;
    }

    public boolean[] getSubdivisions() {
        return subdivisions;
    }

    public void setSubdivisions(int i) {
        subdivisions[i] = !subdivisions[i];
    }

    public float getSaturation() {
        return saturation;
    }

    public float getBrightness() {
        return brightness;
    }

    public float getObjectOpacity() {
        return objectOpacity;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }
}

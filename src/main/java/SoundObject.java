import processing.core.PApplet;

public class SoundObject {

    private PApplet p;
    private Instrument instrument;

    private String shape;
    private int size = 30;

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


    public SoundObject(int xPos, int yPos, PApplet p) {
        shape = "circle";
        this.xPos = xPos;
        this.yPos = yPos;
        this.p = p;
        dragging = true;
        objectOpacity = 255;
        firstGlow = 30;
        secondGlow = 20;
        column = (int)(p.mouseX/columnWidth);

    }

    public void draw() {
        updatePosition();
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
            float glowRingSize = size + (i * 8);
            float glowAmount = ((numRings - i) * 5) + 8;
            p.fill(255, glowAmount);
            p.circle(xPos, yPos, glowRingSize);
        }
        
    }

    public int getSize() {
        return size;
    }

    public float getxPos() {
        return xPos;
    }

    public float getyPos() {
        return yPos;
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
        if(shape.equals("circle")) {
            addGlowEffect();
            p.fill(255, objectOpacity);
            p.circle(xPos, yPos, size);
        }
    }

    public void updateSelectingGlow() {
        if(dragging) {
            float pulse = (PApplet.sin(p.frameCount * 0.1f) + 1) / 2;
            firstGlow = 30 + (pulse * 80);
            secondGlow = 20 + (pulse * 80);
            objectOpacity = 255;
            System.out.println(column);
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

}

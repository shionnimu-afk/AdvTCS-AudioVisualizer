import processing.core.PApplet;

public class SoundObject {

    private PApplet p;

    private String shape;
    private int size = 35;

    private float xPos;
    private float yPos;

    private float targetX;
    private float targetY;

    private boolean dragging;
    private float objectOpacity;
    private float firstGlow;
    private float secondGlow;

    public SoundObject(int xPos, int yPos, PApplet p) {
        shape = "circle";
        this.xPos = xPos;
        this.yPos = yPos;
        this.p = p;
        dragging = true;
        objectOpacity = 255;
        firstGlow = 30;
        secondGlow = 20;
    }

    public void draw() {
        if(dragging) {
            targetX = p.mouseX;
            targetY = p.mouseY;
            firstGlow = 50;
            secondGlow = 30;
            objectOpacity = 255;
        }

        xPos += 0.1f * (targetX - xPos);
        yPos += 0.1f * (targetY - yPos);

        if(!dragging) {
            firstGlow = 30;
            secondGlow = 20;
            objectOpacity = 200;
        }


        if(shape.equals("circle")) {
            addGlowEffect();
            p.fill(255, objectOpacity);
            p.circle(xPos, yPos, size);
        }
    }

    public void addGlowEffect() {
        p.noStroke();
        p.fill(255, secondGlow);
        p.circle(xPos, yPos, size*2);
        p.fill(255, firstGlow);
        p.circle(xPos, yPos, (float) (size*1.5));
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
    }

    public boolean getDragging() {
        return dragging;
    }

}

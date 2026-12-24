import processing.core.PApplet;

public class CreationHub {

    PApplet p;
    boolean open;

    public CreationHub(PApplet p) {
        this.p = p;
        open = false;
    }

    public void draw() {
        p.noFill();
        p.circle(p.width/2, p.height/2, 400);
    }

    public boolean isOpen() {
        return open;
    }
}

import processing.core.PApplet;

public class ObjectSettings {
    private PApplet p;
    private boolean isOpen;
    private SoundObject selectedObject;
    private float width = 300;
    private float height = 200;
    private float settingsX;
    private float settingsY;
    private boolean draggingSlider;
    private float sliderX;
    private float sliderY;
    private float lineLength;
    private float draggerSize = 30;
    private float draggerX;
    private float draggerY;

    public ObjectSettings(PApplet p) {
        this.p = p;
        isOpen = false;
        draggingSlider = false;
        lineLength = width - 30;
    }

    public void draw() {
        if(isOpen()) {
            if(selectedObject.getxPos() < (p.width / 2)) {
                settingsX = selectedObject.getxPos() + 35;
            }
            else {
                settingsX = selectedObject.getxPos() - width - 35;
            }
            // p.noFill();
            p.pushStyle();
            p.noStroke();
            p.fill(255);
            p.rect(settingsX, settingsY, width, height, 10);

            sliderX = settingsX + 15;
            sliderY = settingsY + height - 170;
            p.stroke(0);
            p.strokeWeight(6);
            p.line(sliderX, sliderY, sliderX + lineLength, sliderY);

            draggerX = sliderX + (selectedObject.getVolume() * lineLength);
            draggerY = sliderY;
            p.noStroke();
            p.fill(100);
            p.circle(draggerX, draggerY, draggerSize);

            p.popStyle();
        }
    }

    public void open(SoundObject obj) {
        selectedObject = obj;
        isOpen = true;
        settingsY = selectedObject.getyPos() - height / 2;
    }

    public void close() {
        selectedObject = null;
        isOpen = false;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public boolean mouseOnSettings() {
        if(p.mouseX < settingsX || p.mouseX > (settingsX + width) || p.mouseY < settingsY || p.mouseY > (settingsY + height)) {
            return false;
        }
        else {
            return true;
        }
    }

    public boolean mouseOnVolume() {
        if(p.mouseX >= draggerX - (draggerSize/2) && p.mouseX <= draggerX + (draggerSize/2)) {
            if(p.mouseY >= draggerY - (draggerSize/2) && p.mouseY <= draggerY + (draggerSize/2)) {
                return true;
            }
        }
        return false;
    }

    public void updateVolume() {
        float volume = (p.mouseX - sliderX) / lineLength;
        volume = PApplet.constrain(volume, 0, 1);
        volume = (float) PApplet.round(20 * volume) / 20;
        selectedObject.setVolume(volume);
    }

}

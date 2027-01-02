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
    private float draggerSize = 20;
    private float draggerX;
    private float draggerY;
    private float subBoxX;
    private float subBoxY;
    private float subBoxSize = 55;
    private float spaceBetweenBoxes = 71.5f;
    private float pitchBoxX;
    private float pitchBoxY;
    private float pitchBoxSize;
    private float spaceBetweenPitchBoxes;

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
            p.colorMode(PApplet.HSB, 360, 100, 100, 255);
            p.stroke(0, 0, 100, 50);
            p.strokeWeight(1);
            p.fill(0, 0, 20, 200);
            p.rect(settingsX, settingsY, width, height, 20);

            sliderX = settingsX + 15;
            sliderY = settingsY + height - 170;
            p.stroke(0, 0, 100, 45);
            p.strokeWeight(4);
            p.line(sliderX, sliderY, sliderX + lineLength, sliderY);

            draggerX = sliderX + (selectedObject.getVolume() * lineLength);
            draggerY = sliderY;
            p.noStroke();
            p.fill(selectedObject.getColor(), selectedObject.getSaturation(), selectedObject.getBrightness(), selectedObject.getObjectOpacity());
            p.circle(draggerX, draggerY, draggerSize);

            subBoxX = settingsX + 15;
            subBoxY = settingsY + 138;

            for(int i = 0; i < 4; i++) {
                if(selectedObject.getSubdivisions()[i]) {
                    p.fill(selectedObject.getColor(), selectedObject.getSaturation(), selectedObject.getBrightness(), selectedObject.getObjectOpacity());
                }
                else {
                    p.fill(0, 0, 100, 20);
                    p.stroke(0, 0, 100, 20);
                    p.strokeWeight(0.7f);
                }
                p.rect(subBoxX + i*spaceBetweenBoxes, subBoxY, subBoxSize, subBoxSize, 10);
            }

            if(selectedObject.getInstrument() == Instrument.SYNTH ||
                    selectedObject.getInstrument() == Instrument.PAD ||
                    selectedObject.getInstrument() == Instrument.BASS) {

                pitchBoxX = subBoxX;
                pitchBoxY = subBoxY - 93;
                pitchBoxSize = 40;
                spaceBetweenPitchBoxes = pitchBoxSize + 5.9f;
                p.strokeWeight(0.7f);
                for(int i = 0; i < 2; i++) {
                    for(int j = 0; j < 6; j++) {
                        if(i * 6 + j == selectedObject.getPitch()) {
                            p.fill(selectedObject.getColor(), selectedObject.getSaturation(), selectedObject.getBrightness(), selectedObject.getObjectOpacity() - 50);
                        }
                        else {
                            p.fill(0, 0, 100, 20);
                            p.stroke(0, 0, 100, 20);
                        }
                        p.rect(pitchBoxX+j*spaceBetweenPitchBoxes, pitchBoxY+i*(pitchBoxSize+5), pitchBoxSize, pitchBoxSize, 5);
                    }
                }
            }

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

    public boolean mouseOnSubs() {
        for(int i = 0; i < 4; i++) {
            if(p.mouseX >= subBoxX + i*spaceBetweenBoxes && p.mouseX <= subBoxX + i*spaceBetweenBoxes + subBoxSize) {
                if(p.mouseY >= subBoxY && p.mouseY <= subBoxY + subBoxSize) {
                    return true;
                }
            }
        }
        return false;
    }

    public void updateSubdivisions() {
        for(int i = 0; i < 4; i++) {
            if(p.mouseX >= subBoxX + i*spaceBetweenBoxes && p.mouseX <= subBoxX + i*spaceBetweenBoxes + subBoxSize) {
                if(p.mouseY >= subBoxY && p.mouseY <= subBoxY + subBoxSize) {
                    selectedObject.setSubdivisions(i);
                }
            }
        }
    }

    public boolean mouseOnPitch() {
        if(selectedObject.getInstrument() == Instrument.SYNTH || selectedObject.getInstrument() == Instrument.PAD || selectedObject.getInstrument() == Instrument.BASS) {
            for(int i = 0; i < 2; i++) {
                for(int j = 0; j < 6; j++) {
                    float x = pitchBoxX + j * spaceBetweenPitchBoxes;
                    float y = pitchBoxY + i * (pitchBoxSize + 5);
                    if(p.mouseX >= x && p.mouseX <= x + pitchBoxSize) {
                        if(p.mouseY >= y && p.mouseY <= y + pitchBoxSize) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public void updatePitch() {
        if(selectedObject.getInstrument() == Instrument.SYNTH || selectedObject.getInstrument() == Instrument.PAD || selectedObject.getInstrument() == Instrument.BASS) {
            for(int i = 0; i < 2; i++) {
                for(int j = 0; j < 6; j++) {
                    float x = pitchBoxX + j * spaceBetweenPitchBoxes;
                    float y = pitchBoxY + i * (pitchBoxSize + 5);
                    if(p.mouseX >= x && p.mouseX <= x + pitchBoxSize) {
                        if(p.mouseY >= y && p.mouseY <= y + pitchBoxSize) {
                            int pitch = (i * 6) + j;
                            selectedObject.setPitch(pitch);
                            return;
                        }
                    }
                }
            }
        }
    }

}

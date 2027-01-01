import processing.core.PApplet;

public class InstrumentSelector {

    private PApplet p;
    private float xPos;
    private float yPos;
    private float radius = 120;
    private float optionSize = 75;
    private boolean isOpen;
    private float[] colors = {60, 120, 190, 240, 275, 325, 0, 30};

    private Instrument[] instruments = Instrument.values();
    private Instrument hoveredInstrument;
    private Instrument selectedInstrument;

    private float hoveredColor;

    private String[] instrumentNames = {
            "KICK", "HI-HAT", "SNARE", "CLAP", "BASS", "SYNTH", "PAD", "FX"
    };

    public InstrumentSelector(PApplet p) {
        this.p = p;
        isOpen = false;
    }

    public void open(float x, float y) {
        xPos = x;
        yPos = y;
        isOpen = true;

        selectedInstrument = null;
        hoveredInstrument = null;
    }

    public void draw() {
        p.noStroke();
        float optionAngle = PApplet.TWO_PI / instruments.length;
        p.pushStyle();
        p.colorMode(PApplet.HSB,360, 100, 100);
        p.rectMode(PApplet.CENTER);

        hoveredInstrument = null;
        hoveredColor = 255;

        for(int i = 0; i < instruments.length; i++) {
            float angle = optionAngle * i;

            float optionXPos = xPos + (radius * PApplet.cos(angle));
            float optionYPos = yPos + (radius * PApplet.sin(angle));

            if (p.mouseX >= (optionXPos - (optionSize / 2)) && p.mouseX <= (optionXPos + (optionSize / 2)) &&
                    p.mouseY >= (optionYPos - (optionSize / 2)) && p.mouseY <= (optionYPos + (optionSize / 2))) {
                hoveredInstrument = instruments[i];
                hoveredColor = colors[i];
            }
        }

        for(int i = 0; i < instruments.length; i++) {
            float angle = optionAngle * i;

            float optionXPos = xPos + (radius * PApplet.cos(angle));
            float optionYPos = yPos + (radius * PApplet.sin(angle));

            if(hoveredInstrument == null || hoveredInstrument == instruments[i]) {
                p.fill(colors[i], 80, 100);
                optionSize = 75;
            }
            else {
                p.fill(colors[i], 80, 60);
                optionSize = 70;
            }

            p.rect(optionXPos, optionYPos, optionSize, optionSize, 10);

            p.fill(0,0,100);
            p.textAlign(PApplet.CENTER, PApplet.CENTER);
            p.textSize(15);
            p.text(instrumentNames[i], optionXPos, optionYPos);

        }




            if(hoveredInstrument == null) {
                p.fill(0, 0, 100);
            }
            else {
                p.fill(hoveredColor, 80, 100);
            }

            p.circle(xPos, yPos, 30);

            p.popStyle();
        }

    public void select() {
        if(hoveredInstrument != null) {
            selectedInstrument = hoveredInstrument;
            isOpen = false;
        }
        else {
            selectedInstrument = null;
        }
    }


    public boolean isOpen() {
        return isOpen;
    }

    public Instrument getSelectedInstrument() {
        return selectedInstrument;
    }

    public float getXPos() {
        return xPos;
    }

    public float getYPos() {
        return yPos;
    }

    public float getColor() {
        return hoveredColor;
    }

    public Instrument getHoveredInstrument() {
        return hoveredInstrument;
    }

}

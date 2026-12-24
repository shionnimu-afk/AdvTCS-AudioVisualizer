import processing.core.PApplet;

public class InstrumentSelector {

    private PApplet p;
    private float xPos;
    private float yPos;
    private float radius = 120;
    private float optionSize = 75;
    private boolean isOpen;

    private Instrument[] instruments = Instrument.values();
    private Instrument selectedInstrument;

    public InstrumentSelector(PApplet p) {
        this.p = p;
        isOpen = false;
    }




}

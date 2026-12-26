package app.hushgram.extension.instagram.cosmetics;

/** The source's 25% increments and still mode, shared by all selected rings in this port. */
public enum RingSpeed {
    STILL(0), P25(25), P50(50), P75(75), P100(100), P125(125), P150(150),
    P175(175), P200(200), P225(225), P250(250), P275(275), P300(300);
    public final int percent;
    RingSpeed(int percent){this.percent=percent;}
}

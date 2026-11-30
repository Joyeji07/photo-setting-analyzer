package photoanalyzer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TipGeneratorTest {

    private static PhotoSettings shot(double shutterSeconds, double focal35mm) {
        return new PhotoSettings("test.jpg", 4.0, shutterSeconds, 800, focal35mm, null);
    }

    @Test
    void explainsHowFarTooSlowTheShutterWas() {
        TipGenerator.Tip tip = TipGenerator.tipFor(shot(1.0 / 15, 60));

        assertTrue(tip.why().startsWith("1/15s is 2.0 stops slower than 1/60s"), tip.why());
        assertTrue(tip.fix().startsWith("Use 1/60s or faster"), tip.fix());
    }

    @Test
    void veryDarkShotsSuggestATripod() {
        TipGenerator.Tip tip = TipGenerator.tipFor(shot(1.0 / 2, 50));

        assertTrue(tip.fix().contains("tripod"), tip.fix());
    }

    @Test
    void longLensShotsMentionStabilization() {
        TipGenerator.Tip tip = TipGenerator.tipFor(shot(1.0 / 125, 300));

        assertTrue(tip.fix().contains("image stabilization"), tip.fix());
    }

    @Test
    void refusesPhotosThatAreNotBlurry() {
        assertThrows(IllegalArgumentException.class, () -> TipGenerator.tipFor(shot(1.0 / 500, 50)));
    }

    @Test
    void describesStopsInPhotographerTerms() {
        assertEquals("less than a third of a stop", TipGenerator.describeStops(0.2));
        assertEquals("1 stop", TipGenerator.describeStops(1.02));
        assertEquals("2.3 stops", TipGenerator.describeStops(2.32));
    }
}

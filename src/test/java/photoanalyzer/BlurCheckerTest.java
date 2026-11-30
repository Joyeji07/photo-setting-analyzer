package photoanalyzer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlurCheckerTest {

    private static PhotoSettings shot(double shutterSeconds, Double focal, Double focal35mm) {
        return new PhotoSettings("test.jpg", 4.0, shutterSeconds, 400, focal, focal35mm);
    }

    @Test
    void shutterSlowerThanOneOverFocalLengthIsFlagged() {
        assertTrue(BlurChecker.isLikelyBlurry(shot(1.0 / 15, 50.0, null)));
    }

    @Test
    void shutterFasterThanOneOverFocalLengthIsNotFlagged() {
        assertFalse(BlurChecker.isLikelyBlurry(shot(1.0 / 250, 50.0, null)));
    }

    @Test
    void shutterExactlyAtTheLimitIsNotFlagged() {
        assertFalse(BlurChecker.isLikelyBlurry(shot(1.0 / 50, 50.0, null)));
    }

    @Test
    void uses35mmEquivalentFocalLengthWhenAvailable() {
        // An iPhone's real lens is about 5mm. Using that, 1/15s would look safe (1/15 < 1/5),
        // but at the 26mm equivalent it is too slow.
        assertTrue(BlurChecker.isLikelyBlurry(shot(1.0 / 15, 5.1, 26.0)));
    }

    @Test
    void cropSensorMakesTheSameShutterSpeedRiskier() {
        // 1/60s at a real 50mm passes on full frame but fails on APS-C (75mm equivalent)
        assertFalse(BlurChecker.isLikelyBlurry(shot(1.0 / 60, 50.0, null)));
        assertTrue(BlurChecker.isLikelyBlurry(shot(1.0 / 60, 50.0, 75.0)));
    }

    @Test
    void photoMissingShutterOrFocalLengthIsNotFlagged() {
        PhotoSettings noFocal = new PhotoSettings("a.jpg", 4.0, 1.0, 100, null, null);
        PhotoSettings noShutter = new PhotoSettings("b.jpg", 4.0, null, 100, 50.0, null);

        assertFalse(BlurChecker.isLikelyBlurry(noFocal));
        assertFalse(BlurChecker.isLikelyBlurry(noShutter));
        assertFalse(BlurChecker.canCheck(noFocal));
    }

    @Test
    void stopsTooSlowUsesPowersOfTwo() {
        assertEquals(2.0, BlurChecker.stopsTooSlow(shot(1.0 / 15, 60.0, null)), 0.001);
        assertEquals(-1.0, BlurChecker.stopsTooSlow(shot(1.0 / 100, 50.0, null)), 0.001);
    }
}

package photoanalyzer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsRecommenderTest {

    private static PhotoSettings shot(Double aperture, double shutter, Integer iso, double focal35mm) {
        return new PhotoSettings("test.jpg", aperture, shutter, iso, focal35mm, null);
    }

    @Test
    void raisesIsoToMakeUpForTheFasterShutter() {
        // 1/15s -> 1/80s loses about 2.4 stops, so ISO 800 x 5.3 = about 4267 -> nearest standard ISO 4000
        SettingsRecommender.Recommendation rec =
                SettingsRecommender.recommend(shot(4.0, 1.0 / 15, 800, 75)).orElseThrow();

        assertEquals(1.0 / 80, rec.shutterSeconds(), 1e-9);
        assertEquals(4.0, rec.aperture(), 1e-9);
        assertEquals(4000, rec.iso());
        assertFalse(rec.needsTripod());
    }

    @Test
    void opensApertureWhenIsoWouldGoAboveTheLimit() {
        // Needs about ISO 10667 at f/5.6, so cap at ISO 6400 and open to f/4 for the rest
        SettingsRecommender.Recommendation rec =
                SettingsRecommender.recommend(shot(5.6, 1.0 / 15, 3200, 50)).orElseThrow();

        assertEquals(1.0 / 50, rec.shutterSeconds(), 1e-9);
        assertEquals(4.0, rec.aperture(), 1e-9);
        assertEquals(SettingsRecommender.MAX_RECOMMENDED_ISO, rec.iso());
        assertFalse(rec.needsTripod());
    }

    @Test
    void recommendsTripodWhenThereIsNotEnoughLight() {
        SettingsRecommender.Recommendation rec =
                SettingsRecommender.recommend(shot(2.8, 1.0 / 8, 6400, 52)).orElseThrow();

        assertTrue(rec.needsTripod());
    }

    @Test
    void noRecommendationForSharpPhotosOrMissingSettings() {
        assertTrue(SettingsRecommender.recommend(shot(4.0, 1.0 / 500, 100, 50)).isEmpty());
        assertTrue(SettingsRecommender.recommend(shot(null, 1.0 / 15, 800, 50)).isEmpty());
        assertTrue(SettingsRecommender.recommend(shot(4.0, 1.0 / 15, null, 50)).isEmpty());
    }

    @Test
    void picksTheSlowestStandardShutterThatIsStillFastEnough() {
        assertEquals(1.0 / 80, SettingsRecommender.fastEnoughShutter(1.0 / 75), 1e-9);
        assertEquals(1.0 / 50, SettingsRecommender.fastEnoughShutter(1.0 / 50), 1e-9);
    }

    @Test
    void roundsIsoToTheNearestStandardValueInStops() {
        assertEquals(1000, SettingsRecommender.nearestIso(1024));
        assertEquals(4000, SettingsRecommender.nearestIso(4267));
    }
}

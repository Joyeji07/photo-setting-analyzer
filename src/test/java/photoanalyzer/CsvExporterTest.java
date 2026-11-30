package photoanalyzer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CsvExporterTest {

    @TempDir
    Path folder;

    @Test
    void writesHeaderAndOneRowPerPhoto() throws IOException {
        PhotoSettings sharp = new PhotoSettings("sharp.jpg", 8.0, 1.0 / 500, 100, 24.0, null);
        PhotoSettings blurry = new PhotoSettings("blurry.jpg", 4.0, 1.0 / 15, 800, 50.0, 75.0);
        Path csv = folder.resolve("report.csv");

        CsvExporter.export(List.of(sharp, blurry), csv);

        List<String> lines = Files.readAllLines(csv);
        assertEquals(3, lines.size());
        assertEquals(CsvExporter.HEADER, lines.get(0));
        assertEquals("sharp.jpg,8.0,0.002,1/500s,100,24.0,,false,,,,", lines.get(1));
        assertEquals("blurry.jpg,4.0,0.06666666666666667,1/15s,800,50.0,75.0,true,1/80s,f/4,4000,false",
                lines.get(2));
    }

    @Test
    void missingSettingsBecomeEmptyCells() {
        PhotoSettings partial = new PhotoSettings("partial.jpg", null, null, 200, null, null);

        assertEquals("partial.jpg,,,,200,,,,,,,", CsvExporter.toRow(partial));
    }

    @Test
    void fileNamesWithCommasOrQuotesAreQuoted() {
        assertEquals("\"trip, day 1.jpg\"", CsvExporter.escape("trip, day 1.jpg"));
        assertEquals("\"my \"\"best\"\" shot.jpg\"", CsvExporter.escape("my \"best\" shot.jpg"));
        assertEquals("plain.jpg", CsvExporter.escape("plain.jpg"));
    }

    @Test
    void writingIntoAMissingFolderThrows() {
        Path badPath = folder.resolve("no-such-folder").resolve("report.csv");

        assertThrows(IOException.class, () -> CsvExporter.export(List.of(), badPath));
    }
}

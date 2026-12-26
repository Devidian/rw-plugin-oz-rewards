package de.omegazirkel.risingworld.rewards;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.nio.file.Files;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class KillRewardCatalogTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void banditAndAnimalUseIndependentCurrencies() throws IOException {
        var file = folder.newFile().toPath();
        Files.writeString(file, """
                [{"typid":210,"reward":100},{"typid":155,"reward":10}]
                """);
        var catalog = new KillRewardCatalog(file);
        catalog.setCurrency(210, "KGT");
        catalog.setCurrency(155, "OZSC");
        var reopened = new KillRewardCatalog(file);
        assertEquals("KGT", reopened.currency(210));
        assertEquals(100, reopened.reward(210));
        assertEquals("OZSC", reopened.currency(155));
        assertEquals(10, reopened.reward(155));
    }

    @Test
    public void preservesLegacyRewardsAndAssignmentsAcrossReload() throws IOException {
        var file = folder.newFile().toPath();
        Files.writeString(file, "[{\"typid\":1,\"reward\":-20},{\"typid\":2,\"reward\":10}]");
        var catalog = new KillRewardCatalog(file);
        assertEquals("", catalog.currency(1));
        catalog.setCurrency(1, "OZGC");
        catalog.setCurrency(3, "OZSC");
        var reopened = new KillRewardCatalog(file);
        assertEquals("OZGC", reopened.currency(1));
        assertEquals(-20, reopened.reward(1));
        assertEquals(10, reopened.reward(2));
        assertEquals("OZSC", reopened.currency(3));
        assertEquals(0, reopened.reward(3));
        reopened.setCurrency(1, "");
        assertEquals("", new KillRewardCatalog(file).currency(1));
    }

    @Test
    public void rejectsInvalidCurrencyWithoutReplacingActiveCatalog() throws IOException {
        var file = folder.newFile().toPath();
        Files.writeString(file, "[{\"typid\":1,\"reward\":9,\"currency\":\"OZGC\"}]");
        var catalog = new KillRewardCatalog(file);
        Files.writeString(file, "[{\"typid\":1,\"reward\":9,\"currency\":null}]");
        try {
            catalog.reload();
            fail("Invalid currency accepted");
        } catch (IOException expected) {
            assertEquals("OZGC", catalog.currency(1));
        }
    }
}

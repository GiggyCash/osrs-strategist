package compass;

import java.util.List;
import net.runelite.api.Skill;
import net.runelite.client.hiscore.HiscoreSkill;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class PvmActivityCatalogTest extends CatalogHostTest
{
    @Test
    public void runeLiteBossCatalogProvidesBroadCurrentCoverage()
    {
        PvmActivityCatalog catalog = new PvmActivityCatalog();
        List<PvmActivity> bosses = catalog.all();
        assertTrue("Expected broad boss coverage", bosses.size() > 30);
        assertNotNull(catalog.byId("pvm:obor"));
        assertNotNull(catalog.byId("pvm:bryophyta"));
        assertNotNull(catalog.byId("pvm:brutus"));
        assertNotNull(catalog.byId("pvm:tombs_of_amascut"));
    }

    @Test
    public void unreviewedRuneLiteBossAdditionDoesNotDisableThePlugin()
    {
        assertNotNull(HiscoreSkill.valueOf("THE_FRACTURED_ARCHIVE"));
        PvmActivityCatalog catalog = new PvmActivityCatalog();
        assertNull(catalog.byId("pvm:the_fractured_archive"));
    }

    @Test
    public void membershipAndRiskMetadataAreConservative()
    {
        PvmActivityCatalog catalog = new PvmActivityCatalog();
        assertTrue(catalog.byId("pvm:obor").isFreeToPlay());
        assertTrue(catalog.byId("pvm:bryophyta").isFreeToPlay());
        assertTrue(catalog.byId("pvm:brutus").isFreeToPlay());
        PvmActivity scurrius = catalog.byId("pvm:scurrius");
        if (scurrius != null) assertFalse(scurrius.isFreeToPlay());
        PvmActivity callisto = catalog.byId("pvm:callisto");
        if (callisto != null) assertTrue(callisto.isWilderness());
    }

    @Test
    public void usefulEncounterCorpusHasCuratedFloorsWhileUnknownsStayGeneric()
    {
        PvmActivityCatalog catalog = new PvmActivityCatalog();
        assertEquals(35, catalog.curatedReadinessProfileCount());
        assertTrue(catalog.hasCuratedReadinessProfile("pvm:obor"));
        assertTrue(catalog.hasCuratedReadinessProfile("pvm:vorkath"));
        assertTrue(catalog.hasCuratedReadinessProfile("pvm:tombs_of_amascut"));
        assertFalse(catalog.hasCuratedReadinessProfile("pvm:callisto"));
    }

    @Test
    public void fullEvidenceSubsetIsSmallAndExplicit()
    {
        PvmEvidenceProfileCatalog profiles = new PvmEvidenceProfileCatalog();
        assertEquals(5, profiles.size());
        assertNotNull(profiles.forActivity("pvm:obor"));
        assertNotNull(profiles.forActivity("pvm:bryophyta"));
        assertNotNull(profiles.forActivity("pvm:scurrius"));
        assertNotNull(profiles.forActivity("pvm:brutus"));
        assertNotNull(profiles.forActivity("pvm:lunar_chests"));
        assertTrue(profiles.forActivity("pvm:obor").getAccessItems()
                .contains("Giant key"));
    }

    @Test
    public void fullEvidenceProfilesKeepTheirValidatedImmutableContract()
    {
        PvmEvidenceProfileCatalog profiles = new PvmEvidenceProfileCatalog();
        String[] ids = {"pvm:brutus", "pvm:obor", "pvm:bryophyta",
                "pvm:scurrius", "pvm:lunar_chests"};
        for (String id : ids)
        {
            PvmEvidenceProfile profile = profiles.forActivity(id);
            assertNotNull(profile);
            assertEquals(id, profile.getActivityId());
            assertFalse(profile.getWeaponStyle().trim().isEmpty());
            assertTrue(profile.getMinimumFood() >= 0);
            assertTrue(profile.getMinimumRestoration() >= 0);
            assertNotNull(profile.getWeaponOptionGroups());
            assertNotNull(profile.getRequiredEquippedSlots());
            assertNotNull(profile.getRequiredEquippedOptions());
            assertThrows(UnsupportedOperationException.class,
                    () -> profile.getAccessItems().add("unexpected"));
        }
        PvmEvidenceProfile moons = profiles.forActivity("pvm:lunar_chests");
        assertEquals(3, moons.getWeaponOptionGroups().size());
        assertThrows(UnsupportedOperationException.class,
                () -> moons.getWeaponOptionGroups().put("magic", List.of()));
        assertThrows(UnsupportedOperationException.class,
                () -> moons.getWeaponOptionGroups().get("stab").add("dagger"));
    }

    @Test
    public void evidenceCatalogRejectsInvalidRecordsAndDuplicateIds()
    {
        PvmEvidenceProfile invalid = BundledCatalogLoader.array(
                "/catalog-tests/pvm-evidence-invalid.json",
                PvmEvidenceProfile[].class)[0];
        assertThrows(IllegalStateException.class, invalid::freeze);
        assertThrows(IllegalStateException.class, () -> new IndexedCatalog<>(
                "/catalog-tests/pvm-evidence-duplicate.json",
                PvmEvidenceProfile[].class,
                PvmEvidenceProfile::getActivityId));
    }

    @Test
    public void moonsAccessAndRepeatReadinessStaySeparate()
    {
        PvmPreparationProfile profile = new PvmPreparationProfileCatalog()
                .forActivity("pvm:lunar_chests");
        assertEquals("Perilous Moons", profile.getRequiredQuest());
        assertEquals(70, profile.getAttack());
        assertEquals(70, profile.getStrength());
        assertEquals(70, profile.getDefence());
        assertEquals(Integer.valueOf(60),
                profile.getReadinessSkills().get(Skill.COOKING));
        assertEquals(Integer.valueOf(55),
                profile.getReadinessSkills().get(Skill.HERBLORE));
        assertEquals(Integer.valueOf(50), profile
                .getAlternativeReadinessSkills().get(Skill.HUNTER));
        assertEquals(Integer.valueOf(60), profile
                .getAlternativeReadinessSkills().get(Skill.FISHING));
    }
}

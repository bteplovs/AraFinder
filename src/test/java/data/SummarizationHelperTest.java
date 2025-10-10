package data;

import static org.junit.jupiter.api.Assertions.*;

import data.dao.CampsiteDao;
import data.dao.HutDao;
import data.dao.SqlDao;
import data.dao.builder.CampsiteBuilder;
import data.dao.builder.HutBuilder;
import data.model.Campsite;
import data.model.Hut;
import data.model.Point;
import data.repository.DatabaseManager;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.io.TempDir;

class SummarizationHelperTest {

    @TempDir static Path tempDir;
    private SummarizationHelper summarizationHelper;
    private SqlDao<Campsite, CampsiteBuilder> campsiteDao;
    private SqlDao<Hut, HutBuilder> hutDao;

    @BeforeEach
    public void setup(TestInfo testInfo) {
        String name =
                (getClass().getName() + '_' + testInfo.getDisplayName())
                        .replaceAll("[^_\\-.$a-zA-Z0-9]+", "_");
        DatabaseManager database =
                new DatabaseManager(
                        "jdbc:sqlite:"
                                + tempDir.resolve("summarization_helper_test_" + name + ".db"));
        summarizationHelper = new SummarizationHelper(database);
        campsiteDao = new CampsiteDao(database);
        hutDao = new HutDao(database);
    }

    @Test
    void emptyFacil() {
        assertEquals(List.of(), summarizationHelper.allFacilities());
    }

    @Test
    void emptyActiv() {
        assertEquals(List.of(), summarizationHelper.allActivities());
    }

    @Test
    void emptyVehic() {
        assertEquals(List.of(), summarizationHelper.allVehicles());
    }

    @Test
    void singleFacilityHut() {
        hutDao.create()
                .withBookable(true)
                .withFacilities(Set.of("toilet"))
                .withName("Test")
                .withRegion("chch")
                .withLocation(new Point(10, 10))
                .build();
        assertEquals(List.of("toilet"), summarizationHelper.allFacilities());
    }

    @Test
    void singleFacilityCamp() {
        campsiteDao
                .create()
                .withBookable(true)
                .withFacilities(Set.of("toilet"))
                .withName("Test")
                .withRegion("chch")
                .withLocation(new Point(10, 10))
                .build();
        assertEquals(List.of("toilet"), summarizationHelper.allFacilities());
    }

    @Test
    void singleEachFacilityHutCamp() {
        hutDao.create()
                .withBookable(false)
                .withFacilities(Set.of("toilet"))
                .withName("Test")
                .withRegion("chch")
                .withLocation(new Point(10, 10))
                .build();
        campsiteDao
                .create()
                .withBookable(true)
                .withFacilities(Set.of("pool"))
                .withName("Test")
                .withRegion("chch")
                .withLocation(new Point(13, 10))
                .build();
        List<String> results = new ArrayList<>(summarizationHelper.allFacilities());
        results.sort(String::compareTo);
        assertEquals(List.of("pool", "toilet"), results);
    }

    @Test
    void manyFacilitiesWithDupes() {
        hutDao.create()
                .withBookable(true)
                .withFacilities(Set.of("toilet", "shower", "sink"))
                .withName("Test")
                .withRegion("chch")
                .withLocation(new Point(10, 10))
                .build();
        hutDao.create()
                .withBookable(false)
                .withFacilities(Set.of("zoo", "juicer", "sink"))
                .withName("Test again")
                .withRegion("nsn")
                .withLocation(new Point(53, 47))
                .build();
        campsiteDao
                .create()
                .withBookable(true)
                .withFacilities(Set.of("pool", "toilet", "tree", "swing", "bench"))
                .withName("Test")
                .withRegion("chch")
                .withLocation(new Point(101, 10))
                .build();
        List<String> results = new ArrayList<>(summarizationHelper.allFacilities());
        results.sort(String::compareTo);
        assertEquals(
                List.of(
                        "bench", "juicer", "pool", "shower", "sink", "swing", "toilet", "tree",
                        "zoo"),
                results);
    }

    @Test
    void singleVehicle() {
        campsiteDao
                .create()
                .withBookable(false)
                .withAccessibleVehicles(Set.of("4wd"))
                .withRegion("dunedin")
                .withName("cold and muddy")
                .withLocation(new Point(-10, 10))
                .build();
        assertEquals(List.of("4wd"), summarizationHelper.allVehicles());
    }

    @Test
    void multipleVehicles() {
        campsiteDao
                .create()
                .withBookable(true)
                .withAccessibleVehicles(Set.of("4wd", "horse"))
                .withRegion("dunedin")
                .withName("cold and muddy")
                .withLocation(new Point(-10, 10))
                .build();
        campsiteDao
                .create()
                .withBookable(false)
                .withAccessibleVehicles(Set.of("4wd", "car", "van"))
                .withRegion("otago")
                .withName("cold and less muddy")
                .withLocation(new Point(-10, -10))
                .build();
        List<String> results = new ArrayList<>(summarizationHelper.allVehicles());
        results.sort(String::compareTo);
        assertEquals(List.of("4wd", "car", "horse", "van"), results);
    }

    @Test
    void singleActivity() {
        campsiteDao
                .create()
                .withBookable(false)
                .withActivities(Set.of("swimming"))
                .withRegion("chatam islands")
                .withName("an island adventure")
                .withLocation(new Point(-100, 14))
                .build();
        assertEquals(List.of("swimming"), summarizationHelper.allActivities());
    }

    @Test
    void multipleActivitiesWithDupes() {
        campsiteDao
                .create()
                .withBookable(true)
                .withActivities(Set.of("swimming", "walking", "horse riding"))
                .withRegion("chatam islands btu bigger")
                .withName("an islander adventure")
                .withLocation(new Point(-100, 14.5))
                .build();
        campsiteDao
                .create()
                .withBookable(true)
                .withActivities(Set.of("yachting", "kayaking", "swimming", "snorkeling"))
                .withRegion("stewart island")
                .withName("the cooler island")
                .withLocation(new Point(-40, -0.4))
                .build();
        List<String> results = new ArrayList<>(summarizationHelper.allActivities());
        results.sort(String::compareTo);
        assertEquals(
                List.of(
                        "horse riding",
                        "kayaking",
                        "snorkeling",
                        "swimming",
                        "walking",
                        "yachting"),
                results);
    }
}

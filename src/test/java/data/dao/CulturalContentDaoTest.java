package data.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import data.dao.builder.CulturalContentBuilder;
import data.filter.Specifications;
import data.model.CulturalContent;
import data.model.Difficulty;
import data.model.MapPoint;
import data.repository.DatabaseManager;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

public class CulturalContentDaoTest
        extends SqlDaoTest<CulturalContent, CulturalContentBuilder, CulturalContentDao> {

    private MapPoint pointA;
    private MapPoint pointB;
    private MapPoint pointC;

    @Override
    protected void fillDatabase(DatabaseManager database) {
        pointA =
                new HutDao(database)
                        .create()
                        .withFacilities(Set.of("bbq", "fireplace"))
                        .withBookable(true)
                        .withLocation(dissaPOINTment)
                        .withRegion("pacific ocean")
                        .withName("Hut of Disappointment")
                        .build();
        pointB =
                new CampsiteDao(database)
                        .create()
                        .withBookable(true)
                        .withActivities(Set.of("snorkelling", "sandcastles"))
                        .withRegion("Taupō")
                        .withName("Sandy Lake Shore")
                        .withLocation(dissaPOINTment)
                        .build();
        pointC =
                new WalkingRouteDao(database)
                        .create()
                        .length(20)
                        .minTime(1)
                        .difficulty(Difficulty.EASIEST)
                        .maxTime(2)
                        .withRegion("antarctica")
                        .withLocation(dissaPOINTment)
                        .withName("Brrrrrrrr")
                        .withDescription("keep running or you might freeze")
                        .build();
    }

    @Override
    protected CulturalContentDao makeDao(DatabaseManager database) {
        return new CulturalContentDao(database);
    }

    @Override
    protected CulturalContent createObjectA() {
        return dao.create()
                .image("file:///csse/www/html/UC-Calendar-Extra.png")
                .info("Look ma, a calendar!")
                .maoriInfo("Kia-ora")
                .point(pointA)
                .build();
    }

    @Override
    protected CulturalContent createObjectB() {
        return dao.create()
                .url(
                        "https://git.git/repo/here/-/merge_requests/90/")
                .info("omg get this merged already")
                .maoriInfo("Kia-ora")
                .point(pointB)
                .build();
    }

    @Override
    protected CulturalContent createObjectI(int i) {
        return dao.create()
                .point(pointC)
                .info(
                        "According to law "
                                + i
                                + " of aviation, there is no way a bee should be able to fly.")
                .maoriInfo("Kia-ora")
                .url("https://eng-git.canterbury.ac.nz/course-2025/seng202-25-team" + i)
                .build();
    }

    @Override
    protected int getId(CulturalContent culturalContent) {
        return culturalContent.getId();
    }

    @Test
    @Override
    void update() {
        CulturalContent original =
                dao.create()
                        .url(
                                "https://git.git/repo/here/-/merge_requests/90/")
                        .info("omg get this merged already")
                        .maoriInfo("Kia-ora")
                        .point(pointB)
                        .build();

        CulturalContent n =
                dao.update(original)
                        .point(pointB)
                        .info("owo merwge pls ☞☜")
                        .maoriInfo("Morena")
                        .image(
                                "https://eng-git.canterbury.ac.nz/uploads/-/system/project/avatar/24927/arafinder-logo.png")
                        .build();

        assertEquals(n, dao.getById(original.getId()));

        assertEquals(
                "https://git.git/repo/here/-/merge_requests/90/",
                n.getUrl());
        assertEquals("owo merwge pls ☞☜", n.getInfo());
        assertEquals("Morena", n.getMaoriInfo());
        assertEquals(
                "https://eng-git.canterbury.ac.nz/uploads/-/system/project/avatar/24927/arafinder-logo.png",
                n.getImage());
    }

    @Test
    void getForPoint() {
        CulturalContent atA = createObjectA();
        CulturalContent atB = createObjectB();
        CulturalContent atC1 = createObjectI(0);
        CulturalContent atC2 = createObjectI(1);
        CulturalContent atC3 = createObjectI(2);
        CulturalContent atC4 = createObjectI(3);

        assertEquals(
                List.of(atC1, atC2, atC3, atC4), dao.get(Specifications.culturalContentOf(pointC)));
        assertEquals(List.of(atB), dao.get(Specifications.culturalContentOf(pointB)));
        assertEquals(List.of(atA), dao.get(Specifications.culturalContentOf(pointA)));
    }
}

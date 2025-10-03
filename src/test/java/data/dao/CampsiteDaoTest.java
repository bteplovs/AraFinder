package data.dao;

import data.dao.builder.CampsiteBuilder;
import data.model.Campsite;
import data.model.Point;
import data.repository.DatabaseManager;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class CampsiteDaoTest extends SqlDaoTest<Campsite, CampsiteBuilder, CampsiteDao> {
    @Override
    protected void fillDatabase(DatabaseManager database) {}

    @Override
    protected CampsiteDao makeDao(DatabaseManager database) {
        return new CampsiteDao(database);
    }

    @Override
    protected Campsite createObjectA() {
        return dao.create()
                .withBookable(false)
                .withAccessibleVehicles(Set.of("horse"))
                .withActivities(Set.of())
                .withCategory("beach")
                .withLocation(maraePoint)
                .withName("Sandy Horse Beach")
                .withRegion("Tahunanui")
                .withDescription("(not a good password)")
                .build();
    }

    @Override
    protected Campsite createObjectB() {
        return dao.create()
                .withBookable(true)
                .withActivities(Set.of("snorkelling", "sandcastles"))
                .withRegion("Taupō")
                .withName("Sandy Lake Shore")
                .withLocation(dissaPOINTment)
                .build();
    }

    @Override
    protected Campsite createObjectI(int i) {
        return dao.create()
                .withBookable(true)
                .withRegion("tahuna")
                .withLocation(new Point(70 - i, 10 + i))
                .withName("Some Point " + i)
                .withDescription("idkenatp")
                .build();
    }

    @Override
    protected int getId(Campsite campsite) {
        return campsite.getObjectId();
    }

    @Override
    void update() {
        Campsite original = dao.create()
                .withBookable(false)
                .withAccessibleVehicles(Set.of("horse"))
                .withActivities(Set.of())
                .withCategory("beach")
                .withLocation(maraePoint)
                .withName("Sandy Horse Beach")
                .withRegion("Tahunanui")
                .withDescription("(not a good password)")
                .build();

        Campsite n = dao.update(original)
                .withActivities(Set.of("splashing"))
                .withAccessibleVehicles(Set.of("horse", "car"))
                .withDescription("Yayy!")
                .withRegion("Kaiteriteri")
                .build();


        assertEquals(n, dao.getById(original.getObjectId()));

        assertFalse(n.isBookable());
        assertEquals(Set.of(), n.getActivities());
        assertEquals(Set.of("horse", "car"), n.getAccessibleVehicles());
        assertEquals("beach", n.getCategory());
        assertEquals("Sandy Horse Beach", n.getName());
        assertEquals("Kaiteriteri", n.getRegion());
        assertEquals("Yayy!", n.getDescription());
        assertEquals(maraePoint, n.getLocation());
    }
}

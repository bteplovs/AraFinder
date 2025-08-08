package data;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DataServiceTest {

    private DataService dataService;

    @BeforeEach
    void init(){
        dataService = new DataService();
    }

    @Test
    void getElevationTest(){

        // x and y of mt cook
        double x = 1369299.819123768;
        double y = 5169138.641828773;

        // Actual MT cook height
        int mtCookHeight = 3_700;

        int elevation = dataService.getElevation(x, y);

        // Assert height reading is accurate to withing 5%
        assertEquals(mtCookHeight, elevation, mtCookHeight*0.05);
    }
}

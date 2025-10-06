package service.elevation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import service.elevation.ElevationDTO;

@Tag("live")
public class OpenTopoClientLiveTest {

    @Test
    void fetchElevations_shouldReturnValidElevation() throws Exception {

        OpenTopoClient openTopoClient = new OpenTopoClient();

        // mt cook
        double lat = -43.5940;
        double lon = 170.1416;

        ElevationDTO response = openTopoClient.fetchElevation(lat, lon);

        assertThat(response).isNotNull();
        assertThat(response.status).isEqualTo("OK");
        assertThat(response.results).isNotNull();
        assertThat(response.results.getFirst().elevation).isBetween(1000.0, 4000.0);
    }
}

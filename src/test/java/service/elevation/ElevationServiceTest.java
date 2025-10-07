package service.elevation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import data.model.Point;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ElevationServiceTest {

    private OpenTopoClient mockClient;
    private ElevationService elevationService;

    @BeforeEach
    void setUp() {

        mockClient = mock(OpenTopoClient.class);
        elevationService = new ElevationService(mockClient);
    }

    @Test
    void getElevation_shouldReturnValidElevation() throws Exception {

        Point point = new Point(-43.6021, 172.7302);

        ElevationDTO.Result result = new ElevationDTO.Result();
        result.elevation = 100.5;
        ElevationDTO response = new ElevationDTO();
        response.status = "OK";
        response.results = List.of(result);

        when(mockClient.fetchElevation(point.getLatitude(), point.getLongitude()))
                .thenReturn(response);

        double elevation = elevationService.getElevation(point);

        assertThat(elevation).isEqualTo(100.5);

        verify(mockClient).fetchElevation(point.getLatitude(), point.getLongitude());
    }

    @Test
    void getElevationAt_shouldReturnNaNOnException() throws Exception {
        Point point = new Point(-43.6021, 172.7302);
        when(mockClient.fetchElevation(anyDouble(), anyDouble()))
                .thenThrow(new RuntimeException("network error"));

        double elevation = elevationService.getElevation(point);

        assertThat(Double.isNaN(elevation)).isTrue();
    }
}

package service.weather.onnx;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OnnxValue;
import ai.onnxruntime.OrtSession;
import java.lang.reflect.Constructor;
import java.nio.FloatBuffer;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import service.weather.alpinemodel.onnx.OnnxRunner;

public class OnnxRunnerTests {

    @Test
    void inferNHFThrowsIfFlatLengthMismatch() throws Exception {
        OrtSession ortSession = mock(OrtSession.class);
        OnnxRunner runner = onnxRunner(ortSession);
        assertThrows(IllegalArgumentException.class, () -> runner.inferNHF(new float[3], 1, 2, 3));
    }

    @Test
    void inferNHFAcceptsFloat1D() throws Exception {
        OrtSession ortSession = mock(OrtSession.class);
        OnnxRunner runner = onnxRunner(ortSession);

        OnnxValue value = mock(OnnxValue.class);
        when(value.getValue()).thenReturn(new float[] {1f, 2f, 3f});

        OrtSession.Result result = mock(OrtSession.Result.class);
        when(result.get(0)).thenReturn(value);

        try (MockedStatic<OnnxTensor> ignored = mockStatic(OnnxTensor.class)) {

            OnnxTensor tensor = mock(OnnxTensor.class);
            OnnxTensor.createTensor(any(), any(FloatBuffer.class), any(long[].class));
            ignored.when(
                            () ->
                                    OnnxTensor.createTensor(
                                            any(), any(FloatBuffer.class), any(long[].class)))
                    .thenReturn(tensor);

            when(ortSession.run(any(Map.class))).thenReturn(result);

            float[] out = runner.inferNHF(new float[] {0, 0, 0, 0}, 1, 2, 2);
            assertArrayEquals(new float[] {1f, 2f, 3f}, out);
            verify(tensor).close();
            verify(result).close();
        }
    }

    @Test
    void inferNHFAcceptsFload2D() throws Exception {
        OrtSession ortSession = mock(OrtSession.class);
        OnnxRunner runner = onnxRunner(ortSession);

        OnnxValue value = mock(OnnxValue.class);
        when(value.getValue()).thenReturn(new float[][] {{1f, 2f, 3f}, {4f}});

        OrtSession.Result result = mock(OrtSession.Result.class);
        when(result.get(0)).thenReturn(value);

        try (MockedStatic<OnnxTensor> ignored = mockStatic(OnnxTensor.class)) {

            OnnxTensor tensor = mock(OnnxTensor.class);
            OnnxTensor.createTensor(any(), any(FloatBuffer.class), any(long[].class));
            ignored.when(
                            () ->
                                    OnnxTensor.createTensor(
                                            any(), any(FloatBuffer.class), any(long[].class)))
                    .thenReturn(tensor);

            when(ortSession.run(any(Map.class))).thenReturn(result);

            float[] out = runner.inferNHF(new float[] {0, 0, 0, 0}, 1, 2, 2);
            assertArrayEquals(new float[] {1f, 2f, 3f}, out);
        }
    }

    @Test
    void inferNHFAcceptsFload3D() throws Exception {
        OrtSession ortSession = mock(OrtSession.class);
        OnnxRunner runner = onnxRunner(ortSession);

        float[][] first =
                new float[][] {
                    {1f, 2f, 3f},
                    {4f, 5f, 6f}
                };
        OnnxValue value = mock(OnnxValue.class);
        when(value.getValue()).thenReturn(new float[][][] {first, {{-1f}}});

        OrtSession.Result result = mock(OrtSession.Result.class);
        when(result.get(0)).thenReturn(value);

        try (MockedStatic<OnnxTensor> ignored = mockStatic(OnnxTensor.class)) {

            OnnxTensor tensor = mock(OnnxTensor.class);
            ignored.when(
                            () ->
                                    OnnxTensor.createTensor(
                                            any(), any(FloatBuffer.class), any(long[].class)))
                    .thenReturn(tensor);

            when(ortSession.run(any(Map.class))).thenReturn(result);

            float[] out = runner.inferNHF(new float[] {0, 0, 0, 0, 0, 0}, 1, 3, 2);
            assertArrayEquals(new float[] {1f, 2f, 3f, 4f, 5f, 6f}, out);
        }
    }

    @Test
    void inferNHFThrowsOnUnexpectedType() throws Exception {
        OrtSession ortSession = mock(OrtSession.class);
        OnnxRunner runner = onnxRunner(ortSession);
        OnnxValue value = mock(OnnxValue.class);
        when(value.getValue()).thenReturn(List.of(1, 2, 3)); // unexpected

        OrtSession.Result result = mock(OrtSession.Result.class);
        when(result.get(0)).thenReturn(value);

        try (MockedStatic<OnnxTensor> ignored = mockStatic(OnnxTensor.class)) {

            OnnxTensor tensor = mock(OnnxTensor.class);
            ignored.when(
                            () ->
                                    OnnxTensor.createTensor(
                                            any(), any(FloatBuffer.class), any(long[].class)))
                    .thenReturn(tensor);

            when(ortSession.run(anyMap())).thenReturn(result);

            assertThrows(
                    IllegalStateException.class,
                    () -> runner.inferNHF(new float[] {0, 0, 0, 0}, 1, 2, 2));
        }
    }

    @Test
    void close_closesSession() throws Exception {
        OrtSession ortSession = mock(OrtSession.class);
        OnnxRunner runner = onnxRunner(ortSession);
        runner.close();
        verify(ortSession).close();
    }

    /* -- Helper Methods -- */
    private OnnxRunner onnxRunner(OrtSession session) throws Exception {
        Constructor<OnnxRunner> constructor =
                OnnxRunner.class.getDeclaredConstructor(OrtSession.class);
        constructor.setAccessible(true);
        when(session.getInputNames()).thenReturn(Set.of("input"));
        when(session.getOutputNames()).thenReturn(Set.of("output"));
        return constructor.newInstance(session);
    }
}

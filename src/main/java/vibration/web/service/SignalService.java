package vibration.web.service;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.jtransforms.fft.DoubleFFT_1D;
import org.springframework.stereotype.Service;

@Service
public class SignalService {
    private final double FS = 200.0;
    private final double CONV = 0.0039 * 9.80665;

    public Map<String, Object> process(List<Map<String, Integer>> raw) {
        int n = raw.size();
        double[] z = raw.stream().mapToDouble(s -> s.getOrDefault("z", 0) * CONV).toArray();
        double mean = Arrays.stream(z).average().orElse(0);
        double[] detrended = Arrays.stream(z).map(v -> v - mean).toArray();

        DoubleFFT_1D fft = new DoubleFFT_1D(n);
        double[] a = new double[n * 2];
        System.arraycopy(detrended, 0, a, 0, n);
        fft.realForwardFull(a);

        double[] amp = new double[n / 2];
        double[] freq = new double[n / 2];
        for (int i = 0; i < n / 2; i++) {
            amp[i] = (Math.sqrt(a[2*i]*a[2*i] + a[2*i+1]*a[2*i+1]) / n) * (i == 0 ? 1 : 2);
            freq[i] = i * FS / n;
        }
        return Map.of("time", z, "amp", amp, "freq", freq);
    }
}
package vibration.web.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.jtransforms.fft.DoubleFFT_1D;
import org.springframework.stereotype.Service;

@Service
public class SignalService {
    public Map<String, Object> process(List<Map<String, Integer>> raw) {
        int n = raw.size();
        double conv = 0.0039 * 9.80665;
        double[] zAcc = raw.stream().mapToDouble(s -> s.getOrDefault("z", 0) * conv).toArray();

        // Khử DC (Detrend)
        double mean = Arrays.stream(zAcc).average().orElse(0);
        double[] detrended = Arrays.stream(zAcc).map(v -> v - mean).toArray();

        // Tính FFT
        DoubleFFT_1D fft = new DoubleFFT_1D(n);
        double[] fftData = new double[n * 2];
        System.arraycopy(detrended, 0, fftData, 0, n);
        fft.realForwardFull(fftData);

        double[] amp = new double[n / 2];
        double[] freq = new double[n / 2];
        for (int i = 0; i < n / 2; i++) {
            amp[i] = Math.sqrt(Math.pow(fftData[2 * i], 2) + Math.pow(fftData[2 * i + 1], 2)) / n * 2;
            freq[i] = i * 200.0 / n;
        }
        return Map.of("time", zAcc, "amp", amp, "freq", freq);
    }
}
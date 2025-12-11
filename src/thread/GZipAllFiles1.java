package thread;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class GZipAllFiles1 {

    public static void main(String[] args) throws InterruptedException, IOException {

        // 1단계: 50개 파일 생성 (프로젝트 루트에)
        System.out.println("=== 테스트 파일 생성 ===");
        int numFiles = 50;
        String[] files = new String[numFiles];
        
        int maxFileSize = 1024 * 1024; // 1MB

        for (int i = 0; i < numFiles; i++) {
            String filename = "randomfile_" + (i + 1) + ".dat";
            files[i] = filename;
            int size = (int) (Math.random() * maxFileSize) + 1;
            createRandomFile(filename, size);
            
            if ((i + 1) % 10 == 0) {
                System.out.println("  [" + (i + 1) + "/50] 파일 생성 완료");
            }
        }
        System.out.println("✓ 50개 파일 생성 완료\n");

        // 2단계: Thread 개수 배열
        int[] THREAD_COUNTS = {1, 2, 4, 8, 16};
        double[] elapsedTimes = new double[THREAD_COUNTS.length];

        System.out.println("=== Thread 개수별 성능 측정 ===\n");
        System.out.println("Thread Count | Elapsed Time(ms)");
        System.out.println("─────────────────────────────────");

        // 3단계: 각 THREAD_COUNT별로 반복
        for (int idx = 0; idx < THREAD_COUNTS.length; idx++) {
            int THREAD_COUNT = THREAD_COUNTS[idx];
            
            // 이전 .gz 파일 삭제
            cleanupGzFiles();

            long startTime = System.nanoTime();

            ExecutorService pool = Executors.newFixedThreadPool(THREAD_COUNT);

            for (int i = 0; i < numFiles; i++) {
                File f = new File(files[i]);
                if (f.exists() && !f.isDirectory()) {
                    Runnable task = new GZipRunnable(f);
                    pool.submit(task);
                }
            }

            pool.shutdown();
            pool.awaitTermination(100, TimeUnit.SECONDS);

            long elapsedTime = System.nanoTime() - startTime;
            double elapsedTimeMs = elapsedTime / 1_000_000.0;
            elapsedTimes[idx] = elapsedTimeMs;

            System.out.printf("      %2d      | %15.2f\n", THREAD_COUNT, elapsedTimeMs);
        }

        System.out.println("\n테스트 완료!");
        
        // 4단계: 그래프 출력
        System.out.println("\n" + "=".repeat(60));
        System.out.println("처리 시간 그래프 (Thread 개수별)");
        System.out.println("=".repeat(60) + "\n");
        
        printTimeGraph(THREAD_COUNTS, elapsedTimes);
        
        // 5단계: Speedup 그래프 출력
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Speedup 그래프 (성능 향상도)");
        System.out.println("=".repeat(60) + "\n");
        
        printSpeedupGraph(THREAD_COUNTS, elapsedTimes);
        
        // 6단계: 분석
        printAnalysis(THREAD_COUNTS, elapsedTimes);
        
        // 파일 삭제
        for (int i = 0; i < numFiles; i++) {
            File file = new File(files[i]);
            file.delete();
            
            File gzFile = new File(files[i] + ".gz");
            if (gzFile.exists()) {
                gzFile.delete();
            }
        }
    }

    // 처리 시간 그래프 출력
    private static void printTimeGraph(int[] threadCounts, double[] times) {
        // 최댓값 찾기
        double maxTime = 0;
        for (double t : times) {
            if (t > maxTime) maxTime = t;
        }
        
        int graphWidth = 50;
        
        for (int i = 0; i < threadCounts.length; i++) {
            double ratio = times[i] / maxTime;
            int barLength = (int) (ratio * graphWidth);
            
            System.out.print("T" + threadCounts[i] + ": ");
            for (int j = 0; j < barLength; j++) {
                System.out.print("█");
            }
            System.out.printf(" %.0f ms\n", times[i]);
        }
    }
    
    // Speedup 그래프 출력
    private static void printSpeedupGraph(int[] threadCounts, double[] times) {
        double baseTime = times[0];  // 1 Thread의 시간
        
        for (int i = 0; i < threadCounts.length; i++) {
            double speedup = baseTime / times[i];
            int barLength = (int) (speedup * 12);
            
            System.out.print("T" + threadCounts[i] + ": ");
            for (int j = 0; j < barLength; j++) {
                System.out.print("▓");
            }
            System.out.printf(" %.2fx\n", speedup);
        }
    }
    
    // 분석 정보 출력
    private static void printAnalysis(int[] threadCounts, double[] times) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("상세 분석");
        System.out.println("=".repeat(60) + "\n");
        
        double baseTime = times[0];
        double minTime = times[0];
        int minIdx = 0;
        
        for (int i = 1; i < times.length; i++) {
            if (times[i] < minTime) {
                minTime = times[i];
                minIdx = i;
            }
        }
        
        double maxSpeedup = baseTime / minTime;
        double timeReduction = (1 - minTime / baseTime) * 100;
        
        System.out.println("기준 (1 Thread): " + String.format("%.2f ms", baseTime));
        System.out.println("최적값 (T" + threadCounts[minIdx] + "): " + String.format("%.2f ms", minTime));
        System.out.println("최대 Speedup: " + String.format("%.2f배", maxSpeedup));
        System.out.println("시간 단축: " + String.format("%.1f%%", timeReduction));
        System.out.println();
        
        System.out.println("Thread별 Speedup:");
        for (int i = 0; i < threadCounts.length; i++) {
            double speedup = baseTime / times[i];
            System.out.printf("  T%2d: %.2f배\n", threadCounts[i], speedup);
        }
    }

    // 랜덤 파일 생성
    private static void createRandomFile(String filename, int size) throws IOException {
        Random rand = new Random();
        try (FileOutputStream fos = new FileOutputStream(filename)) {
            byte[] buffer = new byte[1024];
            int written = 0;
            while (written < size) {
                rand.nextBytes(buffer);
                int toWrite = Math.min(buffer.length, size - written);
                fos.write(buffer, 0, toWrite);
                written += toWrite;
            }
        }
    }

    // .gz 파일 삭제
    private static void cleanupGzFiles() {
        for (int i = 1; i <= 50; i++) {
            String filename = "randomfile_" + i + ".dat.gz";
            File file = new File(filename);
            if (file.exists()) {
                file.delete();
            }
        }
    }
}
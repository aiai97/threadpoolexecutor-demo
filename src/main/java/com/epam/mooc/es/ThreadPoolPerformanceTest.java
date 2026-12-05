package com.epam.mooc.es;


import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.lang.management.ManagementFactory;

public class ThreadPoolPerformanceTest {

    public static void main(String[] args) throws Exception {

        int totalTasks = 1000;

        ExecutorService executor = new ThreadPoolExecutor(
                50, // core pool size
                200, // max pool size
                60, TimeUnit.MILLISECONDS, // keep alive
                new LinkedBlockingQueue<Runnable>(500), // queue
                new ThreadPoolExecutor.CallerRunsPolicy()); // handler

//        ThreadPoolExecutor executor = new ThreadPoolExecutor(
//                8,                          // Core threads
//                16,                         // Maximum threads
//                60,
//                TimeUnit.SECONDS,
//                new ArrayBlockingQueue<>(200),
////                new ThreadPoolExecutor.AbortPolicy()
//                new ThreadPoolExecutor.CallerRunsPolicy()
//        );

        AtomicInteger completedTasks = new AtomicInteger(0);
        AtomicInteger rejectedTasks = new AtomicInteger(0);
        AtomicInteger maxQueueSize = new AtomicInteger(0);

        CountDownLatch latch = new CountDownLatch(totalTasks);

        // Sample queue size every 10ms
        ScheduledExecutorService sampler =
                Executors.newSingleThreadScheduledExecutor();

        sampler.scheduleAtFixedRate(() -> {
            int size = ((ThreadPoolExecutor) executor).getQueue().size();
            maxQueueSize.accumulateAndGet(size, Math::max);
        }, 0, 10, TimeUnit.MILLISECONDS);

        com.sun.management.OperatingSystemMXBean osBean =
                (com.sun.management.OperatingSystemMXBean)
                        ManagementFactory.getOperatingSystemMXBean();

        long cpuStart = osBean.getProcessCpuTime();
        long startTime = System.nanoTime();

        // Submit tasks
        for (int i = 0; i < totalTasks; i++) {

            try {
                executor.execute(() -> {
                    try {
                        // Simulate a 100ms task
                        Thread.sleep(100);

                        completedTasks.incrementAndGet();

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();

                    } finally {
                        latch.countDown();
                    }
                });

            } catch (RejectedExecutionException e) {
                rejectedTasks.incrementAndGet();
                latch.countDown();
            }
        }

        // Wait until all accepted tasks finish
        latch.await();

        long endTime = System.nanoTime();
        long cpuEnd = osBean.getProcessCpuTime();

        sampler.shutdownNow();
        executor.shutdown();

        double totalSeconds =
                (endTime - startTime) / 1_000_000_000.0;

        double throughput =
                completedTasks.get() / totalSeconds;

        double cpuUsage =
                (cpuEnd - cpuStart) * 100.0
                        / (endTime - startTime)
                        / Runtime.getRuntime().availableProcessors();

        System.out.println("\n========== Performance Results ==========");

        System.out.printf("Total Processing Time: %.2f ms%n",
                totalSeconds * 1000);

        System.out.printf("Throughput: %.2f tasks/sec%n",
                throughput);

        System.out.println("Max Queue Size: " + maxQueueSize.get());

        System.out.println("Completed Tasks: " + completedTasks.get());

        System.out.println("Rejected Tasks: " + rejectedTasks.get());

        System.out.printf("Process CPU Usage: %.2f%%%n", cpuUsage * 100);

        System.out.println("==========================================");
        // case 1 cpu intensive
        //========== Performance Results ==========
        //Total Processing Time: 1434.65 ms
        //Throughput: 150.56 tasks/sec
        //Max Queue Size: 200
        //Completed Tasks: 216
        //Rejected Tasks: 784
        //Process CPU Usage: 46.87%
        //==========================================
//        callers run
//        Total Processing Time: 6128.95 ms
//        Throughput: 163.16 tasks/sec
//        Max Queue Size: 200
//        Completed Tasks: 1000
//        Rejected Tasks: 0
//        Process CPU Usage: 29.58%
        // case 2 io intensive-> max pool size: 100
        //========== Performance Results ==========
        //Total Processing Time: 1038.72 ms
        //Throughput: 962.72 tasks/sec
        //Max Queue Size: 500
        //Completed Tasks: 1000
        //Rejected Tasks: 0
        //Process CPU Usage: 57.99%
        //==========================================
        // case 3 io intensive-> max pool size: 200
//        ExecutorService executor = new ThreadPoolExecutor(
//                50, // core pool size
//                200, // max pool size
//                60, TimeUnit.MILLISECONDS, // keep alive
//                new LinkedBlockingQueue<Runnable>(500), // queue
//                new ThreadPoolExecutor.CallerRunsPolicy()); // handler
//
//========== Performance Results ==========
//        Total Processing Time: 534.25 ms
//        Throughput: 1871.78 tasks/sec
//        Max Queue Size: 500
//        Completed Tasks: 1000
//        Rejected Tasks: 0
//        Process CPU Usage: 96.27%
//                ==========================================
    }
}

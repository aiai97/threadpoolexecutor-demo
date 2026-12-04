package com.epam.mooc.es;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ThreadPoolExecutorDemo {

    static class ProcessRquest implements Runnable {

        private final int id;

        public ProcessRquest(int id) {
            this.id = id;
        }

        @Override
        public void run() {
            long threadId = Thread.currentThread().getId();
            
            System.out.println("Start processing request " + id + " by thread " + threadId);
            try {
                Thread.sleep(100);
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }
            System.out.println("Finish processing request " + id + " by thread " + threadId);
        }
    }

    public static void main(String[] args) {
               
//        ExecutorService executor = new ThreadPoolExecutor(
//                8, // core pool size
//                10, // max pool size
//                100L, TimeUnit.MILLISECONDS, // keep alive
//                new LinkedBlockingQueue<Runnable>(30), // queue
//                new ThreadPoolExecutor.CallerRunsPolicy()); // handler

        ExecutorService executor = new ThreadPoolExecutor(
                50, // core pool size
                100, // max pool size
                60, TimeUnit.MILLISECONDS, // keep alive
                new LinkedBlockingQueue<Runnable>(500), // queue
                new ThreadPoolExecutor.CallerRunsPolicy()); // handler

        System.out.println("Main thread id " + Thread.currentThread().getId());
        System.out.println("Start processing requests" );
        System.out.println("---------------------------------------------------");
        long startTime = System.nanoTime();
        for (int i = 0; i < 100; i++) {
            executor.submit(new ProcessRquest(i));
        }

        long endTime = System.nanoTime();

        System.out.println("Done submitting requests");

        long duration = endTime - startTime;
        System.out.println("Time taken to submit requests: " + duration + " nanoseconds");
        // case 1: Time taken to submit requests: 616098916 nanoseconds
        //          5, // core pool size
        //                10, // max pool size
        //                100L, TimeUnit.MILLISECONDS, // keep alive
        //                new LinkedBlockingQueue<Runnable>(30), // queue
        // case 2:  Time taken to submit requests: 616054542 nanoseconds
        //  8， // core pool size
        // case 3: IO intensive, Time taken to submit requests: 4666166 nanoseconds
        //         ExecutorService executor = new ThreadPoolExecutor(
        //                50, // core pool size
        //                100, // max pool size
        //                60, TimeUnit.MILLISECONDS, // keep alive
        //                new LinkedBlockingQueue<Runnable>(500), // queue
        //                new ThreadPoolExecutor.CallerRunsPolicy()); // handler
        executor.shutdown();
      
    }

}

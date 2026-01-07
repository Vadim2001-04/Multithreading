package com.example.multithreading;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public class CustomThreadFactory implements ThreadFactory {
    private final String poolName;
    private final AtomicInteger threadNumber = new AtomicInteger(1);

    public CustomThreadFactory(String poolName) {
        this.poolName = poolName;
    }

    @Override
    public Thread newThread(Runnable r) {
        Thread thread = new Thread(r, poolName + "-thread-" + threadNumber.getAndIncrement());
        thread.setDaemon(true); // Демон-потоки
        thread.setPriority(Thread.NORM_PRIORITY);
        return thread;
    }
}
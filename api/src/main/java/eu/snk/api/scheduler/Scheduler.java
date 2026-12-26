/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.scheduler;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Runs tasks outside of the main thread, on Spigot and on BungeeCord.
 *
 * <p>The errors of the tasks are logged: without that, the thread pools would hide them.
 */
public abstract class Scheduler implements Runnable {
    private static final Logger LOGGER = Logger.getLogger(Scheduler.class.getSimpleName());

    private static final ScheduledExecutorService scheduledExecutor =
            Executors.newScheduledThreadPool(Runtime.getRuntime().availableProcessors());

    private static final ExecutorService executor = Executors.newCachedThreadPool();

    /**
     * Run a task on another thread.
     *
     * @param task task to run
     */
    public static void runTask(Runnable task) {
        executor.execute(logErrors(task));
    }

    /**
     * Compute a value on another thread.
     *
     * @param supplier computes the value
     * @param <T> type of the value
     * @return the future value, failed if the supplier throws an exception
     */
    public static <T> CompletableFuture<T> supply(Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(supplier, executor);
    }

    /**
     * Stop accepting new tasks. The tasks already started finish normally.
     */
    public static void cancelTasks() {
        executor.shutdown();
        scheduledExecutor.shutdown();
    }

    /**
     * Run this task once, after a delay.
     *
     * @param delay time to wait
     * @param timeUnit unit of the delay
     * @return the scheduled task, which can be cancelled
     */
    public ScheduledFuture<?> scheduleAsyncDelayedTask(long delay, TimeUnit timeUnit) {
        return scheduledExecutor.schedule(logErrors(this), delay, timeUnit);
    }

    /**
     * Run this task again and again.
     *
     * @param start time to wait before the first run
     * @param period time between two runs
     * @param timeUnit unit of the two durations
     * @return the scheduled task, which can be cancelled
     */
    public ScheduledFuture<?> scheduleAsyncRepeatingTask(long start, long period, TimeUnit timeUnit) {
        return scheduledExecutor.scheduleAtFixedRate(logErrors(this), start, period, timeUnit);
    }

    /**
     * Run this task on another thread.
     */
    public void runTask() {
        Scheduler.runTask(this);
    }

    private static Runnable logErrors(Runnable task) {
        return () -> {
            try {
                task.run();
            } catch (RuntimeException e) {
                LOGGER.log(Level.SEVERE, "Error in an asynchronous task", e);
            }
        };
    }
}

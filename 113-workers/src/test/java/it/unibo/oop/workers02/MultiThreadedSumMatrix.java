package it.unibo.oop.workers02;

import java.util.ArrayList;
import java.util.List;

/**
 * Classic implementation.
 * 
 */
public class MultiThreadedSumMatrix implements SumMatrix {
    private final int nThread;

    /**
     * this is the summary. 
     * 
     * @param nThread
     *          no. of thread used for the sum.
     */
    public MultiThreadedSumMatrix(final int nThread) {
        super();
        if (nThread < 1) {
            throw new IllegalArgumentException();
        }
        this.nThread = nThread;
    }

    /**
     * the method do the sum of each element of the matrix.
     * 
     * @see it.unibo.oop.workers02.SumMatrix#sum(double[][])
     */
    @Override
    public double sum(final double[][] matrix) {
        final int size = matrix.length % nThread + matrix.length / nThread;
        final List<Worker> workers = new ArrayList<>(nThread);

        for (int start = 0; start < matrix.length; start += size) {
            final Worker worker = new Worker(matrix, start, size);
            workers.add(worker);
        }

        for (final Worker worker : workers) {
            worker.start();
        }

        double sum = 0;
        for (final Worker worker : workers) {
            try {
                worker.join();
                sum += worker.getResult();
            } catch (final InterruptedException e) {
                throw new IllegalStateException(e);
            }
        }

        return sum;
    }

    private static final class Worker implements Runnable {
        private final double[][] matrix;
        private final int startPos;
        private final int nElem;
        private final Thread thread;
        private double res;

        private Worker(final double[][] matrix, final int startPos, final int nElem) {
            this.matrix = matrix;
            this.startPos = startPos;
            this.nElem = nElem;
            this.thread = new Thread(this);
        }

        void start() {
            thread.start();
        }

        void join() throws InterruptedException {
            thread.join();
        }

        @Override
        public synchronized void run() {
            for (int i = startPos; i < matrix.length && i < startPos + nElem; i++) {
                for (final double ds : this.matrix[i]) {
                    this.res += ds;
                }
            }
        }

        /**
         * Returns the result of summing up the integers within the list.
         *
         * @return the sum of every element in the array
         */
        synchronized double getResult() {
            return this.res;
        }

    }
}

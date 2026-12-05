package algorithms.sort;

public class binary_insertion_sort {

    public static long basicOpCount = 0;
    public double durationInMillis = 0;

    public void sort(int[] A) {
        long startTime = System.nanoTime();
        basicOpCount = 0;

        // start at second number since one number alone is basically already sorted
        for (int i = 1; i < A.length; i++) {
            int val = A[i]; // the number we're putting in the right spot

            // binary search the sorted part for where val begins
            int left = 0;
            int right = i - 1;
            while (left <= right) {
                int middle = (left + right) / 2;
                basicOpCount++;

                //checking which half that val will be in and eual numbers go to the right so they can stay in the same order
                if (val < A[middle]) {
                    right = middle - 1;
                } else {
                    left = middle + 1;
                }
            }
            // left is now the spot where val goes
            // now shift every bigger number one spot to the right to mae room
            for (int j = i - 1; j >= left; j--) {
                A[j + 1] = A[j];
            }
            A[left] = val; // put the number is the open spot
        }

        long endTime = System.nanoTime();
        this.durationInMillis = (endTime - startTime) / 1_000_000.00;
    }
}

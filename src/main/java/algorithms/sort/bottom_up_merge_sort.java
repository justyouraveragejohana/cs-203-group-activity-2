
package algorithms.sort;

public class bottom_up_merge_sort {

    public static long basicOpCount = 0;
    public double durationInMillis = 0;

    public void sort(int[] A) {
        long startTime = System.nanoTime();
        basicOpCount = 0;
        int n = A.length;
        int[] temp = new int[n]; // extra array to ise when merging

        // width is the size of the pieces being merged
        // using long so doubling it can't go past the int limit on huge arrays
        for (long width = 1; width < n; width = width * 2) {

            // go through the array merging each pair of pices that are next to each other
            for (long start = 0; start < n - width; start = start + 2 * width) {
                int left = (int) start;
                int mid = (int) (start + width - 1);                   // last spot of the left piece
                int right = (int) Math.min(start + 2 * width - 1, n - 1); // last spot of the right piece

                basicOpCount++;
                // checking if the left piece's biggest number is already smaller than the right piece's smallest
                if (A[mid] <= A[mid + 1]) {
                    continue; // if true then the two pieces are already in order and there's nothing to merge
                }

                merge(A, temp, left, mid, right);
            }
        }

        long endTime = System.nanoTime();
        this.durationInMillis = (endTime - startTime) / 1_000_000.0;
    }

    // merges the two sorted pieces into one
    private static void merge(int[] A, int[] temp, int left, int mid, int right) {
        int i = left;     // spot in the left piece
        int j = mid + 1;  // spot in the right piece
        int k = left;     // spot in temp

        // keep going when both pieces have numbers that weren't moved yet
        while (i <= mid && j <= right) {
            basicOpCount++;
            // whichever number is smaller goes next
            if (A[i] <= A[j]) {
                temp[k] = A[i];
                i++;
            } else {
                temp[k] = A[j];
                j++;
            }
            k++;
        }

        // one piece ran out so copy whatever is left in the other one
        while (i <= mid) {
            temp[k] = A[i];
            i++;
            k++;
        }
        while (j <= right) {
            temp[k] = A[j];
            j++;
            k++;
        }

        // copy the merged numbers back into A
        for (int x = left; x <= right; x++) {
            A[x] = temp[x];
        }
    }
}

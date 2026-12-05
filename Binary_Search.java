import java.util.Arrays;

public class BinarySearchSolutions {

    // 1. Minimum in rotated sorted array (distinct) - O(log n)
    static int findMin(int[] arr) {
        int lo = 0, hi = arr.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (arr[mid] > arr[hi]) lo = mid + 1;
            else hi = mid;
        }
        return arr[lo];
    }

    // 2. Number of rotations = index of the minimum - O(log n)
    static int countRotations(int[] arr) {
        int lo = 0, hi = arr.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (arr[mid] > arr[hi]) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    // 3. Search in rotated sorted array with duplicates - O(log n) avg, O(n) worst
    static boolean searchRotatedDup(int[] arr, int target) {
        int lo = 0, hi = arr.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (arr[mid] == target) return true;
            if (arr[lo] == arr[mid] && arr[mid] == arr[hi]) {   // can't tell which half is sorted
                lo++;
                hi--;
            } else if (arr[lo] <= arr[mid]) {                   // left half sorted
                if (arr[lo] <= target && target < arr[mid]) hi = mid - 1;
                else lo = mid + 1;
            } else {                                            // right half sorted
                if (arr[mid] < target && target <= arr[hi]) lo = mid + 1;
                else hi = mid - 1;
            }
        }
        return false;
    }

    // 4. Single element in sorted array of pairs - O(log n)
    static int singleNonDuplicate(int[] arr) {
        int lo = 0, hi = arr.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (mid % 2 == 1) mid--;                            // force mid to an even index
            if (arr[mid] == arr[mid + 1]) lo = mid + 2;         // pairs intact on the left
            else hi = mid;                                      // single is at mid or to its left
        }
        return arr[lo];
    }

    // 5. Integer square root - O(log n)
    static long intSqrt(long n) {
        long lo = 0, hi = n, ans = 0;
        while (lo <= hi) {
            long mid = lo + (hi - lo) / 2;
            if (mid * mid <= n) {                               // fine for n up to ~9e18 only if mid <= 3e9
                ans = mid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return ans;
    }

    // 6. Koko eating bananas - O(n log max(piles))
    static int minEatingSpeed(int[] piles, int h) {
        int lo = 1, hi = Arrays.stream(piles).max().getAsInt();
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            long hours = 0;
            for (int p : piles) hours += (p + mid - 1) / mid;
            if (hours <= h) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    // 7. Allocate books - O(n log(sum(pages)))
    static int allocateBooks(int[] pages, int m) {
        if (m > pages.length) return -1;
        int lo = Arrays.stream(pages).max().getAsInt();
        int hi = Arrays.stream(pages).sum();
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (studentsNeeded(pages, mid) <= m) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    private static int studentsNeeded(int[] pages, int limit) {
        int count = 1, cur = 0;
        for (int p : pages) {
            if (cur + p > limit) {
                count++;
                cur = p;
            } else {
                cur += p;
            }
        }
        return count;
    }

    // 8. Median of two sorted arrays - O(log(min(n, m)))
    static double findMedianSorted(int[] a, int[] b) {
        if (a.length > b.length) return findMedianSorted(b, a);
        int n = a.length, m = b.length;
        int half = (n + m + 1) / 2;
        int lo = 0, hi = n;
        while (lo <= hi) {
            int i = lo + (hi - lo) / 2;                         // elements taken from a
            int j = half - i;                                   // elements taken from b
            int aLeft = i > 0 ? a[i - 1] : Integer.MIN_VALUE;
            int aRight = i < n ? a[i] : Integer.MAX_VALUE;
            int bLeft = j > 0 ? b[j - 1] : Integer.MIN_VALUE;
            int bRight = j < m ? b[j] : Integer.MAX_VALUE;
            if (aLeft <= bRight && bLeft <= aRight) {
                if ((n + m) % 2 == 1) return Math.max(aLeft, bLeft);
                return (Math.max(aLeft, bLeft) + (double) Math.min(aRight, bRight)) / 2.0;
            }
            if (aLeft > bRight) hi = i - 1;
            else lo = i + 1;
        }
        throw new IllegalArgumentException("input arrays must be sorted");
    }

    // 9. Search in a fully sorted 2D matrix - O(log(r*c))
    static boolean searchMatrix(int[][] matrix, int target) {
        if (matrix.length == 0 || matrix[0].length == 0) return false;
        int rows = matrix.length, cols = matrix[0].length;
        int lo = 0, hi = rows * cols - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            int val = matrix[mid / cols][mid % cols];
            if (val == target) return true;
            if (val < target) lo = mid + 1;
            else hi = mid - 1;
        }
        return false;
    }

    // 10. Median of row-wise sorted matrix - O(r * log(c) * log(max - min))
    static int matrixMedian(int[][] matrix) {
        int rows = matrix.length, cols = matrix[0].length;
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        for (int[] row : matrix) {
            lo = Math.min(lo, row[0]);
            hi = Math.max(hi, row[cols - 1]);
        }
        int need = (rows * cols + 1) / 2;                       // position of median (odd total)
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            int count = 0;
            for (int[] row : matrix) count += upperBound(row, mid);
            if (count < need) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    // number of elements <= x in a sorted row
    private static int upperBound(int[] row, int x) {
        int lo = 0, hi = row.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (row[mid] <= x) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError("FAILED: " + name);
    }

    public static void main(String[] args) {
        check(findMin(new int[]{4, 5, 6, 7, 0, 1, 2}) == 0, "1");
        check(countRotations(new int[]{4, 5, 6, 7, 0, 1, 2}) == 4, "2");
        check(countRotations(new int[]{1, 2, 3}) == 0, "2 no rotation");
        check(searchRotatedDup(new int[]{2, 5, 6, 0, 0, 1, 2}, 0), "3 true");
        check(!searchRotatedDup(new int[]{2, 5, 6, 0, 0, 1, 2}, 3), "3 false");
        check(singleNonDuplicate(new int[]{1, 1, 2, 3, 3, 4, 4}) == 2, "4");
        check(singleNonDuplicate(new int[]{1, 2, 2}) == 1, "4 first");
        check(singleNonDuplicate(new int[]{1, 1, 2}) == 2, "4 last");
        check(intSqrt(16) == 4 && intSqrt(17) == 4 && intSqrt(0) == 0, "5");
        check(minEatingSpeed(new int[]{3, 6, 7, 11}, 8) == 4, "6");
        check(allocateBooks(new int[]{12, 34, 67, 90}, 2) == 113, "7");
        check(allocateBooks(new int[]{12, 34}, 3) == -1, "7 impossible");
        check(findMedianSorted(new int[]{1, 3}, new int[]{2}) == 2.0, "8");
        check(findMedianSorted(new int[]{1, 2}, new int[]{3, 4}) == 2.5, "8 even");
        check(findMedianSorted(new int[]{}, new int[]{5}) == 5.0, "8 empty");
        int[][] m9 = {{1, 3, 5}, {7, 9, 11}, {13, 15, 17}};
        check(searchMatrix(m9, 9), "9 true");
        check(!searchMatrix(m9, 8), "9 false");
        check(matrixMedian(new int[][]{{1, 3, 5}, {2, 6, 9}, {3, 6, 9}}) == 5, "10");
        System.out.println("All tests passed");
    }
}
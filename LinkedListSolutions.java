import java.util.*;

public class LinkedListSolutions {

    // ---------- Node types ----------
    static class ListNode {
        int val;
        ListNode next;
        ListNode(int val) { this.val = val; }
    }

    static class FlatNode {
        int val;
        FlatNode next, bottom;
        FlatNode(int val) { this.val = val; }
    }

    static class RandomNode {
        int val;
        RandomNode next, random;
        RandomNode(int val) { this.val = val; }
    }

    // 1. Reverse in groups of K (remaining < K also reversed) - O(n) time, O(1) space
    static ListNode reverseKGroup(ListNode head, int k) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode prevTail = dummy, curr = head;
        while (curr != null) {
            ListNode groupHead = curr, prev = null;
            int count = 0;
            while (curr != null && count < k) {
                ListNode nxt = curr.next;
                curr.next = prev;
                prev = curr;
                curr = nxt;
                count++;
            }
            prevTail.next = prev;          // reversed group head
            groupHead.next = curr;         // old head is now the group's tail
            prevTail = groupHead;
        }
        return dummy.next;
    }

    // 2. Detect and remove loop (Floyd) - O(n) time, O(1) space
    static ListNode detectAndRemoveLoop(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {
                slow = head;
                if (slow == fast) {                       // loop starts at head
                    while (fast.next != slow) fast = fast.next;
                } else {
                    while (slow.next != fast.next) {      // stop one node before loop start
                        slow = slow.next;
                        fast = fast.next;
                    }
                }
                fast.next = null;
                break;
            }
        }
        return head;
    }

    // 3. Intersection of two lists (pointer switching) - O(n + m) time, O(1) space
    static ListNode getIntersection(ListNode h1, ListNode h2) {
        ListNode a = h1, b = h2;
        while (a != b) {
            a = (a == null) ? h2 : a.next;
            b = (b == null) ? h1 : b.next;
        }
        return a;                                         // shared node, or null
    }

    // 4. Flatten multilevel list into one sorted bottom-linked list
    //    O(total nodes * number of columns) time
    static FlatNode flatten(FlatNode head) {
        if (head == null || head.next == null) return head;
        head.next = flatten(head.next);
        return mergeBottom(head, head.next);
    }

    private static FlatNode mergeBottom(FlatNode a, FlatNode b) {
        FlatNode dummy = new FlatNode(0), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.bottom = a; a = a.bottom; }
            else { tail.bottom = b; b = b.bottom; }
            tail = tail.bottom;
            tail.next = null;
        }
        tail.bottom = (a != null) ? a : b;
        return dummy.bottom;
    }

    // 5. Rotate right by K - O(n) time, O(1) space
    static ListNode rotateRight(ListNode head, int k) {
        if (head == null || head.next == null || k == 0) return head;
        int len = 1;
        ListNode tail = head;
        while (tail.next != null) { tail = tail.next; len++; }
        k %= len;
        if (k == 0) return head;
        tail.next = head;                                 // make it circular
        ListNode newTail = head;
        for (int i = 0; i < len - k - 1; i++) newTail = newTail.next;
        ListNode newHead = newTail.next;
        newTail.next = null;
        return newHead;
    }

    // 6. Merge K sorted lists (min-heap) - O(N log K) time
    static ListNode mergeKLists(ListNode[] lists) {
        PriorityQueue<ListNode> pq = new PriorityQueue<>(Comparator.comparingInt(n -> n.val));
        for (ListNode l : lists) if (l != null) pq.add(l);
        ListNode dummy = new ListNode(0), tail = dummy;
        while (!pq.isEmpty()) {
            ListNode node = pq.poll();
            tail.next = node;
            tail = node;
            if (node.next != null) pq.add(node.next);
        }
        return dummy.next;
    }

    // 7. Zigzag reorder L0 -> Ln -> L1 -> Ln-1 ... - O(n) time, O(1) space
    static void reorderList(ListNode head) {
        if (head == null || head.next == null) return;
        ListNode slow = head, fast = head;
        while (fast.next != null && fast.next.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        ListNode second = reverse(slow.next);
        slow.next = null;
        ListNode first = head;
        while (second != null) {
            ListNode n1 = first.next, n2 = second.next;
            first.next = second;
            second.next = n1;
            first = n1;
            second = n2;
        }
    }

    private static ListNode reverse(ListNode head) {
        ListNode prev = null;
        while (head != null) {
            ListNode nxt = head.next;
            head.next = prev;
            prev = head;
            head = nxt;
        }
        return prev;
    }

    // 8. Merge sort on a linked list - O(n log n) time
    static ListNode sortList(ListNode head) {
        if (head == null || head.next == null) return head;
        ListNode slow = head, fast = head.next;           // slow ends at the left half's tail
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        ListNode right = slow.next;
        slow.next = null;
        return mergeTwo(sortList(head), sortList(right));
    }

    private static ListNode mergeTwo(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.next = a; a = a.next; }
            else { tail.next = b; b = b.next; }
            tail = tail.next;
        }
        tail.next = (a != null) ? a : b;
        return dummy.next;
    }

    // 9. Deep copy with random pointers (interleaving) - O(n) time, O(1) extra space
    static RandomNode cloneWithRandom(RandomNode head) {
        if (head == null) return null;
        for (RandomNode c = head; c != null; c = c.next.next) {   // 1) insert copy after each node
            RandomNode copy = new RandomNode(c.val);
            copy.next = c.next;
            c.next = copy;
        }
        for (RandomNode c = head; c != null; c = c.next.next) {   // 2) set copy.random
            c.next.random = (c.random != null) ? c.random.next : null;
        }
        RandomNode newHead = head.next;                            // 3) split the two lists
        for (RandomNode c = head; c != null; c = c.next) {
            RandomNode copy = c.next;
            c.next = copy.next;
            copy.next = (copy.next != null) ? copy.next.next : null;
        }
        return newHead;
    }

    // 10. LRU Cache: HashMap + doubly linked list, O(1) get/put
    static class LRUCache {
        private static class Node {
            int key, value;
            Node prev, next;
            Node(int key, int value) { this.key = key; this.value = value; }
        }

        private final int capacity;
        private final Map<Integer, Node> map = new HashMap<>();
        private final Node head = new Node(0, 0), tail = new Node(0, 0);   // sentinels

        LRUCache(int capacity) {
            this.capacity = capacity;
            head.next = tail;
            tail.prev = head;
        }

        int get(int key) {
            Node node = map.get(key);
            if (node == null) return -1;
            remove(node);
            addToFront(node);                                // most recently used
            return node.value;
        }

        void put(int key, int value) {
            Node node = map.get(key);
            if (node != null) {
                node.value = value;
                remove(node);
                addToFront(node);
                return;
            }
            if (map.size() == capacity) {
                Node lru = tail.prev;                        // least recently used
                remove(lru);
                map.remove(lru.key);
            }
            node = new Node(key, value);
            map.put(key, node);
            addToFront(node);
        }

        private void remove(Node n) {
            n.prev.next = n.next;
            n.next.prev = n.prev;
        }

        private void addToFront(Node n) {
            n.next = head.next;
            n.prev = head;
            head.next.prev = n;
            head.next = n;
        }
    }

    // ---------- Helpers for tests ----------
    static ListNode build(int... vals) {
        ListNode dummy = new ListNode(0), tail = dummy;
        for (int v : vals) { tail.next = new ListNode(v); tail = tail.next; }
        return dummy.next;
    }

    static String str(ListNode head) {
        StringBuilder sb = new StringBuilder("[");
        int guard = 0;
        for (ListNode c = head; c != null && guard++ < 100; c = c.next) {
            if (c != head) sb.append(", ");
            sb.append(c.val);
        }
        return sb.append("]").toString();
    }

    static String strBottom(FlatNode head) {
        StringBuilder sb = new StringBuilder("[");
        for (FlatNode c = head; c != null; c = c.bottom) {
            if (c != head) sb.append(", ");
            sb.append(c.val);
        }
        return sb.append("]").toString();
    }

    static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError("FAILED: " + name);
    }

    public static void main(String[] args) {
        // 1
        check(str(reverseKGroup(build(1, 2, 3, 4, 5, 6), 3)).equals("[3, 2, 1, 6, 5, 4]"), "1");
        check(str(reverseKGroup(build(1, 2, 3, 4, 5), 3)).equals("[3, 2, 1, 5, 4]"), "1 remainder");
        check(str(reverseKGroup(build(1, 2, 3), 1)).equals("[1, 2, 3]"), "1 k=1");

        // 2
        ListNode loop = build(1, 2, 3, 4, 5);
        ListNode three = loop.next.next, five = three.next.next;
        five.next = three;
        check(str(detectAndRemoveLoop(loop)).equals("[1, 2, 3, 4, 5]"), "2");
        ListNode loopAtHead = build(1, 2, 3);
        loopAtHead.next.next.next = loopAtHead;
        check(str(detectAndRemoveLoop(loopAtHead)).equals("[1, 2, 3]"), "2 loop at head");
        check(str(detectAndRemoveLoop(build(1, 2, 3))).equals("[1, 2, 3]"), "2 no loop");

        // 3
        ListNode shared = build(40, 50);
        ListNode l1 = build(10, 20, 30), l2 = build(15, 25);
        l1.next.next.next = shared;
        l2.next.next = shared;
        check(getIntersection(l1, l2) == shared && getIntersection(l1, l2).val == 40, "3");
        check(getIntersection(build(1, 2), build(3, 4)) == null, "3 none");

        // 4
        int[][] chains = {{5, 7, 8, 30}, {10, 20}, {19, 35}, {28, 40, 45}};
        FlatNode flatHead = null, flatTail = null;
        for (int[] ch : chains) {
            FlatNode top = new FlatNode(ch[0]), cur = top;
            for (int i = 1; i < ch.length; i++) { cur.bottom = new FlatNode(ch[i]); cur = cur.bottom; }
            if (flatHead == null) flatHead = top; else flatTail.next = top;
            flatTail = top;
        }
        check(strBottom(flatten(flatHead)).equals("[5, 7, 8, 10, 19, 20, 28, 30, 35, 40, 45]"), "4");

        // 5
        check(str(rotateRight(build(10, 20, 30, 40, 50), 2)).equals("[40, 50, 10, 20, 30]"), "5");
        check(str(rotateRight(build(1, 2, 3), 5)).equals("[2, 3, 1]"), "5 k > len");
        check(str(rotateRight(build(1, 2, 3), 3)).equals("[1, 2, 3]"), "5 k = len");

        // 6
        ListNode merged = mergeKLists(new ListNode[]{build(1, 4, 5), build(1, 3, 4), build(2, 6)});
        check(str(merged).equals("[1, 1, 2, 3, 4, 4, 5, 6]"), "6");
        check(mergeKLists(new ListNode[]{}) == null, "6 empty");

        // 7
        ListNode z = build(1, 2, 3, 4, 5);
        reorderList(z);
        check(str(z).equals("[1, 5, 2, 4, 3]"), "7 odd");
        ListNode z2 = build(1, 2, 3, 4);
        reorderList(z2);
        check(str(z2).equals("[1, 4, 2, 3]"), "7 even");

        // 8
        check(str(sortList(build(4, 2, 1, 3, 5))).equals("[1, 2, 3, 4, 5]"), "8");
        check(str(sortList(null)).equals("[]"), "8 empty");

        // 9
        RandomNode a = new RandomNode(1), b = new RandomNode(2), c = new RandomNode(3);
        a.next = b; b.next = c;
        a.random = c; b.random = a; c.random = b;
        RandomNode ca = cloneWithRandom(a), cb = ca.next, cc = cb.next;
        check(ca != a && cb != b && cc != c, "9 distinct nodes");
        check(ca.val == 1 && cb.val == 2 && cc.val == 3 && cc.next == null, "9 values");
        check(ca.random == cc && cb.random == ca && cc.random == cb, "9 random pointers");
        check(a.next == b && b.next == c && c.next == null && a.random == c, "9 original intact");

        // 10
        LRUCache cache = new LRUCache(2);
        cache.put(1, 10);
        cache.put(2, 20);
        check(cache.get(1) == 10, "10 get 1");
        cache.put(3, 30);
        check(cache.get(2) == -1, "10 evicted");
        check(cache.get(3) == 30, "10 get 3");

        System.out.println("All tests passed");
    }
}
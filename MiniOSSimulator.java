import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class MiniOSSimulator {

    static Scanner sc = new Scanner(System.in);

    // =========================================================
    //   MAIN - gets all input and calls the three parts
    // =========================================================
    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("   MINI OS SIMULATOR - FUE 2026");
        System.out.println("   Memory & Disk Management");
        System.out.println("========================================");

        // ---------- MEMORY INPUT ----------
        System.out.println("\n--- MEMORY MANAGEMENT SETUP ---");

        System.out.print("Enter number of frames: ");
        int numFrames = sc.nextInt();

        System.out.print("Enter page reference string length: ");
        int pageLen = sc.nextInt();

        int[] pages = new int[pageLen];
        System.out.print("Enter page reference string (space-separated): ");
        for (int i = 0; i < pageLen; i++) {
            pages[i] = sc.nextInt();
        }

        System.out.println("\nSelect Page Replacement Algorithm:");
        System.out.println("1. FIFO");
        System.out.println("2. LRU");
        System.out.println("3. Optimal");
        System.out.println("4. Second Chance");
        System.out.print("Enter choice (1-4): ");
        int memChoice = sc.nextInt();

        // ---------- DISK INPUT ----------
        System.out.println("\n--- DISK SCHEDULING SETUP ---");

        System.out.print("Enter initial head position: ");
        int headPosition = sc.nextInt();

        System.out.print("Enter disk size (max cylinder): ");
        int diskSize = sc.nextInt();

        System.out.print("Enter number of disk requests: ");
        int numRequests = sc.nextInt();

        int[] diskRequests = new int[numRequests];
        System.out.print("Enter disk request queue (space-separated): ");
        for (int i = 0; i < numRequests; i++) {
            diskRequests[i] = sc.nextInt();
        }

        System.out.print("Enter initial direction (0 = left, 1 = right): ");
        int direction = sc.nextInt();

        System.out.println("\nSelect Disk Scheduling Algorithm:");
        System.out.println("1. FCFS");
        System.out.println("2. SCAN");
        System.out.println("3. CSCAN");
        System.out.println("4. LOOK");
        System.out.println("5. CLOOK");
        System.out.print("Enter choice (1-5): ");
        int diskChoice = sc.nextInt();

        // ---------- RUN ALL THREE PARTS ----------
        System.out.println("\n========================================");
        System.out.println("   PART A: PAGE REPLACEMENT RESULTS");
        System.out.println("========================================");
        runMemory(pages, numFrames, memChoice);

        System.out.println("\n========================================");
        System.out.println("   PART B: DISK SCHEDULING RESULTS");
        System.out.println("========================================");
        runDisk(diskRequests, headPosition, diskSize, direction, diskChoice);

        System.out.println("\n========================================");
        System.out.println("   PART C: INTEGRATED SIMULATION");
        System.out.println("========================================");
        runIntegration(pages, numFrames, headPosition, diskSize, diskChoice, direction);
    }


    // =========================================================
    //   PART A - PAGE REPLACEMENT
    // =========================================================
    static void runMemory(int[] pages, int numFrames, int choice) {

        if (choice == 1) {
            fifo(pages, numFrames);
        } else if (choice == 2) {
            lru(pages, numFrames);
        } else if (choice == 3) {
            optimal(pages, numFrames);
        } else if (choice == 4) {
            secondChance(pages, numFrames);
        } else {
            System.out.println("Invalid choice.");
        }
    }

    // ----- FIFO -----
    static void fifo(int[] pages, int numFrames) {
        System.out.println("\n--- Algorithm: FIFO ---");
        System.out.printf("%-6s %-6s %-25s %-8s%n", "Step", "Page", "Frames", "Status");
        System.out.println("--------------------------------------------------");

        ArrayList<Integer> frames = new ArrayList<Integer>();
        int pageFaults = 0;

        for (int i = 0; i < pages.length; i++) {
            int currentPage = pages[i];
            String status;

            boolean found = false;
            for (int j = 0; j < frames.size(); j++) {
                if (frames.get(j) == currentPage) {
                    found = true;
                    break;
                }
            }

            if (found == false) {
                pageFaults++;
                status = "FAULT";
                if (frames.size() == numFrames) {
                    frames.remove(0); // remove the oldest page (first inserted)
                }
                frames.add(currentPage);
            } else {
                status = "HIT";
            }

            System.out.printf("%-6d %-6d %-25s %-8s%n", i + 1, currentPage, frames.toString(), status);
        }

        System.out.println("--------------------------------------------------");
        System.out.println("Total Page Faults : " + pageFaults);
        System.out.printf("Page Fault Rate   : %.2f%%%n", (pageFaults * 100.0) / pages.length);
    }

    // ----- LRU -----
    static void lru(int[] pages, int numFrames) {
        System.out.println("\n--- Algorithm: LRU ---");
        System.out.printf("%-6s %-6s %-25s %-8s%n", "Step", "Page", "Frames", "Status");
        System.out.println("--------------------------------------------------");

        ArrayList<Integer> frames = new ArrayList<Integer>();
        int[] lastUsedTime = new int[1000]; // stores the last step each page was used
        int pageFaults = 0;

        for (int i = 0; i < pages.length; i++) {
            int currentPage = pages[i];
            String status;

            boolean found = false;
            for (int j = 0; j < frames.size(); j++) {
                if (frames.get(j) == currentPage) {
                    found = true;
                    break;
                }
            }

            if (found == false) {
                pageFaults++;
                status = "FAULT";

                if (frames.size() == numFrames) {
                    // find the page that was used least recently
                    int lruPage = frames.get(0);
                    int lruTime = lastUsedTime[frames.get(0)];

                    for (int j = 1; j < frames.size(); j++) {
                        int page = frames.get(j);
                        if (lastUsedTime[page] < lruTime) {
                            lruTime = lastUsedTime[page];
                            lruPage = page;
                        }
                    }
                    frames.remove(Integer.valueOf(lruPage));
                }
                frames.add(currentPage);
            } else {
                status = "HIT";
            }

            lastUsedTime[currentPage] = i; // update last used time for this page
            System.out.printf("%-6d %-6d %-25s %-8s%n", i + 1, currentPage, frames.toString(), status);
        }

        System.out.println("--------------------------------------------------");
        System.out.println("Total Page Faults : " + pageFaults);
        System.out.printf("Page Fault Rate   : %.2f%%%n", (pageFaults * 100.0) / pages.length);
    }

    // ----- OPTIMAL -----
    static void optimal(int[] pages, int numFrames) {
        System.out.println("\n--- Algorithm: Optimal ---");
        System.out.printf("%-6s %-6s %-25s %-8s%n", "Step", "Page", "Frames", "Status");
        System.out.println("--------------------------------------------------");

        ArrayList<Integer> frames = new ArrayList<Integer>();
        int pageFaults = 0;

        for (int i = 0; i < pages.length; i++) {
            int currentPage = pages[i];
            String status;

            boolean found = false;
            for (int j = 0; j < frames.size(); j++) {
                if (frames.get(j) == currentPage) {
                    found = true;
                    break;
                }
            }

            if (found == false) {
                pageFaults++;
                status = "FAULT";

                if (frames.size() == numFrames) {
                    int victimPage = findOptimalVictim(frames, pages, i + 1);
                    frames.remove(Integer.valueOf(victimPage));
                }
                frames.add(currentPage);
            } else {
                status = "HIT";
            }

            System.out.printf("%-6d %-6d %-25s %-8s%n", i + 1, currentPage, frames.toString(), status);
        }

        System.out.println("--------------------------------------------------");
        System.out.println("Total Page Faults : " + pageFaults);
        System.out.printf("Page Fault Rate   : %.2f%%%n", (pageFaults * 100.0) / pages.length);
    }

    // helper: returns the page that will be used farthest in the future
    static int findOptimalVictim(ArrayList<Integer> frames, int[] pages, int fromIndex) {
        int victimPage = frames.get(0);
        int farthestUse = -1;

        for (int j = 0; j < frames.size(); j++) {
            int page = frames.get(j);
            int nextUse = Integer.MAX_VALUE; // assume it will never be used again

            for (int k = fromIndex; k < pages.length; k++) {
                if (pages[k] == page) {
                    nextUse = k;
                    break;
                }
            }

            if (nextUse > farthestUse) {
                farthestUse = nextUse;
                victimPage = page;
            }
        }

        return victimPage;
    }

    // ----- SECOND CHANCE -----
    static void secondChance(int[] pages, int numFrames) {
        System.out.println("\n--- Algorithm: Second Chance ---");
        System.out.printf("%-6s %-6s %-25s %-8s%n", "Step", "Page", "Frames", "Status");
        System.out.println("--------------------------------------------------");

        ArrayList<Integer> frames = new ArrayList<Integer>();
        boolean[] referenceBit = new boolean[1000]; // one reference bit per page number
        int pageFaults = 0;

        for (int i = 0; i < pages.length; i++) {
            int currentPage = pages[i];
            String status;

            boolean found = false;
            for (int j = 0; j < frames.size(); j++) {
                if (frames.get(j) == currentPage) {
                    found = true;
                    break;
                }
            }

            if (found == false) {
                pageFaults++;
                status = "FAULT";

                if (frames.size() == numFrames) {
                    // keep looping until we find a page whose reference bit is false
                    while (true) {
                        int candidate = frames.get(0);
                        if (referenceBit[candidate] == false) {
                            // evict this page - it had no second chance
                            frames.remove(0);
                            break;
                        } else {
                            // give it a second chance: clear its bit and move it to the back
                            referenceBit[candidate] = false;
                            frames.remove(0);
                            frames.add(candidate);
                        }
                    }
                }

                frames.add(currentPage);
                referenceBit[currentPage] = false;
            } else {
                // page was a hit: set its reference bit to true
                referenceBit[currentPage] = true;
                status = "HIT";
            }

            System.out.printf("%-6d %-6d %-25s %-8s%n", i + 1, currentPage, frames.toString(), status);
        }

        System.out.println("--------------------------------------------------");
        System.out.println("Total Page Faults : " + pageFaults);
        System.out.printf("Page Fault Rate   : %.2f%%%n", (pageFaults * 100.0) / pages.length);
    }


    // =========================================================
    //   PART B - DISK SCHEDULING
    // =========================================================
    static void runDisk(int[] requests, int headPosition, int diskSize, int direction, int choice) {

        if (choice == 1) {
            fcfs(requests, headPosition);
        } else if (choice == 2) {
            scan(requests, headPosition, diskSize, direction);
        } else if (choice == 3) {
            cscan(requests, headPosition, diskSize);
        } else if (choice == 4) {
            look(requests, headPosition, direction);
        } else if (choice == 5) {
            clook(requests, headPosition);
        } else {
            System.out.println("Invalid choice.");
        }
    }

    // helper: prints the head movement, total distance, and average seek time
    static void printMovement(int startHead, ArrayList<Integer> sequence, int totalDistance, int numRequests) {
        System.out.print("Head Movement: " + startHead);
        for (int i = 0; i < sequence.size(); i++) {
            System.out.print(" -> " + sequence.get(i));
        }
        System.out.println();
        System.out.println("Total Seek Distance : " + totalDistance);
        System.out.printf("Average Seek Time   : %.2f%n", (double) totalDistance / numRequests);
    }

    // ----- FCFS -----
    static void fcfs(int[] requests, int headPosition) {
        System.out.println("\n--- Algorithm: FCFS ---");

        ArrayList<Integer> sequence = new ArrayList<Integer>();
        int totalDistance = 0;
        int currentHead = headPosition;

        for (int i = 0; i < requests.length; i++) {
            int distance = Math.abs(currentHead - requests[i]);
            totalDistance = totalDistance + distance;
            sequence.add(requests[i]);
            currentHead = requests[i];
        }

        printMovement(headPosition, sequence, totalDistance, requests.length);
    }

    // ----- SCAN -----
    static void scan(int[] requests, int headPosition, int diskSize, int direction) {
        System.out.println("\n--- Algorithm: SCAN ---");

        ArrayList<Integer> sequence = new ArrayList<Integer>();
        int totalDistance = 0;
        int currentHead = headPosition;

        // copy requests into an ArrayList and sort it
        ArrayList<Integer> requestList = new ArrayList<Integer>();
        for (int i = 0; i < requests.length; i++) {
            requestList.add(requests[i]);
        }
        Collections.sort(requestList);

        // separate requests into those left of head and those right of head
        ArrayList<Integer> left = new ArrayList<Integer>();
        ArrayList<Integer> right = new ArrayList<Integer>();

        for (int i = 0; i < requestList.size(); i++) {
            int req = requestList.get(i);
            if (req < headPosition) {
                left.add(req);
            } else {
                right.add(req);
            }
        }

        if (direction == 1) {
            // going right first: service right requests, then go to disk end, then go left
            right.add(diskSize - 1); // add the boundary
            Collections.sort(right);

            for (int i = 0; i < right.size(); i++) {
                int distance = Math.abs(currentHead - right.get(i));
                totalDistance = totalDistance + distance;
                sequence.add(right.get(i));
                currentHead = right.get(i);
            }

            // now go left (service in reverse order = largest to smallest)
            for (int i = left.size() - 1; i >= 0; i--) {
                int distance = Math.abs(currentHead - left.get(i));
                totalDistance = totalDistance + distance;
                sequence.add(left.get(i));
                currentHead = left.get(i);
            }
        } else {
            // going left first: service left requests, then go to cylinder 0, then go right
            left.add(0); // add the boundary
            Collections.sort(left, Collections.reverseOrder());

            for (int i = 0; i < left.size(); i++) {
                int distance = Math.abs(currentHead - left.get(i));
                totalDistance = totalDistance + distance;
                sequence.add(left.get(i));
                currentHead = left.get(i);
            }

            // now go right
            for (int i = 0; i < right.size(); i++) {
                int distance = Math.abs(currentHead - right.get(i));
                totalDistance = totalDistance + distance;
                sequence.add(right.get(i));
                currentHead = right.get(i);
            }
        }

        printMovement(headPosition, sequence, totalDistance, requests.length);
    }

    // ----- CSCAN -----
    static void cscan(int[] requests, int headPosition, int diskSize) {
        System.out.println("\n--- Algorithm: CSCAN ---");

        ArrayList<Integer> sequence = new ArrayList<Integer>();
        int totalDistance = 0;
        int currentHead = headPosition;

        ArrayList<Integer> requestList = new ArrayList<Integer>();
        for (int i = 0; i < requests.length; i++) {
            requestList.add(requests[i]);
        }
        Collections.sort(requestList);

        // separate requests into right of head and left of head
        ArrayList<Integer> right = new ArrayList<Integer>();
        ArrayList<Integer> left = new ArrayList<Integer>();

        for (int i = 0; i < requestList.size(); i++) {
            int req = requestList.get(i);
            if (req >= headPosition) {
                right.add(req);
            } else {
                left.add(req);
            }
        }

        // CSCAN: always goes right only, jumps from end back to 0, continues right
        right.add(diskSize - 1); // go to disk end
        Collections.sort(right);

        // service everything on the right side (including the boundary)
        for (int i = 0; i < right.size(); i++) {
            int distance = Math.abs(currentHead - right.get(i));
            totalDistance = totalDistance + distance;
            sequence.add(right.get(i));
            currentHead = right.get(i);
        }

        // jump to cylinder 0 (the jump itself does NOT count as seek distance)
        currentHead = 0;

        // now service the left side (requests that were below the starting head)
        for (int i = 0; i < left.size(); i++) {
            int distance = Math.abs(currentHead - left.get(i));
            totalDistance = totalDistance + distance;
            sequence.add(left.get(i));
            currentHead = left.get(i);
        }

        printMovement(headPosition, sequence, totalDistance, requests.length);
    }

    // ----- LOOK -----
    static void look(int[] requests, int headPosition, int direction) {
        System.out.println("\n--- Algorithm: LOOK ---");

        ArrayList<Integer> sequence = new ArrayList<Integer>();
        int totalDistance = 0;
        int currentHead = headPosition;

        ArrayList<Integer> requestList = new ArrayList<Integer>();
        for (int i = 0; i < requests.length; i++) {
            requestList.add(requests[i]);
        }
        Collections.sort(requestList);

        // separate into left and right of head
        ArrayList<Integer> left = new ArrayList<Integer>();
        ArrayList<Integer> right = new ArrayList<Integer>();

        for (int i = 0; i < requestList.size(); i++) {
            int req = requestList.get(i);
            if (req < headPosition) {
                left.add(req);
            } else {
                right.add(req);
            }
        }

        // LOOK is like SCAN but does NOT go to disk boundaries (0 or diskSize-1)
        if (direction == 1) {
            // go right first
            for (int i = 0; i < right.size(); i++) {
                int distance = Math.abs(currentHead - right.get(i));
                totalDistance = totalDistance + distance;
                sequence.add(right.get(i));
                currentHead = right.get(i);
            }

            // then go left (in reverse order)
            for (int i = left.size() - 1; i >= 0; i--) {
                int distance = Math.abs(currentHead - left.get(i));
                totalDistance = totalDistance + distance;
                sequence.add(left.get(i));
                currentHead = left.get(i);
            }
        } else {
            // go left first (in reverse order)
            for (int i = left.size() - 1; i >= 0; i--) {
                int distance = Math.abs(currentHead - left.get(i));
                totalDistance = totalDistance + distance;
                sequence.add(left.get(i));
                currentHead = left.get(i);
            }

            // then go right
            for (int i = 0; i < right.size(); i++) {
                int distance = Math.abs(currentHead - right.get(i));
                totalDistance = totalDistance + distance;
                sequence.add(right.get(i));
                currentHead = right.get(i);
            }
        }

        printMovement(headPosition, sequence, totalDistance, requests.length);
    }

    // ----- CLOOK -----
    static void clook(int[] requests, int headPosition) {
        System.out.println("\n--- Algorithm: CLOOK ---");

        ArrayList<Integer> sequence = new ArrayList<Integer>();
        int totalDistance = 0;
        int currentHead = headPosition;

        ArrayList<Integer> requestList = new ArrayList<Integer>();
        for (int i = 0; i < requests.length; i++) {
            requestList.add(requests[i]);
        }
        Collections.sort(requestList);

        // separate into right of head and left of head
        ArrayList<Integer> right = new ArrayList<Integer>();
        ArrayList<Integer> left = new ArrayList<Integer>();

        for (int i = 0; i < requestList.size(); i++) {
            int req = requestList.get(i);
            if (req >= headPosition) {
                right.add(req);
            } else {
                left.add(req);
            }
        }

        // CLOOK: go right to last request, jump to smallest request, continue right
        // (no disk boundary used, and jump does NOT count as seek distance)
        for (int i = 0; i < right.size(); i++) {
            int distance = Math.abs(currentHead - right.get(i));
            totalDistance = totalDistance + distance;
            sequence.add(right.get(i));
            currentHead = right.get(i);
        }

        if (left.size() > 0) {
            // jump to the lowest remaining request (no cost for the jump)
            currentHead = left.get(0);
            for (int i = 0; i < left.size(); i++) {
                int distance = Math.abs(currentHead - left.get(i));
                totalDistance = totalDistance + distance;
                sequence.add(left.get(i));
                currentHead = left.get(i);
            }
        }

        printMovement(headPosition, sequence, totalDistance, requests.length);
    }


    // =========================================================
    //   PART C - INTEGRATION
    //   Page faults trigger disk requests.
    //   The disk scheduler then services those requests.
    // =========================================================
    static void runIntegration(int[] pages, int numFrames,
                                int headPosition, int diskSize, int diskChoice, int direction) {

        System.out.println("Simulating memory access. Each page fault triggers a disk read.");
        System.out.println();

        ArrayList<Integer> frames = new ArrayList<Integer>();
        ArrayList<Integer> diskRequestQueue = new ArrayList<Integer>();

        int totalPageFaults = 0;

        System.out.printf("%-6s %-6s %-22s %-8s %-30s%n",
                "Step", "Page", "Frames", "Status", "Disk Action");
        System.out.println("------------------------------------------------------------------------");

        for (int i = 0; i < pages.length; i++) {
            int currentPage = pages[i];

            // check if the page is already in a frame
            boolean found = false;
            for (int j = 0; j < frames.size(); j++) {
                if (frames.get(j) == currentPage) {
                    found = true;
                    break;
                }
            }

            if (found == false) {
                totalPageFaults++;

                String diskAction;

                if (frames.size() == numFrames) {
                    // memory is full: evict oldest page using FIFO
                    int replacedPage = frames.get(0);
                    frames.remove(0);

                    // the replaced page may be written back to disk
                    // the new page must be read from disk
                    // disk block = page number * 10  (just a simulation mapping)
                    int diskBlock = currentPage * 10;
                    diskRequestQueue.add(diskBlock);

                    diskAction = "Replaced pg " + replacedPage + ", load block " + diskBlock;
                } else {
                    // memory has free space: just load the page from disk
                    int diskBlock = currentPage * 10;
                    diskRequestQueue.add(diskBlock);
                    diskAction = "Load from disk block " + diskBlock;
                }

                frames.add(currentPage);

                System.out.printf("%-6d %-6d %-22s %-8s %-30s%n",
                        i + 1, currentPage, frames.toString(), "FAULT", diskAction);

            } else {
                System.out.printf("%-6d %-6d %-22s %-8s %-30s%n",
                        i + 1, currentPage, frames.toString(), "HIT", "No disk access needed");
            }
        }

        System.out.println("------------------------------------------------------------------------");
        System.out.println("Total Page Faults  : " + totalPageFaults);
        System.out.println("Disk Requests Made : " + diskRequestQueue.size());
        System.out.println();

        if (diskRequestQueue.size() == 0) {
            System.out.println("No disk requests were made (zero page faults).");
            return;
        }

        // convert the disk request list into an int array
        int[] diskArray = new int[diskRequestQueue.size()];
        for (int i = 0; i < diskRequestQueue.size(); i++) {
            diskArray[i] = diskRequestQueue.get(i);
        }

        System.out.print("Disk blocks to service: ");
        for (int i = 0; i < diskArray.length; i++) {
            System.out.print(diskArray[i]);
            if (i < diskArray.length - 1) {
                System.out.print(", ");
            }
        }
        System.out.println();
        System.out.println();

        // run the user's chosen disk algorithm on these fault-generated requests
        System.out.println("--- Servicing disk requests using selected disk algorithm ---");
        if (diskChoice == 1) {
            fcfs(diskArray, headPosition);
        } else if (diskChoice == 2) {
            scan(diskArray, headPosition, diskSize, direction);
        } else if (diskChoice == 3) {
            cscan(diskArray, headPosition, diskSize);
        } else if (diskChoice == 4) {
            look(diskArray, headPosition, direction);
        } else if (diskChoice == 5) {
            clook(diskArray, headPosition);
        }

        System.out.println();
        System.out.println("--- Integration Summary ---");
        System.out.println("Each page fault above caused exactly one disk read request.");
        System.out.println("The disk scheduler serviced all those requests in the order shown above.");
        System.out.println("Fewer page faults = fewer disk reads = better overall performance.");
    }
}

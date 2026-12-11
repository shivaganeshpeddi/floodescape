import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

public class FloodScape {

    static class State implements Comparable<State> {
        int r, c, oxy, mask, time;

        State(int r, int c, int oxy, int mask, int time) {
            this.r = r;
            this.c = c;
            this.oxy = oxy;
            this.mask = mask;
            this.time = time;
        }

        @Override
        public int compareTo(State other) {
            return Integer.compare(this.time, other.time);
        }
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String firstLine = br.readLine();
        while (firstLine != null && firstLine.trim().isEmpty()) {
            firstLine = br.readLine();
        }
        if (firstLine == null) {
            return;
        }

        StringTokenizer st = new StringTokenizer(firstLine);
        int N = Integer.parseInt(st.nextToken());
        int M = Integer.parseInt(st.nextToken());
        int B = Integer.parseInt(st.nextToken());
        int K = Integer.parseInt(st.nextToken());

        char[][] grid = new char[N][M];
        int startR = -1, startC = -1;

        for (int i = 0; i < N; i++) {
            String row = br.readLine();
            while (row != null && row.trim().isEmpty()) {
                row = br.readLine();
            }
            for (int j = 0; j < M; j++) {
                grid[i][j] = row.charAt(j);
                if (grid[i][j] == 'S') {
                    startR = i;
                    startC = j;
                }
            }
        }

        int maxMask = 1 << K;
        int[][][][] dist = new int[N][M][B + 1][maxMask];
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < M; j++) {
                for (int o = 0; o <= B; o++) {
                    Arrays.fill(dist[i][j][o], Integer.MAX_VALUE);
                }
            }
        }

        PriorityQueue<State> pq = new PriorityQueue<>();
        dist[startR][startC][B][0] = 0;
        pq.offer(new State(startR, startC, B, 0, 0));

        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};

        while (!pq.isEmpty()) {
            State curr = pq.poll();

            if (curr.time > dist[curr.r][curr.c][curr.oxy][curr.mask]) {
                continue;
            }

            if (grid[curr.r][curr.c] == 'X') {
                System.out.println(curr.time);
                return;
            }

            for (int d = 0; d < 4; d++) {
                int nr = curr.r + dr[d];
                int nc = curr.c + dc[d];

                if (nr < 0 || nr >= N || nc < 0 || nc >= M) {
                    continue;
                }

                char cell = grid[nr][nc];
                if (cell == '#') {
                    continue;
                }

                int nextOxy = curr.oxy;
                int nextMask = curr.mask;
                int moveCost = 1;

                if (cell == 'M') {
                    moveCost = 3;
                } else if (cell == 'F') {
                    if (curr.oxy < 1) {
                        continue;
                    }
                    nextOxy = curr.oxy - 1;
                    moveCost = 2;
                } else if (cell == 'O') {
                    nextOxy = B;
                    moveCost = 1;
                } else if (cell >= 'a' && cell <= 'e') {
                    int idx = cell - 'a';
                    if (idx < K) {
                        nextMask = curr.mask | (1 << idx);
                    }
                    moveCost = 1;
                } else if (cell >= 'A' && cell <= 'E') {
                    int idx = cell - 'A';
                    if (idx < K && (curr.mask & (1 << idx)) == 0) {
                        continue;
                    }
                    moveCost = 1;
                }

                int nextTime = curr.time + moveCost;
                if (nextTime < dist[nr][nc][nextOxy][nextMask]) {
                    dist[nr][nc][nextOxy][nextMask] = nextTime;
                    pq.offer(new State(nr, nc, nextOxy, nextMask, nextTime));
                }
            }
        }

        System.out.println(-1);
    }
}

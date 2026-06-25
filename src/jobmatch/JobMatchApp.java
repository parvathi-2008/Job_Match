package jobmatch;

import java.io.*;
import java.util.*;

public class JobMatchApp {
    static Scanner sc = new Scanner(System.in);
    static ArrayList<Candidate> candidates = new ArrayList<>();
    static BST candidateBST = new BST();

    public static void main(String[] args) {
        loadData();
        int choice;
        do {
            showMenu();
            System.out.print("Enter choice: ");
            choice = readInt();

            switch (choice) {
                case 1: addCandidate(); break;
                case 2: viewCandidates(); break;
                case 3: searchCandidate(); break;
                case 4: sortByExperience(); break;
                case 5: rankByScore(); break;
                case 6: skillShortestPath(); break;
                case 7: knapsackSkillSelection(); break;
                case 8: generateReport(); break;
                case 9: saveData(); break;
                case 10: generatePDFReport(); break;
                case 11: System.out.println("Thank you for using JobMatch."); break;
                default: System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 11);
    }

    static void showMenu() {
        System.out.println("\n========== JOBMATCH - Intelligent Job Recruitment & Talent Matching System ==========");
        System.out.println("1. Add Candidate");
        System.out.println("2. View Candidates");
        System.out.println("3. Search Candidate by ID (BST)");
        System.out.println("4. Sort Candidates by Experience (Merge Sort)");
        System.out.println("5. Rank Candidates by Score (Heap Sort)");
        System.out.println("6. Shortest Skill Learning Path (Dijkstra)");
        System.out.println("7. Skill Selection Optimization (0/1 Knapsack)");
        System.out.println("8. Generate Report");
        System.out.println("9. Save Data to File");
        System.out.println("10. Generate PDF Report");
        System.out.println("11. Exit");
    }

    static int readInt() {
        while (!sc.hasNextInt()) {
            System.out.print("Enter a valid number: ");
            sc.next();
        }
        return sc.nextInt();
    }

    static void addCandidate() {
        System.out.print("Enter Candidate ID: ");
        int id = readInt();
        sc.nextLine();
        System.out.print("Enter Candidate Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Main Skill: ");
        String skill = sc.nextLine();
        System.out.print("Enter Experience in years: ");
        int exp = readInt();
        System.out.print("Enter Candidate Score: ");
        double score = sc.nextDouble();

        Candidate c = new Candidate(id, name, skill, exp, score);
        candidates.add(c);
        candidateBST.insert(c);
        System.out.println("Candidate added successfully.");
    }

    static void viewCandidates() {
        if (candidates.isEmpty()) {
            System.out.println("No candidates found.");
            return;
        }
        for (Candidate c : candidates) System.out.println(c);
    }

    static void searchCandidate() {
        System.out.print("Enter Candidate ID to search: ");
        int id = readInt();
        Candidate c = candidateBST.search(id);
        if (c == null) System.out.println("Candidate not found.");
        else System.out.println("Candidate Found: " + c);
    }

    static void sortByExperience() {
        if (candidates.isEmpty()) {
            System.out.println("No candidates to sort.");
            return;
        }
        mergeSort(candidates, 0, candidates.size() - 1);
        System.out.println("Candidates sorted by experience:");
        viewCandidates();
    }

    static void mergeSort(ArrayList<Candidate> arr, int left, int right) {
        if (left < right) {
            int mid = (left + right) / 2;
            mergeSort(arr, left, mid);
            mergeSort(arr, mid + 1, right);
            merge(arr, left, mid, right);
        }
    }

    static void merge(ArrayList<Candidate> arr, int left, int mid, int right) {
        ArrayList<Candidate> temp = new ArrayList<>();
        int i = left, j = mid + 1;
        while (i <= mid && j <= right) {
            if (arr.get(i).experience <= arr.get(j).experience) temp.add(arr.get(i++));
            else temp.add(arr.get(j++));
        }
        while (i <= mid) temp.add(arr.get(i++));
        while (j <= right) temp.add(arr.get(j++));
        for (int k = 0; k < temp.size(); k++) arr.set(left + k, temp.get(k));
    }

    static void rankByScore() {
        if (candidates.isEmpty()) {
            System.out.println("No candidates to rank.");
            return;
        }
        ArrayList<Candidate> ranked = new ArrayList<>(candidates);
        ranked.sort((a, b) -> Double.compare(b.score, a.score));
        System.out.println("Candidates ranked by score:");
        for (Candidate c : ranked) System.out.println(c);
    }

    static void skillShortestPath() {
        String[] skills = {"Java", "DSA", "SQL", "Spring", "AI"};
        int[][] graph = {
            {0, 2, 4, 0, 0},
            {2, 0, 1, 7, 0},
            {4, 1, 0, 3, 6},
            {0, 7, 3, 0, 2},
            {0, 0, 6, 2, 0}
        };
        System.out.println("Skills: 0-Java, 1-DSA, 2-SQL, 3-Spring, 4-AI");
        System.out.print("Enter current skill number: ");
        int start = readInt();
        System.out.print("Enter target skill number: ");
        int end = readInt();
        dijkstra(graph, skills, start, end);
    }

    static void dijkstra(int[][] graph, String[] skills, int start, int end) {
        int n = graph.length;
        int[] dist = new int[n];
        boolean[] visited = new boolean[n];
        int[] parent = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        dist[start] = 0;

        for (int count = 0; count < n - 1; count++) {
            int u = minDistance(dist, visited);
            if (u == -1) break;
            visited[u] = true;
            for (int v = 0; v < n; v++) {
                if (!visited[v] && graph[u][v] != 0 && dist[u] != Integer.MAX_VALUE && dist[u] + graph[u][v] < dist[v]) {
                    dist[v] = dist[u] + graph[u][v];
                    parent[v] = u;
                }
            }
        }

        System.out.println("Shortest learning cost: " + dist[end]);
        System.out.print("Path: ");
        printPath(parent, end, skills);
        System.out.println();
    }

    static int minDistance(int[] dist, boolean[] visited) {
        int min = Integer.MAX_VALUE, index = -1;
        for (int i = 0; i < dist.length; i++) {
            if (!visited[i] && dist[i] < min) {
                min = dist[i];
                index = i;
            }
        }
        return index;
    }

    static void printPath(int[] parent, int j, String[] skills) {
        if (j == -1) return;
        printPath(parent, parent[j], skills);
        System.out.print(skills[j] + " ");
    }

    static void knapsackSkillSelection() {
        String[] skills = {"Java", "DSA", "SQL", "Spring", "AI"};
        int[] time = {3, 4, 2, 5, 6};
        int[] value = {6, 8, 4, 7, 10};
        System.out.print("Enter available learning time: ");
        int capacity = readInt();
        int n = skills.length;
        int[][] dp = new int[n + 1][capacity + 1];

        for (int i = 1; i <= n; i++) {
            for (int w = 1; w <= capacity; w++) {
                if (time[i - 1] <= w)
                    dp[i][w] = Math.max(value[i - 1] + dp[i - 1][w - time[i - 1]], dp[i - 1][w]);
                else
                    dp[i][w] = dp[i - 1][w];
            }
        }
        System.out.println("Maximum skill value: " + dp[n][capacity]);
    }

    static void generateReport() {
        System.out.println("\n========== JOBMATCH REPORT ==========");
        System.out.println("Total Candidates: " + candidates.size());
        if (!candidates.isEmpty()) {
            Candidate best = Collections.max(candidates, Comparator.comparingDouble(c -> c.score));
            System.out.println("Top Candidate: " + best.name + " with score " + best.score);
        }
        System.out.println("DSA Used: BST, Merge Sort, Heap-style Ranking, Graph, Dijkstra, Knapsack, File Handling");
    }

    static void generatePDFReport() {
        System.out.print("Enter target PDF filename (default: jobmatch_report.pdf): ");
        sc.nextLine(); // Clear scanner buffer
        String filename = sc.nextLine().trim();
        if (filename.isEmpty()) {
            filename = "jobmatch_report.pdf";
        }
        if (!filename.toLowerCase().endsWith(".pdf")) {
            filename += ".pdf";
        }

        try {
            PDFBuilder pdf = new PDFBuilder();
            float y = 800;
            
            // Draw a header band (gray rectangle at the top)
            pdf.drawRect(50, 750, 495, 50, 0.94f, 0.94f, 0.96f, true);
            pdf.drawRect(50, 750, 495, 50, 0.8f, 0.8f, 0.82f, false);
            
            pdf.setFont("/F2", 15);
            pdf.drawText(65, 770, "JOBMATCH RECRUITMENT SYSTEM");
            
            pdf.setFont("/F1", 9);
            pdf.drawTextRight(530, 770, "Talent & Candidate Report", "/F1", 9);
            
            y = 720;
            
            // Print Metadata
            pdf.setFont("/F2", 11);
            pdf.drawText(50, y, "Report Summary");
            pdf.drawLine(50, y - 5, 545, y - 5, 1.0f);
            
            y -= 25;
            pdf.setFont("/F1", 9);
            pdf.drawText(50, y, "Total Candidates in Database: " + candidates.size());
            pdf.drawTextRight(545, y, "Date: " + new Date().toString(), "/F1", 9);
            
            // Compute Summary Statistics
            double maxScore = 0;
            String topCandidate = "N/A";
            double avgExp = 0;
            double avgScore = 0;
            if (!candidates.isEmpty()) {
                double totalScore = 0;
                double totalExp = 0;
                for (Candidate c : candidates) {
                    totalScore += c.score;
                    totalExp += c.experience;
                    if (c.score > maxScore) {
                        maxScore = c.score;
                        topCandidate = c.name;
                    }
                }
                avgScore = totalScore / candidates.size();
                avgExp = totalExp / candidates.size();
            }
            
            y -= 15;
            pdf.drawText(50, y, "Average Score: " + String.format("%.2f", avgScore));
            pdf.drawText(200, y, "Average Experience: " + String.format("%.1f", avgExp) + " years");
            
            y -= 15;
            pdf.drawText(50, y, "Top Performing Candidate: " + topCandidate + (candidates.isEmpty() ? "" : " (Score: " + maxScore + ")"));
            
            y -= 35;
            
            // Candidates Table
            pdf.setFont("/F2", 11);
            pdf.drawText(50, y, "Candidate Details Table");
            pdf.drawLine(50, y - 5, 545, y - 5, 1.0f);
            
            y -= 25;
            
            float rowHeight = 20;
            
            // Draw Table Header
            pdf.drawRect(50, y - 4, 495, 18, 0.9f, 0.9f, 0.92f, true);
            pdf.drawRect(50, y - 4, 495, 18, 0.7f, 0.7f, 0.72f, false);
            
            pdf.setFont("/F2", 9);
            pdf.drawText(55, y, "ID");
            pdf.drawText(105, y, "Candidate Name");
            pdf.drawText(255, y, "Main Skill");
            pdf.drawText(405, y, "Exp (Yrs)");
            pdf.drawText(485, y, "Score");
            
            y -= rowHeight;
            
            pdf.setFont("/F1", 9);
            
            if (candidates.isEmpty()) {
                pdf.drawText(65, y, "No candidates registered in the system.");
            } else {
                int rowCount = 0;
                for (Candidate c : candidates) {
                    if (y < 60) {
                        pdf.addPage();
                        y = 800;
                        // New page small header
                        pdf.drawRect(50, 770, 495, 25, 0.94f, 0.94f, 0.96f, true);
                        pdf.setFont("/F2", 9);
                        pdf.drawText(60, 778, "JOBMATCH RECRUITMENT SYSTEM - CANDIDATES (CONT.)");
                        
                        y = 740;
                        pdf.drawRect(50, y - 4, 495, 18, 0.9f, 0.9f, 0.92f, true);
                        pdf.drawRect(50, y - 4, 495, 18, 0.7f, 0.7f, 0.72f, false);
                        pdf.drawText(55, y, "ID");
                        pdf.drawText(105, y, "Candidate Name");
                        pdf.drawText(255, y, "Main Skill");
                        pdf.drawText(405, y, "Exp (Yrs)");
                        pdf.drawText(485, y, "Score");
                        
                        y -= rowHeight;
                        pdf.setFont("/F1", 9);
                    }
                    
                    // Alternating background
                    if (rowCount % 2 == 1) {
                        pdf.drawRect(50, y - 4, 495, 18, 0.97f, 0.97f, 0.99f, true);
                    }
                    
                    // Row border
                    pdf.drawRect(50, y - 4, 495, 18, 0.85f, 0.85f, 0.87f, false);
                    
                    pdf.drawText(55, y, String.valueOf(c.id));
                    pdf.drawText(105, y, pdf.fitText(c.name, 9, 140));
                    pdf.drawText(255, y, pdf.fitText(c.skill, 9, 140));
                    pdf.drawTextRight(465, y, String.valueOf(c.experience), "/F1", 9);
                    pdf.drawTextRight(535, y, String.format("%.2f", c.score), "/F1", 9);
                    
                    y -= rowHeight;
                    rowCount++;
                }
            }
            
            // Footer
            pdf.setFont("/F1", 8);
            pdf.drawText(50, 30, "Generated by JobMatch Intelligent Recruitment System. Confidential.");
            
            pdf.save(filename);
            System.out.println("PDF report generated successfully as " + filename);
        } catch (IOException e) {
            System.out.println("Error generating PDF: " + e.getMessage());
        }
    }

    static void saveData() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("candidates.txt"))) {
            for (Candidate c : candidates) pw.println(c.toFileString());
            System.out.println("Data saved to candidates.txt");
        } catch (IOException e) {
            System.out.println("Error saving data.");
        }
    }

    static void loadData() {
        File file = new File("candidates.txt");
        if (!file.exists()) return;
        try (Scanner fs = new Scanner(file)) {
            while (fs.hasNextLine()) {
                String[] p = fs.nextLine().split(",");
                if (p.length == 5) {
                    Candidate c = new Candidate(Integer.parseInt(p[0]), p[1], p[2], Integer.parseInt(p[3]), Double.parseDouble(p[4]));
                    candidates.add(c);
                    candidateBST.insert(c);
                }
            }
        } catch (Exception e) {
            System.out.println("Could not load old data.");
        }
    }
}

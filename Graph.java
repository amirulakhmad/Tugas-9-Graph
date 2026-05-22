import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class Graph {
    private Map<String, java.util.List<String>> adjacencyList;
    private Scanner scanner;
    private Map<String, Point> vertexPositions;
    private String draggingVertex;
    private Point dragOffset;
    
    public Graph() {
        adjacencyList = new LinkedHashMap<>();
        vertexPositions = new HashMap<>();
        scanner = new Scanner(System.in);
        draggingVertex = null;
        dragOffset = null;
    }
    
    public void tambahVertex(String vertex) {
        if (adjacencyList.containsKey(vertex)) {
            System.out.println("Vertex '" + vertex + "' sudah ada.");
        } else {
            adjacencyList.put(vertex, new ArrayList<>());
            Random rand = new Random();
            int x = 100 + rand.nextInt(500);
            int y = 100 + rand.nextInt(400);
            vertexPositions.put(vertex, new Point(x, y));
            System.out.println("Vertex '" + vertex + "' berhasil ditambahkan.");
        }
    }
    
    public void hapusVertex(String vertex) {
        if (!adjacencyList.containsKey(vertex)) {
            System.out.println("Vertex '" + vertex + "' tidak ditemukan.");
        } else {
            for (java.util.List<String> neighbors : adjacencyList.values()) {
                neighbors.remove(vertex);
            }
            adjacencyList.remove(vertex);
            vertexPositions.remove(vertex);
            System.out.println("Vertex '" + vertex + "' berhasil dihapus.");
        }
    }
    
    public void tambahEdge(String v1, String v2) {
        if (!adjacencyList.containsKey(v1)) {
            System.out.println("Vertex '" + v1 + "' tidak ditemukan.");
        } else if (!adjacencyList.containsKey(v2)) {
            System.out.println("Vertex '" + v2 + "' tidak ditemukan.");
        } else if (adjacencyList.get(v1).contains(v2)) {
            System.out.println("Edge dari '" + v1 + "' ke '" + v2 + "' sudah ada.");
        } else {
            adjacencyList.get(v1).add(v2);
            adjacencyList.get(v2).add(v1);
            System.out.println("Edge '" + v1 + "' -- '" + v2 + "' berhasil ditambahkan.");
        }
    }
    
    public void hapusEdge(String v1, String v2) {
        if (!adjacencyList.containsKey(v1) || !adjacencyList.containsKey(v2)) {
            System.out.println("Salah satu atau kedua vertex tidak ditemukan.");
        } else {
            boolean removed1 = adjacencyList.get(v1).remove(v2);
            boolean removed2 = adjacencyList.get(v2).remove(v1);
            if (!removed1 && !removed2) {
                System.out.println("Edge '" + v1 + "' -- '" + v2 + "' tidak ditemukan.");
            } else {
                System.out.println("Edge '" + v1 + "' -- '" + v2 + "' berhasil dihapus.");
            }
        }
    }
    
    public void tampilkanGraphGUI() {
        if (adjacencyList.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Graph kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFrame guiFrame = new JFrame("Graph Visualization - Tugas #9");
        guiFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        guiFrame.setSize(950, 750);
        guiFrame.setLayout(new BorderLayout());
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Visualisasi Graph (Gambar)", createGraphVisualPanel());
        tabbedPane.addTab("Adjacency List", createAdjacencyListPanel());
        tabbedPane.addTab("Adjacency Matrix", createAdjacencyMatrixPanel());
        
        guiFrame.add(tabbedPane, BorderLayout.CENTER);
        
        JButton btnClose = new JButton("Tutup");
        btnClose.setFont(new Font("Arial", Font.BOLD, 12));
        btnClose.setBackground(new Color(244, 67, 54));
        btnClose.setForeground(Color.WHITE);
        btnClose.addActionListener(e -> guiFrame.dispose());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnClose);
        guiFrame.add(buttonPanel, BorderLayout.SOUTH);
        
        guiFrame.setLocationRelativeTo(null);
        guiFrame.setVisible(true);
    }
    
    private JPanel createGraphVisualPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        GraphDrawingPanel drawingPanel = new GraphDrawingPanel();
        drawingPanel.setPreferredSize(new Dimension(800, 600));
        
        JScrollPane scrollPane = new JScrollPane(drawingPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        
        JButton resetButton = new JButton("Reset Posisi Vertex");
        resetButton.setBackground(new Color(33, 150, 243));
        resetButton.setForeground(Color.WHITE);
        resetButton.setFocusPainted(false);
        resetButton.addActionListener(e -> {
            resetVertexPositions();
            drawingPanel.repaint();
        });
        controlPanel.add(resetButton);
        
        JLabel infoLabel = new JLabel("Tips: Klik dan drag vertex untuk memindahkan posisi");
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        infoLabel.setForeground(Color.GRAY);
        controlPanel.add(infoLabel);
        
        panel.add(controlPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private class GraphDrawingPanel extends JPanel {
        private String selectedVertex = null;
        
        public GraphDrawingPanel() {
            setBackground(Color.WHITE);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    handleMousePress(e.getX(), e.getY());
                }
                
                @Override
                public void mouseReleased(MouseEvent e) {
                    draggingVertex = null;
                    selectedVertex = null;
                    repaint();
                }
            });
            
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    handleMouseDrag(e.getX(), e.getY());
                }
            });
        }
        
        private void handleMousePress(int x, int y) {
            for (Map.Entry<String, Point> entry : vertexPositions.entrySet()) {
                Point p = entry.getValue();
                if (Math.hypot(x - p.x, y - p.y) < 25) {
                    draggingVertex = entry.getKey();
                    selectedVertex = entry.getKey();
                    dragOffset = new Point(x - p.x, y - p.y);
                    repaint();
                    return;
                }
            }
            selectedVertex = null;
            repaint();
        }
        
        private void handleMouseDrag(int x, int y) {
            if (draggingVertex != null && vertexPositions.containsKey(draggingVertex)) {
                Point newPos = new Point(x - dragOffset.x, y - dragOffset.y);
                newPos.x = Math.max(40, Math.min(getWidth() - 40, newPos.x));
                newPos.y = Math.max(40, Math.min(getHeight() - 40, newPos.y));
                vertexPositions.put(draggingVertex, newPos);
                repaint();
            }
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Gambar edges
            g2d.setStroke(new BasicStroke(2.5f));
            Set<String> drawnEdges = new HashSet<>();
            
            for (String v1 : adjacencyList.keySet()) {
                Point p1 = vertexPositions.get(v1);
                if (p1 == null) continue;
                
                for (String v2 : adjacencyList.get(v1)) {
                    String edgeKey = v1.compareTo(v2) < 0 ? v1 + "-" + v2 : v2 + "-" + v1;
                    if (!drawnEdges.contains(edgeKey)) {
                        Point p2 = vertexPositions.get(v2);
                        if (p2 != null) {
                            g2d.setColor(new Color(100, 100, 100));
                            g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
                            
                            int midX = (p1.x + p2.x) / 2;
                            int midY = (p1.y + p2.y) / 2;
                            g2d.setColor(new Color(255, 152, 0));
                            g2d.fillOval(midX - 4, midY - 4, 8, 8);
                            
                            drawnEdges.add(edgeKey);
                        }
                    }
                }
            }
            
            // Gambar vertices
            for (String vertex : adjacencyList.keySet()) {
                Point p = vertexPositions.get(vertex);
                if (p == null) continue;
                
                Color fillColor = vertex.equals(selectedVertex) ? 
                    new Color(255, 152, 0) : new Color(76, 175, 80);
                Color borderColor = vertex.equals(selectedVertex) ? 
                    new Color(230, 81, 0) : new Color(46, 125, 50);
                
                // Shadow
                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.fillOval(p.x - 27, p.y - 27, 54, 54);
                
                // Lingkaran utama
                g2d.setColor(fillColor);
                g2d.fillOval(p.x - 25, p.y - 25, 50, 50);
                g2d.setColor(borderColor);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval(p.x - 25, p.y - 25, 50, 50);
                
                // Teks
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 16));
                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth(vertex);
                g2d.drawString(vertex, p.x - textWidth / 2, p.y + 6);
            }
        }
    }
    
    private void resetVertexPositions() {
        Random rand = new Random();
        for (String vertex : adjacencyList.keySet()) {
            int x = 80 + rand.nextInt(700);
            int y = 80 + rand.nextInt(450);
            vertexPositions.put(vertex, new Point(x, y));
        }
    }
    
    private JPanel createAdjacencyListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        JLabel title = new JLabel("ADJACENCY LIST", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.add(title, BorderLayout.NORTH);
        
        java.util.List<String> vertices = new ArrayList<>(adjacencyList.keySet());
        Collections.sort(vertices);
        
        String[] columnNames = {"Vertex", "Neighbors (Connected Vertices)"};
        Object[][] data = new Object[vertices.size()][2];
        
        for (int i = 0; i < vertices.size(); i++) {
            String vertex = vertices.get(i);
            java.util.List<String> neighbors = new ArrayList<>(adjacencyList.get(vertex));
            Collections.sort(neighbors);
            String neighborsStr = neighbors.isEmpty() ? "(tidak ada tetangga)" : String.join(", ", neighbors);
            data[i][0] = vertex;
            data[i][1] = neighborsStr;
        }
        
        JTable table = new JTable(data, columnNames);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(25);
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(400);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createAdjacencyMatrixPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        JLabel title = new JLabel("ADJACENCY MATRIX", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.add(title, BorderLayout.NORTH);
        
        java.util.List<String> vertices = new ArrayList<>(adjacencyList.keySet());
        Collections.sort(vertices);
        int n = vertices.size();
        
        if (n == 0) {
            JLabel emptyLabel = new JLabel("Graph kosong", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            panel.add(emptyLabel, BorderLayout.CENTER);
            return panel;
        }
        
        String[] columnNames = new String[n + 1];
        columnNames[0] = "";
        for (int i = 0; i < n; i++) {
            columnNames[i + 1] = vertices.get(i);
        }
        
        Object[][] matrixData = new Object[n][n + 1];
        for (int i = 0; i < n; i++) {
            matrixData[i][0] = vertices.get(i);
            for (int j = 0; j < n; j++) {
                boolean isConnected = adjacencyList.get(vertices.get(i)).contains(vertices.get(j));
                matrixData[i][j + 1] = isConnected ? "1" : "0";
            }
        }
        
        JTable matrixTable = new JTable(matrixData, columnNames);
        matrixTable.setFont(new Font("Arial", Font.BOLD, 12));
        matrixTable.setRowHeight(30);
        matrixTable.setEnabled(false);
        
        matrixTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(table, value, 
                        isSelected, hasFocus, row, column);
                
                if (column > 0 && row >= 0) {
                    String val = (String) value;
                    if ("1".equals(val)) {
                        comp.setBackground(new Color(76, 175, 80));
                        comp.setForeground(Color.WHITE);
                    } else {
                        comp.setBackground(new Color(244, 67, 54));
                        comp.setForeground(Color.WHITE);
                    }
                    ((JLabel) comp).setHorizontalAlignment(SwingConstants.CENTER);
                } else if (column == 0) {
                    comp.setBackground(new Color(33, 150, 243));
                    comp.setForeground(Color.WHITE);
                    ((JLabel) comp).setHorizontalAlignment(SwingConstants.CENTER);
                }
                
                comp.setFont(new Font("Arial", Font.BOLD, 12));
                return comp;
            }
        });
        
        matrixTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        for (int i = 1; i <= n; i++) {
            matrixTable.getColumnModel().getColumn(i).setPreferredWidth(50);
        }
        
        JScrollPane scrollPane = new JScrollPane(matrixTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    public void dfs(String start) {
        if (!adjacencyList.containsKey(start)) {
            System.out.println("Vertex '" + start + "' tidak ditemukan.");
            return;
        }
        
        Set<String> visited = new LinkedHashSet<>();
        System.out.print("DFS dari '" + start + "': ");
        dfsHelper(start, visited);
        System.out.println();
    }
    
    private void dfsHelper(String vertex, Set<String> visited) {
        visited.add(vertex);
        System.out.print(vertex + " ");
        
        java.util.List<String> neighbors = new ArrayList<>(adjacencyList.get(vertex));
        Collections.sort(neighbors);
        for (String neighbor : neighbors) {
            if (!visited.contains(neighbor)) {
                dfsHelper(neighbor, visited);
            }
        }
    }
    
    public void bfs(String start) {
        if (!adjacencyList.containsKey(start)) {
            System.out.println("Vertex '" + start + "' tidak ditemukan.");
            return;
        }
        
        Set<String> visited = new LinkedHashSet<>();
        Queue<String> queue = new LinkedList<>();
        
        visited.add(start);
        queue.add(start);
        
        System.out.print("BFS dari '" + start + "': ");
        
        while (!queue.isEmpty()) {
            String vertex = queue.poll();
            System.out.print(vertex + " ");
            
            java.util.List<String> neighbors = new ArrayList<>(adjacencyList.get(vertex));
            Collections.sort(neighbors);
            for (String neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
        System.out.println();
    }
    
    public void jalankan() {
        int pilihan;
        
        do {
            System.out.println("\n========================================");
            System.out.println("       PROGRAM GRAPH - Tugas #9        ");
            System.out.println("========================================");
            System.out.println("1. Tambah Vertex");
            System.out.println("2. Hapus Vertex");
            System.out.println("3. Tambah Edge");
            System.out.println("4. Hapus Edge");
            System.out.println("5. Tampilkan graph (GUI)");
            System.out.println("6. Traversal DFS");
            System.out.println("7. Traversal BFS");
            System.out.println("8. Quit");
            System.out.println("========================================");
            System.out.print("Pilih menu (1-8): ");
            
            while (!scanner.hasNextInt()) {
                System.out.print("Input tidak valid. Pilih menu (1-8): ");
                scanner.next();
            }
            
            pilihan = scanner.nextInt();
            scanner.nextLine();
            
            switch (pilihan) {
                case 1:
                    System.out.print("Masukkan nama vertex: ");
                    String vertex = scanner.nextLine().trim().toUpperCase();
                    tambahVertex(vertex);
                    break;
                    
                case 2:
                    System.out.print("Masukkan nama vertex yang akan dihapus: ");
                    String hapusVertex = scanner.nextLine().trim().toUpperCase();
                    hapusVertex(hapusVertex);
                    break;
                    
                case 3:
                    System.out.print("Masukkan vertex asal: ");
                    String v1 = scanner.nextLine().trim().toUpperCase();
                    System.out.print("Masukkan vertex tujuan: ");
                    String v2 = scanner.nextLine().trim().toUpperCase();
                    tambahEdge(v1, v2);
                    break;
                    
                case 4:
                    System.out.print("Masukkan vertex asal: ");
                    String ev1 = scanner.nextLine().trim().toUpperCase();
                    System.out.print("Masukkan vertex tujuan: ");
                    String ev2 = scanner.nextLine().trim().toUpperCase();
                    hapusEdge(ev1, ev2);
                    break;
                    
                case 5:
                    tampilkanGraphGUI();
                    break;
                    
                case 6:
                    if (adjacencyList.isEmpty()) {
                        System.out.println("Graph kosong! Tidak bisa melakukan traversal.");
                        break;
                    }
                    System.out.print("Masukkan vertex awal DFS: ");
                    String dfsStart = scanner.nextLine().trim().toUpperCase();
                    dfs(dfsStart);
                    break;
                    
                case 7:
                    if (adjacencyList.isEmpty()) {
                        System.out.println("Graph kosong! Tidak bisa melakukan traversal.");
                        break;
                    }
                    System.out.print("Masukkan vertex awal BFS: ");
                    String bfsStart = scanner.nextLine().trim().toUpperCase();
                    bfs(bfsStart);
                    break;
                    
                case 8:
                    System.out.println("Terima kasih! Program selesai.");
                    break;
                    
                default:
                    System.out.println("Pilihan tidak valid! Silakan pilih 1-8.");
            }
        } while (pilihan != 8);
        
        scanner.close();
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        Graph graph = new Graph();
        graph.jalankan();
    }
}
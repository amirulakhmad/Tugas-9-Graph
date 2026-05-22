import tkinter as tk
from tkinter import ttk, messagebox
import random
import math

class Graph:
    def __init__(self):
        self.adjacency_list = {}
        self.vertex_positions = {}
        self.dragging_vertex = None
        self.drag_offset = None
        self.selected_vertex = None
        self.canvas = None
    
    def tambah_vertex(self, vertex):
        if vertex in self.adjacency_list:
            print(f"Vertex '{vertex}' sudah ada.")
        else:
            self.adjacency_list[vertex] = []
            x = 100 + random.randint(0, 500)
            y = 100 + random.randint(0, 400)
            self.vertex_positions[vertex] = (x, y)
            print(f"Vertex '{vertex}' berhasil ditambahkan.")
    
    def hapus_vertex(self, vertex):
        if vertex not in self.adjacency_list:
            print(f"Vertex '{vertex}' tidak ditemukan.")
        else:
            for neighbors in self.adjacency_list.values():
                if vertex in neighbors:
                    neighbors.remove(vertex)
            del self.adjacency_list[vertex]
            del self.vertex_positions[vertex]
            print(f"Vertex '{vertex}' berhasil dihapus.")
    
    def tambah_edge(self, v1, v2):
        if v1 not in self.adjacency_list:
            print(f"Vertex '{v1}' tidak ditemukan.")
        elif v2 not in self.adjacency_list:
            print(f"Vertex '{v2}' tidak ditemukan.")
        elif v2 in self.adjacency_list[v1]:
            print(f"Edge dari '{v1}' ke '{v2}' sudah ada.")
        else:
            self.adjacency_list[v1].append(v2)
            self.adjacency_list[v2].append(v1)
            print(f"Edge '{v1}' -- '{v2}' berhasil ditambahkan.")
    
    def hapus_edge(self, v1, v2):
        if v1 not in self.adjacency_list or v2 not in self.adjacency_list:
            print("Salah satu atau kedua vertex tidak ditemukan.")
        else:
            removed1 = v2 in self.adjacency_list[v1]
            removed2 = v1 in self.adjacency_list[v2]
            
            if removed1:
                self.adjacency_list[v1].remove(v2)
            if removed2:
                self.adjacency_list[v2].remove(v1)
            
            if not removed1 and not removed2:
                print(f"Edge '{v1}' -- '{v2}' tidak ditemukan.")
            else:
                print(f"Edge '{v1}' -- '{v2}' berhasil dihapus.")
    
    def tampilkan_graph_gui(self):
        if not self.adjacency_list:
            messagebox.showwarning("Peringatan", "Graph kosong!")
            return
        
        window = tk.Toplevel()
        window.title("Graph Visualization - Tugas #9")
        window.geometry("950x750")
        window.configure(bg='white')
        
        notebook = ttk.Notebook(window)
        notebook.pack(fill='both', expand=True, padx=10, pady=10)
        
        # Tab 1: Visual
        tab1 = ttk.Frame(notebook)
        notebook.add(tab1, text="Visualisasi Graph (Gambar)")
        
        # Tab 2: Adjacency List
        tab2 = ttk.Frame(notebook)
        notebook.add(tab2, text="Adjacency List")
        
        # Tab 3: Adjacency Matrix
        tab3 = ttk.Frame(notebook)
        notebook.add(tab3, text="Adjacency Matrix")
        
        # === TAB 1 ===
        canvas_frame = tk.Frame(tab1, bg='white')
        canvas_frame.pack(fill='both', expand=True)
        
        self.canvas = tk.Canvas(canvas_frame, bg='white', width=800, height=600)
        self.canvas.pack(fill='both', expand=True, padx=10, pady=10)
        
        self.draw_graph()
        
        self.canvas.bind("<Button-1>", self.on_press)
        self.canvas.bind("<B1-Motion>", self.on_drag)
        self.canvas.bind("<ButtonRelease-1>", self.on_release)
        
        control = tk.Frame(tab1, bg='#f0f0f0')
        control.pack(fill='x', padx=10, pady=10)
        
        reset_btn = tk.Button(control, text="Reset Posisi Vertex", command=self.reset_positions,
                              bg='#2196F3', fg='white', font=('Arial', 10, 'bold'))
        reset_btn.pack(side='left', padx=5)
        
        info = tk.Label(control, text="Tips: Klik dan drag vertex untuk memindahkan posisi",
                        font=('Arial', 10, 'italic'), bg='#f0f0f0', fg='gray')
        info.pack(side='left', padx=20)
        
        # === TAB 2 ===
        frame2 = tk.Frame(tab2, bg='white')
        frame2.pack(fill='both', expand=True, padx=20, pady=20)
        
        tk.Label(frame2, text="ADJACENCY LIST", font=('Arial', 16, 'bold'),
                bg='white', fg='#2196F3').pack(pady=10)
        
        columns = ('Vertex', 'Neighbors')
        tree = ttk.Treeview(frame2, columns=columns, show='headings', height=15)
        tree.heading('Vertex', text='Vertex')
        tree.heading('Neighbors', text='Neighbors (Connected Vertices)')
        tree.column('Vertex', width=150, anchor='center')
        tree.column('Neighbors', width=450, anchor='w')
        
        for v in sorted(self.adjacency_list.keys()):
            n = sorted(self.adjacency_list[v])
            n_str = ', '.join(n) if n else '(tidak ada tetangga)'
            tree.insert('', 'end', values=(v, n_str))
        
        scroll = ttk.Scrollbar(frame2, orient='vertical', command=tree.yview)
        tree.configure(yscrollcommand=scroll.set)
        tree.pack(side='left', fill='both', expand=True)
        scroll.pack(side='right', fill='y')
        
        # === TAB 3 ===
        frame3 = tk.Frame(tab3, bg='white')
        frame3.pack(fill='both', expand=True, padx=20, pady=20)
        
        tk.Label(frame3, text="ADJACENCY MATRIX", font=('Arial', 16, 'bold'),
                bg='white', fg='#2196F3').pack(pady=10)
        
        vertices = sorted(self.adjacency_list.keys())
        n = len(vertices)
        
        if n > 0:
            matrix_frame = tk.Frame(frame3, bg='white')
            matrix_frame.pack()
            
            for i, v in enumerate(vertices):
                tk.Label(matrix_frame, text=v, width=8, bg='#2196F3', fg='white',
                        font=('Arial', 10, 'bold'), relief='ridge').grid(row=i+1, column=0, sticky='nsew')
                tk.Label(matrix_frame, text=v, width=8, bg='#2196F3', fg='white',
                        font=('Arial', 10, 'bold'), relief='ridge').grid(row=0, column=i+1, sticky='nsew')
            
            tk.Label(matrix_frame, text="", width=8, bg='#2196F3', fg='white',
                    font=('Arial', 10, 'bold'), relief='ridge').grid(row=0, column=0, sticky='nsew')
            
            for i, v1 in enumerate(vertices):
                for j, v2 in enumerate(vertices):
                    connected = v2 in self.adjacency_list[v1]
                    color = '#4CAF50' if connected else '#f44336'
                    val = '1' if connected else '0'
                    tk.Label(matrix_frame, text=val, width=8, bg=color, fg='white',
                            font=('Arial', 10, 'bold'), relief='ridge').grid(row=i+1, column=j+1, sticky='nsew')
        
        btn_close = tk.Button(window, text="Tutup", command=window.destroy,
                              bg='#f44336', fg='white', font=('Arial', 11, 'bold'),
                              padx=20, pady=8)
        btn_close.pack(pady=10)
    
    def draw_graph(self):
        if self.canvas is None:
            return
        
        self.canvas.delete("all")
        drawn = set()
        
        # Gambar edges
        for v1 in self.adjacency_list:
            p1 = self.vertex_positions.get(v1)
            if not p1:
                continue
            for v2 in self.adjacency_list[v1]:
                key = tuple(sorted([v1, v2]))
                if key not in drawn:
                    p2 = self.vertex_positions.get(v2)
                    if p2:
                        self.canvas.create_line(p1[0], p1[1], p2[0], p2[1], 
                                                fill='#666666', width=2.5)
                        mx = (p1[0] + p2[0]) // 2
                        my = (p1[1] + p2[1]) // 2
                        self.canvas.create_oval(mx-4, my-4, mx+4, my+4, 
                                                fill='#FF9800', outline='#FF9800')
                        drawn.add(key)
        
        # Gambar vertices
        for v, pos in self.vertex_positions.items():
            x, y = pos
            color = '#FF9800' if v == self.selected_vertex else '#4CAF50'
            outline = '#E65100' if v == self.selected_vertex else '#2E7D32'
            
            # Shadow
            self.canvas.create_oval(x-27, y-27, x+27, y+27, fill='lightgray', outline='')
            # Lingkaran utama
            self.canvas.create_oval(x-25, y-25, x+25, y+25, fill=color, outline=outline, width=2)
            # Teks
            self.canvas.create_text(x, y, text=v, font=('Arial', 14, 'bold'), fill='white')
    
    def on_press(self, event):
        for v, (x, y) in self.vertex_positions.items():
            if math.hypot(event.x - x, event.y - y) < 25:
                self.dragging_vertex = v
                self.selected_vertex = v
                self.drag_offset = (event.x - x, event.y - y)
                self.draw_graph()
                return
        self.selected_vertex = None
        self.draw_graph()
    
    def on_drag(self, event):
        if self.dragging_vertex and self.dragging_vertex in self.vertex_positions:
            new_x = event.x - self.drag_offset[0]
            new_y = event.y - self.drag_offset[1]
            
            if self.canvas:
                new_x = max(40, min(self.canvas.winfo_width() - 40, new_x))
                new_y = max(40, min(self.canvas.winfo_height() - 40, new_y))
            
            self.vertex_positions[self.dragging_vertex] = (new_x, new_y)
            self.draw_graph()
    
    def on_release(self, event):
        self.dragging_vertex = None
        self.selected_vertex = None
        self.draw_graph()
    
    def reset_positions(self):
        for v in self.adjacency_list:
            x = 80 + random.randint(0, 700)
            y = 80 + random.randint(0, 450)
            self.vertex_positions[v] = (x, y)
        self.draw_graph()
    
    def dfs(self, start):
        if start not in self.adjacency_list:
            print(f"Vertex '{start}' tidak ditemukan.")
            return
        visited = set()
        print(f"DFS dari '{start}': ", end="")
        self._dfs_helper(start, visited)
        print()
    
    def _dfs_helper(self, v, visited):
        visited.add(v)
        print(v, end=" ")
        for n in sorted(self.adjacency_list[v]):
            if n not in visited:
                self._dfs_helper(n, visited)
    
    def bfs(self, start):
        if start not in self.adjacency_list:
            print(f"Vertex '{start}' tidak ditemukan.")
            return
        visited = {start}
        queue = [start]
        print(f"BFS dari '{start}': ", end="")
        while queue:
            v = queue.pop(0)
            print(v, end=" ")
            for n in sorted(self.adjacency_list[v]):
                if n not in visited:
                    visited.add(n)
                    queue.append(n)
        print()
    
    def jalankan(self):
        print("========================================")
        print("       PROGRAM GRAPH - Tugas #9        ")
        print("========================================")
        
        while True:
            print("\n1. Tambah Vertex")
            print("2. Hapus Vertex")
            print("3. Tambah Edge")
            print("4. Hapus Edge")
            print("5. Tampilkan graph (GUI)")
            print("6. Traversal DFS")
            print("7. Traversal BFS")
            print("8. Quit")
            print("========================================")
            
            pilih = input("Pilih menu (1-8): ")
            
            if pilih == '1':
                v = input("Masukkan nama vertex: ").strip().upper()
                self.tambah_vertex(v)
            elif pilih == '2':
                v = input("Masukkan nama vertex yang akan dihapus: ").strip().upper()
                self.hapus_vertex(v)
            elif pilih == '3':
                v1 = input("Masukkan vertex asal: ").strip().upper()
                v2 = input("Masukkan vertex tujuan: ").strip().upper()
                self.tambah_edge(v1, v2)
            elif pilih == '4':
                v1 = input("Masukkan vertex asal: ").strip().upper()
                v2 = input("Masukkan vertex tujuan: ").strip().upper()
                self.hapus_edge(v1, v2)
            elif pilih == '5':
                self.tampilkan_graph_gui()
            elif pilih == '6':
                if not self.adjacency_list:
                    print("Graph kosong! Tidak bisa melakukan traversal.")
                else:
                    s = input("Masukkan vertex awal DFS: ").strip().upper()
                    self.dfs(s)
            elif pilih == '7':
                if not self.adjacency_list:
                    print("Graph kosong! Tidak bisa melakukan traversal.")
                else:
                    s = input("Masukkan vertex awal BFS: ").strip().upper()
                    self.bfs(s)
            elif pilih == '8':
                print("Terima kasih! Program selesai.")
                break
            else:
                print("Pilihan tidak valid! Silakan pilih 1-8.")

if __name__ == "__main__":
    graph = Graph()
    graph.jalankan()
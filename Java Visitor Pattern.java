import java.util.ArrayList;
import java.io.*;
import java.util.*;
import java.text.*;
import java.math.*;
import java.util.regex.*;

import java.util.ArrayList;
import java.util.Scanner;

enum Color {
    RED, GREEN
}

abstract class Tree {

    private int value;
    private Color color;
    private int depth;

    public Tree(int value, Color color, int depth) {
        this.value = value;
        this.color = color;
        this.depth = depth;
    }

    public int getValue() {
        return value;
    }

    public Color getColor() {
        return color;
    }

    public int getDepth() {
        return depth;
    }

    public abstract void accept(TreeVis visitor);
}

class TreeNode extends Tree {

    private ArrayList<Tree> children = new ArrayList<>();

    public TreeNode(int value, Color color, int depth) {
        super(value, color, depth);
    }

    public void accept(TreeVis visitor) {
        visitor.visitNode(this);

        for (Tree child : children) {
            child.accept(visitor);
        }
    }

    public void addChild(Tree child) {
        children.add(child);
    }
}

class TreeLeaf extends Tree {

    public TreeLeaf(int value, Color color, int depth) {
        super(value, color, depth);
    }

    public void accept(TreeVis visitor) {
        visitor.visitLeaf(this);
    }
}

abstract class TreeVis
{
    public abstract int getResult();
    public abstract void visitNode(TreeNode node);
    public abstract void visitLeaf(TreeLeaf leaf);

}

class SumInLeavesVisitor extends TreeVis {
    private int result = 0;

    public int getResult() {
        return result;
    }

    public void visitNode(TreeNode node) {
        // Do nothing for non-leaf nodes
    }

    public void visitLeaf(TreeLeaf leaf) {
        result += leaf.getValue();
    }
}

class ProductOfRedNodesVisitor extends TreeVis {
    private long result = 1;
    private final int M = 1000000007;

    public int getResult() {
        return (int) result;
    }

    public void visitNode(TreeNode node) {
        if (node.getColor() == Color.RED) {
            result = (result * node.getValue()) % M;
        }
    }

    public void visitLeaf(TreeLeaf leaf) {
        if (leaf.getColor() == Color.RED) {
            result = (result * leaf.getValue()) % M;
        }
    }
}

class FancyVisitor extends TreeVis {
    private int nonLeafEvenSum = 0;
    private int greenLeafSum = 0;

    public int getResult() {
        return Math.abs(nonLeafEvenSum - greenLeafSum);
    }

    public void visitNode(TreeNode node) {
        if (node.getDepth() % 2 == 0) {
            nonLeafEvenSum += node.getValue();
        }
    }

    public void visitLeaf(TreeLeaf leaf) {
        if (leaf.getColor() == Color.GREEN) {
            greenLeafSum += leaf.getValue();
        }
    }
}

public class Solution {
    private static int[] values;
    private static Color[] colors;
    private static ArrayList<HashSet<Integer>> adj;

    public static Tree solve() {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        
        values = new int[n];
        for (int i = 0; i < n; i++) values[i] = sc.nextInt();
        
        colors = new Color[n];
        for (int i = 0; i < n; i++) {
            colors[i] = (sc.nextInt() == 0) ? Color.RED : Color.GREEN;
        }

        // Menggunakan ArrayList of HashSet untuk menghindari Lambda error
        adj = new ArrayList<HashSet<Integer>>(n);
        for (int i = 0; i < n; i++) {
            adj.add(new HashSet<Integer>());
        }

        for (int i = 0; i < n - 1; i++) {
            int u = sc.nextInt() - 1;
            int v = sc.nextInt() - 1;
            adj.get(u).add(v);
            adj.get(v).add(u);
        }
        sc.close();

        if (n == 1) {
            return new TreeLeaf(values[0], colors[0], 0);
        }

        Tree[] nodes = new Tree[n];
        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        
        // BFS untuk membangun struktur pohon
        ArrayDeque<Integer> queue = new ArrayDeque<Integer>();
        queue.add(0);
        
        while (!queue.isEmpty()) {
            int curr = queue.poll();
            HashSet<Integer> neighbors = adj.get(curr);
            
            boolean isLeaf = true;
            if (neighbors != null) {
                for (int neighbor : neighbors) {
                    if (neighbor != parent[curr]) {
                        parent[neighbor] = curr;
                        isLeaf = false;
                        queue.add(neighbor);
                    }
                }
            }

            int depth = (curr == 0) ? 0 : nodes[parent[curr]].getDepth() + 1;
            
            if (isLeaf && curr != 0) {
                nodes[curr] = new TreeLeaf(values[curr], colors[curr], depth);
            } else {
                nodes[curr] = new TreeNode(values[curr], colors[curr], depth);
            }

            if (curr != 0) {
                ((TreeNode) nodes[parent[curr]]).addChild(nodes[curr]);
            }
        }
        return nodes[0];
    }


    public static void main(String[] args) {
      	Tree root = solve();
		SumInLeavesVisitor vis1 = new SumInLeavesVisitor();
      	ProductOfRedNodesVisitor vis2 = new ProductOfRedNodesVisitor();
      	FancyVisitor vis3 = new FancyVisitor();

      	root.accept(vis1);
      	root.accept(vis2);
      	root.accept(vis3);

      	int res1 = vis1.getResult();
      	int res2 = vis2.getResult();
      	int res3 = vis3.getResult();

      	System.out.println(res1);
     	System.out.println(res2);
    	System.out.println(res3);
	}
}
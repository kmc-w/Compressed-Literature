/**
 * Author: Jonathan Vu, Harman Sandhu, MINGCHUN KAO
 */
import java.util.*;

public class CodingTree {

	// Required fields
	public Map<Character, String> codes;
	public List<Byte> bits;

	private Node root;

	//  Node
	private static class Node implements Comparable<Node> {
		Character ch;
		int weight;
		Node left, right;

		Node(Character ch, int weight) {
			this.ch = ch;
			this.weight = weight;
		}

		Node(Node left, Node right) {
			this.left = left;
			this.right = right;
			this.weight = left.weight + right.weight;
		}

		boolean isLeaf() {
			return left == null && right == null && ch != null;
		}

		@Override
		public int compareTo(Node other) {
			return Integer.compare(this.weight, other.weight);
		}
	}

	//  Constructor
	public CodingTree(String message) {
		codes = new HashMap<>();
		bits = new ArrayList<>();

		if (message == null || message.isEmpty()) return;

		Map<Character, Integer> freq = countFrequencies(message);
		root = buildTree(freq);
		buildCodes(root, "");
		bits = encode(message);
	}

	// (Optional) Decode
	public String decode(List<Byte> bits, Map<Character, String> codes, int stopsize) {
		Node decodeRoot = buildTreeFromCodes(codes);
		StringBuilder result = new StringBuilder();
		Node current = decodeRoot;

		for (byte b : bits) {
			int value = b & 0xFF;

			for (int i = 7; i >= 0; i--) {
				int bit = (value >> i) & 1;
				current = (bit == 0) ? current.left : current.right;

				if (current.isLeaf()) {
					result.append(current.ch);
					if (result.length() == stopsize) return result.toString();
					current = decodeRoot;
				}
			}
		}
		return result.toString();
	}

	//  Helper methods
	private Map<Character, Integer> countFrequencies(String message) {
		Map<Character, Integer> freq = new HashMap<>();
		for (char c : message.toCharArray()) {
			freq.put(c, freq.getOrDefault(c, 0) + 1);
		}
		return freq;
	}

	private Node buildTree(Map<Character, Integer> freq) {
		MyPriorityQueue<Node> pq = new MyPriorityQueue<>();

		for (Map.Entry<Character, Integer> e : freq.entrySet()) {
			pq.add(new Node(e.getKey(), e.getValue()));
		}

		if (pq.size() == 1) return pq.poll();

		while (pq.size() > 1) {
			Node left = pq.poll();
			Node right = pq.poll();
			pq.add(new Node(left, right));
		}

		return pq.poll();
	}

	private void buildCodes(Node node, String path) {
		if (node == null) return;

		if (node.isLeaf()) {
			codes.put(node.ch, path.isEmpty() ? "0" : path);
			return;
		}

		buildCodes(node.left, path + "0");
		buildCodes(node.right, path + "1");
	}

	private List<Byte> encode(String message) {
		List<Byte> output = new ArrayList<>();
		int current = 0;
		int filled = 0;

		for (char c : message.toCharArray()) {
			String code = codes.get(c);

			for (char bitChar : code.toCharArray()) {
				int bit = (bitChar == '1') ? 1 : 0;
				current = (current << 1) | bit;
				filled++;

				if (filled == 8) {
					output.add((byte) current);
					current = 0;
					filled = 0;
				}
			}
		}

		if (filled > 0) {
			current <<= (8 - filled);
			output.add((byte) current);
		}

		return output;
	}

	private Node buildTreeFromCodes(Map<Character, String> codes) {
		Node root = new Node(null, 0);

		for (Map.Entry<Character, String> e : codes.entrySet()) {
			char ch = e.getKey();
			String code = e.getValue();

			Node current = root;
			for (char bit : code.toCharArray()) {
				if (bit == '0') {
					if (current.left == null) current.left = new Node(null, 0);
					current = current.left;
				} else {
					if (current.right == null) current.right = new Node(null, 0);
					current = current.right;
				}
			}

			current.ch = ch;
		}

		return root;
	}
}

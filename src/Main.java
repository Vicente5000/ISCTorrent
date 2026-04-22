import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.Scanner;

import Node.Node;

public class Main {

	public static void main(String[] args) throws NoSuchAlgorithmException, IOException {
		Node node = new Node(args[0], Integer.parseInt(args[1]));
		node.start();
	}

}

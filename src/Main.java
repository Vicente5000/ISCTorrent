import Node.Node;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;

public class Main {

    public static void main(String[] args)
        throws NoSuchAlgorithmException, IOException {
        String dir = args[0];
        int porto = Integer.parseInt(args[1]);
        Node node = new Node(dir, porto);
        node.start();
    }
}
